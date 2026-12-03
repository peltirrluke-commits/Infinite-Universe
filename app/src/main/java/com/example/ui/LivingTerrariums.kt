package com.example.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.CivilizationCradleState
import com.example.model.ForgeRoom
import com.example.model.SolarSystemState
import com.example.ui.theme.AstralViolet
import com.example.ui.theme.EmeraldNebula
import com.example.ui.theme.IonCyan
import com.example.ui.theme.MoltenGold
import com.example.ui.theme.PlasmaRose
import com.example.ui.theme.ScaleAtomColor
import com.example.ui.theme.ScaleCivilizationColor
import com.example.ui.theme.ScaleConsciousnessColor
import com.example.ui.theme.ScalePlanetColor
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LivingTerrariumBackground(
    room: ForgeRoom,
    solarState: SolarSystemState,
    cradleState: CivilizationCradleState,
    conceptCount: Int,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "terrariumAnim")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "terrariumPhase"
    )

    Canvas(modifier = modifier) {
        when (room) {
            ForgeRoom.MAIN -> {
                // Subtle Observatory coordinate grid + pulsing particle nodes
                val stepX = (size.width / 7f).coerceAtLeast(36f)
                val stepY = (size.height / 4f).coerceAtLeast(32f)
                val gridColor = IonCyan.copy(alpha = 0.08f)
                var gx = stepX
                while (gx < size.width) {
                    drawLine(gridColor, Offset(gx, 0f), Offset(gx, size.height), strokeWidth = 1f)
                    gx += stepX
                }
                var gy = stepY
                while (gy < size.height) {
                    drawLine(gridColor, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1f)
                    gy += stepY
                }
                val rad = Math.toRadians(phase.toDouble())
                val sparkPos = Offset(
                    x = size.width * 0.84f + 16f * cos(rad).toFloat(),
                    y = size.height * 0.34f + 10f * sin(rad).toFloat()
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(IonCyan.copy(alpha = 0.24f), Color.Transparent),
                        center = sparkPos,
                        radius = 46f
                    ),
                    radius = 46f,
                    center = sparkPos
                )
            }

            ForgeRoom.SOLAR_SYSTEM -> {
                val center = Offset(size.width * 0.80f, size.height * 0.50f)
                val maxR = size.minDimension * 0.44f
                val starColor = if (solarState.hasStar) MoltenGold else ScalePlanetColor.copy(alpha = 0.45f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(starColor.copy(alpha = 0.38f), Color.Transparent),
                        center = center,
                        radius = maxR * 0.9f
                    ),
                    radius = maxR * 0.9f,
                    center = center
                )
                drawCircle(color = starColor, radius = if (solarState.hasStar) 11f else 6f, center = center)

                val bands = listOf(
                    0.46f to PlasmaRose,
                    0.72f to EmeraldNebula,
                    0.96f to ScaleAtomColor
                )
                bands.forEachIndexed { idx, (ratio, col) ->
                    val r = maxR * ratio
                    drawCircle(
                        color = col.copy(alpha = 0.28f),
                        radius = r,
                        center = center,
                        style = Stroke(
                            width = 1.3f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), phase + idx * 30f)
                        )
                    )
                }

                // Render orbiting dots proportional to forged planets in each band
                val drawPlanets = { count: Int, ratio: Float, speedMul: Float, dotColor: Color ->
                    val r = maxR * ratio
                    for (i in 0 until count.coerceAtMost(4)) {
                        val theta = Math.toRadians((phase * speedMul + i * (360f / count.coerceAtLeast(1))).toDouble())
                        val pos = Offset(
                            center.x + r * cos(theta).toFloat(),
                            center.y + r * sin(theta).toFloat()
                        )
                        drawCircle(color = dotColor, radius = 4.2f, center = pos)
                    }
                }
                drawPlanets(solarState.innerPlanets.size, 0.46f, 1.5f, PlasmaRose)
                drawPlanets(solarState.goldilocksPlanets.size, 0.72f, 1.0f, EmeraldNebula)
                drawPlanets(solarState.outerPlanets.size, 0.96f, 0.65f, ScaleAtomColor)
            }

            ForgeRoom.CIVILIZATION -> {
                // Procedural horizon glow + skyline silhouettes scaling with cradle pillars
                val horizonY = size.height * 0.86f
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, ScaleCivilizationColor.copy(alpha = 0.14f)),
                        startY = size.height * 0.45f,
                        endY = size.height
                    )
                )
                drawLine(
                    color = ScaleCivilizationColor.copy(alpha = 0.35f),
                    start = Offset(12f, horizonY),
                    end = Offset(size.width - 12f, horizonY),
                    strokeWidth = 1.5f
                )
                val pillars = cradleState.pillarsCompleteCount
                val structureCount = 4 + pillars * 3
                val startX = size.width * 0.54f
                val step = ((size.width * 0.42f) / structureCount.coerceAtLeast(1)).coerceAtLeast(10f)
                for (i in 0 until structureCount) {
                    val x = startX + i * step
                    val h = when {
                        pillars >= 3 -> 16f + ((i * 13) % 28)
                        pillars == 2 -> 12f + ((i * 11) % 20)
                        pillars == 1 -> 9f + ((i * 7) % 12)
                        else -> 6f + ((i * 5) % 8)
                    }
                    val towerColor = if (pillars >= 2 && i % 2 == 0) {
                        ScaleCivilizationColor.copy(alpha = 0.28f)
                    } else {
                        EmeraldNebula.copy(alpha = 0.20f)
                    }
                    drawRoundRect(
                        color = towerColor,
                        topLeft = Offset(x, horizonY - h),
                        size = Size((step * 0.68f).coerceAtLeast(6f), h),
                        cornerRadius = CornerRadius(3f, 3f)
                    )
                }
            }

            ForgeRoom.CONCEPTS -> {
                // Floating thought constellation connecting concept nodes
                val nodeCount = (4 + conceptCount).coerceIn(4, 10)
                val anchors = (0 until nodeCount).map { i ->
                    val drift = Math.toRadians((phase + i * 47f).toDouble())
                    val nx = size.width * (0.58f + ((i * 19) % 38) / 100f) + 6f * cos(drift).toFloat()
                    val ny = size.height * (0.18f + ((i * 23) % 66) / 100f) + 5f * sin(drift).toFloat()
                    Offset(nx, ny)
                }
                for (i in 0 until anchors.lastIndex) {
                    drawLine(
                        color = ScaleConsciousnessColor.copy(alpha = 0.22f),
                        start = anchors[i],
                        end = anchors[i + 1],
                        strokeWidth = 1.2f
                    )
                }
                anchors.forEachIndexed { idx, pt ->
                    drawCircle(
                        color = if (idx % 2 == 0) ScaleConsciousnessColor.copy(alpha = 0.48f) else AstralViolet.copy(alpha = 0.42f),
                        radius = if (idx % 3 == 0) 4.2f else 2.8f,
                        center = pt
                    )
                }
            }
        }
    }
}
