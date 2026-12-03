package com.example.model

import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.EmeraldNebula
import com.example.ui.theme.IonCyan
import com.example.ui.theme.MoltenGold
import com.example.ui.theme.PlasmaRose
import com.example.ui.theme.RarityCommonColor
import com.example.ui.theme.RarityMythicColor
import com.example.ui.theme.RarityRareColor
import com.example.ui.theme.RarityUncommonColor
import com.example.ui.theme.RarityUniqueColor
import com.example.ui.theme.ScaleAtomColor
import com.example.ui.theme.ScaleCivilizationColor
import com.example.ui.theme.ScaleConsciousnessColor
import com.example.ui.theme.ScaleCosmicColor
import com.example.ui.theme.ScaleLifeTechColor
import com.example.ui.theme.ScaleMaterialColor
import com.example.ui.theme.ScaleMoleculeColor
import com.example.ui.theme.ScalePlanetColor
import com.example.ui.theme.ScaleSubatomicColor
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.security.MessageDigest

enum class CombineMode(val slotCount: Int, val label: String) {
    TWO(2, "2 Reactants"),
    THREE(3, "3 Reactants"),
    FOUR(4, "4 Reactants"),
    FIVE(5, "5 Reactants");

    companion object {
        fun forSlotCount(count: Int): CombineMode =
            entries.firstOrNull { it.slotCount == count }
                ?: if (count >= 5) FIVE else TWO
    }
}

enum class ForgeCondition(
    val id: String,
    val label: String,
    val shortHint: String,
    val accent: Color
) {
    AMBIENT("ambient", "Ambient", "Standard 298K lab equilibrium", IonCyan),
    CRYO("cryo", "Cryo", "Near absolute zero condensation", ScaleAtomColor),
    STELLAR_HEAT("stellar_heat", "Stellar Heat", "Nuclear fusion & extreme plasma", MoltenGold),
    HIGH_PRESSURE("high_pressure", "High Pressure", "Crushing planetary-core compression", EmeraldNebula),
    QUANTUM_CHAOS("quantum_chaos", "Quantum Chaos", "High-energy collider & exotic decay", PlasmaRose);

    companion object {
        fun fromId(raw: String?): ForgeCondition =
            entries.firstOrNull { it.id == raw } ?: AMBIENT
    }
}

enum class ScaleTier(
    val id: String,
    val label: String,
    val order: Int,
    val color: Color,
    val romanNumeral: String,
    val chapterTitle: String,
    val chapterEmoji: String,
    val unlockHint: String
) {
    SUBATOMIC(
        id = "subatomic",
        label = "Subatomic",
        order = 0,
        color = ScaleSubatomicColor,
        romanNumeral = "I",
        chapterTitle = "Subatomic Origins",
        chapterEmoji = "✨",
        unlockHint = "Combine Vacuum, Energy, or base particles"
    ),
    ATOM(
        id = "atom",
        label = "Atom",
        order = 1,
        color = ScaleAtomColor,
        romanNumeral = "II",
        chapterTitle = "Atomic Periodic Core",
        chapterEmoji = "⚛️",
        unlockHint = "Fuse nucleons or ignite Atoms under Energy"
    ),
    MOLECULE(
        id = "molecule",
        label = "Molecule",
        order = 2,
        color = ScaleMoleculeColor,
        romanNumeral = "III",
        chapterTitle = "Molecular Bonds",
        chapterEmoji = "🧪",
        unlockHint = "Bond reactive elements in Matter Chamber"
    ),
    MATERIAL(
        id = "material",
        label = "Material",
        order = 3,
        color = ScaleMaterialColor,
        romanNumeral = "IV",
        chapterTitle = "Condensed Matter",
        chapterEmoji = "💎",
        unlockHint = "Compress atoms and crystals under pressure or heat"
    ),
    PLANET(
        id = "planet",
        label = "Planet & World",
        order = 4,
        color = ScalePlanetColor,
        romanNumeral = "V",
        chapterTitle = "Worlds & Planets",
        chapterEmoji = "🪐",
        unlockHint = "Forge planetary bodies in the Planets Chamber"
    ),
    LIFE_TECH(
        id = "life_tech",
        label = "Life & Bio",
        order = 5,
        color = ScaleLifeTechColor,
        romanNumeral = "VI",
        chapterTitle = "Xenobiology & Life",
        chapterEmoji = "🧬",
        unlockHint = "Evolve organic structures in the Life & Bio Chamber"
    ),
    CONSCIOUSNESS(
        id = "consciousness",
        label = "Mind & Emotion",
        order = 6,
        color = ScaleConsciousnessColor,
        romanNumeral = "VII",
        chapterTitle = "Mind, Breath & Emotion",
        chapterEmoji = "🧠",
        unlockHint = "Combine life or thoughts in the Mind & Emotion Chamber"
    ),
    CIVILIZATION(
        id = "civilization",
        label = "Civilization",
        order = 7,
        color = ScaleCivilizationColor,
        romanNumeral = "VIII",
        chapterTitle = "Civilizations & Tech",
        chapterEmoji = "🏛️",
        unlockHint = "Develop settlements & culture in Civilization Chamber"
    ),
    COSMIC(
        id = "cosmic",
        label = "Cosmic",
        order = 8,
        color = ScaleCosmicColor,
        romanNumeral = "IX",
        chapterTitle = "Cosmic Anomalies",
        chapterEmoji = "🌌",
        unlockHint = "Probe Void, Stars & Paradox phenomena"
    );

    companion object {
        fun fromId(raw: String?): ScaleTier =
            entries.firstOrNull { it.id == raw } ?: MATERIAL
    }
}

enum class ForgeChamber(
    val id: String,
    val label: String,
    val emoji: String,
    val subtitle: String,
    val accent: Color
) {
    MATTER(
        id = "matter",
        label = "Matter",
        emoji = "⚛️",
        subtitle = "Subatomic particles, atoms, bonds & materials",
        accent = IonCyan
    ),
    COSMOS(
        id = "cosmos",
        label = "Planets",
        emoji = "🪐",
        subtitle = "Forge diverse planets, moons, stars & environments",
        accent = ScalePlanetColor
    ),
    LIFE_BIO(
        id = "life_bio",
        label = "Life & Bio",
        emoji = "🧬",
        subtitle = "Cells, flora, fauna, symbiosis & alien biology",
        accent = ScaleLifeTechColor
    ),
    CIVILIZATION(
        id = "civilization",
        label = "Civilization",
        emoji = "🏛️",
        subtitle = "Cultures, cities & tech shaped by your Active World",
        accent = ScaleCivilizationColor
    ),
    CONSCIOUSNESS(
        id = "consciousness",
        label = "Mind & Emotion",
        emoji = "🧠",
        subtitle = "Consciousness, feeling, breath & inner phenomena",
        accent = ScaleConsciousnessColor
    ),
    MOVEMENT(
        id = "movement",
        label = "Movement",
        emoji = "🏃",
        subtitle = "Kinematics, locomotion, velocity & metric distances (km)",
        accent = EmeraldNebula
    ),
    PARADOX(
        id = "paradox",
        label = "Paradox",
        emoji = "🌀",
        subtitle = "Superheavy decay chains, anomalies & lateral emergence",
        accent = PlasmaRose
    );

    companion object {
        fun fromId(raw: String?): ForgeChamber =
            entries.firstOrNull { it.id == raw } ?: MATTER
    }
}

enum class ForgeRoom(
    val id: String,
    val label: String,
    val shortLabel: String,
    val emoji: String,
    val subtitle: String,
    val defaultChamber: ForgeChamber,
    val accent: Color
) {
    MAIN(
        id = "main",
        label = "Main Room",
        shortLabel = "Main",
        emoji = "⚛️",
        subtitle = "Open infinite crucible — combine anything across your Masterlist",
        defaultChamber = ForgeChamber.MATTER,
        accent = IonCyan
    ),
    SOLAR_SYSTEM(
        id = "solar_system",
        label = "Solar System",
        shortLabel = "Solar",
        emoji = "☀️",
        subtitle = "Auto-orbit stars & planets into Inner, Goldilocks & Cryo zones",
        defaultChamber = ForgeChamber.COSMOS,
        accent = ScalePlanetColor
    ),
    CIVILIZATION(
        id = "civilization",
        label = "Civilization",
        shortLabel = "Civ",
        emoji = "🏛️",
        subtitle = "Seed society from scratch with your discovered Sentient Being",
        defaultChamber = ForgeChamber.CIVILIZATION,
        accent = ScaleCivilizationColor
    ),
    CONCEPTS(
        id = "concepts",
        label = "Words & Concepts",
        shortLabel = "Concepts",
        emoji = "💬",
        subtitle = "Caveman Grunts, limbs, actions, philosophies, science & humor",
        defaultChamber = ForgeChamber.CONSCIOUSNESS,
        accent = ScaleConsciousnessColor
    );

    companion object {
        fun fromId(raw: String?): ForgeRoom =
            entries.firstOrNull { it.id == raw?.trim()?.lowercase() } ?: MAIN
    }
}

enum class SolarOrbitBand(
    val id: String,
    val label: String,
    val tempHint: String,
    val accent: Color
) {
    INNER_TORRID("inner", "Inner Torrid", "Scorched core-ward orbit", PlasmaRose),
    GOLDILOCKS("goldilocks", "Goldilocks Zone", "Habitable liquid-water band", EmeraldNebula),
    OUTER_CRYO("outer", "Outer Cryo", "Deep icy & gas giant belt", ScaleAtomColor)
}

data class SolarSystemPlanetSlot(
    val element: EnrichedElement,
    val orbitBand: SolarOrbitBand
)

data class SolarSystemState(
    val stars: List<EnrichedElement>,
    val planets: List<SolarSystemPlanetSlot>,
    val innerPlanets: List<SolarSystemPlanetSlot>,
    val goldilocksPlanets: List<SolarSystemPlanetSlot>,
    val outerPlanets: List<SolarSystemPlanetSlot>,
    val biosphereIgnited: Boolean,
    val shieldedBiosphere: Boolean = false,
    val shieldSources: List<String> = emptyList()
) {
    val hasStar: Boolean get() = stars.isNotEmpty()
    val canCommissionSystem: Boolean get() = stars.isNotEmpty() && goldilocksPlanets.isNotEmpty()
}

object SolarSystemEvaluator {
    private val starKeywords = listOf("star", "sun", "sol", "dwarf", "giant_star", "pulsar", "binary_star")
    private val torridKeywords = listOf("lava", "magma", "volcan", "inferno", "scorched", "mercury", "torrid", "solar", "plasma")
    private val cryoKeywords = listOf("ice", "cryo", "frozen", "frost", "pluto", "neptune", "uranus", "comet", "gas_giant", "jupiter", "saturn", "methane")
    private val goldilocksKeywords = listOf("earth", "terra", "ocean", "water", "gaia", "temperate", "biosphere", "habitable", "lush", "eden", "verdant", "goldilocks")
    private val shieldKeywords = listOf("moon", "lunar", "satellite", "magnetic_field", "magnetosphere", "geomagnetic", "van_allen", "ozone")

    fun isStar(element: EnrichedElement): Boolean {
        if (element.element.starter) return false
        val s = element.element.slug.lowercase()
        val n = element.element.name.lowercase()
        val tags = element.element.tags.map { it.lowercase() }
        return (element.scale == ScaleTier.COSMIC || tags.contains("star") || tags.contains("stellar")) &&
            (starKeywords.any { s == it || n.contains(it) } || tags.contains("star"))
    }

    fun isShieldAsset(element: EnrichedElement): Boolean {
        if (element.element.starter) return false
        val text = "${element.element.slug} ${element.element.name} ${element.element.tags.joinToString(" ")}".lowercase()
        return shieldKeywords.any { text.contains(it) }
    }

    fun classifyOrbit(element: EnrichedElement): SolarOrbitBand {
        val text = "${element.element.slug} ${element.element.name} ${element.element.lore} ${element.element.tags.joinToString(" ")}".lowercase()
        return when {
            goldilocksKeywords.any { text.contains(it) } -> SolarOrbitBand.GOLDILOCKS
            torridKeywords.any { text.contains(it) } -> SolarOrbitBand.INNER_TORRID
            cryoKeywords.any { text.contains(it) } -> SolarOrbitBand.OUTER_CRYO
            else -> SolarOrbitBand.GOLDILOCKS
        }
    }

    fun evaluate(
        elements: List<EnrichedElement>,
        excludedSlugs: Set<String> = emptySet()
    ): SolarSystemState {
        val activePool = if (excludedSlugs.isEmpty()) {
            elements
        } else {
            elements.filterNot { it.element.slug in excludedSlugs }
        }
        val stars = activePool.filter { isStar(it) }
        val planetSlots = activePool
            .filter { it.scale == ScaleTier.PLANET && !it.element.starter }
            .map { SolarSystemPlanetSlot(element = it, orbitBand = classifyOrbit(it)) }
        val inner = planetSlots.filter { it.orbitBand == SolarOrbitBand.INNER_TORRID }
        val goldilocks = planetSlots.filter { it.orbitBand == SolarOrbitBand.GOLDILOCKS }
        val outer = planetSlots.filter { it.orbitBand == SolarOrbitBand.OUTER_CRYO }
        val shieldSources = activePool
            .filter { isShieldAsset(it) }
            .map { it.element.name }
            .distinct()
        val biosphereIgnited = stars.isNotEmpty() && goldilocks.isNotEmpty()
        return SolarSystemState(
            stars = stars,
            planets = planetSlots,
            innerPlanets = inner,
            goldilocksPlanets = goldilocks,
            outerPlanets = outer,
            biosphereIgnited = biosphereIgnited,
            shieldedBiosphere = biosphereIgnited && shieldSources.isNotEmpty(),
            shieldSources = shieldSources
        )
    }
}

enum class DetectorCharge(val id: String, val symbol: String) {
    POSITIVE("positive", "+1"),
    NEUTRAL("neutral", "0"),
    NEGATIVE("negative", "-1");

    companion object {
        fun fromId(raw: String?): DetectorCharge = when (raw?.trim()?.lowercase()) {
            "positive", "+1", "+" -> POSITIVE
            "negative", "-1", "-" -> NEGATIVE
            else -> NEUTRAL
        }
    }
}

enum class DetectorMassClass(val id: String) {
    LIGHT("light"),
    MEDIUM("medium"),
    HEAVY("heavy");

    companion object {
        fun fromId(raw: String?): DetectorMassClass = when (raw?.trim()?.lowercase()) {
            "light", "low" -> LIGHT
            "heavy", "high" -> HEAVY
            else -> MEDIUM
        }
    }
}

data class DetectorTelemetry(
    val charge: DetectorCharge = DetectorCharge.NEUTRAL,
    val massClass: DetectorMassClass = DetectorMassClass.MEDIUM,
    val showerIntensity: Float = 0.55f,
    val primarySlugSeed: Int = 1
) {
    companion object {
        fun deterministicFor(
            slug: String,
            direction: ReactionDirection,
            condition: ForgeCondition,
            reactantCount: Int
        ): DetectorTelemetry {
            val hash = slug.hashCode()
            val charge = when {
                condition == ForgeCondition.QUANTUM_CHAOS -> if (hash % 2 == 0) DetectorCharge.POSITIVE else DetectorCharge.NEGATIVE
                direction == ReactionDirection.DECAY -> DetectorCharge.NEGATIVE
                direction == ReactionDirection.ASCEND -> DetectorCharge.POSITIVE
                else -> when (kotlin.math.abs(hash) % 3) {
                    0 -> DetectorCharge.POSITIVE
                    1 -> DetectorCharge.NEGATIVE
                    else -> DetectorCharge.NEUTRAL
                }
            }
            val mass = when {
                reactantCount >= 4 || condition == ForgeCondition.HIGH_PRESSURE -> DetectorMassClass.HEAVY
                direction == ReactionDirection.DECAY -> DetectorMassClass.LIGHT
                else -> when (kotlin.math.abs(hash / 3) % 3) {
                    0 -> DetectorMassClass.LIGHT
                    1 -> DetectorMassClass.MEDIUM
                    else -> DetectorMassClass.HEAVY
                }
            }
            val intensity = (0.35f + (reactantCount * 0.12f) +
                if (condition == ForgeCondition.QUANTUM_CHAOS || condition == ForgeCondition.STELLAR_HEAT) 0.18f else 0f)
                .coerceIn(0.2f, 1.0f)
            return DetectorTelemetry(
                charge = charge,
                massClass = mass,
                showerIntensity = intensity,
                primarySlugSeed = kotlin.math.abs(hash) + 1
            )
        }
    }
}

data class WorldProfile(
    val slug: String,
    val name: String,
    val emoji: String,
    val biomeHint: String
)

data class InterplanetaryStatus(
    val unlocked: Boolean,
    val planetsCount: Int,
    val civBreakthroughCount: Int,
    val unlockSourceLabel: String
)

enum class ThematicLens(val id: String, val label: String, val description: String) {
    BALANCED("balanced", "Balanced Cosmos", "Authentic science scaling seamlessly into invention"),
    ASTROPHYSICS("astrophysics", "Astrophysics", "Leans toward stellar cores, nebulae, and relativity"),
    CHEMISTRY("chemistry", "Pure Chemistry", "Prioritizes real bonds, isotopes, and lab compounds"),
    BIOTECH("biotech", "Biotech & Life", "Favors amino acids, cells, ecology, and bio-engineering"),
    SCI_FI("sci_fi", "Hard Sci-Fi", "Steers macro synthesis toward future tech and megastructures"),
    MYTHIC("mythic", "Cosmic Myth", "Blends scientific origins with poetic celestial archetypes"),
    SURREAL("surreal", "Surreal Emergence", "Encourages unexpected lateral leaps and conceptual wonders");

    companion object {
        fun fromId(raw: String?): ThematicLens =
            entries.firstOrNull { it.id == raw } ?: BALANCED
    }
}

enum class ReactionDirection(val id: String, val label: String) {
    ORIGIN("origin", "Big Bang Origin"),
    ASCEND("ascend", "Chain Up"),
    DECAY("decay", "Decay / Split Down"),
    EMERGE("emerge", "Emergent Shift");

    companion object {
        fun fromId(raw: String?): ReactionDirection =
            entries.firstOrNull { it.id == raw } ?: ASCEND
    }
}

enum class RarityTier(
    val label: String,
    val badgeText: String,
    val color: Color,
    val rankOrder: Int
) {
    UNIQUE("Unique", "Unique • Only You", RarityUniqueColor, 0),
    MYTHIC("Mythic", "Mythic", RarityMythicColor, 1),
    RARE("Rare", "Rare", RarityRareColor, 2),
    UNCOMMON("Uncommon", "Uncommon", RarityUncommonColor, 3),
    COMMON("Common", "Common", RarityCommonColor, 4);

    companion object {
        fun fromGlobalStat(stat: GlobalElementStat?, currentUid: String): RarityTier {
            if (stat == null) return COMMON
            val count = stat.discoveryCount
            return when {
                count <= 1L && stat.firstDiscovererUid == currentUid -> UNIQUE
                count <= 4L -> MYTHIC
                count <= 19L -> RARE
                count <= 99L -> UNCOMMON
                else -> COMMON
            }
        }
    }
}

enum class CornerAnchor(
    val id: String,
    val label: String,
    val symbol: String,
    val emoji: String,
    val scaleTier: ScaleTier,
    val lore: String,
    val hint: String
) {
    ATOMS(
        id = "atoms",
        label = "Atoms",
        symbol = "Z",
        emoji = "⚛️",
        scaleTier = ScaleTier.ATOM,
        lore = "Nuclei bound by electron shells — the periodic building blocks of chemistry.",
        hint = "Drag or tap Atoms into the Crucible"
    ),
    ENERGY(
        id = "energy",
        label = "Energy",
        symbol = "E=mc²",
        emoji = "⚡",
        scaleTier = ScaleTier.SUBATOMIC,
        lore = "Pure kinetic, thermal, and electromagnetic potential driving every reaction.",
        hint = "Drag or tap Energy into the Crucible"
    ),
    VOID(
        id = "void",
        label = "Void",
        symbol = "∅",
        emoji = "🕳️",
        scaleTier = ScaleTier.COSMIC,
        lore = "Quantum vacuum and curved spacetime ready for symmetry breaking or decay.",
        hint = "Drag or tap Void into the Crucible"
    ),
    MATTER(
        id = "matter",
        label = "Matter",
        symbol = "M",
        emoji = "🪨",
        scaleTier = ScaleTier.MATERIAL,
        lore = "Condensed baryonic substance bridging microscopic bonds and macro worlds.",
        hint = "Drag or tap Matter into the Crucible"
    );

    fun toDiscoveredElement(): DiscoveredElement = DiscoveredElement(
        slug = id,
        name = label,
        symbolOrFormula = symbol,
        emoji = emoji,
        scaleTier = scaleTier.id,
        lore = lore,
        tags = listOf("base", scaleTier.id),
        recipeFormula = "Static Corner Anchor",
        reactionDirection = ReactionDirection.ORIGIN.id,
        starter = true
    )
}

@Keep
@IgnoreExtraProperties
data class UserUniverse(
    val userId: String = "",
    val displayName: String = "",
    val bigBangTriggered: Boolean = false,
    val universeSeed: Long = 1L,
    val thematicLens: String = ThematicLens.BALANCED.id,
    val customInterests: String = "",
    val discoveryCount: Long = 0L,
    val uniqueCount: Long = 0L,
    val coinedCount: Long = 0L,
    val activeEpoch: Int = 1,
    val unlockedCorners: List<String> = emptyList(),
    val recentElementNames: List<String> = emptyList(),
    val dominantTags: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DiscoveredElement(
    @DocumentId val slug: String = "",
    val name: String = "",
    val symbolOrFormula: String = "",
    val emoji: String = "⚛️",
    val scaleTier: String = ScaleTier.ATOM.id,
    val lore: String = "",
    val tags: List<String> = emptyList(),
    val recipeFormula: String = "",
    val reactionDirection: String = ReactionDirection.ORIGIN.id,
    val starter: Boolean = false,
    val coinedByPlayer: Boolean = false,
    val isRealWorldConcept: Boolean = true,
    val discoveredByName: String = "",
    @ServerTimestamp val discoveredAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CraftRecipe(
    @DocumentId val comboKey: String = "",
    val condition: String = ForgeCondition.AMBIENT.id,
    val ingredientNames: List<String> = emptyList(),
    val primarySlug: String = "",
    val primaryName: String = "",
    val primaryEmoji: String = "⚛️",
    val byproductSlugs: List<String> = emptyList(),
    val byproductNames: List<String> = emptyList(),
    val chainSteps: List<String> = emptyList(),
    val reactionDirection: String = ReactionDirection.ASCEND.id,
    val reactionExplanation: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GlobalElementStat(
    @DocumentId val slug: String = "",
    val name: String = "",
    val symbolOrFormula: String = "",
    val emoji: String = "⚛️",
    val scaleTier: String = ScaleTier.ATOM.id,
    val discoveryCount: Long = 1L,
    val firstDiscovererUid: String = "",
    val firstDiscovererName: String = "",
    val isRealWorldConcept: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GlobalRecipeStat(
    @DocumentId val comboKey: String = "",
    val primarySlug: String = "",
    val primaryName: String = "",
    val ingredientNames: List<String> = emptyList(),
    val roomId: String = ForgeRoom.MAIN.id,
    val craftCount: Long = 1L,
    val firstDiscovererUid: String = "",
    val firstDiscovererName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val popularityLabel: String
        get() = when {
            craftCount <= 1L -> "1-of-1 Rare Recipe"
            craftCount <= 5L -> "Mythic Recipe ($craftCount crafts)"
            craftCount <= 25L -> "Rare Recipe ($craftCount crafts)"
            craftCount <= 100L -> "Uncommon Recipe ($craftCount crafts)"
            else -> "Common Recipe ($craftCount crafts)"
        }
}

data class SynthesizedItemDraft(
    val slug: String,
    val name: String,
    val symbolOrFormula: String,
    val emoji: String,
    val scaleTier: ScaleTier,
    val lore: String,
    val tags: List<String>,
    val isRealWorldConcept: Boolean = true
)

data class SynthesisDraft(
    val primary: SynthesizedItemDraft,
    val byproducts: List<SynthesizedItemDraft>,
    val chainSteps: List<String>,
    val reactionDirection: ReactionDirection,
    val reactionExplanation: String,
    val detectorTelemetry: DetectorTelemetry = DetectorTelemetry.deterministicFor(
        slug = primary.slug,
        direction = reactionDirection,
        condition = ForgeCondition.AMBIENT,
        reactantCount = 2
    ),
    val animationType: ReactionAnimationType? = null,
    val novaNote: String = "",
    val bucketTag: String? = null
)

data class EnrichedElement(
    val element: DiscoveredElement,
    val globalStat: GlobalElementStat?,
    val rarity: RarityTier
) {
    val scale: ScaleTier get() = ScaleTier.fromId(element.scaleTier)
    val direction: ReactionDirection get() = ReactionDirection.fromId(element.reactionDirection)
    val globalCount: Long get() = globalStat?.discoveryCount ?: 1L
    val isRealWorldConcept: Boolean get() = globalStat?.isRealWorldConcept ?: element.isRealWorldConcept
    val canBeCoined: Boolean get() = !element.starter && !isRealWorldConcept
    val isPurpleMythical: Boolean get() = !element.starter && !isRealWorldConcept
    val isGoldFirstDiscovery: Boolean get() = !element.starter && isRealWorldConcept && globalCount <= 1L
    val firstDiscovererLabel: String?
        get() {
            val name = globalStat?.firstDiscovererName?.takeIf { it.isNotBlank() }
                ?: element.discoveredByName.takeIf { it.isNotBlank() }
            return when {
                element.starter -> null
                isPurpleMythical && name != null -> "Mythical • Coined by $name"
                isPurpleMythical -> "Mythical • Uncharted Concept"
                isGoldFirstDiscovery && name != null -> "First Discovered by $name"
                isGoldFirstDiscovery -> "First Real-World Discovery"
                name != null -> "First cataloged by $name"
                else -> null
            }
        }
}

data class ReactionOutcome(
    val comboKey: String,
    val condition: ForgeCondition,
    val ingredientNames: List<String>,
    val primary: EnrichedElement,
    val primaryIsNew: Boolean,
    val byproducts: List<Pair<EnrichedElement, Boolean>>,
    val chainSteps: List<String>,
    val direction: ReactionDirection,
    val explanation: String,
    val wasRecalled: Boolean,
    val unlockedCornerNow: CornerAnchor? = null,
    val detectorTelemetry: DetectorTelemetry = DetectorTelemetry(),
    val globalRecipeStat: GlobalRecipeStat? = null,
    val catalyst: RoomCatalyst = RoomCatalyst.MAIN_NORMAL,
    val animationType: ReactionAnimationType = ReactionAnimationType.ORBITAL_ACCRETION,
    val novaNote: String = ""
)

data class CompanionComboSuggestion(
    val title: String,
    val reactantNames: List<String>,
    val recommendedCondition: ForgeCondition,
    val reason: String,
    val missingReactants: List<String> = emptyList()
)

data class CompanionResponse(
    val reply: String,
    val suggestions: List<CompanionComboSuggestion>
)

object ForgeIds {
    fun slugify(raw: String): String {
        val normalized = raw.trim().lowercase()
            .replace("₂", "2")
            .replace("₃", "3")
            .replace("₄", "4")
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .take(64)
        if (normalized.isNotEmpty()) return normalized
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(raw.toByteArray())
            .take(6)
            .joinToString("") { "%02x".format(it) }
        return "el_$digest"
    }

    fun buildComboKey(
        slugs: List<String>,
        condition: ForgeCondition,
        chamber: ForgeChamber = ForgeChamber.MATTER,
        activeWorldSlug: String = "",
        room: ForgeRoom = ForgeRoom.MAIN,
        catalyst: RoomCatalyst? = null
    ): String {
        val sorted = slugs.map { slugify(it) }.sorted()
        val normCondition = (catalyst?.id ?: condition.id).trim().lowercase()
        val normChamber = chamber.id.trim().lowercase()
        val normRoom = room.id.trim().lowercase()
        val roomPart = if (room == ForgeRoom.MAIN) "" else "__$normRoom"
        val scopeSuffix = when (chamber) {
            ForgeChamber.MATTER -> "$normCondition$roomPart"
            ForgeChamber.CIVILIZATION -> {
                val world = slugify(activeWorldSlug.ifBlank { ForgeWorlds.DEFAULT_WORLD.slug })
                "${normCondition}__${normChamber}__${world}$roomPart"
            }
            else -> "${normCondition}__${normChamber}$roomPart"
        }
        val raw = "${sorted.joinToString("__")}__$scopeSuffix"
        if (raw.length <= 120) return raw
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(raw.toByteArray())
            .take(8)
            .joinToString("") { "%02x".format(it) }
        return "rx_${sorted.joinToString("_").take(76)}_${normChamber.take(8)}_$digest"
    }

    fun seedForUid(uid: String): Long {
        val hash = uid.hashCode().toLong() and 0x7FFFFFFFL
        return (hash % 999_998L) + 1L
    }
}

object ForgeWorlds {
    val DEFAULT_WORLD = WorldProfile(
        slug = "primordial_terra",
        name = "Primordial Terra",
        emoji = "🌍",
        biomeHint = "Temperate silicate-water cradle world"
    )

    private val spacefaringKeywords = listOf(
        "rocket", "orbital", "spaceflight", "starship", "interplanetary",
        "warp", "wormhole", "satellite", "colony_ship", "probe", "hyperdrive", "ftl"
    )

    fun extractWorldTag(element: DiscoveredElement): String? =
        element.tags.firstOrNull { it.startsWith("world:") }
            ?.removePrefix("world:")
            ?.takeIf { it.isNotBlank() }

    fun withWorldTag(tags: List<String>, worldSlug: String): List<String> {
        val cleanWorldTag = "world:${ForgeIds.slugify(worldSlug).take(32)}"
        val filtered = tags.filterNot { it.startsWith("world:") }
        return (listOf(cleanWorldTag) + filtered).distinct().take(5)
    }

    fun toWorldProfile(element: DiscoveredElement): WorldProfile = WorldProfile(
        slug = element.slug,
        name = element.name,
        emoji = element.emoji,
        biomeHint = element.lore.ifBlank { "Custom forged planetary world" }
    )

    fun hasForgedPlanet(elements: List<EnrichedElement>): Boolean =
        elements.any { it.scale == ScaleTier.PLANET }

    fun availableWorlds(elements: List<EnrichedElement>): List<WorldProfile> {
        val forged = elements
            .filter { it.scale == ScaleTier.PLANET }
            .map { toWorldProfile(it.element) }
        return if (forged.isNotEmpty()) {
            forged.distinctBy { it.slug }
        } else {
            listOf(DEFAULT_WORLD)
        }
    }

    fun evaluateCheckpoint(elements: List<EnrichedElement>): InterplanetaryStatus {
        val planetCount = elements.count { it.scale == ScaleTier.PLANET }
        val civItems = elements.count { it.scale == ScaleTier.CIVILIZATION || it.scale == ScaleTier.LIFE_TECH }
        val spaceItem = elements.firstOrNull { el ->
            val slug = el.element.slug.lowercase()
            val name = el.element.name.lowercase()
            spacefaringKeywords.any { kw -> slug.contains(kw) || name.contains(kw) }
        }
        val unlockedByMilestone = planetCount >= 2 && civItems >= 4
        val unlocked = spaceItem != null || unlockedByMilestone
        val source = when {
            spaceItem != null -> "Unlocked via ${spaceItem.element.name}"
            unlockedByMilestone -> "Unlocked ($planetCount worlds • $civItems breakthroughs)"
            else -> "Requires Spaceflight tech OR 2 Planets + 4 Civ/Life discoveries ($planetCount/2 worlds, $civItems/4)"
        }
        return InterplanetaryStatus(
            unlocked = unlocked,
            planetsCount = planetCount,
            civBreakthroughCount = civItems,
            unlockSourceLabel = source
        )
    }
}

data class CodexChapterSummary(
    val scale: ScaleTier,
    val unlocked: Boolean,
    val count: Int,
    val latestItem: EnrichedElement?
)

data class IndexedDiscovery(
    val discoveryNumber: Int,
    val item: EnrichedElement
)

object CodexOrganizer {

    private val ignoredMetaTags = setOf(
        "base", "offline", "sandbox", "byproduct",
        "matter", "cosmos", "life_bio", "civilization", "consciousness", "paradox",
        "subatomic", "atom", "molecule", "material", "planet", "life_tech", "cosmic",
        "ambient", "cryo", "stellar_heat", "high_pressure", "quantum_chaos"
    )

    fun chronologicalOrder(elements: List<EnrichedElement>): List<EnrichedElement> {
        return elements.sortedWith(
            compareBy<EnrichedElement>(
                { if (it.element.starter) 0 else 1 },
                { it.element.discoveredAt?.seconds ?: Long.MAX_VALUE },
                { it.element.discoveredAt?.nanoseconds ?: Int.MAX_VALUE },
                { it.element.name.lowercase() }
            )
        )
    }

    fun indexChronologically(
        elements: List<EnrichedElement>,
        newestFirst: Boolean = false
    ): List<IndexedDiscovery> {
        val indexed = chronologicalOrder(elements).mapIndexed { index, item ->
            IndexedDiscovery(discoveryNumber = index + 1, item = item)
        }
        return if (newestFirst) indexed.reversed() else indexed
    }

    fun buildChapters(elements: List<EnrichedElement>): List<CodexChapterSummary> {
        val grouped = elements.groupBy { it.scale }
        return ScaleTier.entries.map { tier ->
            val tierItems = grouped[tier].orEmpty()
            val latest = chronologicalOrder(tierItems).lastOrNull()
            CodexChapterSummary(
                scale = tier,
                unlocked = tierItems.isNotEmpty(),
                count = tierItems.size,
                latestItem = latest
            )
        }
    }

    fun extractDynamicTopics(elements: List<EnrichedElement>): List<Pair<String, Int>> {
        val counts = mutableMapOf<String, Int>()
        elements.forEach { enriched ->
            enriched.element.tags
                .map { it.trim().lowercase() }
                .filter { tag ->
                    tag.isNotBlank() &&
                        !tag.startsWith("world:") &&
                        tag !in ignoredMetaTags
                }
                .distinct()
                .forEach { tag ->
                    counts[tag] = (counts[tag] ?: 0) + 1
                }
        }
        return counts.entries
            .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
            .take(16)
            .map { it.key to it.value }
    }
}

data class NovaTurnRecord(
    val question: String,
    val reply: String,
    val timestampMs: Long = System.currentTimeMillis()
)

data class NovaWindowState(
    val windowNumber: Int = 1,
    val turns: List<NovaTurnRecord> = emptyList(),
    val maxTurnsPerWindow: Int = 6,
    val condensedBrief: String = "",
    val lastHandoffNotice: String? = null
)

object NovaContextCondenser {
    fun buildDeterministicBrief(
        priorBrief: String,
        turns: List<NovaTurnRecord>,
        sqlTelemetryDigest: String,
        progression: ProgressionSnapshot?
    ): String {
        val recentQuestions = turns.takeLast(3).joinToString(" | ") { turn ->
            "Q:${turn.question.take(55)} -> A:${turn.reply.take(70)}"
        }.ifBlank { "No prior turns" }
        val priorPart = priorBrief.trim().take(120).takeIf { it.isNotBlank() }?.let { "Prior: $it | " }.orEmpty()
        val epochPart = progression?.let {
            "Epoch:${it.currentEpoch.shortLabel}(${it.maxSlots}slots) Goal:${it.nextStepPrompt.take(90)}"
        }.orEmpty()
        return "${priorPart}${sqlTelemetryDigest.take(180)} | $epochPart | $recentQuestions"
            .trim()
            .take(500)
    }
}

