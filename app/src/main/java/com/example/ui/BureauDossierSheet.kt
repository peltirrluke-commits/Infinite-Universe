package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ClearanceRank
import com.example.model.CrucibleVisualAura
import com.example.model.DeclassifiedDossierEntry
import com.example.ui.theme.CosmicOutline
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceElevated
import com.example.ui.theme.EmeraldNebula
import com.example.ui.theme.IonCyan
import com.example.ui.theme.MoltenGold
import com.example.ui.theme.NebulaMuted
import com.example.ui.theme.PlasmaRose
import com.example.ui.theme.StarlightWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BureauDossierSheet(
    clearance: ClearanceRank,
    dossierEntries: List<DeclassifiedDossierEntry>,
    activeAura: CrucibleVisualAura,
    unlockedEasterEggIds: Set<String>,
    dynamicAchievementCount: Int,
    onSelectAura: (CrucibleVisualAura) -> Unit,
    onDismiss: () -> Unit
) {
    val declassifiedCount = dossierEntries.count { it.declassified }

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
            // 1. Header: Project Aether // Synthesis Bureau
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = clearance.experimenterClass.accent.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, clearance.experimenterClass.accent.copy(alpha = 0.6f)),
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = "Bureau Security Clearance",
                            tint = clearance.experimenterClass.accent,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SYNTHESIS BUREAU DOSSIER",
                        style = MaterialTheme.typography.titleLarge,
                        color = StarlightWhite
                    )
                    Text(
                        text = "OBSERVATORY-09 // ${clearance.badgeLabel} • $dynamicAchievementCount AI Feats",
                        style = MaterialTheme.typography.labelSmall,
                        color = IonCyan
                    )
                }
            }

            // 2. Clearance Rank & Experimenter Class Card
            Surface(
                color = CosmicSurfaceElevated,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MoltenGold.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bureau_clearance_card")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${clearance.clearanceCode} • ${clearance.rankTitle}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MoltenGold,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = clearance.directiveNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = StarlightWhite.copy(alpha = 0.85f)
                            )
                        }
                        Surface(
                            color = MoltenGold.copy(alpha = 0.15f),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, MoltenGold.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "${clearance.xp} XP",
                                style = MaterialTheme.typography.labelMedium,
                                color = MoltenGold,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { clearance.levelProgress },
                        color = MoltenGold,
                        trackColor = CosmicOutline,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                    )

                    Text(
                        text = if (clearance.nextLevelXp != null) {
                            "Next promotion at ${clearance.nextLevelXp} XP (earn XP via discoveries, AI badges & Easter Eggs)"
                        } else {
                            "Maximum Clearance-Ω attained — Project Aether telemetry unrestricted."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = NebulaMuted
                    )

                    // Playstyle Experimenter Class Sub-Panel
                    Surface(
                        color = CosmicSurface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, clearance.experimenterClass.accent.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = clearance.experimenterClass.emoji,
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "CLASSIFICATION [${clearance.experimenterClass.code}]: ${clearance.experimenterClass.title}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = clearance.experimenterClass.accent,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = clearance.experimenterClass.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NebulaMuted
                                )
                            }
                        }
                    }
                }
            }

            // 3. Crucible Visual Aura Selector (unlocked via Clearance & Easter Eggs)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "CRUCIBLE VISUAL AURAS",
                        style = MaterialTheme.typography.labelSmall,
                        color = IonCyan,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Active: ${activeAura.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = activeAura.primaryAccent
                    )
                }

                CrucibleVisualAura.entries.forEach { aura ->
                    val unlocked = aura.isUnlocked(clearance.level, unlockedEasterEggIds)
                    val selected = aura == activeAura
                    Surface(
                        color = when {
                            selected -> aura.primaryAccent.copy(alpha = 0.16f)
                            unlocked -> CosmicSurfaceElevated
                            else -> CosmicSurface.copy(alpha = 0.6f)
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            width = if (selected) 1.6.dp else 1.dp,
                            color = if (selected || unlocked) aura.primaryAccent.copy(alpha = if (selected) 0.9f else 0.4f) else CosmicOutline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = unlocked) { onSelectAura(aura) }
                            .testTag("aura_option_${aura.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = when {
                                    selected -> Icons.Filled.CheckCircle
                                    unlocked -> Icons.Filled.AutoAwesome
                                    else -> Icons.Filled.Lock
                                },
                                contentDescription = aura.label,
                                tint = if (unlocked) aura.primaryAccent else NebulaMuted,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = aura.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (unlocked) StarlightWhite else NebulaMuted,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (unlocked) aura.subtitle else "Locked: ${aura.unlockHint}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (unlocked) NebulaMuted else PlasmaRose.copy(alpha = 0.78f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (selected) {
                                Text(
                                    text = "EQUIPPED",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldNebula,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // 4. Declassified ARG Bureau Memos
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "DECLASSIFIED BUREAU LOGS",
                        style = MaterialTheme.typography.labelSmall,
                        color = PlasmaRose,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$declassifiedCount/${dossierEntries.size} Files Open",
                        style = MaterialTheme.typography.labelSmall,
                        color = NebulaMuted
                    )
                }

                dossierEntries.forEach { entry ->
                    Surface(
                        color = if (entry.declassified) CosmicSurfaceElevated else CosmicSurface.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            1.dp,
                            if (entry.declassified) entry.accent.copy(alpha = 0.55f) else CosmicOutline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dossier_entry_${entry.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = entry.fileCode,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (entry.declassified) entry.accent else NebulaMuted,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (entry.declassified) "DECLASSIFIED" else "[REDACTED]",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (entry.declassified) EmeraldNebula else PlasmaRose,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = if (entry.declassified) entry.title else "████████ ████ ███ ██████",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (entry.declassified) StarlightWhite else NebulaMuted,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (entry.declassified) {
                                    entry.body
                                } else {
                                    "Requires ${entry.unlockRequirement}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (entry.declassified) StarlightWhite.copy(alpha = 0.88f) else NebulaMuted
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}
