package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BookmarkEntity
import com.example.data.model.BrowserSettings
import com.example.data.model.HistoryEntity
import com.example.engine.UrlResolver
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.IncognitoViolet
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.WarningAmber

@Composable
fun StartPage(
    bookmarks: List<BookmarkEntity>,
    history: List<HistoryEntity>,
    settings: BrowserSettings,
    isIncognito: Boolean,
    totalAdsBlocked: Int,
    onOpenKeyboard: () -> Unit,
    onNavigateUrl: (String) -> Unit,
    onOpenIncognitoTab: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenRemoteGuide: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val speedDial = bookmarks.filter { it.isPinnedSpeedDial }.ifEmpty { bookmarks }
    val recentHistory = if (isIncognito) emptyList() else history.take(6)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightBg)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_tv_backdrop),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(if (isIncognito) 0.22f else 0.42f)
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MidnightBg.copy(alpha = 0.55f),
                            MidnightBg.copy(alpha = 0.85f),
                            MidnightBg
                        )
                    )
                )
        )

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 880.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isIncognito) IncognitoViolet.copy(alpha = 0.2f)
                                        else MaterialTheme.colorScheme.primaryContainer
                                    )
                            ) {
                                Icon(
                                    imageVector = if (isIncognito) Icons.Default.Security else Icons.Default.Tv,
                                    contentDescription = null,
                                    tint = if (isIncognito) IncognitoViolet else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = if (isIncognito) strings.startPagePrivateTitle else "BeamTV",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = if (isIncognito) {
                                        strings.startPagePrivateSubtitle
                                    } else {
                                        "${strings.searchEngineLabel}: ${settings.searchEngine.label} • ${strings.navModeLabel(settings.navigationMode)}"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TelemetryBadge(
                                icon = Icons.Default.Shield,
                                label = if (settings.adBlockerEnabled) "$totalAdsBlocked ${strings.blockedCountSuffix}" else strings.shieldOff,
                                accent = if (settings.adBlockerEnabled) SuccessEmerald else WarningAmber
                            )
                            if (settings.lowMemoryMode) {
                                TelemetryBadge(
                                    icon = Icons.Default.Bolt,
                                    label = strings.ecoRamBadge,
                                    accent = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    TvFocusableSurface(
                        onClick = onOpenKeyboard,
                        shape = RoundedCornerShape(18.dp),
                        defaultContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        minHeight = 64.dp,
                        scaleOnFocus = 1.02f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("start_page_search_bar")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(26.dp)
                            )
                            Text(
                                text = strings.searchBarPlaceholder(settings.searchEngine.label),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Default.Keyboard,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.widthIn(max = 880.dp)
                ) {
                    item {
                        QuickActionChip(
                            icon = Icons.Default.Security,
                            label = strings.quickIncognito,
                            accent = IncognitoViolet,
                            testTag = "quick_incognito_button",
                            onClick = onOpenIncognitoTab
                        )
                    }
                    item {
                        QuickActionChip(
                            icon = Icons.Default.Bookmarks,
                            label = strings.quickLibrary,
                            accent = MaterialTheme.colorScheme.primary,
                            testTag = "quick_library_button",
                            onClick = onOpenLibrary
                        )
                    }
                    item {
                        QuickActionChip(
                            icon = Icons.Default.Language,
                            label = settings.appLanguage.label,
                            accent = MaterialTheme.colorScheme.primary,
                            testTag = "quick_language_settings_button",
                            onClick = onOpenSettings
                        )
                    }
                    item {
                        QuickActionChip(
                            icon = Icons.Default.Settings,
                            label = strings.quickSettings,
                            accent = SuccessEmerald,
                            testTag = "quick_settings_button",
                            onClick = onOpenSettings
                        )
                    }
                    item {
                        QuickActionChip(
                            icon = Icons.Default.Tv,
                            label = strings.quickRemoteGuide,
                            accent = WarningAmber,
                            testTag = "quick_remote_guide_button",
                            onClick = onOpenRemoteGuide
                        )
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 880.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = strings.speedDialTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = strings.pinnedSitesCount(speedDial.size),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    val gridHeight = (((speedDial.size + 1) / 3) + 1) * 124
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 156.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        userScrollEnabled = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(gridHeight.coerceIn(140, 420).dp)
                    ) {
                        items(speedDial, key = { it.id }) { bookmark ->
                            SpeedDialTile(
                                bookmark = bookmark,
                                onClick = { onNavigateUrl(bookmark.url) }
                            )
                        }
                        item {
                            AddSpeedDialTile(label = strings.addSite, onClick = onOpenLibrary)
                        }
                    }
                }
            }

            if (recentHistory.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 880.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = strings.jumpBackIn,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(recentHistory, key = { it.id }) { item ->
                                RecentHistoryCard(
                                    entry = item,
                                    onClick = { onNavigateUrl(item.url) }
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
private fun TelemetryBadge(
    icon: ImageVector,
    label: String,
    accent: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .background(accent.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = accent
        )
    }
}

@Composable
private fun QuickActionChip(
    icon: ImageVector,
    label: String,
    accent: Color,
    testTag: String,
    onClick: () -> Unit
) {
    TvFocusableSurface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        defaultContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.9f),
        minHeight = 48.dp,
        modifier = Modifier.testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun SpeedDialTile(
    bookmark: BookmarkEntity,
    onClick: () -> Unit
) {
    val accent = Color(bookmark.accentHex)
    val monogram = bookmark.title.trim().take(2).uppercase().ifEmpty { "TV" }
    val host = UrlResolver.formatDisplayHost(bookmark.url)

    TvFocusableSurface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        defaultContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.92f),
        minHeight = 104.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("speed_dial_${bookmark.id}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.2f))
            ) {
                Text(
                    text = monogram,
                    style = MaterialTheme.typography.titleLarge,
                    color = accent,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = bookmark.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = host,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun AddSpeedDialTile(label: String, onClick: () -> Unit) {
    TvFocusableSurface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        defaultContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
        minHeight = 104.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("speed_dial_manage_button")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun RecentHistoryCard(
    entry: HistoryEntity,
    onClick: () -> Unit
) {
    TvFocusableSurface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        defaultContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.88f),
        minWidth = 200.dp,
        minHeight = 76.dp,
        modifier = Modifier
            .widthIn(min = 200.dp, max = 260.dp)
            .testTag("recent_history_${entry.id}")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = entry.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = UrlResolver.formatDisplayHost(entry.url),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
