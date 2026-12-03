package com.example.ui

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Museum
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.auth.signOutUser
import com.example.data.AiSynthesisRepository
import com.example.data.DossierProgressStore
import com.example.data.ForgeRepository
import com.example.data.LocalSandboxForgeRepository
import com.example.data.OfflineReactionEngine
import com.example.data.ledger.AetherLedgerDatabase
import com.example.data.ledger.LedgerRepository
import com.example.firebase.isUnattestedSandboxBuild
import com.example.model.BureauDossierEvaluator
import com.example.model.CivilizationCradleEvaluator
import com.example.model.CosmicProgressionEvaluator
import com.example.model.CrucibleVisualAura
import com.example.model.EnrichedElement
import com.example.model.EvolutionMetrics
import com.example.model.ForgeChamber
import com.example.model.PhilosophicalRelicEvaluator
import com.example.model.RarityTier
import com.example.model.ThematicLens
import com.example.platform.BureauNotificationHelper
import com.example.platform.PostcardShareHelper
import com.example.platform.SoundHapticsEngine
import com.example.ui.theme.AstralViolet
import com.example.ui.theme.CosmicOutline
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceElevated
import com.example.ui.theme.EmeraldNebula
import com.example.ui.theme.IonCyan
import com.example.ui.theme.MoltenGold
import com.example.ui.theme.NebulaMuted
import com.example.ui.theme.PlasmaRose
import com.example.ui.theme.RarityUniqueColor
import com.example.ui.theme.StarlightWhite
import com.example.ui.theme.VoidObsidian
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class ForgeDestination {
    FORGE,
    CODEX
}

@Composable
fun ForgeRootScreen(
    currentUserId: String,
    currentDisplayName: String,
    isSandbox: Boolean = false,
    onExitSandbox: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: ForgeViewModel = viewModel(
        key = "${currentUserId}_$isSandbox",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val dataSource = if (isSandbox) {
                    LocalSandboxForgeRepository()
                } else {
                    val databaseId = app.getString(R.string.firestore_database_id)
                    val db = FirebaseFirestore.getInstance(databaseId)
                    ForgeRepository(db, Firebase.auth)
                }
                val ledgerDb = AetherLedgerDatabase.getInstance(app)
                val ledgerRepo = LedgerRepository(ledgerDb.ledgerDao(), ledgerDb)
                ForgeViewModel(
                    forgeRepository = dataSource,
                    aiRepository = AiSynthesisRepository(),
                    currentUserId = currentUserId,
                    currentDisplayName = currentDisplayName,
                    isSandbox = isSandbox,
                    isOnlineCheck = { OfflineReactionEngine.isNetworkAvailable(app) },
                    dossierStore = DossierProgressStore(app),
                    ledgerRepository = ledgerRepo
                )
            }
        }
    )

    val streamState by viewModel.universeState.collectAsStateWithLifecycle()
    val interactive by viewModel.interactive.collectAsStateWithLifecycle()
    val ledgerStats by viewModel.ledgerStats.collectAsStateWithLifecycle()
    val ledgerEvents by viewModel.ledgerEvents.collectAsStateWithLifecycle()
    val ledgerArchivedHistory by viewModel.ledgerArchivedHistory.collectAsStateWithLifecycle()
    var activeTab by rememberSaveable(currentUserId) { mutableStateOf(ForgeDestination.FORGE) }
    var museumInitialTab by rememberSaveable { mutableIntStateOf(0) }
    var askedNotificationPermission by rememberSaveable { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val pending = interactive.pendingOsIncidentNotification
        if (granted && pending != null) {
            BureauNotificationHelper.postIncidentNotification(context, pending)
        }
        if (pending != null) {
            viewModel.consumePendingOsNotification(pending.code)
        }
    }

    LaunchedEffect(Unit) {
        BureauNotificationHelper.ensureChannel(context)
    }

    LaunchedEffect(interactive.audioHapticsEnabled) {
        SoundHapticsEngine.enabled = interactive.audioHapticsEnabled
    }

    LaunchedEffect(interactive.pendingOsIncidentNotification, interactive.quietIncidentsEnabled) {
        val pending = interactive.pendingOsIncidentNotification ?: return@LaunchedEffect
        if (interactive.quietIncidentsEnabled) {
            viewModel.consumePendingOsNotification(pending.code)
            return@LaunchedEffect
        }
        if (BureauNotificationHelper.canPostNotifications(context)) {
            BureauNotificationHelper.postIncidentNotification(context, pending)
            viewModel.consumePendingOsNotification(pending.code)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !askedNotificationPermission) {
            askedNotificationPermission = true
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            viewModel.consumePendingOsNotification(pending.code)
        }
    }

    val isUnattestedSandbox = remember(context, isSandbox) {
        isSandbox || isUnattestedSandboxBuild(context)
    }

    if (activeTab == ForgeDestination.CODEX) {
        BackHandler {
            activeTab = ForgeDestination.FORGE
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideLayout = maxWidth >= 840.dp
        val isMediumLayout = maxWidth >= 600.dp

        val readyBackdropAccent = (streamState as? UniverseStreamState.Ready)?.let { ready ->
            val prog = remember(ready.elements, ready.recipes) {
                CosmicProgressionEvaluator.evaluate(ready.elements, ready.recipes)
            }
            val paradoxCount = ready.recipes.count { it.comboKey.contains("__${ForgeChamber.PARADOX.id}") }
            val uniqueCount = ready.elements.count { it.rarity == RarityTier.UNIQUE }
            EvolutionMetrics.evaluateWildTerritory(prog, paradoxCount, uniqueCount).let { wild ->
                if (wild.isWildTerritory) wild.auraShiftAccent else null
            }
        }
        val starfieldAccent = when {
            interactive.activeVisualAura != CrucibleVisualAura.STANDARD -> interactive.activeVisualAura.primaryAccent
            readyBackdropAccent != null -> readyBackdropAccent
            else -> interactive.selectedCondition.accent
        }
        CosmicStarfieldBackdrop(
            accentColor = starfieldAccent,
            modifier = Modifier.fillMaxSize()
        )

        when (val state = streamState) {
            UniverseStreamState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = MoltenGold)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Synchronizing cosmic archive...",
                            style = MaterialTheme.typography.bodyLarge,
                            color = NebulaMuted
                        )
                    }
                }
            }

            is UniverseStreamState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        color = CosmicSurface,
                        shape = MaterialTheme.shapes.large,
                        border = BorderStroke(1.dp, PlasmaRose.copy(alpha = 0.6f))
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Cosmic Sync Interrupted",
                                style = MaterialTheme.typography.titleLarge,
                                color = PlasmaRose
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = StarlightWhite
                            )
                        }
                    }
                }
            }

            is UniverseStreamState.Ready -> {
                if (!state.universe.bigBangTriggered) {
                    BigBangOnboardingScreen(
                        universeSeed = state.universe.universeSeed,
                        isTriggering = interactive.isTriggeringBigBang,
                        onTriggerBigBang = viewModel::triggerBigBang
                    )
                } else {
                    val uniqueCount = state.elements.count { it.rarity == RarityTier.UNIQUE }
                    val lensLabel = ThematicLens.fromId(state.universe.thematicLens).label
                    val activeIncidentCount = interactive.incidents.count { it.isActive }
                    val ghostStatus = remember(
                        state.elements,
                        state.recipes,
                        interactive.selectedSlots,
                        interactive.combineMode,
                        interactive.activeCatalyst,
                        interactive.activeChamber,
                        interactive.activeWorldSlug,
                        interactive.activeRoom
                    ) {
                        viewModel.computeGhostSlotStatus()
                    }

                    Scaffold(
                        containerColor = Color.Transparent,
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        topBar = {
                            ForgeTopBar(
                                discoveryCount = state.elements.size,
                                uniqueCount = uniqueCount,
                                lensLabel = lensLabel,
                                isSandbox = isSandbox,
                                novaWindowNumber = interactive.novaWindow.windowNumber,
                                activeIncidentCount = activeIncidentCount,
                                onOpenPacket = { viewModel.setPacketSheetVisible(true) },
                                onOpenMuseum = {
                                    museumInitialTab = 0
                                    viewModel.setMuseumSheetVisible(true)
                                },
                                onOpenSqlLedger = { viewModel.setSqlLedgerVisible(true) },
                                onOpenLens = { viewModel.setCosmicLensSheetVisible(true) },
                                onOpenNova = { viewModel.setCompanionSheetVisible(true) }
                            )
                        },
                        bottomBar = {
                            if (!isMediumLayout && !isWideLayout) {
                                NavigationBar(
                                    containerColor = CosmicSurface.copy(alpha = 0.96f),
                                    contentColor = StarlightWhite,
                                    modifier = Modifier.navigationBarsPadding()
                                ) {
                                    NavigationBarItem(
                                        selected = activeTab == ForgeDestination.FORGE,
                                        onClick = { activeTab = ForgeDestination.FORGE },
                                        icon = {
                                            Icon(Icons.Filled.Science, contentDescription = "Forge")
                                        },
                                        label = { Text(stringResource(id = R.string.nav_forge)) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = VoidObsidian,
                                            selectedTextColor = MoltenGold,
                                            indicatorColor = MoltenGold,
                                            unselectedIconColor = NebulaMuted,
                                            unselectedTextColor = NebulaMuted
                                        ),
                                        modifier = Modifier.testTag("nav_forge_tab")
                                    )
                                    NavigationBarItem(
                                        selected = activeTab == ForgeDestination.CODEX,
                                        onClick = { activeTab = ForgeDestination.CODEX },
                                        icon = {
                                            Icon(Icons.Filled.Book, contentDescription = "Codex")
                                        },
                                        label = {
                                            Text("${stringResource(id = R.string.nav_codex)} (${state.elements.size})")
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = VoidObsidian,
                                            selectedTextColor = IonCyan,
                                            indicatorColor = IonCyan,
                                            unselectedIconColor = NebulaMuted,
                                            unselectedTextColor = NebulaMuted
                                        ),
                                        modifier = Modifier.testTag("nav_codex_tab")
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            if (isMediumLayout && !isWideLayout) {
                                NavigationRail(
                                    containerColor = CosmicSurface.copy(alpha = 0.92f),
                                    contentColor = StarlightWhite
                                ) {
                                    NavigationRailItem(
                                        selected = activeTab == ForgeDestination.FORGE,
                                        onClick = { activeTab = ForgeDestination.FORGE },
                                        icon = { Icon(Icons.Filled.Science, contentDescription = "Forge") },
                                        label = { Text(stringResource(id = R.string.nav_forge)) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = VoidObsidian,
                                            indicatorColor = MoltenGold,
                                            unselectedIconColor = NebulaMuted
                                        )
                                    )
                                    NavigationRailItem(
                                        selected = activeTab == ForgeDestination.CODEX,
                                        onClick = { activeTab = ForgeDestination.CODEX },
                                        icon = { Icon(Icons.Filled.Book, contentDescription = "Codex") },
                                        label = { Text(stringResource(id = R.string.nav_codex)) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = VoidObsidian,
                                            indicatorColor = IonCyan,
                                            unselectedIconColor = NebulaMuted
                                        )
                                    )
                                }
                                VerticalDivider(color = CosmicOutline)
                            }

                            if (isWideLayout) {
                                // Dual-Pane Supporting Layout on Expanded Tablets
                                ForgeWorkspaceScreen(
                                    universe = state.universe,
                                    elements = state.elements,
                                    recipes = state.recipes,
                                    interactive = interactive,
                                    isUnattestedSandbox = isUnattestedSandbox,
                                    ghostSlotStatus = ghostStatus,
                                    onSelectRoom = viewModel::selectRoom,
                                    onSelectChamber = viewModel::selectChamber,
                                    onSelectActiveWorld = viewModel::selectActiveWorld,
                                    onActivatePlanetAndSwitchToCiv = viewModel::activatePlanetAndSwitchToCiv,
                                    onSelectTrayScaleFilter = viewModel::selectTrayScaleFilter,
                                    onSelectTagFilter = viewModel::selectTagFilter,
                                    onToggleTraySortOrder = viewModel::toggleTraySortOrder,
                                    onSparkRandomCombo = viewModel::sparkRandomCombo,
                                    onSetCombineMode = viewModel::setCombineMode,
                                    onSelectCondition = viewModel::selectCondition,
                                    onSelectRoomCatalyst = viewModel::selectRoomCatalyst,
                                    onToggleChainReact = viewModel::toggleChainReact,
                                    onDockElement = viewModel::dockElement,
                                    onDockElementToSlot = viewModel::dockElementToSlot,
                                    onDockCorner = { corner -> viewModel.dockCornerAnchor(corner) },
                                    onClearSlot = viewModel::clearSlot,
                                    onClearAllSlots = viewModel::clearAllSlots,
                                    onSynthesize = viewModel::synthesize,
                                    onDismissOutcome = viewModel::dismissOutcome,
                                    onDismissError = viewModel::dismissError,
                                    onSearchChanged = viewModel::updateSearchQuery,
                                    onInspectElement = viewModel::openItemDossier,
                                    onOpenCompanion = { viewModel.setCompanionSheetVisible(true) },
                                    onOpenHistoryWall = { viewModel.setHistoryWallVisible(true) },
                                    onOpenWorkbench = { viewModel.openWorkbench() },
                                    onOpenBureauDossier = { viewModel.setBureauDossierVisible(true) },
                                    onOpenCoinDialog = viewModel::openCoinDialog,
                                    onDismissNovaAlert = viewModel::dismissNovaAlert,
                                    onToggleTelemetryDrawer = viewModel::toggleTelemetryDrawer,
                                    onToggleAudioHaptics = viewModel::setAudioHapticsEnabled,
                                    onToggleQuietIncidents = viewModel::setQuietIncidentsEnabled,
                                    onEquipPhilosophicalRelic = viewModel::equipPhilosophicalRelic,
                                    onCommissionSystem = { viewModel.commissionCurrentSolarSystem() },
                                    onToggleDossierProbeArmed = viewModel::toggleDossierProbeArmed,
                                    onOpenItemDossier = viewModel::openItemDossier,
                                    onToggleStarElement = viewModel::toggleStarElement,
                                    onSelectTrayBucket = viewModel::selectTrayBucket,
                                    onSelectDynamicTopicTag = viewModel::selectDynamicTopicTag,
                                    onRunWhatIfPreview = viewModel::runWhatIfPreview,
                                    onDismissWhatIfPreview = viewModel::dismissWhatIfPreview,
                                    onDismissIncidentBanner = viewModel::dismissIncidentBanner,
                                    onOpenMuseumIncidents = {
                                        museumInitialTab = 3
                                        viewModel.setMuseumSheetVisible(true)
                                    },
                                    modifier = Modifier
                                        .weight(1.15f)
                                        .fillMaxHeight()
                                )
                                VerticalDivider(color = CosmicOutline)
                                CodexScreen(
                                    elements = state.elements,
                                    recipes = state.recipes,
                                    interactive = interactive,
                                    onSearchChanged = viewModel::updateSearchQuery,
                                    onSelectRarity = viewModel::selectRarityFilter,
                                    onSelectScale = viewModel::selectScaleFilter,
                                    onSelectTag = viewModel::selectTagFilter,
                                    onClearAllFilters = viewModel::clearCodexFilters,
                                    onToggleSortOrder = viewModel::toggleCodexSortOrder,
                                    onInspectElement = { el -> if (el != null) viewModel.openItemDossier(el) else viewModel.inspectElement(null) },
                                    onDockToForge = viewModel::dockElement,
                                    onOpenHistoryWall = { viewModel.setHistoryWallVisible(true) },
                                    onUseRelicInCrucible = viewModel::dockAchievementRelic,
                                    onOpenWorkbenchWithRelic = { relic -> viewModel.openWorkbench(relic = relic) },
                                    onOpenWorkbenchWithElement = { el -> viewModel.openWorkbench(baseElement = el) },
                                    onToggleTimelineMode = viewModel::setCodexTimelineMode,
                                    onLoadRecipeIntoCrucible = viewModel::loadRecipeIntoCrucible,
                                    onOpenCoinDialog = viewModel::openCoinDialog,
                                    modifier = Modifier
                                        .weight(0.85f)
                                        .fillMaxHeight()
                                )
                            } else {
                                when (activeTab) {
                                    ForgeDestination.FORGE -> {
                                        ForgeWorkspaceScreen(
                                            universe = state.universe,
                                            elements = state.elements,
                                            recipes = state.recipes,
                                            interactive = interactive,
                                            isUnattestedSandbox = isUnattestedSandbox,
                                            ghostSlotStatus = ghostStatus,
                                            onSelectRoom = viewModel::selectRoom,
                                            onSelectChamber = viewModel::selectChamber,
                                            onSelectActiveWorld = viewModel::selectActiveWorld,
                                            onActivatePlanetAndSwitchToCiv = viewModel::activatePlanetAndSwitchToCiv,
                                            onSelectTrayScaleFilter = viewModel::selectTrayScaleFilter,
                                            onSelectTagFilter = viewModel::selectTagFilter,
                                            onToggleTraySortOrder = viewModel::toggleTraySortOrder,
                                            onSparkRandomCombo = viewModel::sparkRandomCombo,
                                            onSetCombineMode = viewModel::setCombineMode,
                                            onSelectCondition = viewModel::selectCondition,
                                            onSelectRoomCatalyst = viewModel::selectRoomCatalyst,
                                            onToggleChainReact = viewModel::toggleChainReact,
                                            onDockElement = viewModel::dockElement,
                                            onDockElementToSlot = viewModel::dockElementToSlot,
                                            onDockCorner = { corner -> viewModel.dockCornerAnchor(corner) },
                                            onClearSlot = viewModel::clearSlot,
                                            onClearAllSlots = viewModel::clearAllSlots,
                                            onSynthesize = viewModel::synthesize,
                                            onDismissOutcome = viewModel::dismissOutcome,
                                            onDismissError = viewModel::dismissError,
                                            onSearchChanged = viewModel::updateSearchQuery,
                                            onInspectElement = viewModel::openItemDossier,
                                            onOpenCompanion = { viewModel.setCompanionSheetVisible(true) },
                                            onOpenHistoryWall = { viewModel.setHistoryWallVisible(true) },
                                            onOpenWorkbench = { viewModel.openWorkbench() },
                                            onOpenBureauDossier = { viewModel.setBureauDossierVisible(true) },
                                            onOpenCoinDialog = viewModel::openCoinDialog,
                                            onDismissNovaAlert = viewModel::dismissNovaAlert,
                                            onToggleTelemetryDrawer = viewModel::toggleTelemetryDrawer,
                                            onToggleAudioHaptics = viewModel::setAudioHapticsEnabled,
                                            onToggleQuietIncidents = viewModel::setQuietIncidentsEnabled,
                                            onEquipPhilosophicalRelic = viewModel::equipPhilosophicalRelic,
                                            onCommissionSystem = { viewModel.commissionCurrentSolarSystem() },
                                            onToggleDossierProbeArmed = viewModel::toggleDossierProbeArmed,
                                            onOpenItemDossier = viewModel::openItemDossier,
                                            onToggleStarElement = viewModel::toggleStarElement,
                                            onSelectTrayBucket = viewModel::selectTrayBucket,
                                            onSelectDynamicTopicTag = viewModel::selectDynamicTopicTag,
                                            onRunWhatIfPreview = viewModel::runWhatIfPreview,
                                            onDismissWhatIfPreview = viewModel::dismissWhatIfPreview,
                                            onDismissIncidentBanner = viewModel::dismissIncidentBanner,
                                            onOpenMuseumIncidents = {
                                                museumInitialTab = 3
                                                viewModel.setMuseumSheetVisible(true)
                                            },
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }

                                    ForgeDestination.CODEX -> {
                                        CodexScreen(
                                            elements = state.elements,
                                            recipes = state.recipes,
                                            interactive = interactive,
                                            onSearchChanged = viewModel::updateSearchQuery,
                                            onSelectRarity = viewModel::selectRarityFilter,
                                            onSelectScale = viewModel::selectScaleFilter,
                                            onSelectTag = viewModel::selectTagFilter,
                                            onClearAllFilters = viewModel::clearCodexFilters,
                                            onToggleSortOrder = viewModel::toggleCodexSortOrder,
                                            onInspectElement = { el -> if (el != null) viewModel.openItemDossier(el) else viewModel.inspectElement(null) },
                                            onDockToForge = { el ->
                                                viewModel.dockElement(el)
                                                activeTab = ForgeDestination.FORGE
                                            },
                                            onOpenHistoryWall = { viewModel.setHistoryWallVisible(true) },
                                            onUseRelicInCrucible = { relic ->
                                                viewModel.dockAchievementRelic(relic)
                                                activeTab = ForgeDestination.FORGE
                                            },
                                            onOpenWorkbenchWithRelic = { relic ->
                                                viewModel.openWorkbench(relic = relic)
                                                activeTab = ForgeDestination.FORGE
                                            },
                                            onOpenWorkbenchWithElement = { el ->
                                                viewModel.openWorkbench(baseElement = el)
                                                activeTab = ForgeDestination.FORGE
                                            },
                                            onToggleTimelineMode = viewModel::setCodexTimelineMode,
                                            onLoadRecipeIntoCrucible = { recipe ->
                                                viewModel.loadRecipeIntoCrucible(recipe)
                                                activeTab = ForgeDestination.FORGE
                                            },
                                            onOpenCoinDialog = viewModel::openCoinDialog,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (interactive.showCosmicLensSheet) {
                        CosmicLensSheet(
                            universe = state.universe,
                            elements = state.elements,
                            isSaving = interactive.isSavingLens,
                            isSandbox = isSandbox,
                            onSave = viewModel::saveCosmicLens,
                            onDismiss = { viewModel.setCosmicLensSheetVisible(false) },
                            onSignOut = {
                                viewModel.setCosmicLensSheetVisible(false)
                                if (isSandbox) {
                                    onExitSandbox()
                                } else {
                                    signOutUser(credentialManager, scope)
                                }
                            }
                        )
                    }

                    if (interactive.showCompanionSheet) {
                        CompanionSheet(
                            isThinking = interactive.isCompanionThinking,
                            response = interactive.companionResponse,
                            errorMessage = interactive.companionError,
                            windowState = interactive.novaWindow,
                            onAsk = viewModel::askCompanion,
                            onRotateWindow = viewModel::rotateNovaWindowManually,
                            onLoadSuggestion = viewModel::loadSuggestedCombo,
                            onDismiss = { viewModel.setCompanionSheetVisible(false) }
                        )
                    }

                    if (interactive.showSqlLedgerSheet) {
                        val elementsBySlug = remember(state.elements) {
                            state.elements.associate { it.element.slug to it.element }
                        }
                        SqlLedgerSheet(
                            stats = ledgerStats,
                            events = ledgerEvents,
                            archivedHistory = ledgerArchivedHistory,
                            sortMode = interactive.ledgerSortMode,
                            elementsBySlug = elementsBySlug,
                            onSelectSortMode = viewModel::setLedgerSortMode,
                            onDockElement = { el ->
                                viewModel.dockElement(el)
                                activeTab = ForgeDestination.FORGE
                            },
                            onDismiss = { viewModel.setSqlLedgerVisible(false) }
                        )
                    }

                    interactive.coiningTarget?.let { target ->
                        CoinElementDialog(
                            target = target,
                            isSaving = interactive.isCoiningElement,
                            onConfirm = { newName ->
                                viewModel.renameDiscoveredElement(target, newName)
                            },
                            onDismiss = viewModel::dismissCoinDialog
                        )
                    }

                    if (interactive.showHistoryWallSheet) {
                        val wallEval = remember(state.elements, state.recipes, interactive.latestOutcome, interactive.inspectedElement) {
                            EvolutionMetrics.evaluateEvolution(
                                elements = state.elements,
                                recipes = state.recipes,
                                highlightedElement = interactive.inspectedElement ?: interactive.latestOutcome?.primary
                            )
                        }
                        HistoryWallBottomSheet(
                            evaluation = wallEval,
                            onDismiss = { viewModel.setHistoryWallVisible(false) }
                        )
                    }

                    if (interactive.showWorkbenchSheet) {
                        val wallEval = remember(state.elements, state.recipes, interactive.latestOutcome) {
                            EvolutionMetrics.evaluateEvolution(
                                elements = state.elements,
                                recipes = state.recipes,
                                highlightedElement = interactive.latestOutcome?.primary
                            )
                        }
                        val achievements = remember(state.elements, state.recipes, wallEval, interactive.dynamicAchievements) {
                            interactive.dynamicAchievements.map { it.toDiscoveryAchievement() } +
                                EvolutionMetrics.evaluateAchievements(state.elements, state.recipes, wallEval)
                        }
                        WorkbenchSheet(
                            elements = state.elements,
                            achievements = achievements,
                            selectedBase = interactive.workbenchBaseElement,
                            selectedRelic = interactive.workbenchSelectedRelic,
                            isSynthesizing = interactive.isSynthesizing,
                            onSelectBase = viewModel::selectWorkbenchBase,
                            onSelectRelic = viewModel::selectWorkbenchRelic,
                            onCraftUpgrade = viewModel::craftOnWorkbench,
                            onDismiss = viewModel::closeWorkbench
                        )
                    }

                    if (interactive.showBureauDossierSheet) {
                        val wallEval = remember(state.elements, state.recipes, interactive.latestOutcome) {
                            EvolutionMetrics.evaluateEvolution(
                                elements = state.elements,
                                recipes = state.recipes,
                                highlightedElement = interactive.latestOutcome?.primary
                            )
                        }
                        val baseAchievements = remember(state.elements, state.recipes, wallEval) {
                            EvolutionMetrics.evaluateAchievements(state.elements, state.recipes, wallEval)
                        }
                        val clearanceRank = remember(state.elements, state.recipes, baseAchievements, interactive.dynamicAchievements, wallEval) {
                            BureauDossierEvaluator.evaluateClearanceRank(
                                elements = state.elements,
                                recipes = state.recipes,
                                achievements = baseAchievements,
                                dynamicAchievements = interactive.dynamicAchievements,
                                kardashev = wallEval
                            )
                        }
                        val dossierEntries = remember(clearanceRank, baseAchievements, state.universe.universeSeed) {
                            BureauDossierEvaluator.evaluateDossierEntries(
                                clearance = clearanceRank,
                                achievements = baseAchievements,
                                universeSeed = state.universe.universeSeed
                            )
                        }
                        val unlockedEggs = remember(baseAchievements) {
                            baseAchievements.filter { it.isEasterEgg && it.unlocked }.map { it.id }.toSet()
                        }
                        BureauDossierSheet(
                            clearance = clearanceRank,
                            dossierEntries = dossierEntries,
                            activeAura = interactive.activeVisualAura,
                            unlockedEasterEggIds = unlockedEggs,
                            dynamicAchievementCount = interactive.dynamicAchievements.size,
                            onSelectAura = viewModel::selectVisualAura,
                            onDismiss = { viewModel.setBureauDossierVisible(false) }
                        )
                    }

                    interactive.activeDossierItem?.let { blurb ->
                        ItemDossierSheet(
                            blurb = blurb,
                            isStarred = blurb.element.element.slug in interactive.starredSlugs,
                            isGeneratingScp = interactive.isGeneratingScpFile,
                            onDismiss = viewModel::dismissItemDossier,
                            onToggleStar = viewModel::toggleStarElement,
                            onDock = { el ->
                                viewModel.dockElement(el)
                                activeTab = ForgeDestination.FORGE
                            },
                            onCoin = viewModel::openCoinDialog,
                            onSharePostcard = { el ->
                                val res = PostcardShareHelper.shareElementPostcard(
                                    context = context,
                                    enriched = el,
                                    explorerName = currentDisplayName
                                )
                                if (res.isFailure) {
                                    Toast.makeText(context, "Unable to export Lineage Postcard.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            onCommissionScpFile = viewModel::commissionScpFieldFile
                        )
                    }

                    if (interactive.showPacketSheet) {
                        val progression = remember(state.elements, state.recipes) {
                            CosmicProgressionEvaluator.evaluate(state.elements, state.recipes)
                        }
                        val relicsCount = remember(state.elements) {
                            PhilosophicalRelicEvaluator.availableRelics(state.elements).size
                        }
                        BureauPacketSheet(
                            progression = progression,
                            philosophicalRelicsCount = relicsCount,
                            commissionedSystemsCount = interactive.commissionedSystems.size,
                            incidentsSeenCount = interactive.incidents.count { it.isActive || it.isResolved },
                            onDismiss = { viewModel.setPacketSheetVisible(false) }
                        )
                    }

                    if (interactive.showMuseumSheet) {
                        val progression = remember(state.elements, state.recipes) {
                            CosmicProgressionEvaluator.evaluate(state.elements, state.recipes)
                        }
                        val cradleState = remember(state.elements, progression) {
                            CivilizationCradleEvaluator.evaluate(state.elements, progression)
                        }
                        CosmicMuseumSheet(
                            elements = state.elements,
                            commissionedSystems = interactive.commissionedSystems,
                            cradleState = cradleState,
                            incidents = interactive.incidents,
                            completedBounties = interactive.completedBounties,
                            quietIncidentsEnabled = interactive.quietIncidentsEnabled,
                            initialTab = museumInitialTab,
                            onToggleQuietIncidents = viewModel::setQuietIncidentsEnabled,
                            onInspectElement = { el ->
                                viewModel.setMuseumSheetVisible(false)
                                viewModel.openItemDossier(el)
                            },
                            onShareElementPostcard = { el ->
                                val res = PostcardShareHelper.shareElementPostcard(
                                    context = context,
                                    enriched = el,
                                    explorerName = currentDisplayName
                                )
                                if (res.isFailure) {
                                    Toast.makeText(context, "Unable to share trophy postcard.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            onShareSystemPostcard = { sys ->
                                val res = PostcardShareHelper.shareStarSystemPostcard(
                                    context = context,
                                    system = sys,
                                    explorerName = currentDisplayName
                                )
                                if (res.isFailure) {
                                    Toast.makeText(context, "Unable to share star chart postcard.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            onJumpToRoomCatalyst = { room, catalyst ->
                                viewModel.selectRoom(room)
                                viewModel.selectRoomCatalyst(catalyst)
                                activeTab = ForgeDestination.FORGE
                            },
                            onDismiss = { viewModel.setMuseumSheetVisible(false) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ForgeTopBar(
    discoveryCount: Int,
    uniqueCount: Int,
    lensLabel: String,
    isSandbox: Boolean,
    novaWindowNumber: Int,
    activeIncidentCount: Int,
    onOpenPacket: () -> Unit,
    onOpenMuseum: () -> Unit,
    onOpenSqlLedger: () -> Unit,
    onOpenLens: () -> Unit,
    onOpenNova: () -> Unit
) {
    Surface(
        color = CosmicSurface.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, CosmicOutline.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(modifier = Modifier.widthIn(min = 110.dp)) {
                Text(
                    text = stringResource(id = R.string.app_name),
                    style = MaterialTheme.typography.titleMedium,
                    color = StarlightWhite,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = buildString {
                        append("$discoveryCount items • $uniqueCount Unique")
                        if (isSandbox) append(" • Sandbox")
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = if (uniqueCount > 0) RarityUniqueColor else IonCyan
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = IonCyan.copy(alpha = 0.14f),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, IonCyan.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onOpenPacket)
                        .testTag("top_packet_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MenuBook,
                            contentDescription = "Open Bureau Packet Guide",
                            tint = IonCyan,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Packet?",
                            style = MaterialTheme.typography.labelSmall,
                            color = IonCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                val museumAccent = if (activeIncidentCount > 0) PlasmaRose else MoltenGold
                Surface(
                    color = museumAccent.copy(alpha = 0.14f),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, museumAccent.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onOpenMuseum)
                        .testTag("top_museum_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Museum,
                            contentDescription = "Open Cosmic Museum",
                            tint = museumAccent,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (activeIncidentCount > 0) "Museum ($activeIncidentCount)" else "Museum",
                            style = MaterialTheme.typography.labelSmall,
                            color = museumAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Surface(
                    color = EmeraldNebula.copy(alpha = 0.14f),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, EmeraldNebula.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onOpenSqlLedger)
                        .testTag("top_sql_ledger_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.History,
                            contentDescription = "Open History & Telemetry",
                            tint = EmeraldNebula,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "History",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldNebula,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Surface(
                    color = CosmicSurfaceElevated,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, AstralViolet.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onOpenLens)
                        .testTag("cosmic_lens_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = "Open Cosmic Lens",
                            tint = AstralViolet,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = lensLabel.substringBefore(" "),
                            style = MaterialTheme.typography.labelSmall,
                            color = AstralViolet,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Always-accessible Nova button pinned in top-right corner across all screens
                Surface(
                    color = IonCyan.copy(alpha = 0.2f),
                    shape = CircleShape,
                    border = BorderStroke(1.4.dp, IonCyan.copy(alpha = 0.85f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onOpenNova)
                        .testTag("top_nova_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = "Open Nova Companion",
                            tint = IonCyan,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (novaWindowNumber > 1) "Nova#$novaWindowNumber" else "Nova",
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = StarlightWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CoinElementDialog(
    target: EnrichedElement,
    isSaving: Boolean,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var draftName by remember(target.element.slug) { mutableStateOf(target.element.name) }
    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        containerColor = CosmicSurface,
        titleContentColor = StarlightWhite,
        textContentColor = StarlightWhite,
        title = {
            Text(
                text = "Coin Mythical Concept",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "You forged a brand-new uncharted phenomenon (${target.element.emoji} ${target.element.name})! Give it an official coined name in your cosmic Codex.",
                    style = MaterialTheme.typography.bodySmall,
                    color = NebulaMuted
                )
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { if (it.length <= 48) draftName = it },
                    singleLine = true,
                    label = { Text("Discovery Name") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MoltenGold,
                        unfocusedBorderColor = CosmicOutline,
                        focusedContainerColor = CosmicSurfaceElevated,
                        unfocusedContainerColor = CosmicSurfaceElevated,
                        focusedTextColor = StarlightWhite,
                        unfocusedTextColor = StarlightWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("coin_name_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(draftName) },
                enabled = draftName.isNotBlank() && !isSaving,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MoltenGold,
                    contentColor = VoidObsidian
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("coin_name_confirm")
            ) {
                Text(if (isSaving) "Saving..." else "Save Name", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSaving,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text("Cancel", color = NebulaMuted)
            }
        }
    )
}
