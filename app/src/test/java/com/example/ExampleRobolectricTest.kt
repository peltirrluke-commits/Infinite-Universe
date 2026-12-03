package com.example

import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import com.example.firebase.configureAppCheck
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.flow.first
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("AetherForge", appName)
  }

  @Test
  fun `configureAppCheck persists injected debug token synchronously`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val intent = Intent().putExtra("FIREBASE_APPCHECK_DEBUG_TOKEN", "test-harness-token-123")
    configureAppCheck(context, intent)

    val persistenceKey = FirebaseApp.getInstance().persistenceKey
    val debugPrefs = context.getSharedPreferences(
      "com.google.firebase.appcheck.debug.store.$persistenceKey",
      Context.MODE_PRIVATE
    )
    val metaPrefs = context.getSharedPreferences("aetherforge_appcheck_meta", Context.MODE_PRIVATE)
    assertEquals(
      "test-harness-token-123",
      debugPrefs.getString("com.google.firebase.appcheck.debug.DEBUG_SECRET", null)
    )
    assertTrue(metaPrefs.getBoolean("has_injected_token_$persistenceKey", false))
  }

  @Test
  fun `configureAppCheck does not mark injected token when launched without intent extra`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    if (FirebaseApp.getApps(context).isEmpty()) {
      FirebaseApp.initializeApp(context)
    }
    val persistenceKey = FirebaseApp.getInstance().persistenceKey
    context.getSharedPreferences("aetherforge_appcheck_meta", Context.MODE_PRIVATE)
      .edit().clear().commit()
    context.getSharedPreferences("com.google.firebase.appcheck.debug.store.$persistenceKey", Context.MODE_PRIVATE)
      .edit().clear().commit()

    configureAppCheck(context, null)

    val metaPrefs = context.getSharedPreferences("aetherforge_appcheck_meta", Context.MODE_PRIVATE)
    assertFalse(metaPrefs.getBoolean("has_injected_token_$persistenceKey", false))
    assertTrue(context.getString(R.string.recaptcha_site_key).isNotBlank())
  }

  @Test
  fun `room telemetry ledger tracks reactant usage counts and Nova window snapshots`() = kotlinx.coroutines.test.runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = androidx.room.Room.inMemoryDatabaseBuilder(
      context,
      com.example.data.ledger.AetherLedgerDatabase::class.java
    ).allowMainThreadQueries().build()
    try {
      val repo = com.example.data.ledger.LedgerRepository(db.ledgerDao())
      val proton = com.example.model.DiscoveredElement(
        slug = "proton",
        name = "Proton",
        emoji = "⚛️",
        scaleTier = com.example.model.ScaleTier.SUBATOMIC.id,
        starter = true
      )
      val electron = com.example.model.DiscoveredElement(
        slug = "electron",
        name = "Electron",
        emoji = "⚡",
        scaleTier = com.example.model.ScaleTier.SUBATOMIC.id,
        starter = true
      )
      val hydrogen = com.example.model.EnrichedElement(
        element = com.example.model.DiscoveredElement(
          slug = "hydrogen",
          name = "Hydrogen",
          emoji = "💧",
          scaleTier = com.example.model.ScaleTier.ATOM.id
        ),
        globalStat = null,
        rarity = com.example.model.RarityTier.UNCOMMON
      )

      repo.syncUniverseIntoLedger(
        userId = "u_test",
        elements = listOf(
          com.example.model.EnrichedElement(proton, null, com.example.model.RarityTier.COMMON),
          com.example.model.EnrichedElement(electron, null, com.example.model.RarityTier.COMMON)
        ),
        recipes = emptyList()
      )

      repeat(2) {
        repo.recordSynthesis(
          userId = "u_test",
          comboKey = "electron__proton__ambient",
          reactants = listOf(proton, electron),
          primary = hydrogen,
          byproducts = emptyList(),
          condition = com.example.model.ForgeCondition.AMBIENT,
          chamber = com.example.model.ForgeChamber.MATTER,
          wasRecalled = it > 0
        )
      }

      val sortedByUsed = repo.observeLedger("u_test", com.example.data.ledger.LedgerSortMode.MOST_USED).first()
      assertEquals(3, sortedByUsed.size)
      assertEquals(2, sortedByUsed.first { it.slug == "proton" }.timesUsedAsReactant)
      assertEquals(2, sortedByUsed.first { it.slug == "hydrogen" }.timesCrafted)

      val digest = repo.buildSqlTelemetryDigest("u_test", null)
      assertTrue(digest.contains("Proton(2x)"))
      assertTrue(digest.contains("Hydrogen(2x)"))

      repo.saveNovaWindowSnapshot(
        userId = "u_test",
        windowNumber = 2,
        condensedSummary = "Condensed via SQL Ledger",
        turnCount = 1,
        reason = "Auto-rotated"
      )
      val restored = repo.getLatestNovaWindow("u_test")
      assertEquals(2, restored?.windowNumber)
      assertEquals("Condensed via SQL Ledger", restored?.condensedSummary)
    } finally {
      db.close()
    }
  }

  @Test
  fun `room native SQLite trigger auto-archives oldest 50 events when synthesis_events exceeds 100`() = kotlinx.coroutines.test.runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = androidx.room.Room.inMemoryDatabaseBuilder(
      context,
      com.example.data.ledger.AetherLedgerDatabase::class.java
    )
      .addCallback(com.example.data.ledger.AetherLedgerDatabase.installTriggersCallback())
      .allowMainThreadQueries()
      .build()
    try {
      val dao = db.ledgerDao()
      val repo = com.example.data.ledger.LedgerRepository(dao)
      val hydrogen = com.example.model.DiscoveredElement(
        slug = "hydrogen",
        name = "Hydrogen",
        emoji = "💧",
        scaleTier = com.example.model.ScaleTier.ATOM.id,
        starter = true
      )
      val oxygen = com.example.model.DiscoveredElement(
        slug = "oxygen",
        name = "Oxygen",
        emoji = "🫧",
        scaleTier = com.example.model.ScaleTier.ATOM.id,
        starter = true
      )
      val water = com.example.model.EnrichedElement(
        element = com.example.model.DiscoveredElement(
          slug = "water",
          name = "Water",
          emoji = "🌊",
          scaleTier = com.example.model.ScaleTier.MOLECULE.id
        ),
        globalStat = null,
        rarity = com.example.model.RarityTier.COMMON
      )

      // Insert 101 synthesis events -> trigger fires on #101 and folds oldest 50 into archived_history
      repeat(101) { idx ->
        repo.recordSynthesis(
          userId = "u_trigger",
          comboKey = "h_o_$idx",
          reactants = listOf(hydrogen, oxygen),
          primary = water,
          byproducts = emptyList(),
          condition = com.example.model.ForgeCondition.AMBIENT,
          chamber = com.example.model.ForgeChamber.MATTER,
          wasRecalled = false
        )
      }

      assertEquals(51, dao.countSynthesisEvents("u_trigger"))
      val archives = repo.observeArchivedHistory("u_trigger").first()
      assertEquals(1, archives.size)
      assertEquals(50, archives.first().archivedEventCount)
      assertTrue(archives.first().shorthandSummary.contains("Hydrogen + Oxygen->Water"))

      // Test renaming stat + explicit Nova window archival fold
      repo.renameElementStat("u_trigger", "water", "Hitchhiker H2O")
      val renamedLedger = repo.observeLedger("u_trigger", com.example.data.ledger.LedgerSortMode.RECENT).first()
      assertEquals("Hitchhiker H2O", renamedLedger.first { it.slug == "water" }.name)

      val folded = repo.archiveOlderEventsForWindow("u_trigger", windowNumber = 2, keepNewestCount = 18)
      assertEquals(33, folded)
      assertEquals(18, dao.countSynthesisEvents("u_trigger"))

      val digest = repo.buildSqlTelemetryDigest("u_trigger", null)
      assertTrue(digest.startsWith("History("))
      assertTrue(digest.contains("Archive(83 folded):"))
    } finally {
      db.close()
    }
  }

  @Test
  fun `room item_dossiers persistence and MIGRATION_2_3 work seamlessly`() = kotlinx.coroutines.test.runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = androidx.room.Room.inMemoryDatabaseBuilder(
      context,
      com.example.data.ledger.AetherLedgerDatabase::class.java
    )
      .addMigrations(com.example.data.ledger.AetherLedgerDatabase.MIGRATION_1_2, com.example.data.ledger.AetherLedgerDatabase.MIGRATION_2_3)
      .allowMainThreadQueries()
      .build()
    try {
      val repo = com.example.data.ledger.LedgerRepository(db.ledgerDao(), db)
      val dossier = com.example.data.ledger.ItemDossierEntity(
        slug = "bipedal_fish",
        elementName = "Bipedal Fish",
        containmentClass = "Euclid-Observatory",
        observationProtocols = "Keep within 10 meters of tidal basin.",
        redactedTelemetry = "GILL_O2=98% [REDACTED] SNEAKER_TREAD=EXCELLENT",
        interceptedLog = "Specimen requested waterproof laces at 04:12 UTC.",
        isAnomaly = true,
        generatedByModel = "offline-bureau",
        createdAtMs = 123456L
      )
      repo.saveItemDossier(dossier)
      val loaded = repo.getItemDossier("bipedal_fish")
      assertEquals("Bipedal Fish", loaded?.elementName)
      assertEquals("Euclid-Observatory", loaded?.containmentClass)
      assertTrue(loaded?.isAnomaly == true)

      // Verify MIGRATION_2_3 SQL executes cleanly on a raw SQLite DB
      val sqliteDb = android.database.sqlite.SQLiteDatabase.create(null)
      try {
        val frameworkSupportDb = androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory()
          .create(
            androidx.sqlite.db.SupportSQLiteOpenHelper.Configuration.builder(context)
              .name(null)
              .callback(object : androidx.sqlite.db.SupportSQLiteOpenHelper.Callback(2) {
                override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                  // v2 baseline before MIGRATION_2_3
                }
                override fun onUpgrade(db: androidx.sqlite.db.SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
              })
              .build()
          ).writableDatabase
        com.example.data.ledger.AetherLedgerDatabase.MIGRATION_2_3.migrate(frameworkSupportDb)
        frameworkSupportDb.execSQL(
          "INSERT INTO item_dossiers (slug, elementName, containmentClass, observationProtocols, redactedTelemetry, interceptedLog, isAnomaly, generatedByModel, createdAtMs) VALUES ('x', 'X', 'Safe', 'P', 'T', 'L', 0, 'm', 1)"
        )
        frameworkSupportDb.close()
      } finally {
        sqliteDb.close()
      }
    } finally {
      db.close()
    }
  }
}
