package com.example.data

import android.util.Log
import com.example.model.CompanionComboSuggestion
import com.example.model.CompanionResponse
import com.example.model.CornerAnchor
import com.example.model.DiscoveredElement
import com.example.model.DynamicAchievement
import com.example.model.ForgeChamber
import com.example.model.ForgeCondition
import com.example.model.ForgeIds
import com.example.model.ForgeWorlds
import com.example.model.ProgressionSnapshot
import com.example.model.ReactionDirection
import com.example.model.ScaleTier
import com.example.model.SynthesisDraft
import com.example.model.SynthesizedItemDraft
import com.example.model.UserUniverse
import com.example.model.WorldProfile
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiSynthesisRepo"

class AiSynthesisRepository {

    // Ultra-flat schema returning a 1-2 word result name first + short Codex lore paragraph
    private val synthesisSchema = Schema.obj(
        properties = mapOf(
            "name" to Schema.string(
                description = "ONLY 1-2 crisp words naming what formed (e.g. 'Water', 'Breath', 'Ocean World', 'Lead')."
            ),
            "symbol" to Schema.string(
                description = "Compact symbol or formula (e.g. 'H₂O', 'Pb', '⚡')."
            ),
            "emoji" to Schema.string(description = "Single emoji."),
            "scaleTier" to Schema.enumeration(
                values = ScaleTier.entries.map { it.id },
                description = "Category tier of the result."
            ),
            "direction" to Schema.enumeration(
                values = listOf("ascend", "decay", "emerge"),
                description = "'ascend' = build up, 'decay' = split/bounce down (e.g. toward Lead), 'emerge' = lateral shift."
            ),
            "lore" to Schema.string(
                description = "Short Codex paragraph (1-2 sentences, <= 170 chars) explaining what this is and why it formed."
            ),
            "byproduct" to Schema.string(
                description = "Optional 1-2 word byproduct (e.g. 'Photon', 'Helium-4') or empty string ''."
            ),
            "chain" to Schema.string(
                description = "Optional arrow cascade like 'Ds-271 -> Ra -> Lead (82)' or empty string ''."
            ),
            "topic" to Schema.string(
                description = "1 lowercase topic tag for Codex grouping (e.g. 'fusion', 'crystal', 'ocean', 'breath', 'emotion', 'star')."
            )
        )
    )

    private val companionSuggestionSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Short catchy combo title."),
            "reactantNames" to Schema.array(
                items = Schema.string(),
                description = "2 to 5 exact element names from inventory (within unlocked slot cap)."
            ),
            "recommendedCondition" to Schema.enumeration(
                values = ForgeCondition.entries.map { it.id }
            ),
            "reason" to Schema.string(description = "1 short sentence explaining what this unlocks.")
        )
    )

    private val companionSchema = Schema.obj(
        properties = mapOf(
            "reply" to Schema.string(description = "Warm, engaging 1-2 paragraph conversational response (with paragraph break) tailored to the player's question, profile, history, and inventory."),
            "suggestions" to Schema.array(
                items = companionSuggestionSchema,
                description = "1 to 3 combos using ONLY elements from the player's inventory."
            )
        )
    )

    private val dynamicAchievementSchema = Schema.obj(
        properties = mapOf(
            "shouldAward" to Schema.boolean(description = "True if this combination deserves a unique dynamic Bureau achievement."),
            "title" to Schema.string(description = "Short punchy achievement title (<= 34 chars)."),
            "description" to Schema.string(description = "1 concise sentence explaining why Nova & the Bureau logged this feat."),
            "emoji" to Schema.string(description = "Single emoji."),
            "isAnomaly" to Schema.boolean(description = "True if weird, paradoxical, cross-domain, or SCP-adjacent anomaly."),
            "relicName" to Schema.string(description = "2-word combinable Workbench Relic name."),
            "relicSymbol" to Schema.string(description = "Compact symbol or unit (e.g. 'Φ-7', 'km/s')."),
            "relicEmoji" to Schema.string(description = "Single emoji for the Relic."),
            "relicLore" to Schema.string(description = "1 short sentence describing what upgrading with this Relic produces.")
        )
    )

    private val structuredSynthesisConfig = generationConfig {
        responseMimeType = "application/json"
        responseSchema = synthesisSchema
        maxOutputTokens = 280
        thinkingConfig = thinkingConfig {
            thinkingLevel = ThinkingLevel.LOW
        }
    }

    private val plainJsonSynthesisConfig = generationConfig {
        responseMimeType = "application/json"
        maxOutputTokens = 320
    }

    private val companionConfig = generationConfig {
        responseMimeType = "application/json"
        responseSchema = companionSchema
        maxOutputTokens = 760
        thinkingConfig = thinkingConfig {
            thinkingLevel = ThinkingLevel.LOW
        }
    }

    private val plainJsonCompanionConfig = generationConfig {
        responseMimeType = "application/json"
        maxOutputTokens = 760
    }

    private val fastPrimaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = structuredSynthesisConfig
        )
    }

    private val reliableFlashModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = structuredSynthesisConfig
        )
    }

    private val bareFallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = plainJsonSynthesisConfig
        )
    }

    private val companionPrimaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = companionConfig
        )
    }

    private val companionReliableModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = companionConfig
        )
    }

    private val companionBareModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = plainJsonCompanionConfig
        )
    }

    private val achievementConfig = generationConfig {
        responseMimeType = "application/json"
        responseSchema = dynamicAchievementSchema
        maxOutputTokens = 260
        thinkingConfig = thinkingConfig {
            thinkingLevel = ThinkingLevel.LOW
        }
    }

    private val achievementPrimaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = achievementConfig
        )
    }

    private val achievementFallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = achievementConfig
        )
    }

    private suspend fun executeUnaryWithFallbacks(
        prompt: String,
        attempts: List<Pair<GenerativeModel, Long>>
    ): String {
        var lastError: Throwable? = null
        for ((index, pair) in attempts.withIndex()) {
            val (generativeModel, timeoutMs) = pair
            try {
                val text = withContext(Dispatchers.IO) {
                    withTimeout(timeoutMs) {
                        generativeModel.generateContent(prompt).text.orEmpty().trim()
                    }
                }
                if (text.isNotEmpty()) {
                    return text
                }
                lastError = IllegalStateException("Attempt ${index + 1} returned empty text.")
            } catch (e: CancellationException) {
                if (e !is kotlinx.coroutines.TimeoutCancellationException) {
                    throw e
                }
                Log.w(TAG, "AI attempt ${index + 1} timed out after ${timeoutMs}ms", e)
                lastError = e
            } catch (e: Exception) {
                val rootCause = generateSequence(e as Throwable) { it.cause }.lastOrNull()
                Log.w(
                    TAG,
                    "AI attempt ${index + 1} failed: ${e::class.java.simpleName}: ${e.message} | rootCause=${rootCause?.javaClass?.name}: ${rootCause?.message}",
                    e
                )
                lastError = e
            }
        }
        throw lastError ?: IllegalStateException("All Gemini synthesis attempts failed.")
    }

    suspend fun synthesize(
        reactants: List<DiscoveredElement>,
        condition: ForgeCondition,
        universe: UserUniverse,
        chamber: ForgeChamber = ForgeChamber.MATTER,
        activeWorld: WorldProfile = ForgeWorlds.DEFAULT_WORLD,
        interplanetaryUnlocked: Boolean = false,
        progression: ProgressionSnapshot? = null,
        sqlHistoryDigest: String = "",
        excludedResultName: String? = null,
        onPartialName: ((String) -> Unit)? = null
    ): Result<SynthesisDraft> {
        return try {
            onPartialName?.invoke("Synthesizing in ${chamber.label}...")
            val userContext = SynthesisContextBuilder.fromUniverse(universe)
            val prompt = buildFastSynthesisPrompt(
                reactants = reactants,
                condition = condition,
                userContext = userContext,
                chamber = chamber,
                activeWorld = activeWorld,
                interplanetaryUnlocked = interplanetaryUnlocked,
                progression = progression,
                sqlHistoryDigest = sqlHistoryDigest,
                excludedResultName = excludedResultName
            )
            val rawJson = executeUnaryWithFallbacks(
                prompt = prompt,
                attempts = listOf(
                    fastPrimaryModel to 14_000L,
                    reliableFlashModel to 22_000L,
                    bareFallbackModel to 22_000L
                )
            )
            Result.success(parseFlatSynthesisJson(rawJson, chamber, activeWorld))
        } catch (e: CancellationException) {
            if (e is kotlinx.coroutines.TimeoutCancellationException) {
                Log.e(TAG, "Synthesis timed out", e)
                Result.failure(IllegalStateException("Reaction timed out. Please retry."))
            } else {
                throw e
            }
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI synthesis failed", e)
            Result.failure(e)
        }
    }

    suspend fun consultCompanion(
        question: String,
        availableElements: List<DiscoveredElement>,
        dockedReactants: List<DiscoveredElement>,
        activeCondition: ForgeCondition,
        universe: UserUniverse,
        chamber: ForgeChamber = ForgeChamber.MATTER,
        activeWorld: WorldProfile = ForgeWorlds.DEFAULT_WORLD,
        interplanetaryUnlocked: Boolean = false,
        progression: ProgressionSnapshot? = null,
        sqlTelemetryDigest: String = "",
        windowNumber: Int = 1,
        condensedBrief: String = "",
        recentTurns: List<com.example.model.NovaTurnRecord> = emptyList()
    ): Result<CompanionResponse> {
        return try {
            val userContext = SynthesisContextBuilder.fromUniverse(universe)
            // Keep inventory sample compact when SQL digest already summarizes frequent elements
            val inventoryList = availableElements.take(28).joinToString(", ") { it.name }
            val dockedText = if (dockedReactants.isEmpty()) "empty" else dockedReactants.joinToString(" + ") { it.name }
            val staticCorners = CornerAnchor.entries.joinToString(", ") { it.label }
            val epochLine = progression?.let {
                "Epoch: ${it.currentEpoch.shortLabel} (${it.currentEpoch.title}) | Max Slots: ${it.maxSlots} | Uncommon+:${it.uncommonPlusCount} Rare+:${it.rarePlusCount} | Next Goal: ${it.nextStepPrompt}"
            } ?: ""
            val sqlLine = sqlTelemetryDigest.takeIf { it.isNotBlank() }
                ?.let { "\n$it" }
                .orEmpty()
            val handoffLine = condensedBrief.takeIf { it.isNotBlank() }
                ?.let { "\nWindow #$windowNumber Condensed Brief: ${it.take(320)}" }
                .orEmpty()
            val historyLine = if (recentTurns.isNotEmpty()) {
                val recent = recentTurns.takeLast(3).joinToString(" || ") {
                    "User: ${it.question.take(70)} -> Nova: ${it.reply.take(90)}"
                }
                "\nRecent Window #$windowNumber turns: $recent"
            } else {
                ""
            }

            val prompt = """
You are Nova, witty & insightful AI Lab Companion in AetherForge (Session Window #$windowNumber).
PLAYER PROFILE CONTEXT:
${userContext.toPromptBlock()}
$epochLine$sqlLine$handoffLine$historyLine
Chamber: ${chamber.label} (${chamber.subtitle}) | Active World: ${activeWorld.name} | Interplanetary: ${if (interplanetaryUnlocked) "Unlocked" else "Locked"}
Condition: ${activeCondition.label} | Crucible: $dockedText | Corners: $staticCorners
Inventory sample: $inventoryList
User asks: "${question.trim().take(240)}"
Return JSON object with keys "reply" (1-2 rich conversational paragraphs separated by \n\n answering their question thoughtfully, weaving in their past discoveries and dry Hitchhiker's Guide cosmic wit when fitting) and "suggestions" (array of 1-3 objects with "title", "reactantNames" of length 2..${progression?.maxSlots ?: 3}, "recommendedCondition", "reason") using ONLY exact names from Inventory/Corners above.
            """.trimIndent()

            val rawJson = executeUnaryWithFallbacks(
                prompt = prompt,
                attempts = listOf(
                    companionPrimaryModel to 12_000L,
                    companionReliableModel to 18_000L,
                    companionBareModel to 18_000L
                )
            )
            Result.success(parseCompanionJson(rawJson))
        } catch (e: CancellationException) {
            if (e is kotlinx.coroutines.TimeoutCancellationException) {
                Log.e(TAG, "Companion request timed out", e)
                Result.failure(IllegalStateException("Lab Companion timed out. Please retry."))
            } else {
                throw e
            }
        } catch (e: Exception) {
            Log.e(TAG, "Companion request failed", e)
            Result.failure(e)
        }
    }

    suspend fun condenseNovaContext(
        windowNumber: Int,
        priorBrief: String,
        turns: List<com.example.model.NovaTurnRecord>,
        sqlTelemetryDigest: String,
        progression: ProgressionSnapshot?
    ): String {
        val deterministicFallback = com.example.model.NovaContextCondenser.buildDeterministicBrief(
            priorBrief = priorBrief,
            turns = turns,
            sqlTelemetryDigest = sqlTelemetryDigest,
            progression = progression
        )
        if (turns.isEmpty()) return deterministicFallback
        return try {
            val transcript = turns.takeLast(6).joinToString("\n") {
                "U: ${it.question.take(100)}\nN: ${it.reply.take(140)}"
            }
            val prompt = """
Condense this Nova lab session (Window #$windowNumber) into 2 ultra-compact sentences (<= 260 chars total) preserving the player's current goal and exact SQL facts for the next clean window:
$sqlTelemetryDigest
Prior brief: ${priorBrief.ifBlank { "none" }}
Recent turns:
$transcript
Plain text summary only.
            """.trimIndent()
            val summary = withContext(Dispatchers.IO) {
                withTimeout(6_500L) {
                    companionBareModel.generateContent(prompt).text.orEmpty().trim()
                }
            }
            if (summary.isNotBlank()) summary.take(360) else deterministicFallback
        } catch (e: CancellationException) {
            if (e is kotlinx.coroutines.TimeoutCancellationException) deterministicFallback else throw e
        } catch (_: Exception) {
            deterministicFallback
        }
    }

    suspend fun evaluateDynamicAchievement(
        reactants: List<DiscoveredElement>,
        resultElement: DiscoveredElement,
        chamber: ForgeChamber,
        condition: ForgeCondition,
        comboKey: String,
        universeSeed: Long,
        discoveryTotal: Int,
        existingTitles: Set<String>
    ): Result<DynamicAchievement?> {
        return try {
            val prompt = """
Project Aether // Synthesis Bureau Field Audit:
Seed #$universeSeed | Discovery #$discoveryTotal | Chamber: ${chamber.label} | Condition: ${condition.label}
Reactants: ${reactants.joinToString(" + ") { "${it.name} (${it.scaleTier})" }}
Outcome: ${resultElement.name} (${resultElement.scaleTier}) — ${resultElement.lore.take(120)}
Existing titles to NEVER repeat: ${existingTitles.take(12).joinToString(", ")}
Decide if this deserves a fresh, run-unique achievement badge + combinable Workbench Relic (especially for weird pairs, cross-scale leaps, metric km feats, or anomalies).
Keep copy PG-13, crisp, and scientific-mysterious.
            """.trimIndent()

            val rawJson = executeUnaryWithFallbacks(
                prompt = prompt,
                attempts = listOf(
                    achievementPrimaryModel to 11_000L,
                    achievementFallbackModel to 16_000L
                )
            )
            Result.success(parseDynamicAchievementJson(rawJson, resultElement, comboKey))
        } catch (e: CancellationException) {
            if (e is kotlinx.coroutines.TimeoutCancellationException) {
                Result.success(null)
            } else {
                throw e
            }
        } catch (e: Exception) {
            Log.w(TAG, "Dynamic achievement generation skipped", e)
            Result.failure(e)
        }
    }

    private fun parseDynamicAchievementJson(
        rawJson: String,
        resultElement: DiscoveredElement,
        comboKey: String
    ): DynamicAchievement? {
        val clean = extractJsonObject(rawJson)
        val root = JSONObject(clean)
        if (!root.optBoolean("shouldAward", true)) return null
        val title = root.optString("title", "").trim().take(40)
        if (title.isBlank()) return null
        val description = root.optString("description", "Unique field milestone forged in Bay-09.")
            .trim().take(160)
        val emoji = root.optString("emoji", "🎖️").trim().take(10).ifBlank { "🎖️" }
        val isAnomaly = root.optBoolean("isAnomaly", false)
        val relicName = root.optString("relicName", "${resultElement.name.substringBefore(" ")} Prism")
            .trim().take(30).ifBlank { "Field Prism" }
        val relicSymbol = root.optString("relicSymbol", "Φ").trim().take(12).ifBlank { "Φ" }
        val relicEmoji = root.optString("relicEmoji", "💠").trim().take(10).ifBlank { "💠" }
        val relicLore = root.optString("relicLore", "Dynamic Workbench relic calibrated from ${resultElement.name}.")
            .trim().take(160)

        return DynamicAchievement(
            id = "dyn_${ForgeIds.slugify(title)}_${comboKey.take(16)}",
            title = title,
            description = description,
            emoji = emoji,
            category = if (isAnomaly) "Anomaly AI" else "Dynamic AI",
            isAnomaly = isAnomaly,
            relicName = relicName,
            relicSymbol = relicSymbol,
            relicEmoji = relicEmoji,
            relicScaleTier = ScaleTier.fromId(resultElement.scaleTier),
            relicLore = relicLore,
            triggerElementName = resultElement.name,
            triggerComboKey = comboKey
        )
    }

    private fun buildFastSynthesisPrompt(
        reactants: List<DiscoveredElement>,
        condition: ForgeCondition,
        userContext: SynthesisUserContext,
        chamber: ForgeChamber,
        activeWorld: WorldProfile,
        interplanetaryUnlocked: Boolean,
        progression: ProgressionSnapshot?,
        sqlHistoryDigest: String,
        excludedResultName: String?
    ): String {
        val reactantDesc = reactants.joinToString(" + ") { el ->
            val worldTag = ForgeWorlds.extractWorldTag(el)?.let { " [world:$it]" }.orEmpty()
            val relicTag = if (el.tags.contains("relic") || el.tags.contains("upgrade")) " [ACHIEVEMENT RELIC]" else ""
            val coinedTag = if (el.coinedByPlayer) " [COINED BY PLAYER]" else ""
            "${el.name} (${el.scaleTier})$worldTag$relicTag$coinedTag"
        }
        val hasRelicUpgrade = reactants.any { it.tags.contains("relic") || it.tags.contains("upgrade") }
        val chamberRule = when (chamber) {
            ForgeChamber.MATTER -> "Chamber MATTER: favor physics, subatomic particles, chemistry (Carbon, Nitrogen, Oxygen, Water, Stone, Amino Acid, Architecture), alloys & electronics."
            ForgeChamber.COSMOS -> "Chamber PLANETS: forge distinctive primordial planets (e.g. Earth, Ocean World, Volcanic World with scaleTier='planet'), moons, or stars."
            ForgeChamber.LIFE_BIO -> "Chamber LIFE & BIO: evolve step-by-step on ${activeWorld.name}: Proto-Cell -> Plants/Algae, Fish -> Lizard -> Mammal -> Human; CHON (Carbon+Hydrogen+Nitrogen+Oxygen) -> Human; plus Hunting & Farming (scaleTier='life_tech')."
            ForgeChamber.CIVILIZATION -> "Chamber CIVILIZATION on '${activeWorld.name}' (${activeWorld.biomeHint}): forge settlements, societies, governance, weird cultural concepts, tech & cities adapted to that world (scaleTier='civilization')."
            ForgeChamber.CONSCIOUSNESS -> "Chamber MIND & EMOTION: consciousness, feelings, thoughts, dreams, philosophy, bureaucracy, and sensory life (e.g. Human+Oxygen->Breath; scaleTier='consciousness')."
            ForgeChamber.MOVEMENT -> "Chamber MOVEMENT & KINEMATICS: locomotion, hunting/foraging strides, mechanics, velocity & metric distances in kilometers (km, km/h) (e.g. Human+Road->Walking or Kilometer)."
            ForgeChamber.PARADOX -> "Chamber PARADOX: unstable superheavy elements decay down toward Lead (Pb, 82) with 'decay', or spark wild surreal emergent leaps ('emerge')."
        }
        val progressionGateLine = progression?.let {
            if (!it.planetaryCivReady) {
                "\nPROGRESSION EPOCH: ${it.currentEpoch.shortLabel} (${it.currentEpoch.title}). Planetary Civilization is NOT established yet—keep scale realistic and grounded before Type I empires (do NOT output futuristic space empires unless Human+Architecture+Subsistence+Planet exist)."
            } else {
                "\nPROGRESSION EPOCH: ${it.currentEpoch.shortLabel} — Planetary Civilization achieved; wild cultural, scientific, geographical & absurd concepts are in full bloom."
            }
        }.orEmpty()
        val upgradeLine = if (hasRelicUpgrade) {
            "\nWORKBENCH UPGRADE MODE: An Achievement Relic is slotted — refine or upgrade the paired element into a higher-order STEM invention, tool, or calibrated metric milestone!"
        } else {
            ""
        }
        val crossWorldLine = if (interplanetaryUnlocked) {
            "\nCross-world fusion unlocked: reactants from different worlds may fuse interplanetary wonders."
        } else {
            ""
        }
        val historyLine = sqlHistoryDigest.takeIf { it.isNotBlank() }
            ?.let { "\nPLAYER HISTORY TELEMETRY:\n$it" }
            .orEmpty()
        val mutationLine = if (!excludedResultName.isNullOrBlank()) {
            "\nMUTATE: Must NOT return '$excludedResultName'; pick a genuinely different result."
        } else {
            ""
        }

        return """
AetherForge infinite synthesis:
Inputs (${reactants.size} reactants): $reactantDesc
Condition: ${condition.label} (${condition.shortHint})
$chamberRule$progressionGateLine$upgradeLine$crossWorldLine
PLAYER UNIVERSE PROFILE (steer divergence & continuity to this player's unique world):
${userContext.toPromptBlock()}$historyLine$mutationLine

SYNTHESIS PHILOSOPHY:
1. Science & Math Core: Ground physics, atomic, molecular, biological & metric km reactions in real science and SI units (km, km/h, K, MeV).
2. Anything Goes: Every combination MUST yield something meaningful—from particles and molecules all the way to governance, bureaucracy, bizarre geography (e.g. 'State of Florida'), or unseen concepts nobody has ever coined before.
3. Hitchhiker's Guide Wit: When reactants are weird, cross-domain, social, or paradoxical (especially Epoch III+ or Paradox Chamber), keep the name crisp (1-2 words) and write the lore with dry, deadpan Hitchhiker's Guide cosmic humor while still clearly defining what the thing actually is.

Return JSON object with keys:
- "name": 1-2 crisp words ONLY (or 2-3 max for proper nouns like "State of Florida").
- "symbol": short formula/symbol (e.g. "H₂O", "km", "42?", "Pb-82").
- "emoji": single emoji.
- "scaleTier": one of ${ScaleTier.entries.joinToString(",") { it.id }}.
- "direction": "ascend", "decay", or "emerge" ('decay' bounces unstable superheavy mass down toward Lead (82)).
- "lore": 1 short paragraph (1-2 sentences, <= 170 chars) clearly defining what formed, why, and—when absurd—a dry cosmic punchline.
- "byproduct": optional 1-2 word secondary output (e.g. "Kilometer", "Photon") or "".
- "chain": optional cascade like "Ds-271 -> Ra -> Lead (82)" or "".
- "topic": 1 lowercase thematic tag for Codex grouping (e.g. "fusion", "governance", "km", "florida", "paradox").
        """.trimIndent()
    }

    private fun parseFlatSynthesisJson(
        rawJson: String,
        chamber: ForgeChamber,
        activeWorld: WorldProfile
    ): SynthesisDraft {
        val clean = extractJsonObject(rawJson)
        val root = JSONObject(clean)
        val name = root.optString("name", "Quantum Dust").trim().take(48).ifBlank { "Quantum Dust" }
        val symbol = root.optString("symbol", "").trim().take(24)
        val emoji = root.optString("emoji", defaultEmojiForChamber(chamber)).trim().take(12)
            .ifBlank { defaultEmojiForChamber(chamber) }
        val scale = ScaleTier.fromId(root.optString("scaleTier", defaultScaleForChamber(chamber).id))
        val lore = root.optString("lore", "Synthesized inside the cosmic crucible.").trim().take(260)
            .ifBlank { "Synthesized inside the cosmic crucible." }

        val directionRaw = root.optString("direction", "ascend")
        val direction = when (directionRaw) {
            "decay" -> ReactionDirection.DECAY
            "emerge" -> ReactionDirection.EMERGE
            else -> ReactionDirection.ASCEND
        }

        val topicTag = root.optString("topic", "").trim().lowercase()
            .replace(Regex("[^a-z0-9_\\-]"), "")
            .take(24)

        val baseTags = buildList {
            if (topicTag.isNotBlank()) add(topicTag)
            if (chamber == ForgeChamber.MOVEMENT) add("movement")
            add(chamber.id)
            add(scale.id)
            if (direction == ReactionDirection.DECAY) add("decay")
        }.distinct()
        val finalTags = if (chamber == ForgeChamber.CIVILIZATION ||
            scale == ScaleTier.CIVILIZATION ||
            (chamber == ForgeChamber.LIFE_BIO && activeWorld.slug != ForgeWorlds.DEFAULT_WORLD.slug)
        ) {
            ForgeWorlds.withWorldTag(baseTags, activeWorld.slug)
        } else {
            baseTags.take(5)
        }

        val primary = SynthesizedItemDraft(
            slug = ForgeIds.slugify(name),
            name = name,
            symbolOrFormula = symbol,
            emoji = emoji,
            scaleTier = scale,
            lore = lore,
            tags = finalTags
        )

        val byproductRaw = root.optString("byproduct", "").trim().take(40)
        val byproducts = if (byproductRaw.isNotEmpty() &&
            !byproductRaw.equals("none", ignoreCase = true) &&
            !byproductRaw.equals("null", ignoreCase = true) &&
            ForgeIds.slugify(byproductRaw) != primary.slug
        ) {
            val bpScale = if (direction == ReactionDirection.DECAY) ScaleTier.ATOM else ScaleTier.SUBATOMIC
            listOf(
                SynthesizedItemDraft(
                    slug = ForgeIds.slugify(byproductRaw),
                    name = byproductRaw,
                    symbolOrFormula = "",
                    emoji = if (direction == ReactionDirection.DECAY) "☢️" else "✨",
                    scaleTier = bpScale,
                    lore = "Secondary byproduct emitted during the formation of $name.",
                    tags = listOf("byproduct")
                )
            )
        } else {
            emptyList()
        }

        val chainRaw = root.optString("chain", "").trim()
        val chainSteps = chainRaw.split("->", "→")
            .map { it.trim().take(50) }
            .filter { it.isNotEmpty() }
            .take(4)

        return SynthesisDraft(
            primary = primary,
            byproducts = byproducts,
            chainSteps = chainSteps,
            reactionDirection = direction,
            reactionExplanation = lore
        )
    }

    private fun parseCompanionJson(rawJson: String): CompanionResponse {
        val clean = extractJsonObject(rawJson)
        val root = JSONObject(clean)
        val reply = root.optString("reply", "Let's experiment in the Crucible!").trim()
        val suggestions = mutableListOf<CompanionComboSuggestion>()
        val arr = root.optJSONArray("suggestions")
        if (arr != null) {
            for (i in 0 until minOf(arr.length(), 3)) {
                val obj = arr.optJSONObject(i) ?: continue
                val title = obj.optString("title", "Experiment").trim()
                val reactantsArr = obj.optJSONArray("reactantNames") ?: continue
                val reactants = (0 until minOf(reactantsArr.length(), 5))
                    .map { reactantsArr.optString(it).trim() }
                    .filter { it.isNotEmpty() }
                if (reactants.size in 2..5) {
                    suggestions.add(
                        CompanionComboSuggestion(
                            title = title,
                            reactantNames = reactants,
                            recommendedCondition = ForgeCondition.fromId(
                                obj.optString("recommendedCondition", "ambient")
                            ),
                            reason = obj.optString("reason", "").trim()
                        )
                    )
                }
            }
        }
        return CompanionResponse(reply = reply, suggestions = suggestions)
    }

    private fun extractJsonObject(raw: String): String {
        val trimmed = raw.trim()
        val start = trimmed.indexOf('{')
        val end = trimmed.lastIndexOf('}')
        return if (start >= 0 && end > start) {
            trimmed.substring(start, end + 1)
        } else {
            trimmed
        }
    }

    private fun defaultEmojiForChamber(chamber: ForgeChamber): String = chamber.emoji

    private fun defaultScaleForChamber(chamber: ForgeChamber): ScaleTier = when (chamber) {
        ForgeChamber.MATTER -> ScaleTier.MATERIAL
        ForgeChamber.COSMOS -> ScaleTier.PLANET
        ForgeChamber.LIFE_BIO -> ScaleTier.LIFE_TECH
        ForgeChamber.CIVILIZATION -> ScaleTier.CIVILIZATION
        ForgeChamber.CONSCIOUSNESS -> ScaleTier.CONSCIOUSNESS
        ForgeChamber.MOVEMENT -> ScaleTier.LIFE_TECH
        ForgeChamber.PARADOX -> ScaleTier.COSMIC
    }
}
