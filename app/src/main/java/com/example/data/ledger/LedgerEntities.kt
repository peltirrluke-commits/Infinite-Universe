package com.example.data.ledger

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "element_usage_stats",
    primaryKeys = ["userId", "slug"],
    indices = [
        Index(value = ["userId", "timesUsedAsReactant"]),
        Index(value = ["userId", "timesCrafted"]),
        Index(value = ["userId", "rarityOrder"])
    ]
)
data class ElementUsageStatEntity(
    val userId: String,
    val slug: String,
    val name: String,
    val emoji: String,
    val scaleTier: String,
    val rarityTier: String,
    val rarityOrder: Int,
    val isStarter: Boolean,
    val timesUsedAsReactant: Int,
    val timesCrafted: Int,
    val lastCondition: String,
    val firstDiscoveredAtMs: Long,
    val lastInteractedAtMs: Long
)

@Entity(
    tableName = "synthesis_events",
    indices = [Index(value = ["userId", "timestampMs"])]
)
data class SynthesisEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val userId: String,
    val comboKey: String,
    val reactantNames: String,
    val resultSlug: String,
    val resultName: String,
    val resultEmoji: String,
    val chamberId: String,
    val conditionId: String,
    val wasRecalled: Boolean,
    val timestampMs: Long
)

@Entity(
    tableName = "nova_window_snapshots",
    primaryKeys = ["userId", "windowNumber"]
)
data class NovaWindowEntity(
    val userId: String,
    val windowNumber: Int,
    val condensedSummary: String,
    val turnCount: Int,
    val condensationReason: String,
    val updatedAtMs: Long
)

@Entity(
    tableName = "archived_history",
    indices = [Index(value = ["userId", "archivedAtMs"])]
)
data class ArchivedHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val userId: String,
    val batchLabel: String,
    val shorthandSummary: String,
    val archivedEventCount: Int,
    val firstTimestampMs: Long,
    val lastTimestampMs: Long,
    val archivedAtMs: Long
)

@Entity(
    tableName = "item_dossiers",
    indices = [Index(value = ["createdAtMs"])]
)
data class ItemDossierEntity(
    @PrimaryKey val slug: String,
    val elementName: String,
    val containmentClass: String,
    val observationProtocols: String,
    val redactedTelemetry: String,
    val interceptedLog: String,
    val isAnomaly: Boolean,
    val generatedByModel: String,
    val createdAtMs: Long
)

