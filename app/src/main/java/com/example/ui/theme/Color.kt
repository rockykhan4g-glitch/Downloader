package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

enum class LightingMode(val displayName: String, val tagline: String) {
    NEON_AURORA("Neon Aurora", "Cyan • Violet • Magenta"),
    CYBER_SUNSET("Cyber Sunset", "Gold • Coral • Rose"),
    EMERALD_GLOW("Emerald Glow", "Mint • Aqua • Pulse"),
    ROYAL_PLASMA("Royal Plasma", "Sky • Indigo • Pink")
}

@Immutable
data class LightingPalette(
    val mode: LightingMode,
    val background: Color,
    val backgroundDeep: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceGlass: Color,
    val onSurface: Color,
    val mutedText: Color,
    val primaryGlow: Color,
    val secondaryGlow: Color,
    val tertiaryGlow: Color,
    val successColor: Color,
    val warningColor: Color,
    val errorColor: Color,
    val borderHighlight: Color
)

val NeonAuroraPalette = LightingPalette(
    mode = LightingMode.NEON_AURORA,
    background = Color(0xFF070A18),
    backgroundDeep = Color(0xFF040610),
    surface = Color(0xFF11162E),
    surfaceElevated = Color(0xFF192142),
    surfaceGlass = Color(0xCC131936),
    onSurface = Color(0xFFF3F6FF),
    mutedText = Color(0xFF9AA7CC),
    primaryGlow = Color(0xFF00E5FF),
    secondaryGlow = Color(0xFFA855F7),
    tertiaryGlow = Color(0xFFFF2E93),
    successColor = Color(0xFF00F5A0),
    warningColor = Color(0xFFFFC857),
    errorColor = Color(0xFFFF5C7C),
    borderHighlight = Color(0x38FFFFFF)
)

val CyberSunsetPalette = LightingPalette(
    mode = LightingMode.CYBER_SUNSET,
    background = Color(0xFF120816),
    backgroundDeep = Color(0xFF0B040E),
    surface = Color(0xFF211026),
    surfaceElevated = Color(0xFF2E1734),
    surfaceGlass = Color(0xCC24112B),
    onSurface = Color(0xFFFFF4FA),
    mutedText = Color(0xFFC29DB8),
    primaryGlow = Color(0xFFFFB800),
    secondaryGlow = Color(0xFFFF5A36),
    tertiaryGlow = Color(0xFFFF2D78),
    successColor = Color(0xFF34E89E),
    warningColor = Color(0xFFFFD166),
    errorColor = Color(0xFFFF4D6D),
    borderHighlight = Color(0x38FFE8F0)
)

val EmeraldGlowPalette = LightingPalette(
    mode = LightingMode.EMERALD_GLOW,
    background = Color(0xFF041212),
    backgroundDeep = Color(0xFF020B0B),
    surface = Color(0xFF0B2122),
    surfaceElevated = Color(0xFF122E30),
    surfaceGlass = Color(0xCC0D2426),
    onSurface = Color(0xFFEFFFFB),
    mutedText = Color(0xFF8CBDB8),
    primaryGlow = Color(0xFF00F5A0),
    secondaryGlow = Color(0xFF00D9F5),
    tertiaryGlow = Color(0xFF9EF01A),
    successColor = Color(0xFF00F5A0),
    warningColor = Color(0xFFFFD166),
    errorColor = Color(0xFFFF6B6B),
    borderHighlight = Color(0x38DBFFF5)
)

val RoyalPlasmaPalette = LightingPalette(
    mode = LightingMode.ROYAL_PLASMA,
    background = Color(0xFF090B1D),
    backgroundDeep = Color(0xFF050612),
    surface = Color(0xFF141833),
    surfaceElevated = Color(0xFF1E244A),
    surfaceGlass = Color(0xCC161B3B),
    onSurface = Color(0xFFF1F5FF),
    mutedText = Color(0xFF97A4CE),
    primaryGlow = Color(0xFF38BDF8),
    secondaryGlow = Color(0xFF818CF8),
    tertiaryGlow = Color(0xFFFB7185),
    successColor = Color(0xFF34D399),
    warningColor = Color(0xFFFBBF24),
    errorColor = Color(0xFFFB7185),
    borderHighlight = Color(0x38E0E7FF)
)

fun paletteForMode(mode: LightingMode): LightingPalette = when (mode) {
    LightingMode.NEON_AURORA -> NeonAuroraPalette
    LightingMode.CYBER_SUNSET -> CyberSunsetPalette
    LightingMode.EMERALD_GLOW -> EmeraldGlowPalette
    LightingMode.ROYAL_PLASMA -> RoyalPlasmaPalette
}

// Vibrant Platform Brand Colors & Color Grading
val YoutubeColor = Color(0xFFFF3358)
val YoutubeColorEnd = Color(0xFFFF7A18)

val TiktokColor = Color(0xFF00F2EA)
val TiktokColorEnd = Color(0xFFFF0050)

val FacebookColor = Color(0xFF2B8AFF)
val FacebookColorEnd = Color(0xFF6B5CFF)

val PinterestColor = Color(0xFFFF3B6B)
val PinterestColorEnd = Color(0xFFA855F7)

// Shared compatibility tokens
val BentoBackground = Color(0xFF070A18)
val BentoSurface = Color(0xFF11162E)
val BentoSurfaceVariant = Color(0xFF192142)
val BentoOnSurface = Color(0xFFF3F6FF)
val BentoMutedText = Color(0xFF9AA7CC)
val BentoAccentPurple = Color(0xFF00E5FF)
val BentoDeepPurple = Color(0xFF061326)
