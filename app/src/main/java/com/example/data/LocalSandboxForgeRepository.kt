package com.example.data

import com.example.model.CornerAnchor
import com.example.model.CosmicProgressionEvaluator
import com.example.model.CraftRecipe
import com.example.model.DiscoveredElement
import com.example.model.EnrichedElement
import com.example.model.ForgeChamber
import com.example.model.ForgeCondition
import com.example.model.ForgeIds
import com.example.model.ForgeRoom
import com.example.model.ForgeWorlds
import com.example.model.GlobalElementStat
import com.example.model.GlobalRecipeStat
import com.example.model.RarityTier
import com.example.model.ReactionChoreographyEvaluator
import com.example.model.ReactionDirection
import com.example.model.ReactionOutcome
import com.example.model.RoomCatalyst
import com.example.model.ScaleTier
import com.example.model.SynthesisDraft
import com.example.model.ThematicLens
import com.example.model.UserUniverse
import com.example.model.WorldProfile
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * In-memory offline/local sandbox repository allowing full testing without Google Sign-In
 * and supporting offline synthesis when there is no internet connection.
 */
class LocalSandboxForgeRepository : ForgeDataSource {

    private val sandboxUniverse = MutableStateFlow<UserUniverse?>(null)
    private val sandboxElements = MutableStateFlow<List<DiscoveredElement>>(emptyList())
    private val sandboxRecipes = MutableStateFlow<List<CraftRecipe>>(emptyList())
    private val sandboxGlobalStats = MutableStateFlow<Map<String, GlobalElementStat>>(emptyMap())
    private val sandboxGlobalRecipes = MutableStateFlow<Map<String, GlobalRecipeStat>>(emptyMap())

    override fun observeUserUniverse(userId: String): Flow<UserUniverse?> = sandboxUniverse.asStateFlow()

    override fun observeElements(userId: String): Flow<List<DiscoveredElement>> = sandboxElements.asStateFlow()

    override fun observeRecipes(userId: String): Flow<List<CraftRecipe>> = sandboxRecipes.asStateFlow()

    override suspend fun ensureUserUniverse(userId: String, displayName: String): Result<Unit> {
        if (sandboxUniverse.value == null) {
            val baseCorners = CornerAnchor.entries.map { it.toDiscoveredElement().copy(discoveredAt = Timestamp.now()) }
            val particles = listOf(
                DiscoveredElement(
                    slug = "proton",
                    name = "Proton",
                    symbolOrFormula = "p⁺",
                    emoji = "🔴",
                    scaleTier = ScaleTier.SUBATOMIC.id,
                    lore = "Positively charged baryon defining atomic number.",
                    tags = listOf("nuclear", "charge"),
                    recipeFormula = "Big Bang Singularity",
                    reactionDirection = ReactionDirection.ORIGIN.id,
                    starter = true,
                    discoveredAt = Timestamp.now()
                ),
                DiscoveredElement(
                    slug = "electron",
                    name = "Electron",
                    symbolOrFormula = "e⁻",
                    emoji = "⚡",
                    scaleTier = ScaleTier.SUBATOMIC.id,
                    lore = "Agile lepton governing chemical bonds and charge.",
                    tags = listOf("quantum", "chemistry"),
                    recipeFormula = "Big Bang Singularity",
                    reactionDirection = ReactionDirection.ORIGIN.id,
                    starter = true,
                    discoveredAt = Timestamp.now()
                ),
                DiscoveredElement(
                    slug = "neutron",
                    name = "Neutron",
                    symbolOrFormula = "n⁰",
                    emoji = "⚪",
                    scaleTier = ScaleTier.SUBATOMIC.id,
                    lore = "Neutral nucleon stabilizing atomic nuclei.",
                    tags = listOf("nuclear", "isotope"),
                    recipeFormula = "Big Bang Singularity",
                    reactionDirection = ReactionDirection.ORIGIN.id,
                    starter = true,
                    discoveredAt = Timestamp.now()
                )
            )
            val initial = baseCorners + particles
            sandboxElements.value = initial
            sandboxGlobalStats.value = initial.associate { el ->
                el.slug to GlobalElementStat(
                    slug = el.slug,
                    name = el.name,
                    symbolOrFormula = el.symbolOrFormula,
                    emoji = el.emoji,
                    scaleTier = el.scaleTier,
                    discoveryCount = 250L,
                    firstDiscovererUid = "cosmos"
                )
            }
            sandboxUniverse.value = UserUniverse(
                userId = userId,
                displayName = displayName.ifBlank { "Sandbox Explorer" },
                bigBangTriggered = true,
                universeSeed = ForgeIds.seedForUid(userId),
                thematicLens = ThematicLens.BALANCED.id,
                customInterests = "",
                discoveryCount = initial.size.toLong(),
                uniqueCount = 0L,
                coinedCount = 0L,
                activeEpoch = 1,
                unlockedCorners = CornerAnchor.entries.map { it.id },
                recentElementNames = initial.map { it.name },
                dominantTags = listOf("sandbox", "primordial", "chemistry")
            )
        }
        return Result.success(Unit)
    }

    override suspend fun triggerBigBang(userId: String, currentUniverse: UserUniverse): Result<Unit> {
        sandboxUniverse.update { it?.copy(bigBangTriggered = true) }
        return Result.success(Unit)
    }

    override suspend fun updateCosmicLens(
        userId: String,
        lens: ThematicLens,
        customInterests: String
    ): Result<Unit> {
        sandboxUniverse.update {
            it?.copy(thematicLens = lens.id, customInterests = customInterests.trim().take(120))
        }
        return Result.success(Unit)
    }

    override suspend fun getRecipe(userId: String, comboKey: String): Result<CraftRecipe?> {
        return Result.success(sandboxRecipes.value.firstOrNull { it.comboKey == comboKey })
    }

    override suspend fun fetchGlobalStats(slugs: List<String>): Map<String, GlobalElementStat> {
        return sandboxGlobalStats.value.filterKeys { it in slugs }
    }

    override suspend fun fetchGlobalRecipeStat(comboKey: String): GlobalRecipeStat? {
        return sandboxGlobalRecipes.value[comboKey]
    }

    override suspend fun seedCavemanGrunts(userId: String, existingSlugs: Set<String>): Result<Unit> {
        if ("caveman_grunts" in existingSlugs || sandboxElements.value.any { it.slug == "caveman_grunts" }) {
            return Result.success(Unit)
        }
        val seed = CosmicProgressionEvaluator.cavemanGruntsSeedElement().copy(
            discoveredByName = "AetherForge",
            discoveredAt = Timestamp.now()
        )
        sandboxElements.update { current -> current + seed }
        sandboxGlobalStats.update { current ->
            current + (seed.slug to GlobalElementStat(
                slug = seed.slug,
                name = seed.name,
                symbolOrFormula = seed.symbolOrFormula,
                emoji = seed.emoji,
                scaleTier = seed.scaleTier,
                discoveryCount = 250L,
                firstDiscovererUid = "cosmos",
                firstDiscovererName = "AetherForge",
                isRealWorldConcept = true
            ))
        }
        return Result.success(Unit)
    }

    override suspend fun recordSynthesis(
        userId: String,
        universe: UserUniverse,
        existingElementSlugs: Set<String>,
        comboKey: String,
        condition: ForgeCondition,
        reactants: List<DiscoveredElement>,
        draft: SynthesisDraft,
        isMutationUpdate: Boolean,
        chamber: ForgeChamber,
        room: ForgeRoom,
        activeWorld: WorldProfile,
        activeEpoch: Int,
        catalyst: RoomCatalyst
    ): Result<ReactionOutcome> {
        val attachWorldTag = chamber == ForgeChamber.CIVILIZATION ||
            draft.primary.scaleTier == ScaleTier.CIVILIZATION ||
            (chamber == ForgeChamber.LIFE_BIO && activeWorld.slug != ForgeWorlds.DEFAULT_WORLD.slug)
        val normalizedPrimary = if (attachWorldTag) {
            draft.primary.copy(tags = ForgeWorlds.withWorldTag(draft.primary.tags, activeWorld.slug))
        } else {
            draft.primary
        }

        val formula = "${reactants.joinToString(" + ") { it.name }} (${catalyst.label})"
        val now = Timestamp.now()

        val allDrafts = listOf(normalizedPrimary) + draft.byproducts
        val newSlugs = mutableSetOf<String>()
        val newModels = mutableListOf<DiscoveredElement>()
        val updatedStats = sandboxGlobalStats.value.toMutableMap()

        val discovererName = universe.displayName.trim().ifBlank { "Explorer" }.take(40)
        allDrafts.forEach { item ->
            if (item.slug !in existingElementSlugs && newSlugs.add(item.slug)) {
                newModels.add(
                    DiscoveredElement(
                        slug = item.slug,
                        name = item.name,
                        symbolOrFormula = item.symbolOrFormula,
                        emoji = item.emoji,
                        scaleTier = item.scaleTier.id,
                        lore = item.lore,
                        tags = item.tags,
                        recipeFormula = formula,
                        reactionDirection = draft.reactionDirection.id,
                        starter = false,
                        isRealWorldConcept = item.isRealWorldConcept,
                        discoveredByName = discovererName,
                        discoveredAt = now
                    )
                )
                updatedStats[item.slug] = GlobalElementStat(
                    slug = item.slug,
                    name = item.name,
                    symbolOrFormula = item.symbolOrFormula,
                    emoji = item.emoji,
                    scaleTier = item.scaleTier.id,
                    discoveryCount = 1L,
                    firstDiscovererUid = userId,
                    firstDiscovererName = discovererName,
                    isRealWorldConcept = item.isRealWorldConcept
                )
            }
        }

        sandboxElements.update { current ->
            val existingMap = current.associateBy { it.slug }
            val merged = existingMap.toMutableMap()
            newModels.forEach { merged[it.slug] = it }
            merged.values.toList()
        }
        sandboxGlobalStats.value = updatedStats

        val existingRecipeStat = sandboxGlobalRecipes.value[comboKey]
        val nextRecipeStat = if (existingRecipeStat == null) {
            GlobalRecipeStat(
                comboKey = comboKey,
                primarySlug = normalizedPrimary.slug,
                primaryName = normalizedPrimary.name,
                ingredientNames = reactants.map { it.name },
                roomId = room.id,
                craftCount = 1L,
                firstDiscovererUid = userId,
                firstDiscovererName = discovererName
            )
        } else {
            existingRecipeStat.copy(craftCount = existingRecipeStat.craftCount + 1L)
        }
        sandboxGlobalRecipes.update { it + (comboKey to nextRecipeStat) }

        val recipe = CraftRecipe(
            comboKey = comboKey,
            condition = catalyst.id,
            ingredientNames = reactants.map { it.name },
            primarySlug = draft.primary.slug,
            primaryName = draft.primary.name,
            primaryEmoji = draft.primary.emoji,
            byproductSlugs = draft.byproducts.map { it.slug },
            byproductNames = draft.byproducts.map { it.name },
            chainSteps = draft.chainSteps,
            reactionDirection = draft.reactionDirection.id,
            reactionExplanation = draft.reactionExplanation,
            createdAt = now,
            updatedAt = now
        )
        sandboxRecipes.update { list ->
            list.filterNot { it.comboKey == comboKey } + recipe
        }

        val updatedRecent = (universe.recentElementNames + normalizedPrimary.name).distinct().takeLast(12)
        val updatedTags = (normalizedPrimary.tags + universe.dominantTags).distinct().take(8)
        sandboxUniverse.update {
            it?.copy(
                discoveryCount = sandboxElements.value.size.toLong(),
                uniqueCount = sandboxGlobalStats.value.values.count { s -> s.firstDiscovererUid == userId && s.discoveryCount == 1L }.toLong(),
                activeEpoch = maxOf(it.activeEpoch, activeEpoch.coerceIn(1, 5)),
                recentElementNames = updatedRecent,
                dominantTags = updatedTags
            )
        }

        val primaryEl = sandboxElements.value.first { it.slug == draft.primary.slug }
        val primaryStat = updatedStats[draft.primary.slug]
        val primaryEnriched = EnrichedElement(
            element = primaryEl,
            globalStat = primaryStat,
            rarity = RarityTier.fromGlobalStat(primaryStat, userId)
        )
        val enrichedByproducts = draft.byproducts.map { bp ->
            val el = sandboxElements.value.first { it.slug == bp.slug }
            val st = updatedStats[bp.slug]
            EnrichedElement(el, st, RarityTier.fromGlobalStat(st, userId)) to (bp.slug in newSlugs)
        }

        val resolvedAnim = draft.animationType ?: ReactionChoreographyEvaluator.classify(
            reactants = reactants,
            catalyst = catalyst,
            room = room,
            resultScale = draft.primary.scaleTier,
            direction = draft.reactionDirection
        )

        return Result.success(
            ReactionOutcome(
                comboKey = comboKey,
                condition = condition,
                ingredientNames = reactants.map { it.name },
                primary = primaryEnriched,
                primaryIsNew = draft.primary.slug in newSlugs,
                byproducts = enrichedByproducts,
                chainSteps = draft.chainSteps,
                direction = draft.reactionDirection,
                explanation = draft.reactionExplanation,
                wasRecalled = false,
                detectorTelemetry = draft.detectorTelemetry,
                globalRecipeStat = nextRecipeStat,
                catalyst = catalyst,
                animationType = resolvedAnim,
                novaNote = draft.novaNote
            )
        )
    }

    override suspend fun renameElement(
        userId: String,
        universe: UserUniverse,
        element: DiscoveredElement,
        newName: String
    ): Result<EnrichedElement> {
        val cleanName = newName.trim().take(64)
        if (cleanName.isBlank()) {
            return Result.failure(IllegalArgumentException("Name cannot be empty."))
        }
        if (element.starter || element.isRealWorldConcept) {
            return Result.failure(
                IllegalArgumentException("Real-world discoveries keep their official name. Only Mythical uncharted concepts can be coined!")
            )
        }
        val wasAlreadyCoined = element.coinedByPlayer
        val nextTags = (element.tags + "coined").distinct().take(5)
        var updatedElement = element.copy(
            name = cleanName,
            coinedByPlayer = true,
            tags = nextTags
        )
        sandboxElements.update { current ->
            current.map { existing ->
                if (existing.slug == element.slug) {
                    updatedElement = existing.copy(
                        name = cleanName,
                        coinedByPlayer = true,
                        tags = nextTags
                    )
                    updatedElement
                } else {
                    existing
                }
            }
        }
        sandboxRecipes.update { current ->
            current.map { recipe ->
                if (recipe.primarySlug == element.slug) {
                    recipe.copy(primaryName = cleanName)
                } else {
                    recipe
                }
            }
        }
        val updatedStat = sandboxGlobalStats.value[element.slug]?.let { stat ->
            if (stat.firstDiscovererUid == userId && stat.discoveryCount <= 1L) {
                val renamedStat = stat.copy(name = cleanName)
                sandboxGlobalStats.update { it + (element.slug to renamedStat) }
                renamedStat
            } else {
                stat
            }
        }
        sandboxUniverse.update { u ->
            u?.copy(
                coinedCount = if (wasAlreadyCoined) u.coinedCount else u.coinedCount + 1L,
                recentElementNames = (u.recentElementNames.filterNot { it == element.name } + cleanName)
                    .distinct()
                    .takeLast(12)
            )
        }
        return Result.success(
            EnrichedElement(
                element = updatedElement,
                globalStat = updatedStat,
                rarity = RarityTier.fromGlobalStat(updatedStat, userId)
            )
        )
    }
}
