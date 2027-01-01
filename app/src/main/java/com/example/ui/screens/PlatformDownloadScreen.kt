package com.example.ui.screens

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.AmbientLightingBackground
import com.example.ui.components.GlowBadgePill
import com.example.ui.components.GlowGlassBox
import com.example.ui.components.GlowGradientButton
import com.example.ui.components.GlowProgressBar
import com.example.ui.components.platformMeta
import com.example.ui.theme.AppTheme
import com.example.utils.DownloadState
import com.example.viewmodel.DownloaderViewModel
import java.util.Locale

private val QUALITY_OPTIONS = listOf("1080p HD", "720p", "480p Fast")

@Composable
fun PlatformDownloadScreen(
    platformName: String,
    viewModel: DownloaderViewModel,
    onBack: () -> Unit,
    onPlayVideo: (String, String) -> Unit
) {
    val context = LocalContext.current
    val lighting = AppTheme.lighting
    val meta = remember(platformName) { platformMeta(platformName) }

    val downloadState by viewModel.downloadState.collectAsState()
    val isDownloading by viewModel.isDownloading.collectAsState()

    var urlInput by remember(platformName) { mutableStateOf(viewModel.getUrlInput(platformName)) }
    var customTitle by remember { mutableStateOf("") }
    var selectedQuality by remember { mutableStateOf(QUALITY_OPTIONS.first()) }
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { visible = true }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { _ ->
        AmbientLightingBackground(overrideAccent = meta.startColor) {
            Box(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .align(Alignment.TopCenter)
                        .widthIn(max = 600.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Header Top Bar
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                GlowGlassBox(
                                    cornerRadius = 15.dp,
                                    glowColor = meta.startColor,
                                    borderAlpha = 0.35f,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("platform_back_button"),
                                    onClick = onBack
                                ) {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = stringResource(R.string.cd_back),
                                            tint = lighting.onSurface,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }

                                Column {
                                    Text(
                                        text = "$platformName Hub",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = lighting.onSurface
                                    )
                                    Text(
                                        text = "SH DOWNLODER ENGINE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = meta.startColor,
                                        letterSpacing = 1.4.sp
                                    )
                                }
                            }

                            GlowBadgePill(
                                text = meta.badge,
                                accentColor = meta.startColor
                            )
                        }
                    }

                    // Platform Glow Hero Card
                    item {
                        AnimatedVisibility(
                            visible = visible,
                            enter = fadeIn(tween(360)) + slideInVertically { it / 4 }
                        ) {
                            GlowGlassBox(
                                cornerRadius = 26.dp,
                                glowColor = meta.startColor,
                                secondaryGlowColor = meta.endColor,
                                borderAlpha = 0.55f,
                                showCornerFlare = true,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(
                                                    meta.startColor.copy(alpha = 0.16f),
                                                    Color.Transparent,
                                                    meta.endColor.copy(alpha = 0.14f)
                                                )
                                            )
                                        )
                                        .padding(18.dp)
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(56.dp)
                                                .clip(RoundedCornerShape(18.dp))
                                                .background(
                                                    Brush.linearGradient(listOf(meta.startColor, meta.endColor))
                                                )
                                                .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(18.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = meta.icon,
                                                contentDescription = platformName,
                                                tint = Color.White,
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "$platformName Link Engine",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = meta.guide,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = lighting.onSurface.copy(alpha = 0.78f),
                                                lineHeight = 17.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Input Configuration Glass Box
                    item {
                        GlowGlassBox(
                            cornerRadius = 26.dp,
                            glowColor = meta.startColor,
                            secondaryGlowColor = lighting.secondaryGlow,
                            borderAlpha = 0.38f,
                            showCornerFlare = true,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Text(
                                    text = "Download Configuration",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = meta.startColor
                                )

                                OutlinedTextField(
                                    value = urlInput,
                                    onValueChange = {
                                        urlInput = it
                                        viewModel.updateUrlInput(platformName, it)
                                    },
                                    label = { Text("Video Link URL") },
                                    placeholder = { Text(meta.placeholder, color = lighting.mutedText.copy(alpha = 0.55f)) },
                                    trailingIcon = {
                                        if (urlInput.isNotEmpty()) {
                                            IconButton(onClick = {
                                                urlInput = ""
                                                viewModel.updateUrlInput(platformName, "")
                                            }) {
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = stringResource(R.string.cd_clear),
                                                    tint = lighting.mutedText
                                                )
                                            }
                                        } else {
                                            IconButton(
                                                onClick = {
                                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                    clipboard.primaryClip?.let { clip ->
                                                        if (clip.itemCount > 0) {
                                                            val pasted = clip.getItemAt(0).text?.toString().orEmpty()
                                                            urlInput = pasted
                                                            viewModel.updateUrlInput(platformName, pasted)
                                                        }
                                                    }
                                                },
                                                modifier = Modifier.testTag("platform_paste_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.ContentPaste,
                                                    contentDescription = stringResource(R.string.cd_paste),
                                                    tint = meta.startColor
                                                )
                                            }
                                        }
                                    },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = lighting.onSurface,
                                        unfocusedTextColor = lighting.onSurface,
                                        focusedBorderColor = meta.startColor,
                                        unfocusedBorderColor = lighting.borderHighlight.copy(alpha = 0.4f),
                                        focusedContainerColor = lighting.backgroundDeep.copy(alpha = 0.78f),
                                        unfocusedContainerColor = lighting.backgroundDeep.copy(alpha = 0.65f),
                                        focusedLabelColor = meta.startColor,
                                        unfocusedLabelColor = lighting.mutedText,
                                        cursorColor = meta.startColor
                                    ),
                                    shape = RoundedCornerShape(16.dp),
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("platform_url_input")
                                )

                                OutlinedTextField(
                                    value = customTitle,
                                    onValueChange = { customTitle = it },
                                    label = { Text("Custom File Name (Optional)") },
                                    placeholder = { Text("e.g. sunset_reel_hd", color = lighting.mutedText.copy(alpha = 0.55f)) },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = lighting.onSurface,
                                        unfocusedTextColor = lighting.onSurface,
                                        focusedBorderColor = meta.endColor,
                                        unfocusedBorderColor = lighting.borderHighlight.copy(alpha = 0.4f),
                                        focusedContainerColor = lighting.backgroundDeep.copy(alpha = 0.78f),
                                        unfocusedContainerColor = lighting.backgroundDeep.copy(alpha = 0.65f),
                                        focusedLabelColor = meta.endColor,
                                        unfocusedLabelColor = lighting.mutedText,
                                        cursorColor = meta.endColor
                                    ),
                                    shape = RoundedCornerShape(16.dp),
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("platform_title_input")
                                )

                                // Quality Selector Box Pills (48.dp touch target)
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "Preferred Quality",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = lighting.mutedText
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        QUALITY_OPTIONS.forEach { quality ->
                                            val active = selectedQuality == quality
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .clickable { selectedQuality = quality }
                                                    .padding(vertical = 4.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(
                                                            if (active) meta.startColor.copy(alpha = 0.22f)
                                                            else lighting.backgroundDeep.copy(alpha = 0.6f)
                                                        )
                                                        .border(
                                                            width = 1.dp,
                                                            color = if (active) meta.startColor.copy(alpha = 0.8f) else lighting.borderHighlight.copy(alpha = 0.22f),
                                                            shape = RoundedCornerShape(12.dp)
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = quality,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = if (active) Color.White else lighting.mutedText,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                GlowGradientButton(
                                    text = if (isDownloading) stringResource(R.string.action_downloading) else stringResource(R.string.action_start_download),
                                    icon = Icons.Default.Download,
                                    enabled = !isDownloading && urlInput.isNotBlank(),
                                    startColor = meta.startColor,
                                    endColor = meta.endColor,
                                    onClick = {
                                        viewModel.startDownload(context, urlInput, platformName, customTitle)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("start_download_button")
                                )
                            }
                        }
                    }

                    // Dynamic Animated Download State Card
                    item {
                        AnimatedContent(
                            targetState = downloadState,
                            transitionSpec = {
                                (fadeIn(tween(260)) + scaleIn(initialScale = 0.95f)) togetherWith fadeOut(tween(180))
                            },
                            label = "download_state_anim"
                        ) { state ->
                            when (state) {
                                is DownloadState.Idle -> {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        FeaturePillBox(
                                            icon = Icons.Default.Speed,
                                            label = "Turbo",
                                            accent = meta.startColor,
                                            modifier = Modifier.weight(1f)
                                        )
                                        FeaturePillBox(
                                            icon = Icons.Default.HighQuality,
                                            label = "HD MP4",
                                            accent = meta.endColor,
                                            modifier = Modifier.weight(1f)
                                        )
                                        FeaturePillBox(
                                            icon = Icons.Outlined.Shield,
                                            label = "Private",
                                            accent = lighting.successColor,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }

                                is DownloadState.Preparing -> {
                                    GlowGlassBox(
                                        cornerRadius = 24.dp,
                                        glowColor = meta.startColor,
                                        borderAlpha = 0.45f,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(20.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                                        ) {
                                            CircularProgressIndicator(
                                                color = meta.startColor,
                                                strokeWidth = 3.dp,
                                                modifier = Modifier.size(28.dp)
                                            )
                                            Column {
                                                Text(
                                                    text = "Connecting to stream…",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = lighting.onSurface
                                                )
                                                Text(
                                                    text = "Preparing $selectedQuality extraction",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = lighting.mutedText
                                                )
                                            }
                                        }
                                    }
                                }

                                is DownloadState.Downloading -> {
                                    GlowGlassBox(
                                        cornerRadius = 26.dp,
                                        glowColor = meta.startColor,
                                        secondaryGlowColor = meta.endColor,
                                        borderAlpha = 0.65f,
                                        showCornerFlare = true,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(20.dp),
                                            verticalArrangement = Arrangement.spacedBy(14.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    Text(
                                                        text = "Downloading Media…",
                                                        style = MaterialTheme.typography.titleMedium,
                                                        color = Color.White
                                                    )
                                                    Text(
                                                        text = String.format(
                                                            Locale.US,
                                                            "%.2f / %.2f MB",
                                                            state.bytesDownloaded / (1024.0 * 1024.0),
                                                            state.totalBytes / (1024.0 * 1024.0)
                                                        ),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = lighting.mutedText
                                                    )
                                                }
                                                IconButton(
                                                    onClick = { viewModel.cancelActiveDownload() },
                                                    modifier = Modifier.testTag("cancel_download_button")
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(34.dp)
                                                            .clip(CircleShape)
                                                            .background(lighting.errorColor.copy(alpha = 0.18f)),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Close,
                                                            contentDescription = stringResource(R.string.cd_cancel_download),
                                                            tint = lighting.errorColor,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                }
                                            }

                                            GlowProgressBar(
                                                progressFraction = state.progress / 100f,
                                                startColor = meta.startColor,
                                                endColor = meta.endColor,
                                                height = 10.dp
                                            )

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = state.percentText,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = Color.White
                                                )
                                                Text(
                                                    text = String.format(Locale.US, "%.1f KB/s", state.speedKbps),
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = meta.startColor
                                                )
                                            }
                                        }
                                    }
                                }

                                is DownloadState.Completed -> {
                                    GlowGlassBox(
                                        cornerRadius = 26.dp,
                                        glowColor = lighting.successColor,
                                        secondaryGlowColor = lighting.primaryGlow,
                                        borderAlpha = 0.65f,
                                        showCornerFlare = true,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(20.dp),
                                            verticalArrangement = Arrangement.spacedBy(14.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = null,
                                                    tint = lighting.successColor,
                                                    modifier = Modifier.size(28.dp)
                                                )
                                                Column {
                                                    Text(
                                                        text = "Download Complete!",
                                                        style = MaterialTheme.typography.titleMedium,
                                                        color = lighting.successColor
                                                    )
                                                    Text(
                                                        text = state.fileName,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = lighting.onSurface.copy(alpha = 0.85f),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                GlowGradientButton(
                                                    text = stringResource(R.string.action_play_now),
                                                    icon = Icons.Outlined.Movie,
                                                    startColor = lighting.successColor,
                                                    endColor = lighting.primaryGlow,
                                                    contentColor = lighting.backgroundDeep,
                                                    onClick = { onPlayVideo(state.filePath, state.fileName) },
                                                    height = 48.dp,
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .testTag("play_downloaded_button")
                                                )
                                                GlowGlassBox(
                                                    cornerRadius = 16.dp,
                                                    glowColor = lighting.primaryGlow,
                                                    borderAlpha = 0.35f,
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(48.dp)
                                                        .testTag("extract_another_button"),
                                                    onClick = { viewModel.cancelActiveDownload() }
                                                ) {
                                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                                        Text(
                                                            text = stringResource(R.string.action_new_download),
                                                            style = MaterialTheme.typography.labelLarge,
                                                            color = lighting.onSurface
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                is DownloadState.Failed -> {
                                    GlowGlassBox(
                                        cornerRadius = 24.dp,
                                        glowColor = lighting.errorColor,
                                        secondaryGlowColor = lighting.tertiaryGlow,
                                        borderAlpha = 0.6f,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(18.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.ErrorOutline,
                                                    contentDescription = null,
                                                    tint = lighting.errorColor
                                                )
                                                Text(
                                                    text = "Download Failed",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = lighting.errorColor
                                                )
                                            }
                                            Text(
                                                text = state.errorMsg,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = lighting.onSurface.copy(alpha = 0.85f)
                                            )
                                            GlowGlassBox(
                                                cornerRadius = 14.dp,
                                                glowColor = lighting.errorColor,
                                                borderAlpha = 0.45f,
                                                fillColor = lighting.errorColor.copy(alpha = 0.16f),
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .width(120.dp),
                                                onClick = { viewModel.cancelActiveDownload() }
                                            ) {
                                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = stringResource(R.string.action_dismiss),
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = lighting.errorColor,
                                                        textAlign = TextAlign.Center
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
        }
    }
}

@Composable
private fun FeaturePillBox(
    icon: ImageVector,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val lighting = AppTheme.lighting
    GlowGlassBox(
        cornerRadius = 20.dp,
        glowColor = accent,
        borderAlpha = 0.28f,
        fillColor = lighting.surface.copy(alpha = 0.65f),
        modifier = modifier.height(74.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = lighting.onSurface
            )
        }
    }
}
