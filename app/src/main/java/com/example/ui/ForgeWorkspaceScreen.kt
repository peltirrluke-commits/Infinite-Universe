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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SwapVert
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
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BureauDossierEvaluator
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
import com.example.model.IndexedDiscovery
import com.example.model.InterplanetaryStatus
import com.example.model.ProgressionSnapshot
import com.example.model.RarityTier
import com.example.model.ReactionOutcome
import com.example.model.ScaleTier
import com.example.model.UserUniverse
import com.example.model.WorldProfile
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ForgeWorkspaceScreen(
    universe: UserUniverse,
    elements: List<EnrichedElement>,
    recipes: List<CraftRecipe> = emptyList(),
    interactive: ForgeInteractiveState,
    onSelectChamber: (ForgeChamber) -> Unit,
    onSelectActiveWorld: (String) -> Unit,
    onActivatePlanetAndSwitchToCiv: (DiscoveredElement) -> Unit,
    onSelectTrayScaleFilter: (ScaleTier?) -> Unit,
    onSelectTagFilter: (String?) -> Unit,
    onToggleTraySortOrder: () -> Unit,
    onSparkRandomCombo: () -> Unit,
    onSetCombineMode: (CombineMode) -> Unit,
    onSelectCondition: (ForgeCondition) -> Unit,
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
    modifier: Modifier = Modifier
) {
    val filledCount = interactive.selectedSlots.count { it != null }
    val readyToForge = filledCount == interactive.combineMode.slotCount && !interactive.isSynthesizing
    val availableWorlds = remember(elements) { ForgeWorlds.availableWorlds(elements) }
    val activeWorld = remember(availableWorlds, interactive.activeWorldSlug) {
        availableWorlds.firstOrNull { it.slug == interactive.activeWorldSlug } ?: ForgeWorlds.DEFAULT_WORLD
    }
    val checkpointStatus = remember(elements) { ForgeWorlds.evaluateCheckpoint(elements) }
    val progression = remember(elements, recipes) { CosmicProgressionEvaluator.evaluate(elements, recipes) }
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

    var rootPositionInRoot by remember { mutableStateOf(Offset.Zero) }
    var canvasBoundsInRoot by remember { mutableStateOf<Rect?>(null) }
    val slotBoundsInRoot = remember { mutableStateMapOf<Int, Rect>() }
    var draggedElement by remember { mutableStateOf<DiscoveredElement?>(null) }
    var dragPointerInRoot by remember { mutableStateOf(Offset.Zero) }

    val hoveredSlotIndex = remember(draggedElement, dragPointerInRoot, interactive.combineMode) {
        if (draggedElement == null) {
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
                hoveredSlotIndex != null -> onDockElementToSlot(el, hoveredSlotIndex)
                isDropTargetActive -> onDockElementToSlot(el, null)
            }
        }
        draggedElement = null
    }

    val indexedTray = remember(elements, interactive.trayShowNewestFirst) {
        CodexOrganizer.indexChronologically(elements, newestFirst = interactive.trayShowNewestFirst)
    }
    val trayTopics = remember(elements) { CodexOrganizer.extractDynamicTopics(elements).take(6) }

    val filteredTray = remember(
        indexedTray,
        interactive.searchQuery,
        interactive.selectedTrayScaleFilter,
        interactive.selectedTagFilter
    ) {
        indexedTray.filter { entry ->
            val item = entry.item
            val matchesScale = interactive.selectedTrayScaleFilter == null ||
                item.scale == interactive.selectedTrayScaleFilter
            val matchesTag = interactive.selectedTagFilter == null || item.element.tags.any {
                it.equals(interactive.selectedTagFilter, ignoreCase = true)
            }
            val q = interactive.searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                item.element.name.contains(q, ignoreCase = true) ||
                item.element.symbolOrFormula.contains(q, ignoreCase = true)
            matchesScale && matchesTag && matchesQuery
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
            // 0. Compact Cockpit Header: Chamber Selector + Utility Dock (2x/3x, Chain, Bench, Nova, Clearance Rank)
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
                            ForgeChamber.entries.forEach { chamber ->
                                val selected = interactive.activeChamber == chamber
                                val unlocked = chamber in progression.currentEpoch.unlockedChambers
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectChamber(chamber) },
                                    label = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            if (!unlocked) {
                                                Icon(
                                                    imageVector = Icons.Filled.Lock,
                                                    contentDescription = "${chamber.label} locked",
                                                    tint = NebulaMuted,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }
                                            Text(
                                                text = "${chamber.emoji} ${chamber.label}",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        }
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = chamber.accent.copy(alpha = 0.22f),
                                        selectedLabelColor = chamber.accent,
                                        containerColor = if (unlocked) CosmicSurface else CosmicSurface.copy(alpha = 0.45f),
                                        labelColor = if (unlocked) NebulaMuted else NebulaMuted.copy(alpha = 0.55f)
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        borderColor = if (unlocked) CosmicOutline else CosmicOutline.copy(alpha = 0.4f),
                                        selectedBorderColor = chamber.accent
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("chamber_${chamber.id}")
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

                            Surface(
                                color = EmeraldNebula.copy(alpha = 0.14f),
                                shape = CircleShape,
                                border = BorderStroke(1.dp, EmeraldNebula.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .clickable(onClick = onOpenWorkbench)
                                    .testTag("open_workbench_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Build,
                                        contentDescription = "Open Engineering Workbench",
                                        tint = EmeraldNebula,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "Bench",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldNebula,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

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

                            Surface(
                                color = clearanceRank.experimenterClass.accent.copy(alpha = 0.15f),
                                shape = CircleShape,
                                border = BorderStroke(1.dp, clearanceRank.experimenterClass.accent.copy(alpha = 0.65f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .clickable(onClick = onOpenBureauDossier)
                                    .testTag("open_bureau_dossier_button")
                            ) {
                                Text(
                                    text = "${clearanceRank.experimenterClass.emoji} ${clearanceRank.badgeLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = clearanceRank.experimenterClass.accent,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                )
                            }
                        }

                        Text(
                            text = "${interactive.activeChamber.label.uppercase()} • ${interactive.activeChamber.subtitle}",
                            style = MaterialTheme.typography.labelSmall,
                            color = interactive.activeChamber.accent.copy(alpha = 0.9f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        if (wildTelemetry.isWildTerritory || progression.nonStarterCount >= 6) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = wildTelemetry.auraShiftAccent.copy(alpha = 0.14f),
                                    shape = CircleShape,
                                    border = BorderStroke(1.dp, wildTelemetry.auraShiftAccent.copy(alpha = 0.5f)),
                                    modifier = Modifier.testTag("improbability_hud_badge")
                                ) {
                                    Text(
                                        text = "♾️ IMPROBABILITY ${wildTelemetry.improbabilityRatio}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                        color = wildTelemetry.auraShiftAccent,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                                if (wildTelemetry.showBureauBadge) {
                                    Surface(
                                        color = CosmicSurface,
                                        shape = CircleShape,
                                        border = BorderStroke(1.dp, MoltenGold.copy(alpha = 0.45f)),
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .clickable(onClick = onOpenBureauDossier)
                                            .testTag("bureau_telemetry_hud_badge")
                                    ) {
                                        Text(
                                            text = "🛰️ ${wildTelemetry.bureauBadgeText}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MoltenGold,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 0a. Live Nova Achievement / Rank-Up / Anomaly Field Alert Banner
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

            // 0b. Active Planet & Interplanetary Checkpoint Card (when working in Planets / Life & Bio / Civilization)
            if (interactive.activeChamber == ForgeChamber.COSMOS ||
                interactive.activeChamber == ForgeChamber.LIFE_BIO ||
                interactive.activeChamber == ForgeChamber.CIVILIZATION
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

            // 2. Crucible Orbital Canvas with 4 Static Base Corners, Collision Shockwave FX & Visual Aura
            item {
                CrucibleOrbitalCanvas(
                    slots = interactive.selectedSlots,
                    condition = interactive.selectedCondition,
                    isSynthesizing = interactive.isSynthesizing,
                    isDropTargetActive = isDropTargetActive,
                    hoveredSlotIndex = hoveredSlotIndex,
                    onSlotClick = onClearSlot,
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
                    collisionPulseKey = interactive.collisionPulseKey
                )
            }

            // 3. Forge Energy Conditions Selector
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "FORGE CONDITION • ${interactive.selectedCondition.shortHint}",
                        style = MaterialTheme.typography.labelSmall,
                        color = NebulaMuted
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ForgeCondition.entries.forEach { cond ->
                            val selected = interactive.selectedCondition == cond
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectCondition(cond) },
                                label = {
                                    Text(
                                        text = cond.label,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = cond.accent.copy(alpha = 0.18f),
                                    selectedLabelColor = cond.accent,
                                    containerColor = CosmicSurface,
                                    labelColor = NebulaMuted
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = CosmicOutline,
                                    selectedBorderColor = cond.accent
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("condition_${cond.id}")
                            )
                        }
                    }
                }
            }

            // 4. Synthesize + Clear Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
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
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${stringResource(id = R.string.synthesize_action)} ($filledCount/${interactive.combineMode.slotCount})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onSparkRandomCombo,
                        enabled = elements.size >= 2 && !interactive.isSynthesizing,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, AstralViolet.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AstralViolet),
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
                            onMutate = { onSynthesize(true) },
                            onDismiss = onDismissOutcome,
                            onInspect = onInspectElement,
                            onDock = onDockElement,
                            onActivatePlanet = onActivatePlanetAndSwitchToCiv,
                            onCoinDiscovery = onOpenCoinDialog
                        )
                    }
                }
            }

            // 6b. Live Kardashev & History Height Wall Meter + Cosmic Epoch Gate Tracker
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    WallHeightSummaryCard(
                        evaluation = kardashevEval,
                        onOpenFullWall = onOpenHistoryWall,
                        compact = true
                    )
                    CosmicEpochProgressCard(
                        progression = progression,
                        clearanceRank = clearanceRank,
                        onOpenDossier = onOpenBureauDossier
                    )
                }
            }

            // 7. Unified Categorical Reactant Tray (shared across ALL Chambers)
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

                    // Unified category & topic strip usable inside every Chamber
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = interactive.selectedTrayScaleFilter == null && interactive.selectedTagFilter == null,
                            onClick = {
                                onSelectTrayScaleFilter(null)
                                onSelectTagFilter(null)
                            },
                            label = {
                                Text(
                                    text = "All • Order Found (${elements.size})",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = IonCyan.copy(alpha = 0.2f),
                                selectedLabelColor = IonCyan,
                                containerColor = CosmicSurface,
                                labelColor = NebulaMuted
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = interactive.selectedTrayScaleFilter == null && interactive.selectedTagFilter == null,
                                borderColor = CosmicOutline,
                                selectedBorderColor = IonCyan
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("tray_cat_all")
                        )
                        ScaleTier.entries.forEach { scale ->
                            val count = elements.count { it.scale == scale }
                            if (count > 0 || scale == ScaleTier.PLANET || scale == ScaleTier.CIVILIZATION || scale == ScaleTier.CONSCIOUSNESS) {
                                val selected = interactive.selectedTrayScaleFilter == scale
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectTrayScaleFilter(scale) },
                                    label = {
                                        Text(
                                            text = "${scale.label} ($count)",
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = scale.color.copy(alpha = 0.2f),
                                        selectedLabelColor = scale.color,
                                        containerColor = CosmicSurface,
                                        labelColor = NebulaMuted
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        borderColor = CosmicOutline,
                                        selectedBorderColor = scale.color
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("tray_cat_${scale.id}")
                                )
                            }
                        }
                        trayTopics.forEach { (tag, count) ->
                            val selected = interactive.selectedTagFilter == tag
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectTagFilter(tag) },
                                label = {
                                    Text(
                                        text = "#$tag ($count)",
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
                                text = "Search across atoms, planets, civilizations & emotions...",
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
                                text = "No matching discoveries in this category yet. Combine reactants above or tap All.",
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
                                ElementTrayChip(
                                    indexed = indexed,
                                    onClick = { onDockElement(indexed.item.element) },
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
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CosmicEpochProgressCard(
    progression: ProgressionSnapshot,
    clearanceRank: ClearanceRank,
    onOpenDossier: () -> Unit
) {
    val epoch = progression.currentEpoch
    Surface(
        color = CosmicSurfaceElevated,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, epoch.accent.copy(alpha = 0.48f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cosmic_epoch_card")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${epoch.emoji} ${epoch.shortLabel.uppercase()} • ${epoch.title}",
                        style = MaterialTheme.typography.labelLarge,
                        color = epoch.accent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Crucible: ${progression.maxSlots}/5 Slots • ${progression.nonStarterCount} Finds • ${progression.uncommonPlusCount} Unc+ • ${progression.rarePlusCount} Rare+",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = StarlightWhite.copy(alpha = 0.85f)
                    )
                }
                Surface(
                    color = clearanceRank.experimenterClass.accent.copy(alpha = 0.14f),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, clearanceRank.experimenterClass.accent.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onOpenDossier)
                ) {
                    Text(
                        text = "Rank ${clearanceRank.clearanceCode} (Separate)",
                        style = MaterialTheme.typography.labelSmall,
                        color = clearanceRank.experimenterClass.accent,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = progression.nextStepPrompt,
                style = MaterialTheme.typography.bodySmall,
                color = NebulaMuted
            )

            if (progression.nextEpochRequirements.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    progression.nextEpochRequirements.forEach { req ->
                        val reqColor = if (req.met) EmeraldNebula else IonCyan
                        Surface(
                            color = if (req.met) EmeraldNebula.copy(alpha = 0.12f) else CosmicSurface,
                            shape = RoundedCornerShape(9.dp),
                            border = BorderStroke(1.dp, reqColor.copy(alpha = if (req.met) 0.55f else 0.35f))
                        ) {
                            Text(
                                text = "${if (req.met) "✓" else "•"} ${req.label} (${req.currentText})",
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = if (req.met) EmeraldNebula else StarlightWhite.copy(alpha = 0.88f),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Planetary Civilization Prerequisite Pillars
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                progression.pillars.forEach { pillar ->
                    val pillColor = if (pillar.met) EmeraldNebula else NebulaMuted
                    Surface(
                        color = if (pillar.met) EmeraldNebula.copy(alpha = 0.14f) else CosmicSurface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            1.dp,
                            if (pillar.met) EmeraldNebula.copy(alpha = 0.6f) else CosmicOutline
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (pillar.met) Icons.Filled.CheckCircle else Icons.Filled.Lock,
                                contentDescription = pillar.label,
                                tint = pillColor,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = "${pillar.emoji} ${pillar.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (pillar.met) StarlightWhite else NebulaMuted,
                                fontWeight = if (pillar.met) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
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
    onMutate: () -> Unit,
    onDismiss: () -> Unit,
    onInspect: (EnrichedElement) -> Unit,
    onDock: (DiscoveredElement) -> Unit,
    onActivatePlanet: (DiscoveredElement) -> Unit,
    onCoinDiscovery: (EnrichedElement) -> Unit = {}
) {
    val primary = outcome.primary
    val worldTag = remember(primary.element) { ForgeWorlds.extractWorldTag(primary.element) }
    val borderAccent = if (primary.rarity == RarityTier.UNIQUE) {
        RarityUniqueColor
    } else if (outcome.primaryIsNew) {
        MoltenGold
    } else {
        CosmicOutlineBright
    }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = CosmicSurfaceElevated),
        border = BorderStroke(1.5.dp, borderAccent.copy(alpha = 0.78f)),
        modifier = Modifier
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
                    verticalAlignment = Alignment.CenterVertically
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

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Dismiss outcome",
                        tint = NebulaMuted,
                        modifier = Modifier.size(18.dp)
                    )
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

            val canCoinDiscovery = !primary.element.starter &&
                (primary.rarity == RarityTier.UNIQUE || outcome.primaryIsNew || primary.element.coinedByPlayer)
            if (canCoinDiscovery) {
                OutlinedButton(
                    onClick = { onCoinDiscovery(primary) },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, RarityUniqueColor.copy(alpha = 0.72f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RarityUniqueColor),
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
                        text = when {
                            primary.element.coinedByPlayer -> "Coined: \"${primary.element.name}\" • Rename"
                            primary.rarity == RarityTier.UNIQUE -> "1-of-1 Unique! Coin & Name This Find"
                            else -> "New Find! Coin Your Own Name"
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
    onClick: () -> Unit,
    onDragStart: (DiscoveredElement, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit
) {
    val enriched = indexed.item
    var chipPositionInRoot by remember { mutableStateOf(Offset.Zero) }
    val worldOrigin = remember(enriched.element) { ForgeWorlds.extractWorldTag(enriched.element) }

    Surface(
        color = CosmicSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, enriched.rarity.color.copy(alpha = 0.45f)),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .onGloballyPositioned { coords ->
                chipPositionInRoot = coords.positionInRoot()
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
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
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
            if (enriched.rarity == RarityTier.UNIQUE) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .background(RarityUniqueColor, CircleShape)
                )
            }
        }
    }
}
