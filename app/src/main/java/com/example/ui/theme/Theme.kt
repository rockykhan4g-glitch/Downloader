package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val LocalLightingPalette = staticCompositionLocalOf { NeonAuroraPalette }

object AppTheme {
    val lighting: LightingPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalLightingPalette.current
}

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun MyApplicationTheme(
    lightingMode: LightingMode = LightingMode.NEON_AURORA,
    content: @Composable () -> Unit
) {
    val target = paletteForMode(lightingMode)
    val animSpec = tween<Color>(durationMillis = 550)

    val background by animateColorAsState(target.background, animSpec, label = "bg")
    val backgroundDeep by animateColorAsState(target.backgroundDeep, animSpec, label = "bgDeep")
    val surface by animateColorAsState(target.surface, animSpec, label = "surface")
    val surfaceElevated by animateColorAsState(target.surfaceElevated, animSpec, label = "surfaceElev")
    val surfaceGlass by animateColorAsState(target.surfaceGlass, animSpec, label = "surfaceGlass")
    val onSurface by animateColorAsState(target.onSurface, animSpec, label = "onSurface")
    val mutedText by animateColorAsState(target.mutedText, animSpec, label = "mutedText")
    val primaryGlow by animateColorAsState(target.primaryGlow, animSpec, label = "primaryGlow")
    val secondaryGlow by animateColorAsState(target.secondaryGlow, animSpec, label = "secondaryGlow")
    val tertiaryGlow by animateColorAsState(target.tertiaryGlow, animSpec, label = "tertiaryGlow")
    val successColor by animateColorAsState(target.successColor, animSpec, label = "successColor")
    val warningColor by animateColorAsState(target.warningColor, animSpec, label = "warningColor")
    val errorColor by animateColorAsState(target.errorColor, animSpec, label = "errorColor")
    val borderHighlight by animateColorAsState(target.borderHighlight, animSpec, label = "borderHl")

    val animatedPalette = LightingPalette(
        mode = lightingMode,
        background = background,
        backgroundDeep = backgroundDeep,
        surface = surface,
        surfaceElevated = surfaceElevated,
        surfaceGlass = surfaceGlass,
        onSurface = onSurface,
        mutedText = mutedText,
        primaryGlow = primaryGlow,
        secondaryGlow = secondaryGlow,
        tertiaryGlow = tertiaryGlow,
        successColor = successColor,
        warningColor = warningColor,
        errorColor = errorColor,
        borderHighlight = borderHighlight
    )

    val colorScheme = darkColorScheme(
        primary = primaryGlow,
        onPrimary = backgroundDeep,
        secondary = secondaryGlow,
        onSecondary = onSurface,
        tertiary = tertiaryGlow,
        onTertiary = onSurface,
        background = background,
        onBackground = onSurface,
        surface = surface,
        onSurface = onSurface,
        surfaceVariant = surfaceElevated,
        onSurfaceVariant = mutedText,
        error = errorColor,
        outline = borderHighlight
    )

    CompositionLocalProvider(LocalLightingPalette provides animatedPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
