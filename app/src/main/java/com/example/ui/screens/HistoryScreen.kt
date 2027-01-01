package com.example.ui.screens

import androidx.compose.animation.animateContentSize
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.DownloadItem
import com.example.ui.components.AmbientLightingBackground
import com.example.ui.components.GlowBadgePill
import com.example.ui.components.GlowGlassBox
import com.example.ui.components.GlowGradientButton
import com.example.ui.components.platformMeta
import com.example.ui.theme.AppTheme
import com.example.viewmodel.DownloaderViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val FILTER_TABS = listOf("All", "YouTube", "TikTok", "Facebook", "Pinterest")

@Composable
fun HistoryScreen(
    viewModel: DownloaderViewModel,
    onBack: () -> Unit,
    onPlayVideo: (String, String) -> Unit
) {
    val lighting = AppTheme.lighting
    val downloads by viewModel.historyList.collectAsState()
    var selectedFilter by remember { mutableStateOf("All") }

    val filtered = remember(downloads, selectedFilter) {
        if (selectedFilter == "All") downloads
        else downloads.filter { it.platform.equals(selectedFilter, ignoreCase = true) }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { _ ->
        AmbientLightingBackground {
            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .align(Alignment.TopCenter)
                        .widthIn(max = 600.dp)
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Header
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
                                glowColor = lighting.primaryGlow,
                                borderAlpha = 0.35f,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("history_back_button"),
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
                                    text = "Video Library",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = lighting.onSurface
                                )
                                Text(
                                    text = "${downloads.size} saved files",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = lighting.mutedText
                                )
                            }
                        }

                        if (downloads.isNotEmpty()) {
                            GlowBadgePill(
                                text = "OFFLINE HD",
                                accentColor = lighting.successColor
                            )
                        }
                    }

                    // Filter Chips
                    if (downloads.isNotEmpty()) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(FILTER_TABS) { filter ->
                                val isSelected = selectedFilter == filter
                                val accent = if (filter == "All") lighting.primaryGlow else platformMeta(filter).startColor
                                Box(
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { selectedFilter = filter }
                                        .testTag("filter_${filter.lowercase()}")
                                        .padding(vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .height(34.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (isSelected) accent.copy(alpha = 0.24f)
                                                else lighting.surface.copy(alpha = 0.6f)
                                            )
                                            .border(
                                                width = 1.dp,
                                                color = if (isSelected) accent.copy(alpha = 0.8f) else lighting.borderHighlight.copy(alpha = 0.25f),
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .padding(horizontal = 14.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = filter,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isSelected) Color.White else lighting.mutedText
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (filtered.isEmpty()) {
                        val previewEmpty = if (LocalInspectionMode.current) painterResource(R.drawable.img_empty_library) else null
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(190.dp)
                                    .clip(RoundedCornerShape(36.dp))
                                    .border(
                                        width = 1.2.dp,
                                        brush = Brush.linearGradient(
                                            listOf(
                                                lighting.primaryGlow.copy(alpha = 0.55f),
                                                lighting.tertiaryGlow.copy(alpha = 0.4f)
                                            )
                                        ),
                                        shape = RoundedCornerShape(36.dp)
                                    )
                            ) {
                                AsyncImage(
                                    model = R.drawable.img_empty_library,
                                    contentDescription = stringResource(R.string.cd_empty_library),
                                    placeholder = previewEmpty,
                                    error = previewEmpty,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(modifier = Modifier.height(24.dp))
                            Text(
                                text = if (downloads.isEmpty()) stringResource(R.string.empty_library_title) else "No $selectedFilter Videos Yet",
                                style = MaterialTheme.typography.titleLarge,
                                color = lighting.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.empty_library_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = lighting.mutedText,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                            GlowGradientButton(
                                text = stringResource(R.string.action_explore),
                                icon = Icons.Default.Explore,
                                onClick = onBack,
                                modifier = Modifier
                                    .widthIn(min = 210.dp)
                                    .testTag("empty_explore_button")
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .animateContentSize(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 20.dp)
                        ) {
                            items(filtered, key = { it.id }) { item ->
                                HistoryItemCard(
                                    item = item,
                                    onClick = { onPlayVideo(item.filePath, item.title) },
                                    onDelete = { viewModel.deleteHistoryItem(item) },
                                    modifier = Modifier.animateItem()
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
private fun HistoryItemCard(
    item: DownloadItem,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lighting = AppTheme.lighting
    val meta = remember(item.platform) { platformMeta(item.platform) }
    val fileExists = remember(item.filePath) { File(item.filePath).exists() }

    GlowGlassBox(
        cornerRadius = 22.dp,
        glowColor = meta.startColor,
        secondaryGlowColor = meta.endColor,
        borderAlpha = 0.36f,
        showCornerFlare = true,
        modifier = modifier
            .fillMaxWidth()
            .testTag("history_item_${item.id}"),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Luminous platform thumbnail box
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                meta.startColor.copy(alpha = 0.32f),
                                meta.endColor.copy(alpha = 0.24f)
                            )
                        )
                    )
                    .border(1.dp, meta.startColor.copy(alpha = 0.45f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = item.platform,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(4.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.Black.copy(alpha = 0.72f))
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = item.duration,
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(5.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlowBadgePill(
                        text = formatSize(item.fileSize),
                        accentColor = meta.startColor
                    )
                    Text(
                        text = formatDate(item.timestamp),
                        style = MaterialTheme.typography.bodySmall,
                        color = lighting.mutedText,
                        fontSize = 11.sp
                    )
                }
                if (!fileExists) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "File missing from storage",
                        style = MaterialTheme.typography.bodySmall,
                        color = lighting.errorColor,
                        fontSize = 11.sp
                    )
                }
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_item_${item.id}")
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(lighting.errorColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete),
                        tint = lighting.errorColor,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

private fun formatSize(bytes: Long): String {
    if (bytes <= 0) return "0 KB"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    return if (mb >= 1.0) String.format(Locale.US, "%.1f MB", mb)
    else String.format(Locale.US, "%.0f KB", kb)
}

private fun formatDate(timestamp: Long): String {
    return SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(timestamp))
}
