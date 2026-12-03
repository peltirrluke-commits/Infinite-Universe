package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.BureauDossierEvaluator
import com.example.model.CodexChapterSummary
import com.example.model.CodexOrganizer
import com.example.model.CraftRecipe
import com.example.model.DiscoveredElement
import com.example.model.DiscoveryAchievement
import com.example.model.EnrichedElement
import com.example.model.EvolutionMetrics
import com.example.model.ForgeWorlds
import com.example.model.IndexedDiscovery
import com.example.model.RarityTier
import com.example.model.ScaleTier
import com.example.model.TimelineNode
import com.example.ui.theme.AstralViolet
import com.example.ui.theme.CosmicOutline
import com.example.ui.theme.CosmicOutlineBright
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceElevated
import com.example.ui.theme.EmeraldNebula
import com.example.ui.theme.IonCyan
import com.example.ui.theme.MoltenGold
import com.example.ui.theme.MythicalPurple
import com.example.ui.theme.NebulaMuted
import com.example.ui.theme.ScalePlanetColor
import com.example.ui.theme.StarlightWhite
import com.example.ui.theme.VoidObsidian

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CodexScreen(
    elements: List<EnrichedElement>,
    recipes: List<CraftRecipe> = emptyList(),
    interactive: ForgeInteractiveState,
    onSearchChanged: (String) -> Unit,
    onSelectRarity: (RarityTier?) -> Unit,
    onSelectScale: (ScaleTier?) -> Unit,
    onSelectTag: (String?) -> Unit = {},
    onClearAllFilters: () -> Unit = {},
    onToggleSortOrder: () -> Unit = {},
    onInspectElement: (EnrichedElement?) -> Unit,
    onDockToForge: (DiscoveredElement) -> Unit,
    onOpenHistoryWall: () -> Unit = {},
    onUseRelicInCrucible: (DiscoveryAchievement) -> Unit = {},
    onOpenWorkbenchWithRelic: (DiscoveryAchievement) -> Unit = {},
    onOpenWorkbenchWithElement: (DiscoveredElement) -> Unit = {},
    onToggleTimelineMode: (Boolean) -> Unit = {},
    onLoadRecipeIntoCrucible: (CraftRecipe) -> Unit = {},
    onOpenCoinDialog: (EnrichedElement) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val chapters = remember(elements) { CodexOrganizer.buildChapters(elements) }
    val unlockedChaptersCount = remember(chapters) { chapters.count { it.unlocked } }
    val dynamicTopics = remember(elements) { CodexOrganizer.extractDynamicTopics(elements) }
    val indexedAll = remember(elements, interactive.codexShowNewestFirst) {
        CodexOrganizer.indexChronologically(elements, newestFirst = interactive.codexShowNewestFirst)
    }
    val kardashevEval = remember(elements, recipes, interactive.inspectedElement, interactive.latestOutcome) {
        EvolutionMetrics.evaluateEvolution(
            elements = elements,
            recipes = recipes,
            highlightedElement = interactive.inspectedElement ?: interactive.latestOutcome?.primary
        )
    }
    val achievements = remember(elements, recipes, kardashevEval) {
        EvolutionMetrics.evaluateAchievements(elements, recipes, kardashevEval)
    }

    val filtered = remember(
        indexedAll,
        interactive.selectedRarityFilter,
        interactive.selectedScaleFilter,
        interactive.selectedTagFilter,
        interactive.searchQuery
    ) {
        indexedAll.filter { indexed ->
            val item = indexed.item
            val matchesRarity = interactive.selectedRarityFilter == null || item.rarity == interactive.selectedRarityFilter
            val matchesScale = interactive.selectedScaleFilter == null || item.scale == interactive.selectedScaleFilter
            val matchesTag = interactive.selectedTagFilter == null || item.element.tags.any {
                it.equals(interactive.selectedTagFilter, ignoreCase = true)
            }
            val q = interactive.searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                item.element.name.contains(q, ignoreCase = true) ||
                item.element.symbolOrFormula.contains(q, ignoreCase = true) ||
                item.element.lore.contains(q, ignoreCase = true)
            matchesRarity && matchesScale && matchesTag && matchesQuery
        }
    }

    val hasActiveFilters = interactive.selectedRarityFilter != null ||
        interactive.selectedScaleFilter != null ||
        interactive.selectedTagFilter != null ||
        interactive.searchQuery.isNotBlank()

    val timelineNodes = remember(
        filtered,
        kardashevEval,
        interactive.codexShowNewestFirst,
        interactive.codexTimelineMode
    ) {
        if (interactive.codexTimelineMode) {
            BureauDossierEvaluator.buildInterleavedTimeline(
                indexedDiscoveries = filtered,
                kardashev = kardashevEval,
                newestFirst = interactive.codexShowNewestFirst
            )
        } else {
            emptyList()
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Codex Chapter Progress Header
        item {
            Surface(
                color = CosmicSurfaceElevated,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, IonCyan.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = "Codex Chapters",
                                tint = IonCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "COSMIC CODEX CHAPTERS",
                                style = MaterialTheme.typography.labelLarge,
                                color = StarlightWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "$unlockedChaptersCount / ${ScaleTier.entries.size} Open • ${elements.size} Entries",
                            style = MaterialTheme.typography.labelSmall,
                            color = MoltenGold
                        )
                    }

                    LinearProgressIndicator(
                        progress = { unlockedChaptersCount.toFloat() / ScaleTier.entries.size.toFloat() },
                        color = MoltenGold,
                        trackColor = CosmicOutline,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                    )
                }
            }
        }

        // 1b. Kardashev & History Height Wall Ruler
        item {
            WallHeightSummaryCard(
                evaluation = kardashevEval,
                onOpenFullWall = onOpenHistoryWall
            )
        }

        // 1c. Discovery Achievements & Combinable Easter Egg + AI Relics
        item {
            DiscoveryAchievementsStrip(
                achievements = achievements,
                dynamicAchievements = interactive.dynamicAchievements,
                onUseRelicInCrucible = onUseRelicInCrucible,
                onOpenWorkbenchWithRelic = onOpenWorkbenchWithRelic
            )
        }

        // 2. Progressive Tappable Chapter Books
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                chapters.forEach { chapter ->
                    CodexChapterCard(
                        chapter = chapter,
                        isSelected = interactive.selectedScaleFilter == chapter.scale,
                        onClick = { onSelectScale(chapter.scale) }
                    )
                }
            }
        }

        // 3. AI-Discovered Topic Categories (dynamically opened from AI tags)
        if (dynamicTopics.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "EMERGENT AI TOPICS",
                        style = MaterialTheme.typography.labelSmall,
                        color = AstralViolet
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        dynamicTopics.forEach { (tag, count) ->
                            val selected = interactive.selectedTagFilter == tag
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectTag(tag) },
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
                                    .testTag("codex_topic_$tag")
                            )
                        }
                    }
                }
            }
        }

        // 4. Rarity Filters & Search Input
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RarityTier.entries.forEach { tier ->
                        val count = elements.count { it.rarity == tier }
                        val selected = interactive.selectedRarityFilter == tier
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectRarity(tier) },
                            label = {
                                Text(
                                    text = "${tier.label} ($count)",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = tier.color.copy(alpha = 0.2f),
                                selectedLabelColor = tier.color,
                                containerColor = CosmicSurface,
                                labelColor = NebulaMuted
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = CosmicOutline,
                                selectedBorderColor = tier.color
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("rarity_filter_${tier.label.lowercase()}")
                        )
                    }
                }

                OutlinedTextField(
                    value = interactive.searchQuery,
                    onValueChange = onSearchChanged,
                    placeholder = {
                        Text(
                            text = "Search Codex by name, formula, or lore...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NebulaMuted
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = "Search Codex", tint = NebulaMuted)
                    },
                    trailingIcon = {
                        if (interactive.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChanged("") }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search", tint = NebulaMuted)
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
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // 5. Chronological Discovery Feed Header ("Order Found" / "Latest First" + Timeline Toggle)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        val activeTitle = when {
                            interactive.selectedScaleFilter != null ->
                                "Ch. ${interactive.selectedScaleFilter.romanNumeral} • ${interactive.selectedScaleFilter.chapterTitle}"
                            interactive.selectedTagFilter != null -> "Topic • #${interactive.selectedTagFilter}"
                            interactive.codexTimelineMode -> "DISCOVERY TIMELINE (${filtered.size})"
                            else -> "ALL DISCOVERIES (${filtered.size})"
                        }
                        Text(
                            text = activeTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = IonCyan,
                            fontWeight = FontWeight.Bold
                        )
                        if (hasActiveFilters) {
                            TextButton(
                                onClick = onClearAllFilters,
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier.height(28.dp)
                            ) {
                                Text(
                                    text = "← Show All Chapters & Full Timeline",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MoltenGold
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = if (interactive.codexTimelineMode) MoltenGold.copy(alpha = 0.2f) else CosmicSurface,
                            shape = CircleShape,
                            border = BorderStroke(
                                1.dp,
                                if (interactive.codexTimelineMode) MoltenGold else CosmicOutlineBright
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable { onToggleTimelineMode(!interactive.codexTimelineMode) }
                                .testTag("codex_timeline_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (interactive.codexTimelineMode) Icons.Filled.Timeline else Icons.Filled.ViewAgenda,
                                    contentDescription = "Toggle Discovery Timeline view",
                                    tint = if (interactive.codexTimelineMode) MoltenGold else NebulaMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (interactive.codexTimelineMode) "Timeline" else "Feed",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (interactive.codexTimelineMode) MoltenGold else StarlightWhite
                                )
                            }
                        }

                        Surface(
                            color = CosmicSurface,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, CosmicOutlineBright),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable(onClick = onToggleSortOrder)
                                .testTag("codex_sort_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SwapVert,
                                    contentDescription = "Toggle chronological order",
                                    tint = IonCyan,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (interactive.codexShowNewestFirst) "Latest" else "Order Found",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StarlightWhite
                                )
                            }
                        }
                    }
                }
            }
        }

        // 6. Chronological Entries OR Woven Vertical Discovery Timeline
        if (filtered.isEmpty() && !interactive.codexTimelineMode) {
            item {
                Surface(
                    color = CosmicSurface,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, CosmicOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Science,
                            contentDescription = null,
                            tint = NebulaMuted,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No entries recorded for these filters yet.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = NebulaMuted
                        )
                    }
                }
            }
        } else if (interactive.codexTimelineMode) {
            items(
                items = timelineNodes,
                key = { it.key }
            ) { node ->
                when (node) {
                    is TimelineNode.DiscoveryNode -> {
                        TimelineDiscoveryRow(
                            node = node,
                            onClick = { onInspectElement(node.element) }
                        )
                    }
                    is TimelineNode.HistoricalMarkNode -> {
                        TimelineHistoricalMarkRow(node = node)
                    }
                }
            }
        } else {
            items(
                items = filtered,
                key = { it.item.element.slug }
            ) { indexed ->
                CodexItemCard(
                    indexed = indexed,
                    onClick = { onInspectElement(indexed.item) }
                )
            }
        }
    }

    interactive.inspectedElement?.let { inspected ->
        val usedInRecipes = remember(inspected, recipes) {
            recipes.filter { recipe ->
                recipe.ingredientNames.any { it.equals(inspected.element.name, ignoreCase = true) }
            }.take(6)
        }
        val forgedFromRecipe = remember(inspected, recipes) {
            recipes.firstOrNull { it.primarySlug == inspected.element.slug }
        }
        val originIngredientElements = remember(inspected, forgedFromRecipe, elements) {
            val rawNames = forgedFromRecipe?.ingredientNames ?: inspected.element.recipeFormula
                .substringBefore(" (")
                .split("+")
                .map { it.trim() }
                .filter { it.isNotBlank() && !it.equals("Static Corner Anchor", ignoreCase = true) && !it.equals("Big Bang Origin", ignoreCase = true) }
            rawNames.mapNotNull { ingName ->
                elements.firstOrNull { it.element.name.equals(ingName, ignoreCase = true) }
            }
        }

        ModalBottomSheet(
            onDismissRequest = { onInspectElement(null) },
            containerColor = CosmicSurface,
            contentColor = StarlightWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        color = CosmicSurfaceElevated,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, inspected.rarity.color.copy(alpha = 0.65f)),
                        modifier = Modifier.size(64.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = inspected.element.emoji,
                                style = MaterialTheme.typography.displaySmall
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = inspected.element.name,
                            style = MaterialTheme.typography.headlineSmall,
                            color = StarlightWhite
                        )
                        if (inspected.element.symbolOrFormula.isNotBlank()) {
                            Text(
                                text = inspected.element.symbolOrFormula,
                                style = MaterialTheme.typography.labelMedium,
                                color = IonCyan
                            )
                        }
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RarityBadge(rarity = inspected.rarity)
                    when {
                        inspected.isPurpleMythical -> MythicalPurpleBadge(
                            label = inspected.firstDiscovererLabel ?: "Mythical Discovery"
                        )
                        inspected.isGoldFirstDiscovery -> FirstDiscoveredGoldBadge(
                            label = inspected.firstDiscovererLabel ?: "First Real-World Discovery"
                        )
                    }
                    ScaleBadge(scale = inspected.scale)
                    DirectionBadge(direction = inspected.direction)
                    ForgeWorlds.extractWorldTag(inspected.element)?.let { worldSlug ->
                        Surface(
                            color = ScalePlanetColor.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, ScalePlanetColor.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = "🌍 $worldSlug",
                                style = MaterialTheme.typography.labelSmall,
                                color = ScalePlanetColor,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                Surface(
                    color = CosmicSurfaceElevated,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CosmicOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (inspected.globalCount <= 1L && inspected.rarity == RarityTier.UNIQUE) {
                                "GLOBAL STATUS: 1 of 1 — Only you have forged this!"
                            } else {
                                "GLOBAL STATUS: Forged by ${inspected.globalCount} explorers"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = inspected.rarity.color
                        )
                        inspected.firstDiscovererLabel?.let { attr ->
                            Text(
                                text = "ATTRIBUTION: $attr",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (inspected.isPurpleMythical) MythicalPurple else MoltenGold
                            )
                        }
                        Text(
                            text = "ORIGIN: ${inspected.element.recipeFormula.ifBlank { "Primordial" }}",
                            style = MaterialTheme.typography.labelSmall,
                            color = NebulaMuted
                        )
                        Text(
                            text = "CHAPTER ${inspected.scale.romanNumeral}: ${inspected.scale.chapterTitle}",
                            style = MaterialTheme.typography.labelSmall,
                            color = inspected.scale.color
                        )
                    }
                }

                if (inspected.canBeCoined) {
                    OutlinedButton(
                        onClick = { onOpenCoinDialog(inspected) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MythicalPurple.copy(alpha = 0.8f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MythicalPurple),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("codex_coin_mythical_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (inspected.element.coinedByPlayer) {
                                "Rename Mythical Discovery"
                            } else {
                                "Coin Mythical Name"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Tappable Origin Ingredient Links
                if (originIngredientElements.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "SYNTHESIZED FROM (TAP TO INSPECT)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MoltenGold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            originIngredientElements.forEach { ing ->
                                Surface(
                                    color = CosmicSurfaceElevated,
                                    shape = CircleShape,
                                    border = BorderStroke(1.dp, ing.scale.color.copy(alpha = 0.6f)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(CircleShape)
                                        .clickable { onInspectElement(ing) }
                                        .testTag("codex_ingredient_link_${ing.element.slug}")
                                ) {
                                    Text(
                                        text = "${ing.element.emoji} ${ing.element.name}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = StarlightWhite,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Text(
                    text = inspected.element.lore.ifBlank { "Recorded in your Cosmic Codex." },
                    style = MaterialTheme.typography.bodyLarge,
                    color = StarlightWhite.copy(alpha = 0.94f)
                )

                if (usedInRecipes.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "KNOWN REACTIONS USING ${inspected.element.name.uppercase()} (TAP TO LOAD)",
                            style = MaterialTheme.typography.labelSmall,
                            color = IonCyan
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            usedInRecipes.forEach { recipe ->
                                Surface(
                                    color = CosmicSurfaceElevated,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, IonCyan.copy(alpha = 0.5f)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onLoadRecipeIntoCrucible(recipe) }
                                        .testTag("codex_recipe_link_${recipe.comboKey}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Text(
                                            text = "${recipe.ingredientNames.joinToString(" + ")} → ${recipe.primaryEmoji} ${recipe.primaryName}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = StarlightWhite
                                        )
                                        Icon(
                                            imageVector = Icons.Filled.PlayArrow,
                                            contentDescription = "Load recipe into Crucible",
                                            tint = IonCyan,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            onDockToForge(inspected.element)
                            onInspectElement(null)
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MoltenGold,
                            contentColor = VoidObsidian
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .minimumInteractiveComponentSize()
                    ) {
                        Text(
                            text = "Load into Crucible",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            onInspectElement(null)
                            onOpenWorkbenchWithElement(inspected.element)
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, EmeraldNebula.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldNebula),
                        modifier = Modifier
                            .height(50.dp)
                            .minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Build,
                            contentDescription = "Upgrade on Workbench",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Bench",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CodexChapterCard(
    chapter: CodexChapterSummary,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val scale = chapter.scale
    val borderColor = when {
        isSelected -> scale.color
        chapter.unlocked -> scale.color.copy(alpha = 0.45f)
        else -> CosmicOutline
    }
    val containerColor = when {
        isSelected -> scale.color.copy(alpha = 0.18f)
        chapter.unlocked -> CosmicSurfaceElevated
        else -> CosmicSurface.copy(alpha = 0.65f)
    }

    Surface(
        color = containerColor,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(if (isSelected) 1.8.dp else 1.dp, borderColor),
        modifier = Modifier
            .width(156.dp)
            .alpha(if (chapter.unlocked) 1f else 0.72f)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("codex_chapter_${scale.id}")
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
                    text = if (chapter.unlocked) scale.chapterEmoji else "🔒",
                    style = MaterialTheme.typography.titleMedium
                )
                Surface(
                    color = if (chapter.unlocked) scale.color.copy(alpha = 0.16f) else CosmicSurface,
                    shape = CircleShape
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        if (!chapter.unlocked) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = "Locked chapter",
                                tint = NebulaMuted,
                                modifier = Modifier.size(10.dp)
                            )
                        }
                        Text(
                            text = if (chapter.unlocked) "${chapter.count}" else "0",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (chapter.unlocked) scale.color else NebulaMuted,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Text(
                text = "Ch. ${scale.romanNumeral} • ${scale.label}",
                style = MaterialTheme.typography.labelMedium,
                color = if (chapter.unlocked) StarlightWhite else NebulaMuted,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = if (chapter.unlocked && chapter.latestItem != null) {
                    "Latest: ${chapter.latestItem.element.name}"
                } else {
                    scale.unlockHint
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (chapter.unlocked) scale.color else NebulaMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CodexItemCard(
    indexed: IndexedDiscovery,
    onClick: () -> Unit
) {
    val item = indexed.item
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
        border = BorderStroke(1.dp, item.rarity.color.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag("codex_card_${item.element.slug}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    color = CosmicSurfaceElevated,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CosmicOutline),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = item.element.emoji,
                            style = MaterialTheme.typography.headlineSmall
                        )
                    }
                }
                Text(
                    text = "#${indexed.discoveryNumber}",
                    style = MaterialTheme.typography.labelSmall,
                    color = NebulaMuted
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = item.element.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = StarlightWhite,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (item.element.symbolOrFormula.isNotBlank()) {
                        Text(
                            text = item.element.symbolOrFormula,
                            style = MaterialTheme.typography.labelMedium,
                            color = IonCyan
                        )
                    }
                }

                Text(
                    text = item.element.lore.ifBlank { item.element.recipeFormula },
                    style = MaterialTheme.typography.bodySmall,
                    color = StarlightWhite.copy(alpha = 0.85f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ScaleBadge(scale = item.scale)
                    RarityBadge(rarity = item.rarity)
                    ForgeWorlds.extractWorldTag(item.element)?.let { worldSlug ->
                        Text(
                            text = "🌍 $worldSlug",
                            style = MaterialTheme.typography.labelSmall,
                            color = ScalePlanetColor,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                    }
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (item.globalCount <= 1L && item.rarity == RarityTier.UNIQUE) {
                        "1 / 1"
                    } else {
                        "${item.globalCount}x"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = item.rarity.color,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun TimelineDiscoveryRow(
    node: TimelineNode.DiscoveryNode,
    onClick: () -> Unit
) {
    val item = node.element
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .testTag("timeline_discovery_${item.element.slug}"),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Left vertical spine column
        Column(
            modifier = Modifier
                .width(26.dp)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(14.dp)
                    .background(IonCyan.copy(alpha = 0.45f))
            )
            Surface(
                color = item.scale.color,
                shape = CircleShape,
                border = BorderStroke(2.dp, StarlightWhite.copy(alpha = 0.8f)),
                modifier = Modifier.size(14.dp)
            ) {}
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .weight(1f)
                    .background(IonCyan.copy(alpha = 0.45f))
            )
        }

        Surface(
            color = CosmicSurface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, item.scale.color.copy(alpha = 0.42f)),
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 8.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onClick)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = item.element.emoji,
                    style = MaterialTheme.typography.headlineSmall
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "#${node.discoveryNumber} ${item.element.name}",
                            style = MaterialTheme.typography.titleSmall,
                            color = StarlightWhite,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Text(
                            text = "K ${"%.2f".format(node.kardashevHeight)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = IonCyan
                        )
                    }
                    Text(
                        text = item.element.lore.ifBlank { item.element.recipeFormula },
                        style = MaterialTheme.typography.bodySmall,
                        color = NebulaMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun TimelineHistoricalMarkRow(
    node: TimelineNode.HistoricalMarkNode
) {
    val mark = node.mark
    val accent = when {
        node.reachedByAggregate -> MoltenGold
        node.reachedByLatest -> AstralViolet
        else -> NebulaMuted
    }
    val statusText = when {
        node.reachedByAggregate -> "PASSED"
        node.reachedByLatest -> "LATEST REACH"
        else -> "AHEAD"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .testTag("timeline_mark_${mark.id}"),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(
            modifier = Modifier
                .width(26.dp)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(14.dp)
                    .background(accent.copy(alpha = 0.6f))
            )
            Surface(
                color = if (node.reachedByAggregate || node.reachedByLatest) accent else CosmicSurface,
                shape = RoundedCornerShape(4.dp),
                border = BorderStroke(1.5.dp, accent),
                modifier = Modifier.size(16.dp)
            ) {}
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .weight(1f)
                    .background(accent.copy(alpha = 0.6f))
            )
        }

        Surface(
            color = if (node.reachedByAggregate) MoltenGold.copy(alpha = 0.12f) else CosmicSurfaceElevated.copy(alpha = 0.72f),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 8.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = mark.emoji,
                    style = MaterialTheme.typography.titleLarge
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${mark.yearLabel} • ${mark.title}",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (node.reachedByAggregate || node.reachedByLatest) accent else StarlightWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${mark.figureOrBreakthrough} (${mark.discipline})",
                        style = MaterialTheme.typography.bodySmall,
                        color = NebulaMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "K ${"%.2f".format(mark.kardashevLevel)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (node.reachedByAggregate) EmeraldNebula else accent
                    )
                }
            }
        }
    }
}
