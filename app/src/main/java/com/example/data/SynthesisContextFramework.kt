package com.example.data

import com.example.model.ThematicLens
import com.example.model.UserUniverse
import java.util.Calendar
import java.util.Locale

/**
 * Structured personalization context derived from a player's Google profile seed,
 * chosen Cosmic Lens, self-reported interests, rolling craft trajectory, and device context.
 * Passed to Gemini so every player's reactions evolve along a distinct universe branch.
 */
data class SynthesisUserContext(
    val universeSeed: Long,
    val displayName: String,
    val thematicLens: ThematicLens,
    val customInterests: String,
    val discoveryCount: Long,
    val uniqueCount: Long,
    val coinedCount: Long,
    val activeEpoch: Int,
    val recentDiscoveries: List<String>,
    val emergentTags: List<String>,
    val unlockedCorners: Set<String>,
    val localDayPhase: String,
    val regionName: String
) {
    fun toPromptBlock(): String {
        val historyText = recentDiscoveries.takeLast(12).joinToString(", ")
            .ifBlank { "Big Bang starter particles only" }
        val tagsText = emergentTags.take(8).joinToString(", ")
            .ifBlank { "primordial, physics" }
        val interestsText = customInterests.trim()
            .ifBlank { "general science & cosmic discovery" }
        val cornersText = if (unlockedCorners.isEmpty()) {
            "none yet"
        } else {
            unlockedCorners.joinToString(", ")
        }

        return """
            - Universe Seed: #$universeSeed (deterministic divergence anchor for this account)
            - Explorer Persona: ${displayName.ifBlank { "Cosmic Explorer" }} (Epoch $activeEpoch | Finds: $discoveryCount | Unique: $uniqueCount | Coined: $coinedCount)
            - Cosmic Lens: ${thematicLens.label} (${thematicLens.description})
            - Player Interests: $interestsText
            - Unlocked Corner Milestones: $cornersText
            - Recent Discoveries & Coined Trajectory: $historyText
            - Emergent Themes So Far: $tagsText
            - Temporal/Locale Flavor: $localDayPhase in $regionName
        """.trimIndent()
    }
}

object SynthesisContextBuilder {
    fun fromUniverse(universe: UserUniverse): SynthesisUserContext {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val dayPhase = when (hour) {
            in 5..11 -> "morning"
            in 12..17 -> "afternoon"
            in 18..22 -> "evening"
            else -> "deep night"
        }
        val region = Locale.getDefault().displayCountry.ifBlank { "Earth" }
        return SynthesisUserContext(
            universeSeed = universe.universeSeed,
            displayName = universe.displayName,
            thematicLens = ThematicLens.fromId(universe.thematicLens),
            customInterests = universe.customInterests,
            discoveryCount = universe.discoveryCount,
            uniqueCount = universe.uniqueCount,
            coinedCount = universe.coinedCount,
            activeEpoch = universe.activeEpoch,
            recentDiscoveries = universe.recentElementNames,
            emergentTags = universe.dominantTags,
            unlockedCorners = universe.unlockedCorners.toSet(),
            localDayPhase = dayPhase,
            regionName = region
        )
    }
}
