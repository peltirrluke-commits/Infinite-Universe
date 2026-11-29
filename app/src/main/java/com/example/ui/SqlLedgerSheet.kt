package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ledger.ArchivedHistoryEntity
import com.example.data.ledger.ElementUsageStatEntity
import com.example.data.ledger.LedgerSortMode
import com.example.data.ledger.SynthesisEventEntity
import com.example.model.DiscoveredElement
import com.example.model.RarityTier
import com.example.ui.theme.AstralViolet
import com.example.ui.theme.CosmicOutline
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceElevated
import com.example.ui.theme.EmeraldNebula
import com.example.ui.theme.IonCyan
import com.example.ui.theme.MoltenGold
import com.example.ui.theme.NebulaMuted
import com.example.ui.theme.StarlightWhite

private enum class HistoryLedgerTab {
    USAGE,
    COLLISIONS,
    ARCHIVE
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SqlLedgerSheet(
    stats: List<ElementUsageStatEntity>,
    events: List<SynthesisEventEntity>,
    archivedHistory: List<ArchivedHistoryEntity> = emptyList(),
    sortMode: LedgerSortMode,
    elementsBySlug: Map<String, DiscoveredElement>,
    onSelectSortMode: (LedgerSortMode) -> Unit,
    onDockElement: (DiscoveredElement) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var activeTab by remember { mutableStateOf(HistoryLedgerTab.USAGE) }

    val totalReactantUses = remember(stats) { stats.sumOf { it.timesUsedAsReactant } }
    val totalCrafts = remember(stats) { stats.sumOf { it.timesCrafted } }
    val filteredStats = remember(stats, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) stats else stats.filter {
            it.name.contains(q, ignoreCase = true) ||
                it.rarityTier.contains(q, ignoreCase = true) ||
                it.lastCondition.contains(q, ignoreCase = true)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = CosmicSurface,
        contentColor = StarlightWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = EmeraldNebula.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, EmeraldNebula.copy(alpha = 0.55f)),
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.History,
                            contentDescription = "History and Telemetry Ledger",
                            tint = EmeraldNebula,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "HISTORY & TELEMETRY",
                        style = MaterialTheme.typography.titleLarge,
                        color = StarlightWhite
                    )
                    Text(
                        text = "Chronological Discovery Sheet • Auto-Archived History",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldNebula
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close History Sheet",
                        tint = NebulaMuted
                    )
                }
            }

            // Summary KPI Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LedgerKpiPill(
                    label = "Indexed",
                    value = "${stats.size}",
                    accent = IonCyan,
                    modifier = Modifier.weight(1f)
                )
                LedgerKpiPill(
                    label = "Reactant Uses",
                    value = "$totalReactantUses",
                    accent = MoltenGold,
                    modifier = Modifier.weight(1f)
                )
                LedgerKpiPill(
                    label = "Total Crafts",
                    value = "$totalCrafts",
                    accent = EmeraldNebula,
                    modifier = Modifier.weight(1f)
                )
            }

            // Mode Toggle: Usage Sheet vs Collisions vs Shorthand Archive
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = activeTab == HistoryLedgerTab.USAGE,
                    onClick = { activeTab = HistoryLedgerTab.USAGE },
                    label = { Text("Usage (${stats.size})", style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EmeraldNebula.copy(alpha = 0.2f),
                        selectedLabelColor = EmeraldNebula,
                        containerColor = CosmicSurfaceElevated,
                        labelColor = NebulaMuted
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("ledger_tab_stats")
                )
                FilterChip(
                    selected = activeTab == HistoryLedgerTab.COLLISIONS,
                    onClick = { activeTab = HistoryLedgerTab.COLLISIONS },
                    label = { Text("Collisions (${events.size})", style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = IonCyan.copy(alpha = 0.2f),
                        selectedLabelColor = IonCyan,
                        containerColor = CosmicSurfaceElevated,
                        labelColor = NebulaMuted
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("ledger_tab_events")
                )
                FilterChip(
                    selected = activeTab == HistoryLedgerTab.ARCHIVE,
                    onClick = { activeTab = HistoryLedgerTab.ARCHIVE },
                    label = {
                        Text(
                            text = "Archive (${archivedHistory.size})",
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AstralViolet.copy(alpha = 0.22f),
                        selectedLabelColor = AstralViolet,
                        containerColor = CosmicSurfaceElevated,
                        labelColor = NebulaMuted
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("ledger_tab_archive")
                )
            }

            when (activeTab) {
                HistoryLedgerTab.USAGE -> {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                text = "Filter history by element, rarity, condition...",
                                style = MaterialTheme.typography.bodySmall,
                                color = NebulaMuted
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "Search history",
                                tint = NebulaMuted
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Clear", tint = NebulaMuted)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldNebula,
                            unfocusedBorderColor = CosmicOutline,
                            focusedContainerColor = CosmicSurfaceElevated,
                            unfocusedContainerColor = CosmicSurfaceElevated,
                            focusedTextColor = StarlightWhite,
                            unfocusedTextColor = StarlightWhite
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LedgerSortMode.entries.forEach { mode ->
                            val selected = sortMode == mode
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectSortMode(mode) },
                                label = { Text(mode.label, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = IonCyan.copy(alpha = 0.2f),
                                    selectedLabelColor = IonCyan,
                                    containerColor = CosmicSurfaceElevated,
                                    labelColor = NebulaMuted
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = CosmicOutline,
                                    selectedBorderColor = IonCyan
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("ledger_sort_${mode.name.lowercase()}")
                            )
                        }
                    }

                    // Spreadsheet Column Header
                    Surface(
                        color = CosmicSurfaceElevated,
                        shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
                        border = BorderStroke(1.dp, CosmicOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "#",
                                style = MaterialTheme.typography.labelSmall,
                                color = NebulaMuted,
                                modifier = Modifier.width(26.dp)
                            )
                            Text(
                                text = "ELEMENT",
                                style = MaterialTheme.typography.labelSmall,
                                color = IonCyan,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "USES",
                                style = MaterialTheme.typography.labelSmall,
                                color = MoltenGold,
                                textAlign = TextAlign.End,
                                modifier = Modifier.width(48.dp)
                            )
                            Text(
                                text = "CRAFTS",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldNebula,
                                textAlign = TextAlign.End,
                                modifier = Modifier.width(56.dp)
                            )
                        }
                    }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 180.dp, max = 360.dp)
                            .testTag("sql_ledger_list")
                    ) {
                        itemsIndexed(filteredStats, key = { _, row -> row.slug }) { index, row ->
                            val rarity = RarityTier.entries.firstOrNull {
                                it.name.equals(row.rarityTier, ignoreCase = true)
                            } ?: RarityTier.COMMON
                            val dockable = elementsBySlug[row.slug]
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = dockable != null) {
                                        if (dockable != null) {
                                            onDockElement(dockable)
                                            onDismiss()
                                        }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${index + 1}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    color = NebulaMuted,
                                    modifier = Modifier.width(26.dp)
                                )
                                Text(
                                    text = row.emoji,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.width(26.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = row.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = StarlightWhite,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${rarity.badgeText} • ${row.lastCondition}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = rarity.color,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "${row.timesUsedAsReactant}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                    color = if (row.timesUsedAsReactant > 0) MoltenGold else NebulaMuted,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.width(48.dp)
                                )
                                Text(
                                    text = "${row.timesCrafted}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                    color = if (row.timesCrafted > 0) EmeraldNebula else NebulaMuted,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.width(56.dp)
                                )
                            }
                            HorizontalDivider(color = CosmicOutline.copy(alpha = 0.45f))
                        }
                    }
                    Text(
                        text = "Tip: Tap any row to dock that discovery straight into your Crucible.",
                        style = MaterialTheme.typography.labelSmall,
                        color = NebulaMuted
                    )
                }

                HistoryLedgerTab.COLLISIONS -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 180.dp, max = 380.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (events.isEmpty()) {
                            item {
                                Surface(
                                    color = CosmicSurfaceElevated,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, CosmicOutline),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "No synthesis collisions logged yet. Combine reactants in the Crucible to populate your chronological History log.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NebulaMuted,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            }
                        } else {
                            itemsIndexed(events, key = { _, ev -> ev.id }) { _, ev ->
                                Surface(
                                    color = CosmicSurfaceElevated,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, CosmicOutline),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(text = ev.resultEmoji, style = MaterialTheme.typography.titleLarge)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${ev.reactantNames} → ${ev.resultName}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = StarlightWhite,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${ev.chamberId.uppercase()} • ${ev.conditionId}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = NebulaMuted
                                            )
                                        }
                                        Surface(
                                            color = if (ev.wasRecalled) AstralViolet.copy(alpha = 0.16f) else EmeraldNebula.copy(alpha = 0.16f),
                                            shape = CircleShape
                                        ) {
                                            Text(
                                                text = if (ev.wasRecalled) "RECALLED" else "FORGED",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (ev.wasRecalled) AstralViolet else EmeraldNebula,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                HistoryLedgerTab.ARCHIVE -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 180.dp, max = 380.dp)
                            .testTag("history_archive_list"),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (archivedHistory.isEmpty()) {
                            item {
                                Surface(
                                    color = CosmicSurfaceElevated,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, CosmicOutline),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "No archived shorthand batches yet. Once active collisions pass 100 entries or Nova hands off a fresh window, older events fold neatly here in chronological shorthand.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NebulaMuted,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            }
                        } else {
                            itemsIndexed(archivedHistory, key = { _, entry -> entry.id }) { _, entry ->
                                Surface(
                                    color = CosmicSurfaceElevated,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, AstralViolet.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = entry.batchLabel,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = AstralViolet,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Surface(
                                                color = AstralViolet.copy(alpha = 0.16f),
                                                shape = CircleShape
                                            ) {
                                                Text(
                                                    text = "${entry.archivedEventCount} reactions",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = AstralViolet,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = entry.shorthandSummary,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = StarlightWhite.copy(alpha = 0.9f)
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
}

@Composable
private fun LedgerKpiPill(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = CosmicSurfaceElevated,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                color = accent,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = NebulaMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
