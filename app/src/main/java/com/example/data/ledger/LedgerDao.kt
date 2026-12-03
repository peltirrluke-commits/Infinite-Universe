package com.example.data.ledger

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface LedgerDao {

    @Query(
        "SELECT * FROM element_usage_stats WHERE userId = :userId " +
            "ORDER BY timesUsedAsReactant DESC, timesCrafted DESC, name ASC"
    )
    fun observeOrderByMostUsed(userId: String): Flow<List<ElementUsageStatEntity>>

    @Query(
        "SELECT * FROM element_usage_stats WHERE userId = :userId " +
            "ORDER BY timesCrafted DESC, timesUsedAsReactant DESC, name ASC"
    )
    fun observeOrderByMostCrafted(userId: String): Flow<List<ElementUsageStatEntity>>

    @Query(
        "SELECT * FROM element_usage_stats WHERE userId = :userId " +
            "ORDER BY rarityOrder DESC, timesUsedAsReactant DESC, name ASC"
    )
    fun observeOrderByRarity(userId: String): Flow<List<ElementUsageStatEntity>>

    @Query(
        "SELECT * FROM element_usage_stats WHERE userId = :userId " +
            "ORDER BY name ASC"
    )
    fun observeOrderByName(userId: String): Flow<List<ElementUsageStatEntity>>

    @Query(
        "SELECT * FROM element_usage_stats WHERE userId = :userId " +
            "ORDER BY lastInteractedAtMs DESC, timesUsedAsReactant DESC"
    )
    fun observeOrderByRecent(userId: String): Flow<List<ElementUsageStatEntity>>

    @Query("SELECT * FROM element_usage_stats WHERE userId = :userId AND slug = :slug LIMIT 1")
    suspend fun getElementStat(userId: String, slug: String): ElementUsageStatEntity?

    @Query(
        "SELECT * FROM element_usage_stats WHERE userId = :userId " +
            "ORDER BY timesUsedAsReactant DESC, timesCrafted DESC"
    )
    suspend fun getAllElementStatsOnce(userId: String): List<ElementUsageStatEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertElementStat(entity: ElementUsageStatEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertElementStats(entities: List<ElementUsageStatEntity>)

    @Query(
        "UPDATE element_usage_stats " +
            "SET timesUsedAsReactant = timesUsedAsReactant + :delta, " +
            "lastCondition = :conditionLabel, " +
            "lastInteractedAtMs = :timestampMs " +
            "WHERE userId = :userId AND slug = :slug"
    )
    suspend fun incrementReactantUse(
        userId: String,
        slug: String,
        delta: Int,
        conditionLabel: String,
        timestampMs: Long
    ): Int

    @Query(
        "UPDATE element_usage_stats " +
            "SET timesCrafted = timesCrafted + 1, " +
            "rarityTier = :rarityTier, " +
            "rarityOrder = :rarityOrder, " +
            "lastCondition = :conditionLabel, " +
            "lastInteractedAtMs = :timestampMs " +
            "WHERE userId = :userId AND slug = :slug"
    )
    suspend fun incrementCraftCount(
        userId: String,
        slug: String,
        rarityTier: String,
        rarityOrder: Int,
        conditionLabel: String,
        timestampMs: Long
    ): Int

    @Query(
        "SELECT * FROM synthesis_events WHERE userId = :userId " +
            "ORDER BY timestampMs DESC LIMIT :limit"
    )
    fun observeRecentSynthesisEvents(userId: String, limit: Int = 80): Flow<List<SynthesisEventEntity>>

    @Query(
        "SELECT * FROM synthesis_events WHERE userId = :userId " +
            "ORDER BY timestampMs DESC LIMIT :limit"
    )
    suspend fun getRecentSynthesisEventsOnce(userId: String, limit: Int = 10): List<SynthesisEventEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSynthesisEvent(event: SynthesisEventEntity)

    @Query(
        "SELECT * FROM nova_window_snapshots WHERE userId = :userId " +
            "ORDER BY windowNumber DESC LIMIT 1"
    )
    fun observeLatestNovaWindow(userId: String): Flow<NovaWindowEntity?>

    @Query(
        "SELECT * FROM nova_window_snapshots WHERE userId = :userId " +
            "ORDER BY windowNumber DESC LIMIT 1"
    )
    suspend fun getLatestNovaWindowOnce(userId: String): NovaWindowEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNovaWindow(snapshot: NovaWindowEntity)

    @Query(
        "UPDATE element_usage_stats SET name = :newName, lastInteractedAtMs = :timestampMs " +
            "WHERE userId = :userId AND slug = :slug"
    )
    suspend fun renameElementStat(userId: String, slug: String, newName: String, timestampMs: Long): Int

    @Query(
        "SELECT * FROM archived_history WHERE userId = :userId " +
            "ORDER BY archivedAtMs DESC, id DESC LIMIT :limit"
    )
    fun observeArchivedHistory(userId: String, limit: Int = 50): Flow<List<ArchivedHistoryEntity>>

    @Query(
        "SELECT * FROM archived_history WHERE userId = :userId " +
            "ORDER BY archivedAtMs DESC, id DESC LIMIT :limit"
    )
    suspend fun getArchivedHistoryOnce(userId: String, limit: Int = 10): List<ArchivedHistoryEntity>

    @Query("SELECT COUNT(*) FROM synthesis_events WHERE userId = :userId")
    suspend fun countSynthesisEvents(userId: String): Int

    @Query(
        "SELECT * FROM synthesis_events WHERE userId = :userId " +
            "ORDER BY timestampMs ASC, id ASC LIMIT :count"
    )
    suspend fun getOldestSynthesisEventsOnce(userId: String, count: Int): List<SynthesisEventEntity>

    @Query("DELETE FROM synthesis_events WHERE id IN (:ids)")
    suspend fun deleteSynthesisEventsByIds(ids: List<Long>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArchivedHistory(entry: ArchivedHistoryEntity)

    @Transaction
    suspend fun archiveOldestSynthesisEvents(
        userId: String,
        keepNewestCount: Int,
        batchLabel: String,
        nowMs: Long
    ): Int {
        val total = countSynthesisEvents(userId)
        val toArchiveCount = total - keepNewestCount
        if (toArchiveCount <= 0) return 0
        val oldest = getOldestSynthesisEventsOnce(userId, toArchiveCount)
        if (oldest.isEmpty()) return 0
        val shorthand = oldest.joinToString(" | ") { "${it.reactantNames}->${it.resultName}" }
        insertArchivedHistory(
            ArchivedHistoryEntity(
                userId = userId,
                batchLabel = batchLabel,
                shorthandSummary = shorthand,
                archivedEventCount = oldest.size,
                firstTimestampMs = oldest.first().timestampMs,
                lastTimestampMs = oldest.last().timestampMs,
                archivedAtMs = nowMs
            )
        )
        deleteSynthesisEventsByIds(oldest.map { it.id })
        return oldest.size
    }

    @Transaction
    suspend fun recordSynthesisBatch(
        userId: String,
        reactantIncrements: Map<String, ElementUsageStatEntity>,
        reactantCounts: Map<String, Int>,
        craftedEntries: List<ElementUsageStatEntity>,
        conditionLabel: String,
        timestampMs: Long,
        event: SynthesisEventEntity
    ) {
        for ((slug, count) in reactantCounts) {
            val updated = incrementReactantUse(
                userId = userId,
                slug = slug,
                delta = count,
                conditionLabel = conditionLabel,
                timestampMs = timestampMs
            )
            if (updated == 0) {
                reactantIncrements[slug]?.let { seed ->
                    upsertElementStat(
                        seed.copy(
                            timesUsedAsReactant = count,
                            lastCondition = conditionLabel,
                            lastInteractedAtMs = timestampMs
                        )
                    )
                }
            }
        }
        for (crafted in craftedEntries) {
            val updated = incrementCraftCount(
                userId = userId,
                slug = crafted.slug,
                rarityTier = crafted.rarityTier,
                rarityOrder = crafted.rarityOrder,
                conditionLabel = conditionLabel,
                timestampMs = timestampMs
            )
            if (updated == 0) {
                upsertElementStat(
                    crafted.copy(
                        timesCrafted = maxOf(1, crafted.timesCrafted),
                        lastCondition = conditionLabel,
                        lastInteractedAtMs = timestampMs
                    )
                )
            }
        }
        insertSynthesisEvent(event)
    }

    @Query("SELECT * FROM item_dossiers WHERE slug = :slug LIMIT 1")
    fun observeItemDossier(slug: String): Flow<ItemDossierEntity?>

    @Query("SELECT * FROM item_dossiers WHERE slug = :slug LIMIT 1")
    suspend fun getItemDossierOnce(slug: String): ItemDossierEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertItemDossier(entity: ItemDossierEntity)
}

