package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.BureauIncidentSpec
import com.example.model.CornerAnchor
import com.example.model.CrucibleVisualAura
import com.example.model.DetectorCharge
import com.example.model.DetectorMassClass
import com.example.model.DetectorTelemetry
import com.example.model.DiscoveredElement
import com.example.model.ForgeCondition
import com.example.model.GhostSlotStatus
import com.example.model.NovaFieldAlert
import com.example.model.RarityTier
import com.example.model.ReactionAnimationType
import com.example.model.ReactionDirection
import com.example.model.ScaleTier
import com.example.ui.theme.AstralViolet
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
import com.example.ui.theme.ScaleConsciousnessColor
import com.example.ui.theme.ScaleLifeTechColor
import com.example.ui.theme.StarlightWhite
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun CosmicStarfieldBackdrop(
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    accentColor.copy(alpha = 0.14f),
                    Color(0xFF0B0F20),
                    Color(0xFF070913)
                ),
                center = Offset(size.width * 0.5f, size.height * 0.34f),
                radius = size.maxDimension * 0.72f
            )
        )
        // Deterministic subtle starfield dots
        val count = 36
        for (i in 0 until count) {
            val fx = ((i * 73 + 19) % 97) / 97f
            val fy = ((i * 41 + 31) % 89) / 89f
            val r = if (i % 5 == 0) 2.2f else 1.2f
            val alpha = if (i % 3 == 0) 0.32f else 0.14f
            drawCircle(
                color = StarlightWhite.copy(alpha = alpha),
                radius = r,
                center = Offset(size.width * fx, size.height * fy)
            )
        }
    }
}

@Composable
fun RarityBadge(
    rarity: RarityTier,
    modifier: Modifier = Modifier
) {
    Surface(
        color = rarity.color.copy(alpha = 0.15f),
        shape = CircleShape,
        border = BorderStroke(1.dp, rarity.color.copy(alpha = 0.65f)),
        modifier = modifier
    ) {
        Text(
            text = rarity.badgeText.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = rarity.color,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun FirstDiscoveredGoldBadge(
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = FirstDiscoveryGold.copy(alpha = 0.18f),
        shape = CircleShape,
        border = BorderStroke(1.2.dp, FirstDiscoveryGold.copy(alpha = 0.85f)),
        modifier = modifier
    ) {
        Text(
            text = "★ $label",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = FirstDiscoveryGold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun MythicalPurpleBadge(
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MythicalPurple.copy(alpha = 0.2f),
        shape = CircleShape,
        border = BorderStroke(1.2.dp, MythicalPurple.copy(alpha = 0.85f)),
        modifier = modifier
    ) {
        Text(
            text = "🔮 $label",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MythicalPurple,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun ScaleBadge(
    scale: ScaleTier,
    modifier: Modifier = Modifier
) {
    Surface(
        color = scale.color.copy(alpha = 0.12f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, scale.color.copy(alpha = 0.4f)),
        modifier = modifier
    ) {
        Text(
            text = scale.label,
            style = MaterialTheme.typography.labelSmall,
            color = scale.color,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun DirectionBadge(
    direction: ReactionDirection,
    modifier: Modifier = Modifier
) {
    val color = when (direction) {
        ReactionDirection.ASCEND -> IonCyan
        ReactionDirection.DECAY -> PlasmaRose
        ReactionDirection.EMERGE -> AstralViolet
        ReactionDirection.ORIGIN -> MoltenGold
    }
    val icon = when (direction) {
        ReactionDirection.ASCEND -> Icons.Filled.ArrowUpward
        ReactionDirection.DECAY -> Icons.Filled.ArrowDownward
        ReactionDirection.EMERGE -> Icons.Filled.Shuffle
        ReactionDirection.ORIGIN -> Icons.Filled.AutoAwesome
    }
    Surface(
        color = color.copy(alpha = 0.14f),
        shape = CircleShape,
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = direction.label,
                tint = color,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = direction.label,
                style = MaterialTheme.typography.labelSmall,
                color = color,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun CornerAnchorChip(
    corner: CornerAnchor,
    onClick: () -> Unit,
    onDragStart: (DiscoveredElement, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = when (corner) {
        CornerAnchor.ATOMS -> IonCyan
        CornerAnchor.ENERGY -> MoltenGold
        CornerAnchor.VOID -> AstralViolet
        CornerAnchor.MATTER -> Color(0xFF34D399)
    }
    var chipPositionInRoot by remember { mutableStateOf(Offset.Zero) }
    val elementModel = remember(corner) { corner.toDiscoveredElement() }

    Surface(
        color = CosmicSurfaceElevated.copy(alpha = 0.94f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.72f)),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .onGloballyPositioned { coords ->
                chipPositionInRoot = coords.positionInRoot()
            }
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .pointerInput(corner) {
                var lastPos = Offset.Zero
                detectDragGestures(
                    onDragStart = { localOffset ->
                        lastPos = chipPositionInRoot + localOffset
                        onDragStart(elementModel, lastPos)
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
            .testTag("corner_anchor_${corner.id}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = corner.emoji,
                style = MaterialTheme.typography.bodyMedium
            )
            Column {
                Text(
                    text = corner.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = StarlightWhite
                )
                Text(
                    text = corner.symbol,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
            }
        }
    }
}

@Composable
fun CrucibleOrbitalCanvas(
    slots: List<DiscoveredElement?>,
    condition: ForgeCondition,
    isSynthesizing: Boolean,
    isDropTargetActive: Boolean,
    hoveredSlotIndex: Int?,
    onSlotClick: (Int) -> Unit,
    onCornerClick: (CornerAnchor) -> Unit,
    onCanvasBoundsChanged: (Rect) -> Unit,
    onSlotBoundsChanged: (Int, Rect) -> Unit,
    onCornerDragStart: (DiscoveredElement, Offset) -> Unit,
    onCornerDragMove: (Offset) -> Unit,
    onCornerDragEnd: () -> Unit,
    onCornerDragCancel: () -> Unit,
    modifier: Modifier = Modifier,
    activeAura: CrucibleVisualAura = CrucibleVisualAura.STANDARD,
    collisionPulseKey: Int = 0,
    detectorTelemetry: DetectorTelemetry = DetectorTelemetry(),
    animationType: ReactionAnimationType = ReactionAnimationType.ORBITAL_ACCRETION,
    ghostStatus: GhostSlotStatus = GhostSlotStatus.EMPTY,
    catalystAccent: Color? = null
) {
    val haptics = LocalHapticFeedback.current
    val shockwaveProgress = remember { Animatable(0f) }
    val smashProgress by animateFloatAsState(
        targetValue = if (isSynthesizing) 1f else 0f,
        animationSpec = tween(durationMillis = if (isSynthesizing) 320 else 180),
        label = "smashConvergence"
    )

    LaunchedEffect(collisionPulseKey) {
        if (collisionPulseKey > 0) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            shockwaveProgress.snapTo(0f)
            shockwaveProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 760)
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "crucibleOrbit")
    val orbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (isSynthesizing) 1600 else 11500,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbitAngle"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isSynthesizing) 420 else 1800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val ringPrimaryAccent = if (activeAura == CrucibleVisualAura.STANDARD) {
        catalystAccent ?: condition.accent
    } else {
        activeAura.primaryAccent
    }
    val ringSecondaryAccent = if (activeAura == CrucibleVisualAura.STANDARD) {
        animationType.accent
    } else {
        activeAura.secondaryAccent
    }

    val containerBorderColor by animateColorAsState(
        targetValue = when {
            isDropTargetActive -> MoltenGold
            isSynthesizing -> ringSecondaryAccent.copy(alpha = 0.9f)
            else -> ringPrimaryAccent.copy(alpha = 0.42f)
        },
        label = "crucibleBorder"
    )

    Surface(
        color = CosmicSurface.copy(alpha = 0.80f),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(if (isDropTargetActive) 2.dp else 1.2.dp, containerBorderColor),
        modifier = modifier
            .fillMaxWidth()
            .height(if (slots.size >= 4) 298.dp else 254.dp)
            .onGloballyPositioned { coords ->
                onCanvasBoundsChanged(coords.boundsInRoot())
            }
            .testTag("crucible_canvas")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val baseRadius = size.minDimension * 0.34f
                val shock = shockwaveProgress.value

                // Core fusion glow + smash flash
                val flashBoost = if (shock in 0.01f..0.45f) (1f - shock / 0.45f) * 0.45f else 0f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ringSecondaryAccent.copy(
                                alpha = (when {
                                    isDropTargetActive -> 0.46f
                                    isSynthesizing -> 0.48f * pulse
                                    else -> 0.22f * pulse
                                } + flashBoost).coerceAtMost(0.9f)
                            ),
                            ringPrimaryAccent.copy(alpha = 0.14f + flashBoost * 0.4f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = baseRadius * (1.65f + flashBoost * 0.9f)
                    ),
                    center = center,
                    radius = baseRadius * (1.65f + flashBoost * 0.9f)
                )

                // Inward smash convergence energy vectors while reactants pull together
                if (smashProgress > 0.05f) {
                    val beamCount = slots.size.coerceAtLeast(2)
                    for (i in 0 until beamCount) {
                        val angle = Math.toRadians((i * (360f / beamCount) + 18f).toDouble())
                        val startDist = baseRadius * (1.25f - 0.8f * smashProgress)
                        val startPt = Offset(
                            center.x + startDist * cos(angle).toFloat(),
                            center.y + startDist * sin(angle).toFloat()
                        )
                        drawLine(
                            color = ringSecondaryAccent.copy(alpha = 0.65f * smashProgress),
                            start = startPt,
                            end = center,
                            strokeWidth = 3.5f * smashProgress + 1f
                        )
                    }
                }

                // Outer dashed orbit
                drawCircle(
                    color = if (isDropTargetActive) MoltenGold.copy(alpha = 0.58f) else ringPrimaryAccent.copy(alpha = 0.32f),
                    radius = baseRadius * 1.20f,
                    center = center,
                    style = Stroke(
                        width = if (isDropTargetActive) 3f else 2f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), orbitAngle)
                    )
                )

                // Counter-rotating inner orbital halo for non-standard auras
                if (activeAura != CrucibleVisualAura.STANDARD) {
                    drawCircle(
                        color = ringSecondaryAccent.copy(alpha = 0.26f),
                        radius = baseRadius * 0.94f,
                        center = center,
                        style = Stroke(
                            width = 1.6f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 12f), -orbitAngle * 1.4f)
                        )
                    )
                }

                // Inner glowing reaction ring
                drawCircle(
                    color = if (isSynthesizing || isDropTargetActive) ringSecondaryAccent.copy(alpha = 0.88f) else ringPrimaryAccent.copy(alpha = 0.5f),
                    radius = baseRadius * (0.68f - 0.14f * smashProgress),
                    center = center,
                    style = Stroke(width = if (isSynthesizing || isDropTargetActive) 4.5f else 2.2f)
                )

                // Expanding particle-collision shockwave rings & reaction-specific choreography
                if (shock > 0f && shock < 1f) {
                    val alpha = (1f - shock) * 0.9f
                    when (animationType) {
                        ReactionAnimationType.STELLAR_FUSION -> {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(MoltenGold.copy(alpha = alpha * 0.65f), Color.Transparent),
                                    center = center,
                                    radius = baseRadius * (0.8f + shock * 1.9f)
                                ),
                                radius = baseRadius * (0.8f + shock * 1.9f),
                                center = center
                            )
                            drawCircle(
                                color = MoltenGold.copy(alpha = alpha),
                                radius = baseRadius * (0.35f + shock * 2.2f),
                                center = center,
                                style = Stroke(width = 7f * (1f - shock) + 1.5f)
                            )
                        }
                        ReactionAnimationType.BIO_EMERGENCE -> {
                            drawCircle(
                                color = ScaleLifeTechColor.copy(alpha = alpha),
                                radius = baseRadius * (0.3f + shock * 1.9f),
                                center = center,
                                style = Stroke(
                                    width = 4.5f * (1f - shock) + 1.5f,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 8f), shock * 140f)
                                )
                            )
                            drawCircle(
                                color = EmeraldNebula.copy(alpha = alpha * 0.78f),
                                radius = baseRadius * (0.22f + shock * 1.35f),
                                center = center,
                                style = Stroke(width = 3f)
                            )
                        }
                        ReactionAnimationType.CONCEPT_SPARK -> {
                            for (a in 0 until 8) {
                                val ang = Math.toRadians((a * 45f + shock * 90f).toDouble())
                                val midR = baseRadius * (0.4f + shock * 0.9f)
                                val outerR = baseRadius * (0.85f + shock * 1.6f)
                                drawLine(
                                    color = ScaleConsciousnessColor.copy(alpha = alpha),
                                    start = Offset(center.x + midR * cos(ang).toFloat(), center.y + midR * sin(ang).toFloat()),
                                    end = Offset(center.x + outerR * cos(ang + 0.25).toFloat(), center.y + outerR * sin(ang + 0.25).toFloat()),
                                    strokeWidth = 3.2f * (1f - shock) + 1f
                                )
                            }
                        }
                        ReactionAnimationType.PARADOX_COLLAPSE -> {
                            val octPath = Path()
                            val r = baseRadius * (1.75f - shock * 1.15f)
                            for (k in 0..8) {
                                val ang = Math.toRadians((k * 45f + shock * 180f).toDouble())
                                val pt = Offset(center.x + r * cos(ang).toFloat(), center.y + r * sin(ang).toFloat())
                                if (k == 0) octPath.moveTo(pt.x, pt.y) else octPath.lineTo(pt.x, pt.y)
                            }
                            drawPath(octPath, color = AstralViolet.copy(alpha = alpha), style = Stroke(width = 4f))
                        }
                        ReactionAnimationType.DECAY_FISSION -> {
                            drawCircle(
                                color = PlasmaRose.copy(alpha = alpha),
                                radius = baseRadius * (0.25f + shock * 2.15f),
                                center = center,
                                style = Stroke(width = 5f * (1f - shock) + 1.2f)
                            )
                        }
                        ReactionAnimationType.ORBITAL_ACCRETION -> {
                            drawCircle(
                                color = ringSecondaryAccent.copy(alpha = alpha),
                                radius = baseRadius * (0.35f + shock * 2.2f),
                                center = center,
                                style = Stroke(width = 6.5f * (1f - shock) + 1.5f)
                            )
                            drawCircle(
                                color = ringPrimaryAccent.copy(alpha = alpha * 0.72f),
                                radius = baseRadius * (0.18f + shock * 1.55f),
                                center = center,
                                style = Stroke(width = 3.8f * (1f - shock) + 1f)
                            )
                        }
                    }
                    val rayCount = 12
                    for (r in 0 until rayCount) {
                        val rad = Math.toRadians((r * (360f / rayCount) + 12f).toDouble())
                        val rInner = baseRadius * (0.15f + shock * 0.9f)
                        val rOuter = baseRadius * (0.38f + shock * 1.75f)
                        drawLine(
                            color = (if (r % 2 == 0) ringSecondaryAccent else ringPrimaryAccent).copy(alpha = alpha * 0.85f),
                            start = Offset(center.x + rInner * cos(rad).toFloat(), center.y + rInner * sin(rad).toFloat()),
                            end = Offset(center.x + rOuter * cos(rad).toFloat(), center.y + rOuter * sin(rad).toFloat()),
                            strokeWidth = 3f * (1f - shock) + 0.8f
                        )
                    }

                    // Bubble-chamber detector spiral / deflection tracks driven by Gemini telemetry
                    val trackCount = (3 + (detectorTelemetry.showerIntensity * 3f).roundToInt()).coerceIn(3, 6)
                    val curveSign = when (detectorTelemetry.charge) {
                        DetectorCharge.POSITIVE -> 1f
                        DetectorCharge.NEGATIVE -> -1f
                        DetectorCharge.NEUTRAL -> 0f
                    }
                    val curlStrength = when (detectorTelemetry.massClass) {
                        DetectorMassClass.LIGHT -> 1.35f
                        DetectorMassClass.MEDIUM -> 0.80f
                        DetectorMassClass.HEAVY -> 0.34f
                    }
                    val seedAngleDeg = (detectorTelemetry.primarySlugSeed % 360).toFloat()
                    for (tIndex in 0 until trackCount) {
                        val baseAngle = Math.toRadians(
                            (seedAngleDeg + tIndex * (360f / trackCount)).toDouble()
                        ).toFloat()
                        val trackColor = when {
                            detectorTelemetry.charge == DetectorCharge.POSITIVE -> IonCyan
                            detectorTelemetry.charge == DetectorCharge.NEGATIVE -> PlasmaRose
                            tIndex % 2 == 0 -> ringSecondaryAccent
                            else -> ringPrimaryAccent
                        }.copy(alpha = (alpha * 0.92f).coerceIn(0f, 1f))
                        val trackPath = Path().apply {
                            moveTo(center.x, center.y)
                            val steps = 14
                            val maxDist = baseRadius * (0.65f + 1.35f * shock)
                            val perTrackBias = if (tIndex % 2 == 0) 1f else 0.72f
                            for (s in 1..steps) {
                                val u = s.toFloat() / steps.toFloat()
                                val dist = maxDist * u
                                val theta = baseAngle + curveSign * curlStrength * perTrackBias * (u * u) * 1.45f
                                lineTo(
                                    center.x + dist * cos(theta.toDouble()).toFloat(),
                                    center.y + dist * sin(theta.toDouble()).toFloat()
                                )
                            }
                        }
                        drawPath(
                            path = trackPath,
                            color = trackColor,
                            style = Stroke(width = 2.4f * (1f - shock * 0.45f))
                        )
                        val tipTheta = baseAngle + curveSign * curlStrength * (if (tIndex % 2 == 0) 1f else 0.72f) * 1.45f
                        val tipDist = baseRadius * (0.65f + 1.35f * shock)
                        drawCircle(
                            color = StarlightWhite.copy(alpha = alpha * 0.85f),
                            radius = 3.2f * (1f - shock * 0.5f),
                            center = Offset(
                                center.x + tipDist * cos(tipTheta.toDouble()).toFloat(),
                                center.y + tipDist * sin(tipTheta.toDouble()).toFloat()
                            )
                        )
                    }
                }

                // Orbiting energy sparks
                val sparkCount = if (isSynthesizing) 8 else 4
                for (i in 0 until sparkCount) {
                    val rad = Math.toRadians((orbitAngle + i * (360f / sparkCount)).toDouble())
                    val ringR = baseRadius * (0.68f - 0.14f * smashProgress)
                    val sx = center.x + ringR * cos(rad).toFloat()
                    val sy = center.y + ringR * sin(rad).toFloat()
                    drawCircle(
                        color = if (i % 2 == 0) ringSecondaryAccent else ringPrimaryAccent,
                        radius = if (isSynthesizing) 5.5f else 3.6f,
                        center = Offset(sx, sy)
                    )
                }
            }

            // Four Static Base Corners: Atoms, Energy, Void, Matter
            CornerAnchorChip(
                corner = CornerAnchor.ATOMS,
                onClick = { onCornerClick(CornerAnchor.ATOMS) },
                onDragStart = onCornerDragStart,
                onDragMove = onCornerDragMove,
                onDragEnd = onCornerDragEnd,
                onDragCancel = onCornerDragCancel,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            )
            CornerAnchorChip(
                corner = CornerAnchor.ENERGY,
                onClick = { onCornerClick(CornerAnchor.ENERGY) },
                onDragStart = onCornerDragStart,
                onDragMove = onCornerDragMove,
                onDragEnd = onCornerDragEnd,
                onDragCancel = onCornerDragCancel,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
            )
            CornerAnchorChip(
                corner = CornerAnchor.VOID,
                onClick = { onCornerClick(CornerAnchor.VOID) },
                onDragStart = onCornerDragStart,
                onDragMove = onCornerDragMove,
                onDragEnd = onCornerDragEnd,
                onDragCancel = onCornerDragCancel,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
            )
            CornerAnchorChip(
                corner = CornerAnchor.MATTER,
                onClick = { onCornerClick(CornerAnchor.MATTER) },
                onDragStart = onCornerDragStart,
                onDragMove = onCornerDragMove,
                onDragEnd = onCornerDragEnd,
                onDragCancel = onCornerDragCancel,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
            )

            // Subtle helper label in top-center
            Text(
                text = when {
                    isSynthesizing -> "COLLIDING PARTICLES..."
                    isDropTargetActive -> "DROP INTO CRUCIBLE"
                    else -> "DRAG OR TAP (${slots.size} SLOTS)"
                },
                style = MaterialTheme.typography.labelSmall,
                color = when {
                    isSynthesizing -> ringSecondaryAccent
                    isDropTargetActive -> MoltenGold
                    else -> NebulaMuted
                },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 12.dp)
            )

            // Live Ghost-Slot Prediction Pill in bottom-center
            if (ghostStatus != GhostSlotStatus.EMPTY && !isSynthesizing) {
                val (ghostText, ghostColor) = when (ghostStatus) {
                    GhostSlotStatus.CHARTED -> "✓ Charted Combo" to EmeraldNebula
                    GhostSlotStatus.UNCHARTED -> "? Uncharted" to IonCyan
                    GhostSlotStatus.HAZARD -> "⚠ Incident Risk" to PlasmaRose
                    GhostSlotStatus.EMPTY -> "" to NebulaMuted
                }
                Surface(
                    color = ghostColor.copy(alpha = 0.16f),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, ghostColor.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 10.dp)
                        .testTag("ghost_slot_status_pill")
                ) {
                    Text(
                        text = ghostText,
                        style = MaterialTheme.typography.labelSmall,
                        color = ghostColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
            }

            // Central Reactant Slots (2-3 in 1 row, 4-5 in centered 2-row cluster)
            if (slots.size <= 3) {
                Row(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val slotWidth = if (slots.size == 3) 82.dp else 98.dp
                    slots.forEachIndexed { index, reactant ->
                        val offsetBias = (index - (slots.size - 1) / 2f)
                        ReactantSlotNode(
                            index = index,
                            element = reactant,
                            accent = condition.accent,
                            isHovered = hoveredSlotIndex == index,
                            slotWidth = slotWidth,
                            slotHeight = 82.dp,
                            smashXProgress = if (reactant != null) -offsetBias * smashProgress * 44f else 0f,
                            smashYProgress = 0f,
                            smashScale = if (reactant != null && smashProgress > 0f) 1f - 0.16f * smashProgress else 1f,
                            onBoundsChanged = { rect -> onSlotBoundsChanged(index, rect) },
                            onClick = { onSlotClick(index) }
                        )
                        if (index < slots.lastIndex) {
                            Text(
                                text = "+",
                                style = MaterialTheme.typography.titleLarge,
                                color = condition.accent.copy(alpha = 1f - smashProgress * 0.7f),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            } else {
                val topCount = if (slots.size == 4) 2 else 3
                val slotWidth = if (slots.size >= 5) 74.dp else 88.dp
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (index in 0 until topCount) {
                            val offsetBias = (index - (topCount - 1) / 2f)
                            val occupant = slots[index]
                            ReactantSlotNode(
                                index = index,
                                element = occupant,
                                accent = condition.accent,
                                isHovered = hoveredSlotIndex == index,
                                slotWidth = slotWidth,
                                slotHeight = 72.dp,
                                smashXProgress = if (occupant != null) -offsetBias * smashProgress * 36f else 0f,
                                smashYProgress = if (occupant != null) smashProgress * 22f else 0f,
                                smashScale = if (occupant != null && smashProgress > 0f) 1f - 0.15f * smashProgress else 1f,
                                onBoundsChanged = { rect -> onSlotBoundsChanged(index, rect) },
                                onClick = { onSlotClick(index) }
                            )
                            if (index < topCount - 1) {
                                Text(
                                    text = "+",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = condition.accent.copy(alpha = 1f - smashProgress * 0.7f),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "+",
                            style = MaterialTheme.typography.titleMedium,
                            color = condition.accent.copy(alpha = 1f - smashProgress * 0.7f),
                            fontWeight = FontWeight.Bold
                        )
                        val bottomCount = slots.size - topCount
                        for (index in topCount until slots.size) {
                            val localIdx = index - topCount
                            val offsetBias = (localIdx - (bottomCount - 1) / 2f)
                            val occupant = slots[index]
                            ReactantSlotNode(
                                index = index,
                                element = occupant,
                                accent = condition.accent,
                                isHovered = hoveredSlotIndex == index,
                                slotWidth = slotWidth,
                                slotHeight = 72.dp,
                                smashXProgress = if (occupant != null) -offsetBias * smashProgress * 36f else 0f,
                                smashYProgress = if (occupant != null) -smashProgress * 22f else 0f,
                                smashScale = if (occupant != null && smashProgress > 0f) 1f - 0.15f * smashProgress else 1f,
                                onBoundsChanged = { rect -> onSlotBoundsChanged(index, rect) },
                                onClick = { onSlotClick(index) }
                            )
                            if (index < slots.lastIndex) {
                                Text(
                                    text = "+",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = condition.accent.copy(alpha = 1f - smashProgress * 0.7f),
                                    fontWeight = FontWeight.Bold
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
private fun ReactantSlotNode(
    index: Int,
    element: DiscoveredElement?,
    accent: Color,
    isHovered: Boolean,
    slotWidth: Dp,
    slotHeight: Dp,
    smashXProgress: Float = 0f,
    smashYProgress: Float = 0f,
    smashScale: Float = 1f,
    onBoundsChanged: (Rect) -> Unit,
    onClick: () -> Unit
) {
    val slotScale by animateFloatAsState(
        targetValue = when {
            isHovered -> 1.07f
            element != null -> 1.02f * smashScale
            else -> 1.0f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "slotBounce"
    )
    val borderColor = when {
        isHovered -> MoltenGold
        element != null -> accent.copy(alpha = 0.85f)
        else -> CosmicOutline
    }
    Surface(
        color = when {
            isHovered -> MoltenGold.copy(alpha = 0.16f)
            element != null -> CosmicSurfaceElevated
            else -> VoidOverlayColor
        },
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            width = if (isHovered || element != null) 1.8.dp else 1.dp,
            color = borderColor
        ),
        modifier = Modifier
            .graphicsLayer {
                translationX = smashXProgress
                translationY = smashYProgress
            }
            .scale(slotScale)
            .width(slotWidth)
            .height(slotHeight)
            .minimumInteractiveComponentSize()
            .onGloballyPositioned { coords ->
                onBoundsChanged(coords.boundsInRoot())
            }
            .clip(RoundedCornerShape(18.dp))
            .clickable(enabled = element != null, onClick = onClick)
            .testTag("crucible_slot_$index")
    ) {
        if (element == null) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Empty reactant slot ${index + 1}",
                    tint = if (isHovered) MoltenGold else NebulaMuted,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = if (isHovered) "Drop Here" else "Slot ${index + 1}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isHovered) MoltenGold else NebulaMuted
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Remove ${element.name}",
                    tint = NebulaMuted,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(13.dp)
                )
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = element.emoji,
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = element.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = StarlightWhite,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun NovaFieldAlertBanner(
    alert: NovaFieldAlert?,
    onOpenDossier: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = alert != null,
        enter = fadeIn() + slideInVertically { -it / 2 },
        exit = fadeOut() + slideOutVertically { -it / 2 },
        modifier = modifier
    ) {
        alert?.let { active ->
            Surface(
                color = CosmicSurfaceElevated.copy(alpha = 0.97f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.4.dp, active.accent.copy(alpha = 0.82f)),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onOpenDossier)
                    .testTag("nova_field_alert_banner")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = active.accent.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, active.accent.copy(alpha = 0.5f)),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = active.emoji,
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = active.badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = active.accent,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = active.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = StarlightWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = active.detail,
                            style = MaterialTheme.typography.bodySmall,
                            color = NebulaMuted,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    androidx.compose.material3.IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Dismiss Nova alert",
                            tint = NebulaMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BureauIncidentNotificationBanner(
    incident: BureauIncidentSpec?,
    onOpenIncidentsLog: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = incident != null,
        enter = fadeIn() + slideInVertically { -it / 2 },
        exit = fadeOut() + slideOutVertically { -it / 2 },
        modifier = modifier
    ) {
        incident?.let { spec ->
            Surface(
                color = CosmicSurfaceElevated.copy(alpha = 0.98f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, spec.severity.accent.copy(alpha = 0.88f)),
                shadowElevation = 12.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onOpenIncidentsLog)
                    .testTag("bureau_incident_banner")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    // Explicit Incident Header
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
                                imageVector = Icons.Filled.WarningAmber,
                                contentDescription = spec.headerLabel,
                                tint = spec.severity.accent,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = spec.headerLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = spec.severity.accent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        androidx.compose.material3.IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Dismiss incident notification",
                                tint = NebulaMuted,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    Text(
                        text = spec.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = StarlightWhite,
                        fontWeight = FontWeight.Bold
                    )
                    // 1-sentence deadpan Nova citation
                    Text(
                        text = "\"${spec.novaCitation}\" — Nova",
                        style = MaterialTheme.typography.bodySmall,
                        color = StarlightWhite.copy(alpha = 0.9f)
                    )
                    // Explicit Incident Footer
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = spec.footerLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = NebulaMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "Tap for Task ->",
                            style = MaterialTheme.typography.labelSmall,
                            color = IonCyan,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

private val VoidOverlayColor = Color(0xAA0C1020)
