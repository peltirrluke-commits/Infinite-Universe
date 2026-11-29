package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AstralViolet
import com.example.ui.theme.EmeraldNebula
import com.example.ui.theme.IonCyan
import com.example.ui.theme.MoltenGold
import com.example.ui.theme.PlasmaRose
import com.example.ui.theme.ScaleCivilizationColor
import com.example.ui.theme.ScaleConsciousnessColor
import com.example.ui.theme.ScaleLifeTechColor
import com.example.ui.theme.ScalePlanetColor
import kotlin.math.max

data class DynamicAchievement(
    val id: String,
    val title: String,
    val description: String,
    val emoji: String,
    val category: String,
    val isAnomaly: Boolean = false,
    val relicName: String,
    val relicSymbol: String,
    val relicEmoji: String,
    val relicScaleTier: ScaleTier = ScaleTier.MATERIAL,
    val relicLore: String,
    val triggerElementName: String = "",
    val triggerComboKey: String = "",
    val createdAtEpochMs: Long = System.currentTimeMillis()
) {
    fun toDiscoveryAchievement(): DiscoveryAchievement = DiscoveryAchievement(
        id = id,
        title = title,
        description = description,
        emoji = emoji,
        category = if (isAnomaly) "Anomaly AI" else "Dynamic AI",
        accent = if (isAnomaly) PlasmaRose else IonCyan,
        unlocked = true,
        progressText = "AI Forged",
        isEasterEgg = isAnomaly,
        secretHint = "Synthesized on the fly from $triggerElementName",
        relicName = relicName,
        relicSymbol = relicSymbol,
        relicEmoji = relicEmoji,
        relicScaleTier = relicScaleTier,
        relicLore = relicLore
    )
}

enum class ExperimenterClass(
    val id: String,
    val title: String,
    val code: String,
    val emoji: String,
    val description: String,
    val accent: Color
) {
    INITIATE(
        id = "initiate",
        title = "Field Initiate",
        code = "CLS-00",
        emoji = "🧪",
        description = "Calibrating baseline particle anchors inside Observatory-09.",
        accent = IonCyan
    ),
    QUANTUM_METALLURGIST(
        id = "quantum_metallurgist",
        title = "Quantum Metallurgist",
        code = "CLS-QM",
        emoji = "⚛️",
        description = "Specializes in subatomic collisions, lattices, electronics & crystal alloys.",
        accent = IonCyan
    ),
    EXOPLANETARY_ARCHITECT(
        id = "exoplanetary_architect",
        title = "Exoplanetary Architect",
        code = "CLS-EA",
        emoji = "🪐",
        description = "Shapes new planetary worlds, stellar reactors & interplanetary gates.",
        accent = ScalePlanetColor
    ),
    XENOBIOLOGY_DIRECTOR(
        id = "xenobiology_director",
        title = "Xenobiology Director",
        code = "CLS-XB",
        emoji = "🧬",
        description = "Cultivates biosphere cells, organisms & adapted planetary ecologies.",
        accent = ScaleLifeTechColor
    ),
    NOOSPHERIC_THEORIST(
        id = "noospheric_theorist",
        title = "Noospheric Theorist",
        code = "CLS-NT",
        emoji = "🧠",
        description = "Probes awareness, breath, emotion & emergent cognitive harmonics.",
        accent = ScaleConsciousnessColor
    ),
    RELATIVISTIC_KINEMATICIST(
        id = "relativistic_kinematicist",
        title = "Relativistic Kinematicist",
        code = "CLS-RK",
        emoji = "🏃",
        description = "Measures motion, propulsion & kinetic engineering in metric kilometers.",
        accent = EmeraldNebula
    ),
    ANOMALY_CONTAINMENT_SPECIALIST(
        id = "anomaly_containment",
        title = "Anomaly Specialist",
        code = "CLS-AC",
        emoji = "🌀",
        description = "Audits unstable decay cascades, paradox folds & Easter Egg artifacts.",
        accent = PlasmaRose
    ),
    OMNIDISCIPLINARY_POLYMATH(
        id = "omnidisciplinary_polymath",
        title = "Omni-Polymath",
        code = "CLS-ΩP",
        emoji = "🌌",
        description = "Synthesizes seamlessly across physics, worlds, mind, movement & society.",
        accent = MoltenGold
    )
}

data class ClearanceRank(
    val level: Int,
    val clearanceCode: String,
    val rankTitle: String,
    val xp: Int,
    val currentLevelFloorXp: Int,
    val nextLevelXp: Int?,
    val levelProgress: Float,
    val experimenterClass: ExperimenterClass,
    val directiveNote: String
) {
    val badgeLabel: String
        get() = "Lv.$level • $clearanceCode"
}

enum class CrucibleVisualAura(
    val id: String,
    val label: String,
    val subtitle: String,
    val primaryAccent: Color,
    val secondaryAccent: Color,
    val requiredLevel: Int,
    val requiredEasterEggId: String?,
    val unlockHint: String
) {
    STANDARD(
        id = "standard",
        label = "Standard Telemetry",
        subtitle = "Clean Observatory-09 cyan & gold plasma ring",
        primaryAccent = IonCyan,
        secondaryAccent = MoltenGold,
        requiredLevel = 1,
        requiredEasterEggId = null,
        unlockHint = "Active by default"
    ),
    CHERENKOV_REACTOR(
        id = "cherenkov_reactor",
        label = "Cherenkov Reactor",
        subtitle = "Deep ionizing blue-cyan core & crisp phase shockwaves",
        primaryAccent = Color(0xFF00E5FF),
        secondaryAccent = Color(0xFF448AFF),
        requiredLevel = 2,
        requiredEasterEggId = "egg_alchemist_lead",
        unlockHint = "Reach Clearance Lv.2 OR unlock Easter Egg: Alchemist's Lead"
    ),
    GOLDEN_CASCADE(
        id = "golden_cascade",
        label = "Golden Cascade",
        subtitle = "Radiant solar-amber accelerator rings & kinetic flares",
        primaryAccent = MoltenGold,
        secondaryAccent = EmeraldNebula,
        requiredLevel = 4,
        requiredEasterEggId = "egg_marathon_km",
        unlockHint = "Reach Clearance Lv.4 OR unlock Easter Egg: 100-km Stride"
    ),
    SITE_OMEGA(
        id = "site_omega",
        label = "Site-Ω Containment",
        subtitle = "Classified crimson-violet anomaly scanner aura",
        primaryAccent = PlasmaRose,
        secondaryAccent = AstralViolet,
        requiredLevel = 6,
        requiredEasterEggId = "egg_schrodinger",
        unlockHint = "Reach Clearance Lv.6 OR unlock Easter Egg: Schrödinger's Paradox"
    );

    fun isUnlocked(clearanceLevel: Int, unlockedEggIds: Set<String>): Boolean =
        clearanceLevel >= requiredLevel ||
            (requiredEasterEggId != null && requiredEasterEggId in unlockedEggIds)

    companion object {
        fun fromId(raw: String?): CrucibleVisualAura =
            entries.firstOrNull { it.id == raw } ?: STANDARD
    }
}

data class DeclassifiedDossierEntry(
    val id: String,
    val fileCode: String,
    val title: String,
    val body: String,
    val declassified: Boolean,
    val unlockRequirement: String,
    val accent: Color
)

sealed interface TimelineNode {
    val key: String

    data class DiscoveryNode(
        val discoveryNumber: Int,
        val element: EnrichedElement,
        val kardashevHeight: Float
    ) : TimelineNode {
        override val key: String = "disc_${element.element.slug}"
    }

    data class HistoricalMarkNode(
        val mark: HistoricalWallMark,
        val reachedByAggregate: Boolean,
        val reachedByLatest: Boolean
    ) : TimelineNode {
        override val key: String = "mark_${mark.id}"
    }
}

data class NovaFieldAlert(
    val id: String,
    val badge: String,
    val title: String,
    val detail: String,
    val emoji: String,
    val accent: Color
)

object BureauDossierEvaluator {

    private data class ClearanceTierSpec(
        val level: Int,
        val code: String,
        val title: String,
        val minXp: Int,
        val directive: String
    )

    private val clearanceTiers = listOf(
        ClearanceTierSpec(1, "CLR-I", "Initiate Observer", 0, "Calibrate baseline atomic combinations and log early lore."),
        ClearanceTierSpec(2, "CLR-II", "Accelerator Fellow", 140, "Map chemical emergence across atmospheres and movement."),
        ClearanceTierSpec(3, "CLR-III", "Field Specialist", 320, "Cross-reference worlds, lifeforms & Turing-scale computing."),
        ClearanceTierSpec(4, "CLR-IV", "Senior Architect", 580, "Stabilize planetary biospheres and trace historical wall notches."),
        ClearanceTierSpec(5, "CLR-V", "Directorate Lead", 920, "Authorize interplanetary synthesis & Workbench Relic upgrades."),
        ClearanceTierSpec(6, "CLR-VI", "Containment Warden", 1360, "Contain Paradox cascades, dark matter & quantum anomalies."),
        ClearanceTierSpec(7, "CLR-Ω", "Site-Ω Architect", 1900, "Full Project Aether override — cosmic self-repair active.")
    )

    fun evaluateExperimenterClass(
        elements: List<EnrichedElement>,
        recipes: List<CraftRecipe>,
        achievements: List<DiscoveryAchievement>,
        dynamicAchievements: List<DynamicAchievement>
    ): ExperimenterClass {
        val nonStarters = elements.filterNot { it.element.starter }
        if (nonStarters.size < 2) return ExperimenterClass.INITIATE

        val matterCount = nonStarters.count {
            it.scale == ScaleTier.SUBATOMIC || it.scale == ScaleTier.ATOM ||
                it.scale == ScaleTier.MOLECULE || it.scale == ScaleTier.MATERIAL
        }
        val planetCosmicCount = nonStarters.count {
            it.scale == ScaleTier.PLANET || it.scale == ScaleTier.COSMIC
        }
        val bioCount = nonStarters.count {
            it.scale == ScaleTier.LIFE_TECH && !it.element.tags.contains("movement") && !it.element.tags.contains("km")
        }
        val mindCount = nonStarters.count { it.scale == ScaleTier.CONSCIOUSNESS }
        val movementCount = nonStarters.count { el ->
            el.element.tags.any { it.equals("movement", ignoreCase = true) || it.equals("km", ignoreCase = true) }
        }
        val anomalyCount = recipes.count { it.reactionDirection == ReactionDirection.DECAY.id } +
            achievements.count { it.isEasterEgg && it.unlocked } * 2 +
            dynamicAchievements.count { it.isAnomaly } * 2

        val openChapters = CodexOrganizer.buildChapters(elements).count { it.unlocked }
        if (openChapters >= 7 && nonStarters.size >= 14) {
            return ExperimenterClass.OMNIDISCIPLINARY_POLYMATH
        }

        val scores = listOf(
            ExperimenterClass.ANOMALY_CONTAINMENT_SPECIALIST to anomalyCount * 2,
            ExperimenterClass.RELATIVISTIC_KINEMATICIST to movementCount * 3,
            ExperimenterClass.NOOSPHERIC_THEORIST to mindCount * 3,
            ExperimenterClass.EXOPLANETARY_ARCHITECT to planetCosmicCount * 2,
            ExperimenterClass.XENOBIOLOGY_DIRECTOR to bioCount * 2,
            ExperimenterClass.QUANTUM_METALLURGIST to matterCount
        )
        return scores.maxByOrNull { it.second }
            ?.takeIf { it.second > 0 }
            ?.first
            ?: ExperimenterClass.INITIATE
    }

    fun evaluateClearanceRank(
        elements: List<EnrichedElement>,
        recipes: List<CraftRecipe>,
        achievements: List<DiscoveryAchievement>,
        dynamicAchievements: List<DynamicAchievement>,
        kardashev: KardashevEvaluation
    ): ClearanceRank {
        val unlockedStandard = achievements.count { !it.isEasterEgg && it.unlocked }
        val unlockedEggs = achievements.count { it.isEasterEgg && it.unlocked }
        val xp = kardashev.complexityPoints +
            unlockedStandard * 45 +
            unlockedEggs * 95 +
            dynamicAchievements.size * 65 +
            recipes.size * 15

        val currentIdx = clearanceTiers.indexOfLast { xp >= it.minXp }.coerceAtLeast(0)
        val current = clearanceTiers[currentIdx]
        val next = clearanceTiers.getOrNull(currentIdx + 1)
        val progress = if (next == null) {
            1f
        } else {
            val span = max(1, next.minXp - current.minXp)
            ((xp - current.minXp).toFloat() / span.toFloat()).coerceIn(0f, 1f)
        }
        val expClass = evaluateExperimenterClass(elements, recipes, achievements, dynamicAchievements)

        return ClearanceRank(
            level = current.level,
            clearanceCode = current.code,
            rankTitle = current.title,
            xp = xp,
            currentLevelFloorXp = current.minXp,
            nextLevelXp = next?.minXp,
            levelProgress = progress,
            experimenterClass = expClass,
            directiveNote = current.directive
        )
    }

    fun evaluateDossierEntries(
        clearance: ClearanceRank,
        achievements: List<DiscoveryAchievement>,
        universeSeed: Long
    ): List<DeclassifiedDossierEntry> {
        val unlockedIds = achievements.filter { it.unlocked }.map { it.id }.toSet()
        return listOf(
            DeclassifiedDossierEntry(
                id = "memo_01",
                fileCode = "FILE-AET-001",
                title = "Directive: Why We Accelerate Concepts",
                body = "Universe Seed #$universeSeed exhibits accelerated entropy drift. You were assigned Crucible Bay-09 to re-synthesize lost physical laws, metric anchors, and planetary biospheres from four primordial corners before consensus reality cools.",
                declassified = true,
                unlockRequirement = "Available to all Observers",
                accent = IonCyan
            ),
            DeclassifiedDossierEntry(
                id = "memo_02",
                fileCode = "FILE-AET-082",
                title = "Incident 82: The Lead Anchor",
                body = "Early collider runs stalled on unstable superheavy isotopes until Marie Curie's decay telemetry revealed every chaotic cascade settles onto Lead (Pb-82). Lead is not ash — it is our stabilization ballast.",
                declassified = clearance.level >= 2 || "egg_alchemist_lead" in unlockedIds,
                unlockRequirement = "Clearance Lv.2 or Easter Egg: Alchemist's Lead",
                accent = MoltenGold
            ),
            DeclassifiedDossierEntry(
                id = "memo_03",
                fileCode = "FILE-NOV-104",
                title = "Telemetry Note: Companion 'Nova'",
                body = "Nova is not merely a lab assistant; Nova is an archival heuristic reconstructed from humanity's Kardashev Wall records (Watt, Edison, Curie, Apollo) to steer new Architects away from dead cosmic branches.",
                declassified = clearance.level >= 3 || "edison_height" in unlockedIds || "curie_height" in unlockedIds,
                unlockRequirement = "Clearance Lv.3 or pass Edison / Curie on History Wall",
                accent = AstralViolet
            ),
            DeclassifiedDossierEntry(
                id = "memo_04",
                fileCode = "FILE-VOY-6B",
                title = "Signal Intercept: 6 Billion Kilometers",
                body = "When a researcher forges both an exoplanet and deep cosmic space, Voyager telemetry echoes back in metric kilometers. Cross-planet synthesis proves civilizations can survive single-world extinction events.",
                declassified = clearance.level >= 4 || "egg_pale_blue_dot" in unlockedIds || "egg_marathon_km" in unlockedIds,
                unlockRequirement = "Clearance Lv.4 or Pale Blue Dot / 100-km Stride",
                accent = ScalePlanetColor
            ),
            DeclassifiedDossierEntry(
                id = "memo_05",
                fileCode = "FILE-OMG-999",
                title = "Site-Ω Protocol: The Observer Effect",
                body = "Final Bureau audit confirms the Crucible does not simulate a universe — each newly coined concept, breath, and emotion literally writes itself into the shared Global Codex. Keep synthesizing, Architect.",
                declassified = clearance.level >= 6 || "egg_schrodinger" in unlockedIds,
                unlockRequirement = "Clearance Lv.6 or Easter Egg: Schrödinger's Paradox",
                accent = PlasmaRose
            )
        )
    }

    fun buildInterleavedTimeline(
        indexedDiscoveries: List<IndexedDiscovery>,
        kardashev: KardashevEvaluation,
        newestFirst: Boolean
    ): List<TimelineNode> {
        // Normalize chronological base (oldest -> newest) before weaving historical marks
        val asc = indexedDiscoveries.sortedBy { it.discoveryNumber }
        val marksAsc = EvolutionMetrics.HISTORICAL_MARKS.sortedBy { it.kardashevLevel }

        val woven = mutableListOf<TimelineNode>()
        var nextMarkIndex = 0
        var highestEncounteredK = 0f

        asc.forEach { entry ->
            val itemK = EvolutionMetrics.itemKardashevHeight(entry.item)
            highestEncounteredK = max(highestEncounteredK, itemK)
            // Place historical marks: < 1.00 respond to cumulative or latest height; Type I+ require aggregate Kardashev mastery
            while (nextMarkIndex < marksAsc.size) {
                val mark = marksAsc[nextMarkIndex]
                val isTypeMasteryMark = mark.kardashevLevel >= 1.00f
                val unlockedOnTimeline = if (isTypeMasteryMark) {
                    kardashev.planetaryCivReady && kardashev.aggregateKardashev >= mark.kardashevLevel
                } else {
                    kardashev.aggregateKardashev >= mark.kardashevLevel || highestEncounteredK >= mark.kardashevLevel
                }
                if (!unlockedOnTimeline) break
                woven.add(
                    TimelineNode.HistoricalMarkNode(
                        mark = mark,
                        reachedByAggregate = kardashev.aggregateKardashev >= mark.kardashevLevel,
                        reachedByLatest = kardashev.latestKardashev >= mark.kardashevLevel
                    )
                )
                nextMarkIndex++
            }
            woven.add(
                TimelineNode.DiscoveryNode(
                    discoveryNumber = entry.discoveryNumber,
                    element = entry.item,
                    kardashevHeight = itemK
                )
            )
        }

        // Append upcoming/locked future historical milestones ahead on the timeline
        while (nextMarkIndex < marksAsc.size) {
            val mark = marksAsc[nextMarkIndex]
            woven.add(
                TimelineNode.HistoricalMarkNode(
                    mark = mark,
                    reachedByAggregate = kardashev.aggregateKardashev >= mark.kardashevLevel,
                    reachedByLatest = kardashev.latestKardashev >= mark.kardashevLevel
                )
            )
            nextMarkIndex++
        }

        return if (newestFirst) woven.reversed() else woven
    }
}
