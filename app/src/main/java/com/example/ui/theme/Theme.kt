package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val CosmicDarkColorScheme = darkColorScheme(
    primary = MoltenGold,
    onPrimary = VoidObsidian,
    primaryContainer = MoltenGoldDeep,
    onPrimaryContainer = MoltenGold,
    secondary = IonCyan,
    onSecondary = VoidObsidian,
    secondaryContainer = IonCyanDeep,
    onSecondaryContainer = IonCyan,
    tertiary = AstralViolet,
    onTertiary = VoidObsidian,
    tertiaryContainer = AstralVioletDeep,
    onTertiaryContainer = AstralViolet,
    background = VoidObsidian,
    onBackground = StarlightWhite,
    surface = CosmicSurface,
    onSurface = StarlightWhite,
    surfaceVariant = CosmicSurfaceElevated,
    onSurfaceVariant = NebulaMuted,
    surfaceContainerLowest = VoidObsidian,
    surfaceContainerLow = CosmicSurface,
    surfaceContainer = CosmicSurfaceElevated,
    surfaceContainerHigh = CosmicSurfaceBright,
    outline = CosmicOutline,
    outlineVariant = CosmicOutlineBright,
    error = PlasmaRose,
    onError = VoidObsidian
)

private val CosmicShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AetherForgeTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CosmicDarkColorScheme,
        typography = AetherForgeTypography,
        shapes = CosmicShapes,
        content = content
    )
}
