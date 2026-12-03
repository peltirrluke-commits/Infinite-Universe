package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Museum
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.BureauBountyEvaluator
import com.example.model.BureauIncidentItem
import com.example.model.CivilizationCradleState
import com.example.model.CommissionedStarSystem
import com.example.model.EnrichedElement
import com.example.model.ForgeRoom
import com.example.model.RarityTier
import com.example.model.RoomCatalyst
import com.example.ui.theme.CosmicOutline
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceElevated
import com.example.ui.theme.EmeraldNebula
import com.example.ui.theme.FirstDiscoveryGold
import com.example.ui.theme.IonCyan
import com.example.ui.theme.MoltenGold
import com.example.ui.theme.MythicalPurple
import com.example.ui.theme.NebulaMuted
import com.example.ui.theme.PlasmaRose
import com.example.ui.theme.ScaleCivilizationColor
import com.example.ui.theme.ScalePlanetColor
import com.example.ui.theme.StarlightWhite
import com.example.ui.theme.VoidObsidian

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CosmicMuseumSheet(
    elements: List<EnrichedElement>,
    commissionedSystems: List<CommissionedStarSystem>,
    cradleState: CivilizationCradleState,
    incidents: List<BureauIncidentItem>,
    completedBounties: Set<String>,
    quietIncidentsEnabled: Boolean,
    initialTab: Int = 0,
    onToggleQuietIncidents: (Boolean) -> Unit,
    onInspectElement: (EnrichedElement) -> Unit,
    onShareElementPostcard: (EnrichedElement) -> Unit,
    onShareSystemPostcard: (CommissionedStarSystem) -> Unit,
    onJumpToRoomCatalyst: (ForgeRoom, RoomCatalyst) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 3)) }
    val vaultItems = remember(elements) {
        elements.filter {
            it.isGoldFirstDiscovery ||
                it.isPurpleMythical ||
                it.rarity == RarityTier.UNIQUE ||
                it.element.coinedByPlayer
        }.sortedByDescending { if (it.isPurpleMythical) 2 else 1 }
    }
    val todayBounty = remember(elements, commissionedSystems, completedBounties) {
        BureauBountyEvaluator.evaluateToday(elements, commissionedSystems, completedBounties)
    }
    val sortedIncidents = remember(incidents) {
        incidents.sortedWith(
            compareBy<BureauIncidentItem>(
                { if (it.isActive) 0 else if (it.isResolved) 1 else 2 },
                { it.spec.code }
            )
        )
    }
    val activeIncidentCount = incidents.count { it.isActive }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CosmicSurface,
        contentColor = StarlightWhite,
        modifier = Modifier.testTag("cosmic_museum_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Filled.Museum,
                    contentDescription = "Cosmic Museum",
                    tint = MoltenGold,
                    modifier = Modifier.size(24.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Cosmic Museum & Bureau Vault",
                        style = MaterialTheme.typography.titleLarge,
                        color = StarlightWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${vaultItems.size} trophies • ${commissionedSystems.size} star charts • $activeIncidentCount active alerts",
                        style = MaterialTheme.typography.labelMedium,
                        color = NebulaMuted
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                val tabs = listOf(
                    "Vault (${vaultItems.size})",
                    "Systems & Civs",
                    "Bounty",
                    if (activeIncidentCount > 0) "Incidents ($activeIncidentCount)" else "Incidents"
                )
                tabs.forEachIndexed { index, title ->
                    val accent = when (index) {
                        0 -> FirstDiscoveryGold
                        1 -> ScalePlanetColor
                        2 -> EmeraldNebula
                        else -> if (activeIncidentCount > 0) PlasmaRose else IonCyan
                    }
                    FilterChip(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        label = { Text(title, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accent.copy(alpha = 0.22f),
                            selectedLabelColor = accent
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("museum_tab_$index")
                    )
                }
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(450.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        if (vaultItems.isEmpty()) {
                            item {
                                MuseumEmptyCard(
                                    title = "No Vault Trophies Yet",
                                    subtitle = "Be the first explorer to discover a real-world concept (Gold) or forge an uncharted phenomenon (Purple Mythical) to fill your Museum shelf."
                                )
                            }
                        } else {
                            items(vaultItems, key = { it.element.slug }) { item ->
                                VaultTrophyCard(
                                    item = item,
                                    onInspect = { onInspectElement(item) },
                                    onShare = { onShareElementPostcard(item) }
                                )
                            }
                        }
                    }

                    1 -> {
                        item {
                            CivCradleSummaryMuseumCard(cradleState = cradleState)
                        }
                        if (commissionedSystems.isEmpty()) {
                            item {
                                MuseumEmptyCard(
                                    title = "No Retired Star Charts Yet",
                                    subtitle = "Swipe to Solar System, forge a Star + Goldilocks Planet, and tap 'Commission New System' to pin its postcard here."
                                )
                            }
                        } else {
                            items(commissionedSystems, key = { it.id }) { sys ->
                                StarChartMuseumCard(
                                    system = sys,
                                    onShare = { onShareSystemPostcard(sys) }
                                )
                            }
                        }
                    }

                    2 -> {
                        item {
                            Surface(
                                color = CosmicSurfaceElevated,
                                shape = MaterialTheme.shapes.medium,
                                border = BorderStroke(
                                    1.2.dp,
                                    if (todayBounty.completed) EmeraldNebula else IonCyan.copy(alpha = 0.65f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("museum_bounty_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "DAILY BUREAU BOUNTY",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (todayBounty.completed) EmeraldNebula else IonCyan,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (todayBounty.completed) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.CheckCircle,
                                                    contentDescription = "Bounty completed",
                                                    tint = EmeraldNebula,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = "STAMPED",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = EmeraldNebula,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = todayBounty.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = StarlightWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = todayBounty.brief,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = StarlightWhite
                                    )
                                    Text(
                                        text = "Recommended: ${todayBounty.targetRoom.label} • Catalyst: ${todayBounty.suggestedCatalyst.label}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MoltenGold
                                    )
                                    Text(
                                        text = todayBounty.rewardLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldNebula,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Button(
                                        onClick = {
                                            onJumpToRoomCatalyst(todayBounty.targetRoom, todayBounty.suggestedCatalyst)
                                            onDismiss()
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = IonCyan,
                                            contentColor = VoidObsidian
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .minimumInteractiveComponentSize()
                                            .testTag("bounty_jump_button")
                                    ) {
                                        Icon(Icons.Filled.Explore, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.size(8.dp))
                                        Text(
                                            text = "Jump to ${todayBounty.targetRoom.shortLabel}",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    3 -> {
                        item {
                            Surface(
                                color = CosmicSurfaceElevated,
                                shape = MaterialTheme.shapes.medium,
                                border = BorderStroke(1.dp, CosmicOutline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.NotificationsOff,
                                            contentDescription = "Quiet OS Alerts",
                                            tint = NebulaMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Column {
                                            Text(
                                                text = "Quiet OS Alerts",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = StarlightWhite
                                            )
                                            Text(
                                                text = "Silence Android system notifications for new Bureau Incidents.",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = NebulaMuted
                                            )
                                        }
                                    }
                                    Switch(
                                        checked = quietIncidentsEnabled,
                                        onCheckedChange = onToggleQuietIncidents,
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = VoidObsidian,
                                            checkedTrackColor = IonCyan
                                        ),
                                        modifier = Modifier.testTag("museum_quiet_os_switch")
                                    )
                                }
                            }
                        }
                        if (sortedIncidents.isEmpty()) {
                            item {
                                MuseumEmptyCard(
                                    title = "All Clear Across Observatory-09",
                                    subtitle = "No Bureau Incidents logged yet. Double-booked stars, culinary black holes, or premature tax audits will be cited here."
                                )
                            }
                        } else {
                            items(sortedIncidents, key = { it.spec.code }) { incident ->
                                IncidentLogCard(item = incident)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun VaultTrophyCard(
    item: EnrichedElement,
    onInspect: () -> Unit,
    onShare: () -> Unit
) {
    val accent = when {
        item.isPurpleMythical -> MythicalPurple
        item.isGoldFirstDiscovery -> FirstDiscoveryGold
        else -> MoltenGold
    }
    Surface(
        color = CosmicSurfaceElevated,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onInspect)
            .testTag("vault_trophy_${item.element.slug}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(item.element.emoji, style = MaterialTheme.typography.headlineSmall)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.element.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = StarlightWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = item.firstDiscovererLabel ?: "Cataloged Trophy",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Surface(
                    color = accent.copy(alpha = 0.16f),
                    shape = CircleShape
                ) {
                    Text(
                        text = "Found by ${item.globalCount} explorer${if (item.globalCount == 1L) "" else "s"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Text(
                text = item.element.recipeFormula.ifBlank { "Primordial Corner Origin" },
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                color = NebulaMuted
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onInspect,
                    border = BorderStroke(1.dp, IonCyan.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("vault_inspect_${item.element.slug}")
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = IonCyan, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("Dossier", color = IonCyan)
                }
                Button(
                    onClick = onShare,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = VoidObsidian
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("vault_share_${item.element.slug}")
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("Share Lineage Postcard", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun CivCradleSummaryMuseumCard(cradleState: CivilizationCradleState) {
    Surface(
        color = CosmicSurfaceElevated,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, ScaleCivilizationColor.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "ACTIVE CIVILIZATION CRADLE",
                style = MaterialTheme.typography.labelSmall,
                color = ScaleCivilizationColor,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${cradleState.foundingSpeciesEmoji} Founding Species: ${cradleState.foundingSpeciesName ?: "Awaiting Sentient Pioneer"}",
                style = MaterialTheme.typography.titleSmall,
                color = StarlightWhite,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Pillars ${cradleState.pillarsCompleteCount}/3 • Subsistence: ${if (cradleState.hasSubsistence) "Yes" else "Pending"} • Shelter/Tools: ${if (cradleState.hasShelterOrTools) "Yes" else "Pending"} • Culture/Law: ${if (cradleState.hasCultureOrLaw) "Yes" else "Pending"}",
                style = MaterialTheme.typography.labelSmall,
                color = NebulaMuted
            )
        }
    }
}

@Composable
private fun StarChartMuseumCard(
    system: CommissionedStarSystem,
    onShare: () -> Unit
) {
    Surface(
        color = CosmicSurfaceElevated,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, ScalePlanetColor.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("museum_system_${system.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${system.starEmoji} ${system.name}",
                    style = MaterialTheme.typography.titleMedium,
                    color = StarlightWhite,
                    fontWeight = FontWeight.Bold
                )
                if (system.shieldedBiosphere) {
                    Surface(
                        color = EmeraldNebula.copy(alpha = 0.16f),
                        shape = CircleShape
                    ) {
                        Text(
                            text = "Shielded",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldNebula,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
            Text(
                text = "Star: ${system.starName} • Goldilocks: ${system.goldilocksPlanetEmoji} ${system.goldilocksPlanetName} (${system.planetCount} worlds)",
                style = MaterialTheme.typography.bodySmall,
                color = IonCyan
            )
            system.dominantSpecies?.let {
                Text(
                    text = "Dominant Species: $it",
                    style = MaterialTheme.typography.labelSmall,
                    color = ScaleCivilizationColor
                )
            }
            system.notableIncident?.let {
                Text(
                    text = "Notable Incident: $it",
                    style = MaterialTheme.typography.labelSmall,
                    color = PlasmaRose
                )
            }
            OutlinedButton(
                onClick = onShare,
                border = BorderStroke(1.dp, ScalePlanetColor.copy(alpha = 0.7f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("share_system_${system.id}")
            ) {
                Icon(Icons.Filled.Share, contentDescription = null, tint = ScalePlanetColor, modifier = Modifier.size(16.dp))
                Spacer(Modifier.size(6.dp))
                Text("Share Postcard", color = ScalePlanetColor, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun IncidentLogCard(item: BureauIncidentItem) {
    val accent = when {
        item.isActive -> item.spec.severity.accent
        item.isResolved -> EmeraldNebula
        else -> NebulaMuted
    }
    val statusText = when {
        item.isActive -> "ACTIVE"
        item.isResolved -> "RESOLVED"
        else -> "MONITORING"
    }
    Surface(
        color = CosmicSurfaceElevated,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.2.dp, accent.copy(alpha = if (item.isActive) 0.8f else 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("incident_log_${item.spec.code.lowercase()}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (item.isResolved) Icons.Filled.CheckCircle else Icons.Filled.WarningAmber,
                        contentDescription = statusText,
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = item.spec.headerLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    color = accent.copy(alpha = 0.16f),
                    shape = CircleShape
                ) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            Text(
                text = item.spec.title,
                style = MaterialTheme.typography.titleSmall,
                color = StarlightWhite,
                fontWeight = FontWeight.Bold
            )

            if (item.isActive || item.isResolved) {
                Text(
                    text = item.spec.novaCitation,
                    style = MaterialTheme.typography.bodySmall,
                    color = StarlightWhite
                )
                Text(
                    text = "Task: ${item.spec.resolutionTask}",
                    style = MaterialTheme.typography.labelMedium,
                    color = IonCyan
                )
                item.spec.resolutionHints.forEach { hint ->
                    Text(
                        text = "• $hint",
                        style = MaterialTheme.typography.labelSmall,
                        color = NebulaMuted
                    )
                }
                Text(
                    text = if (item.isResolved) "STATUS: RESOLVED • BUREAU ARCHIVE UPDATED" else item.spec.footerLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = accent
                )
            } else {
                Text(
                    text = "Nominal baseline — no anomaly logged for ${item.spec.code}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = NebulaMuted
                )
            }
        }
    }
}

@Composable
private fun MuseumEmptyCard(title: String, subtitle: String) {
    Surface(
        color = CosmicSurfaceElevated,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, CosmicOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = StarlightWhite, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = NebulaMuted)
        }
    }
}
