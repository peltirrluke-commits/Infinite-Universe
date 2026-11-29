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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.DiscoveryAchievement
import com.example.model.DiscoveredElement
import com.example.model.EnrichedElement
import com.example.model.ForgeCondition
import com.example.ui.theme.CosmicOutline
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceElevated
import com.example.ui.theme.EmeraldNebula
import com.example.ui.theme.IonCyan
import com.example.ui.theme.MoltenGold
import com.example.ui.theme.NebulaMuted
import com.example.ui.theme.StarlightWhite
import com.example.ui.theme.VoidObsidian

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkbenchSheet(
    elements: List<EnrichedElement>,
    achievements: List<DiscoveryAchievement>,
    selectedBase: DiscoveredElement?,
    selectedRelic: DiscoveryAchievement?,
    isSynthesizing: Boolean,
    onSelectBase: (DiscoveredElement) -> Unit,
    onSelectRelic: (DiscoveryAchievement) -> Unit,
    onCraftUpgrade: (ForgeCondition) -> Unit,
    onDismiss: () -> Unit
) {
    val unlockedAchievements = remember(achievements) { achievements.filter { it.unlocked } }
    var selectedCondition by remember { mutableStateOf(ForgeCondition.AMBIENT) }

    val activeBase = selectedBase ?: elements.lastOrNull()?.element
    val activeRelic = selectedRelic?.takeIf { it.unlocked } ?: unlockedAchievements.firstOrNull()
    val canCraft = activeBase != null && activeRelic != null && !isSynthesizing

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = CosmicSurface,
        contentColor = StarlightWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = EmeraldNebula.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, EmeraldNebula.copy(alpha = 0.5f)),
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Build,
                        contentDescription = "Engineering Workbench",
                        tint = EmeraldNebula,
                        modifier = Modifier.padding(8.dp)
                    )
                }
                Column {
                    Text(
                        text = "STEM Engineering Workbench",
                        style = MaterialTheme.typography.titleLarge,
                        color = StarlightWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Combine any discovery with an unlocked Achievement Relic to forge upgraded tech",
                        style = MaterialTheme.typography.labelSmall,
                        color = NebulaMuted
                    )
                }
            }

            // Blueprint Pairing Preview
            Surface(
                color = CosmicSurfaceElevated,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, EmeraldNebula.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = CosmicSurface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, IonCyan.copy(alpha = 0.5f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = activeBase?.emoji ?: "⚛️",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text(
                                text = activeBase?.name ?: "Pick Element",
                                style = MaterialTheme.typography.labelMedium,
                                color = StarlightWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Base Blueprint",
                                style = MaterialTheme.typography.labelSmall,
                                color = IonCyan
                            )
                        }
                    }

                    Text(
                        text = "+",
                        style = MaterialTheme.typography.titleLarge,
                        color = MoltenGold,
                        fontWeight = FontWeight.Bold
                    )

                    Surface(
                        color = CosmicSurface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MoltenGold.copy(alpha = 0.6f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = activeRelic?.relicEmoji ?: "🔒",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text(
                                text = activeRelic?.relicName ?: "No Relic Yet",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (activeRelic != null) MoltenGold else NebulaMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Upgrade Relic",
                                style = MaterialTheme.typography.labelSmall,
                                color = MoltenGold
                            )
                        }
                    }
                }
            }

            // Bay 1: Base Element Picker
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "1. SELECT BASE DISCOVERY",
                    style = MaterialTheme.typography.labelSmall,
                    color = IonCyan,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    elements.reversed().take(24).forEach { enriched ->
                        val el = enriched.element
                        val selected = activeBase?.slug == el.slug
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectBase(el) },
                            label = {
                                Text(
                                    text = "${el.emoji} ${el.name}",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = IonCyan.copy(alpha = 0.22f),
                                selectedLabelColor = IonCyan,
                                containerColor = CosmicSurfaceElevated,
                                labelColor = StarlightWhite
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = CosmicOutline,
                                selectedBorderColor = IonCyan
                            ),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }
            }

            // Bay 2: Achievement Relic Selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "2. INSTALL ACHIEVEMENT RELIC (${unlockedAchievements.size} READY)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MoltenGold,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (unlockedAchievements.isEmpty()) {
                    Surface(
                        color = CosmicSurfaceElevated,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CosmicOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = null,
                                tint = MoltenGold
                            )
                            Text(
                                text = "Forge your first discovery in the Crucible to unlock your first Achievement Relic!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = NebulaMuted
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        unlockedAchievements.forEach { ach ->
                            val selected = activeRelic?.id == ach.id
                            Surface(
                                color = if (selected) ach.accent.copy(alpha = 0.2f) else CosmicSurfaceElevated,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    if (selected) 1.6.dp else 1.dp,
                                    if (selected) ach.accent else CosmicOutline
                                ),
                                modifier = Modifier
                                    .width(168.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectRelic(ach) }
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = "${ach.relicEmoji} ${ach.relicName}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) ach.accent else StarlightWhite,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (ach.isEasterEgg) "🥚 Easter Egg Relic" else ach.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NebulaMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bay 3: Workbench Calibration
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "3. BENCH CALIBRATION",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldNebula,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ForgeCondition.entries.forEach { cond ->
                        val selected = selectedCondition == cond
                        FilterChip(
                            selected = selected,
                            onClick = { selectedCondition = cond },
                            label = { Text(cond.label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = cond.accent.copy(alpha = 0.2f),
                                selectedLabelColor = cond.accent,
                                containerColor = CosmicSurfaceElevated,
                                labelColor = NebulaMuted
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = CosmicOutline,
                                selectedBorderColor = cond.accent
                            ),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }
            }

            Button(
                onClick = {
                    if (activeBase != null && activeRelic != null) {
                        onSelectBase(activeBase)
                        onSelectRelic(activeRelic)
                        onCraftUpgrade(selectedCondition)
                    }
                },
                enabled = canCraft,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldNebula,
                    contentColor = VoidObsidian,
                    disabledContainerColor = CosmicSurfaceElevated,
                    disabledContentColor = NebulaMuted
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("workbench_craft_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Build,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isSynthesizing) "Upgrading on Workbench..." else "Craft Upgrade on Workbench",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
