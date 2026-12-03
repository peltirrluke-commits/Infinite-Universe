package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AstralViolet
import com.example.ui.theme.EmeraldNebula
import com.example.ui.theme.IonCyan
import com.example.ui.theme.MoltenGold
import com.example.ui.theme.PlasmaRose
import com.example.ui.theme.ScaleAtomColor
import com.example.ui.theme.ScaleCivilizationColor
import com.example.ui.theme.ScaleConsciousnessColor
import com.example.ui.theme.ScaleLifeTechColor
import com.example.ui.theme.ScalePlanetColor
import java.util.Calendar

enum class RoomCatalyst(
    val id: String,
    val room: ForgeRoom,
    val label: String,
    val shortHint: String,
    val legacyCondition: ForgeCondition,
    val promptDirective: String,
    val accent: Color
) {
    // MAIN ROOM ("The Lab") — preserves exact legacy wire IDs for backwards compatibility
    MAIN_NORMAL(
        id = ForgeCondition.AMBIENT.id,
        room = ForgeRoom.MAIN,
        label = "Normal",
        shortHint = "Balanced 298K room equilibrium — steady bonds & baseline chemistry.",
        legacyCondition = ForgeCondition.AMBIENT,
        promptDirective = "Standard equilibrium lab mixing.",
        accent = IonCyan
    ),
    MAIN_COLD(
        id = ForgeCondition.CRYO.id,
        room = ForgeRoom.MAIN,
        label = "Cold",
        shortHint = "Deep cryo condensation freezes gases and slows volatile reactions.",
        legacyCondition = ForgeCondition.CRYO,
        promptDirective = "Cryogenic near-absolute-zero condensation and Bose/ice stability.",
        accent = ScaleAtomColor
    ),
    MAIN_HEAT(
        id = ForgeCondition.STELLAR_HEAT.id,
        room = ForgeRoom.MAIN,
        label = "Heat",
        shortHint = "Extreme plasma furnace ignites fusion, smelting, and exothermic fire.",
        legacyCondition = ForgeCondition.STELLAR_HEAT,
        promptDirective = "Extreme thermal & stellar plasma ignition.",
        accent = MoltenGold
    ),
    MAIN_CRUSH(
        id = ForgeCondition.HIGH_PRESSURE.id,
        room = ForgeRoom.MAIN,
        label = "Crush",
        shortHint = "Crushing planetary-core pressure forges crystals, diamonds & dense alloys.",
        legacyCondition = ForgeCondition.HIGH_PRESSURE,
        promptDirective = "High-pressure geological & metallic compression.",
        accent = EmeraldNebula
    ),
    MAIN_CHAOS(
        id = ForgeCondition.QUANTUM_CHAOS.id,
        room = ForgeRoom.MAIN,
        label = "Chaos",
        shortHint = "High-energy quantum collider splits nuclei and forces weird anomalies.",
        legacyCondition = ForgeCondition.QUANTUM_CHAOS,
        promptDirective = "High-energy collider decay, antimatter & lateral paradoxes.",
        accent = PlasmaRose
    ),

    // SOLAR SYSTEM ROOM
    SOLAR_TIDAL_LOCK(
        id = "solar_tidal_lock",
        room = ForgeRoom.SOLAR_SYSTEM,
        label = "Tidal Lock",
        shortHint = "One hemisphere bakes in endless noon while the far side stays frozen.",
        legacyCondition = ForgeCondition.HIGH_PRESSURE,
        promptDirective = "Tidal locking: permanent day/night sides, twilight belts, eyeball worlds.",
        accent = ScalePlanetColor
    ),
    SOLAR_FLARE(
        id = "solar_solar_flare",
        room = ForgeRoom.SOLAR_SYSTEM,
        label = "Solar Flare",
        shortHint = "Coronal radiation strips weak atmospheres and supercharges magnetic fields.",
        legacyCondition = ForgeCondition.STELLAR_HEAT,
        promptDirective = "Intense coronal mass ejections, aurora storms, stellar stripping & fusion.",
        accent = MoltenGold
    ),
    SOLAR_ORBITAL_RESONANCE(
        id = "solar_orbital_resonance",
        room = ForgeRoom.SOLAR_SYSTEM,
        label = "Orbital Resonance",
        shortHint = "Harmonic gravity synchronizes moons, rings, and stable habitable belts.",
        legacyCondition = ForgeCondition.AMBIENT,
        promptDirective = "Gravitational orbital resonance: stable moons, ring shepherds, shielded biospheres.",
        accent = IonCyan
    ),
    SOLAR_NEBULAR_ACCRETION(
        id = "solar_nebular_accretion",
        room = ForgeRoom.SOLAR_SYSTEM,
        label = "Nebular Accretion",
        shortHint = "Cold protoplanetary dust spirals coalesce into gas giants and cores.",
        legacyCondition = ForgeCondition.CRYO,
        promptDirective = "Protoplanetary disk accretion, planetesimals, icy comets & nascent stars.",
        accent = ScaleAtomColor
    ),

    // CIVILIZATION ROOM
    CIV_SCARCITY(
        id = "civ_scarcity",
        room = ForgeRoom.CIVILIZATION,
        label = "Scarcity",
        shortHint = "Fierce resource competition drives fortifications, rationing & grit.",
        legacyCondition = ForgeCondition.HIGH_PRESSURE,
        promptDirective = "Resource scarcity: survival engineering, rationing, armor, austerity.",
        accent = PlasmaRose
    ),
    CIV_SURPLUS(
        id = "civ_surplus",
        room = ForgeRoom.CIVILIZATION,
        label = "Surplus",
        shortHint = "Abundant harvests and energy spark architecture, art & leisure.",
        legacyCondition = ForgeCondition.AMBIENT,
        promptDirective = "Material abundance: granaries, monuments, arts, civic prosperity.",
        accent = EmeraldNebula
    ),
    CIV_TRADE_ROUTE(
        id = "civ_trade_route",
        room = ForgeRoom.CIVILIZATION,
        label = "Trade Route",
        shortHint = "Caravans and shipping lanes exchange goods, currency & diplomacy.",
        legacyCondition = ForgeCondition.STELLAR_HEAT,
        promptDirective = "Inter-regional commerce, navigation, markets, treaties & cultural exchange.",
        accent = MoltenGold
    ),
    CIV_BUREAUCRATIC_AUDIT(
        id = "civ_bureaucratic_audit",
        room = ForgeRoom.CIVILIZATION,
        label = "Bureaucratic Audit",
        shortHint = "Red tape, permits & compliance forms standardize chaotic inventions.",
        legacyCondition = ForgeCondition.CRYO,
        promptDirective = "Bureaucratic governance, tax codes, licenses, paperwork & dry institutions.",
        accent = ScaleCivilizationColor
    ),
    CIV_EXISTENTIAL_CRISIS(
        id = "civ_existential_crisis",
        room = ForgeRoom.CIVILIZATION,
        label = "Existential Crisis",
        shortHint = "Planetary-scale dilemmas force radical moonshots or philosophy.",
        legacyCondition = ForgeCondition.QUANTUM_CHAOS,
        promptDirective = "Civilizational turning point: radical survival tech, dread or transcendence.",
        accent = AstralViolet
    ),

    // WORDS & CONCEPTS ROOM
    WORDS_LITERAL(
        id = "words_literal",
        room = ForgeRoom.CONCEPTS,
        label = "Literal",
        shortHint = "Blunt, matter-of-fact meanings anchored to physical behavior.",
        legacyCondition = ForgeCondition.AMBIENT,
        promptDirective = "Literal linguistic meaning, physical action verbs & plain definitions.",
        accent = IonCyan
    ),
    WORDS_METAPHOR(
        id = "words_metaphor",
        room = ForgeRoom.CONCEPTS,
        label = "Metaphor",
        shortHint = "Poetic leaps turn concrete objects into emotional archetypes.",
        legacyCondition = ForgeCondition.STELLAR_HEAT,
        promptDirective = "Poetic metaphor, allegory, symbolic resonance & philosophical wisdom.",
        accent = ScaleConsciousnessColor
    ),
    WORDS_SARCASM(
        id = "words_sarcasm",
        room = ForgeRoom.CONCEPTS,
        label = "Sarcasm",
        shortHint = "Deadpan irony flips earnest ideas into witty Bureau observations.",
        legacyCondition = ForgeCondition.QUANTUM_CHAOS,
        promptDirective = "Dry wit, deadpan Bureau irony, absurd comedy & affectionate roasting.",
        accent = PlasmaRose
    ),
    WORDS_AXIOM(
        id = "words_axiom",
        room = ForgeRoom.CONCEPTS,
        label = "Axiom",
        shortHint = "Crystallizes raw experience into formal logic, theorems & laws.",
        legacyCondition = ForgeCondition.CRYO,
        promptDirective = "Formal axioms, mathematics, logic laws & foundational philosophical relics.",
        accent = MoltenGold
    ),
    WORDS_PROPAGANDA(
        id = "words_propaganda",
        room = ForgeRoom.CONCEPTS,
        label = "Propaganda",
        shortHint = "Amplifies slogans, myths & civic persuasion across populations.",
        legacyCondition = ForgeCondition.HIGH_PRESSURE,
        promptDirective = "Rhetoric, slogans, mythic framing & mass persuasion concepts.",
        accent = EmeraldNebula
    );

    companion object {
        fun forRoom(room: ForgeRoom): List<RoomCatalyst> = entries.filter { it.room == room }

        fun defaultForRoom(room: ForgeRoom): RoomCatalyst = when (room) {
            ForgeRoom.MAIN -> MAIN_NORMAL
            ForgeRoom.SOLAR_SYSTEM -> SOLAR_ORBITAL_RESONANCE
            ForgeRoom.CIVILIZATION -> CIV_SURPLUS
            ForgeRoom.CONCEPTS -> WORDS_LITERAL
        }

        fun fromId(raw: String?, fallbackRoom: ForgeRoom = ForgeRoom.MAIN): RoomCatalyst {
            val clean = raw?.trim()?.lowercase()
            return entries.firstOrNull { it.id == clean } ?: defaultForRoom(fallbackRoom)
        }

        fun fromLegacyCondition(condition: ForgeCondition, room: ForgeRoom): RoomCatalyst {
            return entries.firstOrNull { it.room == room && it.legacyCondition == condition }
                ?: defaultForRoom(room)
        }
    }
}

data class CommissionedStarSystem(
    val id: String,
    val name: String,
    val starName: String,
    val starEmoji: String,
    val goldilocksPlanetName: String,
    val goldilocksPlanetEmoji: String,
    val planetCount: Int,
    val shieldedBiosphere: Boolean,
    val dominantSpecies: String?,
    val notableIncident: String?,
    val archivedSlugs: List<String> = emptyList(),
    val commissionedAtMs: Long = System.currentTimeMillis()
)

data class CivilizationCradleState(
    val foundingSpeciesName: String?,
    val foundingSpeciesEmoji: String,
    val hasSubsistence: Boolean,
    val hasShelterOrTools: Boolean,
    val hasCultureOrLaw: Boolean
) {
    val pillarsCompleteCount: Int
        get() = listOf(hasSubsistence, hasShelterOrTools, hasCultureOrLaw).count { it }
    val readyForGovernance: Boolean
        get() = hasSubsistence && hasShelterOrTools
}

object CivilizationCradleEvaluator {
    private val subsistenceKeywords = listOf(
        "hunting", "hunt", "farming", "farm", "agriculture", "harvest", "forag",
        "fishing", "fire", "cook", "bread", "grain", "plow"
    )
    private val shelterToolKeywords = listOf(
        "architecture", "shelter", "hut", "house", "city", "village", "tool",
        "hammer", "axe", "spear", "stone", "brick", "wheel", "masonry", "forge"
    )
    private val cultureLawKeywords = listOf(
        "law", "culture", "art", "music", "tax", "bureaucracy", "senate",
        "parliament", "constitution", "writing", "script", "religion", "myth", "trade", "currency"
    )
    private val governanceAttemptKeywords = listOf(
        "tax", "law", "parliament", "senate", "bureaucracy", "government", "treaty",
        "constitution", "election", "audit", "currency", "monarchy", "republic", "permit"
    )

    fun evaluate(
        elements: List<EnrichedElement>,
        progression: ProgressionSnapshot
    ): CivilizationCradleState {
        val nonStarters = elements.filterNot { it.element.starter }
        val hasSubsistence = progression.hasSubsistence || nonStarters.any { el ->
            val txt = "${el.element.slug} ${el.element.name} ${el.element.tags.joinToString(" ")}".lowercase()
            subsistenceKeywords.any { txt.contains(it) }
        }
        val hasShelterOrTools = progression.hasArchitecture || nonStarters.any { el ->
            val txt = "${el.element.slug} ${el.element.name} ${el.element.tags.joinToString(" ")}".lowercase()
            shelterToolKeywords.any { txt.contains(it) }
        }
        val hasCultureOrLaw = nonStarters.any { el ->
            val txt = "${el.element.slug} ${el.element.name} ${el.element.tags.joinToString(" ")}".lowercase()
            cultureLawKeywords.any { txt.contains(it) }
        }
        return CivilizationCradleState(
            foundingSpeciesName = progression.foundingSentientBeing?.name,
            foundingSpeciesEmoji = progression.foundingSentientBeing?.emoji ?: "🧑",
            hasSubsistence = hasSubsistence,
            hasShelterOrTools = hasShelterOrTools,
            hasCultureOrLaw = hasCultureOrLaw
        )
    }

    fun isPrematureGovernanceAttempt(
        reactants: List<DiscoveredElement>,
        catalyst: RoomCatalyst,
        cradle: CivilizationCradleState
    ): Boolean {
        if (cradle.readyForGovernance) return false
        if (catalyst == RoomCatalyst.CIV_BUREAUCRATIC_AUDIT) return true
        return reactants.any { el ->
            val txt = "${el.slug} ${el.name} ${el.tags.joinToString(" ")}".lowercase()
            governanceAttemptKeywords.any { txt.contains(it) }
        }
    }
}

object PhilosophicalRelicEvaluator {
    private val conceptTags = setOf(
        "concept", "philosophy", "philosophical_relic", "mind", "emotion",
        "language", "logic", "metaphor", "sarcasm", "axiom", "virtue", "idea"
    )

    fun isAbstractConcept(element: DiscoveredElement): Boolean {
        if (element.starter) return false
        val scale = ScaleTier.fromId(element.scaleTier)
        val tags = element.tags.map { it.lowercase() }.toSet()
        return scale == ScaleTier.CONSCIOUSNESS || tags.any { it in conceptTags }
    }

    fun isPhilosophicalRelic(element: DiscoveredElement): Boolean {
        if (element.starter) return false
        val tags = element.tags.map { it.lowercase() }
        return tags.contains("philosophical_relic") ||
            (tags.contains("relic") && ScaleTier.fromId(element.scaleTier) == ScaleTier.CONSCIOUSNESS) ||
            element.slug.startsWith("axiom_") ||
            element.name.contains("Doctrine", ignoreCase = true) ||
            element.name.contains("Theorem", ignoreCase = true) ||
            element.name.contains("Ethos", ignoreCase = true)
    }

    fun availableRelics(elements: List<EnrichedElement>): List<EnrichedElement> =
        elements.filter { isPhilosophicalRelic(it.element) }
}

enum class TrayBucket(
    val id: String,
    val emoji: String,
    val label: String,
    val accent: Color
) {
    ALL("all", "🌌", "All", IonCyan),
    STARRED("starred", "⭐", "Starred", MoltenGold),
    MATTER("matter", "⚛️", "Matter", ScaleAtomColor),
    LIFE("life", "🧬", "Life", ScaleLifeTechColor),
    SOCIETY("society", "🏛️", "Society", ScaleCivilizationColor),
    IDEAS("ideas", "💡", "Ideas", ScaleConsciousnessColor),
    WEIRD("weird", "🌀", "Weird", PlasmaRose);

    companion object {
        fun defaultForRoom(room: ForgeRoom): TrayBucket = ALL

        fun classify(element: EnrichedElement): TrayBucket {
            val scale = element.scale
            val tags = element.element.tags.map { it.lowercase() }
            return when {
                element.isPurpleMythical ||
                    tags.contains("paradox") ||
                    tags.contains("anomaly") ||
                    tags.contains("humor") ||
                    element.direction == ReactionDirection.DECAY -> WEIRD
                scale == ScaleTier.CONSCIOUSNESS ||
                    tags.any { it in setOf("concept", "language", "philosophy", "logic", "action", "limb") } -> IDEAS
                scale == ScaleTier.CIVILIZATION -> SOCIETY
                scale == ScaleTier.LIFE_TECH -> LIFE
                else -> MATTER
            }
        }
    }
}

enum class ReactionAnimationType(
    val id: String,
    val label: String,
    val accent: Color
) {
    ORBITAL_ACCRETION("orbital_accretion", "Orbital Accretion", ScalePlanetColor),
    STELLAR_FUSION("stellar_fusion", "Stellar Fusion", MoltenGold),
    DECAY_FISSION("decay_fission", "Decay Fission", PlasmaRose),
    BIO_EMERGENCE("bio_emergence", "Bio Emergence", ScaleLifeTechColor),
    CONCEPT_SPARK("concept_spark", "Concept Spark", ScaleConsciousnessColor),
    PARADOX_COLLAPSE("paradox_collapse", "Paradox Collapse", AstralViolet);

    companion object {
        fun fromId(raw: String?): ReactionAnimationType? =
            entries.firstOrNull { it.id.equals(raw?.trim(), ignoreCase = true) }
    }
}

object ReactionChoreographyEvaluator {
    fun classify(
        reactants: List<DiscoveredElement>,
        catalyst: RoomCatalyst,
        room: ForgeRoom,
        resultScale: ScaleTier,
        direction: ReactionDirection
    ): ReactionAnimationType {
        return when {
            direction == ReactionDirection.DECAY || catalyst == RoomCatalyst.MAIN_COLD ->
                ReactionAnimationType.DECAY_FISSION
            catalyst == RoomCatalyst.MAIN_CHAOS || catalyst == RoomCatalyst.CIV_EXISTENTIAL_CRISIS ||
                catalyst == RoomCatalyst.WORDS_SARCASM ->
                ReactionAnimationType.PARADOX_COLLAPSE
            room == ForgeRoom.CONCEPTS || resultScale == ScaleTier.CONSCIOUSNESS ->
                ReactionAnimationType.CONCEPT_SPARK
            room == ForgeRoom.SOLAR_SYSTEM || resultScale == ScaleTier.PLANET ->
                ReactionAnimationType.ORBITAL_ACCRETION
            resultScale == ScaleTier.LIFE_TECH || resultScale == ScaleTier.CIVILIZATION ->
                ReactionAnimationType.BIO_EMERGENCE
            catalyst == RoomCatalyst.MAIN_HEAT || catalyst == RoomCatalyst.SOLAR_FLARE ||
                resultScale == ScaleTier.COSMIC ->
                ReactionAnimationType.STELLAR_FUSION
            else -> ReactionAnimationType.ORBITAL_ACCRETION
        }
    }
}

enum class GhostSlotStatus {
    EMPTY,
    CHARTED,
    UNCHARTED,
    HAZARD
}

data class WhatIfPreview(
    val reactantNames: List<String>,
    val catalystLabel: String,
    val isKnown: Boolean,
    val knownResultName: String? = null,
    val knownResultEmoji: String? = null,
    val hazardWarning: String? = null,
    val predictedIncidentCode: String? = null,
    val adviceText: String
)

data class ItemDossierBlurb(
    val element: EnrichedElement,
    val lore: String,
    val recipeLineage: String,
    val discoveryCredit: String,
    val novaFieldNote: String,
    val scpFile: ScpFieldDossier? = null
)

data class ScpFieldDossier(
    val slug: String,
    val elementName: String,
    val containmentClass: String,
    val observationProtocols: String,
    val redactedTelemetry: String,
    val interceptedLog: String,
    val isAnomaly: Boolean,
    val generatedByModel: String,
    val createdAtMs: Long = System.currentTimeMillis()
)

enum class BureauIncidentSeverity(val label: String, val accent: Color) {
    ADVISORY("ADVISORY", IonCyan),
    CITATION("CITATION", MoltenGold),
    ANOMALY("ANOMALY", PlasmaRose)
}

data class BureauIncidentSpec(
    val code: String,
    val title: String,
    val headerLabel: String,
    val footerLabel: String,
    val novaCitation: String,
    val resolutionTask: String,
    val resolutionHints: List<String>,
    val severity: BureauIncidentSeverity
)

data class PersistedIncidentState(
    val code: String,
    val triggered: Boolean = false,
    val resolved: Boolean = false,
    val notifiedOs: Boolean = false,
    val triggeredAtMs: Long = 0L,
    val resolvedAtMs: Long = 0L
)

data class BureauIncidentItem(
    val spec: BureauIncidentSpec,
    val isActive: Boolean,
    val isResolved: Boolean,
    val notifiedOs: Boolean
)

object BureauIncidentMonitor {
    val ALL_SPECS: List<BureauIncidentSpec> = listOf(
        BureauIncidentSpec(
            code = "INC-104",
            title = "Binary Orbit Double-Booking",
            headerLabel = "BUREAU INCIDENT • INC-104",
            footerLabel = "STATUS: ACTIVE • SOLAR ORBITAL COMPLIANCE",
            novaCitation = "Two stars in the same orbital bay is technically a binary system, though HR classifies it as a zoning violation.",
            resolutionTask = "Commission the overcrowded star system into a Star Chart to clear active orbital airspace.",
            resolutionHints = listOf(
                "Open the Solar System tab and ensure you have a Goldilocks Planet.",
                "Tap 'Commission New System' to archive the binary cluster cleanly."
            ),
            severity = BureauIncidentSeverity.CITATION
        ),
        BureauIncidentSpec(
            code = "INC-219",
            title = "Premature Paperwork",
            headerLabel = "BUREAU INCIDENT • INC-219",
            footerLabel = "STATUS: ACTIVE • CIV CRADLE AUDIT",
            novaCitation = "Filing tax forms before inventing agriculture or shelter has produced three very confused philosophers and zero lunch.",
            resolutionTask = "Establish both Subsistence (Hunting/Farming) and Shelter/Tools in Civilization.",
            resolutionHints = listOf(
                "Pair your Founding Species with Plants or Animals for Farming/Hunting.",
                "Combine your Founding Species with Stone or Matter to build Architecture."
            ),
            severity = BureauIncidentSeverity.ADVISORY
        ),
        BureauIncidentSpec(
            code = "INC-307",
            title = "Culinary Singularity",
            headerLabel = "BUREAU INCIDENT • INC-307",
            footerLabel = "STATUS: ACTIVE • THERMODYNAMIC CONTAINMENT",
            novaCitation = "Combining snacks with an event horizon voids your kitchen warranty across four dimensions.",
            resolutionTask = "Synthesize a stabilizing Cold/Cryo balance or inspect the anomaly inside the Cosmic Museum / Dossier.",
            resolutionHints = listOf(
                "Open the Dossier of your Void/Cosmic fusion or dock Energy + Water under Normal.",
                "Avoid docking Food/Bread alongside Void or Black Hole unless researching Paradoxes."
            ),
            severity = BureauIncidentSeverity.ANOMALY
        ),
        BureauIncidentSpec(
            code = "INC-404",
            title = "Five-Way Causality Pileup",
            headerLabel = "BUREAU INCIDENT • INC-404",
            footerLabel = "STATUS: ACTIVE • ACCELERATOR BAY-09",
            novaCitation = "Five mismatched reactants under Chaos means either a Nobel prize or an apology note to spacetime.",
            resolutionTask = "Run a clean 2-reactant equilibrium mix under Normal to re-zero the chamber sensors.",
            resolutionHints = listOf(
                "Switch Main Room to 2 Reactants with the Normal catalyst.",
                "Fuse two simple elements to calm the accelerator ring."
            ),
            severity = BureauIncidentSeverity.ANOMALY
        ),
        BureauIncidentSpec(
            code = "INC-512",
            title = "Unauthorized Terrestrial Ambition",
            headerLabel = "BUREAU INCIDENT • INC-512",
            footerLabel = "STATUS: ACTIVE • XENOBIOLOGY DESK",
            novaCitation = "Your bipedal fish still pays rent in an aquarium because nobody gave it lungs.",
            resolutionTask = "Give your sentient aquatic pioneer a Land or Air/Lungs upgrade—or unlock Civilization to build its coastal settlement.",
            resolutionHints = listOf(
                "Combine Bipedal Fish with Air, Breath, or Land in Main Room.",
                "Or place it inside a Goldilocks Civilization to establish coastal Architecture."
            ),
            severity = BureauIncidentSeverity.CITATION
        ),
        BureauIncidentSpec(
            code = "INC-618",
            title = "Goldilocks Traffic Jam",
            headerLabel = "BUREAU INCIDENT • INC-618",
            footerLabel = "STATUS: ACTIVE • PLANETARY ZONING",
            novaCitation = "Three habitable planets sharing one temperate lane will begin arguing over sunlight within six millennia.",
            resolutionTask = "Commission the crowded star system into your Museum Star Charts to start a fresh orbital bay.",
            resolutionHints = listOf(
                "Swipe to Solar System and tap 'Commission New System'.",
                "Your retired worlds remain preserved as Museum postcards."
            ),
            severity = BureauIncidentSeverity.CITATION
        )
    )

    data class EvaluationContext(
        val elements: List<EnrichedElement>,
        val solarState: SolarSystemState,
        val cradle: CivilizationCradleState,
        val lastReactants: List<DiscoveredElement>,
        val lastCatalyst: RoomCatalyst?,
        val lastOutcome: ReactionOutcome?,
        val commissionedSystems: List<CommissionedStarSystem>
    )

    fun evaluate(
        context: EvaluationContext,
        previousStates: Map<String, PersistedIncidentState>,
        nowMs: Long = System.currentTimeMillis()
    ): Pair<List<BureauIncidentItem>, List<PersistedIncidentState>> {
        val prevMap = previousStates.toMutableMap()
        val items = mutableListOf<BureauIncidentItem>()

        fun updateIncident(
            spec: BureauIncidentSpec,
            triggerNow: Boolean,
            resolveNow: Boolean
        ) {
            val prev = prevMap[spec.code] ?: PersistedIncidentState(code = spec.code)
            val triggered = prev.triggered || triggerNow
            val resolved = when {
                !triggered -> false
                resolveNow -> true
                triggerNow && prev.resolved && spec.code == "INC-104" -> false // re-opens if player puts 2 stars in new system
                triggerNow && prev.resolved && spec.code == "INC-618" -> false
                else -> prev.resolved
            }
            val next = prev.copy(
                triggered = triggered,
                resolved = resolved,
                triggeredAtMs = if (triggered && prev.triggeredAtMs == 0L) nowMs else prev.triggeredAtMs,
                resolvedAtMs = if (resolved && prev.resolvedAtMs == 0L) nowMs else if (!resolved) 0L else prev.resolvedAtMs
            )
            prevMap[spec.code] = next
            items.add(
                BureauIncidentItem(
                    spec = spec,
                    isActive = triggered && !resolved,
                    isResolved = triggered && resolved,
                    notifiedOs = next.notifiedOs
                )
            )
        }

        // INC-104: 2+ Stars in active orbital chart; resolves once commissioned
        val inc104Trigger = context.solarState.stars.size >= 2
        val inc104Resolve = context.solarState.stars.size < 2 && context.commissionedSystems.isNotEmpty()
        updateIncident(ALL_SPECS[0], inc104Trigger, inc104Resolve)

        // INC-219: Governance/tax/audit attempted before Subsistence + Shelter
        val inc219Trigger = !context.cradle.readyForGovernance && (
            context.lastCatalyst == RoomCatalyst.CIV_BUREAUCRATIC_AUDIT ||
                context.lastReactants.any { el ->
                    val txt = "${el.slug} ${el.name}".lowercase()
                    listOf("tax", "law", "bureaucr", "senate", "audit", "anarchy").any { txt.contains(it) }
                } ||
                context.elements.any { it.element.slug == "anarchy" || it.element.slug == "confused_grunting" }
            )
        val inc219Resolve = context.cradle.readyForGovernance
        updateIncident(ALL_SPECS[1], inc219Trigger, inc219Resolve)

        // INC-307: Food/Snack + Void/Black Hole/Singularity
        val reactantTexts = context.lastReactants.map { "${it.slug} ${it.name}".lowercase() }
        val hasFoodReactant = reactantTexts.any { t ->
            listOf("food", "bread", "cake", "meat", "fruit", "soup", "cheese", "fish", "coffee", "tea").any { t.contains(it) }
        }
        val hasVoidReactant = reactantTexts.any { t ->
            listOf("void", "black_hole", "singularity", "antimatter", "oblivion").any { t.contains(it) }
        }
        val inc307Trigger = hasFoodReactant && hasVoidReactant
        val inc307Resolve = context.lastCatalyst == RoomCatalyst.MAIN_NORMAL &&
            context.lastOutcome?.wasRecalled == false &&
            !inc307Trigger &&
            (context.lastOutcome?.primary?.scale == ScaleTier.MOLECULE ||
                context.lastOutcome?.primary?.scale == ScaleTier.MATERIAL ||
                context.lastOutcome?.primary?.scale == ScaleTier.LIFE_TECH)
        updateIncident(ALL_SPECS[2], inc307Trigger, inc307Resolve)

        // INC-404: 5 reactants under Chaos
        val inc404Trigger = context.lastReactants.size >= 5 &&
            (context.lastCatalyst == RoomCatalyst.MAIN_CHAOS || context.lastCatalyst == RoomCatalyst.CIV_EXISTENTIAL_CRISIS)
        val inc404Resolve = context.lastReactants.size == 2 && context.lastCatalyst == RoomCatalyst.MAIN_NORMAL
        updateIncident(ALL_SPECS[3], inc404Trigger, inc404Resolve)

        // INC-512: Bipedal Fish discovered; resolves with lungs/land adaptation or coastal architecture
        val hasBipedalFish = context.elements.any {
            it.element.slug.contains("bipedal_fish") || it.element.name.equals("Bipedal Fish", ignoreCase = true)
        }
        val hasAmphibianFix = context.elements.any {
            val txt = "${it.element.slug} ${it.element.name}".lowercase()
            txt.contains("amphibian") || txt.contains("lungs") || txt.contains("coastal") || txt.contains("tetrapod")
        }
        updateIncident(ALL_SPECS[4], hasBipedalFish, hasAmphibianFix || context.cradle.hasShelterOrTools)

        // INC-618: 3+ habitable Goldilocks planets in active orbital bay
        val inc618Trigger = context.solarState.goldilocksPlanets.size >= 3
        val inc618Resolve = context.solarState.goldilocksPlanets.size < 3 && context.commissionedSystems.isNotEmpty()
        updateIncident(ALL_SPECS[5], inc618Trigger, inc618Resolve)

        return items to ALL_SPECS.mapNotNull { prevMap[it.code] }
    }
}

data class PacketChapter(
    val id: String,
    val code: String,
    val title: String,
    val subtitle: String,
    val body: String,
    val tip: String,
    val unlocked: Boolean,
    val unlockHint: String,
    val accent: Color
)

object BureauPacketCatalog {
    fun buildChapters(
        progression: ProgressionSnapshot,
        philosophicalRelicsCount: Int,
        commissionedSystemsCount: Int,
        incidentsSeenCount: Int
    ): List<PacketChapter> {
        return listOf(
            PacketChapter(
                id = "pkt_basics",
                code = "PKT-01",
                title = "Core Rules & The Lab",
                subtitle = "Combine 2–5 reactants + What If (?) hazard check",
                body = "Welcome to Observatory-09. Tap or drag 2 to 5 elements into the Crucible, pick a plain-English Lab Catalyst (Normal, Cold, Heat, Crush, Chaos), and tap Synthesize. Use the small '?' What If button anytime to check if a combo is already charted or risks an Incident before committing.",
                tip = "Grab the Dossier Probe chip (or tap Probe Mode) to inspect any item's lore, recipe lineage, or commission a 2-page SCP file.",
                unlocked = true,
                unlockHint = "Unlocked at start",
                accent = IonCyan
            ),
            PacketChapter(
                id = "pkt_naming",
                code = "PKT-02",
                title = "Gold vs Purple Discoveries",
                subtitle = "Real-world credit vs Player-coined Mythic concepts",
                body = "Real-world phenomena (Water, Iron, Bipedal Fish) keep their authentic scientific name, awarding Gold 'First Discovered by You' credit if you are the first explorer globally. Never-before-seen inventions arrive as Purple Mythical status—you can coin their official name for the Global Codex & Cosmic Museum.",
                tip = "Gold and Purple frames glow right in your Tray and Vault.",
                unlocked = true,
                unlockHint = "Unlocked at start",
                accent = MoltenGold
            ),
            PacketChapter(
                id = "pkt_solar",
                code = "PKT-03",
                title = "Solar Charts & Shielded Biospheres",
                subtitle = "Auto-orbit stars, planets, moons & commission systems",
                body = "As you forge Stars and Planets, they automatically sort into Inner Torrid, Goldilocks, and Outer Cryo orbits. Pairing a Goldilocks planet with a Moon or Magnetic Field earns 'Shielded Biosphere' protection. Once your star has a habitable world, Commission New System to archive it and chart a new galaxy.",
                tip = "Solar catalysts (Tidal Lock, Solar Flare, Orbital Resonance, Nebular Accretion) shape planetary outcomes.",
                unlocked = progression.solarSystemUnlocked || commissionedSystemsCount > 0,
                unlockHint = "Unlocks when Solar System Room opens (Epoch II or any Star/Planet)",
                accent = ScalePlanetColor
            ),
            PacketChapter(
                id = "pkt_civ",
                code = "PKT-04",
                title = "Civilization Cradle & Founding Species",
                subtitle = "Subsistence + Shelter before Bureaucracy",
                body = "Civilization inherits your active Goldilocks planet and Founding Sentient Species (Human, Bipedal Fish, etc.). Establish Subsistence (Farming/Hunting) and Shelter/Tools before attempting Taxes, Laws, or Audits—premature paperwork triggers humorous Anarchy and Bureau citations.",
                tip = "Switch catalysts between Scarcity, Surplus, Trade Route, Bureaucratic Audit, and Existential Crisis.",
                unlocked = progression.civilizationUnlocked,
                unlockHint = "Unlocks when a Sentient Being inhabits a planet or Epoch V is reached",
                accent = ScaleCivilizationColor
            ),
            PacketChapter(
                id = "pkt_words",
                code = "PKT-05",
                title = "Words, Concept Extraction & 5th-Slot Relics",
                subtitle = "Caveman Grunts + physical items -> Conceptual Relics",
                body = "Words & Concepts auto-seeds Caveman Grunts. Combine Grunts with physical objects (Fire -> Warmth) or limbs (Mouth -> Yelling) under Literal, Metaphor, Sarcasm, Axiom, or Propaganda. Combine two abstract concepts to mint a Philosophical Relic you can slot into The Lab's 5th Conceptual Catalyst bay!",
                tip = "Philosophical Relics warp physics inside Main Room combinations.",
                unlocked = progression.conceptsUnlocked || philosophicalRelicsCount > 0,
                unlockHint = "Unlocks when Words & Concepts Room opens",
                accent = ScaleConsciousnessColor
            ),
            PacketChapter(
                id = "pkt_incidents",
                code = "PKT-06",
                title = "Bureau Incident Reports & Museum",
                subtitle = "Deadpan cross-room citations & Lineage Postcards",
                body = "Cross-room anomalies (2 stars in one bay, snacks near a black hole, premature tax audits) trigger deadpan 1-sentence Bureau citations from Nova and log resolution tasks inside the Cosmic Museum. You can silence OS alerts anytime with Quiet Incidents in the Telemetry Drawer.",
                tip = "Share any trophy or retired Solar System from the Museum as a Lineage Postcard image.",
                unlocked = incidentsSeenCount > 0 || progression.nonStarterCount >= 6,
                unlockHint = "Unlocks after 6 discoveries or your first Bureau Incident",
                accent = PlasmaRose
            )
        )
    }
}

data class DailyBureauBounty(
    val id: String,
    val title: String,
    val brief: String,
    val targetRoom: ForgeRoom,
    val suggestedCatalyst: RoomCatalyst,
    val rewardLabel: String,
    val completed: Boolean
)

object BureauBountyEvaluator {
    private data class BountyTemplate(
        val id: String,
        val title: String,
        val brief: String,
        val targetRoom: ForgeRoom,
        val catalyst: RoomCatalyst,
        val matcher: (List<EnrichedElement>, List<CommissionedStarSystem>, Int) -> Boolean
    )

    private val templates = listOf(
        BountyTemplate(
            id = "bounty_cryo_bond",
            title = "Sub-Zero Stability",
            brief = "Synthesize a Cold/Cryo discovery in The Lab to calibrate vacuum condensation.",
            targetRoom = ForgeRoom.MAIN,
            catalyst = RoomCatalyst.MAIN_COLD,
            matcher = { elements, _, _ ->
                elements.any { !it.element.starter && it.element.tags.any { t -> t.contains("cryo", true) || t.contains("ice", true) || t.contains("cold", true) } }
            }
        ),
        BountyTemplate(
            id = "bounty_goldilocks_shield",
            title = "Shielded Cradle",
            brief = "Forge a Goldilocks planet protected by a Moon or Magnetic Field in Solar System.",
            targetRoom = ForgeRoom.SOLAR_SYSTEM,
            catalyst = RoomCatalyst.SOLAR_ORBITAL_RESONANCE,
            matcher = { elements, systems, _ ->
                systems.any { it.shieldedBiosphere } ||
                    elements.any { it.element.slug.contains("moon") || it.element.slug.contains("magnetic") }
            }
        ),
        BountyTemplate(
            id = "bounty_vocal_grunt",
            title = "First Gesture & Voice",
            brief = "Evolve Caveman Grunts with a limb or physical phenomenon in Words & Concepts.",
            targetRoom = ForgeRoom.CONCEPTS,
            catalyst = RoomCatalyst.WORDS_METAPHOR,
            matcher = { elements, _, _ ->
                elements.any {
                    val s = it.element.slug.lowercase()
                    s.contains("yell") || s.contains("wav") || s.contains("speech") || s.contains("warmth") || s.contains("laughter")
                }
            }
        ),
        BountyTemplate(
            id = "bounty_relic_forge",
            title = "Conceptual Catalyst",
            brief = "Mint a Philosophical Relic by combining 2 abstract concepts.",
            targetRoom = ForgeRoom.CONCEPTS,
            catalyst = RoomCatalyst.WORDS_AXIOM,
            matcher = { elements, _, _ ->
                PhilosophicalRelicEvaluator.availableRelics(elements).isNotEmpty()
            }
        )
    )

    fun evaluateToday(
        elements: List<EnrichedElement>,
        commissionedSystems: List<CommissionedStarSystem>,
        completedIds: Set<String>
    ): DailyBureauBounty {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val template = templates[dayOfYear % templates.size]
        val met = template.id in completedIds || template.matcher(elements, commissionedSystems, dayOfYear)
        return DailyBureauBounty(
            id = template.id,
            title = template.title,
            brief = template.brief,
            targetRoom = template.targetRoom,
            suggestedCatalyst = template.catalyst,
            rewardLabel = if (met) "Stamped • +120 Bureau XP" else "Reward: +120 Bureau XP",
            completed = met
        )
    }
}
