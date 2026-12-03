package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AstralViolet
import com.example.ui.theme.EmeraldNebula
import com.example.ui.theme.IonCyan
import com.example.ui.theme.MoltenGold
import com.example.ui.theme.PlasmaRose
import com.example.ui.theme.ScalePlanetColor
import kotlin.math.ln
import kotlin.math.log2
import kotlin.math.pow

data class HistoricalWallMark(
    val id: String,
    val kardashevLevel: Float,
    val yearLabel: String,
    val title: String,
    val figureOrBreakthrough: String,
    val discipline: String,
    val emoji: String
) {
    val wallFraction: Float
        get() = EvolutionMetrics.wallFractionForKardashev(kardashevLevel)
}

data class KardashevEvaluation(
    val aggregateKardashev: Float,
    val aggregateWallFraction: Float,
    val latestKardashev: Float,
    val latestWallFraction: Float,
    val latestItemName: String?,
    val latestComplexityDelta: Int,
    val complexityPoints: Int,
    val eraTitle: String,
    val passedMarks: List<HistoricalWallMark>,
    val latestPassedMarks: List<HistoricalWallMark>,
    val nextMark: HistoricalWallMark?,
    val planetaryCivReady: Boolean = false,
    val currentEpoch: CosmicEpoch = CosmicEpoch.PRIMORDIAL_MATTER
)

data class DiscoveryAchievement(
    val id: String,
    val title: String,
    val description: String,
    val emoji: String,
    val category: String,
    val accent: Color,
    val unlocked: Boolean,
    val progressText: String,
    val isEasterEgg: Boolean = false,
    val secretHint: String = "",
    val relicName: String,
    val relicSymbol: String,
    val relicEmoji: String,
    val relicScaleTier: ScaleTier,
    val relicLore: String
) {
    fun toRelicElement(): DiscoveredElement = DiscoveredElement(
        slug = ForgeIds.slugify("relic_$id"),
        name = relicName,
        symbolOrFormula = relicSymbol,
        emoji = relicEmoji,
        scaleTier = relicScaleTier.id,
        lore = relicLore,
        tags = buildList {
            add("relic")
            add("upgrade")
            if (isEasterEgg) add("easter_egg")
        },
        recipeFormula = "Achievement Relic • $title",
        reactionDirection = ReactionDirection.EMERGE.id,
        starter = false
    )
}

data class WildTerritoryTelemetry(
    val improbabilityExponent: Int,
    val improbabilityRatio: String,
    val isWildTerritory: Boolean,
    val showBureauBadge: Boolean,
    val bureauBadgeText: String,
    val auraShiftAccent: Color
)

data class ImprobabilityMetrics(
    val basePercent: Float,
    val spikePercent: Float,
    val totalPercent: Float,
    val overflowExponent: Int,
    val ratioLabel: String,
    val isOverflowing: Boolean,
    val crossDomainCount: Int
)

object EvolutionMetrics {

    fun evaluateImprobability(
        elements: List<EnrichedElement>,
        progression: ProgressionSnapshot,
        dockedReactants: List<DiscoveredElement>,
        condition: ForgeCondition,
        chamber: ForgeChamber,
        room: ForgeRoom,
        paradoxCount: Int,
        uniqueCount: Int,
        coinedCount: Int,
        spikePercent: Float = 0f
    ): ImprobabilityMetrics {
        val nonStarters = elements.filterNot { it.element.starter }
        val dockedScales = dockedReactants.map { ScaleTier.fromId(it.scaleTier) }.distinct().size
        val slotStress = (dockedReactants.size - 1).coerceAtLeast(0) * 4.5f +
            (dockedScales - 1).coerceAtLeast(0) * 6.5f

        val tagCounts = mutableMapOf<String, Int>()
        nonStarters.forEach { el ->
            el.element.tags.forEach { tag ->
                val clean = tag.trim().lowercase()
                if (clean.isNotBlank() && !clean.startsWith("world:")) {
                    tagCounts[clean] = (tagCounts[clean] ?: 0) + 1
                }
            }
        }
        val totalTags = tagCounts.values.sum().coerceAtLeast(1)
        val entropyBits = if (tagCounts.isEmpty()) 0.0 else {
            tagCounts.values.sumOf { count ->
                val p = count.toDouble() / totalTags.toDouble()
                if (p > 0.0) -p * log2(p) else 0.0
            }
        }
        val normalizedEntropy = (entropyBits / 5.5).toFloat().coerceIn(0f, 1f)

        val coinedRatio = if (nonStarters.isEmpty()) 0f else (coinedCount.toFloat() / nonStarters.size.coerceAtLeast(1))
        val chamberBoost = when (chamber) {
            ForgeChamber.PARADOX -> 15f
            ForgeChamber.CONSCIOUSNESS -> 7f
            ForgeChamber.COSMOS -> 5f
            ForgeChamber.MOVEMENT -> 4f
            else -> 0f
        }
        val roomBoost = when (room) {
            ForgeRoom.CONCEPTS -> 6f
            ForgeRoom.CIVILIZATION -> 4f
            ForgeRoom.SOLAR_SYSTEM -> 3f
            ForgeRoom.MAIN -> 0f
        }
        val conditionBoost = when (condition) {
            ForgeCondition.QUANTUM_CHAOS -> 16f
            ForgeCondition.STELLAR_HEAT -> 7f
            ForgeCondition.HIGH_PRESSURE -> 5f
            ForgeCondition.CRYO -> 4f
            ForgeCondition.AMBIENT -> 0f
        }
        val epochBase = (progression.currentEpoch.level - 1) * 4.5f
        val paradoxContribution = (paradoxCount * 2.4f).coerceAtMost(16f)
        val coinedContribution = (coinedRatio * 14f).coerceAtMost(12f)

        val basePercent = (
            2.5f +
                epochBase +
                slotStress +
                chamberBoost +
                roomBoost +
                conditionBoost +
                normalizedEntropy * 11f +
                paradoxContribution +
                coinedContribution
            ).coerceIn(1.5f, 95.0f)

        val cleanSpike = spikePercent.coerceIn(0f, 35f)
        val totalPercent = (basePercent + cleanSpike).coerceIn(1.5f, 99.9f)

        val overflowExponent = (
            1 +
                (totalPercent * 1.65f).toInt() +
                (nonStarters.size / 18) +
                (paradoxCount * 6) +
                (uniqueCount * 9)
            ).coerceAtLeast(1)

        val overflowTag = if (overflowExponent >= 64 || totalPercent >= 50f) " (Drive)" else ""
        return ImprobabilityMetrics(
            basePercent = basePercent,
            spikePercent = cleanSpike,
            totalPercent = totalPercent,
            overflowExponent = overflowExponent,
            ratioLabel = "2^$overflowExponent : 1$overflowTag",
            isOverflowing = overflowExponent >= 64 || totalPercent >= 50f,
            crossDomainCount = dockedScales
        )
    }

    fun evaluateWildTerritory(
        progression: ProgressionSnapshot,
        paradoxCount: Int,
        uniqueCount: Int,
        clearanceLevel: Int = 1
    ): WildTerritoryTelemetry {
        val rawExp = 1 +
            (progression.nonStarterCount * 3) +
            (progression.currentEpoch.level * 12) +
            (paradoxCount * 17) +
            (uniqueCount * 29)
        val exponent = rawExp.coerceAtLeast(1)
        val ratioLabel = when {
            exponent < 100 -> "2^$exponent : 1"
            exponent < 1000 -> "2^$exponent : 1 (Wild)"
            else -> "2^$exponent : 1 (Infinite)"
        }
        val isWild = progression.currentEpoch.level >= 3 ||
            progression.nonStarterCount >= 18 ||
            paradoxCount >= 2
        val showBureau = progression.currentEpoch.level >= 4
        val bureauText = if (progression.planetaryCivReady) {
            "BUREAU BAY-09 • TYPE I+ CLEARANCE L$clearanceLevel"
        } else {
            "BUREAU TELEMETRY • PRE-CIV AUDIT L$clearanceLevel"
        }
        val shiftColor = when {
            progression.planetaryCivReady && uniqueCount > 0 -> PlasmaRose
            progression.planetaryCivReady -> MoltenGold
            progression.currentEpoch.level >= 4 -> AstralViolet
            progression.currentEpoch.level >= 3 -> EmeraldNebula
            else -> IonCyan
        }
        return WildTerritoryTelemetry(
            improbabilityExponent = exponent,
            improbabilityRatio = ratioLabel,
            isWildTerritory = isWild,
            showBureauBadge = showBureau,
            bureauBadgeText = bureauText,
            auraShiftAccent = shiftColor
        )
    }

    val HISTORICAL_MARKS: List<HistoricalWallMark> = listOf(
        HistoricalWallMark(
            id = "fire",
            kardashevLevel = 0.08f,
            yearLabel = "~1M BCE",
            title = "Control of Fire",
            figureOrBreakthrough = "Early Humans harness exothermic combustion",
            discipline = "Thermodynamics",
            emoji = "🔥"
        ),
        HistoricalWallMark(
            id = "wheel",
            kardashevLevel = 0.18f,
            yearLabel = "~3500 BCE",
            title = "Wheel & Kinematics",
            figureOrBreakthrough = "Rotational motion slashes overland effort per km",
            discipline = "Mechanical Engineering",
            emoji = "🛞"
        ),
        HistoricalWallMark(
            id = "archimedes",
            kardashevLevel = 0.28f,
            yearLabel = "~250 BCE",
            title = "Archimedes' Levers & Math",
            figureOrBreakthrough = "Archimedes formalizes geometry, buoyancy & torque",
            discipline = "Mathematics",
            emoji = "📐"
        ),
        HistoricalWallMark(
            id = "steam",
            kardashevLevel = 0.42f,
            yearLabel = "1776",
            title = "Watt Steam Engine",
            figureOrBreakthrough = "James Watt converts thermal heat into rotary work",
            discipline = "Engineering",
            emoji = "🚂"
        ),
        HistoricalWallMark(
            id = "edison",
            kardashevLevel = 0.56f,
            yearLabel = "1879",
            title = "Incandescent Bulb",
            figureOrBreakthrough = "Thomas Edison pioneers practical electric grids",
            discipline = "Electrical Engineering",
            emoji = "💡"
        ),
        HistoricalWallMark(
            id = "curie",
            kardashevLevel = 0.66f,
            yearLabel = "1898",
            title = "Radium & Decay Chains",
            figureOrBreakthrough = "Marie Curie unlocks nuclear radioactivity & isotopes",
            discipline = "Nuclear Chemistry",
            emoji = "☢️"
        ),
        HistoricalWallMark(
            id = "transistor",
            kardashevLevel = 0.76f,
            yearLabel = "1947",
            title = "Silicon Transistor",
            figureOrBreakthrough = "Semiconductor switching ignites modern electronics",
            discipline = "Electronics & Computing",
            emoji = "🔌"
        ),
        HistoricalWallMark(
            id = "apollo",
            kardashevLevel = 0.86f,
            yearLabel = "1969",
            title = "384,400 km Lunar Flight",
            figureOrBreakthrough = "Apollo 11 navigates orbital mechanics across deep space",
            discipline = "Aerospace Telemetry",
            emoji = "🚀"
        ),
        HistoricalWallMark(
            id = "type1",
            kardashevLevel = 1.00f,
            yearLabel = "Type I",
            title = "Planetary Mastery",
            figureOrBreakthrough = "Full planetary energy & biosphere equilibrium (~10¹⁶ W)",
            discipline = "Kardashev Scale",
            emoji = "🌍"
        ),
        HistoricalWallMark(
            id = "type2",
            kardashevLevel = 2.00f,
            yearLabel = "Type II",
            title = "Stellar Dyson Swarm",
            figureOrBreakthrough = "Harnessing a host star's full luminosity (~10²⁶ W)",
            discipline = "Kardashev Scale",
            emoji = "☀️"
        ),
        HistoricalWallMark(
            id = "type3",
            kardashevLevel = 3.00f,
            yearLabel = "Type III",
            title = "Galactic Synthesis",
            figureOrBreakthrough = "Coordinated multi-star consciousness (~10³⁶ W)",
            discipline = "Kardashev Scale",
            emoji = "🌌"
        )
    )

    fun wallFractionForKardashev(kardashev: Float): Float {
        val clamped = kardashev.coerceIn(0f, 3.0f)
        return if (clamped <= 1.0f) {
            clamped * 0.68f
        } else {
            0.68f + ((clamped - 1.0f) / 2.0f) * 0.32f
        }.coerceIn(0f, 1f)
    }

    fun itemComplexityPoints(item: EnrichedElement): Int {
        val scalePoints = when (item.scale) {
            ScaleTier.SUBATOMIC -> 8
            ScaleTier.ATOM -> 12
            ScaleTier.MOLECULE -> 16
            ScaleTier.MATERIAL -> 22
            ScaleTier.PLANET -> 42
            ScaleTier.LIFE_TECH -> 28
            ScaleTier.CONSCIOUSNESS -> 36
            ScaleTier.CIVILIZATION -> 46
            ScaleTier.COSMIC -> 64
        }
        val rarityBonus = when (item.rarity) {
            RarityTier.COMMON -> 0
            RarityTier.UNCOMMON -> 8
            RarityTier.RARE -> 18
            RarityTier.MYTHIC -> 32
            RarityTier.UNIQUE -> 50
        }
        val upgradeBonus = if (item.element.tags.any { it == "upgrade" || it == "relic" }) 20 else 0
        val starterDiscount = if (item.element.starter) 0.35f else 1.0f
        return (scalePoints * starterDiscount).toInt() + rarityBonus + upgradeBonus
    }

    fun itemKardashevHeight(item: EnrichedElement): Float {
        val base = when (item.scale) {
            ScaleTier.SUBATOMIC -> 0.06f
            ScaleTier.ATOM -> 0.14f
            ScaleTier.MOLECULE -> 0.24f
            ScaleTier.MATERIAL -> 0.36f
            ScaleTier.PLANET -> 0.56f
            ScaleTier.LIFE_TECH -> 0.62f
            ScaleTier.CONSCIOUSNESS -> 0.72f
            ScaleTier.CIVILIZATION -> 1.02f
            ScaleTier.COSMIC -> 1.15f
        }
        val tagLower = item.element.tags.map { it.lowercase() }
        val nameLower = item.element.name.lowercase()
        val movementBonus = if (tagLower.contains("movement") || tagLower.contains("km")) 0.06f else 0f
        val upgradeBonus = if (tagLower.contains("upgrade") || tagLower.contains("relic")) 0.14f else 0f
        val techBonus = if (nameLower.contains("space") || nameLower.contains("orbital") ||
            nameLower.contains("dyson") || nameLower.contains("fusion") || nameLower.contains("quantum")
        ) 0.18f else 0f
        val rarityBoost = when (item.rarity) {
            RarityTier.COMMON -> 0.0f
            RarityTier.UNCOMMON -> 0.05f
            RarityTier.RARE -> 0.12f
            RarityTier.MYTHIC -> 0.24f
            RarityTier.UNIQUE -> 0.40f
        }
        return (base + movementBonus + upgradeBonus + techBonus + rarityBoost).coerceIn(0.04f, 3.0f)
    }

    private fun itemMasteryScore(item: EnrichedElement): Float {
        val base = when (item.scale) {
            ScaleTier.SUBATOMIC -> 0.10f
            ScaleTier.ATOM -> 0.14f
            ScaleTier.MOLECULE -> 0.20f
            ScaleTier.MATERIAL -> 0.26f
            ScaleTier.PLANET -> 0.48f
            ScaleTier.LIFE_TECH -> 0.42f
            ScaleTier.CONSCIOUSNESS -> 0.50f
            ScaleTier.CIVILIZATION -> 0.58f
            ScaleTier.COSMIC -> 0.72f
        }
        val rarityBonus = when (item.rarity) {
            RarityTier.COMMON -> 0.00f
            RarityTier.UNCOMMON -> 0.08f
            RarityTier.RARE -> 0.15f
            RarityTier.MYTHIC -> 0.22f
            RarityTier.UNIQUE -> 0.28f
        }
        val relicBonus = if (item.element.tags.any { it == "upgrade" || it == "relic" }) 0.10f else 0f
        return (base + rarityBonus + relicBonus).coerceIn(0f, 1.0f)
    }

    fun evaluateEvolution(
        elements: List<EnrichedElement>,
        recipes: List<CraftRecipe>,
        highlightedElement: EnrichedElement? = null,
        progression: ProgressionSnapshot = CosmicProgressionEvaluator.evaluate(elements, recipes)
    ): KardashevEvaluation {
        val nonStarters = elements.filterNot { it.element.starter }
        val chaptersOpen = elements.map { it.scale }.distinct().size
        val complexityPoints = elements.sumOf { itemComplexityPoints(it) } + recipes.size * 10

        val aggregateKardashev = if (!progression.planetaryCivReady) {
            val rawGrowth = ln(1.0 + complexityPoints / 220.0).toFloat() * 0.34f
            val chapterBoost = chaptersOpen * 0.025f
            val planetAnchor = if (progression.forgedPlanetCount >= 1) 0.06f else 0f
            val biosphereAnchor = if (progression.hasPlant && progression.hasAnimal) 0.06f else 0f
            val uncappedPreCiv = if (nonStarters.isEmpty() && recipes.isEmpty()) {
                0.04f
            } else {
                (0.04f + rawGrowth + chapterBoost + planetAnchor + biosphereAnchor).coerceIn(0.04f, 0.94f)
            }
            uncappedPreCiv
        } else {
            // Calibrated Two-Term Curve:
            // Epoch V (16 items) starts at Type 1.00; ~1,000 items scales to Type 2.00; ~4,000 items scales to Type 3.00.
            val excessOverEpochV = (nonStarters.size - 16).coerceAtLeast(0).toDouble()
            val breadthFactor = (excessOverEpochV / 984.0).pow(0.495).toFloat() // 0 at 16, 1.0 at 1,000, ~2.0 at 4,000
            val breadthTerm = breadthFactor * 0.91f

            // Zero-padded Top-25 Quality Mean + Cosmic/Galactic Density (prevents 1 lucky item from spiking)
            val top25Sum = nonStarters
                .map { itemMasteryScore(it) }
                .sortedDescending()
                .take(25)
                .sum()
            val top25ZeroPaddedMean = (top25Sum / 25f).coerceIn(0f, 1f)
            val cosmicHighDensity = (nonStarters.count {
                it.scale == ScaleTier.COSMIC || it.scale == ScaleTier.CIVILIZATION
            } / 120f).coerceIn(0f, 1f)
            val qualityTerm = (top25ZeroPaddedMean * 0.12f) + (cosmicHighDensity * 0.06f)

            (1.00f + breadthTerm + qualityTerm).coerceIn(1.00f, 3.00f)
        }

        val targetItem = highlightedElement ?: nonStarters.lastOrNull() ?: elements.lastOrNull()
        val latestKardashev = targetItem?.let { itemKardashevHeight(it) } ?: aggregateKardashev
        val latestComplexityDelta = targetItem?.let { itemComplexityPoints(it) } ?: 0

        val eraTitle = when {
            aggregateKardashev < 0.25f -> "Type ${"%.2f".format(aggregateKardashev)} • Primordial Sparks"
            aggregateKardashev < 0.55f -> "Type ${"%.2f".format(aggregateKardashev)} • Planetary & Matter Dawn"
            aggregateKardashev < 0.78f -> "Type ${"%.2f".format(aggregateKardashev)} • Biosphere & Atomic Age"
            aggregateKardashev < 1.00f -> if (!progression.planetaryCivReady) {
                "Type ${"%.2f".format(aggregateKardashev)} • Pre-Civ Threshold (Gate)"
            } else {
                "Type ${"%.2f".format(aggregateKardashev)} • Orbital Horizon"
            }
            aggregateKardashev < 2.00f -> "Type ${"%.2f".format(aggregateKardashev)} • Planetary Civilization"
            aggregateKardashev < 2.75f -> "Type ${"%.2f".format(aggregateKardashev)} • Stellar Engineering"
            else -> "Type ${"%.2f".format(aggregateKardashev)} • Galactic Synthesis"
        }

        val passedMarks = HISTORICAL_MARKS.filter { aggregateKardashev >= it.kardashevLevel }
        val latestPassedMarks = HISTORICAL_MARKS.filter { latestKardashev >= it.kardashevLevel }
        val nextMark = HISTORICAL_MARKS.firstOrNull { aggregateKardashev < it.kardashevLevel }

        return KardashevEvaluation(
            aggregateKardashev = aggregateKardashev,
            aggregateWallFraction = wallFractionForKardashev(aggregateKardashev),
            latestKardashev = latestKardashev,
            latestWallFraction = wallFractionForKardashev(latestKardashev),
            latestItemName = targetItem?.element?.name,
            latestComplexityDelta = latestComplexityDelta,
            complexityPoints = complexityPoints,
            eraTitle = eraTitle,
            passedMarks = passedMarks,
            latestPassedMarks = latestPassedMarks,
            nextMark = nextMark,
            planetaryCivReady = progression.planetaryCivReady,
            currentEpoch = progression.currentEpoch
        )
    }

    fun evaluateAchievements(
        elements: List<EnrichedElement>,
        recipes: List<CraftRecipe>,
        kardashev: KardashevEvaluation
    ): List<DiscoveryAchievement> {
        val synthesizedCount = elements.count { !it.element.starter }
        val subatomicOrAtomCount = elements.count {
            (it.scale == ScaleTier.SUBATOMIC || it.scale == ScaleTier.ATOM) && !it.element.starter
        }
        val decayCount = recipes.count { it.reactionDirection == ReactionDirection.DECAY.id } +
            elements.count { it.direction == ReactionDirection.DECAY }
        val movementItems = elements.filter { el ->
            val tags = el.element.tags.map { it.lowercase() }
            val name = el.element.name.lowercase()
            tags.contains("movement") || tags.contains("km") || tags.contains("kinematics") ||
                name.contains("walking") || name.contains("kilometer") || name.contains("velocity")
        }
        val movementCount = movementItems.size
        val mindCount = elements.count { it.scale == ScaleTier.CONSCIOUSNESS }
        val forgedPlanets = ForgeWorlds.availableWorlds(elements).size - 1
        val interplanetary = ForgeWorlds.evaluateCheckpoint(elements)
        val openChapters = CodexOrganizer.buildChapters(elements).count { it.unlocked }
        val hasEdisonMark = kardashev.passedMarks.any { it.id == "edison" }
        val hasCurieMark = kardashev.passedMarks.any { it.id == "curie" }

        // Easter Egg triggers
        val hasLeadOrTransmutation = elements.any {
            it.element.slug.contains("lead") || it.element.name.contains("lead", ignoreCase = true)
        }
        val hasPaleBlueDot = elements.any {
            val s = it.element.slug.lowercase()
            val n = it.element.name.lowercase()
            s.contains("pale_blue") || n.contains("pale blue") || s.contains("voyager") ||
                (forgedPlanets >= 1 && elements.any { cosmic -> cosmic.scale == ScaleTier.COSMIC && !cosmic.element.starter })
        }
        val hasParadoxQuantum = recipes.any { it.comboKey.contains("__paradox") } ||
            elements.any {
                val n = it.element.name.lowercase()
                n.contains("paradox") || n.contains("schrodinger") || n.contains("entropy")
            }

        return listOf(
            DiscoveryAchievement(
                id = "first_collision",
                title = "First Particle Collision",
                description = "Accelerate reactants to forge your first new discovery.",
                emoji = "⚡",
                category = "Accelerator",
                accent = IonCyan,
                unlocked = synthesizedCount >= 1 || recipes.isNotEmpty(),
                progressText = "${synthesizedCount.coerceAtMost(1)}/1",
                relicName = "Accelerator Spark",
                relicSymbol = "eV+",
                relicEmoji = "⚡",
                relicScaleTier = ScaleTier.SUBATOMIC,
                relicLore = "Concentrated particle accelerator beam usable on the Workbench to supercharge elements."
            ),
            DiscoveryAchievement(
                id = "subatomic_pioneer",
                title = "Quantum & Atomic Lab",
                description = "Synthesize 3 new Subatomic or Atomic discoveries.",
                emoji = "⚛️",
                category = "Physics",
                accent = IonCyan,
                unlocked = subatomicOrAtomCount >= 3,
                progressText = "${subatomicOrAtomCount.coerceAtMost(3)}/3",
                relicName = "Cyclotron Lens",
                relicSymbol = "MeV",
                relicEmoji = "🧲",
                relicScaleTier = ScaleTier.ATOM,
                relicLore = "Magnetic particle focus ring that refines atomic lattices and heavy nuclei."
            ),
            DiscoveryAchievement(
                id = "first_kilometer",
                title = "Metric Kinematics (km)",
                description = "Create a Movement discovery measured in kilometers.",
                emoji = "🏃",
                category = "Movement",
                accent = EmeraldNebula,
                unlocked = movementCount >= 1,
                progressText = "${movementCount.coerceAtMost(1)}/1",
                relicName = "Metric Compass",
                relicSymbol = "1 km",
                relicEmoji = "🧭",
                relicScaleTier = ScaleTier.MATERIAL,
                relicLore = "Precision kilometer calibration tool turning static discoveries into kinetic systems."
            ),
            DiscoveryAchievement(
                id = "curie_decay",
                title = "Marie Curie's Bench",
                description = "Trigger a nuclear decay or bounce-down cascade reaction.",
                emoji = "☢️",
                category = "Chemistry",
                accent = PlasmaRose,
                unlocked = decayCount >= 1,
                progressText = "${decayCount.coerceAtMost(1)}/1",
                relicName = "Curie's Isotope",
                relicSymbol = "Ra-226",
                relicEmoji = "☢️",
                relicScaleTier = ScaleTier.ATOM,
                relicLore = "Luminous radium catalyst honoring Marie Curie — induces ionizing upgrades and cascades."
            ),
            DiscoveryAchievement(
                id = "vital_breath",
                title = "Spark of Awareness",
                description = "Unlock a Mind, Breath, or Emotion concept in Consciousness.",
                emoji = "🌬️",
                category = "Mind",
                accent = AstralViolet,
                unlocked = mindCount >= 1,
                progressText = "${mindCount.coerceAtMost(1)}/1",
                relicName = "Resonant Synapse",
                relicSymbol = "Ψ",
                relicEmoji = "🧠",
                relicScaleTier = ScaleTier.CONSCIOUSNESS,
                relicLore = "Neural resonance prism infusing technology, matter, or life with sentient purpose."
            ),
            DiscoveryAchievement(
                id = "edison_height",
                title = "Surpassed Edison (1879)",
                description = "Climb the Kardashev Wall past K 0.56 (Incandescent Grid).",
                emoji = "💡",
                category = "History Wall",
                accent = MoltenGold,
                unlocked = hasEdisonMark,
                progressText = if (hasEdisonMark) "Passed" else "${"%.2f".format(kardashev.aggregateKardashev)}/0.56",
                relicName = "Edison's Filament",
                relicSymbol = "Ω·W",
                relicEmoji = "💡",
                relicScaleTier = ScaleTier.CIVILIZATION,
                relicLore = "Incandescent electrical core from 1879 — electrifies raw materials into electronics."
            ),
            DiscoveryAchievement(
                id = "curie_height",
                title = "Surpassed Curie (1898)",
                description = "Climb the Kardashev Wall past K 0.66 (Nuclear Age).",
                emoji = "📏",
                category = "History Wall",
                accent = MoltenGold,
                unlocked = hasCurieMark,
                progressText = if (hasCurieMark) "Passed" else "${"%.2f".format(kardashev.aggregateKardashev)}/0.66",
                relicName = "Geiger Calibrator",
                relicSymbol = "Bq",
                relicEmoji = "🔬",
                relicScaleTier = ScaleTier.MATERIAL,
                relicLore = "Laboratory metrology probe calibrated to subatomic decay telemetry."
            ),
            DiscoveryAchievement(
                id = "worldsmith",
                title = "Worldsmith",
                description = "Forge a brand-new Planet in the Planets Chamber.",
                emoji = "🪐",
                category = "Cosmos",
                accent = ScalePlanetColor,
                unlocked = forgedPlanets >= 1,
                progressText = "${forgedPlanets.coerceAtMost(1)}/1",
                relicName = "Orbital Crucible",
                relicSymbol = "⊕",
                relicEmoji = "🪐",
                relicScaleTier = ScaleTier.PLANET,
                relicLore = "Planetary accretion template scaling local inventions to biosphere scale."
            ),
            DiscoveryAchievement(
                id = "interplanetary",
                title = "Interplanetary Exchange",
                description = "Unlock cross-planet synthesis via Spaceflight or milestones.",
                emoji = "🚀",
                category = "Engineering",
                accent = ScalePlanetColor,
                unlocked = interplanetary.unlocked,
                progressText = if (interplanetary.unlocked) "Open" else "${interplanetary.planetsCount}/2 Worlds",
                relicName = "Hyperdrive Relay",
                relicSymbol = "Δv",
                relicEmoji = "🚀",
                relicScaleTier = ScaleTier.CIVILIZATION,
                relicLore = "Interplanetary telemetry thruster bridging light-minute distances in km/s."
            ),
            DiscoveryAchievement(
                id = "polymath_codex",
                title = "STEM Polymath",
                description = "Open at least 6 Codex Chapters across scales & disciplines.",
                emoji = "📚",
                category = "Codex",
                accent = AstralViolet,
                unlocked = openChapters >= 6,
                progressText = "${openChapters.coerceAtMost(6)}/6",
                relicName = "Codex Cipher",
                relicSymbol = "∑",
                relicEmoji = "📘",
                relicScaleTier = ScaleTier.CONSCIOUSNESS,
                relicLore = "Unified mathematical theorem linking physics, engineering, and emergence."
            ),
            // --- Secret Easter Egg Achievements ---
            DiscoveryAchievement(
                id = "egg_alchemist_lead",
                title = "🥚 Alchemist's Lead (82)",
                description = "Discover Lead through unstable heavy decay or paradoxical cascade.",
                emoji = "🥚",
                category = "Easter Egg",
                accent = MoltenGold,
                unlocked = hasLeadOrTransmutation,
                progressText = if (hasLeadOrTransmutation) "Found" else "Secret",
                isEasterEgg = true,
                secretHint = "Cascade unstable heavy nuclei down to atomic number 82.",
                relicName = "Philosopher's Lead",
                relicSymbol = "Pb-82",
                relicEmoji = "🥇",
                relicScaleTier = ScaleTier.ATOM,
                relicLore = "Dense Pb-82 anchor with a golden harmonic sheen — transmutes base matter cleanly."
            ),
            DiscoveryAchievement(
                id = "egg_pale_blue_dot",
                title = "🥚 Pale Blue Dot (6B km)",
                description = "Forge both a new Planet and a deep Cosmic anomaly from afar.",
                emoji = "🥚",
                category = "Easter Egg",
                accent = ScalePlanetColor,
                unlocked = hasPaleBlueDot,
                progressText = if (hasPaleBlueDot) "Found" else "Secret",
                isEasterEgg = true,
                secretHint = "Shape a new World in Planets and gaze into deep Cosmic space.",
                relicName = "Voyager Telemetry",
                relicSymbol = "6B km",
                relicEmoji = "🛰️",
                relicScaleTier = ScaleTier.COSMIC,
                relicLore = "Carl Sagan's deep-space camera — turns any concept into cosmic perspective."
            ),
            DiscoveryAchievement(
                id = "egg_marathon_km",
                title = "🥚 100-km Stride",
                description = "Uncover 2+ Movement & metric kilometer discoveries.",
                emoji = "🥚",
                category = "Easter Egg",
                accent = EmeraldNebula,
                unlocked = movementCount >= 2,
                progressText = if (movementCount >= 2) "Found" else "Secret",
                isEasterEgg = true,
                secretHint = "Experiment twice inside the Movement chamber to push beyond walking.",
                relicName = "Kinetic Flywheel",
                relicSymbol = "100 km/h",
                relicEmoji = "⚙️",
                relicScaleTier = ScaleTier.MATERIAL,
                relicLore = "High-inertia rotational battery storing massive mechanical momentum."
            ),
            DiscoveryAchievement(
                id = "egg_schrodinger",
                title = "🥚 Schrödinger's Paradox",
                description = "Venture into the Paradox Chamber or awaken an entropy anomaly.",
                emoji = "🥚",
                category = "Easter Egg",
                accent = PlasmaRose,
                unlocked = hasParadoxQuantum,
                progressText = if (hasParadoxQuantum) "Found" else "Secret",
                isEasterEgg = true,
                secretHint = "Collide opposing concepts inside the Paradox Chamber.",
                relicName = "Quantum Observer",
                relicSymbol = "|ψ⟩",
                relicEmoji = "🐈",
                relicScaleTier = ScaleTier.SUBATOMIC,
                relicLore = "Superposition state-collapser allowing bizarre, high-tier Workbench mutations."
            )
        )
    }
}
