package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import com.example.model.DiscoveredElement
import com.example.model.EnrichedElement
import com.example.model.ItemDossierBlurb
import com.example.model.ScpFieldDossier
import com.example.ui.theme.CosmicOutline
import com.example.ui.theme.CosmicOutlineBright
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceElevated
import com.example.ui.theme.EmeraldNebula
import com.example.ui.theme.FirstDiscoveryGold
import com.example.ui.theme.IonCyan
import com.example.ui.theme.MoltenGold
import com.example.ui.theme.MythicalPurple
import com.example.ui.theme.NebulaMuted
import com.example.ui.theme.PlasmaRose
import com.example.ui.theme.StarlightWhite
import com.example.ui.theme.VoidObsidian

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ItemDossierSheet(
    blurb: ItemDossierBlurb,
    isStarred: Boolean,
    isGeneratingScp: Boolean,
    onDismiss: () -> Unit,
    onToggleStar: (String) -> Unit,
    onDock: (DiscoveredElement) -> Unit,
    onCoin: (EnrichedElement) -> Unit,
    onSharePostcard: (EnrichedElement) -> Unit,
    onCommissionScpFile: (EnrichedElement) -> Unit
) {
    val enriched = blurb.element
    val el = enriched.element
    val accent = when {
        enriched.isPurpleMythical -> MythicalPurple
        enriched.isGoldFirstDiscovery -> FirstDiscoveryGold
        else -> enriched.scale.color
    }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var scpPage by remember(el.slug) { mutableIntStateOf(0) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CosmicSurface,
        contentColor = StarlightWhite,
        modifier = Modifier.testTag("item_dossier_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = accent.copy(alpha = 0.16f),
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.2.dp, accent.copy(alpha = 0.7f)),
                    modifier = Modifier.size(56.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(text = el.emoji, style = MaterialTheme.typography.headlineMedium)
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = el.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = StarlightWhite,
                            fontWeight = FontWeight.Bold
                        )
                        if (el.symbolOrFormula.isNotBlank()) {
                            Text(
                                text = "[${el.symbolOrFormula}]",
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = FontFamily.Monospace,
                                color = accent
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        DossierTagPill(
                            text = enriched.rarity.label.uppercase(),
                            color = enriched.rarity.color
                        )
                        DossierTagPill(
                            text = enriched.scale.label,
                            color = enriched.scale.color
                        )
                        if (enriched.isGoldFirstDiscovery) {
                            DossierTagPill(text = "GOLD FIRST", color = FirstDiscoveryGold)
                        } else if (enriched.isPurpleMythical) {
                            DossierTagPill(text = "MYTHICAL PURPLE", color = MythicalPurple)
                        }
                    }
                }
                IconButton(
                    onClick = { onToggleStar(el.slug) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("dossier_star_button")
                ) {
                    Icon(
                        imageVector = if (isStarred) Icons.Filled.Star else Icons.Filled.StarOutline,
                        contentDescription = if (isStarred) "Unstar discovery" else "Star discovery",
                        tint = if (isStarred) MoltenGold else NebulaMuted
                    )
                }
            }

            // Instant Dossier Blurb
            Surface(
                color = CosmicSurfaceElevated,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DossierSectionBlock(
                        label = "OBSERVATORY LORE",
                        value = blurb.lore,
                        accent = accent
                    )
                    DossierSectionBlock(
                        label = "RECIPE LINEAGE",
                        value = blurb.recipeLineage,
                        accent = IonCyan,
                        monospace = true
                    )
                    DossierSectionBlock(
                        label = "DISCOVERY CREDIT",
                        value = "${blurb.discoveryCredit} • Found by ${enriched.globalCount} explorer${if (enriched.globalCount == 1L) "" else "s"}",
                        accent = MoltenGold
                    )
                    Surface(
                        color = IonCyan.copy(alpha = 0.1f),
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, IonCyan.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = "Nova Field Note",
                                tint = IonCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "NOVA FIELD NOTE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = IonCyan,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = blurb.novaFieldNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StarlightWhite
                                )
                            }
                        }
                    }
                }
            }

            // Action Row
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = {
                        onDock(el)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = IonCyan,
                        contentColor = VoidObsidian
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("dossier_dock_button")
                ) {
                    Icon(Icons.Filled.Science, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("Dock", fontWeight = FontWeight.Bold)
                }

                if (enriched.canBeCoined) {
                    OutlinedButton(
                        onClick = { onCoin(enriched) },
                        border = BorderStroke(1.dp, MythicalPurple),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("dossier_coin_button")
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, tint = MythicalPurple, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.size(6.dp))
                        Text("Coin Name", color = MythicalPurple, fontWeight = FontWeight.SemiBold)
                    }
                }

                OutlinedButton(
                    onClick = { onSharePostcard(enriched) },
                    border = BorderStroke(1.dp, MoltenGold.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("dossier_share_button")
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, tint = MoltenGold, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("Share Postcard", color = MoltenGold, fontWeight = FontWeight.SemiBold)
                }
            }

            HorizontalDivider(color = CosmicOutline)

            // Step 2: 2-Page SCP Research File
            Text(
                text = "DECLASSIFIED SCP RESEARCH FILE",
                style = MaterialTheme.typography.labelMedium,
                color = NebulaMuted,
                fontWeight = FontWeight.Bold
            )

            val scp = blurb.scpFile
            if (scp == null) {
                Surface(
                    color = CosmicSurfaceElevated,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, CosmicOutlineBright),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Commission a 2-page Bureau SCP Field File for containment protocols, telemetry readings, and intercepted anomaly logs.",
                            style = MaterialTheme.typography.bodySmall,
                            color = NebulaMuted
                        )
                        Button(
                            onClick = { onCommissionScpFile(enriched) },
                            enabled = !isGeneratingScp,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MoltenGold,
                                contentColor = VoidObsidian
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("commission_scp_button")
                        ) {
                            if (isGeneratingScp) {
                                CircularProgressIndicator(
                                    color = VoidObsidian,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.size(8.dp))
                                Text("Declassifying Field File...", fontWeight = FontWeight.Bold)
                            } else {
                                Icon(Icons.Filled.Biotech, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(8.dp))
                                Text("Commission Deep SCP Field File", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                ScpTwoPageFileCard(
                    scp = scp,
                    currentPage = scpPage,
                    onSelectPage = { scpPage = it }
                )
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ScpTwoPageFileCard(
    scp: ScpFieldDossier,
    currentPage: Int,
    onSelectPage: (Int) -> Unit
) {
    val stampColor = if (scp.isAnomaly) PlasmaRose else EmeraldNebula
    Surface(
        color = CosmicSurfaceElevated,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.2.dp, stampColor.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("scp_field_file_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DossierTagPill(
                    text = "CLASS: ${scp.containmentClass.uppercase()}",
                    color = stampColor
                )
                DossierTagPill(
                    text = if (scp.isAnomaly) "ANOMALY FLAG" else "STABLE SPECIMEN",
                    color = if (scp.isAnomaly) PlasmaRose else IonCyan
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = currentPage == 0,
                    onClick = { onSelectPage(0) },
                    label = { Text("Page 1: Protocols & Telemetry") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = IonCyan.copy(alpha = 0.22f),
                        selectedLabelColor = IonCyan
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("scp_page_1_tab")
                )
                FilterChip(
                    selected = currentPage == 1,
                    onClick = { onSelectPage(1) },
                    label = { Text("Page 2: Intercepted Log") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MoltenGold.copy(alpha = 0.22f),
                        selectedLabelColor = MoltenGold
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("scp_page_2_tab")
                )
            }

            if (currentPage == 0) {
                DossierSectionBlock(
                    label = "OBSERVATION PROTOCOLS",
                    value = scp.observationProtocols,
                    accent = IonCyan
                )
                DossierSectionBlock(
                    label = "REDACTED TELEMETRY",
                    value = scp.redactedTelemetry,
                    accent = stampColor,
                    monospace = true
                )
            } else {
                DossierSectionBlock(
                    label = "INTERCEPTED FIELD LOG",
                    value = scp.interceptedLog,
                    accent = MoltenGold,
                    monospace = true
                )
                Text(
                    text = "Filed via ${scp.generatedByModel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = NebulaMuted,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
private fun DossierSectionBlock(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    monospace: Boolean = false
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontFamily = if (monospace) FontFamily.Monospace else FontFamily.Default,
            color = StarlightWhite
        )
    }
}

@Composable
private fun DossierTagPill(
    text: String,
    color: androidx.compose.ui.graphics.Color
) {
    Surface(
        color = color.copy(alpha = 0.14f),
        shape = CircleShape,
        border = BorderStroke(1.dp, color.copy(alpha = 0.55f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
