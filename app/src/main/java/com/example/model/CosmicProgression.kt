package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.EmeraldNebula
import com.example.ui.theme.IonCyan
import com.example.ui.theme.ScaleCivilizationColor
import com.example.ui.theme.ScaleConsciousnessColor
import com.example.ui.theme.ScaleLifeTechColor
import com.example.ui.theme.ScalePlanetColor

enum class CosmicEpoch(
    val level: Int,
    val shortLabel: String,
    val title: String,
    val subtitle: String,
    val maxSlots: Int,
    val unlockedChambers: Set<ForgeChamber>,
    val emoji: String,
    val accent: Color
) {
    PRIMORDIAL_MATTER(
        level = 1,
        shortLabel = "Epoch I",
        title = "Primordial Matter",
        subtitle = "Collide quarks, atoms & basic molecules (CHON seeds)",
        maxSlots = 2,
        unlockedChambers = setOf(ForgeChamber.MATTER, ForgeChamber.PARADOX),
        emoji = "⚛️",
        accent = IonCyan
    ),
    PLANETARY_ACCRETION(
        level = 2,
        shortLabel = "Epoch II",
        title = "Primordial Planetary Stuff",
        subtitle = "Unlocks 3-Slot Crucible & Planets Chamber to accrete Earth/Worlds",
        maxSlots = 3,
        unlockedChambers = setOf(ForgeChamber.MATTER, ForgeChamber.COSMOS, ForgeChamber.PARADOX),
        emoji = "🪐",
        accent = ScalePlanetColor
    ),
    BIOSPHERE_EVOLUTION(
        level = 3,
        shortLabel = "Epoch III",
        title = "Biosphere & Evolution",
        subtitle = "Unlocks 4-Slot Crucible (CHON), Life & Bio + Movement (km)",
        maxSlots = 4,
        unlockedChambers = setOf(
            ForgeChamber.MATTER,
            ForgeChamber.COSMOS,
            ForgeChamber.LIFE_BIO,
            ForgeChamber.MOVEMENT,
            ForgeChamber.PARADOX
        ),
        emoji = "🧬",
        accent = ScaleLifeTechColor
    ),
    BEINGS_ARCHITECTURE(
        level = 4,
        shortLabel = "Epoch IV",
        title = "Beings, Subsistence & Architecture",
        subtitle = "Unlocks 5-Slot Crucible & Mind — craft Human, Hunting, Farming & Architecture",
        maxSlots = 5,
        unlockedChambers = setOf(
            ForgeChamber.MATTER,
            ForgeChamber.COSMOS,
            ForgeChamber.LIFE_BIO,
            ForgeChamber.CONSCIOUSNESS,
            ForgeChamber.MOVEMENT,
            ForgeChamber.PARADOX
        ),
        emoji = "🏗️",
        accent = ScaleConsciousnessColor
    ),
    PLANETARY_CIVILIZATION(
        level = 5,
        shortLabel = "Epoch V",
        title = "Planetary Civilization",
        subtitle = "Type I+ Mastery: Planet + Plants + Animals + Human + Hunt/Farm + Architecture",
        maxSlots = 5,
        unlockedChambers = ForgeChamber.entries.toSet(),
        emoji = "🌍",
        accent = ScaleCivilizationColor
    );

    companion object {
        fun minimumEpochForChamber(chamber: ForgeChamber): CosmicEpoch =
            entries.firstOrNull { chamber in it.unlockedChambers } ?: PLANETARY_CIVILIZATION

        fun minimumEpochForSlots(slotCount: Int): CosmicEpoch =
            entries.firstOrNull { it.maxSlots >= slotCount } ?: BEINGS_ARCHITECTURE
    }
}

data class CivilizationPillar(
    val id: String,
    val label: String,
    val emoji: String,
    val hint: String,
    val met: Boolean
)

data class EpochRequirement(
    val label: String,
    val currentText: String,
    val met: Boolean
)

data class ProgressionSnapshot(
    val currentEpoch: CosmicEpoch,
    val nextEpoch: CosmicEpoch?,
    val maxSlots: Int,
    val nonStarterCount: Int,
    val uncommonPlusCount: Int,
    val rarePlusCount: Int,
    val mythicOrUniqueCount: Int,
    val forgedPlanetCount: Int,
    val hasPlanet: Boolean,
    val hasPlant: Boolean,
    val hasAnimal: Boolean,
    val hasHuman: Boolean,
    val hasSubsistence: Boolean,
    val hasArchitecture: Boolean,
    val planetaryCivReady: Boolean,
    val solarSystemUnlocked: Boolean = false,
    val civilizationUnlocked: Boolean = false,
    val conceptsUnlocked: Boolean = false,
    val foundingSentientBeing: DiscoveredElement? = null,
    val hasCavemanGrunts: Boolean = false,
    val shouldAutoGrantCavemanGrunts: Boolean = false,
    val solarSystemState: SolarSystemState = SolarSystemEvaluator.evaluate(emptyList()),
    val pillars: List<CivilizationPillar>,
    val nextEpochRequirements: List<EpochRequirement>,
    val nextStepPrompt: String
) {
    fun unlockedRooms(): Set<ForgeRoom> = buildSet {
        add(ForgeRoom.MAIN)
        if (solarSystemUnlocked) add(ForgeRoom.SOLAR_SYSTEM)
        if (civilizationUnlocked) add(ForgeRoom.CIVILIZATION)
        if (conceptsUnlocked) add(ForgeRoom.CONCEPTS)
    }

    fun isRoomUnlocked(room: ForgeRoom): Boolean = when (room) {
        ForgeRoom.MAIN -> true
        ForgeRoom.SOLAR_SYSTEM -> solarSystemUnlocked
        ForgeRoom.CIVILIZATION -> civilizationUnlocked
        ForgeRoom.CONCEPTS -> conceptsUnlocked
    }
}

object CosmicProgressionEvaluator {

    private val plantKeywords = listOf(
        "plant", "flora", "algae", "moss", "fern", "tree", "forest", "grass",
        "seed", "crop", "wheat", "grain", "kelp", "fungus", "mushroom"
    )
    private val animalKeywords = listOf(
        "animal", "fauna", "fish", "lizard", "reptile", "amphibian", "mammal",
        "bird", "beast", "creature", "wolf", "deer", "horse", "whale", "insect",
        "tetrapod", "trilobite"
    )
    private val sentientKeywords = listOf(
        "human", "humanoid", "sentient", "sapient", "homo_sapiens", "mankind",
        "person", "humankind", "settler", "explorer", "villager", "farmer",
        "hunter", "citizen", "bipedal", "alien", "extraterrestrial", "android",
        "cyborg", "synth", "robot_mind", "ai_being", "neanderthal", "hominid",
        "mind", "telepath", "philosopher", "poet", "wizard"
    )
    private val conceptLanguageKeywords = listOf(
        "grunt", "caveman_grunts", "language", "word", "words", "speech",
        "concept", "feeling", "emotion", "thought", "idea", "philosophy",
        "logic", "math", "mathematics", "joke", "humor", "yelling", "waving",
        "communication", "breath", "consciousness", "mind", "gesture"
    )
    private val subsistenceKeywords = listOf(
        "hunting", "hunt", "farming", "farm", "agriculture", "harvest", "foraging",
        "forage", "herding", "husbandry", "domestication", "irrigation", "fishing"
    )
    private val architectureKeywords = listOf(
        "architecture", "building", "shelter", "house", "hut", "temple", "city",
        "settlement", "village", "bridge", "aqueduct", "masonry", "tower",
        "fortress", "dome", "brick", "road"
    )

    private fun matchesKeywords(element: DiscoveredElement, keywords: List<String>): Boolean {
        val slug = element.slug.lowercase()
        val name = element.name.lowercase()
        val tags = element.tags.map { it.lowercase() }
        return keywords.any { kw ->
            slug.contains(kw) || name.contains(kw) || tags.any { it.contains(kw) }
        }
    }

    fun evaluate(
        elements: List<EnrichedElement>,
        recipes: List<CraftRecipe>
    ): ProgressionSnapshot {
        val nonStarters = elements.filterNot { it.element.starter }
        val nonStarterCount = nonStarters.size

        val uncommonPlusCount = nonStarters.count {
            it.rarity == RarityTier.UNCOMMON ||
                it.rarity == RarityTier.RARE ||
                it.rarity == RarityTier.MYTHIC ||
                it.rarity == RarityTier.UNIQUE
        }
        val rarePlusCount = nonStarters.count {
            it.rarity == RarityTier.RARE ||
                it.rarity == RarityTier.MYTHIC ||
                it.rarity == RarityTier.UNIQUE
        }
        val mythicOrUniqueCount = nonStarters.count {
            it.rarity == RarityTier.MYTHIC ||
                it.rarity == RarityTier.UNIQUE
        }

        val forgedPlanets = elements.filter { it.scale == ScaleTier.PLANET }
        val forgedPlanetCount = forgedPlanets.size
        val hasPlanet = forgedPlanetCount >= 1
        val solarSystemState = SolarSystemEvaluator.evaluate(elements)

        val hasPlant = nonStarters.any { matchesKeywords(it.element, plantKeywords) }
        val hasAnimal = nonStarters.any { matchesKeywords(it.element, animalKeywords) }
        val foundingSentientBeing = nonStarters.firstOrNull {
            matchesKeywords(it.element, sentientKeywords) ||
                (it.scale == ScaleTier.CONSCIOUSNESS && it.element.tags.any { tag ->
                    tag.contains("being", ignoreCase = true) || tag.contains("sentient", ignoreCase = true)
                })
        }?.element
        val hasHuman = foundingSentientBeing != null
        val hasSubsistence = nonStarters.any { matchesKeywords(it.element, subsistenceKeywords) }
        val hasArchitecture = nonStarters.any { matchesKeywords(it.element, architectureKeywords) }
        val hasConceptOrLanguage = nonStarters.any {
            it.scale == ScaleTier.CONSCIOUSNESS || matchesKeywords(it.element, conceptLanguageKeywords)
        }
        val hasCavemanGrunts = elements.any {
            it.element.slug == "caveman_grunts" || it.element.name.equals("Caveman Grunts", ignoreCase = true)
        }

        // Balanced Dual-Gate Rules: Count Gate AND Rarity Quota Gate (+ Physical/Bio Pillars)
        val epoch2Ready = nonStarterCount >= 4 && uncommonPlusCount >= 1
        val epoch3Ready = epoch2Ready && hasPlanet && nonStarterCount >= 8 && uncommonPlusCount >= 2
        val epoch4Ready = epoch3Ready &&
            hasPlant &&
            hasAnimal &&
            nonStarterCount >= 12 &&
            uncommonPlusCount >= 4 &&
            rarePlusCount >= 1
        val planetaryCivReady = epoch4Ready &&
            hasHuman &&
            hasSubsistence &&
            hasArchitecture &&
            nonStarterCount >= 16 &&
            (rarePlusCount >= 2 || mythicOrUniqueCount >= 1)

        val solarSystemUnlocked = epoch2Ready || solarSystemState.hasStar || hasPlanet
        val civilizationUnlocked = planetaryCivReady ||
            (foundingSentientBeing != null && (hasPlanet || solarSystemState.biosphereIgnited))
        val conceptsUnlocked = foundingSentientBeing != null ||
            hasConceptOrLanguage ||
            epoch3Ready
        val shouldAutoGrantCavemanGrunts = conceptsUnlocked && !hasCavemanGrunts

        val currentEpoch = when {
            planetaryCivReady -> CosmicEpoch.PLANETARY_CIVILIZATION
            epoch4Ready -> CosmicEpoch.BEINGS_ARCHITECTURE
            epoch3Ready -> CosmicEpoch.BIOSPHERE_EVOLUTION
            epoch2Ready -> CosmicEpoch.PLANETARY_ACCRETION
            else -> CosmicEpoch.PRIMORDIAL_MATTER
        }

        val nextEpoch = CosmicEpoch.entries.getOrNull(currentEpoch.ordinal + 1)

        val pillars = listOf(
            CivilizationPillar(
                id = "planet",
                label = "Planet",
                emoji = "🪐",
                hint = "Planets Chamber: forge Earth or an Ocean/Volcanic World",
                met = hasPlanet
            ),
            CivilizationPillar(
                id = "plant",
                label = "Plants",
                emoji = "🌿",
                hint = "Life & Bio: Proto-Cell + Energy/Water -> Plants",
                met = hasPlant
            ),
            CivilizationPillar(
                id = "animal",
                label = "Animals",
                emoji = "🦎",
                hint = "Life & Bio: Proto-Cell -> Fish -> Lizard -> Mammal",
                met = hasAnimal
            ),
            CivilizationPillar(
                id = "human",
                label = "Human",
                emoji = "🧑",
                hint = "4-Slot C+H+O+N or evolve Lizard/Mammal -> Human",
                met = hasHuman
            ),
            CivilizationPillar(
                id = "subsistence",
                label = "Hunt / Farm",
                emoji = "🌾",
                hint = "Human + Animals -> Hunting, or Human + Plants -> Farming",
                met = hasSubsistence
            ),
            CivilizationPillar(
                id = "architecture",
                label = "Architecture",
                emoji = "🏛️",
                hint = "Human + Stone/Matter -> Architecture",
                met = hasArchitecture
            )
        )

        val nextRequirements = when (currentEpoch) {
            CosmicEpoch.PRIMORDIAL_MATTER -> listOf(
                EpochRequirement(
                    label = "Synthesize 4 primordial discoveries",
                    currentText = "${nonStarterCount.coerceAtMost(4)}/4",
                    met = nonStarterCount >= 4
                ),
                EpochRequirement(
                    label = "Discover 1+ Uncommon (or higher) element",
                    currentText = "${uncommonPlusCount.coerceAtMost(1)}/1",
                    met = uncommonPlusCount >= 1
                )
            )
            CosmicEpoch.PLANETARY_ACCRETION -> listOf(
                EpochRequirement(
                    label = "Forge a Planet (Earth / World)",
                    currentText = if (hasPlanet) "Forged" else "0/1",
                    met = hasPlanet
                ),
                EpochRequirement(
                    label = "Reach 8 discoveries",
                    currentText = "${nonStarterCount.coerceAtMost(8)}/8",
                    met = nonStarterCount >= 8
                ),
                EpochRequirement(
                    label = "Hold 2+ Uncommon (or higher) elements",
                    currentText = "${uncommonPlusCount.coerceAtMost(2)}/2",
                    met = uncommonPlusCount >= 2
                )
            )
            CosmicEpoch.BIOSPHERE_EVOLUTION -> listOf(
                EpochRequirement(
                    label = "Evolve Plants / Flora",
                    currentText = if (hasPlant) "Done" else "Life & Bio",
                    met = hasPlant
                ),
                EpochRequirement(
                    label = "Evolve Animals (Fish / Lizard / Mammal)",
                    currentText = if (hasAnimal) "Done" else "Life & Bio",
                    met = hasAnimal
                ),
                EpochRequirement(
                    label = "Reach 12 discoveries",
                    currentText = "${nonStarterCount.coerceAtMost(12)}/12",
                    met = nonStarterCount >= 12
                ),
                EpochRequirement(
                    label = "4+ Uncommon+ & 1+ Rare (or higher)",
                    currentText = "${uncommonPlusCount.coerceAtMost(4)}/4 Unc • ${rarePlusCount.coerceAtMost(1)}/1 Rare",
                    met = uncommonPlusCount >= 4 && rarePlusCount >= 1
                )
            )
            CosmicEpoch.BEINGS_ARCHITECTURE -> listOf(
                EpochRequirement(
                    label = "Create Human (4-slot CHON or evolution)",
                    currentText = if (hasHuman) "Done" else "4x/5x",
                    met = hasHuman
                ),
                EpochRequirement(
                    label = "Develop Hunting or Farming",
                    currentText = if (hasSubsistence) "Done" else "Missing",
                    met = hasSubsistence
                ),
                EpochRequirement(
                    label = "Build Architecture",
                    currentText = if (hasArchitecture) "Done" else "Missing",
                    met = hasArchitecture
                ),
                EpochRequirement(
                    label = "Reach 16 discoveries",
                    currentText = "${nonStarterCount.coerceAtMost(16)}/16",
                    met = nonStarterCount >= 16
                ),
                EpochRequirement(
                    label = "Hold 2+ Rare or 1+ Mythic/Unique",
                    currentText = "${rarePlusCount.coerceAtMost(2)}/2 Rare (${mythicOrUniqueCount} Mythic+)",
                    met = rarePlusCount >= 2 || mythicOrUniqueCount >= 1
                )
            )
            CosmicEpoch.PLANETARY_CIVILIZATION -> emptyList()
        }

        val nextStepPrompt = when (currentEpoch) {
            CosmicEpoch.PRIMORDIAL_MATTER -> when {
                uncommonPlusCount < 1 -> "Need 1 Uncommon+ discovery & ${4 - nonStarterCount.coerceAtMost(4)} more finds to unlock 3-Slot Mixing & Planets."
                else -> "Discover ${(4 - nonStarterCount).coerceAtLeast(1)} more primordial concepts to unlock 3-Slot Mixing & Planets."
            }
            CosmicEpoch.PLANETARY_ACCRETION -> when {
                !hasPlanet -> "Open Planets Chamber and accrete a Planet (Earth/Ocean World) to advance."
                uncommonPlusCount < 2 -> "Rarity Gate: discover ${2 - uncommonPlusCount} more Uncommon+ element (${uncommonPlusCount}/2)."
                else -> "Reach 8 discoveries (${nonStarterCount}/8) to unlock Life & Bio + 4-Slot Crucible."
            }
            CosmicEpoch.BIOSPHERE_EVOLUTION -> when {
                !hasPlant -> "Evolve Plants in Life & Bio (Proto-Cell + Energy or Water) toward 5-Slot Synthesis."
                !hasAnimal -> "Evolve Animals in Life & Bio (Proto-Cell + Water -> Fish -> Lizard)."
                uncommonPlusCount < 4 || rarePlusCount < 1 -> "Rarity Gate: reach 4 Uncommon+ (${uncommonPlusCount}/4) & 1 Rare+ (${rarePlusCount}/1) via heat, chaos, or 3-slot combos."
                else -> "Reach 12 discoveries (${nonStarterCount}/12) to unlock Mind & 5-Slot Crucible."
            }
            CosmicEpoch.BEINGS_ARCHITECTURE -> when {
                !hasHuman -> "Mix Carbon + Hydrogen + Nitrogen + Oxygen (4x) or evolve Mammal -> Human!"
                !hasSubsistence -> "Pair Human + Animals for Hunting or Human + Plants for Farming."
                !hasArchitecture -> "Combine Human + Stone (or Matter) to pioneer Architecture."
                rarePlusCount < 2 && mythicOrUniqueCount < 1 -> "Rarity Gate: obtain 2 Rare+ (${rarePlusCount}/2) or 1 Mythic/Unique discovery for Epoch V."
                else -> "Reach 16 discoveries (${nonStarterCount}/16) to enter Planetary Civilization (Type 1.00)."
            }
            CosmicEpoch.PLANETARY_CIVILIZATION ->
                "Planetary Civilization established! Type I+ Kardashev scaling and Civilization Chamber are active."
        }

        return ProgressionSnapshot(
            currentEpoch = currentEpoch,
            nextEpoch = nextEpoch,
            maxSlots = currentEpoch.maxSlots,
            nonStarterCount = nonStarterCount,
            uncommonPlusCount = uncommonPlusCount,
            rarePlusCount = rarePlusCount,
            mythicOrUniqueCount = mythicOrUniqueCount,
            forgedPlanetCount = forgedPlanetCount,
            hasPlanet = hasPlanet,
            hasPlant = hasPlant,
            hasAnimal = hasAnimal,
            hasHuman = hasHuman,
            hasSubsistence = hasSubsistence,
            hasArchitecture = hasArchitecture,
            planetaryCivReady = planetaryCivReady,
            solarSystemUnlocked = solarSystemUnlocked,
            civilizationUnlocked = civilizationUnlocked,
            conceptsUnlocked = conceptsUnlocked,
            foundingSentientBeing = foundingSentientBeing,
            hasCavemanGrunts = hasCavemanGrunts,
            shouldAutoGrantCavemanGrunts = shouldAutoGrantCavemanGrunts,
            solarSystemState = solarSystemState,
            pillars = pillars,
            nextEpochRequirements = nextRequirements,
            nextStepPrompt = nextStepPrompt
        )
    }

    fun roomLockedReason(room: ForgeRoom, snapshot: ProgressionSnapshot): String = when (room) {
        ForgeRoom.MAIN -> "Always open"
        ForgeRoom.SOLAR_SYSTEM ->
            "Solar System Room opens at Epoch II or when you forge your first Star or Planet."
        ForgeRoom.CIVILIZATION ->
            "Civilization Room opens when a Sentient Being (Human, Bipedal Fish, Alien, etc.) inhabits a Planet or you reach Epoch V."
        ForgeRoom.CONCEPTS ->
            "Words & Concepts opens at Epoch III or when you discover a Sentient Being, Mind, Breath, or Language concept."
    }

    fun chamberLockedReason(chamber: ForgeChamber, snapshot: ProgressionSnapshot): String {
        val needed = CosmicEpoch.minimumEpochForChamber(chamber)
        val unmet = snapshot.nextEpochRequirements.filterNot { it.met }
            .joinToString(", ") { "${it.label} (${it.currentText})" }
        return if (unmet.isNotBlank()) {
            "${chamber.label} Chamber opens at ${needed.shortLabel} (${needed.title}). Next: $unmet."
        } else {
            "${chamber.label} Chamber opens at ${needed.shortLabel} (${needed.title})."
        }
    }

    fun slotLockedReason(slotCount: Int, snapshot: ProgressionSnapshot): String {
        val needed = CosmicEpoch.minimumEpochForSlots(slotCount)
        return "$slotCount-Reactant Crucible unlocks at ${needed.shortLabel} (${needed.title}). ${snapshot.nextStepPrompt}"
    }

    fun cavemanGruntsSeedElement(): DiscoveredElement = DiscoveredElement(
        slug = "caveman_grunts",
        name = "Caveman Grunts",
        symbolOrFormula = "Ugh-01",
        emoji = "🗣️",
        scaleTier = ScaleTier.CONSCIOUSNESS.id,
        lore = "Proto-linguistic vocalizations ready to evolve into yelling, speech, jokes, and philosophies.",
        tags = listOf("language", "concept", "vocal", "action"),
        recipeFormula = "Auto-seeded when Words & Concepts unlocked",
        reactionDirection = ReactionDirection.EMERGE.id,
        starter = false,
        coinedByPlayer = false,
        isRealWorldConcept = true
    )
}
