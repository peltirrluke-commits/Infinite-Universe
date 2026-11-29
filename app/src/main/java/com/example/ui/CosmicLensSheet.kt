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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.EnrichedElement
import com.example.model.ScaleTier
import com.example.model.ThematicLens
import com.example.model.UserUniverse
import com.example.ui.theme.AstralViolet
import com.example.ui.theme.CosmicOutline
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceElevated
import com.example.ui.theme.IonCyan
import com.example.ui.theme.MoltenGold
import com.example.ui.theme.NebulaMuted
import com.example.ui.theme.PlasmaRose
import com.example.ui.theme.StarlightWhite
import com.example.ui.theme.VoidObsidian

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CosmicLensSheet(
    universe: UserUniverse,
    elements: List<EnrichedElement>,
    isSaving: Boolean,
    isSandbox: Boolean = false,
    onSave: (ThematicLens, String) -> Unit,
    onDismiss: () -> Unit,
    onSignOut: () -> Unit
) {
    var selectedLens by remember(universe.thematicLens) {
        mutableStateOf(ThematicLens.fromId(universe.thematicLens))
    }
    var customInterests by remember(universe.customInterests) {
        mutableStateOf(universe.customInterests)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = CosmicSurface,
        contentColor = StarlightWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Cosmic Lens & Universe Profile",
                style = MaterialTheme.typography.headlineSmall,
                color = StarlightWhite
            )
            Text(
                text = "Your recent discoveries, emergent themes, universe seed (#${universe.universeSeed}), and chosen lens steer how future reactions diverge from other players.",
                style = MaterialTheme.typography.bodyMedium,
                color = NebulaMuted
            )

            // Scientific Scale Breakdown
            Surface(
                color = CosmicSurfaceElevated,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CosmicOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "SCIENTIFIC SCALE LADDER",
                        style = MaterialTheme.typography.labelMedium,
                        color = IonCyan
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ScaleTier.entries.forEach { tier ->
                            val count = elements.count { it.scale == tier }
                            Surface(
                                color = tier.color.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, tier.color.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = "${tier.label}: $count",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tier.color,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                    if (universe.dominantTags.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Emergent Trajectory: ${universe.dominantTags.joinToString(" • ")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = AstralViolet
                        )
                    }
                }
            }

            // Thematic Lens Picker
            Text(
                text = "Thematic Lens",
                style = MaterialTheme.typography.titleMedium,
                color = StarlightWhite
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ThematicLens.entries.forEach { lens ->
                    val selected = selectedLens == lens
                    FilterChip(
                        selected = selected,
                        onClick = { selectedLens = lens },
                        label = { Text(lens.label, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AstralViolet.copy(alpha = 0.22f),
                            selectedLabelColor = AstralViolet,
                            containerColor = CosmicSurfaceElevated,
                            labelColor = NebulaMuted
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = CosmicOutline,
                            selectedBorderColor = AstralViolet
                        ),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    )
                }
            }
            Text(
                text = selectedLens.description,
                style = MaterialTheme.typography.bodyMedium,
                color = NebulaMuted
            )

            // Custom Interests Input
            OutlinedTextField(
                value = customInterests,
                onValueChange = { if (it.length <= 120) customInterests = it },
                label = { Text("Personal Interests (optional)") },
                placeholder = { Text("e.g. astrophysics, cooking, robotics, oceanography") },
                supportingText = { Text("${customInterests.length}/120") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = IonCyan,
                    unfocusedBorderColor = CosmicOutline,
                    focusedContainerColor = CosmicSurfaceElevated,
                    unfocusedContainerColor = CosmicSurfaceElevated,
                    focusedTextColor = StarlightWhite,
                    unfocusedTextColor = StarlightWhite
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("custom_interests_input")
            )

            Button(
                onClick = { onSave(selectedLens, customInterests) },
                enabled = !isSaving,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MoltenGold,
                    contentColor = VoidObsidian
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("save_cosmic_lens_button")
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = VoidObsidian,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Save Cosmic Lens",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            HorizontalDivider(color = CosmicOutline)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = universe.displayName.ifBlank { "Cosmic Explorer" },
                        style = MaterialTheme.typography.titleMedium,
                        color = StarlightWhite
                    )
                    Text(
                        text = if (isSandbox) {
                            "Local Sandbox Mode • Offline-Capable"
                        } else {
                            "Signed in with Google • Cloud Synced"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = NebulaMuted
                    )
                }
                OutlinedButton(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, PlasmaRose.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PlasmaRose),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isSandbox) "Exit Sandbox" else "Sign Out")
                }
            }
        }
    }
}
