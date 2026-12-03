package com.example.data.ledger

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ElementUsageStatEntity::class,
        SynthesisEventEntity::class,
        NovaWindowEntity::class,
        ArchivedHistoryEntity::class,
        ItemDossierEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AetherLedgerDatabase : RoomDatabase() {
    abstract fun ledgerDao(): LedgerDao

    companion object {
        const val ARCHIVE_TRIGGER_SQL = """
            CREATE TRIGGER IF NOT EXISTS trg_archive_excess_synthesis_events
            AFTER INSERT ON synthesis_events
            WHEN (SELECT COUNT(*) FROM synthesis_events WHERE userId = NEW.userId) > 100
            BEGIN
                INSERT INTO archived_history (
                    userId,
                    batchLabel,
                    shorthandSummary,
                    archivedEventCount,
                    firstTimestampMs,
                    lastTimestampMs,
                    archivedAtMs
                )
                SELECT
                    NEW.userId,
                    'Auto-Archive (' || COUNT(*) || ')',
                    COALESCE(GROUP_CONCAT(reactantNames || '->' || resultName, ' | '), ''),
                    COUNT(*),
                    COALESCE(MIN(timestampMs), NEW.timestampMs),
                    COALESCE(MAX(timestampMs), NEW.timestampMs),
                    NEW.timestampMs
                FROM (
                    SELECT id, reactantNames, resultName, timestampMs
                    FROM synthesis_events
                    WHERE userId = NEW.userId
                    ORDER BY timestampMs ASC, id ASC
                    LIMIT 50
                );
                DELETE FROM synthesis_events
                WHERE id IN (
                    SELECT id
                    FROM synthesis_events
                    WHERE userId = NEW.userId
                    ORDER BY timestampMs ASC, id ASC
                    LIMIT 50
                );
            END;
        """

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `archived_history` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `batchLabel` TEXT NOT NULL,
                        `shorthandSummary` TEXT NOT NULL,
                        `archivedEventCount` INTEGER NOT NULL,
                        `firstTimestampMs` INTEGER NOT NULL,
                        `lastTimestampMs` INTEGER NOT NULL,
                        `archivedAtMs` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_archived_history_userId_archivedAtMs` ON `archived_history` (`userId`, `archivedAtMs`)"
                )
                db.execSQL(ARCHIVE_TRIGGER_SQL)
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `item_dossiers` (
                        `slug` TEXT NOT NULL,
                        `elementName` TEXT NOT NULL,
                        `containmentClass` TEXT NOT NULL,
                        `observationProtocols` TEXT NOT NULL,
                        `redactedTelemetry` TEXT NOT NULL,
                        `interceptedLog` TEXT NOT NULL,
                        `isAnomaly` INTEGER NOT NULL,
                        `generatedByModel` TEXT NOT NULL,
                        `createdAtMs` INTEGER NOT NULL,
                        PRIMARY KEY(`slug`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_item_dossiers_createdAtMs` ON `item_dossiers` (`createdAtMs`)"
                )
            }
        }

        fun installTriggersCallback(): Callback = object : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                db.execSQL(ARCHIVE_TRIGGER_SQL)
            }

            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)
                db.execSQL(ARCHIVE_TRIGGER_SQL)
            }
        }

        @Volatile
        private var INSTANCE: AetherLedgerDatabase? = null

        fun getInstance(context: Context): AetherLedgerDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AetherLedgerDatabase::class.java,
                    "aether_forge_ledger.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .addCallback(installTriggersCallback())
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
