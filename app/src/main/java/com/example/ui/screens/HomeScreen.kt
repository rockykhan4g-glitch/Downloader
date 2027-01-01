package com.example.ui.screens

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.AmbientLightingBackground
import com.example.ui.components.GlowBadgePill
import com.example.ui.components.GlowGlassBox
import com.example.ui.components.GlowGradientButton
import com.example.ui.components.GlowProgressBar
import com.example.ui.components.PlatformMeta
import com.example.ui.components.detectPlatformFromUrl
import com.example.ui.components.platformMeta
import com.example.ui.theme.AppTheme
import com.example.ui.theme.LightingMode
import com.example.ui.theme.paletteForMode
import com.example.utils.DownloadState
import com.example.viewmodel.DownloaderViewModel
import java.util.Locale

private val SUPPORTED_PLATFORMS = listOf("YouTube", "TikTok", "Facebook", "Pinterest")

@Composable
fun HomeScreen(
    viewModel: DownloaderViewModel,
    lightingMode: LightingMode,
    onSelectLightingMode: (LightingMode) -> Unit,
    onNavigateToPlatform: (String) -> Unit,
    onNavigateToHistory: () -> Unit
) {
    val context = LocalContext.current
    val lighting = AppTheme.lighting
    val historyList by viewModel.historyList.collectAsState()
    val downloadState by viewModel.downloadState.collectAsState()

    var quickUrlInput by remember { mutableStateOf("") }
    var selectedQuickPlatform by remember { mutableStateOf("YouTube") }
    var isInputFocused by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }
    var showLightingDialog by remember { mutableStateOf(false) }
    var cardsVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        cardsVisible = true
    }

    val totalVideos = historyList.size
    val totalSizeMb = remember(historyList) {
        val bytes = historyList.sumOf { it.fileSize }
        String.format(Locale.US, "%.1f", bytes / (1024.0 * 1024.0))
    }

    val activeMeta = remember(selectedQuickPlatform) { platformMeta(selectedQuickPlatform) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { _ ->
        AmbientLightingBackground {
            Box(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .align(Alignment.TopCenter)
                        .widthIn(max = 600.dp),
                    contentPadding = PaddingValues(
                        start = 18.dp,
                        end = 18.dp,
                        top = 12.dp,
                        bottom = 112.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. Header Brand Bar
                    item {
                        AnimatedVisibility(
                            visible = cardsVisible,
                            enter = fadeIn(tween(350)) + slideInVertically { -it / 3 }
                        ) {
                            HomeHeaderBar(
                                totalVideos = totalVideos,
                                onHistoryClick = onNavigateToHistory,
                                onInfoClick = { showInfoDialog = true }
                            )
                        }
                    }

                    // 2. Hero Visual Banner Box
                    item {
                        AnimatedVisibility(
                            visible = cardsVisible,
                            enter = fadeIn(tween(420, 60)) + scaleIn(
                                initialScale = 0.94f,
                                animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow)
                            )
                        ) {
                            HeroBannerBox(
                                lightingMode = lightingMode,
                                onOpenLighting = { showLightingDialog = true }
                            )
                        }
                    }

                    // 3. Quick Paste & Link Engine Box
                    item {
                        AnimatedVisibility(
                            visible = cardsVisible,
                            enter = fadeIn(tween(450, 120)) + slideInVertically { it / 4 }
                        ) {
                            QuickLinkBox(
                                urlInput = quickUrlInput,
                                isFocused = isInputFocused,
                                selectedPlatform = selectedQuickPlatform,
                                activeMeta = activeMeta,
                                onUrlChange = { newValue ->
                                    quickUrlInput = newValue
                                    detectPlatformFromUrl(newValue)?.let { detected ->
                                        selectedQuickPlatform = detected
                                    }
                                },
                                onFocusChange = { isInputFocused = it },
                                onPasteClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.primaryClip?.let { clip ->
                                        if (clip.itemCount > 0) {
                                            val text = clip.getItemAt(0).text?.toString().orEmpty()
                                            quickUrlInput = text
                                            detectPlatformFromUrl(text)?.let { detected ->
                                                selectedQuickPlatform = detected
                                            }
                                        }
                                    }
                                },
                                onClearClick = { quickUrlInput = "" },
                                onSelectPlatform = { selectedQuickPlatform = it },
                                onGoClick = {
                                    if (quickUrlInput.isNotBlank()) {
                                        viewModel.updateUrlInput(selectedQuickPlatform, quickUrlInput)
                                        viewModel.startDownload(context, quickUrlInput, selectedQuickPlatform)
                                        onNavigateToPlatform(selectedQuickPlatform)
                                    }
                                }
                            )
                        }
                    }

                    // 4. Live Active Download Strip (animated)
                    item {
                        AnimatedVisibility(
                            visible = downloadState is DownloadState.Downloading || downloadState is DownloadState.Preparing,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            ActiveDownloadBanner(
                                state = downloadState,
                                onCancel = { viewModel.cancelActiveDownload() },
                                onOpenPlatform = { onNavigateToPlatform(selectedQuickPlatform) }
                            )
                        }
                    }

                    // 5. Dual Stats Bento Boxes
                    item {
                        AnimatedVisibility(
                            visible = cardsVisible,
                            enter = fadeIn(tween(460, 170)) + slideInVertically { it / 4 }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                StatMiniBox(
                                    label = "Saved Videos",
                                    value = "$totalVideos",
                                    subtitle = if (totalVideos == 1) "1 clip ready" else "Offline HD",
                                    icon = Icons.Default.Movie,
                                    accentColor = lighting.primaryGlow,
                                    modifier = Modifier.weight(1f),
                                    onClick = onNavigateToHistory
                                )
                                StatMiniBox(
                                    label = "Storage Used",
                                    value = "$totalSizeMb MB",
                                    subtitle = "Local gallery",
                                    icon = Icons.Default.Storage,
                                    accentColor = lighting.secondaryGlow,
                                    modifier = Modifier.weight(1f),
                                    onClick = onNavigateToHistory
                                )
                            }
                        }
                    }

                    // 6. Channels Section Header
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(4.dp)
                                        .height(18.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(lighting.primaryGlow, lighting.tertiaryGlow)
                                            )
                                        )
                                )
                                Text(
                                    text = stringResource(R.string.channels_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = lighting.onSurface
                                )
                            }
                            GlowBadgePill(
                                text = "4 PLATFORMS",
                                accentColor = lighting.primaryGlow
                            )
                        }
                    }

                    // 7. 2x2 Vibrant Platform Bento Grid
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                AnimatedPlatformTile(
                                    visible = cardsVisible,
                                    delayMs = 190,
                                    meta = platformMeta("YouTube"),
                                    modifier = Modifier.weight(1f),
                                    onClick = { onNavigateToPlatform("YouTube") }
                                )
                                AnimatedPlatformTile(
                                    visible = cardsVisible,
                                    delayMs = 250,
                                    meta = platformMeta("TikTok"),
                                    modifier = Modifier.weight(1f),
                                    onClick = { onNavigateToPlatform("TikTok") }
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                AnimatedPlatformTile(
                                    visible = cardsVisible,
                                    delayMs = 310,
                                    meta = platformMeta("Facebook"),
                                    modifier = Modifier.weight(1f),
                                    onClick = { onNavigateToPlatform("Facebook") }
                                )
                                AnimatedPlatformTile(
                                    visible = cardsVisible,
                                    delayMs = 370,
                                    meta = platformMeta("Pinterest"),
                                    modifier = Modifier.weight(1f),
                                    onClick = { onNavigateToPlatform("Pinterest") }
                                )
                            }
                        }
                    }
                }

                // Floating Glass Bottom Navigation Bar
                FloatingGlassBottomBar(
                    totalVideos = totalVideos,
                    onHomeClick = { /* Already on home */ },
                    onLibraryClick = onNavigateToHistory,
                    onLightingClick = { showLightingDialog = true },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                        .widthIn(max = 460.dp)
                )
            }
        }
    }

    if (showLightingDialog) {
        LightingModeDialog(
            currentMode = lightingMode,
            onSelectMode = { mode ->
                onSelectLightingMode(mode)
            },
            onDismiss = { showLightingDialog = false }
        )
    }

    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            containerColor = lighting.surface,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = lighting.primaryGlow
                    )
                    Text(
                        text = stringResource(R.string.info_dialog_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = lighting.onSurface
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.info_dialog_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = lighting.mutedText
                    )
                    GlowGlassBox(
                        cornerRadius = 16.dp,
                        glowColor = lighting.primaryGlow,
                        borderAlpha = 0.25f,
                        fillColor = lighting.surfaceElevated.copy(alpha = 0.7f)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.FolderOpen,
                                contentDescription = null,
                                tint = lighting.primaryGlow,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.info_dialog_note),
                                style = MaterialTheme.typography.bodySmall,
                                color = lighting.onSurface.copy(alpha = 0.88f)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showInfoDialog = false },
                    modifier = Modifier.testTag("info_dismiss_button")
                ) {
                    Text(
                        text = stringResource(R.string.action_got_it),
                        color = lighting.primaryGlow,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }
}

@Composable
private fun HomeHeaderBar(
    totalVideos: Int,
    onHistoryClick: () -> Unit,
    onInfoClick: () -> Unit
) {
    val lighting = AppTheme.lighting
    val previewLogo = if (LocalInspectionMode.current) painterResource(R.drawable.sh_launcher_art) else null

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(
                        width = 1.5.dp,
                        brush = Brush.linearGradient(listOf(lighting.primaryGlow, lighting.tertiaryGlow)),
                        shape = RoundedCornerShape(14.dp)
                    )
            ) {
                AsyncImage(
                    model = R.drawable.sh_launcher_art,
                    contentDescription = stringResource(R.string.cd_app_logo),
                    placeholder = previewLogo,
                    error = previewLogo,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        brush = Brush.horizontalGradient(
                            colors = listOf(lighting.onSurface, lighting.primaryGlow)
                        )
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.app_subtitle),
                    style = MaterialTheme.typography.labelSmall,
                    color = lighting.mutedText,
                    letterSpacing = 1.6.sp
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlowGlassBox(
                cornerRadius = 16.dp,
                glowColor = lighting.primaryGlow,
                borderAlpha = 0.28f,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("header_history_button"),
                onClick = onHistoryClick
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    BadgedBox(
                        badge = {
                            if (totalVideos > 0) {
                                Badge(
                                    containerColor = lighting.tertiaryGlow,
                                    contentColor = Color.White
                                ) {
                                    Text(
                                        text = totalVideos.toString(),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.History,
                            contentDescription = stringResource(R.string.nav_history),
                            tint = lighting.onSurface,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            GlowGlassBox(
                cornerRadius = 16.dp,
                glowColor = lighting.secondaryGlow,
                secondaryGlowColor = lighting.tertiaryGlow,
                borderAlpha = 0.45f,
                fillColor = lighting.secondaryGlow.copy(alpha = 0.22f),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("header_info_button"),
                onClick = onInfoClick
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = stringResource(R.string.cd_info),
                        tint = lighting.onSurface,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroBannerBox(
    lightingMode: LightingMode,
    onOpenLighting: () -> Unit
) {
    val lighting = AppTheme.lighting
    val previewBanner = if (LocalInspectionMode.current) painterResource(R.drawable.img_sh_hero_banner) else null

    GlowGlassBox(
        cornerRadius = 28.dp,
        glowColor = lighting.primaryGlow,
        secondaryGlowColor = lighting.tertiaryGlow,
        borderAlpha = 0.48f,
        showCornerFlare = true,
        modifier = Modifier
            .fillMaxWidth()
            .height(136.dp)
            .testTag("hero_banner_card"),
        onClick = onOpenLighting
    ) {
        AsyncImage(
            model = R.drawable.img_sh_hero_banner,
            contentDescription = stringResource(R.string.cd_hero_banner),
            placeholder = previewBanner,
            error = previewBanner,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Rich color-grading scrim for crisp text legibility & mood tinting
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            lighting.backgroundDeep.copy(alpha = 0.92f),
                            lighting.background.copy(alpha = 0.68f),
                            lighting.secondaryGlow.copy(alpha = 0.22f)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlowBadgePill(
                    text = "TURBO ENGINE",
                    accentColor = lighting.primaryGlow
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(lighting.surface.copy(alpha = 0.72f))
                        .border(0.8.dp, lighting.borderHighlight, RoundedCornerShape(50))
                        .padding(horizontal = 9.dp, vertical = 3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = null,
                            tint = lighting.tertiaryGlow,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = lightingMode.displayName,
                            style = MaterialTheme.typography.labelSmall,
                            color = lighting.onSurface,
                            fontSize = 9.sp
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "Fast, Smooth & HD",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                Text(
                    text = "Tap to customize neon lighting mood",
                    style = MaterialTheme.typography.bodySmall,
                    color = lighting.onSurface.copy(alpha = 0.80f)
                )
            }
        }
    }
}

@Composable
private fun QuickLinkBox(
    urlInput: String,
    isFocused: Boolean,
    selectedPlatform: String,
    activeMeta: PlatformMeta,
    onUrlChange: (String) -> Unit,
    onFocusChange: (Boolean) -> Unit,
    onPasteClick: () -> Unit,
    onClearClick: () -> Unit,
    onSelectPlatform: (String) -> Unit,
    onGoClick: () -> Unit
) {
    val lighting = AppTheme.lighting
    val borderColor by animateColorAsState(
        targetValue = if (isFocused || urlInput.isNotBlank()) activeMeta.startColor else lighting.primaryGlow,
        animationSpec = tween(300),
        label = "quick_border"
    )

    GlowGlassBox(
        cornerRadius = 26.dp,
        glowColor = borderColor,
        secondaryGlowColor = activeMeta.endColor,
        borderAlpha = if (isFocused || urlInput.isNotBlank()) 0.65f else 0.30f,
        showCornerFlare = true,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                        imageVector = Icons.Default.Bolt,
                        contentDescription = null,
                        tint = lighting.primaryGlow,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.quick_paste_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = lighting.onSurface
                    )
                }
                GlowBadgePill(
                    text = selectedPlatform.uppercase(),
                    accentColor = activeMeta.startColor
                )
            }

            // Input Box
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(lighting.backgroundDeep.copy(alpha = 0.82f))
                    .border(
                        width = 1.dp,
                        color = if (isFocused) activeMeta.startColor.copy(alpha = 0.65f) else lighting.borderHighlight.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(18.dp)
                    )
                    .padding(start = 14.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Link,
                    contentDescription = null,
                    tint = if (urlInput.isNotBlank()) activeMeta.startColor else lighting.mutedText,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    BasicTextField(
                        value = urlInput,
                        onValueChange = onUrlChange,
                        singleLine = true,
                        cursorBrush = SolidColor(activeMeta.startColor),
                        textStyle = TextStyle(
                            color = lighting.onSurface,
                            fontSize = 14.sp,
                            fontFamily = MaterialTheme.typography.bodyMedium.fontFamily
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { onFocusChange(it.isFocused) }
                            .testTag("quick_url_input"),
                        decorationBox = { inner ->
                            if (urlInput.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.quick_paste_hint),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = lighting.mutedText.copy(alpha = 0.72f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            inner()
                        }
                    )
                }

                if (urlInput.isNotEmpty()) {
                    IconButton(
                        onClick = onClearClick,
                        modifier = Modifier.testTag("quick_clear_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.cd_clear),
                            tint = lighting.mutedText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else {
                    IconButton(
                        onClick = onPasteClick,
                        modifier = Modifier.testTag("quick_paste_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentPaste,
                            contentDescription = stringResource(R.string.cd_paste),
                            tint = lighting.primaryGlow,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                GlowGradientButton(
                    text = stringResource(R.string.action_go),
                    onClick = onGoClick,
                    enabled = urlInput.isNotBlank(),
                    startColor = activeMeta.startColor,
                    endColor = activeMeta.endColor,
                    cornerRadius = 13.dp,
                    height = 44.dp,
                    modifier = Modifier.testTag("quick_go_button")
                )
            }

            // Platform Quick Selector Chips (48.dp touch targets!)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(SUPPORTED_PLATFORMS) { platform ->
                    val meta = platformMeta(platform)
                    val isSelected = selectedPlatform == platform
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectPlatform(platform) }
                            .testTag("chip_${platform.lowercase()}")
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            modifier = Modifier
                                .height(34.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) {
                                        Brush.horizontalGradient(
                                            listOf(
                                                meta.startColor.copy(alpha = 0.28f),
                                                meta.endColor.copy(alpha = 0.22f)
                                            )
                                        )
                                    } else {
                                        Brush.horizontalGradient(
                                            listOf(
                                                lighting.surfaceElevated.copy(alpha = 0.55f),
                                                lighting.surfaceElevated.copy(alpha = 0.45f)
                                            )
                                        )
                                    }
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) meta.startColor.copy(alpha = 0.72f) else lighting.borderHighlight.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) meta.startColor else lighting.mutedText.copy(alpha = 0.5f))
                            )
                            Text(
                                text = platform,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected) lighting.onSurface else lighting.mutedText
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatMiniBox(
    label: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val lighting = AppTheme.lighting
    GlowGlassBox(
        cornerRadius = 22.dp,
        glowColor = accentColor,
        secondaryGlowColor = accentColor.copy(alpha = 0.4f),
        borderAlpha = 0.34f,
        showCornerFlare = true,
        modifier = modifier.height(92.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = lighting.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(accentColor.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    color = lighting.onSurface,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = accentColor.copy(alpha = 0.9f),
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
private fun AnimatedPlatformTile(
    visible: Boolean,
    delayMs: Int,
    meta: PlatformMeta,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(tween(420, delayMs)) + scaleIn(
            initialScale = 0.88f,
            animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow)
        )
    ) {
        PlatformChannelBox(meta = meta, onClick = onClick)
    }
}

@Composable
private fun PlatformChannelBox(
    meta: PlatformMeta,
    onClick: () -> Unit
) {
    val lighting = AppTheme.lighting
    GlowGlassBox(
        cornerRadius = 26.dp,
        glowColor = meta.startColor,
        secondaryGlowColor = meta.endColor,
        borderAlpha = 0.45f,
        fillColor = lighting.surface.copy(alpha = 0.82f),
        showCornerFlare = true,
        modifier = Modifier
            .fillMaxWidth()
            .height(142.dp)
            .testTag("platform_card_${meta.name.lowercase()}"),
        onClick = onClick
    ) {
        // Subtle vibrant internal gradient wash
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            meta.startColor.copy(alpha = 0.16f),
                            Color.Transparent,
                            meta.endColor.copy(alpha = 0.16f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(
                            Brush.linearGradient(listOf(meta.startColor, meta.endColor))
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(15.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = meta.icon,
                        contentDescription = meta.name,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = meta.startColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = meta.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                GlowBadgePill(
                    text = meta.badge,
                    accentColor = meta.startColor
                )
            }
        }
    }
}

@Composable
private fun ActiveDownloadBanner(
    state: DownloadState,
    onCancel: () -> Unit,
    onOpenPlatform: () -> Unit
) {
    val lighting = AppTheme.lighting
    GlowGlassBox(
        cornerRadius = 22.dp,
        glowColor = lighting.primaryGlow,
        secondaryGlowColor = lighting.tertiaryGlow,
        borderAlpha = 0.6f,
        showCornerFlare = true,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("active_download_banner"),
        onClick = onOpenPlatform
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(lighting.primaryGlow.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Movie,
                            contentDescription = null,
                            tint = lighting.primaryGlow,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = when (state) {
                                is DownloadState.Downloading -> "Downloading… ${state.percentText}"
                                else -> "Connecting to stream…"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = lighting.onSurface
                        )
                        if (state is DownloadState.Downloading) {
                            Text(
                                text = String.format(
                                    Locale.US,
                                    "%.1f MB • %.0f KB/s",
                                    state.bytesDownloaded / (1024.0 * 1024.0),
                                    state.speedKbps
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = lighting.mutedText
                            )
                        }
                    }
                }
                IconButton(
                    onClick = onCancel,
                    modifier = Modifier.testTag("banner_cancel_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.cd_cancel_download),
                        tint = lighting.errorColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            val fraction = if (state is DownloadState.Downloading) state.progress / 100f else 0.15f
            GlowProgressBar(
                progressFraction = fraction,
                startColor = lighting.primaryGlow,
                endColor = lighting.tertiaryGlow,
                height = 8.dp
            )
        }
    }
}

@Composable
private fun FloatingGlassBottomBar(
    totalVideos: Int,
    onHomeClick: () -> Unit,
    onLibraryClick: () -> Unit,
    onLightingClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lighting = AppTheme.lighting
    GlowGlassBox(
        cornerRadius = 30.dp,
        glowColor = lighting.primaryGlow,
        secondaryGlowColor = lighting.tertiaryGlow,
        borderAlpha = 0.42f,
        fillColor = lighting.surface.copy(alpha = 0.90f),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem(
                label = stringResource(R.string.nav_home),
                icon = Icons.Default.Home,
                isActive = true,
                accentColor = lighting.primaryGlow,
                modifier = Modifier
                    .weight(1f)
                    .testTag("nav_home_button"),
                onClick = onHomeClick
            )
            BottomNavItem(
                label = stringResource(R.string.nav_history),
                icon = Icons.Outlined.VideoLibrary,
                isActive = false,
                badgeCount = totalVideos,
                accentColor = lighting.secondaryGlow,
                modifier = Modifier
                    .weight(1f)
                    .testTag("nav_library_button"),
                onClick = onLibraryClick
            )
            BottomNavItem(
                label = stringResource(R.string.nav_lighting),
                icon = Icons.Default.Palette,
                isActive = false,
                accentColor = lighting.tertiaryGlow,
                modifier = Modifier
                    .weight(1f)
                    .testTag("nav_lighting_button"),
                onClick = onLightingClick
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    icon: ImageVector,
    isActive: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
    badgeCount: Int = 0,
    onClick: () -> Unit
) {
    val lighting = AppTheme.lighting
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(
                if (isActive) {
                    Brush.horizontalGradient(
                        listOf(
                            accentColor.copy(alpha = 0.24f),
                            lighting.secondaryGlow.copy(alpha = 0.16f)
                        )
                    )
                } else {
                    Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                }
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BadgedBox(
            badge = {
                if (badgeCount > 0) {
                    Badge(
                        containerColor = lighting.tertiaryGlow,
                        contentColor = Color.White
                    ) {
                        Text(text = badgeCount.toString(), fontSize = 8.sp)
                    }
                }
            }
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isActive) accentColor else lighting.mutedText,
                modifier = Modifier.size(21.dp)
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (isActive) lighting.onSurface else lighting.mutedText,
            maxLines = 1
        )
    }
}

@Composable
private fun LightingModeDialog(
    currentMode: LightingMode,
    onSelectMode: (LightingMode) -> Unit,
    onDismiss: () -> Unit
) {
    val lighting = AppTheme.lighting
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = lighting.surface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Palette,
                    contentDescription = null,
                    tint = lighting.primaryGlow
                )
                Text(
                    text = "Lighting & Color Grading",
                    style = MaterialTheme.typography.titleLarge,
                    color = lighting.onSurface
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LightingMode.entries.forEach { mode ->
                    val pal = paletteForMode(mode)
                    val selected = mode == currentMode
                    GlowGlassBox(
                        cornerRadius = 18.dp,
                        glowColor = pal.primaryGlow,
                        secondaryGlowColor = pal.tertiaryGlow,
                        borderAlpha = if (selected) 0.85f else 0.25f,
                        fillColor = pal.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("theme_${mode.name.lowercase()}"),
                        onClick = { onSelectMode(mode) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                                    listOf(pal.primaryGlow, pal.secondaryGlow, pal.tertiaryGlow).forEach { c ->
                                        Box(
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(c)
                                                .border(1.5.dp, pal.backgroundDeep, CircleShape)
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = mode.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = pal.onSurface
                                    )
                                    Text(
                                        text = mode.tagline,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = pal.mutedText,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                            if (selected) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(pal.primaryGlow),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = pal.backgroundDeep,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Done",
                    color = lighting.primaryGlow,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}
