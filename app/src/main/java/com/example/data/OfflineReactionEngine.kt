package com.example.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.model.CivilizationCradleEvaluator
import com.example.model.CivilizationCradleState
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
import com.example.model.ReactionAnimationType
import com.example.model.ReactionChoreographyEvaluator
import com.example.model.ReactionDirection
import com.example.model.RoomCatalyst
import com.example.model.ScaleTier
import com.example.model.ScpFieldDossier
import com.example.model.SynthesisDraft
import com.example.model.SynthesizedItemDraft
import com.example.model.WorldProfile

object OfflineReactionEngine {

    fun isNetworkAvailable(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    fun synthesizeOffline(
        reactants: List<DiscoveredElement>,
        condition: ForgeCondition,
        chamber: ForgeChamber = ForgeChamber.MATTER,
        activeWorld: WorldProfile = ForgeWorlds.DEFAULT_WORLD,
        room: ForgeRoom = ForgeRoom.MAIN,
        catalyst: RoomCatalyst = RoomCatalyst.fromLegacyCondition(condition, room),
        cradleState: CivilizationCradleState? = null,
        equippedRelic: DiscoveredElement? = null
    ): SynthesisDraft {
        val slugs = reactants.map { ForgeIds.slugify(it.slug.ifBlank { it.name }) }.sorted()
        val key = slugs.joinToString("+")

        val rawDraft = when {
            room == ForgeRoom.CIVILIZATION &&
                cradleState != null &&
                CivilizationCradleEvaluator.isPrematureGovernanceAttempt(reactants, catalyst, cradleState) -> {
                SynthesisDraft(
                    primary = SynthesizedItemDraft(
                        slug = "anarchy",
                        name = "Anarchy",
                        symbolOrFormula = "Ⓐ",
                        emoji = "🏴",
                        scaleTier = ScaleTier.CIVILIZATION,
                        lore = "Trying to pass laws and tax audits before inventing Farming or Shelter leaves citizens tossing forms into a bonfire.",
                        tags = ForgeWorlds.withWorldTag(listOf("civilization", "anarchy", "humor"), activeWorld.slug),
                        isRealWorldConcept = true
                    ),
                    byproducts = listOf(
                        SynthesizedItemDraft("confused_grunting", "Confused Grunting", "?!", "🗣️", ScaleTier.CONSCIOUSNESS, "Bureaucratic bewilderment.", listOf("concept", "humor"))
                    ),
                    chainSteps = listOf("Premature Audit", "No Lunch or Roof", "Anarchy"),
                    reactionDirection = ReactionDirection.EMERGE,
                    reactionExplanation = "Governance fails hilariously before Subsistence and Shelter/Tools exist.",
                    novaNote = "Filing tax audits before agriculture is bold, if mildly flammable."
                )
            }
            else -> matchKnownOfflineReaction(key, slugs, condition, chamber, activeWorld, room, catalyst)
                ?: matchRoomCatalystAndConceptReactions(reactants, slugs, catalyst, chamber, activeWorld, room)
                ?: reactants.firstOrNull { it.tags.contains("relic") || it.tags.contains("upgrade") }?.let { relicReactant ->
                    val baseReactant = reactants.firstOrNull { it.slug != relicReactant.slug } ?: reactants.first()
                    synthesizeRelicUpgrade(baseReactant, relicReactant)
                }
                ?: run {
                    val isDecay = condition == ForgeCondition.QUANTUM_CHAOS ||
                        chamber == ForgeChamber.PARADOX ||
                        slugs.contains("void") ||
                        slugs.any { it.contains("oganesson") || it.contains("uranium") || it.contains("plutonium") }

                    if (isDecay && (chamber == ForgeChamber.MATTER || chamber == ForgeChamber.PARADOX)) {
                        val lead = SynthesizedItemDraft(
                            slug = "lead",
                            name = "Lead",
                            symbolOrFormula = "Pb (82)",
                            emoji = "🪨",
                            scaleTier = ScaleTier.ATOM,
                            lore = "Dense stable metal reached after unstable heavy nuclei cascade down through rapid radioactive decay.",
                            tags = listOf("offline", "decay", "stable")
                        )
                        val helium = SynthesizedItemDraft(
                            slug = "helium_4",
                            name = "Helium-4",
                            symbolOrFormula = "⁴He",
                            emoji = "🎈",
                            scaleTier = ScaleTier.ATOM,
                            lore = "Alpha particle emitted during heavy nuclear decay.",
                            tags = listOf("alpha", "noble")
                        )
                        SynthesisDraft(
                            primary = lead,
                            byproducts = listOf(helium),
                            chainSteps = listOf(reactants.first().name, "Radium-226", "Lead (82)"),
                            reactionDirection = ReactionDirection.DECAY,
                            reactionExplanation = "Unstable energy triggers a rapid decay cascade down to stable Lead (Pb, 82), venting Helium-4."
                        )
                    } else {
                        chamberFallback(reactants, condition, chamber, activeWorld, catalyst, equippedRelic)
                    }
                }
        }

        val resolvedAnim = rawDraft.animationType ?: ReactionChoreographyEvaluator.classify(
            reactants = reactants,
            catalyst = catalyst,
            room = room,
            resultScale = rawDraft.primary.scaleTier,
            direction = rawDraft.reactionDirection
        )
        val resolvedNote = rawDraft.novaNote.ifBlank {
            "Cataloged ${rawDraft.primary.name} under ${catalyst.label} telemetry."
        }
        return rawDraft.copy(
            detectorTelemetry = DetectorTelemetry.deterministicFor(
                slug = rawDraft.primary.slug,
                direction = rawDraft.reactionDirection,
                condition = condition,
                reactantCount = reactants.size
            ),
            animationType = resolvedAnim,
            novaNote = resolvedNote
        )
    }

    fun buildOfflineScpFieldDossier(
        element: EnrichedElement,
        reactantHint: String,
        activeWorld: WorldProfile
    ): ScpFieldDossier {
        val el = element.element
        val containmentClass = when {
            element.isPurpleMythical || el.scaleTier == ScaleTier.COSMIC.id -> "KETER"
            el.reactionDirection == ReactionDirection.DECAY.id -> "EUCLID"
            element.isGoldFirstDiscovery -> "THAUMIEL"
            else -> "SAFE"
        }
        val protocols = "Specimen '${el.name}' (${el.symbolOrFormula.ifBlank { "unindexed" }}) must remain calibrated inside ${activeWorld.name} containment trays. Lineage trace ($reactantHint) should not be exposed to unauthorized Chaos runs."
        val telemetry = "Spectral Mass: ${el.scaleTier.uppercase()} | Global Discovery Rank: #${element.globalCount} | Anomaly Drift: [REDACTED - OBSERVATORY CLEARANCE]."
        val log = "INTERCEPTED MEMO (NOVA // BAY-09): \"Recorded ${el.name} behaving within 94% of physical law—minus the part where someone tried to label it '${if (el.coinedByPlayer) el.name else "lunch"}' before calibration.\""
        return ScpFieldDossier(
            slug = el.slug,
            elementName = el.name,
            containmentClass = containmentClass,
            observationProtocols = protocols,
            redactedTelemetry = telemetry,
            interceptedLog = log,
            isAnomaly = element.isPurpleMythical || containmentClass == "KETER",
            generatedByModel = "offline-bureau-archive"
        )
    }

    fun synthesizeOfflineDynamicAchievement(
        reactants: List<DiscoveredElement>,
        resultElement: DiscoveredElement,
        chamber: ForgeChamber,
        condition: ForgeCondition,
        comboKey: String,
        universeSeed: Long,
        existingTitles: Set<String>
    ): DynamicAchievement? {
        val crossScale = reactants.map { it.scaleTier }.distinct().size >= 2
        val exoticCondition = condition != ForgeCondition.AMBIENT || chamber == ForgeChamber.PARADOX
        if (!crossScale && !exoticCondition && resultElement.starter) return null

        val seedHash = ((universeSeed xor comboKey.hashCode().toLong()) and 0x7FFFFFFFL).toInt()
        val prefixes = listOf("Bureau Protocol", "Field Resonance", "Parallax Theorem", "Seed Anomaly", "Vector Harmonic")
        val prefix = prefixes[seedHash % prefixes.size]
        val shortName = resultElement.name.substringBefore(" ").take(14)
        val title = "$prefix: $shortName".take(36)
        if (existingTitles.any { it.equals(title, ignoreCase = true) }) return null

        val isAnomaly = chamber == ForgeChamber.PARADOX || condition == ForgeCondition.QUANTUM_CHAOS
        val relicName = if (isAnomaly) "$shortName Containment" else "$shortName Lens"
        return DynamicAchievement(
            id = "dyn_${ForgeIds.slugify(title)}_${(seedHash % 997)}",
            title = title,
            description = "Nova logged a run-unique ${chamber.label} synthesis fusing ${reactants.joinToString(" + ") { it.name }} into ${resultElement.name}.",
            emoji = if (isAnomaly) "🌀" else "🎖️",
            category = if (isAnomaly) "Anomaly AI" else "Dynamic AI",
            isAnomaly = isAnomaly,
            relicName = relicName.take(28),
            relicSymbol = "Φ-${(seedHash % 89) + 10}",
            relicEmoji = if (isAnomaly) "🔮" else "💠",
            relicScaleTier = ScaleTier.fromId(resultElement.scaleTier),
            relicLore = "Unique Workbench catalyst distilled from ${resultElement.name} under Seed #$universeSeed.",
            triggerElementName = resultElement.name,
            triggerComboKey = comboKey
        )
    }

    private fun synthesizeRelicUpgrade(
        base: DiscoveredElement,
        relic: DiscoveredElement
    ): SynthesisDraft {
        val baseWord = base.name.substringBefore(" ").take(12)
        val (upName, symbol, emoji, scale, lore) = when {
            relic.slug.contains("edison") -> UpgradeSpec(
                "$baseWord Circuit",
                "V·A",
                "💡",
                ScaleTier.CIVILIZATION,
                "Edison's electrical grid upgrades ${base.name} into an energized semiconductor circuit."
            )
            relic.slug.contains("curie") -> UpgradeSpec(
                "Isotope $baseWord",
                "α/γ",
                "☢️",
                ScaleTier.ATOM,
                "Marie Curie's radium probe excites ${base.name} into a measurable radiometric source."
            )
            relic.slug.contains("kilometer") || relic.slug.contains("marathon") -> UpgradeSpec(
                "$baseWord Telemetry",
                "km/h",
                "🧭",
                ScaleTier.CIVILIZATION,
                "Metric kilometer calibration transforms ${base.name} into precision kinetic navigation."
            )
            relic.slug.contains("pale_blue") -> UpgradeSpec(
                "Voyager $baseWord",
                "6B km",
                "🛰️",
                ScaleTier.COSMIC,
                "Deep-space telemetry projects ${base.name} across billions of kilometers of cosmos."
            )
            else -> UpgradeSpec(
                "Refined $baseWord",
                "${base.symbolOrFormula.ifBlank { baseWord.take(2) }}+",
                "🛠️",
                ScaleTier.entries.firstOrNull { it.order == (ScaleTier.fromId(base.scaleTier).order + 1) } ?: ScaleTier.CIVILIZATION,
                "Workbench calibration merges ${relic.name} into ${base.name} for heightened STEM precision."
            )
        }
        return SynthesisDraft(
            primary = SynthesizedItemDraft(
                slug = ForgeIds.slugify(upName),
                name = upName.take(36),
                symbolOrFormula = symbol,
                emoji = emoji,
                scaleTier = scale,
                lore = lore,
                tags = listOf("upgrade", "workbench", "offline")
            ),
            byproducts = emptyList(),
            chainSteps = listOf(base.name, relic.name, upName),
            reactionDirection = ReactionDirection.ASCEND,
            reactionExplanation = lore
        )
    }

    private data class UpgradeSpec(
        val name: String,
        val symbol: String,
        val emoji: String,
        val scale: ScaleTier,
        val lore: String
    )

    private fun chamberFallback(
        reactants: List<DiscoveredElement>,
        condition: ForgeCondition,
        chamber: ForgeChamber,
        activeWorld: WorldProfile,
        catalyst: RoomCatalyst = RoomCatalyst.fromLegacyCondition(condition, ForgeRoom.MAIN),
        equippedRelic: DiscoveredElement? = null
    ): SynthesisDraft {
        val baseWord = reactants.firstOrNull()?.name?.substringBefore(" ")?.take(12) ?: "Aether"
        val secondWord = reactants.getOrNull(1)?.name?.substringBefore(" ")?.take(12) ?: "Core"

        return when (chamber) {
            ForgeChamber.COSMOS -> {
                val (planetName, emoji, lore) = when (condition) {
                    ForgeCondition.CRYO -> Triple(
                        "Cryo Moon",
                        "🧊",
                        "Tidal-heated frozen moon with subsurface brine oceans beneath a crystalline ice crust."
                    )
                    ForgeCondition.STELLAR_HEAT -> Triple(
                        "Volcanic World",
                        "🌋",
                        "Superheated silicate planet churning with magma oceans and sulfur plumes."
                    )
                    ForgeCondition.HIGH_PRESSURE -> Triple(
                        "Ocean World",
                        "🌊",
                        "Deep hydrosphere planet wrapped in high-pressure exotic ice and endless azure seas."
                    )
                    else -> Triple(
                        "$baseWord World",
                        "🪐",
                        "Newly accreted exoplanet shaped by ${reactants.joinToString(" & ") { it.name }}."
                    )
                }
                SynthesisDraft(
                    primary = SynthesizedItemDraft(
                        slug = ForgeIds.slugify(planetName),
                        name = planetName,
                        symbolOrFormula = "⊕",
                        emoji = emoji,
                        scaleTier = ScaleTier.PLANET,
                        lore = lore,
                        tags = listOf("offline", "planet", condition.id)
                    ),
                    byproducts = emptyList(),
                    chainSteps = listOf("Accretion Disk", "Planetesimal", planetName),
                    reactionDirection = ReactionDirection.ASCEND,
                    reactionExplanation = lore
                )
            }

            ForgeChamber.LIFE_BIO -> {
                val name = when {
                    reactants.any { it.slug.contains("water") || it.slug.contains("ocean") } -> "Proto-Cell"
                    condition == ForgeCondition.CRYO -> "Cryo Flora"
                    condition == ForgeCondition.STELLAR_HEAT -> "Thermophile"
                    else -> "Bio-Symbiont"
                }
                val worldTags = if (activeWorld.slug != ForgeWorlds.DEFAULT_WORLD.slug) {
                    ForgeWorlds.withWorldTag(listOf("offline", "bio"), activeWorld.slug)
                } else {
                    listOf("offline", "bio")
                }
                val lore = "Adaptive biological organism evolved inside ${activeWorld.name}'s biosphere."
                SynthesisDraft(
                    primary = SynthesizedItemDraft(
                        slug = ForgeIds.slugify(name),
                        name = name,
                        symbolOrFormula = "🧬",
                        emoji = "🧬",
                        scaleTier = ScaleTier.LIFE_TECH,
                        lore = lore,
                        tags = worldTags
                    ),
                    byproducts = emptyList(),
                    chainSteps = emptyList(),
                    reactionDirection = ReactionDirection.ASCEND,
                    reactionExplanation = lore
                )
            }

            ForgeChamber.CIVILIZATION -> {
                val worldKey = activeWorld.slug.lowercase()
                val civName = when {
                    worldKey.contains("ocean") -> "Hydro-Dome City"
                    worldKey.contains("volcan") || worldKey.contains("lava") -> "Geothermal Spire"
                    worldKey.contains("cryo") || worldKey.contains("ice") -> "Subglacial Ark"
                    condition == ForgeCondition.STELLAR_HEAT -> "Orbital Spaceflight"
                    else -> "${activeWorld.name.substringBefore(" ")} Settlement"
                }
                val tags = ForgeWorlds.withWorldTag(listOf("offline", "civilization"), activeWorld.slug)
                val lore = "Organized settlement engineered specifically to thrive on ${activeWorld.name}."
                SynthesisDraft(
                    primary = SynthesizedItemDraft(
                        slug = ForgeIds.slugify(civName),
                        name = civName,
                        symbolOrFormula = "🏛️",
                        emoji = if (civName.contains("Spaceflight")) "🚀" else "🏛️",
                        scaleTier = ScaleTier.CIVILIZATION,
                        lore = lore,
                        tags = tags
                    ),
                    byproducts = emptyList(),
                    chainSteps = emptyList(),
                    reactionDirection = ReactionDirection.ASCEND,
                    reactionExplanation = lore
                )
            }

            ForgeChamber.CONSCIOUSNESS -> {
                val mindName = when (condition) {
                    ForgeCondition.CRYO -> "Stillness"
                    ForgeCondition.STELLAR_HEAT -> "Euphoria"
                    ForgeCondition.QUANTUM_CHAOS -> "Lucid Dream"
                    ForgeCondition.HIGH_PRESSURE -> "Empathy"
                    ForgeCondition.AMBIENT -> "Consciousness"
                }
                val lore = "Self-reflective cognitive state bridging physical awareness, memory, and emotion."
                SynthesisDraft(
                    primary = SynthesizedItemDraft(
                        slug = ForgeIds.slugify(mindName),
                        name = mindName,
                        symbolOrFormula = "Ψ",
                        emoji = "🧠",
                        scaleTier = ScaleTier.CONSCIOUSNESS,
                        lore = lore,
                        tags = listOf("offline", "consciousness", "emotion")
                    ),
                    byproducts = emptyList(),
                    chainSteps = emptyList(),
                    reactionDirection = ReactionDirection.EMERGE,
                    reactionExplanation = lore
                )
            }

            ForgeChamber.MOVEMENT -> {
                val moveName: String
                val symbol: String
                val emoji: String
                val lore: String
                when {
                    reactants.any { it.slug.contains("human") } -> {
                        moveName = "Walking"
                        symbol = "~5 km/h"
                        emoji = "🚶"
                        lore = "Bipedal locomotion pacing steadily along terrain, covering 1 km every ~12 minutes."
                    }
                    condition == ForgeCondition.STELLAR_HEAT -> {
                        moveName = "Orbital Velocity"
                        symbol = "28,000 km/h"
                        emoji = "🚀"
                        lore = "Escape-tier kinetic speed calculated in kilometers per hour to sustain low orbit."
                    }
                    condition == ForgeCondition.HIGH_PRESSURE -> {
                        moveName = "Maglev Transit"
                        symbol = "430 km/h"
                        emoji = "🚄"
                        lore = "Electromagnetic levitation cutting rolling friction to glide hundreds of km smoothly."
                    }
                    else -> {
                        moveName = "Kilometer"
                        symbol = "1 km"
                        emoji = "📏"
                        lore = "Metric SI unit equal to 1,000 meters (~0.62 miles), measuring terrestrial and cosmic paths."
                    }
                }
                SynthesisDraft(
                    primary = SynthesizedItemDraft(
                        slug = ForgeIds.slugify(moveName),
                        name = moveName,
                        symbolOrFormula = symbol,
                        emoji = emoji,
                        scaleTier = ScaleTier.LIFE_TECH,
                        lore = lore,
                        tags = listOf("offline", "movement", "km", "kinematics")
                    ),
                    byproducts = emptyList(),
                    chainSteps = listOf(baseWord, "Kinematics", moveName),
                    reactionDirection = ReactionDirection.ASCEND,
                    reactionExplanation = lore
                )
            }

            ForgeChamber.PARADOX -> {
                val anomalyName = "Entropy Echo"
                val lore = "Surreal folded-state phenomenon condensing $baseWord and $secondWord into a paradoxical lower harmonic."
                SynthesisDraft(
                    primary = SynthesizedItemDraft(
                        slug = ForgeIds.slugify(anomalyName),
                        name = anomalyName,
                        symbolOrFormula = "⊘",
                        emoji = "🌀",
                        scaleTier = ScaleTier.COSMIC,
                        lore = lore,
                        tags = listOf("offline", "paradox")
                    ),
                    byproducts = emptyList(),
                    chainSteps = listOf(baseWord, "Phase Fold", anomalyName),
                    reactionDirection = ReactionDirection.EMERGE,
                    reactionExplanation = lore
                )
            }

            ForgeChamber.MATTER -> {
                val relicPrefix = equippedRelic?.name?.substringBefore(" ")?.take(10)
                val prefix = when {
                    relicPrefix != null -> relicPrefix
                    condition == ForgeCondition.CRYO -> "Cryo"
                    condition == ForgeCondition.STELLAR_HEAT -> "Plasma"
                    condition == ForgeCondition.HIGH_PRESSURE -> "Dense"
                    condition == ForgeCondition.QUANTUM_CHAOS -> "Quantum"
                    else -> "Bonded"
                }
                val resultName = "$prefix $baseWord".take(28).trim()
                val maxScale = reactants.maxOfOrNull { ScaleTier.fromId(it.scaleTier).order } ?: 1
                val nextOrder = minOf(maxScale + 1, ScaleTier.COSMIC.order)
                val nextScale = ScaleTier.entries.first { it.order == nextOrder }
                val relicNote = equippedRelic?.let { " guided by ${it.name}" }.orEmpty()
                val lore = "Synthesized offline in your Local Sandbox from $baseWord + $secondWord under ${catalyst.label}$relicNote."
                SynthesisDraft(
                    primary = SynthesizedItemDraft(
                        slug = ForgeIds.slugify(resultName),
                        name = resultName,
                        symbolOrFormula = condition.label.take(2).uppercase() + "ₓ",
                        emoji = when (nextScale) {
                            ScaleTier.SUBATOMIC -> "✨"
                            ScaleTier.ATOM -> "⚛️"
                            ScaleTier.MOLECULE -> "🧪"
                            ScaleTier.MATERIAL -> "💎"
                            ScaleTier.PLANET -> "🪐"
                            ScaleTier.LIFE_TECH -> "🧬"
                            ScaleTier.CONSCIOUSNESS -> "🧠"
                            ScaleTier.CIVILIZATION -> "🏛️"
                            ScaleTier.COSMIC -> "🌌"
                        },
                        scaleTier = nextScale,
                        lore = lore,
                        tags = listOf("offline", condition.id)
                    ),
                    byproducts = emptyList(),
                    chainSteps = emptyList(),
                    reactionDirection = ReactionDirection.EMERGE,
                    reactionExplanation = lore
                )
            }
        }
    }

    private fun matchRoomCatalystAndConceptReactions(
        reactants: List<DiscoveredElement>,
        slugs: List<String>,
        catalyst: RoomCatalyst,
        chamber: ForgeChamber,
        activeWorld: WorldProfile,
        room: ForgeRoom
    ): SynthesisDraft? {
        // 1. Philosophical Relic minting: 2 abstract concepts in Words & Concepts
        val abstractReactants = reactants.filter { PhilosophicalRelicEvaluator.isAbstractConcept(it) }
        if (room == ForgeRoom.CONCEPTS && abstractReactants.size >= 2) {
            val firstWord = abstractReactants[0].name.substringBefore(" ").take(12)
            val relicName = when (catalyst) {
                RoomCatalyst.WORDS_SARCASM -> "Irony Axiom"
                RoomCatalyst.WORDS_METAPHOR -> "Poetic Ethos"
                RoomCatalyst.WORDS_PROPAGANDA -> "Civic Doctrine"
                else -> "$firstWord Theorem"
            }
            val lore = "Philosophical Relic distilled from ${abstractReactants[0].name} & ${abstractReactants[1].name} under ${catalyst.label}; equip in The Lab's 5th slot."
            return SynthesisDraft(
                primary = SynthesizedItemDraft(
                    slug = ForgeIds.slugify("axiom_$relicName"),
                    name = relicName,
                    symbolOrFormula = "⊢",
                    emoji = "📜",
                    scaleTier = ScaleTier.CONSCIOUSNESS,
                    lore = lore,
                    tags = listOf("philosophical_relic", "relic", "concept", "philosophy"),
                    isRealWorldConcept = false
                ),
                byproducts = emptyList(),
                chainSteps = listOf(abstractReactants[0].name, abstractReactants[1].name, relicName),
                reactionDirection = ReactionDirection.ASCEND,
                reactionExplanation = lore,
                novaNote = "Minted a Philosophical Relic! Slot it into The Lab's 5th bay to warp physics."
            )
        }

        // 2. Caveman Grunts Concept Extraction
        if (slugs.contains("caveman_grunts")) {
            return when {
                slugs.any { it.contains("fire") || it.contains("plasma") || it.contains("thermal") } -> SynthesisDraft(
                    primary = SynthesizedItemDraft(
                        slug = "warmth",
                        name = "Warmth",
                        symbolOrFormula = "ΔQ+",
                        emoji = "🔥",
                        scaleTier = ScaleTier.CONSCIOUSNESS,
                        lore = "Cozy abstract concept extracted when early voices gathered safely beside fire.",
                        tags = listOf("concept", "feeling", "language"),
                        isRealWorldConcept = true
                    ),
                    byproducts = emptyList(),
                    chainSteps = listOf("Caveman Grunts", "Hearth Fire", "Warmth"),
                    reactionDirection = ReactionDirection.EMERGE,
                    reactionExplanation = "Caveman Grunts + Fire extracts the abstract concept of Warmth."
                )
                slugs.any { it.contains("void") || it.contains("black_hole") || it.contains("dark_matter") } -> SynthesisDraft(
                    primary = SynthesizedItemDraft(
                        slug = "inevitability",
                        name = "Inevitability",
                        symbolOrFormula = "∞→",
                        emoji = "⏳",
                        scaleTier = ScaleTier.CONSCIOUSNESS,
                        lore = "Sober realization extracted after staring directly into curved spacetime for too long.",
                        tags = listOf("concept", "philosophy", "cosmic"),
                        isRealWorldConcept = true
                    ),
                    byproducts = emptyList(),
                    chainSteps = listOf("Caveman Grunts", "Event Horizon", "Inevitability"),
                    reactionDirection = ReactionDirection.EMERGE,
                    reactionExplanation = "Confronting the Void turns raw grunts into Inevitability."
                )
                else -> null
            }
        }

        // 3. Solar System Shielded Biosphere helpers (Moon & Magnetic Field)
        if (room == ForgeRoom.SOLAR_SYSTEM || chamber == ForgeChamber.COSMOS) {
            if (slugs.any { it.contains("earth") || it.contains("planet") || it.contains("world") } &&
                slugs.any { it == "stone" || it == "matter" } &&
                catalyst == RoomCatalyst.SOLAR_ORBITAL_RESONANCE
            ) {
                return SynthesisDraft(
                    primary = SynthesizedItemDraft(
                        slug = "moon",
                        name = "Moon",
                        symbolOrFormula = "☾",
                        emoji = "🌕",
                        scaleTier = ScaleTier.PLANET,
                        lore = "Tidally stabilizing natural satellite shielding its host planet's axial tilt and tides.",
                        tags = listOf("planet", "moon", "shield"),
                        isRealWorldConcept = true
                    ),
                    byproducts = emptyList(),
                    chainSteps = listOf("Giant Impact", "Debris Ring", "Moon"),
                    reactionDirection = ReactionDirection.ASCEND,
                    reactionExplanation = "Resonant debris coalesces into a stabilizing Moon!"
                )
            }
            if (catalyst == RoomCatalyst.SOLAR_TIDAL_LOCK && slugs.any { it.contains("world") || it == "earth" || it == "stone" }) {
                return SynthesisDraft(
                    primary = SynthesizedItemDraft(
                        slug = "eyeball_world",
                        name = "Eyeball World",
                        symbolOrFormula = "👁️⊕",
                        emoji = "🧿",
                        scaleTier = ScaleTier.PLANET,
                        lore = "Tidally locked planet with a permanent scorching pupil sea facing its star and icy dawn ring.",
                        tags = listOf("planet", "habitable", "tidal_lock"),
                        isRealWorldConcept = true
                    ),
                    byproducts = emptyList(),
                    chainSteps = listOf("Orbit", "Tidal Lock", "Eyeball World"),
                    reactionDirection = ReactionDirection.EMERGE,
                    reactionExplanation = "Tidal Lock freezes one face and cooks the other into an Eyeball World."
                )
            }
            if (catalyst == RoomCatalyst.SOLAR_FLARE && slugs.any { it == "matter" || it == "iron" || it == "stone" || it == "earth" }) {
                return SynthesisDraft(
                    primary = SynthesizedItemDraft(
                        slug = "magnetic_field",
                        name = "Magnetic Field",
                        symbolOrFormula = "B⃗",
                        emoji = "🧲",
                        scaleTier = ScaleTier.COSMIC,
                        lore = "Spinning planetary dynamo deflecting lethal solar flares into luminous polar aurorae.",
                        tags = listOf("shield", "cosmos", "magnetosphere"),
                        isRealWorldConcept = true
                    ),
                    byproducts = listOf(SynthesizedItemDraft("aurora", "Aurora", "✨", "🌌", ScaleTier.MATERIAL, "Ionized polar curtains.", listOf("plasma"))),
                    chainSteps = listOf("Molten Core", "Solar Flare Test", "Magnetic Field"),
                    reactionDirection = ReactionDirection.ASCEND,
                    reactionExplanation = "Solar radiation pressures awaken a shielding Magnetic Field."
                )
            }
        }

        // 4. Civilization Catalyst variations
        if (room == ForgeRoom.CIVILIZATION || chamber == ForgeChamber.CIVILIZATION) {
            return when (catalyst) {
                RoomCatalyst.CIV_SCARCITY -> SynthesisDraft(
                    primary = SynthesizedItemDraft(
                        slug = "dreadnought",
                        name = "Dreadnought",
                        symbolOrFormula = "🛡️",
                        emoji = "🚢",
                        scaleTier = ScaleTier.CIVILIZATION,
                        lore = "Armored resource-era vessel forged when survival demands maximum leverage.",
                        tags = ForgeWorlds.withWorldTag(listOf("civilization", "scarcity"), activeWorld.slug),
                        isRealWorldConcept = true
                    ),
                    byproducts = emptyList(),
                    chainSteps = listOf("Scarcity", "Smelted Alloy", "Dreadnought"),
                    reactionDirection = ReactionDirection.ASCEND,
                    reactionExplanation = "Scarcity bends raw industry toward a fortified Dreadnought."
                )
                RoomCatalyst.CIV_BUREAUCRATIC_AUDIT -> SynthesisDraft(
                    primary = SynthesizedItemDraft(
                        slug = "tax_code",
                        name = "Tax Code",
                        symbolOrFormula = "§1040",
                        emoji = "📑",
                        scaleTier = ScaleTier.CIVILIZATION,
                        lore = "Nine-volume compliance binder explaining how to fill out Annex B without crying.",
                        tags = ForgeWorlds.withWorldTag(listOf("civilization", "law", "bureaucracy"), activeWorld.slug),
                        isRealWorldConcept = true
                    ),
                    byproducts = emptyList(),
                    chainSteps = listOf("Audit", "Ledger", "Tax Code"),
                    reactionDirection = ReactionDirection.EMERGE,
                    reactionExplanation = "Bureaucratic Audit converts everyday tools into a formal Tax Code."
                )
                RoomCatalyst.CIV_TRADE_ROUTE -> SynthesisDraft(
                    primary = SynthesizedItemDraft(
                        slug = "spice_caravan",
                        name = "Trade Caravan",
                        symbolOrFormula = "⚖️",
                        emoji = "🐫",
                        scaleTier = ScaleTier.CIVILIZATION,
                        lore = "Connected overland corridor exchanging surplus tools, maps, and stories across settlements.",
                        tags = ForgeWorlds.withWorldTag(listOf("civilization", "trade"), activeWorld.slug),
                        isRealWorldConcept = true
                    ),
                    byproducts = emptyList(),
                    chainSteps = listOf("Surplus", "Road", "Trade Caravan"),
                    reactionDirection = ReactionDirection.ASCEND,
                    reactionExplanation = "Open Trade Routes link distant outposts cleanly."
                )
                else -> null
            }
        }
        return null
    }

    private fun matchKnownOfflineReaction(
        sortedKey: String,
        slugs: List<String>,
        condition: ForgeCondition,
        chamber: ForgeChamber,
        activeWorld: WorldProfile,
        room: ForgeRoom = ForgeRoom.MAIN,
        catalyst: RoomCatalyst = RoomCatalyst.fromLegacyCondition(condition, room)
    ): SynthesisDraft? {
        return when {
            sortedKey == "human+oxygen" || (sortedKey == "breath+void" && chamber == ForgeChamber.CONSCIOUSNESS) -> {
                val lore = "Vital metabolic exchange of Oxygen through living lungs, anchoring consciousness to body."
                SynthesisDraft(
                    primary = SynthesizedItemDraft(
                        slug = "breath",
                        name = "Breath",
                        symbolOrFormula = "O₂→CO₂",
                        emoji = "🌬️",
                        scaleTier = ScaleTier.CONSCIOUSNESS,
                        lore = lore,
                        tags = listOf("consciousness", "life", "breath")
                    ),
                    byproducts = listOf(
                        SynthesizedItemDraft("co2", "Carbon Dioxide", "CO₂", "💨", ScaleTier.MOLECULE, "Exhaled respiratory gas.", listOf("gas"))
                    ),
                    chainSteps = listOf("Oxygen Intake", "Lung Exchange", "Breath"),
                    reactionDirection = ReactionDirection.EMERGE,
                    reactionExplanation = lore
                )
            }

            sortedKey == "human+road" || (chamber == ForgeChamber.MOVEMENT && sortedKey.contains("human") && sortedKey.contains("matter")) -> {
                val lore = "Human strides along an open path at ~5 km/h, turning steps into measured metric travel."
                SynthesisDraft(
                    primary = SynthesizedItemDraft(
                        slug = "walking",
                        name = "Walking",
                        symbolOrFormula = "~5 km/h",
                        emoji = "🚶",
                        scaleTier = ScaleTier.LIFE_TECH,
                        lore = lore,
                        tags = listOf("movement", "km", "kinematics")
                    ),
                    byproducts = listOf(
                        SynthesizedItemDraft(
                            slug = "kilometer",
                            name = "Kilometer",
                            symbolOrFormula = "1 km",
                            emoji = "📏",
                            scaleTier = ScaleTier.CIVILIZATION,
                            lore = "Metric distance unit of 1,000 meters used across science and planetary navigation.",
                            tags = listOf("movement", "km", "metric")
                        )
                    ),
                    chainSteps = listOf("Stride", "1,000 Meters", "Kilometer"),
                    reactionDirection = ReactionDirection.ASCEND,
                    reactionExplanation = lore
                )
            }

            sortedKey == "electron+proton" -> SynthesisDraft(
                primary = SynthesizedItemDraft(
                    slug = "hydrogen",
                    name = "Hydrogen",
                    symbolOrFormula = "H (1)",
                    emoji = "⚛️",
                    scaleTier = ScaleTier.ATOM,
                    lore = "The simplest atom formed when an electron binds around a single proton.",
                    tags = listOf("atom", "primordial")
                ),
                byproducts = listOf(
                    SynthesizedItemDraft("photon", "Photon", "γ", "🌟", ScaleTier.SUBATOMIC, "Binding radiation emitted.", emptyList())
                ),
                chainSteps = listOf("p⁺ + e⁻", "Hydrogen (1H)"),
                reactionDirection = ReactionDirection.ASCEND,
                reactionExplanation = "Electron capture binds into Hydrogen and emits a Photon."
            )

            sortedKey == "atoms+energy" -> SynthesisDraft(
                primary = SynthesizedItemDraft(
                    slug = "plasma",
                    name = "Plasma",
                    symbolOrFormula = "e⁻ + X⁺",
                    emoji = "🔥",
                    scaleTier = ScaleTier.MATERIAL,
                    lore = "Superheated ionized gas where electrons break free from atomic nuclei.",
                    tags = listOf("plasma", "ionized")
                ),
                byproducts = listOf(
                    SynthesizedItemDraft("photon", "Photon", "γ", "🌟", ScaleTier.SUBATOMIC, "Thermal light emission.", emptyList())
                ),
                chainSteps = emptyList(),
                reactionDirection = ReactionDirection.ASCEND,
                reactionExplanation = "Intense energy strips electrons from Atoms, creating luminous Plasma."
            )

            sortedKey == "atoms+matter" && chamber == ForgeChamber.COSMOS -> SynthesisDraft(
                primary = SynthesizedItemDraft(
                    slug = "ocean_world",
                    name = "Ocean World",
                    symbolOrFormula = "⊕ H₂O",
                    emoji = "🌊",
                    scaleTier = ScaleTier.PLANET,
                    lore = "Deep pelagic planet enveloped by global liquid oceans over a silicate mantle.",
                    tags = listOf("planet", "ocean")
                ),
                byproducts = emptyList(),
                chainSteps = listOf("Planetesimal", "Steam Envelope", "Ocean World"),
                reactionDirection = ReactionDirection.ASCEND,
                reactionExplanation = "Condensing volatiles across accreted matter birth an Ocean World."
            )

            sortedKey == "atoms+matter" -> SynthesisDraft(
                primary = SynthesizedItemDraft(
                    slug = "molecule",
                    name = "Molecule",
                    symbolOrFormula = "A₂B",
                    emoji = "🧪",
                    scaleTier = ScaleTier.MOLECULE,
                    lore = "Chemically bonded atomic lattice forming structured substances.",
                    tags = listOf("chemistry", "bonds")
                ),
                byproducts = emptyList(),
                chainSteps = emptyList(),
                reactionDirection = ReactionDirection.ASCEND,
                reactionExplanation = "Atoms interlock into stable covalent molecular bonds."
            )

            sortedKey == "energy+matter" && chamber == ForgeChamber.COSMOS -> SynthesisDraft(
                primary = SynthesizedItemDraft(
                    slug = "volcanic_world",
                    name = "Volcanic World",
                    symbolOrFormula = "⊕ Lava",
                    emoji = "🌋",
                    scaleTier = ScaleTier.PLANET,
                    lore = "Molten rocky exoplanet alive with tectonic rifts and mineral geysers.",
                    tags = listOf("planet", "volcanic")
                ),
                byproducts = emptyList(),
                chainSteps = emptyList(),
                reactionDirection = ReactionDirection.ASCEND,
                reactionExplanation = "Intense internal heat keeps young planetary crust molten and volcanically active."
            )

            sortedKey == "energy+matter" -> SynthesisDraft(
                primary = SynthesizedItemDraft(
                    slug = "star",
                    name = "Star",
                    symbolOrFormula = "★",
                    emoji = "☀️",
                    scaleTier = ScaleTier.COSMIC,
                    lore = "Self-luminous sphere of gravitating plasma powered by core nuclear fusion.",
                    tags = listOf("stellar", "fusion")
                ),
                byproducts = listOf(
                    SynthesizedItemDraft("helium_4", "Helium-4", "⁴He", "🎈", ScaleTier.ATOM, "Fused stellar ash.", emptyList())
                ),
                chainSteps = listOf("Cloud Collapse", "Ignition", "Main Sequence Star"),
                reactionDirection = ReactionDirection.ASCEND,
                reactionExplanation = "Energy ignites condensed Matter into a fusing Star."
            )

            sortedKey == "atoms+void" || sortedKey == "energy+void" -> SynthesisDraft(
                primary = SynthesizedItemDraft(
                    slug = "quantum_fluctuation",
                    name = "Quantum Fluctuation",
                    symbolOrFormula = "ΔE·Δt",
                    emoji = "🌀",
                    scaleTier = ScaleTier.SUBATOMIC,
                    lore = "Temporary virtual particle-antiparticle emergence out of empty vacuum space.",
                    tags = listOf("quantum", "vacuum")
                ),
                byproducts = listOf(
                    SynthesizedItemDraft("quark", "Quark", "q", "✨", ScaleTier.SUBATOMIC, "Transient hadron seed.", emptyList())
                ),
                chainSteps = emptyList(),
                reactionDirection = ReactionDirection.DECAY,
                reactionExplanation = "Void fluctuations split potential into virtual subatomic pairs."
            )

            sortedKey == "matter+void" -> SynthesisDraft(
                primary = SynthesizedItemDraft(
                    slug = "dark_matter",
                    name = "Dark Matter",
                    symbolOrFormula = "Ω_m",
                    emoji = "🌑",
                    scaleTier = ScaleTier.COSMIC,
                    lore = "Invisible gravitational scaffolding binding galaxies across the void.",
                    tags = listOf("cosmic", "gravity")
                ),
                byproducts = emptyList(),
                chainSteps = emptyList(),
                reactionDirection = ReactionDirection.EMERGE,
                reactionExplanation = "Matter dispersed into Void yields non-luminous Dark Matter."
            )

            slugs.count { it == "atoms" } == 3 || (sortedKey == "atoms+atoms+energy" && condition == ForgeCondition.STELLAR_HEAT) -> SynthesisDraft(
                primary = SynthesizedItemDraft(
                    slug = "carbon",
                    name = "Carbon",
                    symbolOrFormula = "C (6)",
                    emoji = "💎",
                    scaleTier = ScaleTier.ATOM,
                    lore = "Versatile tetravalent backbone forged by triple-alpha fusion inside stars.",
                    tags = listOf("organic", "stellar")
                ),
                byproducts = emptyList(),
                chainSteps = listOf("Helium", "Beryllium-8", "Carbon-12"),
                reactionDirection = ReactionDirection.ASCEND,
                reactionExplanation = "Three atomic cores fuse through the triple-alpha pathway into Carbon."
            )

            sortedKey == "hydrogen+oxygen" || sortedKey == "hydrogen+hydrogen+oxygen" -> SynthesisDraft(
                primary = SynthesizedItemDraft(
                    slug = "water",
                    name = "Water",
                    symbolOrFormula = "H₂O",
                    emoji = "💧",
                    scaleTier = ScaleTier.MOLECULE,
                    lore = "Polar covalent liquid essential for atmospheric cycles and biological life.",
                    tags = listOf("solvent", "life")
                ),
                byproducts = listOf(
                    SynthesizedItemDraft("thermal_energy", "Thermal Energy", "ΔH", "🔥", ScaleTier.SUBATOMIC, "Exothermic bond energy.", emptyList())
                ),
                chainSteps = emptyList(),
                reactionDirection = ReactionDirection.ASCEND,
                reactionExplanation = "Hydrogen bonds with Oxygen to form liquid Water (H₂O) and release heat."
            )

            sortedKey == "atoms+atoms" -> SynthesisDraft(
                primary = SynthesizedItemDraft(
                    slug = "oxygen",
                    name = "Oxygen",
                    symbolOrFormula = "O (8)",
                    emoji = "🫧",
                    scaleTier = ScaleTier.ATOM,
                    lore = "Reactive chalcogen forged in massive stars — fuels respiration, water, and silicate rock.",
                    tags = listOf("atom", "atmosphere")
                ),
                byproducts = emptyList(),
                chainSteps = listOf("Helium + Carbon", "Oxygen-16"),
                reactionDirection = ReactionDirection.ASCEND,
                reactionExplanation = "Atomic cores fuse into Oxygen (O, 8)."
            )

            sortedKey == "atoms+energy+matter" || sortedKey == "energy+molecule" -> SynthesisDraft(
                primary = SynthesizedItemDraft(
                    slug = "nitrogen",
                    name = "Nitrogen",
                    symbolOrFormula = "N (7)",
                    emoji = "🌬️",
                    scaleTier = ScaleTier.ATOM,
                    lore = "Triple-bonded atmospheric gas essential to amino acids, DNA bases, and planetary air.",
                    tags = listOf("atom", "atmosphere", "chon")
                ),
                byproducts = emptyList(),
                chainSteps = listOf("CNO Cycle", "Nitrogen-14"),
                reactionDirection = ReactionDirection.ASCEND,
                reactionExplanation = "Energized nuclei settle via CNO synthesis into Nitrogen (N, 7)."
            )

            sortedKey == "matter+matter" -> SynthesisDraft(
                primary = SynthesizedItemDraft(
                    slug = "stone",
                    name = "Stone",
                    symbolOrFormula = "SiO₂",
                    emoji = "🪨",
                    scaleTier = ScaleTier.MATERIAL,
                    lore = "Compacted silicate bedrock forming planetary crusts and early tools.",
                    tags = listOf("geology", "mineral")
                ),
                byproducts = emptyList(),
                chainSteps = emptyList(),
                reactionDirection = ReactionDirection.ASCEND,
                reactionExplanation = "Compressed baryonic dust lithifies into durable silicate Stone."
            )

            sortedKey == "matter+stone" -> SynthesisDraft(
                primary = SynthesizedItemDraft(
                    slug = "road",
                    name = "Road",
                    symbolOrFormula = "km",
                    emoji = "🛣️",
                    scaleTier = ScaleTier.MATERIAL,
                    lore = "Leveled stone thoroughfare linking settlements across measurable kilometer spans.",
                    tags = listOf("movement", "architecture", "infrastructure")
                ),
                byproducts = emptyList(),
                chainSteps = emptyList(),
                reactionDirection = ReactionDirection.ASCEND,
                reactionExplanation = "Fitted Stone clears an overland Road ready for movement and architecture."
            )

            (chamber == ForgeChamber.COSMOS && (sortedKey == "matter+water" || sortedKey == "stone+water" || sortedKey == "oxygen+stone+water")) ||
                sortedKey == "carbon+oxygen+water" -> SynthesisDraft(
                primary = SynthesizedItemDraft(
                    slug = "earth",
                    name = "Earth",
                    symbolOrFormula = "⊕ Terra",
                    emoji = "🌍",
                    scaleTier = ScaleTier.PLANET,
                    lore = "Temperate rocky cradle world with liquid oceans, protective magnetosphere, and carbon-water cycles.",
                    tags = listOf("planet", "earth", "habitable")
                ),
                byproducts = listOf(
                    SynthesizedItemDraft("atmosphere", "Atmosphere", "N₂/O₂", "🌫️", ScaleTier.MOLECULE, "Breathable planetary air blanket.", listOf("gas"))
                ),
                chainSteps = listOf("Silicate Mantle", "Hydrosphere", "Earth"),
                reactionDirection = ReactionDirection.ASCEND,
                reactionExplanation = "Liquid water stabilizes a rocky world's crust into fertile Earth."
            )

            sortedKey == "carbon+hydrogen+nitrogen+oxygen" || sortedKey == "carbon+hydrogen+nitrogen+oxygen+water" -> SynthesisDraft(
                primary = SynthesizedItemDraft(
                    slug = "human",
                    name = "Human",
                    symbolOrFormula = "Homo sapiens",
                    emoji = "🧑",
                    scaleTier = ScaleTier.LIFE_TECH,
                    lore = "Sentient terrestrial primate assembled from the four CHON elements (Carbon, Hydrogen, Nitrogen, Oxygen).",
                    tags = listOf("bio", "human", "being", "chon")
                ),
                byproducts = listOf(
                    SynthesizedItemDraft("amino_acid", "Amino Acid", "R-CH(NH₂)COOH", "🧬", ScaleTier.MOLECULE, "Prebiotic molecular monomer.", listOf("bio", "chon"))
                ),
                chainSteps = listOf("CHON Elements", "Amino Acids & DNA", "Cellular Evolution", "Human"),
                reactionDirection = ReactionDirection.ASCEND,
                reactionExplanation = "Carbon, Hydrogen, Nitrogen, and Oxygen weave through organic complexity into a conscious Human."
            )

            sortedKey == "carbon+water" || sortedKey == "carbon+matter+water" || sortedKey == "atoms+water" -> SynthesisDraft(
                primary = SynthesizedItemDraft(
                    slug = "proto_cell",
                    name = "Proto-Cell",
                    symbolOrFormula = "🧬",
                    emoji = "🧬",
                    scaleTier = ScaleTier.LIFE_TECH,
                    lore = "Self-replicating lipid membrane enclosing carbon biochemistry inside aqueous pools.",
                    tags = listOf("bio", "cell", "evolution")
                ),
                byproducts = emptyList(),
                chainSteps = listOf("Carbon Chemistry", "Lipid Vesicle", "Proto-Cell"),
                reactionDirection = ReactionDirection.ASCEND,
                reactionExplanation = "Carbon chemistry in liquid Water self-assembles into a living Proto-Cell."
            )

            sortedKey == "energy+proto_cell" || sortedKey == "photon+proto_cell" || sortedKey == "atoms+proto_cell" -> SynthesisDraft(
                primary = SynthesizedItemDraft(
                    slug = "plants",
                    name = "Plants",
                    symbolOrFormula = "🌿 O₂+",
                    emoji = "🌿",
                    scaleTier = ScaleTier.LIFE_TECH,
                    lore = "Photosynthetic flora harvesting light energy to convert CO₂ and water into biomass and oxygen.",
                    tags = listOf("bio", "plant", "flora")
                ),
                byproducts = listOf(
                    SynthesizedItemDraft("oxygen", "Oxygen", "O (8)", "🫧", ScaleTier.ATOM, "Photosynthetic oxygen.", listOf("atmosphere"))
                ),
                chainSteps = listOf("Proto-Cell", "Chloroplast", "Plants"),
                reactionDirection = ReactionDirection.ASCEND,
                reactionExplanation = "Sunlight energizes Proto-Cells into photosynthetic Plants."
            )

            sortedKey == "proto_cell+water" || sortedKey == "matter+proto_cell" -> SynthesisDraft(
                primary = SynthesizedItemDraft(
                    slug = "fish",
                    name = "Fish",
                    symbolOrFormula = "🐟",
                    emoji = "🐟",
                    scaleTier = ScaleTier.LIFE_TECH,
                    lore = "Jawed aquatic vertebrates navigating oceans with fins and gills — bridge toward land fauna.",
                    tags = listOf("bio", "animal", "fauna", "evolution")
                ),
                byproducts = emptyList(),
                chainSteps = listOf("Proto-Cell", "Multicellular", "Fish"),
                reactionDirection = ReactionDirection.ASCEND,
                reactionExplanation = "Aquatic Proto-Cells specialize into motile ocean-swimming Fish."
            )

            sortedKey == "earth+fish" || sortedKey == "fish+stone" || sortedKey == "fish+matter" -> SynthesisDraft(
                primary = SynthesizedItemDraft(
                    slug = "lizard",
                    name = "Lizard",
                    symbolOrFormula = "🦎",
                    emoji = "🦎",
                    scaleTier = ScaleTier.LIFE_TECH,
                    lore = "Terrestrial vertebrate descended from lobe-finned fish stepping onto dry planetary continents.",
                    tags = listOf("bio", "animal", "fauna", "evolution")
                ),
                byproducts = emptyList(),
                chainSteps = listOf("Fish", "Tetrapod", "Lizard"),
                reactionDirection = ReactionDirection.ASCEND,
                reactionExplanation = "Fish adapt sturdy limbs and lungs on land, evolving into the Lizard."
            )

            sortedKey == "energy+lizard" || sortedKey == "lizard+plants" -> SynthesisDraft(
                primary = SynthesizedItemDraft(
                    slug = "mammal",
                    name = "Mammal",
                    symbolOrFormula = "🦊",
                    emoji = "🦊",
                    scaleTier = ScaleTier.LIFE_TECH,
                    lore = "Warm-blooded neocortical animals thriving across forests and plains.",
                    tags = listOf("bio", "animal", "fauna", "evolution")
                ),
                byproducts = emptyList(),
                chainSteps = listOf("Lizard", "Synapsid", "Mammal"),
                reactionDirection = ReactionDirection.ASCEND,
                reactionExplanation = "Endothermic metabolism transforms terrestrial reptiles into agile Mammals."
            )

            sortedKey == "consciousness+mammal" || sortedKey == "consciousness+lizard" ||
                sortedKey == "carbon+lizard+water" || sortedKey == "energy+earth+proto_cell" -> SynthesisDraft(
                primary = SynthesizedItemDraft(
                    slug = "human",
                    name = "Human",
                    symbolOrFormula = "Homo sapiens",
                    emoji = "🧑",
                    scaleTier = ScaleTier.LIFE_TECH,
                    lore = "Tool-making sentient beings evolved across millions of generations from oceans and land fauna.",
                    tags = listOf("bio", "human", "being")
                ),
                byproducts = emptyList(),
                chainSteps = listOf("Proto-Cell", "Fish", "Lizard", "Human"),
                reactionDirection = ReactionDirection.ASCEND,
                reactionExplanation = "Evolutionary awareness culminates in upright, tool-crafting Humans."
            )

            sortedKey == "fish+human" || sortedKey == "human+lizard" || sortedKey == "human+mammal" || sortedKey == "animals+human" -> SynthesisDraft(
                primary = SynthesizedItemDraft(
                    slug = "hunting",
                    name = "Hunting",
                    symbolOrFormula = "🏹",
                    emoji = "🏹",
                    scaleTier = ScaleTier.LIFE_TECH,
                    lore = "Coordinated tracking, toolcraft, and foraging sustaining early human bands.",
                    tags = listOf("subsistence", "hunting", "movement")
                ),
                byproducts = emptyList(),
                chainSteps = listOf("Tracking", "Spearcraft", "Hunting"),
                reactionDirection = ReactionDirection.ASCEND,
                reactionExplanation = "Humans coordinate tracking and tools with wild fauna to pioneer Hunting."
            )

            sortedKey == "human+plants" || sortedKey == "earth+human+plants" || sortedKey == "human+plants+water" -> SynthesisDraft(
                primary = SynthesizedItemDraft(
                    slug = "farming",
                    name = "Farming",
                    symbolOrFormula = "🌾",
                    emoji = "🌾",
                    scaleTier = ScaleTier.LIFE_TECH,
                    lore = "Intentional cultivation of crops and irrigation anchoring permanent planetary villages.",
                    tags = listOf("subsistence", "farming", "agriculture")
                ),
                byproducts = emptyList(),
                chainSteps = listOf("Seed Selection", "Irrigation", "Farming"),
                reactionDirection = ReactionDirection.ASCEND,
                reactionExplanation = "Cultivating Plants in fertile soil births stationary Farming."
            )

            sortedKey == "human+stone" || sortedKey == "human+matter+stone" || sortedKey == "human+road+stone" -> SynthesisDraft(
                primary = SynthesizedItemDraft(
                    slug = "architecture",
                    name = "Architecture",
                    symbolOrFormula = "🏛️",
                    emoji = "🏛️",
                    scaleTier = ScaleTier.MATERIAL,
                    lore = "Load-bearing shelters, arches, and civic structures lifting humanity into true civilization.",
                    tags = listOf("architecture", "engineering", "structure")
                ),
                byproducts = emptyList(),
                chainSteps = listOf("Quarry", "Masonry", "Architecture"),
                reactionDirection = ReactionDirection.ASCEND,
                reactionExplanation = "Humans engineer cut Stone into lasting structural Architecture."
            )

            chamber == ForgeChamber.CIVILIZATION && sortedKey == "energy+human" -> {
                val tags = ForgeWorlds.withWorldTag(listOf("civilization", "space"), activeWorld.slug)
                val lore = "Reusable orbital propulsion invented on ${activeWorld.name}, opening interplanetary travel."
                SynthesisDraft(
                    primary = SynthesizedItemDraft(
                        slug = "orbital_spaceflight",
                        name = "Orbital Spaceflight",
                        symbolOrFormula = "Δv",
                        emoji = "🚀",
                        scaleTier = ScaleTier.CIVILIZATION,
                        lore = lore,
                        tags = tags
                    ),
                    byproducts = emptyList(),
                    chainSteps = listOf("Thrusters", "Low Orbit", "Interplanetary Gate"),
                    reactionDirection = ReactionDirection.ASCEND,
                    reactionExplanation = lore
                )
            }

            // --- Actions, Limbs & Sentient Comedy Chains ---
            sortedKey == "hands+human" || (slugs.contains("hands") && (slugs.contains("human") || slugs.contains("bipedal_fish") || slugs.contains("alien"))) -> SynthesisDraft(
                primary = SynthesizedItemDraft(
                    slug = "waving",
                    name = "Waving",
                    symbolOrFormula = "👋",
                    emoji = "👋",
                    scaleTier = ScaleTier.CONSCIOUSNESS,
                    lore = "Universal friendly limb oscillation signaling either 'hello' or 'I definitely meant to press that button'.",
                    tags = listOf("action", "gesture", "concept"),
                    isRealWorldConcept = true
                ),
                byproducts = emptyList(),
                chainSteps = listOf("Hands", "Sentient Intent", "Waving"),
                reactionDirection = ReactionDirection.EMERGE,
                reactionExplanation = "Pairing Hands with a sentient being produces unmistakable friendly Waving."
            )

            sortedKey == "caveman_grunts+mouth" -> SynthesisDraft(
                primary = SynthesizedItemDraft(
                    slug = "yelling",
                    name = "Yelling",
                    symbolOrFormula = "dB+",
                    emoji = "📢",
                    scaleTier = ScaleTier.CONSCIOUSNESS,
                    lore = "High-decibel vocal projection invented the exact afternoon someone dropped a basalt hammer on their toe.",
                    tags = listOf("action", "vocal", "concept"),
                    isRealWorldConcept = true
                ),
                byproducts = listOf(
                    SynthesizedItemDraft("echo", "Echo", "(( ))", "🔊", ScaleTier.MATERIAL, "Reflected acoustic wave.", listOf("sound"))
                ),
                chainSteps = listOf("Caveman Grunts", "Resonant Mouth", "Yelling"),
                reactionDirection = ReactionDirection.ASCEND,
                reactionExplanation = "Funneling Caveman Grunts through a Mouth amplifies into resounding Yelling."
            )

            sortedKey == "feet+fish+shoes" -> SynthesisDraft(
                primary = SynthesizedItemDraft(
                    slug = "bipedal_fish",
                    name = "Bipedal Fish",
                    symbolOrFormula = "🐟👟",
                    emoji = "🐟",
                    scaleTier = ScaleTier.LIFE_TECH,
                    lore = "Upright fish with a shockingly confident spine and sneakers—still legally required to swim every ten minutes because gills.",
                    tags = listOf("mythical", "being", "bio", "limb", "humor"),
                    isRealWorldConcept = false
                ),
                byproducts = listOf(
                    SynthesizedItemDraft("wet_sneakers", "Wet Sneakers", "👟💧", "👟", ScaleTier.MATERIAL, "Squelching footwear of questionable utility.", listOf("mythical"), isRealWorldConcept = false)
                ),
                chainSteps = listOf("Fish + Feet", "Straight Spine", "Add Shoes -> Bipedal Fish"),
                reactionDirection = ReactionDirection.EMERGE,
                reactionExplanation = "Giving a Fish both Feet and Shoes grants it an upright spine and impeccable footwear, though gills still mandate swim breaks."
            )

            sortedKey == "eggs+flour+oven+sugar+water" -> SynthesisDraft(
                primary = SynthesizedItemDraft(
                    slug = "cake",
                    name = "Cake",
                    symbolOrFormula = "🎂",
                    emoji = "🎂",
                    scaleTier = ScaleTier.CIVILIZATION,
                    lore = "Celebratory five-reactant baked confection uniting chemistry, agriculture, and thermodynamics.",
                    tags = listOf("food", "culinary", "celebration"),
                    isRealWorldConcept = true
                ),
                byproducts = listOf(
                    SynthesizedItemDraft("aroma", "Sweet Aroma", "♨️", "🧁", ScaleTier.MOLECULE, "Maillard caramel scent.", listOf("scent"))
                ),
                chainSteps = listOf("Batter (Flour+Eggs+Sugar+Water)", "Maillard Heat in Oven", "Cake"),
                reactionDirection = ReactionDirection.ASCEND,
                reactionExplanation = "Five pantry and thermal inputs bake cleanly into a celebratory Cake."
            )

            room == ForgeRoom.CONCEPTS && sortedKey.contains("caveman_grunts") -> SynthesisDraft(
                primary = SynthesizedItemDraft(
                    slug = "first_joke",
                    name = "First Joke",
                    symbolOrFormula = "ha²",
                    emoji = "🤣",
                    scaleTier = ScaleTier.CONSCIOUSNESS,
                    lore = "The universe's earliest punchline—still only 42% clear without the accompanying eyebrow raise.",
                    tags = listOf("concept", "humor", "language"),
                    isRealWorldConcept = true
                ),
                byproducts = emptyList(),
                chainSteps = listOf("Caveman Grunts", "Absurd Timing", "First Joke"),
                reactionDirection = ReactionDirection.EMERGE,
                reactionExplanation = "Caveman Grunts collided in the Concepts Room crystallize into humanity's First Joke."
            )

            else -> null
        }
    }
}
