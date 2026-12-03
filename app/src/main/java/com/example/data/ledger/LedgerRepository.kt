package com.example.data.ledger

import com.example.model.CraftRecipe
import com.example.model.DiscoveredElement
import com.example.model.EnrichedElement
import com.example.model.ForgeChamber
import com.example.model.ForgeCondition
import com.example.model.ProgressionSnapshot
import com.example.model.RarityTier
import kotlinx.coroutines.flow.Flow

enum class LedgerSortMode(val label: String) {
    MOST_USED("Most Used"),
    MOST_CRAFTED("Most Crafted"),
    RARITY("Rarity"),
    NAME("A-Z"),
    RECENT("Recent")
}

class LedgerRepository(
    private val dao: LedgerDao,
    private val database: AetherLedgerDatabase? = null
) {

    fun observeLedger(userId: String, sortMode: LedgerSortMode): Flow<List<ElementUsageStatEntity>> {
        return when (sortMode) {
            LedgerSortMode.MOST_USED -> dao.observeOrderByMostUsed(userId)
            LedgerSortMode.MOST_CRAFTED -> dao.observeOrderByMostCrafted(userId)
            LedgerSortMode.RARITY -> dao.observeOrderByRarity(userId)
            LedgerSortMode.NAME -> dao.observeOrderByName(userId)
            LedgerSortMode.RECENT -> dao.observeOrderByRecent(userId)
        }
    }

    fun observeRecentEvents(userId: String, limit: Int = 80): Flow<List<SynthesisEventEntity>> =
        dao.observeRecentSynthesisEvents(userId, limit)

    fun observeArchivedHistory(userId: String, limit: Int = 50): Flow<List<ArchivedHistoryEntity>> =
        dao.observeArchivedHistory(userId, limit)

    fun observeLatestNovaWindow(userId: String): Flow<NovaWindowEntity?> =
        dao.observeLatestNovaWindow(userId)

    suspend fun getLatestNovaWindow(userId: String): NovaWindowEntity? =
        dao.getLatestNovaWindowOnce(userId)

    suspend fun renameElementStat(userId: String, slug: String, newName: String) {
        dao.renameElementStat(userId, slug, newName, System.currentTimeMillis())
        database?.invalidationTracker?.refreshVersionsAsync()
    }

    suspend fun archiveOlderEventsForWindow(
        userId: String,
        windowNumber: Int,
        keepNewestCount: Int = 18
    ): Int {
        val archived = dao.archiveOldestSynthesisEvents(
            userId = userId,
            keepNewestCount = keepNewestCount,
            batchLabel = "Window #$windowNumber Fold",
            nowMs = System.currentTimeMillis()
        )
        database?.invalidationTracker?.refreshVersionsAsync()
        return archived
    }

    suspend fun saveNovaWindowSnapshot(
        userId: String,
        windowNumber: Int,
        condensedSummary: String,
        turnCount: Int,
        reason: String
    ) {
        dao.upsertNovaWindow(
            NovaWindowEntity(
                userId = userId,
                windowNumber = windowNumber,
                condensedSummary = condensedSummary,
                turnCount = turnCount,
                condensationReason = reason,
                updatedAtMs = System.currentTimeMillis()
            )
        )
    }

    /**
     * Idempotently mirrors Firestore elements & recipes into SQLite without wiping
     * existing reactant usage or craft counters.
     */
    suspend fun syncUniverseIntoLedger(
        userId: String,
        elements: List<EnrichedElement>,
        recipes: List<CraftRecipe>
    ) {
        if (elements.isEmpty()) return
        val existingBySlug = dao.getAllElementStatsOnce(userId).associateBy { it.slug }
        val recipeCraftCounts = recipes.groupingBy { it.primarySlug }.eachCount()
        val recipeUseCounts = buildMap<String, Int> {
            recipes.forEach { recipe ->
                recipe.ingredientNames.forEach { name ->
                    val matchedSlug = elements.firstOrNull {
                        it.element.name.equals(name, ignoreCase = true)
                    }?.element?.slug
                    if (matchedSlug != null) {
                        put(matchedSlug, (get(matchedSlug) ?: 0) + 1)
                    }
                }
            }
        }
        val now = System.currentTimeMillis()
        val upserts = elements.map { enriched ->
            val el = enriched.element
            val existing = existingBySlug[el.slug]
            val discoveredAtMs = el.discoveredAt?.toDate()?.time ?: existing?.firstDiscoveredAtMs ?: now
            val defaultCrafts = maxOf(
                if (el.starter) 0 else 1,
                recipeCraftCounts[el.slug] ?: 0
            )
            val defaultUses = recipeUseCounts[el.slug] ?: 0
            ElementUsageStatEntity(
                userId = userId,
                slug = el.slug,
                name = el.name,
                emoji = el.emoji,
                scaleTier = el.scaleTier,
                rarityTier = enriched.rarity.name,
                rarityOrder = rarityOrder(enriched.rarity),
                isStarter = el.starter,
                timesUsedAsReactant = maxOf(existing?.timesUsedAsReactant ?: 0, defaultUses),
                timesCrafted = maxOf(existing?.timesCrafted ?: 0, defaultCrafts),
                lastCondition = existing?.lastCondition ?: "Synced",
                firstDiscoveredAtMs = existing?.firstDiscoveredAtMs ?: discoveredAtMs,
                lastInteractedAtMs = existing?.lastInteractedAtMs ?: discoveredAtMs
            )
        }
        dao.upsertElementStats(upserts)
        database?.invalidationTracker?.refreshVersionsAsync()
    }

    fun observeItemDossier(slug: String): Flow<ItemDossierEntity?> =
        dao.observeItemDossier(slug)

    suspend fun getItemDossier(slug: String): ItemDossierEntity? =
        dao.getItemDossierOnce(slug)

    suspend fun saveItemDossier(entity: ItemDossierEntity) {
        dao.upsertItemDossier(entity)
        database?.invalidationTracker?.refreshVersionsAsync()
    }

    suspend fun recordSynthesis(
        userId: String,
        comboKey: String,
        reactants: List<DiscoveredElement>,
        primary: EnrichedElement,
        byproducts: List<EnrichedElement>,
        condition: ForgeCondition,
        chamber: ForgeChamber,
        wasRecalled: Boolean
    ) {
        val now = System.currentTimeMillis()
        val reactantCounts = reactants.groupingBy { it.slug }.eachCount()
        val reactantTemplates = reactants.associateBy { it.slug }.mapValues { (_, el) ->
            ElementUsageStatEntity(
                userId = userId,
                slug = el.slug,
                name = el.name,
                emoji = el.emoji,
                scaleTier = el.scaleTier,
                rarityTier = RarityTier.COMMON.name,
                rarityOrder = 0,
                isStarter = el.starter,
                timesUsedAsReactant = 0,
                timesCrafted = if (el.starter) 0 else 1,
                lastCondition = condition.label,
                firstDiscoveredAtMs = el.discoveredAt?.toDate()?.time ?: now,
                lastInteractedAtMs = now
            )
        }
        val craftedEntries = (listOf(primary) + byproducts).distinctBy { it.element.slug }.map { enriched ->
            ElementUsageStatEntity(
                userId = userId,
                slug = enriched.element.slug,
                name = enriched.element.name,
                emoji = enriched.element.emoji,
                scaleTier = enriched.element.scaleTier,
                rarityTier = enriched.rarity.name,
                rarityOrder = rarityOrder(enriched.rarity),
                isStarter = enriched.element.starter,
                timesUsedAsReactant = 0,
                timesCrafted = 1,
                lastCondition = condition.label,
                firstDiscoveredAtMs = enriched.element.discoveredAt?.toDate()?.time ?: now,
                lastInteractedAtMs = now
            )
        }
        val event = SynthesisEventEntity(
            userId = userId,
            comboKey = comboKey,
            reactantNames = reactants.joinToString(" + ") { it.name },
            resultSlug = primary.element.slug,
            resultName = primary.element.name,
            resultEmoji = primary.element.emoji,
            chamberId = chamber.id,
            conditionId = condition.id,
            wasRecalled = wasRecalled,
            timestampMs = now
        )
        dao.recordSynthesisBatch(
            userId = userId,
            reactantIncrements = reactantTemplates,
            reactantCounts = reactantCounts,
            craftedEntries = craftedEntries,
            conditionLabel = condition.label,
            timestampMs = now,
            event = event
        )
        database?.invalidationTracker?.refreshVersionsAsync()
    }

    /**
     * Generates a compact deterministic History digest for synthesis & Nova prompts so Gemini
     * stays aware of frequent reactants, coined names, and archived history without scanning raw inventory.
     */
    suspend fun buildSqlTelemetryDigest(
        userId: String,
        progression: ProgressionSnapshot?
    ): String {
        val stats = dao.getAllElementStatsOnce(userId)
        val recent = dao.getRecentSynthesisEventsOnce(userId, limit = 5)
        val archives = dao.getArchivedHistoryOnce(userId, limit = 2)
        val topUsed = stats
            .filter { it.timesUsedAsReactant > 0 }
            .sortedByDescending { it.timesUsedAsReactant }
            .take(6)
            .joinToString(", ") { "${it.name}(${it.timesUsedAsReactant}x)" }
            .ifBlank { "none yet" }
        val topCrafted = stats
            .filter { it.timesCrafted > 0 && !it.isStarter }
            .sortedByDescending { it.timesCrafted }
            .take(5)
            .joinToString(", ") { "${it.name}(${it.timesCrafted}x)" }
            .ifBlank { "none yet" }
        val totalUses = stats.sumOf { it.timesUsedAsReactant }
        val raritySummary = progression?.let {
            "Uncommon+:${it.uncommonPlusCount}, Rare+:${it.rarePlusCount}, Mythic/Unique:${it.mythicOrUniqueCount}"
        } ?: "Unindexed"
        val recentText = recent.joinToString("; ") { "${it.reactantNames}->${it.resultName}" }
            .ifBlank { "none" }
        val archiveText = if (archives.isNotEmpty()) {
            " | Archive(${archives.sumOf { it.archivedEventCount }} folded): ${archives.first().shorthandSummary.take(120)}"
        } else {
            ""
        }
        return "History(${stats.size} items, $totalUses reactant uses) | TopUsed: $topUsed | TopCrafted: $topCrafted | Rarity: $raritySummary | Recent: $recentText$archiveText"
    }

    companion object {
        fun rarityOrder(rarity: RarityTier): Int = when (rarity) {
            RarityTier.COMMON -> 0
            RarityTier.UNCOMMON -> 1
            RarityTier.RARE -> 2
            RarityTier.MYTHIC -> 3
            RarityTier.UNIQUE -> 4
        }
    }
}
