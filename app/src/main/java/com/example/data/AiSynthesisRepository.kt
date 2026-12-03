package com.example.data

import android.util.Log
import com.example.model.CivilizationCradleEvaluator
import com.example.model.CivilizationCradleState
import com.example.model.CompanionComboSuggestion
import com.example.model.CompanionResponse
import com.example.model.CornerAnchor
import com.example.model.DetectorCharge
import com.example.model.DetectorMassClass
import com.example.model.DetectorTelemetry
import com.example.model.DiscoveredElement
import com.example.model.DynamicAchievement
import com.example.model.EnrichedElement
import com.example.model.ForgeChamber
import com.example.model.ForgeCondition
import com.example.model.ForgeIds
import com.example.model.ForgeRoom
import com.example.model.ForgeWorlds
import com.example.model.PhilosophicalRelicEvaluator
import com.example.model.ProgressionSnapshot
import com.example.model.ReactionAnimationType
import com.example.model.ReactionChoreographyEvaluator
import com.example.model.ReactionDirection
import com.example.model.RoomCatalyst
import com.example.model.ScaleTier
import com.example.model.ScpFieldDossier
import com.example.model.SolarSystemState
import com.example.model.SynthesisDraft
import com.example.model.SynthesizedItemDraft
import com.example.model.UserUniverse
import com.example.model.WorldProfile
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiSynthesisRepo"

class AiSynthesisRepository {

    // Compact schema: 1-3 word name FIRST for instant streaming feedback; telemetry & choreography computed in 0ms locally
    private val synthesisSchema = Schema.obj(
        properties = mapOf(
            "name" to Schema.string(
                description = "1-3 crisp words naming what formed (e.g. 'Water', 'Breath', 'Ocean World', 'Lead')."
            ),
            "symbol" to Schema.string(
                description = "Compact symbol or formula (e.g. 'H₂O', 'Pb', '⚡')."
            ),
            "emoji" to Schema.string(description = "Single emoji."),
            "scaleTier" to Schema.enumeration(
                values = ScaleTier.entries.map { it.id },
                description = "Category tier."
            ),
            "direction" to Schema.enumeration(
                values = listOf("ascend", "decay", "emerge"),
                description = "'ascend' = build up, 'decay' = split down, 'emerge' = lateral shift."
            ),
            "lore" to Schema.string(
                description = "1 crisp sentence (<= 135 chars) explaining what formed and why."
            ),
            "byproduct" to Schema.string(
                description = "Optional 1-2 word byproduct or ''."
            ),
            "topic" to Schema.string(
                description = "1 lowercase tag (e.g. 'fusion', 'ocean', 'action', 'limb', 'food', 'star')."
            ),
            "isRealWorldConcept" to Schema.boolean(
                description = "True if exists in real life (Water, Cake, Waving, State of Florida). False ONLY for brand-new mythical inventions (Bipedal Fish)."
            ),
            "novaNote" to Schema.string(
                description = "1 short deadpan/playful Nova sentence (<= 100 chars)."
            )
        ),
        optionalProperties = listOf("byproduct", "novaNote")
    )

    private val scpDossierSchema = Schema.obj(
        properties = mapOf(
            "containmentClass" to Schema.enumeration(
                values = listOf("SAFE", "EUCLID", "KETER", "THAUMIEL", "VERIFIED"),
                description = "Bureau containment classification."
            ),
            "observationProtocols" to Schema.string(
                description = "Page 1: Concise Bureau containment & handling procedures (2-3 sentences)."
            ),
            "redactedTelemetry" to Schema.string(
                description = "Page 1: Physical/anomalous measurements with partial [REDACTED] lab telemetry."
            ),
            "interceptedLog" to Schema.string(
                description = "Page 2: Short funny or eerie intercepted rover, citizen, or Nova Bureau transcript (3-4 sentences)."
            ),
            "isAnomaly" to Schema.boolean(
                description = "True if the subject exhibits paradoxical or cross-domain anomalous traits."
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

    private fun synthesisConfig(level: ThinkingLevel, maxTokens: Int = 1024) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = synthesisSchema
        maxOutputTokens = maxTokens
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val plainJsonSynthesisConfig = generationConfig {
        responseMimeType = "application/json"
        maxOutputTokens = 1024
        thinkingConfig = thinkingConfig {
            thinkingLevel = ThinkingLevel.MINIMAL
        }
    }

    private fun companionConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = companionSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val plainJsonCompanionConfig = generationConfig {
        responseMimeType = "application/json"
        maxOutputTokens = 2048
        thinkingConfig = thinkingConfig {
            thinkingLevel = ThinkingLevel.MINIMAL
        }
    }

    private fun scpDossierConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = scpDossierSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private fun achievementConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = dynamicAchievementSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    // Latency-sensitive base synthesis uses ultra-fast gemini-3.5-flash-lite (MINIMAL) first,
    // failing over to gemini-4-hydrogen (LOW) on transient availability issues.
    private val primarySynthesisModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = synthesisConfig(ThinkingLevel.MINIMAL, maxTokens = 1024)
        )
    }

    private val fallbackSynthesisModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = synthesisConfig(ThinkingLevel.LOW, maxTokens = 2048)
        )
    }

    private val bareFallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = plainJsonSynthesisConfig
        )
    }

    fun warmUpSynthesisModel() {
        runCatching { primarySynthesisModel }
    }

    private val companionPrimaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = companionConfig(ThinkingLevel.LOW)
        )
    }

    private val companionFallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = companionConfig(ThinkingLevel.MINIMAL)
        )
    }

    private val companionBareModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = plainJsonCompanionConfig
        )
    }

    private val scpPrimaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = scpDossierConfig(ThinkingLevel.LOW)
        )
    }

    private val scpFallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = scpDossierConfig(ThinkingLevel.MINIMAL)
        )
    }

    private val achievementPrimaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = achievementConfig(ThinkingLevel.LOW)
        )
    }

    private val achievementFallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = achievementConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || Regex("\\b(?:400|401|403)\\b").containsMatchIn(msg)) {
                return false
            }
            return Regex("\\b(?:429|503|504)\\b").containsMatchIn(msg) ||
                listOf("unavailable", "overloaded", "high demand", "quota", "rate limit", "deadline exceeded")
                    .any { it in msg }
        }
        return false
    }

    private suspend fun executeStreamingWithFallbacks(
        prompt: String,
        attempts: List<Pair<GenerativeModel, Long>>,
        onStreamDelta: ((String) -> Unit)? = null
    ): String {
        var lastError: Throwable? = null
        for ((index, pair) in attempts.withIndex()) {
            val (generativeModel, timeoutMs) = pair
            try {
                val text = withContext(Dispatchers.IO) {
                    withTimeout(timeoutMs) {
                        val buffer = StringBuilder()
                        generativeModel.generateContentStream(prompt).collect { chunk ->
                            val delta = chunk.text
                            if (!delta.isNullOrEmpty()) {
                                buffer.append(delta)
                                onStreamDelta?.invoke(buffer.toString())
                            }
                        }
                        buffer.toString().trim()
                    }
                }
                if (text.isNotEmpty()) {
                    return text
                }
                lastError = IllegalStateException("Attempt ${index + 1} returned empty text.")
            } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
                currentCoroutineContext().ensureActive()
                Log.w(TAG, "AI attempt ${index + 1} timed out after ${timeoutMs}ms", e)
                lastError = e
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val rootCause = generateSequence(e as Throwable) { it.cause }.lastOrNull()
                Log.w(
                    TAG,
                    "AI attempt ${index + 1} failed: ${e::class.java.simpleName}: ${e.message} | rootCause=${rootCause?.javaClass?.name}: ${rootCause?.message}",
                    e
                )
                if (!isTransientAiFailure(e) && index == 0) {
                    // Fail fast on App Check / 400/403 unless a schema-less JSON fallback might help parse issues
                    val msg = e.message.orEmpty().lowercase()
                    if ("app check" in msg || Regex("\\b(?:401|403)\\b").containsMatchIn(msg)) {
                        throw e
                    }
                }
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
        catalyst: RoomCatalyst = RoomCatalyst.fromLegacyCondition(condition, room),
        solarSystemState: SolarSystemState? = null,
        civilizationCradle: CivilizationCradleState? = null,
        equippedRelic: DiscoveredElement? = null,
        onPartialName: ((String) -> Unit)? = null
    ): Result<SynthesisDraft> {
        return try {
            onPartialName?.invoke("Synthesizing in ${room.label}...")
            val userContext = SynthesisContextBuilder.fromUniverse(universe)
            val prompt = buildFastSynthesisPrompt(
                reactants = reactants,
                condition = condition,
                catalyst = catalyst,
                userContext = userContext,
                chamber = chamber,
                room = room,
                activeWorld = activeWorld,
                interplanetaryUnlocked = interplanetaryUnlocked,
                progression = progression,
                solarSystemState = solarSystemState,
                civilizationCradle = civilizationCradle,
                equippedRelic = equippedRelic,
                sqlHistoryDigest = sqlHistoryDigest,
                excludedResultName = excludedResultName,
                isMutationUpdate = isMutationUpdate
            )
            var lastEmittedName = ""
            val nameRegex = Regex("\"name\"\\s*:\\s*\"([^\"]{2,36})\"")
            val rawJson = executeStreamingWithFallbacks(
                prompt = prompt,
                attempts = listOf(
                    primarySynthesisModel to 12_000L,
                    fallbackSynthesisModel to 20_000L,
                    bareFallbackModel to 15_000L
                ),
                onStreamDelta = { partial ->
                    val match = nameRegex.find(partial)?.groupValues?.getOrNull(1)?.trim()
                    if (!match.isNullOrBlank() && match != lastEmittedName) {
                        lastEmittedName = match
                        onPartialName?.invoke(match)
                    }
                }
            )
            Result.success(
                parseFlatSynthesisJson(
                    rawJson = rawJson,
                    reactants = reactants,
                    chamber = chamber,
                    room = room,
                    condition = condition,
                    catalyst = catalyst,
                    reactantCount = reactants.size,
                    activeWorld = activeWorld
                )
            )
        } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
            Log.e(TAG, "Synthesis timed out", e)
            Result.failure(IllegalStateException("Reaction timed out. Please retry."))
        } catch (e: CancellationException) {
            throw e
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

            val rawJson = executeStreamingWithFallbacks(
                prompt = prompt,
                attempts = listOf(
                    companionPrimaryModel to 22_000L,
                    companionFallbackModel to 30_000L,
                    companionBareModel to 25_000L
                )
            )
            Result.success(parseCompanionJson(rawJson))
        } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
            Log.e(TAG, "Companion request timed out", e)
            Result.failure(IllegalStateException("Lab Companion timed out. Please retry."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Companion request failed", e)
            Result.failure(e)
        }
    }

    suspend fun generateScpFieldDossier(
        element: EnrichedElement,
        universeSeed: Long,
        activeWorld: WorldProfile,
        reactantHint: String
    ): Result<ScpFieldDossier> {
        return try {
            val prompt = """
Project Aether // Bureau Containment Archive (Seed #$universeSeed):
Compile a classified 2-page SCP-style Research File for discovered item '${element.element.name}' (${element.element.symbolOrFormula}, tier=${element.element.scaleTier}).
Lore: ${element.element.lore}
Lineage: $reactantHint | Active World: ${activeWorld.name}
Keep tone scientific, deadpan, and PG-13:
- containmentClass: SAFE, EUCLID, KETER, THAUMIEL, or VERIFIED
- observationProtocols: Page 1 concise Bureau handling rules (2-3 crisp sentences).
- redactedTelemetry: Page 1 anomalous sensor stats with subtle [REDACTED] metrics.
- interceptedLog: Page 2 short intercepted Rover/Citizen/Nova audio or memo transcript (3-4 sentences).
- isAnomaly: boolean
            """.trimIndent()
            val rawJson = executeStreamingWithFallbacks(
                prompt = prompt,
                attempts = listOf(
                    scpPrimaryModel to 22_000L,
                    scpFallbackModel to 30_000L
                )
            )
            Result.success(parseScpDossierJson(rawJson, element))
        } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
            Log.e(TAG, "SCP dossier request timed out", e)
            Result.failure(IllegalStateException("Dossier declassification timed out."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "SCP dossier generation failed", e)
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
                withTimeout(8_000L) {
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

            val rawJson = executeStreamingWithFallbacks(
                prompt = prompt,
                attempts = listOf(
                    achievementPrimaryModel to 14_000L,
                    achievementFallbackModel to 18_000L
                )
            )
            Result.success(parseDynamicAchievementJson(rawJson, resultElement, comboKey))
        } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
            Result.success(null)
        } catch (e: CancellationException) {
            throw e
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
        catalyst: RoomCatalyst,
        userContext: SynthesisUserContext,
        chamber: ForgeChamber,
        room: ForgeRoom,
        activeWorld: WorldProfile,
        interplanetaryUnlocked: Boolean,
        progression: ProgressionSnapshot?,
        solarSystemState: SolarSystemState?,
        civilizationCradle: CivilizationCradleState?,
        equippedRelic: DiscoveredElement?,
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
            val worldTag = ForgeWorlds.extractWorldTag(el)?.let { "[$it]" }.orEmpty()
            val relicTag = if (el.tags.contains("relic") || el.tags.contains("upgrade")) "[RELIC]" else ""
            val coinedTag = if (el.coinedByPlayer) "[COINED]" else ""
            "${el.name}(${el.scaleTier})$worldTag$relicTag$coinedTag"
        }
        val hasRelicUpgrade = reactants.any { it.tags.contains("relic") || it.tags.contains("upgrade") }
        val roomLens = when (room) {
            ForgeRoom.MAIN -> "Room LAB: open physics, chemistry, limbs/actions, places & concepts."
            ForgeRoom.SOLAR_SYSTEM -> {
                val shield = if (solarSystemState?.shieldedBiosphere == true) "Shielded(${solarSystemState.shieldSources.joinToString(",")})" else "Unshielded"
                "Room SOLAR($shield): orbital mechanics, Torrid/Goldilocks/Cryo worlds, moons, mag-fields & stars."
            }
            ForgeRoom.CIVILIZATION -> {
                val species = civilizationCradle?.foundingSpeciesName ?: progression?.foundingSentientBeing?.name ?: "Being"
                val prematureGov = civilizationCradle != null &&
                    CivilizationCradleEvaluator.isPrematureGovernanceAttempt(reactants, catalyst, civilizationCradle)
                val govWarn = if (prematureGov) " RULE: Governance before Subsistence+Shelter -> return humorous 'Anarchy'!" else ""
                "Room CIV($species on ${activeWorld.name}): tools, subsistence, culture, cities.$govWarn"
            }
            ForgeRoom.CONCEPTS -> {
                val hasGrunts = reactants.any { it.slug == "caveman_grunts" }
                val abstractCount = reactants.count { PhilosophicalRelicEvaluator.isAbstractConcept(it) }
                val special = when {
                    hasGrunts -> " Grunts+object->pure concept(topic='concept')."
                    abstractCount >= 2 -> " 2 abstract concepts->Philosophical Relic/Doctrine(scaleTier='consciousness',topic='philosophical_relic')."
                    else -> ""
                }
                "Room WORDS: gestures, emotions, limbs/actions, wit & philosophy.$special"
            }
        }
        val chamberRule = when (chamber) {
            ForgeChamber.MATTER -> "Chamber MATTER: particles, chemistry, food, alloys & matter."
            ForgeChamber.COSMOS -> "Chamber PLANETS: planets(scaleTier='planet'), moons, stars."
            ForgeChamber.LIFE_BIO -> "Chamber LIFE(${activeWorld.name}): biology, limbs(Hands,Mouth,Feet), creatures, farming."
            ForgeChamber.CIVILIZATION -> "Chamber CIV(${activeWorld.name}): settlements, crafts, culture(scaleTier='civilization')."
            ForgeChamber.CONSCIOUSNESS -> "Chamber MIND: words, actions(Waving,Yelling), emotions, logic(scaleTier='consciousness')."
            ForgeChamber.MOVEMENT -> "Chamber MOVEMENT: locomotion, velocity & km metrics."
            ForgeChamber.PARADOX -> "Chamber PARADOX: decay toward Lead-82 or surreal leaps(Bipedal Fish)."
        }
        val extra = buildString {
            if (room == ForgeRoom.MAIN && equippedRelic != null) {
                append("\nEquipped 5th-slot Relic: '${equippedRelic.name}' — bend outcome subtly through it.")
            }
            if (progression != null && !progression.planetaryCivReady) {
                append("\nEpoch ${progression.currentEpoch.shortLabel}: keep pre-Type-I realistic scale.")
            }
            if (hasRelicUpgrade) append("\nRelic Upgrade active: refine paired item.")
            if (interplanetaryUnlocked) append("\nInterplanetary fusion active.")
            if (lineageWeight >= 45 && sqlHistoryDigest.isNotBlank()) {
                append("\nHistory: ${sqlHistoryDigest.take(120)}")
            }
            if (!excludedResultName.isNullOrBlank()) {
                append("\nMUTATE: Must NOT return '$excludedResultName'.")
            }
        }

        return """
Synthesize AetherForge combo -> crisp JSON.
Inputs: $reactantDesc | Catalyst: ${catalyst.label} (${catalyst.promptDirective})
$roomLens | $chamberRule$extra
Lens: ${userContext.thematicLens.label}${userContext.customInterests.takeIf { it.isNotBlank() }?.let { " ($it)" }.orEmpty()}
Rules: Real-world items keep real names (isRealWorldConcept=true: Water, Cake, Waving, Florida). Brand-new mythical inventions get isRealWorldConcept=false (Bipedal Fish, Chrono-Toast). Include dry Hitchhiker's wit in novaNote & lore.
        """.trimIndent()
    }

    private fun parseFlatSynthesisJson(
        rawJson: String,
        reactants: List<DiscoveredElement>,
        chamber: ForgeChamber,
        room: ForgeRoom,
        condition: ForgeCondition,
        catalyst: RoomCatalyst,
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

        val isRelicMint = room == ForgeRoom.CONCEPTS &&
            reactants.count { PhilosophicalRelicEvaluator.isAbstractConcept(it) } >= 2

        val baseTags = buildList {
            if (topicTag.isNotBlank()) add(topicTag)
            if (isRelicMint || topicTag == "philosophical_relic") {
                add("philosophical_relic")
                add("relic")
            }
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

        val parsedAnim = ReactionAnimationType.fromId(root.optString("animationType", ""))
            ?: ReactionChoreographyEvaluator.classify(
                reactants = reactants,
                catalyst = catalyst,
                room = room,
                resultScale = scale,
                direction = direction
            )
        val novaNote = root.optString("novaNote", "").trim().take(160)
            .ifBlank { "Logged $name under ${catalyst.label}; Bureau sensors remain mildly astonished." }

        return SynthesisDraft(
            primary = primary,
            byproducts = byproducts,
            chainSteps = chainSteps,
            reactionDirection = direction,
            reactionExplanation = lore,
            detectorTelemetry = parsedTelemetry,
            animationType = parsedAnim,
            novaNote = novaNote,
            bucketTag = topicTag.takeIf { it.isNotBlank() }
        )
    }

    private fun parseScpDossierJson(rawJson: String, element: EnrichedElement): ScpFieldDossier {
        val clean = extractJsonObject(rawJson)
        val root = JSONObject(clean)
        return ScpFieldDossier(
            slug = element.element.slug,
            elementName = element.element.name,
            containmentClass = root.optString("containmentClass", "EUCLID").trim().uppercase().take(16),
            observationProtocols = root.optString(
                "observationProtocols",
                "Maintain standard Observatory-09 observation distance while cataloging ${element.element.name}."
            ).trim().take(420),
            redactedTelemetry = root.optString(
                "redactedTelemetry",
                "Spectral signature: ${element.element.symbolOrFormula.ifBlank { "NOMINAL" }} | Anomaly drift: [REDACTED]"
            ).trim().take(420),
            interceptedLog = root.optString(
                "interceptedLog",
                "NOVA-LOG: Specimen '${element.element.name}' politely refused to stay inside its petri dish and filed a zoning variance."
            ).trim().take(520),
            isAnomaly = root.optBoolean("isAnomaly", element.isPurpleMythical),
            generatedByModel = "gemini-4-hydrogen"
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
