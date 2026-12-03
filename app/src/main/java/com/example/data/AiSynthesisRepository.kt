package com.example.data

import android.util.Log
import com.example.model.CompanionComboSuggestion
import com.example.model.CompanionResponse
import com.example.model.CornerAnchor
import com.example.model.DetectorCharge
import com.example.model.DetectorMassClass
import com.example.model.DetectorTelemetry
import com.example.model.DiscoveredElement
import com.example.model.DynamicAchievement
import com.example.model.ForgeChamber
import com.example.model.ForgeCondition
import com.example.model.ForgeIds
import com.example.model.ForgeRoom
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
                description = "1 lowercase topic tag for Codex grouping (e.g. 'fusion', 'crystal', 'ocean', 'action', 'limb', 'food', 'star')."
            ),
            "isRealWorldConcept" to Schema.boolean(
                description = "True if this thing/place/action/concept already exists in real life (e.g. Water, Flour, Cake, Yelling, Waving, State of Florida). False ONLY if it is a brand-new mythical, sci-fi, or never-before-existed invention (e.g. Bipedal Fish, Chrono-Toast)."
            ),
            "detectorCharge" to Schema.enumeration(
                values = listOf("positive", "neutral", "negative"),
                description = "Particle detector charge polarity for 2D bubble-chamber track curvature."
            ),
            "detectorMass" to Schema.enumeration(
                values = listOf("light", "medium", "heavy"),
                description = "Effective mass class shaping bubble-chamber track radius."
            ),
            "showerIntensity" to Schema.double(
                description = "Collision particle shower intensity from 0.2 to 1.0."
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
        room: ForgeRoom = ForgeRoom.MAIN,
        activeWorld: WorldProfile = ForgeWorlds.DEFAULT_WORLD,
        interplanetaryUnlocked: Boolean = false,
        progression: ProgressionSnapshot? = null,
        sqlHistoryDigest: String = "",
        excludedResultName: String? = null,
        isMutationUpdate: Boolean = false,
        onPartialName: ((String) -> Unit)? = null
    ): Result<SynthesisDraft> {
        return try {
            onPartialName?.invoke("Synthesizing in ${room.label}...")
            val userContext = SynthesisContextBuilder.fromUniverse(universe)
            val prompt = buildFastSynthesisPrompt(
                reactants = reactants,
                condition = condition,
                userContext = userContext,
                chamber = chamber,
                room = room,
                activeWorld = activeWorld,
                interplanetaryUnlocked = interplanetaryUnlocked,
                progression = progression,
                sqlHistoryDigest = sqlHistoryDigest,
                excludedResultName = excludedResultName,
                isMutationUpdate = isMutationUpdate
            )
            val rawJson = executeUnaryWithFallbacks(
                prompt = prompt,
                attempts = listOf(
                    fastPrimaryModel to 14_000L,
                    reliableFlashModel to 22_000L,
                    bareFallbackModel to 22_000L
                )
            )
            Result.success(
                parseFlatSynthesisJson(
                    rawJson = rawJson,
                    chamber = chamber,
                    condition = condition,
                    reactantCount = reactants.size,
                    activeWorld = activeWorld
                )
            )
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

    fun buildCuratedInventorySlice(
        availableElements: List<DiscoveredElement>,
        question: String,
        room: ForgeRoom,
        topUsedSlugs: List<String> = emptyList()
    ): List<DiscoveredElement> {
        if (availableElements.size <= 60) return availableElements
        val nonStarters = availableElements.filterNot { it.starter }
        val starters = availableElements.filter { it.starter }
        val chosen = linkedMapOf<String, DiscoveredElement>()

        // 1. Always keep Starters (4)
        starters.forEach { chosen[it.slug] = it }

        // 2. 15 most recent & player-coined discoveries
        nonStarters.filter { it.coinedByPlayer }
            .takeLast(5)
            .forEach { chosen.putIfAbsent(it.slug, it) }
        nonStarters.takeLast(15)
            .forEach { if (chosen.size < 20) chosen.putIfAbsent(it.slug, it) }

        // 3. 15 most-used (from SQL Ledger) + highest-tier discoveries
        topUsedSlugs.forEach { slug ->
            availableElements.firstOrNull { it.slug == slug }?.let {
                if (chosen.size < 32) chosen.putIfAbsent(it.slug, it)
            }
        }
        nonStarters.sortedByDescending { ScaleTier.fromId(it.scaleTier).order }
            .forEach { if (chosen.size < 35) chosen.putIfAbsent(it.slug, it) }

        // 4. 30 keyword / limb / room-relevant items matching user's question and active room
        val tokens = question.lowercase()
            .split(Regex("[^a-z0-9]+"))
            .filter { it.length >= 3 }
            .toSet()
        val roomRelevant = nonStarters.sortedByDescending { el ->
            var score = 0
            val text = "${el.slug} ${el.name} ${el.tags.joinToString(" ")}".lowercase()
            if (tokens.any { tok -> text.contains(tok) }) score += 10
            if (text.contains("hand") || text.contains("mouth") || text.contains("feet") ||
                text.contains("shoe") || text.contains("grunt") || text.contains("human") ||
                text.contains("fish") || text.contains("star") || text.contains("earth")
            ) score += 4
            if (room == ForgeRoom.SOLAR_SYSTEM && el.scaleTier in setOf(ScaleTier.PLANET.id, ScaleTier.COSMIC.id)) score += 6
            if (room == ForgeRoom.CIVILIZATION && el.scaleTier in setOf(ScaleTier.CIVILIZATION.id, ScaleTier.LIFE_TECH.id)) score += 6
            if (room == ForgeRoom.CONCEPTS && el.scaleTier == ScaleTier.CONSCIOUSNESS.id) score += 6
            score
        }
        roomRelevant.forEach { el ->
            if (chosen.size < 60) chosen.putIfAbsent(el.slug, el)
        }
        return chosen.values.take(60)
    }

    suspend fun consultCompanion(
        question: String,
        availableElements: List<DiscoveredElement>,
        dockedReactants: List<DiscoveredElement>,
        activeCondition: ForgeCondition,
        universe: UserUniverse,
        chamber: ForgeChamber = ForgeChamber.MATTER,
        room: ForgeRoom = ForgeRoom.MAIN,
        activeWorld: WorldProfile = ForgeWorlds.DEFAULT_WORLD,
        interplanetaryUnlocked: Boolean = false,
        progression: ProgressionSnapshot? = null,
        sqlTelemetryDigest: String = "",
        topUsedSlugs: List<String> = emptyList(),
        windowNumber: Int = 1,
        condensedBrief: String = "",
        recentTurns: List<com.example.model.NovaTurnRecord> = emptyList()
    ): Result<CompanionResponse> {
        return try {
            val userContext = SynthesisContextBuilder.fromUniverse(universe)
            val curatedSlice = buildCuratedInventorySlice(
                availableElements = availableElements,
                question = question,
                room = room,
                topUsedSlugs = topUsedSlugs
            )
            val inventoryList = curatedSlice.joinToString(", ") { it.name }
            val dockedText = if (dockedReactants.isEmpty()) "empty" else dockedReactants.joinToString(" + ") { it.name }
            val staticCorners = CornerAnchor.entries.joinToString(", ") { it.label }
            val epochLine = progression?.let {
                "Epoch: ${it.currentEpoch.shortLabel} (${it.currentEpoch.title}) | Max Slots: ${it.maxSlots} | Uncommon+:${it.uncommonPlusCount} Rare+:${it.rarePlusCount} | Rooms Open: ${it.unlockedRooms().joinToString { r -> r.label }} | Founding Being: ${it.foundingSentientBeing?.name ?: "None yet"} | Next Goal: ${it.nextStepPrompt}"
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
${userContext.toPromptBlock(SynthesisContextBuilder.computeLineageWeight(universe.activeEpoch, chamber, false))}
$epochLine$sqlLine$handoffLine$historyLine
Active Room: ${room.label} (${room.subtitle}) | Chamber: ${chamber.label} | Active World: ${activeWorld.name} | Interplanetary: ${if (interplanetaryUnlocked) "Unlocked" else "Locked"}
Condition: ${activeCondition.label} | Crucible: $dockedText | Corners: $staticCorners
Curated Inventory Slice (${curatedSlice.size} of ${availableElements.size} discovered): $inventoryList
User asks: "${question.trim().take(280)}"

NOVA PERSONALITY & RULES:
- Warm, science-savvy, and delightfully playful in Hitchhiker's Guide fashion.
- If the user pitches a fun or weird uncrafted idea (including limbs & actions like Hands + Being -> Waving, Mouth + Caveman Grunts -> Yelling, or Fish + Feet + Shoes -> a Bipedal Fish that still has to swim because of gills, or 5-slot culinary/engineering chains like Flour + Eggs + Sugar + Water + Oven -> Cake), hype the idea, brainstorm how to reach the missing prerequisites, and suggest concrete next steps!
- Return JSON object with "reply" (1-2 rich conversational paragraphs separated by \n\n) and "suggestions" (1-3 combos with "title", "reactantNames" of length 2..${progression?.maxSlots ?: 3}, "recommendedCondition", "reason"). Prefer exact names from the Curated Inventory Slice when giving one-click combos; if pitching a multi-step recipe requiring an uncrafted step, explain clearly in the reason.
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
        room: ForgeRoom,
        activeWorld: WorldProfile,
        interplanetaryUnlocked: Boolean,
        progression: ProgressionSnapshot?,
        sqlHistoryDigest: String,
        excludedResultName: String?,
        isMutationUpdate: Boolean
    ): String {
        val lineageWeight = SynthesisContextBuilder.computeLineageWeight(
            activeEpoch = userContext.activeEpoch,
            chamber = chamber,
            isMutateVariant = isMutationUpdate
        )
        val reactantDesc = reactants.joinToString(" + ") { el ->
            val worldTag = ForgeWorlds.extractWorldTag(el)?.let { " [world:$it]" }.orEmpty()
            val relicTag = if (el.tags.contains("relic") || el.tags.contains("upgrade")) " [ACHIEVEMENT RELIC]" else ""
            val coinedTag = if (el.coinedByPlayer) " [MYTHICAL COINED BY PLAYER]" else ""
            "${el.name} (${el.scaleTier})$worldTag$relicTag$coinedTag"
        }
        val hasRelicUpgrade = reactants.any { it.tags.contains("relic") || it.tags.contains("upgrade") }
        val roomLens = when (room) {
            ForgeRoom.MAIN -> "Room MAIN: open infinite crucible — combine anything across physics, limbs/actions, chemistry, objects, places & concepts."
            ForgeRoom.SOLAR_SYSTEM -> "Room SOLAR SYSTEM: emphasize orbital mechanics, thermal planetary formation (Torrid/Goldilocks/Cryo), moons, asteroids & stars."
            ForgeRoom.CIVILIZATION -> "Room CIVILIZATION (seeded by ${progression?.foundingSentientBeing?.name ?: "Sentient Being"} on ${activeWorld.name}): grow tools, governance, weird laws, culinary/cultural crafts & cities from scratch."
            ForgeRoom.CONCEPTS -> "Room WORDS & CONCEPTS (anchored by Caveman Grunts, Mind & Actions): synthesize gestures, emotions, limbs/actions (Waving, Yelling), jokes, philosophies & sciences."
        }
        val chamberRule = when (chamber) {
            ForgeChamber.MATTER -> "Chamber MATTER: favor physics, subatomic particles, chemistry (Carbon, Nitrogen, Oxygen, Water, Stone, Flour, Sugar, Oven, Architecture), alloys & electronics."
            ForgeChamber.COSMOS -> "Chamber PLANETS: forge distinctive primordial planets (e.g. Earth, Ocean World, Volcanic World, Cryo Moon with scaleTier='planet'), moons, or stars."
            ForgeChamber.LIFE_BIO -> "Chamber LIFE & BIO: evolve step-by-step on ${activeWorld.name}: Proto-Cell -> Plants/Algae, Fish -> Lizard -> Mammal -> Human; plus anatomy/limbs (Hands, Mouth, Feet, Eggs) and Hunting/Farming (scaleTier='life_tech')."
            ForgeChamber.CIVILIZATION -> "Chamber CIVILIZATION on '${activeWorld.name}' (${activeWorld.biomeHint}): forge settlements, societies, governance, weird cultural concepts, culinary multi-step crafts (e.g. Cake), tech & cities adapted to that world (scaleTier='civilization')."
            ForgeChamber.CONSCIOUSNESS -> "Chamber MIND & EMOTION: consciousness, words, actions (Waving, Yelling), feelings, philosophies, bureaucracy, and sensory life (e.g. Human+Oxygen->Breath; scaleTier='consciousness')."
            ForgeChamber.MOVEMENT -> "Chamber MOVEMENT & KINEMATICS: locomotion, limbs in motion (Walking, Bipedal stride), velocity & metric distances in kilometers (km, km/h)."
            ForgeChamber.PARADOX -> "Chamber PARADOX: unstable superheavy elements decay down toward Lead (Pb, 82) with 'decay', or spark wild surreal/mythical emergent leaps ('emerge') like Bipedal Fish in shoes."
        }
        val progressionGateLine = progression?.let {
            if (!it.planetaryCivReady) {
                "\nPROGRESSION EPOCH: ${it.currentEpoch.shortLabel} (${it.currentEpoch.title}). Planetary Civilization is NOT established yet—keep scale realistic before Type I empires (do NOT output futuristic space empires unless Human+Architecture+Subsistence+Planet exist)."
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
        val historyLine = if (lineageWeight >= 35 && sqlHistoryDigest.isNotBlank()) {
            "\nPLAYER HISTORY TELEMETRY:\n$sqlHistoryDigest"
        } else {
            ""
        }
        val mutationLine = if (!excludedResultName.isNullOrBlank()) {
            "\nMUTATE: Must NOT return '$excludedResultName'; pick a genuinely different result."
        } else {
            ""
        }

        return """
AetherForge infinite synthesis:
Inputs (${reactants.size} reactants): $reactantDesc
Condition: ${condition.label} (${condition.shortHint})
$roomLens
$chamberRule$progressionGateLine$upgradeLine$crossWorldLine
PLAYER UNIVERSE PROFILE:
${userContext.toPromptBlock(lineageWeight)}$historyLine$mutationLine

SYNTHESIS PHILOSOPHY:
1. Science & Math Core: Ground physics, atomic, molecular, biological & metric km reactions in real science and SI units (km, km/h, K, MeV).
2. Anything Goes + Actions & Limbs: Every combination MUST yield something meaningful—from particles, anatomy/limbs (Hands, Mouth, Feet), and everyday actions (Hands+Being->Waving, Mouth+Caveman Grunts->Yelling) to multi-step culinary/tech recipes (Flour+Eggs+Sugar+Water+Oven->Cake) or weird concepts (Fish+Feet+Shoes->Bipedal Fish who still has to swim because of gills!).
3. Real-World Name vs Mythical Coinage: Set "isRealWorldConcept"=true for anything that already exists in real life (keep its true real-world name, e.g. 'Water', 'Cake', 'Waving', 'State of Florida'). Set "isRealWorldConcept"=false ONLY for brand-new mythical, whimsical, or never-before-existed concepts (e.g. 'Bipedal Fish', 'Chrono-Toast') so the player can coin a custom name.
4. Hitchhiker's Guide Wit: Keep names crisp (1-3 words max) and write lore with dry, deadpan cosmic humor when pairs are weird or cross-domain.

Return JSON object with keys:
- "name": 1-3 crisp words ONLY.
- "symbol": short formula/symbol (e.g. "H₂O", "km", "Pb-82", "🐟👟").
- "emoji": single emoji.
- "scaleTier": one of ${ScaleTier.entries.joinToString(",") { it.id }}.
- "direction": "ascend", "decay", or "emerge".
- "lore": 1 short paragraph (1-2 sentences, <= 170 chars) clearly defining what formed and why.
- "byproduct": optional 1-2 word secondary output or "".
- "chain": optional arrow cascade like "Ds-271 -> Ra -> Lead (82)" or "".
- "topic": 1 lowercase thematic tag (e.g. "fusion", "action", "limb", "food", "paradox").
- "isRealWorldConcept": boolean (true for real existing concepts, false ONLY for brand-new mythical/never-existed inventions).
- "detectorCharge": "positive", "neutral", or "negative".
- "detectorMass": "light", "medium", or "heavy".
- "showerIntensity": number in 0.2..1.0.
        """.trimIndent()
    }

    private fun parseFlatSynthesisJson(
        rawJson: String,
        chamber: ForgeChamber,
        condition: ForgeCondition,
        reactantCount: Int,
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
        val isRealWorld = root.optBoolean("isRealWorldConcept", true)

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
            if (!isRealWorld) add("mythical")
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

        val slug = ForgeIds.slugify(name)
        val primary = SynthesizedItemDraft(
            slug = slug,
            name = name,
            symbolOrFormula = symbol,
            emoji = emoji,
            scaleTier = scale,
            lore = lore,
            tags = finalTags,
            isRealWorldConcept = isRealWorld
        )

        val fallbackTelemetry = DetectorTelemetry.deterministicFor(
            slug = slug,
            direction = direction,
            condition = condition,
            reactantCount = reactantCount
        )
        val parsedTelemetry = DetectorTelemetry(
            charge = if (root.has("detectorCharge")) DetectorCharge.fromId(root.optString("detectorCharge")) else fallbackTelemetry.charge,
            massClass = if (root.has("detectorMass")) DetectorMassClass.fromId(root.optString("detectorMass")) else fallbackTelemetry.massClass,
            showerIntensity = if (root.has("showerIntensity")) {
                root.optDouble("showerIntensity", fallbackTelemetry.showerIntensity.toDouble()).toFloat().coerceIn(0.2f, 1.0f)
            } else {
                fallbackTelemetry.showerIntensity
            },
            primarySlugSeed = fallbackTelemetry.primarySlugSeed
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
                    tags = listOf("byproduct"),
                    isRealWorldConcept = true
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
            reactionExplanation = lore,
            detectorTelemetry = parsedTelemetry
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
