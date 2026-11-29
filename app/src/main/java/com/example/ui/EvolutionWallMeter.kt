package com.example.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.DiscoveryAchievement
import com.example.model.DynamicAchievement
import com.example.model.EvolutionMetrics
import com.example.model.HistoricalWallMark
import com.example.model.KardashevEvaluation
import com.example.ui.theme.AstralViolet
import com.example.ui.theme.CosmicOutline
import com.example.ui.theme.CosmicOutlineBright
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceElevated
import com.example.ui.theme.EmeraldNebula
import com.example.ui.theme.IonCyan
import com.example.ui.theme.MoltenGold
import com.example.ui.theme.NebulaMuted
import com.example.ui.theme.StarlightWhite

@Composable
fun WallHeightSummaryCard(
    evaluation: KardashevEvaluation,
    onOpenFullWall: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val animatedAggregate by animateFloatAsState(
        targetValue = evaluation.aggregateWallFraction,
        animationSpec = tween(durationMillis = 550),
        label = "aggregateWallBar"
    )
    val animatedLatest by animateFloatAsState(
        targetValue = evaluation.latestWallFraction,
        animationSpec = tween(durationMillis = 550),
        label = "latestWallBar"
    )

    val latestMark = evaluation.passedMarks.lastOrNull()
    val nextMark = evaluation.nextMark

    Surface(
        color = CosmicSurfaceElevated,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MoltenGold.copy(alpha = 0.42f)),
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onOpenFullWall)
            .testTag("kardashev_wall_card")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = if (compact) 10.dp else 13.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Straighten,
                        contentDescription = "Kardashev History Height Wall",
                        tint = MoltenGold,
                        modifier = Modifier.size(17.dp)
                    )
                    Column {
                        Text(
                            text = evaluation.eraTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = StarlightWhite,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!compact) {
                            Text(
                                text = "Kardashev & History Height Wall • ${evaluation.complexityPoints} pts",
                                style = MaterialTheme.typography.labelSmall,
                                color = NebulaMuted
                            )
                        }
                    }
                }

                Surface(
                    color = MoltenGold.copy(alpha = 0.14f),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, MoltenGold.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "Wall Marks",
                            style = MaterialTheme.typography.labelSmall,
                            color = MoltenGold,
                            fontWeight = FontWeight.SemiBold
                        )
                        Icon(
                            imageVector = Icons.Filled.ExpandMore,
                            contentDescription = "Open full height wall",
                            tint = MoltenGold,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            // Dual-Layer Variable Height Ruler Bar
            DualLayerWallBarCanvas(
                aggregateFraction = animatedAggregate,
                latestFraction = animatedLatest,
                marks = EvolutionMetrics.HISTORICAL_MARKS,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (compact) 22.dp else 28.dp)
            )

            // Legend explaining Solid Aggregate vs Translucent Latest Discovery
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = IonCyan,
                        shape = RoundedCornerShape(3.dp),
                        modifier = Modifier.size(width = 12.dp, height = 8.dp)
                    ) {}
                    Text(
                        text = "Solid: Aggregate (K ${"%.2f".format(evaluation.aggregateKardashev)})",
                        style = MaterialTheme.typography.labelSmall,
                        color = IonCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = AstralViolet.copy(alpha = 0.42f),
                        border = BorderStroke(1.dp, AstralViolet),
                        shape = RoundedCornerShape(3.dp),
                        modifier = Modifier.size(width = 12.dp, height = 8.dp)
                    ) {}
                    Text(
                        text = "Ghost: ${evaluation.latestItemName ?: "Latest"} (K ${"%.2f".format(evaluation.latestKardashev)})",
                        style = MaterialTheme.typography.labelSmall,
                        color = AstralViolet,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Historical Height Comparison Line
            val comparisonText = buildString {
                if (!evaluation.planetaryCivReady && evaluation.aggregateKardashev >= 0.78f) {
                    append("🔒 Type I (K 1.00) holds until Planet + Plants + Animals + Human + Hunt/Farm + Architecture")
                } else {
                    if (latestMark != null) {
                        append("${latestMark.emoji} Past ${latestMark.title} (${latestMark.yearLabel})")
                    } else {
                        append("✨ Just above Cosmic Origin")
                    }
                    if (nextMark != null) {
                        append(" • Next: ${nextMark.emoji} ${nextMark.title}")
                    }
                }
            }
            Text(
                text = comparisonText,
                style = MaterialTheme.typography.labelSmall,
                color = StarlightWhite.copy(alpha = 0.86f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DualLayerWallBarCanvas(
    aggregateFraction: Float,
    latestFraction: Float,
    marks: List<HistoricalWallMark>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val barTop = size.height * 0.18f
        val barHeight = size.height * 0.64f
        val radius = CornerRadius(barHeight / 2f, barHeight / 2f)

        // Track background
        drawRoundRect(
            color = CosmicSurface,
            topLeft = Offset(0f, barTop),
            size = Size(size.width, barHeight),
            cornerRadius = radius
        )

        // Solid Aggregate Bar (cumulative height across all discoveries)
        val solidWidth = (size.width * aggregateFraction.coerceIn(0.02f, 1f))
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(IonCyan, MoltenGold)
            ),
            topLeft = Offset(0f, barTop),
            size = Size(solidWidth, barHeight),
            cornerRadius = radius
        )

        // Translucent Latest Discovery Bar (transparent overlay showing the latest item's height)
        val latestWidth = (size.width * latestFraction.coerceIn(0.02f, 1f))
        drawRoundRect(
            color = AstralViolet.copy(alpha = 0.36f),
            topLeft = Offset(0f, 0f),
            size = Size(latestWidth, size.height),
            cornerRadius = CornerRadius(6f, 6f)
        )
        drawRoundRect(
            color = AstralViolet.copy(alpha = 0.9f),
            topLeft = Offset(0f, 0f),
            size = Size(latestWidth, size.height),
            cornerRadius = CornerRadius(6f, 6f),
            style = Stroke(width = 1.6f)
        )

        // Historical "height on the wall" pencil notches
        marks.forEach { mark ->
            val x = size.width * mark.wallFraction
            val passed = aggregateFraction >= mark.wallFraction
            drawLine(
                color = if (passed) StarlightWhite.copy(alpha = 0.9f) else NebulaMuted.copy(alpha = 0.45f),
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = if (mark.kardashevLevel >= 1.0f) 2.6f else 1.5f
            )
        }

        // Sharp translucent target pin at latest item's height
        drawLine(
            color = StarlightWhite,
            start = Offset(latestWidth, 0f),
            end = Offset(latestWidth, size.height),
            strokeWidth = 2.4f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 4f))
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryWallBottomSheet(
    evaluation: KardashevEvaluation,
    onDismiss: () -> Unit
) {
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = MoltenGold.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MoltenGold.copy(alpha = 0.5f)),
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.HistoryEdu,
                        contentDescription = null,
                        tint = MoltenGold,
                        modifier = Modifier.padding(8.dp)
                    )
                }
                Column {
                    Text(
                        text = "Kardashev & History Height Wall",
                        style = MaterialTheme.typography.titleLarge,
                        color = StarlightWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${evaluation.eraTitle} • ${evaluation.complexityPoints} Complexity Pts",
                        style = MaterialTheme.typography.labelSmall,
                        color = IonCyan
                    )
                }
            }

            Text(
                text = "Like pencil height marks on a wall, the Solid Bar tracks your aggregate civilization across all discoveries, while the Translucent Bar highlights where your latest item stands.",
                style = MaterialTheme.typography.bodyMedium,
                color = NebulaMuted
            )

            DualLayerWallBarCanvas(
                aggregateFraction = evaluation.aggregateWallFraction,
                latestFraction = evaluation.latestWallFraction,
                marks = EvolutionMetrics.HISTORICAL_MARKS,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp)
            )

            // Vertical Wall Notches (top cosmic Type III down to prehistoric fire)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                EvolutionMetrics.HISTORICAL_MARKS.reversed().forEach { mark ->
                    val reachedAggregate = evaluation.aggregateKardashev >= mark.kardashevLevel
                    val reachedLatest = evaluation.latestKardashev >= mark.kardashevLevel
                    val borderColor = when {
                        reachedAggregate -> MoltenGold.copy(alpha = 0.65f)
                        reachedLatest -> AstralViolet.copy(alpha = 0.65f)
                        else -> CosmicOutline
                    }
                    Surface(
                        color = when {
                            reachedAggregate -> MoltenGold.copy(alpha = 0.10f)
                            reachedLatest -> AstralViolet.copy(alpha = 0.10f)
                            else -> CosmicSurfaceElevated.copy(alpha = 0.55f)
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, borderColor),
                        modifier = Modifier.fillMaxWidth()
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = mark.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (reachedAggregate || reachedLatest) StarlightWhite else NebulaMuted,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "• ${mark.yearLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (reachedAggregate) MoltenGold else NebulaMuted
                                    )
                                }
                                Text(
                                    text = "${mark.figureOrBreakthrough} (${mark.discipline})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NebulaMuted
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "K ${"%.2f".format(mark.kardashevLevel)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (reachedAggregate) MoltenGold else IonCyan,
                                    fontWeight = FontWeight.Bold
                                )
                                val badge = when {
                                    reachedAggregate -> "PASSED"
                                    reachedLatest -> "LATEST"
                                    else -> "LOCKED"
                                }
                                Text(
                                    text = badge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = when {
                                        reachedAggregate -> EmeraldNebula
                                        reachedLatest -> AstralViolet
                                        else -> NebulaMuted.copy(alpha = 0.65f)
                                    }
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
fun DiscoveryAchievementsStrip(
    achievements: List<DiscoveryAchievement>,
    dynamicAchievements: List<DynamicAchievement> = emptyList(),
    onUseRelicInCrucible: (DiscoveryAchievement) -> Unit = {},
    onOpenWorkbenchWithRelic: (DiscoveryAchievement) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val dynamicConverted = remember(dynamicAchievements) {
        dynamicAchievements.map { it.toDiscoveryAchievement() }
    }
    val allCombined = remember(dynamicConverted, achievements) {
        dynamicConverted + achievements
    }
    val unlockedCount = allCombined.count { it.unlocked }
    val easterEggsUnlocked = allCombined.count { it.isEasterEgg && it.unlocked }
    val easterEggsTotal = allCombined.count { it.isEasterEgg }
    var filterMode by androidx.compose.runtime.remember { androidx.compose.runtime.mutableIntStateOf(0) } // 0=All, 1=Dynamic AI, 2=STEM & Wall, 3=Easter Eggs

    val visibleList = when (filterMode) {
        1 -> dynamicConverted
        2 -> achievements.filterNot { it.isEasterEgg }
        3 -> allCombined.filter { it.isEasterEgg }
        else -> allCombined
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = "Discovery Achievements",
                    tint = MoltenGold,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "ACHIEVEMENTS & RELICS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MoltenGold,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "$unlockedCount/${allCombined.size} • ✨ ${dynamicConverted.size} AI • 🥚 $easterEggsUnlocked/$easterEggsTotal",
                style = MaterialTheme.typography.labelSmall,
                color = EmeraldNebula
            )
        }

        LinearProgressIndicator(
            progress = { unlockedCount.toFloat() / allCombined.size.coerceAtLeast(1).toFloat() },
            color = EmeraldNebula,
            trackColor = CosmicOutline,
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(CircleShape)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val tabs = listOf(
                0 to "All (${allCombined.size})",
                1 to "✨ AI Dynamic (${dynamicConverted.size})",
                2 to "STEM & Wall",
                3 to "🥚 Easter Eggs ($easterEggsTotal)"
            )
            tabs.forEach { (idx, label) ->
                val selected = filterMode == idx
                Surface(
                    color = if (selected) MoltenGold.copy(alpha = 0.2f) else CosmicSurface,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, if (selected) MoltenGold else CosmicOutline),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { filterMode = idx }
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) MoltenGold else NebulaMuted,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            visibleList.forEach { badge ->
                val hideSecret = badge.isEasterEgg && !badge.unlocked
                Surface(
                    color = if (badge.unlocked) badge.accent.copy(alpha = 0.14f) else CosmicSurface.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        1.dp,
                        if (badge.unlocked) badge.accent.copy(alpha = 0.7f) else CosmicOutline
                    ),
                    modifier = Modifier
                        .width(214.dp)
                        .testTag("achievement_${badge.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${badge.emoji} ${badge.category}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (badge.unlocked) badge.accent else NebulaMuted,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (badge.unlocked) "✓ Relic Ready" else badge.progressText,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (badge.unlocked) EmeraldNebula else NebulaMuted
                            )
                        }
                        Text(
                            text = if (hideSecret) "🥚 Secret Easter Egg" else badge.title,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (badge.unlocked) StarlightWhite else NebulaMuted,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (hideSecret) "Clue: ${badge.secretHint}" else badge.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = NebulaMuted,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        if (badge.unlocked) {
                            Surface(
                                color = CosmicSurfaceElevated,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, badge.accent.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Relic: ${badge.relicEmoji} ${badge.relicName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = badge.accent,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    color = IonCyan.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, IonCyan.copy(alpha = 0.55f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onUseRelicInCrucible(badge) }
                                        .testTag("use_relic_crucible_${badge.id}")
                                ) {
                                    Text(
                                        text = "⚡ Crucible",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = IonCyan,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
                                    )
                                }
                                Surface(
                                    color = MoltenGold.copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, MoltenGold.copy(alpha = 0.65f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onOpenWorkbenchWithRelic(badge) }
                                        .testTag("use_relic_workbench_${badge.id}")
                                ) {
                                    Text(
                                        text = "🛠️ Bench",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MoltenGold,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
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
