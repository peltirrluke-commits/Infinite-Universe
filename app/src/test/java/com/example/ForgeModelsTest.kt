package com.example

import com.example.data.OfflineReactionEngine
import com.example.model.BureauDossierEvaluator
import com.example.model.CodexOrganizer
import com.example.model.CombineMode
import com.example.model.CornerAnchor
import com.example.model.CosmicEpoch
import com.example.model.CosmicProgressionEvaluator
import com.example.model.CraftRecipe
import com.example.model.CrucibleVisualAura
import com.example.model.DiscoveredElement
import com.example.model.EnrichedElement
import com.example.model.EvolutionMetrics
import com.example.model.ExperimenterClass
import com.example.model.ForgeChamber
import com.example.model.ForgeCondition
import com.example.model.ForgeIds
import com.example.model.ForgeWorlds
import com.example.model.GlobalElementStat
import com.example.model.RarityTier
import com.example.model.ReactionDirection
import com.example.model.ScaleTier
import com.example.model.TimelineNode
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.first
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ForgeModelsTest {

    @Test
    fun slugify_normalizesFormulasAndSymbols() {
        assertEquals("h2o", ForgeIds.slugify("H₂O"))
        assertEquals("lead_206", ForgeIds.slugify("Lead-206!"))
        assertTrue(ForgeIds.slugify("   ").startsWith("el_"))
    }

    @Test
    fun buildComboKey_isOrderIndependentChamberAndWorldScoped() {
        val k1 = ForgeIds.buildComboKey(listOf("Proton", "Electron", "Neutron"), ForgeCondition.STELLAR_HEAT)
        val k2 = ForgeIds.buildComboKey(listOf("Electron", "Neutron", "Proton"), ForgeCondition.STELLAR_HEAT)
        val k3 = ForgeIds.buildComboKey(listOf("Electron", "Neutron", "Proton"), ForgeCondition.CRYO)

        assertEquals(k1, k2)
        assertNotEquals(k1, k3)
        assertTrue(k1.matches(Regex("^[a-zA-Z0-9_\\-]+$")))

        val civTerra = ForgeIds.buildComboKey(
            slugs = listOf("human", "water"),
            condition = ForgeCondition.AMBIENT,
            chamber = ForgeChamber.CIVILIZATION,
            activeWorldSlug = "primordial_terra"
        )
        val civOcean = ForgeIds.buildComboKey(
            slugs = listOf("human", "water"),
            condition = ForgeCondition.AMBIENT,
            chamber = ForgeChamber.CIVILIZATION,
            activeWorldSlug = "ocean_world"
        )
        assertNotEquals(civTerra, civOcean)
    }

    @Test
    fun rarityTier_categorizesCommonThroughUniqueOnlyYou() {
        val uniqueStat = GlobalElementStat(slug = "x", discoveryCount = 1L, firstDiscovererUid = "u1")
        assertEquals(RarityTier.UNIQUE, RarityTier.fromGlobalStat(uniqueStat, "u1"))

        val mythicStat = GlobalElementStat(slug = "x", discoveryCount = 3L, firstDiscovererUid = "u2")
        assertEquals(RarityTier.MYTHIC, RarityTier.fromGlobalStat(mythicStat, "u1"))

        val rareStat = GlobalElementStat(slug = "x", discoveryCount = 12L, firstDiscovererUid = "u2")
        assertEquals(RarityTier.RARE, RarityTier.fromGlobalStat(rareStat, "u1"))

        val uncommonStat = GlobalElementStat(slug = "x", discoveryCount = 45L, firstDiscovererUid = "u2")
        assertEquals(RarityTier.UNCOMMON, RarityTier.fromGlobalStat(uncommonStat, "u1"))

        val commonStat = GlobalElementStat(slug = "x", discoveryCount = 250L, firstDiscovererUid = "u2")
        assertEquals(RarityTier.COMMON, RarityTier.fromGlobalStat(commonStat, "u1"))
    }

    @Test
    fun worldTagsAndInterplanetaryCheckpoint_unlockCorrectly() {
        val tags = ForgeWorlds.withWorldTag(listOf("civilization", "city", "dome"), "ocean_world")
        val taggedElement = DiscoveredElement(slug = "hydro_dome", name = "Hydro Dome", tags = tags)
        assertEquals("ocean_world", ForgeWorlds.extractWorldTag(taggedElement))

        val lockedList = listOf(
            EnrichedElement(
                DiscoveredElement(slug = "ocean_world", name = "Ocean World", scaleTier = ScaleTier.PLANET.id),
                null,
                RarityTier.COMMON
            )
        )
        assertFalse(ForgeWorlds.evaluateCheckpoint(lockedList).unlocked)

        val unlockedViaTech = lockedList + EnrichedElement(
            DiscoveredElement(slug = "orbital_spaceflight", name = "Orbital Spaceflight", scaleTier = ScaleTier.CIVILIZATION.id),
            null,
            RarityTier.RARE
        )
        assertTrue(ForgeWorlds.evaluateCheckpoint(unlockedViaTech).unlocked)
    }

    @Test
    fun offlineReactions_supportAllChambersMovementKmAndBreath() {
        assertEquals(listOf("atoms", "energy", "void", "matter"), CornerAnchor.entries.map { it.id })

        val plasma = OfflineReactionEngine.synthesizeOffline(
            reactants = listOf(CornerAnchor.ATOMS.toDiscoveredElement(), CornerAnchor.ENERGY.toDiscoveredElement()),
            condition = ForgeCondition.STELLAR_HEAT
        )
        assertEquals("Plasma", plasma.primary.name)
        assertEquals(ReactionDirection.ASCEND, plasma.reactionDirection)

        val breath = OfflineReactionEngine.synthesizeOffline(
            reactants = listOf(
                DiscoveredElement(slug = "human", name = "Human", scaleTier = ScaleTier.LIFE_TECH.id),
                DiscoveredElement(slug = "oxygen", name = "Oxygen", scaleTier = ScaleTier.ATOM.id)
            ),
            condition = ForgeCondition.AMBIENT,
            chamber = ForgeChamber.CONSCIOUSNESS
        )
        assertEquals("Breath", breath.primary.name)
        assertEquals(ScaleTier.CONSCIOUSNESS, breath.primary.scaleTier)

        val walking = OfflineReactionEngine.synthesizeOffline(
            reactants = listOf(
                DiscoveredElement(slug = "human", name = "Human", scaleTier = ScaleTier.LIFE_TECH.id),
                DiscoveredElement(slug = "road", name = "Road", scaleTier = ScaleTier.MATERIAL.id)
            ),
            condition = ForgeCondition.AMBIENT,
            chamber = ForgeChamber.MOVEMENT
        )
        assertEquals("Walking", walking.primary.name)
        assertEquals("Kilometer", walking.byproducts.first().name)
        assertTrue(walking.primary.tags.contains("km"))

        val oceanPlanet = OfflineReactionEngine.synthesizeOffline(
            reactants = listOf(CornerAnchor.ATOMS.toDiscoveredElement(), CornerAnchor.MATTER.toDiscoveredElement()),
            condition = ForgeCondition.AMBIENT,
            chamber = ForgeChamber.COSMOS
        )
        assertEquals("Ocean World", oceanPlanet.primary.name)
        assertEquals(ScaleTier.PLANET, oceanPlanet.primary.scaleTier)

        val paradoxDecay = OfflineReactionEngine.synthesizeOffline(
            reactants = listOf(CornerAnchor.ATOMS.toDiscoveredElement(), CornerAnchor.VOID.toDiscoveredElement()),
            condition = ForgeCondition.QUANTUM_CHAOS,
            chamber = ForgeChamber.PARADOX
        )
        assertEquals(ReactionDirection.DECAY, paradoxDecay.reactionDirection)
    }

    @Test
    fun codexOrganizer_indexesChronologicallyUnlocksChaptersAndExtractsTopics() {
        val starter = EnrichedElement(
            DiscoveredElement(
                slug = "atoms",
                name = "Atoms",
                scaleTier = ScaleTier.ATOM.id,
                starter = true,
                tags = listOf("base", "atom"),
                discoveredAt = Timestamp(10L, 0)
            ),
            null,
            RarityTier.COMMON
        )
        val plasma = EnrichedElement(
            DiscoveredElement(
                slug = "plasma",
                name = "Plasma",
                scaleTier = ScaleTier.MATERIAL.id,
                tags = listOf("fusion", "stellar_heat", "world:primordial_terra"),
                discoveredAt = Timestamp(20L, 0)
            ),
            null,
            RarityTier.UNCOMMON
        )
        val breath = EnrichedElement(
            DiscoveredElement(
                slug = "breath",
                name = "Breath",
                scaleTier = ScaleTier.CONSCIOUSNESS.id,
                tags = listOf("vitality", "fusion"),
                discoveredAt = Timestamp(30L, 0)
            ),
            null,
            RarityTier.RARE
        )

        val items = listOf(breath, plasma, starter)

        val oldestFirst = CodexOrganizer.indexChronologically(items, newestFirst = false)
        assertEquals(listOf(1, 2, 3), oldestFirst.map { it.discoveryNumber })
        assertEquals(listOf("atoms", "plasma", "breath"), oldestFirst.map { it.item.element.slug })

        val newestFirst = CodexOrganizer.indexChronologically(items, newestFirst = true)
        assertEquals(listOf(3, 2, 1), newestFirst.map { it.discoveryNumber })
        assertEquals(listOf("breath", "plasma", "atoms"), newestFirst.map { it.item.element.slug })

        val chapters = CodexOrganizer.buildChapters(items)
        assertTrue(chapters.first { it.scale == ScaleTier.ATOM }.unlocked)
        assertTrue(chapters.first { it.scale == ScaleTier.MATERIAL }.unlocked)
        assertTrue(chapters.first { it.scale == ScaleTier.CONSCIOUSNESS }.unlocked)
        assertFalse(chapters.first { it.scale == ScaleTier.COSMIC }.unlocked)

        val topics = CodexOrganizer.extractDynamicTopics(items)
        assertEquals("fusion" to 2, topics.first())
        assertTrue(topics.any { it.first == "vitality" && it.second == 1 })
        assertFalse(topics.any { it.first == "base" || it.first.startsWith("world:") })
    }

    @Test
    fun evolutionMetrics_evaluatesKardashevWallEasterEggsAndRelicUpgrades() {
        val lead = EnrichedElement(
            DiscoveredElement(
                slug = "lead",
                name = "Lead",
                scaleTier = ScaleTier.ATOM.id,
                reactionDirection = ReactionDirection.DECAY.id,
                tags = listOf("decay"),
                discoveredAt = Timestamp(10L, 0)
            ),
            null,
            RarityTier.UNCOMMON
        )
        val walking = EnrichedElement(
            DiscoveredElement(
                slug = "walking",
                name = "Walking",
                scaleTier = ScaleTier.LIFE_TECH.id,
                tags = listOf("movement", "km"),
                discoveredAt = Timestamp(20L, 0)
            ),
            null,
            RarityTier.COMMON
        )
        val star = EnrichedElement(
            DiscoveredElement(
                slug = "star",
                name = "Star",
                scaleTier = ScaleTier.COSMIC.id,
                tags = listOf("stellar", "fusion"),
                discoveredAt = Timestamp(30L, 0)
            ),
            null,
            RarityTier.RARE
        )

        val items = listOf(lead, walking, star)
        val recipes = listOf(
            CraftRecipe(
                comboKey = "a__b__ambient",
                reactionDirection = ReactionDirection.DECAY.id
            )
        )

        val eval = EvolutionMetrics.evaluateEvolution(items, recipes)
        assertTrue(eval.aggregateKardashev > 0.25f)
        assertTrue(eval.latestKardashev > eval.aggregateKardashev)
        assertTrue(eval.passedMarks.any { it.id == "fire" })

        val achievements = EvolutionMetrics.evaluateAchievements(items, recipes, eval)
        val curieAch = achievements.first { it.id == "curie_decay" }
        val leadEgg = achievements.first { it.id == "egg_alchemist_lead" }
        assertTrue(curieAch.unlocked)
        assertTrue(leadEgg.isEasterEgg && leadEgg.unlocked)

        val relicUpgrade = OfflineReactionEngine.synthesizeOffline(
            reactants = listOf(walking.element, curieAch.toRelicElement()),
            condition = ForgeCondition.AMBIENT
        )
        assertTrue(relicUpgrade.primary.tags.contains("upgrade"))
        assertTrue(relicUpgrade.primary.name.contains("Isotope"))
    }

    @Test
    fun bureauDossierAndTimeline_weaveDiscoveriesRanksAurasAndDynamicFeats() {
        val walk1 = EnrichedElement(
            DiscoveredElement(
                slug = "walking",
                name = "Walking",
                scaleTier = ScaleTier.LIFE_TECH.id,
                tags = listOf("movement", "km"),
                discoveredAt = Timestamp(10L, 0)
            ),
            null,
            RarityTier.COMMON
        )
        val km = EnrichedElement(
            DiscoveredElement(
                slug = "kilometer",
                name = "Kilometer",
                scaleTier = ScaleTier.CIVILIZATION.id,
                tags = listOf("movement", "km"),
                discoveredAt = Timestamp(20L, 0)
            ),
            null,
            RarityTier.UNCOMMON
        )
        val star = EnrichedElement(
            DiscoveredElement(
                slug = "star",
                name = "Star",
                scaleTier = ScaleTier.COSMIC.id,
                tags = listOf("stellar", "fusion"),
                discoveredAt = Timestamp(30L, 0)
            ),
            null,
            RarityTier.RARE
        )

        val elements = listOf(walk1, km, star)
        val recipes = listOf(CraftRecipe(comboKey = "human__road__ambient__movement"))
        val eval = EvolutionMetrics.evaluateEvolution(elements, recipes, star)
        val baseAch = EvolutionMetrics.evaluateAchievements(elements, recipes, eval)

        val dyn = OfflineReactionEngine.synthesizeOfflineDynamicAchievement(
            reactants = listOf(walk1.element, star.element),
            resultElement = km.element,
            chamber = ForgeChamber.MOVEMENT,
            condition = ForgeCondition.HIGH_PRESSURE,
            comboKey = "walking__star__high_pressure__movement",
            universeSeed = 4242L,
            existingTitles = emptySet()
        )
        assertTrue(dyn != null && dyn.relicName.isNotBlank())

        val rank = BureauDossierEvaluator.evaluateClearanceRank(
            elements = elements,
            recipes = recipes,
            achievements = baseAch,
            dynamicAchievements = listOfNotNull(dyn),
            kardashev = eval
        )
        assertTrue(rank.level >= 2)
        assertEquals(ExperimenterClass.RELATIVISTIC_KINEMATICIST, rank.experimenterClass)

        val unlockedEggs = baseAch.filter { it.isEasterEgg && it.unlocked }.map { it.id }.toSet()
        assertTrue(unlockedEggs.contains("egg_marathon_km"))
        assertTrue(CrucibleVisualAura.GOLDEN_CASCADE.isUnlocked(rank.level, unlockedEggs))

        val entries = BureauDossierEvaluator.evaluateDossierEntries(rank, baseAch, 4242L)
        assertTrue(entries.first { it.id == "memo_01" }.declassified)
        assertTrue(entries.first { it.id == "memo_04" }.declassified)
        assertFalse(entries.first { it.id == "memo_05" }.declassified)

        val indexed = CodexOrganizer.indexChronologically(elements, newestFirst = false)
        val timelineAsc = BureauDossierEvaluator.buildInterleavedTimeline(indexed, eval, newestFirst = false)
        val timelineDesc = BureauDossierEvaluator.buildInterleavedTimeline(indexed, eval, newestFirst = true)

        assertTrue(timelineAsc.any { it is TimelineNode.DiscoveryNode })
        assertTrue(timelineAsc.any { it is TimelineNode.HistoricalMarkNode })
        assertEquals(timelineAsc.size, timelineDesc.size)
        assertEquals(timelineAsc.first().key, timelineDesc.last().key)
    }

    @Test
    fun cosmicProgression_gatesPlanetaryCivWithDualCountAndRarityQuotas() {
        fun el(
            slug: String,
            name: String,
            scale: ScaleTier,
            rarity: RarityTier = RarityTier.UNCOMMON,
            tags: List<String> = emptyList()
        ) = EnrichedElement(
            DiscoveredElement(slug = slug, name = name, scaleTier = scale.id, tags = tags),
            null,
            rarity
        )

        // Common-only spam (even 5 items) stays locked in Epoch I because Rarity Gate requires 1+ Uncommon+
        val commonSpam = (1..5).map { idx ->
            el("common_$idx", "Common $idx", ScaleTier.ATOM, rarity = RarityTier.COMMON)
        }
        val commonSnap = CosmicProgressionEvaluator.evaluate(commonSpam, emptyList())
        assertEquals(CosmicEpoch.PRIMORDIAL_MATTER, commonSnap.currentEpoch)
        assertEquals(2, commonSnap.maxSlots)
        assertEquals(0, commonSnap.uncommonPlusCount)

        // Epoch II: 4+ items AND 1+ Uncommon+ unlocks 3 Slots & Planets
        val epoch2Items = listOf(
            el("hydrogen", "Hydrogen", ScaleTier.ATOM, RarityTier.COMMON),
            el("oxygen", "Oxygen", ScaleTier.ATOM, RarityTier.COMMON),
            el("carbon", "Carbon", ScaleTier.ATOM, RarityTier.UNCOMMON),
            el("star", "Star", ScaleTier.COSMIC, RarityTier.UNCOMMON),
            el("dark_matter", "Dark Matter", ScaleTier.COSMIC, RarityTier.UNCOMMON),
            el("plasma", "Plasma", ScaleTier.MATERIAL, RarityTier.COMMON)
        )
        val snap2 = CosmicProgressionEvaluator.evaluate(epoch2Items, emptyList())
        assertEquals(CosmicEpoch.PLANETARY_ACCRETION, snap2.currentEpoch)
        assertEquals(3, snap2.maxSlots)
        assertTrue(ForgeChamber.COSMOS in snap2.currentEpoch.unlockedChambers)
        assertFalse(snap2.planetaryCivReady)
        assertTrue(EvolutionMetrics.evaluateEvolution(epoch2Items, emptyList()).aggregateKardashev < 1.00f)

        // Epoch III: Adding Earth (Planet) + 8+ items + 2+ Uncommon+ unlocks 4 Slots & Life/Movement
        val epoch3Items = epoch2Items + listOf(
            el("earth", "Earth", ScaleTier.PLANET, RarityTier.UNCOMMON),
            el("water", "Water", ScaleTier.MOLECULE, RarityTier.COMMON),
            el("nitrogen", "Nitrogen", ScaleTier.ATOM, RarityTier.COMMON)
        )
        val snap3 = CosmicProgressionEvaluator.evaluate(epoch3Items, emptyList())
        assertEquals(CosmicEpoch.BIOSPHERE_EVOLUTION, snap3.currentEpoch)
        assertEquals(4, snap3.maxSlots)
        assertTrue(ForgeChamber.LIFE_BIO in snap3.currentEpoch.unlockedChambers)
        assertTrue(ForgeChamber.MOVEMENT in snap3.currentEpoch.unlockedChambers)
        assertFalse(ForgeChamber.CIVILIZATION in snap3.currentEpoch.unlockedChambers)

        // Epoch III with Plants + Animals + 12+ Uncommon items STILL waits for 1+ Rare+ discovery
        val epoch4BlockedByRarity = epoch3Items + listOf(
            el("proto_cell", "Proto-Cell", ScaleTier.LIFE_TECH, RarityTier.UNCOMMON),
            el("plants", "Plants", ScaleTier.LIFE_TECH, RarityTier.UNCOMMON, listOf("plant")),
            el("fish", "Fish", ScaleTier.LIFE_TECH, RarityTier.UNCOMMON, listOf("animal")),
            el("lizard", "Lizard", ScaleTier.LIFE_TECH, RarityTier.UNCOMMON, listOf("animal"))
        )
        val snap4Blocked = CosmicProgressionEvaluator.evaluate(epoch4BlockedByRarity, emptyList())
        assertEquals(CosmicEpoch.BIOSPHERE_EVOLUTION, snap4Blocked.currentEpoch)

        // Epoch IV: Upgrading Lizard to Rare satisfies 4+ Uncommon+ & 1+ Rare+ -> unlocks 5 Slots & Mind
        val epoch4Items = epoch3Items + listOf(
            el("proto_cell", "Proto-Cell", ScaleTier.LIFE_TECH, RarityTier.UNCOMMON),
            el("plants", "Plants", ScaleTier.LIFE_TECH, RarityTier.UNCOMMON, listOf("plant")),
            el("fish", "Fish", ScaleTier.LIFE_TECH, RarityTier.UNCOMMON, listOf("animal")),
            el("lizard", "Lizard", ScaleTier.LIFE_TECH, RarityTier.RARE, listOf("animal"))
        )
        val snap4 = CosmicProgressionEvaluator.evaluate(epoch4Items, emptyList())
        assertEquals(CosmicEpoch.BEINGS_ARCHITECTURE, snap4.currentEpoch)
        assertEquals(5, snap4.maxSlots)
        assertTrue(ForgeChamber.CONSCIOUSNESS in snap4.currentEpoch.unlockedChambers)
        assertFalse(snap4.planetaryCivReady)
        assertTrue(EvolutionMetrics.evaluateEvolution(epoch4Items, emptyList()).aggregateKardashev < 1.00f)

        // Epoch IV with all 6 pillars + 16+ items but only 1 Rare stays in Epoch IV until 2 Rare+ or 1 Mythic+
        val epoch5BlockedByRarity = epoch4Items + listOf(
            el("stone", "Stone", ScaleTier.MATERIAL, RarityTier.COMMON),
            el("human", "Human", ScaleTier.LIFE_TECH, RarityTier.UNCOMMON, listOf("human")),
            el("farming", "Farming", ScaleTier.LIFE_TECH, RarityTier.UNCOMMON, listOf("farming")),
            el("architecture", "Architecture", ScaleTier.MATERIAL, RarityTier.UNCOMMON, listOf("architecture"))
        )
        val snap5Blocked = CosmicProgressionEvaluator.evaluate(epoch5BlockedByRarity, emptyList())
        assertEquals(CosmicEpoch.BEINGS_ARCHITECTURE, snap5Blocked.currentEpoch)

        // Epoch V: Second Rare+ (Architecture Rare) opens Planetary Civilization (>= 1.00 Kardashev)
        val epoch5Items = epoch4Items + listOf(
            el("stone", "Stone", ScaleTier.MATERIAL, RarityTier.COMMON),
            el("human", "Human", ScaleTier.LIFE_TECH, RarityTier.UNCOMMON, listOf("human")),
            el("farming", "Farming", ScaleTier.LIFE_TECH, RarityTier.UNCOMMON, listOf("farming")),
            el("architecture", "Architecture", ScaleTier.MATERIAL, RarityTier.RARE, listOf("architecture"))
        )
        val snap5 = CosmicProgressionEvaluator.evaluate(epoch5Items, emptyList())
        assertEquals(CosmicEpoch.PLANETARY_CIVILIZATION, snap5.currentEpoch)
        assertTrue(snap5.planetaryCivReady)
        assertTrue(ForgeChamber.CIVILIZATION in snap5.currentEpoch.unlockedChambers)
        val unlockedKardashev = EvolutionMetrics.evaluateEvolution(epoch5Items, emptyList())
        assertTrue(unlockedKardashev.aggregateKardashev >= 1.00f)

        val brief = com.example.model.NovaContextCondenser.buildDeterministicBrief(
            priorBrief = "",
            turns = listOf(com.example.model.NovaTurnRecord("How do I get Rare?", "Try High Pressure or Chaos.")),
            sqlTelemetryDigest = "SQL Ledger(17 items, 22 reactant uses) | TopUsed: Proton(8x)",
            progression = snap5
        )
        assertTrue(brief.contains("Proton(8x)"))
        assertTrue(brief.contains("Epoch V"))
    }

    @Test
    fun offlineReactions_supportChonFourSlotsAndEvolutionaryChain() {
        assertEquals(CombineMode.FOUR, CombineMode.forSlotCount(4))
        assertEquals(CombineMode.FIVE, CombineMode.forSlotCount(5))

        val chonComboKey = ForgeIds.buildComboKey(
            slugs = listOf("carbon", "hydrogen", "nitrogen", "oxygen"),
            condition = ForgeCondition.AMBIENT,
            chamber = ForgeChamber.LIFE_BIO
        )
        assertTrue(chonComboKey.matches(Regex("^[a-zA-Z0-9_\\-]+$")))

        val chonHuman = OfflineReactionEngine.synthesizeOffline(
            reactants = listOf(
                DiscoveredElement(slug = "carbon", name = "Carbon", scaleTier = ScaleTier.ATOM.id),
                DiscoveredElement(slug = "hydrogen", name = "Hydrogen", scaleTier = ScaleTier.ATOM.id),
                DiscoveredElement(slug = "nitrogen", name = "Nitrogen", scaleTier = ScaleTier.ATOM.id),
                DiscoveredElement(slug = "oxygen", name = "Oxygen", scaleTier = ScaleTier.ATOM.id)
            ),
            condition = ForgeCondition.AMBIENT,
            chamber = ForgeChamber.LIFE_BIO
        )
        assertEquals("Human", chonHuman.primary.name)

        val proto = OfflineReactionEngine.synthesizeOffline(
            reactants = listOf(
                DiscoveredElement(slug = "carbon", name = "Carbon", scaleTier = ScaleTier.ATOM.id),
                DiscoveredElement(slug = "water", name = "Water", scaleTier = ScaleTier.MOLECULE.id)
            ),
            condition = ForgeCondition.AMBIENT,
            chamber = ForgeChamber.LIFE_BIO
        )
        assertEquals("Proto-Cell", proto.primary.name)

        val fish = OfflineReactionEngine.synthesizeOffline(
            reactants = listOf(
                DiscoveredElement(slug = "proto_cell", name = "Proto-Cell", scaleTier = ScaleTier.LIFE_TECH.id),
                DiscoveredElement(slug = "water", name = "Water", scaleTier = ScaleTier.MOLECULE.id)
            ),
            condition = ForgeCondition.AMBIENT,
            chamber = ForgeChamber.LIFE_BIO
        )
        assertEquals("Fish", fish.primary.name)

        val lizard = OfflineReactionEngine.synthesizeOffline(
            reactants = listOf(
                DiscoveredElement(slug = "fish", name = "Fish", scaleTier = ScaleTier.LIFE_TECH.id),
                DiscoveredElement(slug = "earth", name = "Earth", scaleTier = ScaleTier.PLANET.id)
            ),
            condition = ForgeCondition.AMBIENT,
            chamber = ForgeChamber.LIFE_BIO
        )
        assertEquals("Lizard", lizard.primary.name)

        val farming = OfflineReactionEngine.synthesizeOffline(
            reactants = listOf(
                DiscoveredElement(slug = "human", name = "Human", scaleTier = ScaleTier.LIFE_TECH.id),
                DiscoveredElement(slug = "plants", name = "Plants", scaleTier = ScaleTier.LIFE_TECH.id)
            ),
            condition = ForgeCondition.AMBIENT,
            chamber = ForgeChamber.LIFE_BIO
        )
        assertEquals("Farming", farming.primary.name)

        val arch = OfflineReactionEngine.synthesizeOffline(
            reactants = listOf(
                DiscoveredElement(slug = "human", name = "Human", scaleTier = ScaleTier.LIFE_TECH.id),
                DiscoveredElement(slug = "stone", name = "Stone", scaleTier = ScaleTier.MATERIAL.id)
            ),
            condition = ForgeCondition.AMBIENT,
            chamber = ForgeChamber.MATTER
        )
        assertEquals("Architecture", arch.primary.name)
    }

    @Test
    fun mathAuditsAndWildTerritoryTelemetry_enforceExactCountsTypeIIIScalingAndEpochGates() {
        fun el(
            slug: String,
            name: String,
            scale: ScaleTier,
            rarity: RarityTier = RarityTier.UNCOMMON,
            tags: List<String> = emptyList(),
            tsSeconds: Long = 10L
        ) = EnrichedElement(
            DiscoveredElement(
                slug = slug,
                name = name,
                scaleTier = scale.id,
                tags = tags,
                discoveredAt = Timestamp(tsSeconds, 0)
            ),
            GlobalElementStat(slug = slug, name = name, discoveryCount = 1L, firstDiscovererUid = "u1"),
            rarity
        )

        // Bug #1: 3 non-starters even with 10 recipes must report exact nonStarterCount == 3
        val threeItems = listOf(
            el("earth", "Earth", ScaleTier.PLANET, RarityTier.UNCOMMON, tsSeconds = 10L),
            el("plants", "Plants", ScaleTier.LIFE_TECH, RarityTier.UNCOMMON, listOf("plant"), tsSeconds = 20L),
            el("fish", "Fish", ScaleTier.LIFE_TECH, RarityTier.UNCOMMON, listOf("animal"), tsSeconds = 30L)
        )
        val manyRecipes = (1..10).map { CraftRecipe(comboKey = "r_$it") }
        val snapLow = CosmicProgressionEvaluator.evaluate(threeItems, manyRecipes)
        assertEquals(3, snapLow.nonStarterCount)
        assertEquals(CosmicEpoch.PRIMORDIAL_MATTER, snapLow.currentEpoch)

        // Wild Territory stays subtle in Epoch I/II and activates Bureau badge only in Epoch IV+
        val wildLow = EvolutionMetrics.evaluateWildTerritory(snapLow, paradoxCount = 0, uniqueCount = 0, clearanceLevel = 2)
        assertFalse(wildLow.isWildTerritory)
        assertFalse(wildLow.showBureauBadge)
        assertTrue(wildLow.improbabilityRatio.startsWith("2^"))

        // Bug #2: High latestKardashev COSMIC item must NOT unlock Type I mark on timeline if planetaryCivReady == false
        val preCivWithCosmic = threeItems + el("dyson_ring", "Dyson Ring", ScaleTier.COSMIC, RarityTier.UNIQUE, tsSeconds = 40L)
        val preCivEval = EvolutionMetrics.evaluateEvolution(preCivWithCosmic, manyRecipes)
        assertFalse(preCivEval.planetaryCivReady)
        assertTrue(preCivEval.aggregateKardashev < 1.00f)
        val preCivTimeline = BureauDossierEvaluator.buildInterleavedTimeline(
            CodexOrganizer.indexChronologically(preCivWithCosmic, newestFirst = false),
            preCivEval,
            newestFirst = false
        )
        val type1NodePreCiv = preCivTimeline
            .filterIsInstance<TimelineNode.HistoricalMarkNode>()
            .first { it.mark.id == "type1" }
        assertFalse(type1NodePreCiv.reachedByAggregate)
        assertTrue(preCivTimeline.last().key == "mark_type3")

        // Bug #3: Calibrated two-term Kardashev curve (Epoch V starts >= 1.00, ~1,000 items -> ~2.00, 4,000 items -> 3.00)
        val fullCivLibrary = listOf(
            el("earth", "Earth", ScaleTier.PLANET, RarityTier.UNCOMMON, tsSeconds = 10L),
            el("plants", "Plants", ScaleTier.LIFE_TECH, RarityTier.UNCOMMON, listOf("plant"), tsSeconds = 20L),
            el("lizard", "Lizard", ScaleTier.LIFE_TECH, RarityTier.RARE, listOf("animal"), tsSeconds = 30L),
            el("human", "Human", ScaleTier.LIFE_TECH, RarityTier.UNCOMMON, listOf("human"), tsSeconds = 40L),
            el("farming", "Farming", ScaleTier.LIFE_TECH, RarityTier.UNCOMMON, listOf("farming"), tsSeconds = 50L),
            el("architecture", "Architecture", ScaleTier.MATERIAL, RarityTier.RARE, listOf("architecture"), tsSeconds = 60L)
        ) + (1..12).map { idx ->
            el(
                slug = "cosmic_relic_$idx",
                name = "Cosmic Relic $idx",
                scale = ScaleTier.COSMIC,
                rarity = RarityTier.UNIQUE,
                tags = listOf("upgrade", "relic"),
                tsSeconds = 100L + idx
            )
        }
        val civSnap = CosmicProgressionEvaluator.evaluate(fullCivLibrary, manyRecipes)
        assertTrue(civSnap.planetaryCivReady)
        assertEquals(CosmicEpoch.PLANETARY_CIVILIZATION, civSnap.currentEpoch)

        val civEval = EvolutionMetrics.evaluateEvolution(fullCivLibrary, manyRecipes, progression = civSnap)
        assertTrue("Expected >= 1.00 Type I at Epoch V, got ${civEval.aggregateKardashev}", civEval.aggregateKardashev >= 1.00f)

        val stellarLibrary = fullCivLibrary + (13..994).map { idx ->
            el(
                slug = "stellar_node_$idx",
                name = "Stellar Node $idx",
                scale = ScaleTier.COSMIC,
                rarity = RarityTier.RARE,
                tags = listOf("stellar"),
                tsSeconds = 100L + idx
            )
        }
        val stellarEval = EvolutionMetrics.evaluateEvolution(stellarLibrary, manyRecipes, progression = civSnap)
        assertTrue(
            "Expected ~Type II (~1.90..2.20) near 1,000 items, got ${stellarEval.aggregateKardashev}",
            stellarEval.aggregateKardashev in 1.90f..2.20f
        )

        val galacticLibrary = stellarLibrary + (995..3994).map { idx ->
            el(
                slug = "galactic_node_$idx",
                name = "Galactic Node $idx",
                scale = ScaleTier.COSMIC,
                rarity = RarityTier.RARE,
                tags = listOf("galactic"),
                tsSeconds = 1000L + idx
            )
        }
        val galacticEval = EvolutionMetrics.evaluateEvolution(galacticLibrary, manyRecipes, progression = civSnap)
        assertEquals(3.00f, galacticEval.aggregateKardashev, 0.01f)

        val wildCiv = EvolutionMetrics.evaluateWildTerritory(civSnap, paradoxCount = 3, uniqueCount = 2, clearanceLevel = 5)
        assertTrue(wildCiv.isWildTerritory)
        assertTrue(wildCiv.showBureauBadge)
        assertTrue(wildCiv.bureauBadgeText.contains("TYPE I+"))
    }

    @Test
    fun localSandboxRepository_enforcesGoldRealWorldLockAndPurpleMythicalCoining() = kotlinx.coroutines.test.runTest {
        val repo = com.example.data.LocalSandboxForgeRepository()
        repo.ensureUserUniverse("u_mom", "Mom").getOrThrow()

        val stateOfFloridaDraft = com.example.model.SynthesisDraft(
            primary = com.example.model.SynthesizedItemDraft(
                slug = "state_of_florida",
                name = "State of Florida",
                symbolOrFormula = "FL-42",
                emoji = "🐊",
                scaleTier = ScaleTier.CIVILIZATION,
                lore = "Mostly harmless peninsula of oranges and improbable headlines.",
                tags = listOf("paradox", "geography"),
                isRealWorldConcept = true
            ),
            byproducts = emptyList(),
            chainSteps = listOf("Ocean + Heat -> Humid Coast", "Humid Coast + Improbability -> State of Florida"),
            reactionDirection = ReactionDirection.EMERGE,
            reactionExplanation = "Improbable thermodynamics crystallized into a peninsula."
        )
        val universe0 = repo.observeUserUniverse("u_mom").first()!!
        val elements0 = repo.observeElements("u_mom").first()
        val realWorldOutcome = repo.recordSynthesis(
            userId = "u_mom",
            universe = universe0,
            existingElementSlugs = elements0.map { it.slug }.toSet(),
            comboKey = "water__heat__ambient",
            condition = ForgeCondition.AMBIENT,
            reactants = elements0.take(2),
            draft = stateOfFloridaDraft,
            isMutationUpdate = false,
            chamber = ForgeChamber.CIVILIZATION,
            room = com.example.model.ForgeRoom.CIVILIZATION,
            activeWorld = ForgeWorlds.DEFAULT_WORLD,
            activeEpoch = 5
        ).getOrThrow()

        assertEquals(RarityTier.UNIQUE, realWorldOutcome.primary.rarity)
        assertTrue(realWorldOutcome.primary.isGoldFirstDiscovery)
        assertFalse(realWorldOutcome.primary.canBeCoined)
        assertEquals("First Discovered by Mom", realWorldOutcome.primary.firstDiscovererLabel)
        assertTrue(realWorldOutcome.globalRecipeStat != null)
        assertTrue(repo.renameElement("u_mom", universe0, realWorldOutcome.primary.element, "Mom's Florida").isFailure)

        val bipedalFishDraft = com.example.model.SynthesisDraft(
            primary = com.example.model.SynthesizedItemDraft(
                slug = "bipedal_fish",
                name = "Bipedal Fish",
                symbolOrFormula = "🐟👟",
                emoji = "🐟",
                scaleTier = ScaleTier.LIFE_TECH,
                lore = "A fish sporting a straight spine and sneakers, still commuting by gill.",
                tags = listOf("limb", "humor", "sentient"),
                isRealWorldConcept = false
            ),
            byproducts = emptyList(),
            chainSteps = emptyList(),
            reactionDirection = ReactionDirection.EMERGE,
            reactionExplanation = "Footwear met aquatic ambition."
        )
        val elements1 = repo.observeElements("u_mom").first()
        val mythicalOutcome = repo.recordSynthesis(
            userId = "u_mom",
            universe = repo.observeUserUniverse("u_mom").first()!!,
            existingElementSlugs = elements1.map { it.slug }.toSet(),
            comboKey = "feet__fish__shoes__ambient",
            condition = ForgeCondition.AMBIENT,
            reactants = elements1.take(2),
            draft = bipedalFishDraft,
            isMutationUpdate = false,
            chamber = ForgeChamber.LIFE_BIO,
            room = com.example.model.ForgeRoom.MAIN,
            activeWorld = ForgeWorlds.DEFAULT_WORLD,
            activeEpoch = 5
        ).getOrThrow()

        assertTrue(mythicalOutcome.primary.isPurpleMythical)
        assertTrue(mythicalOutcome.primary.canBeCoined)

        val universe1 = repo.observeUserUniverse("u_mom").first()!!
        val coined = repo.renameElement(
            userId = "u_mom",
            universe = universe1,
            element = mythicalOutcome.primary.element,
            newName = "Gill-Walker 3000"
        ).getOrThrow()

        assertEquals("Gill-Walker 3000", coined.element.name)
        assertTrue(coined.element.coinedByPlayer)
        assertTrue(coined.element.tags.contains("coined"))
        assertEquals("Gill-Walker 3000", coined.globalStat?.name)

        val universe2 = repo.observeUserUniverse("u_mom").first()!!
        assertEquals(1L, universe2.coinedCount)
        assertTrue(universe2.recentElementNames.contains("Gill-Walker 3000"))
    }

    @Test
    fun fourRoomsSolarOrbitsImprobabilityAndLimbRecipes_behaveConsistently() {
        fun el(
            slug: String,
            name: String,
            scale: ScaleTier,
            rarity: RarityTier = RarityTier.UNCOMMON,
            tags: List<String> = emptyList()
        ) = EnrichedElement(
            DiscoveredElement(slug = slug, name = name, scaleTier = scale.id, tags = tags),
            GlobalElementStat(slug = slug, name = name, discoveryCount = 10L),
            rarity
        )

        val items = listOf(
            el("sol_star", "Sun", ScaleTier.COSMIC, tags = listOf("star")),
            el("lava_world", "Lava World", ScaleTier.PLANET, tags = listOf("volcanic")),
            el("earth", "Earth", ScaleTier.PLANET, tags = listOf("habitable")),
            el("ice_giant", "Ice Giant", ScaleTier.PLANET, tags = listOf("cryo")),
            el("bipedal_fish", "Bipedal Fish", ScaleTier.LIFE_TECH, tags = listOf("sentient", "bipedal"))
        )
        val snap = CosmicProgressionEvaluator.evaluate(items, emptyList())
        assertTrue(snap.solarSystemUnlocked)
        assertTrue(snap.civilizationUnlocked)
        assertTrue(snap.conceptsUnlocked)
        assertTrue(snap.shouldAutoGrantCavemanGrunts)
        assertEquals("Bipedal Fish", snap.foundingSentientBeing?.name)
        assertTrue(snap.solarSystemState.biosphereIgnited)
        assertEquals(1, snap.solarSystemState.innerPlanets.size)
        assertEquals(1, snap.solarSystemState.goldilocksPlanets.size)
        assertEquals(1, snap.solarSystemState.outerPlanets.size)

        val improbTwo = EvolutionMetrics.evaluateImprobability(
            elements = items,
            progression = snap,
            dockedReactants = items.take(2).map { it.element },
            condition = ForgeCondition.AMBIENT,
            chamber = ForgeChamber.MATTER,
            room = com.example.model.ForgeRoom.MAIN,
            paradoxCount = 0,
            uniqueCount = 0,
            coinedCount = 0
        )
        val improbChaosCross = EvolutionMetrics.evaluateImprobability(
            elements = items,
            progression = snap,
            dockedReactants = items.take(4).map { it.element },
            condition = ForgeCondition.QUANTUM_CHAOS,
            chamber = ForgeChamber.PARADOX,
            room = com.example.model.ForgeRoom.CONCEPTS,
            paradoxCount = 3,
            uniqueCount = 1,
            coinedCount = 1,
            spikePercent = 12f
        )
        assertTrue(improbChaosCross.totalPercent > improbTwo.totalPercent)
        assertTrue(improbChaosCross.ratioLabel.startsWith("2^"))

        val waving = OfflineReactionEngine.synthesizeOffline(
            reactants = listOf(
                DiscoveredElement(slug = "hands", name = "Hands", scaleTier = ScaleTier.LIFE_TECH.id),
                DiscoveredElement(slug = "human", name = "Human", scaleTier = ScaleTier.LIFE_TECH.id)
            ),
            condition = ForgeCondition.AMBIENT
        )
        assertEquals("Waving", waving.primary.name)
        assertTrue(waving.primary.isRealWorldConcept)

        val yelling = OfflineReactionEngine.synthesizeOffline(
            reactants = listOf(
                DiscoveredElement(slug = "caveman_grunts", name = "Caveman Grunts", scaleTier = ScaleTier.CONSCIOUSNESS.id),
                DiscoveredElement(slug = "mouth", name = "Mouth", scaleTier = ScaleTier.LIFE_TECH.id)
            ),
            condition = ForgeCondition.AMBIENT
        )
        assertEquals("Yelling", yelling.primary.name)

        val bipedal = OfflineReactionEngine.synthesizeOffline(
            reactants = listOf(
                DiscoveredElement(slug = "fish", name = "Fish", scaleTier = ScaleTier.LIFE_TECH.id),
                DiscoveredElement(slug = "feet", name = "Feet", scaleTier = ScaleTier.LIFE_TECH.id),
                DiscoveredElement(slug = "shoes", name = "Shoes", scaleTier = ScaleTier.MATERIAL.id)
            ),
            condition = ForgeCondition.AMBIENT
        )
        assertEquals("Bipedal Fish", bipedal.primary.name)
        assertFalse(bipedal.primary.isRealWorldConcept)

        val cake = OfflineReactionEngine.synthesizeOffline(
            reactants = listOf(
                DiscoveredElement(slug = "flour", name = "Flour", scaleTier = ScaleTier.MATERIAL.id),
                DiscoveredElement(slug = "eggs", name = "Eggs", scaleTier = ScaleTier.LIFE_TECH.id),
                DiscoveredElement(slug = "sugar", name = "Sugar", scaleTier = ScaleTier.MOLECULE.id),
                DiscoveredElement(slug = "water", name = "Water", scaleTier = ScaleTier.MOLECULE.id),
                DiscoveredElement(slug = "oven", name = "Oven", scaleTier = ScaleTier.CIVILIZATION.id)
            ),
            condition = ForgeCondition.STELLAR_HEAT
        )
        assertEquals("Cake", cake.primary.name)
        assertTrue(cake.primary.isRealWorldConcept)
    }

    @Test
    fun interlockingCatalystsShieldsCradleRelicsAndIncidents_operateCoherently() {
        fun el(
            slug: String,
            name: String,
            scale: ScaleTier,
            rarity: RarityTier = RarityTier.UNCOMMON,
            tags: List<String> = emptyList()
        ) = EnrichedElement(
            DiscoveredElement(slug = slug, name = name, scaleTier = scale.id, tags = tags),
            GlobalElementStat(slug = slug, name = name, discoveryCount = 5L),
            rarity
        )

        // 1. RoomCatalyst legacy parity & comboKey regex compliance
        val legacyKey = ForgeIds.buildComboKey(
            slugs = listOf("atoms", "energy"),
            condition = ForgeCondition.STELLAR_HEAT,
            chamber = ForgeChamber.MATTER,
            room = com.example.model.ForgeRoom.MAIN,
            catalyst = com.example.model.RoomCatalyst.MAIN_HEAT
        )
        val rawLegacyKey = ForgeIds.buildComboKey(
            slugs = listOf("atoms", "energy"),
            condition = ForgeCondition.STELLAR_HEAT,
            chamber = ForgeChamber.MATTER
        )
        assertEquals(rawLegacyKey, legacyKey)

        com.example.model.RoomCatalyst.entries.forEach { cat ->
            val key = ForgeIds.buildComboKey(
                slugs = listOf("human", "iron"),
                condition = cat.legacyCondition,
                chamber = cat.room.defaultChamber,
                room = cat.room,
                catalyst = cat
            )
            assertTrue("Key $key must match Firestore ID regex", key.matches(Regex("^[a-zA-Z0-9_\\-]+$")))
        }

        // 2. SolarSystemEvaluator shieldedBiosphere & commissioned slug exclusion
        val sun = el("sun", "Sun", ScaleTier.COSMIC, tags = listOf("star"))
        val earth = el("earth", "Earth", ScaleTier.PLANET, tags = listOf("habitable"))
        val moon = el("moon", "Moon", ScaleTier.PLANET, tags = listOf("moon", "satellite"))
        val solarShielded = com.example.model.SolarSystemEvaluator.evaluate(listOf(sun, earth, moon))
        assertTrue(solarShielded.biosphereIgnited)
        assertTrue(solarShielded.shieldedBiosphere)
        assertTrue(solarShielded.canCommissionSystem)

        val solarArchived = com.example.model.SolarSystemEvaluator.evaluate(
            elements = listOf(sun, earth, moon),
            excludedSlugs = setOf("sun", "earth")
        )
        assertTrue(solarArchived.stars.isEmpty())
        assertEquals(1, solarArchived.planets.size)

        // 3. CivilizationCradleEvaluator & premature governance -> Anarchy
        val human = el("human", "Human", ScaleTier.LIFE_TECH, tags = listOf("sentient", "human"))
        val baseProg = CosmicProgressionEvaluator.evaluate(listOf(sun, earth, human), emptyList())
        val emptyCradle = com.example.model.CivilizationCradleEvaluator.evaluate(listOf(sun, earth, human), baseProg)
        assertFalse(emptyCradle.readyForGovernance)
        assertTrue(
            com.example.model.CivilizationCradleEvaluator.isPrematureGovernanceAttempt(
                reactants = listOf(human.element),
                catalyst = com.example.model.RoomCatalyst.CIV_BUREAUCRATIC_AUDIT,
                cradle = emptyCradle
            )
        )
        val anarchyDraft = OfflineReactionEngine.synthesizeOffline(
            reactants = listOf(human.element, DiscoveredElement(slug = "stone", name = "Stone", scaleTier = ScaleTier.MATERIAL.id)),
            condition = ForgeCondition.CRYO,
            chamber = ForgeChamber.CIVILIZATION,
            room = com.example.model.ForgeRoom.CIVILIZATION,
            catalyst = com.example.model.RoomCatalyst.CIV_BUREAUCRATIC_AUDIT,
            cradleState = emptyCradle
        )
        assertEquals("Anarchy", anarchyDraft.primary.name)

        // 4. PhilosophicalRelicEvaluator classification
        val axiomRelic = el(
            "axiom_entropy",
            "Axiom of Entropy",
            ScaleTier.CONSCIOUSNESS,
            tags = listOf("philosophical_relic", "concept")
        )
        assertTrue(com.example.model.PhilosophicalRelicEvaluator.isAbstractConcept(axiomRelic.element))
        assertTrue(com.example.model.PhilosophicalRelicEvaluator.isPhilosophicalRelic(axiomRelic.element))

        // 5. BureauIncidentMonitor INC-104 trigger & resolution
        val secondStar = el("red_dwarf", "Red Dwarf", ScaleTier.COSMIC, tags = listOf("star"))
        val twoStarSolar = com.example.model.SolarSystemEvaluator.evaluate(listOf(sun, secondStar, earth))
        val (triggeredItems, persistedStates) = com.example.model.BureauIncidentMonitor.evaluate(
            context = com.example.model.BureauIncidentMonitor.EvaluationContext(
                elements = listOf(sun, secondStar, earth, human),
                solarState = twoStarSolar,
                cradle = emptyCradle,
                lastReactants = listOf(sun.element, secondStar.element),
                lastCatalyst = com.example.model.RoomCatalyst.SOLAR_FLARE,
                lastOutcome = null,
                commissionedSystems = emptyList()
            ),
            previousStates = emptyMap()
        )
        val inc104Active = triggeredItems.first { it.spec.code == "INC-104" }
        assertTrue(inc104Active.isActive)
        assertFalse(inc104Active.isResolved)

        val dummySystem = com.example.model.CommissionedStarSystem(
            id = "sys_1",
            name = "Sol Chart",
            starName = "Sun",
            starEmoji = "☀️",
            goldilocksPlanetName = "Earth",
            goldilocksPlanetEmoji = "🌍",
            planetCount = 1,
            shieldedBiosphere = false,
            dominantSpecies = "Human",
            notableIncident = "Binary Orbit Double-Booking",
            archivedSlugs = listOf("sun", "red_dwarf", "earth")
        )
        val clearedSolar = com.example.model.SolarSystemEvaluator.evaluate(
            elements = listOf(sun, secondStar, earth),
            excludedSlugs = dummySystem.archivedSlugs.toSet()
        )
        val (resolvedItems, _) = com.example.model.BureauIncidentMonitor.evaluate(
            context = com.example.model.BureauIncidentMonitor.EvaluationContext(
                elements = listOf(sun, secondStar, earth, human),
                solarState = clearedSolar,
                cradle = emptyCradle,
                lastReactants = emptyList(),
                lastCatalyst = com.example.model.RoomCatalyst.SOLAR_ORBITAL_RESONANCE,
                lastOutcome = null,
                commissionedSystems = listOf(dummySystem)
            ),
            previousStates = persistedStates.associateBy { it.code }
        )
        val inc104Resolved = resolvedItems.first { it.spec.code == "INC-104" }
        assertFalse(inc104Resolved.isActive)
        assertTrue(inc104Resolved.isResolved)
    }
}
