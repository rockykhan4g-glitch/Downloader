package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppTheme
import com.example.ui.theme.FacebookColor
import com.example.ui.theme.FacebookColorEnd
import com.example.ui.theme.PinterestColor
import com.example.ui.theme.PinterestColorEnd
import com.example.ui.theme.TiktokColor
import com.example.ui.theme.TiktokColorEnd
import com.example.ui.theme.YoutubeColor
import com.example.ui.theme.YoutubeColorEnd
import kotlin.math.cos
import kotlin.math.sin

@Immutable
data class PlatformMeta(
    val name: String,
    val badge: String,
    val guide: String,
    val placeholder: String,
    val startColor: Color,
    val endColor: Color,
    val icon: ImageVector
)

fun platformMeta(platform: String): PlatformMeta = when (platform) {
    "YouTube" -> PlatformMeta(
        name = "YouTube",
        badge = "HD & 4K",
        guide = "Supports Shorts, HD videos, music streams & fast MP4 extraction.",
        placeholder = "https://youtube.com/watch?v=...",
        startColor = YoutubeColor,
        endColor = YoutubeColorEnd,
        icon = Icons.Default.PlayArrow
    )
    "TikTok" -> PlatformMeta(
        name = "TikTok",
        badge = "NO WATERMARK",
        guide = "Save crisp vertical TikTok clips instantly with clean audio and zero logo.",
        placeholder = "https://tiktok.com/@user/video/...",
        startColor = TiktokColor,
        endColor = TiktokColorEnd,
        icon = Icons.Default.MusicNote
    )
    "Facebook" -> PlatformMeta(
        name = "Facebook",
        badge = "REELS & WATCH",
        guide = "Capture Reels, Watch videos, public page clips, and HD feeds smoothly.",
        placeholder = "https://facebook.com/watch/?v=...",
        startColor = FacebookColor,
        endColor = FacebookColorEnd,
        icon = Icons.Default.People
    )
    else -> PlatformMeta(
        name = "Pinterest",
        badge = "HIGH RES",
        guide = "Download aesthetic pins, loops, tutorials & idea clips in sharp quality.",
        placeholder = "https://pinterest.com/pin/...",
        startColor = PinterestColor,
        endColor = PinterestColorEnd,
        icon = Icons.Default.PushPin
    )
}

fun detectPlatformFromUrl(url: String): String? {
    val lower = url.lowercase()
    return when {
        lower.contains("youtube.com") || lower.contains("youtu.be") -> "YouTube"
        lower.contains("tiktok.com") || lower.contains("vm.tiktok") -> "TikTok"
        lower.contains("facebook.com") || lower.contains("fb.watch") || lower.contains("fb.com") -> "Facebook"
        lower.contains("pinterest.com") || lower.contains("pin.it") -> "Pinterest"
        else -> null
    }
}

/**
 * Full-screen animated ambient neon lighting backdrop with drifting radial glow orbs
 * and subtle architectural light grid feel.
 */
@Composable
fun AmbientLightingBackground(
    modifier: Modifier = Modifier,
    overrideAccent: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val lighting = AppTheme.lighting
    val infinite = rememberInfiniteTransition(label = "ambient_lighting")

    val drift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drift"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val topGlow = overrideAccent ?: lighting.primaryGlow

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        lighting.background,
                        lighting.backgroundDeep,
                        lighting.background
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Top-left breathing aura orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        topGlow.copy(alpha = 0.24f),
                        topGlow.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = Offset(
                        x = w * (0.18f + 0.10f * cos(drift)),
                        y = h * (0.10f + 0.04f * sin(drift))
                    ),
                    radius = w * 0.72f * pulse
                ),
                center = Offset(
                    x = w * (0.18f + 0.10f * cos(drift)),
                    y = h * (0.10f + 0.04f * sin(drift))
                ),
                radius = w * 0.72f * pulse
            )

            // Mid-right secondary violet/coral orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        lighting.secondaryGlow.copy(alpha = 0.20f),
                        lighting.secondaryGlow.copy(alpha = 0.06f),
                        Color.Transparent
                    ),
                    center = Offset(
                        x = w * (0.86f + 0.08f * sin(drift)),
                        y = h * (0.42f + 0.06f * cos(drift))
                    ),
                    radius = w * 0.68f * (2f - pulse)
                ),
                center = Offset(
                    x = w * (0.86f + 0.08f * sin(drift)),
                    y = h * (0.42f + 0.06f * cos(drift))
                ),
                radius = w * 0.68f * (2f - pulse)
            )

            // Bottom-left tertiary rim glow orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        lighting.tertiaryGlow.copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    center = Offset(
                        x = w * (0.24f + 0.08f * sin(drift * 0.7f)),
                        y = h * 0.88f
                    ),
                    radius = w * 0.62f * pulse
                ),
                center = Offset(
                    x = w * (0.24f + 0.08f * sin(drift * 0.7f)),
                    y = h * 0.88f
                ),
                radius = w * 0.62f * pulse
            )

            // Subtle diagonal sheen ray
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.025f),
                        Color.Transparent
                    ),
                    start = Offset(0f, h * 0.1f),
                    end = Offset(w, h * 0.55f)
                )
            )
        }
        content()
    }
}

/**
 * Glassmorphic Lighting Box: Translucent surface with gradient bevel border,
 * top-edge specular highlight, and optional glow flare + spring press animation.
 */
@Composable
fun GlowGlassBox(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 26.dp,
    glowColor: Color = AppTheme.lighting.primaryGlow,
    secondaryGlowColor: Color = AppTheme.lighting.secondaryGlow,
    borderAlpha: Float = 0.36f,
    fillColor: Color = AppTheme.lighting.surfaceGlass,
    showCornerFlare: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape: Shape = RoundedCornerShape(cornerRadius)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.965f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 480f),
        label = "box_scale"
    )

    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = ripple(color = glowColor.copy(alpha = 0.3f)),
            onClick = onClick
        )
    } else Modifier

    Box(
        modifier = modifier
            .scale(scale)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        fillColor.copy(alpha = (fillColor.alpha + 0.08f).coerceAtMost(0.95f)),
                        fillColor
                    )
                )
            )
            .then(
                if (showCornerFlare) {
                    Modifier.drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    glowColor.copy(alpha = 0.24f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.90f, size.height * 0.14f),
                                radius = size.maxDimension * 0.72f
                            ),
                            center = Offset(size.width * 0.90f, size.height * 0.14f),
                            radius = size.maxDimension * 0.72f
                        )
                        // Subtle top specular highlight bar
                        drawLine(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.28f),
                                    Color.Transparent
                                )
                            ),
                            start = Offset(size.width * 0.15f, 1.5f),
                            end = Offset(size.width * 0.85f, 1.5f),
                            strokeWidth = 2f,
                            cap = StrokeCap.Round
                        )
                    }
                } else {
                    Modifier.drawBehind {
                        drawLine(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.18f),
                                    Color.Transparent
                                )
                            ),
                            start = Offset(size.width * 0.18f, 1.5f),
                            end = Offset(size.width * 0.82f, 1.5f),
                            strokeWidth = 1.5f,
                            cap = StrokeCap.Round
                        )
                    }
                }
            )
            .border(
                width = 1.15.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        glowColor.copy(alpha = borderAlpha),
                        Color.White.copy(alpha = borderAlpha * 0.35f),
                        secondaryGlowColor.copy(alpha = borderAlpha * 0.65f)
                    )
                ),
                shape = shape
            )
            .then(clickModifier),
        content = content
    )
}

/**
 * Primary luminous gradient action button with animated shimmer light sweep.
 */
@Composable
fun GlowGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    startColor: Color = AppTheme.lighting.primaryGlow,
    endColor: Color = AppTheme.lighting.secondaryGlow,
    contentColor: Color = Color.White,
    cornerRadius: Dp = 18.dp,
    height: Dp = 54.dp
) {
    val lighting = AppTheme.lighting
    val shape = RoundedCornerShape(cornerRadius)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f),
        label = "btn_scale"
    )

    val infinite = rememberInfiniteTransition(label = "btn_shimmer")
    val shimmerOffset by infinite.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )

    val bgBrush = if (enabled) {
        Brush.linearGradient(colors = listOf(startColor, endColor))
    } else {
        Brush.linearGradient(
            colors = listOf(
                lighting.surfaceElevated,
                lighting.surfaceElevated.copy(alpha = 0.85f)
            )
        )
    }

    Box(
        modifier = modifier
            .scale(scale)
            .height(height)
            .clip(shape)
            .background(bgBrush)
            .then(
                if (enabled) {
                    Modifier.drawBehind {
                        val sx = size.width * shimmerOffset
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.24f),
                                    Color.Transparent
                                ),
                                start = Offset(sx - size.width * 0.25f, 0f),
                                end = Offset(sx + size.width * 0.25f, size.height)
                            )
                        )
                    }
                } else Modifier
            )
            .border(
                width = 1.dp,
                color = if (enabled) Color.White.copy(alpha = 0.30f) else lighting.borderHighlight.copy(alpha = 0.25f),
                shape = shape
            )
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(color = Color.White.copy(alpha = 0.35f)),
                onClick = onClick
            )
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) contentColor else lighting.mutedText,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = if (enabled) contentColor else lighting.mutedText,
                letterSpacing = 0.6.sp
            )
        }
    }
}

/**
 * Custom animated neon progress bar with glowing tip indicator.
 */
@Composable
fun GlowProgressBar(
    progressFraction: Float,
    modifier: Modifier = Modifier,
    startColor: Color = AppTheme.lighting.primaryGlow,
    endColor: Color = AppTheme.lighting.secondaryGlow,
    trackColor: Color = AppTheme.lighting.backgroundDeep.copy(alpha = 0.7f),
    height: Dp = 10.dp
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "glow_progress"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val radius = size.height / 2f
        drawRoundRect(
            color = trackColor,
            size = size,
            cornerRadius = CornerRadius(radius, radius)
        )
        val fillWidth = (size.width * animatedProgress).coerceAtLeast(if (animatedProgress > 0f) size.height else 0f)
        if (fillWidth > 0f) {
            // Soft outer glow under progress bar
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(startColor.copy(alpha = 0.35f), endColor.copy(alpha = 0.35f)),
                    startX = 0f,
                    endX = fillWidth
                ),
                topLeft = Offset(0f, -size.height * 0.35f),
                size = Size(fillWidth, size.height * 1.7f),
                cornerRadius = CornerRadius(radius * 1.6f, radius * 1.6f)
            )
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(startColor, endColor),
                    startX = 0f,
                    endX = fillWidth
                ),
                size = Size(fillWidth, size.height),
                cornerRadius = CornerRadius(radius, radius)
            )
            // Bright specular leading dot
            drawCircle(
                color = Color.White.copy(alpha = 0.9f),
                radius = radius * 0.55f,
                center = Offset(fillWidth - radius * 0.8f, size.height / 2f)
            )
        }
    }
}

/**
 * Compact luminous badge pill for labels like "HD & 4K", "NO WATERMARK", etc.
 */
@Composable
fun GlowBadgePill(
    text: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(accentColor.copy(alpha = 0.18f))
            .border(0.8.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(50))
            .padding(horizontal = 9.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = accentColor,
            fontSize = 9.sp,
            letterSpacing = 0.8.sp,
            maxLines = 1
        )
    }
}

fun Modifier.springPressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.95f
): Modifier = composed {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 480f),
        label = "press_scale"
    )
    this.scale(scale)
}
