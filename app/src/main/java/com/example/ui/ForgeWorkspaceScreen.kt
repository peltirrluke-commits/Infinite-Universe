package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import com.example.R
import com.example.model.BureauDossierEvaluator
import com.example.model.CivilizationCradleEvaluator
import com.example.model.ClearanceRank
import com.example.model.CodexOrganizer
import com.example.model.CombineMode
import com.example.model.CornerAnchor
import com.example.model.CosmicProgressionEvaluator
import com.example.model.CraftRecipe
import com.example.model.DiscoveredElement
import com.example.model.EnrichedElement
import com.example.model.EvolutionMetrics
import com.example.model.ForgeChamber
import com.example.model.ForgeCondition
import com.example.model.ForgeWorlds
import com.example.model.GhostSlotStatus
import com.example.model.IndexedDiscovery
import com.example.model.InterplanetaryStatus
import com.example.model.PhilosophicalRelicEvaluator
import com.example.model.ProgressionSnapshot
import com.example.model.RarityTier
import com.example.model.ReactionAnimationType
import com.example.model.ReactionOutcome
import com.example.model.RoomCatalyst
import com.example.model.ScaleTier
import com.example.model.SolarSystemEvaluator
import com.example.model.TrayBucket
import com.example.model.UserUniverse
import com.example.model.WorldProfile
import com.example.platform.SoundHapticsEngine
import com.example.ui.theme.AstralViolet
import com.example.ui.theme.CosmicOutline
import com.example.ui.theme.CosmicOutlineBright
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceElevated
import com.example.ui.theme.EmeraldNebula
import com.example.ui.theme.IonCyan
import com.example.ui.theme.MoltenGold
import com.example.ui.theme.NebulaMuted
import com.example.ui.theme.PlasmaRose
import com.example.ui.theme.RarityUniqueColor
import com.example.ui.theme.ScaleCivilizationColor
import com.example.ui.theme.ScalePlanetColor
import com.example.ui.theme.StarlightWhite
import com.example.ui.theme.VoidObsidian
import kotlin.math.roundToInt

import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import com.example.model.ForgeRoom
import com.example.ui.theme.FirstDiscoveryGold
import com.example.ui.theme.MythicalPurple
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ForgeWorkspaceScreen(
    universe: UserUniverse,
    elements: List<EnrichedElement>,
    recipes: List<CraftRecipe> = emptyList(),
    interactive: ForgeInteractiveState,
    isUnattestedSandbox: Boolean = false,
    ghostSlotStatus: GhostSlotStatus = GhostSlotStatus.EMPTY,
    onSelectRoom: (ForgeRoom) -> Unit = {},
    onSelectChamber: (ForgeChamber) -> Unit,
    onSelectActiveWorld: (String) -> Unit,
    onActivatePlanetAndSwitchToCiv: (DiscoveredElement) -> Unit,
    onSelectTrayScaleFilter: (ScaleTier?) -> Unit,
    onSelectTagFilter: (String?) -> Unit,
    onToggleTraySortOrder: () -> Unit,
    onSparkRandomCombo: () -> Unit,
    onSetCombineMode: (CombineMode) -> Unit,
    onSelectCondition: (ForgeCondition) -> Unit,
    onSelectRoomCatalyst: (RoomCatalyst) -> Unit = {},
    onToggleChainReact: () -> Unit,
    onDockElement: (DiscoveredElement) -> Unit,
    onDockElementToSlot: (DiscoveredElement, Int?) -> Unit,
    onDockCorner: (CornerAnchor) -> Unit,
    onClearSlot: (Int) -> Unit,
    onClearAllSlots: () -> Unit,
    onSynthesize: (Boolean) -> Unit,
    onDismissOutcome: () -> Unit,
    onDismissError: () -> Unit,
    onSearchChanged: (String) -> Unit,
    onInspectElement: (EnrichedElement) -> Unit,
    onOpenCompanion: () -> Unit,
    onOpenHistoryWall: () -> Unit = {},
    onOpenWorkbench: () -> Unit = {},
    onOpenBureauDossier: () -> Unit = {},
    onOpenCoinDialog: (EnrichedElement) -> Unit = {},
    onDismissNovaAlert: () -> Unit = {},
    onToggleTelemetryDrawer: () -> Unit = {},
    onToggleAudioHaptics: (Boolean) -> Unit = {},
    onToggleQuietIncidents: (Boolean) -> Unit = {},
    onEquipPhilosophicalRelic: (String?) -> Unit = {},
    onCommissionSystem: () -> Unit = {},
    onToggleDossierProbeArmed: () -> Unit = {},
    onOpenItemDossier: (EnrichedElement) -> Unit = {},
    onToggleStarElement: (String) -> Unit = {},
    onSelectTrayBucket: (TrayBucket) -> Unit = {},
    onSelectDynamicTopicTag: (String?) -> Unit = {},
    onRunWhatIfPreview: () -> Unit = {},
    onDismissWhatIfPreview: () -> Unit = {},
    onDismissIncidentBanner: () -> Unit = {},
    onOpenMuseumIncidents: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val filledCount = interactive.selectedSlots.count { it != null }
    val readyToForge = filledCount == interactive.combineMode.slotCount && !interactive.isSynthesizing
    val availableWorlds = remember(elements) { ForgeWorlds.availableWorlds(elements) }
    val activeWorld = remember(availableWorlds, interactive.activeWorldSlug) {
        availableWorlds.firstOrNull { it.slug == interactive.activeWorldSlug } ?: ForgeWorlds.DEFAULT_WORLD
    }
    val checkpointStatus = remember(elements) { ForgeWorlds.evaluateCheckpoint(elements) }
    val progression = remember(elements, recipes) { CosmicProgressionEvaluator.evaluate(elements, recipes) }
    val excludedSolarSlugs = remember(interactive.commissionedSystems) {
        interactive.commissionedSystems.flatMap { it.archivedSlugs }.toSet()
    }
    val activeSolarState = remember(elements, excludedSolarSlugs) {
        SolarSystemEvaluator.evaluate(elements, excludedSolarSlugs)
    }
    val cradleState = remember(elements, progression) {
        CivilizationCradleEvaluator.evaluate(elements, progression)
    }
    val availableRelics = remember(elements) {
        PhilosophicalRelicEvaluator.availableRelics(elements)
    }
    val conceptCount = remember(elements) {
        elements.count { PhilosophicalRelicEvaluator.isAbstractConcept(it.element) }
    }
    val kardashevEval = remember(elements, recipes, interactive.latestOutcome, progression) {
        EvolutionMetrics.evaluateEvolution(
            elements = elements,
            recipes = recipes,
            highlightedElement = interactive.latestOutcome?.primary,
            progression = progression
        )
    }
    val clearanceRank = remember(elements, recipes, kardashevEval, interactive.dynamicAchievements) {
        val ach = EvolutionMetrics.evaluateAchievements(elements, recipes, kardashevEval)
        BureauDossierEvaluator.evaluateClearanceRank(
            elements = elements,
            recipes = recipes,
            achievements = ach,
            dynamicAchievements = interactive.dynamicAchievements,
            kardashev = kardashevEval
        )
    }
    val wildTelemetry = remember(progression, recipes, elements, clearanceRank.level) {
        val paradoxCount = recipes.count { it.comboKey.contains("__${ForgeChamber.PARADOX.id}") }
        val uniqueCount = elements.count { it.rarity == RarityTier.UNIQUE }
        EvolutionMetrics.evaluateWildTerritory(
            progression = progression,
            paradoxCount = paradoxCount,
            uniqueCount = uniqueCount,
            clearanceLevel = clearanceRank.level
        )
    }
    val dockedReactants = remember(interactive.selectedSlots) {
        interactive.selectedSlots.filterNotNull()
    }
    val improbabilityMetrics = remember(
        elements,
        progression,
        dockedReactants,
        interactive.selectedCondition,
        interactive.activeChamber,
        interactive.activeRoom,
        recipes,
        universe.coinedCount,
        interactive.improbabilitySpikePercent
    ) {
        val paradoxCount = recipes.count { it.comboKey.contains("__${ForgeChamber.PARADOX.id}") }
        val uniqueCount = elements.count { it.rarity == RarityTier.UNIQUE }
        EvolutionMetrics.evaluateImprobability(
            elements = elements,
            progression = progression,
            dockedReactants = dockedReactants,
            condition = interactive.selectedCondition,
            chamber = interactive.activeChamber,
            room = interactive.activeRoom,
            paradoxCount = paradoxCount,
            uniqueCount = uniqueCount,
            coinedCount = universe.coinedCount.toInt(),
            spikePercent = interactive.improbabilitySpikePercent
        )
    }

    val roomPagerState = rememberPagerState(initialPage = interactive.activeRoom.ordinal) {
        ForgeRoom.entries.size
    }
    val roomScope = rememberCoroutineScope()
    LaunchedEffect(interactive.activeRoom) {
        if (roomPagerState.currentPage != interactive.activeRoom.ordinal) {
            roomPagerState.animateScrollToPage(interactive.activeRoom.ordinal)
        }
    }
    LaunchedEffect(roomPagerState.settledPage) {
        val targetRoom = ForgeRoom.entries[roomPagerState.settledPage]
        if (targetRoom != interactive.activeRoom) {
            if (progression.isRoomUnlocked(targetRoom)) {
                onSelectRoom(targetRoom)
            } else {
                onSelectRoom(targetRoom)
                roomPagerState.animateScrollToPage(interactive.activeRoom.ordinal)
            }
        }
    }

    var rootPositionInRoot by remember { mutableStateOf(Offset.Zero) }
    var canvasBoundsInRoot by remember { mutableStateOf<Rect?>(null) }
    var outcomeCardBoundsInRoot by remember { mutableStateOf<Rect?>(null) }
    val slotBoundsInRoot = remember { mutableStateMapOf<Int, Rect>() }
    val trayBoundsInRoot = remember { mutableStateMapOf<String, Rect>() }
    var draggedElement by remember { mutableStateOf<DiscoveredElement?>(null) }
    var dragPointerInRoot by remember { mutableStateOf(Offset.Zero) }
    var isDraggingDossierProbe by remember { mutableStateOf(false) }

    val hoveredSlotIndex = remember(draggedElement, isDraggingDossierProbe, dragPointerInRoot, interactive.combineMode) {
        if (draggedElement == null && !isDraggingDossierProbe) {
            null
        } else {
            slotBoundsInRoot.entries
                .firstOrNull { (idx, rect) -> idx < interactive.combineMode.slotCount && rect.contains(dragPointerInRoot) }
                ?.key
        }
    }
    val isDropTargetActive = draggedElement != null && canvasBoundsInRoot?.contains(dragPointerInRoot) == true

    fun completeDrag() {
        val el = draggedElement
        if (el != null) {
            when {
                hoveredSlotIndex != null -> {
                    SoundHapticsEngine.playDockClick()
                    if (interactive.audioHapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onDockElementToSlot(el, hoveredSlotIndex)
                }
                isDropTargetActive -> {
                    SoundHapticsEngine.playDockClick()
                    if (interactive.audioHapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onDockElementToSlot(el, null)
                }
            }
        }
        draggedElement = null
    }

    fun completeDossierProbeDrag() {
        if (isDraggingDossierProbe) {
            val hitSlotIdx = hoveredSlotIndex
            val hitSlotEl = hitSlotIdx?.let { interactive.selectedSlots.getOrNull(it) }
            val hitOutcome = interactive.latestOutcome?.takeIf {
                outcomeCardBoundsInRoot?.contains(dragPointerInRoot) == true
            }?.primary
            val hitTraySlug = trayBoundsInRoot.entries.firstOrNull { (_, rect) ->
                rect.contains(dragPointerInRoot)
            }?.key
            val targetEnriched = when {
                hitSlotEl != null -> elements.firstOrNull { it.element.slug == hitSlotEl.slug }
                    ?: EnrichedElement(hitSlotEl, null, RarityTier.COMMON)
                hitOutcome != null -> hitOutcome
                hitTraySlug != null -> elements.firstOrNull { it.element.slug == hitTraySlug }
                else -> null
            }
            if (targetEnriched != null) {
                if (interactive.audioHapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onOpenItemDossier(targetEnriched)
            }
        }
        isDraggingDossierProbe = false
    }

    val indexedTray = remember(elements, interactive.trayShowNewestFirst) {
        CodexOrganizer.indexChronologically(elements, newestFirst = interactive.trayShowNewestFirst)
    }
    val trayTopics = remember(elements) { CodexOrganizer.extractDynamicTopics(elements).take(6) }

    val filteredTray = remember(
        indexedTray,
        interactive.searchQuery,
        interactive.selectedTrayBucket,
        interactive.selectedDynamicTopicTag,
        interactive.starredSlugs
    ) {
        indexedTray.filter { entry ->
            val item = entry.item
            val matchesBucket = when (interactive.selectedTrayBucket) {
                TrayBucket.ALL -> true
                TrayBucket.STARRED -> item.element.slug in interactive.starredSlugs
                else -> TrayBucket.classify(item) == interactive.selectedTrayBucket
            }
            val matchesTopic = interactive.selectedDynamicTopicTag == null || item.element.tags.any {
                it.equals(interactive.selectedDynamicTopicTag, ignoreCase = true)
            }
            val q = interactive.searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                item.element.name.contains(q, ignoreCase = true) ||
                item.element.symbolOrFormula.contains(q, ignoreCase = true)
            matchesBucket && matchesTopic && matchesQuery
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                rootPositionInRoot = coords.positionInRoot()
            }
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 0. Decluttered Cockpit Header: 4 Rooms + Compact Controls + Collapsible Telemetry Pill
            item {
                Surface(
                    color = CosmicSurfaceElevated.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, CosmicOutline.copy(alpha = 0.8f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ForgeRoom.entries.forEach { room ->
                                val selected = interactive.activeRoom == room
                                val unlocked = progression.isRoomUnlocked(room)
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        onSelectRoom(room)
                                        if (unlocked) {
                                            roomScope.launch {
                                                roomPagerState.animateScrollToPage(room.ordinal)
                                            }
                                        }
                                    },
                                    label = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            if (!unlocked) {
                                                Icon(
                                                    imageVector = Icons.Filled.Lock,
                                                    contentDescription = "${room.label} locked",
                                                    tint = NebulaMuted,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }
                                            Text(
                                                text = "${room.emoji} ${room.shortLabel}",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                                            )
                                        }
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = room.accent.copy(alpha = 0.24f),
                                        selectedLabelColor = room.accent,
                                        containerColor = if (unlocked) CosmicSurface else CosmicSurface.copy(alpha = 0.42f),
                                        labelColor = if (unlocked) NebulaMuted else NebulaMuted.copy(alpha = 0.5f)
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        borderColor = if (unlocked) CosmicOutline else CosmicOutline.copy(alpha = 0.35f),
                                        selectedBorderColor = room.accent
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("room_tab_${room.id}")
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CombineMode.entries.forEach { mode ->
                                val selected = interactive.combineMode == mode
                                val unlocked = mode.slotCount <= progression.maxSlots
                                Surface(
                                    color = when {
                                        selected -> IonCyan.copy(alpha = 0.2f)
                                        unlocked -> CosmicSurface
                                        else -> CosmicSurface.copy(alpha = 0.42f)
                                    },
                                    shape = CircleShape,
                                    border = BorderStroke(
                                        1.dp,
                                        when {
                                            selected -> IonCyan
                                            unlocked -> CosmicOutline
                                            else -> CosmicOutline.copy(alpha = 0.4f)
                                        }
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(CircleShape)
                                        .clickable { onSetCombineMode(mode) }
                                        .testTag("mode_${mode.slotCount}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        if (!unlocked) {
                                            Icon(
                                                imageVector = Icons.Filled.Lock,
                                                contentDescription = "${mode.slotCount} slots locked",
                                                tint = NebulaMuted.copy(alpha = 0.65f),
                                                modifier = Modifier.size(11.dp)
                                            )
                                        }
                                        Text(
                                            text = "${mode.slotCount}x",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = when {
                                                selected -> IonCyan
                                                unlocked -> NebulaMuted
                                                else -> NebulaMuted.copy(alpha = 0.55f)
                                            },
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            Surface(
                                color = if (interactive.chainReactEnabled) MoltenGold.copy(alpha = 0.2f) else CosmicSurface,
                                shape = CircleShape,
                                border = BorderStroke(1.dp, if (interactive.chainReactEnabled) MoltenGold else CosmicOutline),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .clickable(onClick = onToggleChainReact)
                                    .testTag("chain_react_toggle")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Link,
                                        contentDescription = "Toggle Chain-React mode",
                                        tint = if (interactive.chainReactEnabled) MoltenGold else NebulaMuted,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "Chain",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (interactive.chainReactEnabled) MoltenGold else NebulaMuted,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            DossierProbeChip(
                                isArmed = interactive.isDossierProbeArmed,
                                onToggleArmed = onToggleDossierProbeArmed,
                                onDragStart = { pos ->
                                    isDraggingDossierProbe = true
                                    dragPointerInRoot = pos
                                },
                                onDragMove = { pos -> dragPointerInRoot = pos },
                                onDragEnd = { completeDossierProbeDrag() },
                                onDragCancel = { isDraggingDossierProbe = false }
                            )

                            Surface(
                                color = IonCyan.copy(alpha = 0.14f),
                                shape = CircleShape,
                                border = BorderStroke(1.dp, IonCyan.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .clickable(onClick = onOpenCompanion)
                                    .testTag("open_companion_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = "Ask Nova Companion",
                                        tint = IonCyan,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "Nova",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = IonCyan,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            if (isUnattestedSandbox) {
                                Surface(
                                    color = CosmicSurface,
                                    shape = CircleShape,
                                    border = BorderStroke(1.dp, NebulaMuted.copy(alpha = 0.45f)),
                                    modifier = Modifier.testTag("sandbox_telemetry_badge")
                                ) {
                                    Text(
                                        text = "Sandbox",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NebulaMuted,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }

                        CollapsibleTelemetryHeader(
                            progression = progression,
                            kardashevEval = kardashevEval,
                            wildTelemetry = wildTelemetry,
                            improbabilityPercent = improbabilityMetrics.totalPercent,
                            improbabilityRatioLabel = improbabilityMetrics.ratioLabel,
                            clearanceRank = clearanceRank,
                            activeChamber = interactive.activeChamber,
                            expanded = interactive.telemetryDrawerExpanded,
                            audioHapticsEnabled = interactive.audioHapticsEnabled,
                            quietIncidentsEnabled = interactive.quietIncidentsEnabled,
                            onToggleExpand = onToggleTelemetryDrawer,
                            onSelectChamber = onSelectChamber,
                            onOpenWorkbench = onOpenWorkbench,
                            onOpenHistoryWall = onOpenHistoryWall,
                            onOpenBureauDossier = onOpenBureauDossier,
                            onToggleAudioHaptics = onToggleAudioHaptics,
                            onToggleQuietIncidents = onToggleQuietIncidents
                        )
                    }
                }
            }

            // 0a. Bureau Incident Notification Banner (Header + 1-sentence Nova citation + Footer)
            if (interactive.activeIncidentBanner != null) {
                item {
                    BureauIncidentNotificationBanner(
                        incident = interactive.activeIncidentBanner,
                        onOpenIncidentsLog = {
                            onDismissIncidentBanner()
                            onOpenMuseumIncidents()
                        },
                        onDismiss = onDismissIncidentBanner
                    )
                }
            }

            // 0a-2. Live Nova Achievement / Rank-Up / Anomaly Field Alert Banner
            if (interactive.novaFieldAlert != null) {
                item {
                    NovaFieldAlertBanner(
                        alert = interactive.novaFieldAlert,
                        onOpenDossier = {
                            onDismissNovaAlert()
                            onOpenBureauDossier()
                        },
                        onDismiss = onDismissNovaAlert
                    )
                }
            }

            // 0b. Swipeable Forge Room Stage with Living Terrarium Canvas Backdrops
            item {
                HorizontalPager(
                    state = roomPagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("forge_room_pager")
                ) { pageIndex ->
                    val pageRoom = ForgeRoom.entries[pageIndex]
                    val cardAccent = pageRoom.accent
                    Surface(
                        color = CosmicSurfaceElevated.copy(alpha = 0.84f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, cardAccent.copy(alpha = 0.48f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .testTag("room_stage_${pageRoom.id}")
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            LivingTerrariumBackground(
                                room = pageRoom,
                                solarState = activeSolarState,
                                cradleState = cradleState,
                                conceptCount = conceptCount,
                                modifier = Modifier.matchParentSize()
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                when (pageRoom) {
                                    ForgeRoom.MAIN -> {
                                        Text(
                                            text = "⚛️ THE LAB • INFINITE CRUCIBLE",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = IonCyan,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Combine 2–${progression.maxSlots} reactants across atoms, limbs, foods & oddities. Equip a Philosophical Relic below once minted.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = NebulaMuted
                                        )
                                        MainRoomRelicBayCard(
                                            availableRelics = availableRelics,
                                            equippedRelicSlug = interactive.equippedRelicSlug,
                                            onSelectRelic = onEquipPhilosophicalRelic
                                        )
                                    }

                                    ForgeRoom.SOLAR_SYSTEM -> {
                                        SolarSystemRoomCard(
                                            solarState = activeSolarState,
                                            commissionedSystems = interactive.commissionedSystems,
                                            activeWorldSlug = activeWorld.slug,
                                            onInspectPlanet = onInspectElement,
                                            onSelectWorld = onSelectActiveWorld,
                                            onCommissionSystem = onCommissionSystem
                                        )
                                    }

                                    ForgeRoom.CIVILIZATION -> {
                                        val foundingBeing = progression.foundingSentientBeing
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "🏛️ CIVILIZATION • ${activeWorld.emoji} ${activeWorld.name}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = ScaleCivilizationColor,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = if (foundingBeing != null) {
                                                        "Founded by ${foundingBeing.emoji} ${foundingBeing.name}. Build Subsistence & Shelter before Laws!"
                                                    } else {
                                                        "Craft a Sentient Being + Planet to found society from scratch."
                                                    },
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = NebulaMuted
                                                )
                                            }
                                            if (foundingBeing != null) {
                                                AssistChip(
                                                    onClick = { onDockElement(foundingBeing) },
                                                    label = {
                                                        Text(
                                                            text = "Dock ${foundingBeing.emoji}",
                                                            style = MaterialTheme.typography.labelSmall
                                                        )
                                                    },
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .testTag("dock_founding_being_button")
                                                )
                                            }
                                        }
                                        CivilizationCradlePillarsRow(cradleState = cradleState)
                                        ActiveWorldBannerCard(
                                            hasForgedPlanet = progression.hasPlanet,
                                            availableWorlds = availableWorlds,
                                            activeWorld = activeWorld,
                                            checkpoint = checkpointStatus,
                                            onSelectWorld = onSelectActiveWorld
                                        )
                                    }

                                    ForgeRoom.CONCEPTS -> {
                                        val gruntsElement = elements.firstOrNull {
                                            it.element.slug == "caveman_grunts" || it.element.name.equals("Caveman Grunts", ignoreCase = true)
                                        }?.element
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "💬 WORDS, ACTIONS & RELICS",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = AstralViolet,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "Extract Concepts (Grunts + Fire -> Warmth) or fuse 2 abstract Concepts to mint a 5th-Slot Relic!",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = NebulaMuted
                                                )
                                            }
                                            if (gruntsElement != null) {
                                                AssistChip(
                                                    onClick = { onDockElement(gruntsElement) },
                                                    label = {
                                                        Text(
                                                            text = "🗣️ Dock Grunts",
                                                            style = MaterialTheme.typography.labelSmall
                                                        )
                                                    },
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .testTag("dock_caveman_grunts_button")
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 0c. Active Planet Banner when in Main Room cosmos/life/civ chamber override
            if (interactive.activeRoom == ForgeRoom.MAIN && (
                    interactive.activeChamber == ForgeChamber.COSMOS ||
                    interactive.activeChamber == ForgeChamber.LIFE_BIO ||
                    interactive.activeChamber == ForgeChamber.CIVILIZATION
                )
            ) {
                item {
                    ActiveWorldBannerCard(
                        hasForgedPlanet = progression.hasPlanet,
                        availableWorlds = availableWorlds,
                        activeWorld = activeWorld,
                        checkpoint = checkpointStatus,
                        onSelectWorld = onSelectActiveWorld
                    )
                }
            }

            // 2. Crucible Orbital Canvas with 6 Reaction Choreographies, Ghost-Slot Status & Visual Aura
            item {
                CrucibleOrbitalCanvas(
                    slots = interactive.selectedSlots,
                    condition = interactive.selectedCondition,
                    isSynthesizing = interactive.isSynthesizing,
                    isDropTargetActive = isDropTargetActive,
                    hoveredSlotIndex = hoveredSlotIndex,
                    onSlotClick = { idx ->
                        val slotEl = interactive.selectedSlots.getOrNull(idx)
                        if (interactive.isDossierProbeArmed && slotEl != null) {
                            val enriched = elements.firstOrNull { it.element.slug == slotEl.slug }
                                ?: EnrichedElement(slotEl, null, RarityTier.COMMON)
                            onOpenItemDossier(enriched)
                        } else {
                            onClearSlot(idx)
                        }
                    },
                    onCornerClick = onDockCorner,
                    onCanvasBoundsChanged = { canvasBoundsInRoot = it },
                    onSlotBoundsChanged = { idx, rect -> slotBoundsInRoot[idx] = rect },
                    onCornerDragStart = { element, startOffset ->
                        draggedElement = element
                        dragPointerInRoot = startOffset
                    },
                    onCornerDragMove = { pos -> dragPointerInRoot = pos },
                    onCornerDragEnd = { completeDrag() },
                    onCornerDragCancel = { draggedElement = null },
                    activeAura = interactive.activeVisualAura,
                    collisionPulseKey = interactive.collisionPulseKey,
                    detectorTelemetry = interactive.lastDetectorTelemetry,
                    animationType = interactive.latestOutcome?.animationType ?: ReactionAnimationType.ORBITAL_ACCRETION,
                    ghostStatus = ghostSlotStatus,
                    catalystAccent = interactive.activeCatalyst.accent
                )
            }

            // 3. Room-Native Catalyst / Pressure Bar with 1-line Plain-English Lever Hint
            item {
                val roomCatalysts = remember(interactive.activeRoom) {
                    RoomCatalyst.forRoom(interactive.activeRoom)
                }
                val activeCat = interactive.activeCatalyst
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "${activeCat.label.uppercase()} • ${activeCat.shortHint}",
                        style = MaterialTheme.typography.labelSmall,
                        color = activeCat.accent
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        roomCatalysts.forEach { cat ->
                            val selected = activeCat == cat
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectRoomCatalyst(cat) },
                                label = {
                                    Text(
                                        text = cat.label,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = cat.accent.copy(alpha = 0.20f),
                                    selectedLabelColor = cat.accent,
                                    containerColor = CosmicSurface,
                                    labelColor = NebulaMuted
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = CosmicOutline,
                                    selectedBorderColor = cat.accent
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("catalyst_${cat.id}")
                            )
                        }
                    }
                }
            }

            // 4. Synthesize + Small (?) What If + Random + Clear Row
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { onSynthesize(false) },
                            enabled = readyToForge,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MoltenGold,
                                contentColor = VoidObsidian,
                                disabledContainerColor = CosmicSurfaceElevated,
                                disabledContentColor = NebulaMuted
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("synthesize_button")
                        ) {
                            if (interactive.isSynthesizing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MoltenGold,
                                    strokeWidth = 2.5.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = interactive.synthesizingLiveLabel ?: "Forging...",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Bolt,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${stringResource(id = R.string.synthesize_action)} ($filledCount/${interactive.combineMode.slotCount})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = onRunWhatIfPreview,
                            enabled = filledCount >= 2 && !interactive.isSynthesizing,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, IonCyan.copy(alpha = 0.65f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = IonCyan),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .height(52.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("what_if_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.HelpOutline,
                                contentDescription = "What If Hazard & Recall Check",
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        OutlinedButton(
                            onClick = onSparkRandomCombo,
                            enabled = elements.size >= 2 && !interactive.isSynthesizing,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, AstralViolet.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = AstralViolet),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .height(52.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("spark_random_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Shuffle,
                                contentDescription = "Load surprise combination",
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        OutlinedButton(
                            onClick = onClearAllSlots,
                            enabled = filledCount > 0 && !interactive.isSynthesizing,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, CosmicOutlineBright),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = NebulaMuted),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .height(52.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("clear_slots_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Clear,
                                contentDescription = "Clear Crucible",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    AnimatedVisibility(visible = interactive.whatIfPreview != null) {
                        interactive.whatIfPreview?.let { preview ->
                            WhatIfPreviewCard(
                                preview = preview,
                                onDismiss = onDismissWhatIfPreview
                            )
                        }
                    }
                }
            }

            // 5. Error / Checkpoint Warning Banner (if any)
            item {
                AnimatedVisibility(visible = interactive.transientError != null) {
                    Surface(
                        color = PlasmaRose.copy(alpha = 0.14f),
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, PlasmaRose.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = interactive.transientError.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = PlasmaRose,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = onDismissError,
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Dismiss message",
                                    tint = PlasmaRose
                                )
                            }
                        }
                    }
                }
            }

            // 6. Discovery Reveal Card
            item {
                AnimatedVisibility(
                    visible = interactive.latestOutcome != null,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    interactive.latestOutcome?.let { outcome ->
                        ReactionOutcomeCard(
                            outcome = outcome,
                            isSynthesizing = interactive.isSynthesizing,
                            isStarred = outcome.primary.element.slug in interactive.starredSlugs,
                            onMutate = { onSynthesize(true) },
                            onDismiss = onDismissOutcome,
                            onInspect = onOpenItemDossier,
                            onToggleStar = { onToggleStarElement(outcome.primary.element.slug) },
                            onDock = onDockElement,
                            onActivatePlanet = onActivatePlanetAndSwitchToCiv,
                            onCoinDiscovery = onOpenCoinDialog,
                            modifier = Modifier.onGloballyPositioned { coords ->
                                outcomeCardBoundsInRoot = coords.boundsInRoot()
                            }
                        )
                    }
                }
            }

            // 7. Messenger-Style Emoji Bucket & Dynamic AI Topic Tray
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "DISCOVERY TRAY (${filteredTray.size})",
                            style = MaterialTheme.typography.labelMedium,
                            color = IonCyan
                        )
                        Surface(
                            color = CosmicSurface,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, CosmicOutlineBright),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable(onClick = onToggleTraySortOrder)
                                .testTag("tray_sort_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SwapVert,
                                    contentDescription = "Toggle discovery order",
                                    tint = IonCyan,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = if (interactive.trayShowNewestFirst) "Latest" else "Order Found",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NebulaMuted
                                )
                            }
                        }
                    }

                    // Messenger-style Emoji Buckets + AI Topic Pills
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TrayBucket.entries.forEach { bucket ->
                            val selected = interactive.selectedTrayBucket == bucket
                            val count = when (bucket) {
                                TrayBucket.ALL -> elements.size
                                TrayBucket.STARRED -> elements.count { it.element.slug in interactive.starredSlugs }
                                else -> elements.count { TrayBucket.classify(it) == bucket }
                            }
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectTrayBucket(bucket) },
                                label = {
                                    Text(
                                        text = "${bucket.emoji} ${bucket.label} ($count)",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = bucket.accent.copy(alpha = 0.22f),
                                    selectedLabelColor = bucket.accent,
                                    containerColor = CosmicSurface,
                                    labelColor = NebulaMuted
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = CosmicOutline,
                                    selectedBorderColor = bucket.accent
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("tray_bucket_${bucket.id}")
                            )
                        }
                        trayTopics.forEach { (tag, count) ->
                            val selected = interactive.selectedDynamicTopicTag == tag
                            val topicEmoji = when {
                                tag.contains("star") || tag.contains("solar") -> "☀️"
                                tag.contains("food") || tag.contains("culinary") -> "🍽️"
                                tag.contains("limb") || tag.contains("action") -> "🖐️"
                                tag.contains("ocean") || tag.contains("water") -> "🌊"
                                tag.contains("crystal") || tag.contains("mineral") -> "💎"
                                tag.contains("humor") -> "🤣"
                                else -> "🏷️"
                            }
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectDynamicTopicTag(tag) },
                                label = {
                                    Text(
                                        text = "$topicEmoji #$tag ($count)",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AstralViolet.copy(alpha = 0.22f),
                                    selectedLabelColor = AstralViolet,
                                    containerColor = CosmicSurface,
                                    labelColor = NebulaMuted
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = CosmicOutline,
                                    selectedBorderColor = AstralViolet
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("tray_topic_$tag")
                            )
                        }
                    }

                    OutlinedTextField(
                        value = interactive.searchQuery,
                        onValueChange = onSearchChanged,
                        placeholder = {
                            Text(
                                text = "Search across atoms, planets, civilizations & concepts...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = NebulaMuted
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "Search elements",
                                tint = NebulaMuted
                            )
                        },
                        trailingIcon = {
                            if (interactive.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchChanged("") }) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Clear search",
                                        tint = NebulaMuted
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = IonCyan,
                            unfocusedBorderColor = CosmicOutline,
                            focusedContainerColor = CosmicSurface,
                            unfocusedContainerColor = CosmicSurface,
                            focusedTextColor = StarlightWhite,
                            unfocusedTextColor = StarlightWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tray_search_input")
                    )

                    if (filteredTray.isEmpty()) {
                        Surface(
                            color = CosmicSurface,
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(1.dp, CosmicOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "No matching discoveries in this bucket yet. Tap 🌌 All or combine reactants above.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = NebulaMuted,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    } else {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            filteredTray.forEach { indexed ->
                                val slug = indexed.item.element.slug
                                ElementTrayChip(
                                    indexed = indexed,
                                    isStarred = slug in interactive.starredSlugs,
                                    isProbeArmed = interactive.isDossierProbeArmed,
                                    onClick = {
                                        if (interactive.isDossierProbeArmed) {
                                            onOpenItemDossier(indexed.item)
                                        } else {
                                            SoundHapticsEngine.playDockClick()
                                            if (interactive.audioHapticsEnabled) {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            }
                                            onDockElement(indexed.item.element)
                                        }
                                    },
                                    onInspectDossier = { onOpenItemDossier(indexed.item) },
                                    onToggleStar = { onToggleStarElement(slug) },
                                    onBoundsChanged = { rect -> trayBoundsInRoot[slug] = rect },
                                    onDragStart = { element, startOffset ->
                                        draggedElement = element
                                        dragPointerInRoot = startOffset
                                    },
                                    onDragMove = { pos -> dragPointerInRoot = pos },
                                    onDragEnd = { completeDrag() },
                                    onDragCancel = { draggedElement = null }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Floating dragged element orb following finger/pointer
        draggedElement?.let { active ->
            val localOffset = dragPointerInRoot - rootPositionInRoot
            Surface(
                color = CosmicSurfaceElevated.copy(alpha = 0.96f),
                shape = CircleShape,
                border = BorderStroke(
                    2.dp,
                    if (isDropTargetActive) MoltenGold else IonCyan
                ),
                shadowElevation = 12.dp,
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (localOffset.x - 110f).roundToInt(),
                            y = (localOffset.y - 68f).roundToInt()
                        )
                    }
                    .testTag("dragged_element_orb")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(text = active.emoji, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = active.name,
                        style = MaterialTheme.typography.labelLarge,
                        color = StarlightWhite,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Floating Dossier Probe orb following finger when dragged onto any block
        if (isDraggingDossierProbe) {
            val localOffset = dragPointerInRoot - rootPositionInRoot
            Surface(
                color = CosmicSurfaceElevated.copy(alpha = 0.98f),
                shape = CircleShape,
                border = BorderStroke(2.dp, IonCyan),
                shadowElevation = 14.dp,
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (localOffset.x - 95f).roundToInt(),
                            y = (localOffset.y - 64f).roundToInt()
                        )
                    }
                    .testTag("dragged_dossier_probe_orb")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Description,
                        contentDescription = null,
                        tint = IonCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Inspect Dossier",
                        style = MaterialTheme.typography.labelLarge,
                        color = IonCyan,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveWorldBannerCard(
    hasForgedPlanet: Boolean,
    availableWorlds: List<WorldProfile>,
    activeWorld: WorldProfile,
    checkpoint: InterplanetaryStatus,
    onSelectWorld: (String) -> Unit
) {
    Surface(
        color = CosmicSurfaceElevated,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, ScalePlanetColor.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("active_world_banner")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Public,
                        contentDescription = "Active Planet",
                        tint = ScalePlanetColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (hasForgedPlanet) {
                            "ACTIVE PLANET: ${activeWorld.emoji} ${activeWorld.name}"
                        } else {
                            "NO PLANET FORGED YET • Accrete Earth in Planets"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = StarlightWhite,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    color = if (checkpoint.unlocked) {
                        EmeraldNebula.copy(alpha = 0.16f)
                    } else {
                        ScaleCivilizationColor.copy(alpha = 0.14f)
                    },
                    shape = CircleShape,
                    border = BorderStroke(
                        1.dp,
                        if (checkpoint.unlocked) EmeraldNebula else ScaleCivilizationColor.copy(alpha = 0.5f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (checkpoint.unlocked) Icons.Filled.RocketLaunch else Icons.Filled.Lock,
                            contentDescription = "Interplanetary gate status",
                            tint = if (checkpoint.unlocked) EmeraldNebula else ScaleCivilizationColor,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = if (checkpoint.unlocked) "Interplanetary Open" else "Gate Locked",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (checkpoint.unlocked) EmeraldNebula else ScaleCivilizationColor
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                availableWorlds.forEach { world ->
                    val isSelected = world.slug == activeWorld.slug
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectWorld(world.slug) },
                        label = {
                            Text(
                                text = "${world.emoji} ${world.name}",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ScalePlanetColor.copy(alpha = 0.22f),
                            selectedLabelColor = ScalePlanetColor,
                            containerColor = CosmicSurface,
                            labelColor = NebulaMuted
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = CosmicOutline,
                            selectedBorderColor = ScalePlanetColor
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("world_pill_${world.slug}")
                    )
                }
            }

            Text(
                text = checkpoint.unlockSourceLabel,
                style = MaterialTheme.typography.labelSmall,
                color = NebulaMuted
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReactionOutcomeCard(
    outcome: ReactionOutcome,
    isSynthesizing: Boolean,
    isStarred: Boolean = false,
    onMutate: () -> Unit,
    onDismiss: () -> Unit,
    onInspect: (EnrichedElement) -> Unit,
    onToggleStar: () -> Unit = {},
    onDock: (DiscoveredElement) -> Unit,
    onActivatePlanet: (DiscoveredElement) -> Unit,
    onCoinDiscovery: (EnrichedElement) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val primary = outcome.primary
    val worldTag = remember(primary.element) { ForgeWorlds.extractWorldTag(primary.element) }
    val borderAccent = when {
        primary.isPurpleMythical -> MythicalPurple
        primary.isGoldFirstDiscovery || outcome.primaryIsNew -> FirstDiscoveryGold
        primary.rarity == RarityTier.UNIQUE -> RarityUniqueColor
        else -> CosmicOutlineBright
    }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = CosmicSurfaceElevated),
        border = BorderStroke(1.5.dp, borderAccent.copy(alpha = 0.78f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("reaction_outcome_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (outcome.primaryIsNew) {
                        Surface(
                            color = MoltenGold,
                            shape = CircleShape
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = VoidObsidian,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "NEW DISCOVERY",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = VoidObsidian
                                )
                            }
                        }
                    } else {
                        Surface(
                            color = CosmicSurface,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, CosmicOutline)
                        ) {
                            Text(
                                text = if (outcome.wasRecalled) "RECALLED" else "KNOWN ITEM",
                                style = MaterialTheme.typography.labelSmall,
                                color = NebulaMuted,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }

                    RarityBadge(rarity = primary.rarity)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleStar,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = if (isStarred) Icons.Filled.Star else Icons.Filled.StarBorder,
                            contentDescription = if (isStarred) "Unstar item" else "Star item",
                            tint = if (isStarred) MoltenGold else NebulaMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = { onInspect(primary) },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Description,
                            contentDescription = "Inspect item Dossier",
                            tint = IonCyan,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Dismiss outcome",
                            tint = NebulaMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            if (outcome.unlockedCornerNow != null) {
                Surface(
                    color = EmeraldNebula.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, EmeraldNebula.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${outcome.unlockedCornerNow.emoji} Corner Milestone Unlocked: ${outcome.unlockedCornerNow.label}!",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldNebula,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
            }

            // Primary Output Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onInspect(primary) }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = CosmicSurface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, primary.rarity.color.copy(alpha = 0.55f)),
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = primary.element.emoji,
                            style = MaterialTheme.typography.headlineMedium
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = primary.element.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = StarlightWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (primary.element.symbolOrFormula.isNotBlank()) {
                            Text(
                                text = primary.element.symbolOrFormula,
                                style = MaterialTheme.typography.labelMedium,
                                color = IonCyan
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ScaleBadge(scale = primary.scale)
                        DirectionBadge(direction = outcome.direction)
                        if (worldTag != null) {
                            Surface(
                                color = ScalePlanetColor.copy(alpha = 0.14f),
                                shape = CircleShape,
                                border = BorderStroke(1.dp, ScalePlanetColor.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = "🌍 $worldTag",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ScalePlanetColor,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        RarityBadge(rarity = primary.rarity)
                        when {
                            primary.isPurpleMythical -> MythicalPurpleBadge(
                                label = primary.firstDiscovererLabel ?: "Mythical Discovery",
                                modifier = Modifier.testTag("mythical_purple_badge")
                            )
                            primary.isGoldFirstDiscovery -> FirstDiscoveredGoldBadge(
                                label = primary.firstDiscovererLabel ?: "First Real-World Discovery",
                                modifier = Modifier.testTag("first_discovery_gold_badge")
                            )
                        }
                        outcome.globalRecipeStat?.let { stat ->
                            Surface(
                                color = CosmicSurface,
                                shape = CircleShape,
                                border = BorderStroke(1.dp, CosmicOutline),
                                modifier = Modifier.testTag("recipe_popularity_badge")
                            ) {
                                Text(
                                    text = stat.popularityLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NebulaMuted,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = if (primary.globalCount <= 1L && primary.rarity == RarityTier.UNIQUE) {
                                "1 explorer (Only You)"
                            } else {
                                "${primary.globalCount} explorers"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = NebulaMuted,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                    }
                }
            }

            Text(
                text = outcome.explanation,
                style = MaterialTheme.typography.bodyMedium,
                color = StarlightWhite.copy(alpha = 0.9f)
            )
            if (outcome.novaNote.isNotBlank()) {
                Surface(
                    color = IonCyan.copy(alpha = 0.10f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, IonCyan.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Nova: \"${outcome.novaNote}\"",
                        style = MaterialTheme.typography.bodySmall,
                        color = IonCyan,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            if (primary.canBeCoined) {
                OutlinedButton(
                    onClick = { onCoinDiscovery(primary) },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MythicalPurple.copy(alpha = 0.8f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MythicalPurple),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("coin_name_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (primary.element.coinedByPlayer) {
                            "Coined: \"${primary.element.name}\" • Rename Mythical Find"
                        } else {
                            "Mythical Uncharted Find! Coin & Name"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (primary.scale == ScaleTier.PLANET) {
                OutlinedButton(
                    onClick = { onActivatePlanet(primary.element) },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ScalePlanetColor.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ScalePlanetColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("activate_world_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Public,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Set Active Planet & Open Civilization",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            if (outcome.chainSteps.isNotEmpty()) {
                Surface(
                    color = CosmicSurface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CosmicOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "CHAIN CASCADE",
                            style = MaterialTheme.typography.labelSmall,
                            color = IonCyan
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = outcome.chainSteps.joinToString(" → "),
                            style = MaterialTheme.typography.labelMedium,
                            color = StarlightWhite
                        )
                    }
                }
            }

            if (outcome.byproducts.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "BYPRODUCTS PRODUCED",
                        style = MaterialTheme.typography.labelSmall,
                        color = NebulaMuted
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        outcome.byproducts.forEach { (bp, isNew) ->
                            Surface(
                                color = CosmicSurface,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (isNew) MoltenGold.copy(alpha = 0.65f) else CosmicOutline
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onInspect(bp) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(text = bp.element.emoji, style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        text = bp.element.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = StarlightWhite
                                    )
                                    if (isNew) {
                                        Text(
                                            text = "NEW",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MoltenGold,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    RarityBadge(rarity = bp.rarity)
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextButton(
                    onClick = { onDock(primary.element) },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text("Dock ${primary.element.name}", color = IonCyan)
                }
                Spacer(modifier = Modifier.weight(1f))
                OutlinedButton(
                    onClick = onMutate,
                    enabled = !isSynthesizing,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MoltenGold.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MoltenGold),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("mutate_variant_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(id = R.string.mutate_variant),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun ElementTrayChip(
    indexed: IndexedDiscovery,
    isStarred: Boolean = false,
    isProbeArmed: Boolean = false,
    onClick: () -> Unit,
    onInspectDossier: () -> Unit = {},
    onToggleStar: () -> Unit = {},
    onBoundsChanged: (Rect) -> Unit = {},
    onDragStart: (DiscoveredElement, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit
) {
    val enriched = indexed.item
    var chipPositionInRoot by remember { mutableStateOf(Offset.Zero) }
    val worldOrigin = remember(enriched.element) { ForgeWorlds.extractWorldTag(enriched.element) }
    val frameColor = when {
        isProbeArmed -> IonCyan
        enriched.isPurpleMythical -> MythicalPurple
        enriched.isGoldFirstDiscovery -> FirstDiscoveryGold
        else -> enriched.rarity.color.copy(alpha = 0.45f)
    }

    Surface(
        color = CosmicSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (isProbeArmed || enriched.isGoldFirstDiscovery || enriched.isPurpleMythical) 1.5.dp else 1.dp,
            color = frameColor
        ),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .onGloballyPositioned { coords ->
                chipPositionInRoot = coords.positionInRoot()
                onBoundsChanged(coords.boundsInRoot())
            }
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .pointerInput(enriched.element.slug) {
                var lastPos = Offset.Zero
                detectDragGesturesAfterLongPress(
                    onDragStart = { localOffset ->
                        lastPos = chipPositionInRoot + localOffset
                        onDragStart(enriched.element, lastPos)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        lastPos += dragAmount
                        onDragMove(lastPos)
                    },
                    onDragEnd = { onDragEnd() },
                    onDragCancel = { onDragCancel() }
                )
            }
            .testTag("tray_element_${enriched.element.slug}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = enriched.element.emoji,
                style = MaterialTheme.typography.bodyLarge
            )
            Column {
                Text(
                    text = enriched.element.name,
                    style = MaterialTheme.typography.labelLarge,
                    color = StarlightWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val subtitleText = when {
                    worldOrigin != null -> "#${indexed.discoveryNumber} • 🌍 $worldOrigin"
                    enriched.element.symbolOrFormula.isNotBlank() -> "#${indexed.discoveryNumber} • ${enriched.element.symbolOrFormula}"
                    else -> "#${indexed.discoveryNumber} • ${enriched.scale.label}"
                }
                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (worldOrigin != null) ScalePlanetColor else enriched.scale.color,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = if (isStarred) Icons.Filled.Star else Icons.Filled.StarBorder,
                contentDescription = if (isStarred) "Unstar ${enriched.element.name}" else "Star ${enriched.element.name}",
                tint = if (isStarred) MoltenGold else NebulaMuted.copy(alpha = 0.6f),
                modifier = Modifier
                    .size(16.dp)
                    .clickable(onClick = onToggleStar)
            )
            Icon(
                imageVector = Icons.Filled.Description,
                contentDescription = "Inspect Dossier for ${enriched.element.name}",
                tint = IonCyan.copy(alpha = 0.8f),
                modifier = Modifier
                    .size(15.dp)
                    .clickable(onClick = onInspectDossier)
            )
        }
    }
}
