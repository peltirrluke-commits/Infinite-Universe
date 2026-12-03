package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CivilizationCradleState
import com.example.model.ClearanceRank
import com.example.model.CommissionedStarSystem
import com.example.model.DiscoveredElement
import com.example.model.EnrichedElement
import com.example.model.ForgeChamber
import com.example.model.KardashevEvaluation
import com.example.model.ProgressionSnapshot
import com.example.model.SolarOrbitBand
import com.example.model.SolarSystemState
import com.example.model.WhatIfPreview
import com.example.model.WildTerritoryTelemetry
import com.example.ui.theme.AstralViolet
import com.example.ui.theme.CosmicOutline
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceElevated
import com.example.ui.theme.EmeraldNebula
import com.example.ui.theme.IonCyan
import com.example.ui.theme.MoltenGold
import com.example.ui.theme.NebulaMuted
import com.example.ui.theme.PlasmaRose
import com.example.ui.theme.ScaleCivilizationColor
import com.example.ui.theme.ScaleConsciousnessColor
import com.example.ui.theme.ScalePlanetColor
import com.example.ui.theme.StarlightWhite

@Composable
fun CollapsibleTelemetryHeader(
    progression: ProgressionSnapshot,
    kardashevEval: KardashevEvaluation,
    wildTelemetry: WildTerritoryTelemetry,
    improbabilityPercent: Float,
    improbabilityRatioLabel: String,
    clearanceRank: ClearanceRank,
    activeChamber: ForgeChamber,
    expanded: Boolean,
    audioHapticsEnabled: Boolean,
    quietIncidentsEnabled: Boolean,
    onToggleExpand: () -> Unit,
    onSelectChamber: (ForgeChamber) -> Unit,
    onOpenWorkbench: () -> Unit,
    onOpenHistoryWall: () -> Unit,
    onOpenBureauDossier: () -> Unit,
    onToggleAudioHaptics: (Boolean) -> Unit,
    onToggleQuietIncidents: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            color = CosmicSurfaceElevated.copy(alpha = 0.85f),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(
                1.dp,
                if (expanded) IonCyan.copy(alpha = 0.65f) else CosmicOutline.copy(alpha = 0.75f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onToggleExpand)
                .testTag("telemetry_pill_toggle")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${progression.currentEpoch.emoji} ${progression.currentEpoch.shortLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = progression.currentEpoch.accent,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "•",
                    style = MaterialTheme.typography.labelSmall,
                    color = NebulaMuted
                )
                Text(
                    text = "Type ${"%.2f".format(kardashevEval.aggregateKardashev)}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = MoltenGold,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "•",
                    style = MaterialTheme.typography.labelSmall,
                    color = NebulaMuted
                )
                Text(
                    text = "♾️ ${"%.0f".format(improbabilityPercent)}% ($improbabilityRatioLabel)",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = wildTelemetry.auraShiftAccent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Collapse Telemetry" else "Expand Telemetry",
                    tint = IonCyan,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Surface(
                color = CosmicSurfaceElevated.copy(alpha = 0.94f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CosmicOutline),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("telemetry_drawer")
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Chamber Override Strip (decluttered out of top bar into Telemetry Drawer)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "CHAMBER OVERRIDE • ${activeChamber.label.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = activeChamber.accent,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ForgeChamber.entries.forEach { chamber ->
                                val selected = activeChamber == chamber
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
                                                    modifier = Modifier.size(11.dp)
                                                )
                                            }
                                            Text(
                                                text = "${chamber.emoji} ${chamber.label}",
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        }
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = chamber.accent.copy(alpha = 0.22f),
                                        selectedLabelColor = chamber.accent,
                                        containerColor = CosmicSurface,
                                        labelColor = NebulaMuted
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("chamber_${chamber.id}")
                                )
                            }
                        }
                    }

                    WallHeightSummaryCard(
                        evaluation = kardashevEval,
                        onOpenFullWall = onOpenHistoryWall,
                        compact = true
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenWorkbench,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, EmeraldNebula.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldNebula),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("open_workbench_button")
                        ) {
                            Icon(Icons.Filled.Build, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Workbench", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = onOpenBureauDossier,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, clearanceRank.experimenterClass.accent.copy(alpha = 0.65f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = clearanceRank.experimenterClass.accent),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("open_bureau_dossier_button")
                        ) {
                            Text(
                                text = "${clearanceRank.experimenterClass.emoji} Rank ${clearanceRank.clearanceCode}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Audio / Haptics & Quiet Incidents Toggles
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
                            Icon(Icons.Filled.VolumeUp, contentDescription = null, tint = IonCyan, modifier = Modifier.size(16.dp))
                            Text("Sound & Haptics", style = MaterialTheme.typography.labelMedium, color = StarlightWhite)
                        }
                        Switch(
                            checked = audioHapticsEnabled,
                            onCheckedChange = onToggleAudioHaptics,
                            colors = SwitchDefaults.colors(checkedThumbColor = IonCyan),
                            modifier = Modifier.testTag("toggle_audio_haptics")
                        )
                    }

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
                            Icon(Icons.Filled.NotificationsOff, contentDescription = null, tint = MoltenGold, modifier = Modifier.size(16.dp))
                            Text("Quiet OS Incident Alerts", style = MaterialTheme.typography.labelMedium, color = StarlightWhite)
                        }
                        Switch(
                            checked = quietIncidentsEnabled,
                            onCheckedChange = onToggleQuietIncidents,
                            colors = SwitchDefaults.colors(checkedThumbColor = MoltenGold),
                            modifier = Modifier.testTag("toggle_quiet_incidents")
                        )
                    }

                    // Epoch Prerequisites Summary
                    Text(
                        text = progression.nextStepPrompt,
                        style = MaterialTheme.typography.bodySmall,
                        color = NebulaMuted
                    )
                }
            }
        }
    }
}

@Composable
fun DossierProbeChip(
    isArmed: Boolean,
    onToggleArmed: () -> Unit,
    onDragStart: (Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    var chipPosInRoot by remember { mutableStateOf(Offset.Zero) }
    val accent = if (isArmed) IonCyan else MoltenGold
    Surface(
        color = if (isArmed) IonCyan.copy(alpha = 0.22f) else CosmicSurfaceElevated,
        shape = CircleShape,
        border = BorderStroke(if (isArmed) 1.6.dp else 1.dp, accent.copy(alpha = 0.78f)),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .onGloballyPositioned { coords -> chipPosInRoot = coords.positionInRoot() }
            .clip(CircleShape)
            .clickable(onClick = onToggleArmed)
            .pointerInput(Unit) {
                var lastPos = Offset.Zero
                detectDragGestures(
                    onDragStart = { localOffset ->
                        lastPos = chipPosInRoot + localOffset
                        onDragStart(lastPos)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        lastPos += dragAmount
                        onDragMove(lastPos)
                    },
                    onDragEnd = onDragEnd,
                    onDragCancel = onDragCancel
                )
            }
            .testTag("dossier_probe_chip")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Description,
                contentDescription = "Grabbable Dossier Probe",
                tint = accent,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = if (isArmed) "Tap Card..." else stringResource(id = R.string.action_dossier_probe),
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun WhatIfPreviewCard(
    preview: WhatIfPreview,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isHazard = preview.hazardWarning != null
    val accent = when {
        isHazard -> PlasmaRose
        preview.isKnown -> EmeraldNebula
        else -> IonCyan
    }
    Surface(
        color = accent.copy(alpha = 0.13f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.75f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("what_if_preview_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (isHazard) Icons.Filled.WarningAmber else Icons.Filled.HelpOutline,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = buildString {
                        append("WHAT IF (${preview.catalystLabel})")
                        preview.predictedIncidentCode?.let { append(" • $it") }
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = preview.adviceText,
                    style = MaterialTheme.typography.bodySmall,
                    color = StarlightWhite
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Filled.Close, contentDescription = "Dismiss What If preview", tint = NebulaMuted)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MainRoomRelicBayCard(
    availableRelics: List<EnrichedElement>,
    equippedRelicSlug: String?,
    onSelectRelic: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    if (availableRelics.isEmpty()) return
    Surface(
        color = CosmicSurfaceElevated.copy(alpha = 0.88f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, ScaleConsciousnessColor.copy(alpha = 0.55f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("main_relic_bay_card")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "🔮 5TH-SLOT PHILOSOPHICAL RELIC BAY",
                style = MaterialTheme.typography.labelSmall,
                color = ScaleConsciousnessColor,
                fontWeight = FontWeight.Bold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                availableRelics.forEach { relic ->
                    val equipped = relic.element.slug == equippedRelicSlug
                    FilterChip(
                        selected = equipped,
                        onClick = { onSelectRelic(if (equipped) null else relic.element.slug) },
                        label = {
                            Text(
                                text = "${relic.element.emoji} ${relic.element.name}",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ScaleConsciousnessColor.copy(alpha = 0.24f),
                            selectedLabelColor = ScaleConsciousnessColor,
                            containerColor = CosmicSurface,
                            labelColor = StarlightWhite
                        ),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SolarSystemRoomCard(
    solarState: SolarSystemState,
    commissionedSystems: List<CommissionedStarSystem>,
    activeWorldSlug: String,
    onInspectPlanet: (EnrichedElement) -> Unit,
    onSelectWorld: (String) -> Unit,
    onCommissionSystem: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "☀️ SOLAR SYSTEM ORBIT BAY",
                style = MaterialTheme.typography.labelMedium,
                color = ScalePlanetColor,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (solarState.shieldedBiosphere) {
                    Surface(
                        color = EmeraldNebula.copy(alpha = 0.18f),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, EmeraldNebula)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Filled.Shield, contentDescription = null, tint = EmeraldNebula, modifier = Modifier.size(12.dp))
                            Text(
                                text = "Shielded",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldNebula,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    Surface(
                        color = if (solarState.biosphereIgnited) EmeraldNebula.copy(alpha = 0.14f) else CosmicSurface,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, if (solarState.biosphereIgnited) EmeraldNebula else CosmicOutline)
                    ) {
                        Text(
                            text = if (solarState.biosphereIgnited) "🌿 Ignited" else "Needs Star + World",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (solarState.biosphereIgnited) EmeraldNebula else NebulaMuted,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }

        if (solarState.stars.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                solarState.stars.forEach { star ->
                    FilterChip(
                        selected = true,
                        onClick = { onInspectPlanet(star) },
                        label = {
                            Text("${star.element.emoji} ${star.element.name}", style = MaterialTheme.typography.labelSmall)
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MoltenGold.copy(alpha = 0.18f),
                            selectedLabelColor = MoltenGold
                        ),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    )
                }
            }
        }

        SolarOrbitBand.entries.forEach { band ->
            val bandPlanets = when (band) {
                SolarOrbitBand.INNER_TORRID -> solarState.innerPlanets
                SolarOrbitBand.GOLDILOCKS -> solarState.goldilocksPlanets
                SolarOrbitBand.OUTER_CRYO -> solarState.outerPlanets
            }
            Surface(
                color = CosmicSurface.copy(alpha = 0.9f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, band.accent.copy(alpha = if (bandPlanets.isNotEmpty()) 0.58f else 0.22f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(band.label, style = MaterialTheme.typography.labelSmall, color = band.accent, fontWeight = FontWeight.Bold)
                        Text(band.tempHint, style = MaterialTheme.typography.labelSmall, color = NebulaMuted)
                    }
                    if (bandPlanets.isEmpty()) {
                        Text("No planets in this lane yet.", style = MaterialTheme.typography.labelSmall, color = NebulaMuted.copy(alpha = 0.7f))
                    } else {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            bandPlanets.forEach { slot ->
                                val isSelected = slot.element.element.slug == activeWorldSlug
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { onSelectWorld(slot.element.element.slug) },
                                    label = {
                                        Text("${slot.element.element.emoji} ${slot.element.element.name}", style = MaterialTheme.typography.labelSmall)
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = band.accent.copy(alpha = 0.22f),
                                        selectedLabelColor = band.accent,
                                        containerColor = CosmicSurfaceElevated,
                                        labelColor = StarlightWhite
                                    ),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                )
                            }
                        }
                    }
                }
            }
        }

        if (solarState.canCommissionSystem) {
            OutlinedButton(
                onClick = onCommissionSystem,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.2.dp, MoltenGold.copy(alpha = 0.78f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MoltenGold),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("commission_system_button")
            ) {
                Icon(Icons.Filled.RocketLaunch, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(id = R.string.commission_new_system), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }
        }

        if (commissionedSystems.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "STAR CHARTS (${commissionedSystems.size})",
                    style = MaterialTheme.typography.labelSmall,
                    color = IonCyan,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    commissionedSystems.forEach { sys ->
                        Surface(
                            color = CosmicSurface,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (sys.shieldedBiosphere) EmeraldNebula.copy(alpha = 0.6f) else CosmicOutline)
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                Text(
                                    text = "${sys.starEmoji} ${sys.name}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StarlightWhite,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${sys.goldilocksPlanetEmoji} ${sys.goldilocksPlanetName} • ${sys.planetCount}w",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NebulaMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CivilizationCradlePillarsRow(
    cradleState: CivilizationCradleState,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        val pillars = listOf(
            Triple("🌾 Subsistence", cradleState.hasSubsistence, EmeraldNebula),
            Triple("🏗️ Shelter/Tools", cradleState.hasShelterOrTools, IonCyan),
            Triple("⚖️ Culture/Law", cradleState.hasCultureOrLaw, ScaleCivilizationColor)
        )
        pillars.forEach { (label, met, accent) ->
            Surface(
                color = if (met) accent.copy(alpha = 0.16f) else CosmicSurface,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, if (met) accent.copy(alpha = 0.7f) else CosmicOutline),
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (met) Icons.Filled.CheckCircle else Icons.Filled.Lock,
                        contentDescription = label,
                        tint = if (met) accent else NebulaMuted,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (met) StarlightWhite else NebulaMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
