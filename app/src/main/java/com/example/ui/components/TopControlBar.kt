package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mouse
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwipeVertical
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.TvNavigationMode
import com.example.engine.BrowserTab
import com.example.engine.UrlResolver
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.IncognitoViolet
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.WarningAmber

@Composable
fun TopControlBar(
    activeTab: BrowserTab,
    tabCount: Int,
    isBookmarked: Boolean,
    adBlockerEnabled: Boolean,
    navigationMode: TvNavigationMode,
    addressBarFocusRequester: FocusRequester,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onReloadOrStop: () -> Unit,
    onHome: () -> Unit,
    onOpenKeyboard: () -> Unit,
    onToggleAdBlock: () -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleNavMode: () -> Unit,
    onOpenTabs: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenSettings: () -> Unit,
    onHideBar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isIncognito = activeTab.isIncognito
    val secure = UrlResolver.isSecure(activeTab.url)

    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        tonalElevation = 6.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                val isWideLayout = maxWidth >= 720.dp
                if (isWideLayout) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        BarIconButton(
                            icon = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            enabled = activeTab.canGoBack || !activeTab.isHomePage,
                            testTag = "nav_back_button",
                            onClick = onBack
                        )
                        BarIconButton(
                            icon = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = stringResource(R.string.cd_forward),
                            enabled = activeTab.canGoForward,
                            testTag = "nav_forward_button",
                            onClick = onForward
                        )
                        BarIconButton(
                            icon = if (activeTab.isLoading) Icons.Default.Close else Icons.Default.Refresh,
                            contentDescription = if (activeTab.isLoading) stringResource(R.string.cd_stop) else stringResource(R.string.cd_reload),
                            enabled = !activeTab.isHomePage,
                            testTag = "nav_reload_button",
                            onClick = onReloadOrStop
                        )
                        BarIconButton(
                            icon = Icons.Default.Home,
                            contentDescription = stringResource(R.string.cd_home),
                            selected = activeTab.isHomePage,
                            testTag = "nav_home_button",
                            onClick = onHome
                        )

                        UrlAddressPill(
                            activeTab = activeTab,
                            secure = secure,
                            isIncognito = isIncognito,
                            focusRequester = addressBarFocusRequester,
                            onClick = onOpenKeyboard,
                            modifier = Modifier.weight(1f)
                        )

                        AdBlockPillButton(
                            enabled = adBlockerEnabled,
                            blockedCount = activeTab.blockedOnPage,
                            onClick = onToggleAdBlock
                        )

                        BarIconButton(
                            icon = if (isBookmarked) Icons.Default.Star else Icons.Outlined.StarBorder,
                            contentDescription = stringResource(R.string.cd_bookmark_toggle),
                            enabled = !activeTab.isHomePage,
                            selected = isBookmarked,
                            tintOverride = if (isBookmarked) WarningAmber else null,
                            testTag = "bookmark_star_button",
                            onClick = onToggleBookmark
                        )

                        BarIconButton(
                            icon = if (navigationMode == TvNavigationMode.VIRTUAL_CURSOR) {
                                Icons.Default.Mouse
                            } else {
                                Icons.Default.SwipeVertical
                            },
                            contentDescription = stringResource(R.string.cd_nav_mode),
                            selected = navigationMode == TvNavigationMode.VIRTUAL_CURSOR,
                            testTag = "nav_mode_toggle_button",
                            onClick = onToggleNavMode
                        )

                        TabsCountButton(
                            tabCount = tabCount,
                            isIncognito = isIncognito,
                            onClick = onOpenTabs
                        )

                        BarIconButton(
                            icon = Icons.Default.Bookmarks,
                            contentDescription = stringResource(R.string.cd_bookmarks_history),
                            testTag = "library_button",
                            onClick = onOpenLibrary
                        )

                        BarIconButton(
                            icon = Icons.Default.Settings,
                            contentDescription = stringResource(R.string.cd_settings),
                            testTag = "settings_button",
                            onClick = onOpenSettings
                        )

                        if (!activeTab.isHomePage) {
                            BarIconButton(
                                icon = Icons.Default.Fullscreen,
                                contentDescription = stringResource(R.string.cd_hide_bar),
                                testTag = "hide_bar_button",
                                onClick = onHideBar
                            )
                        }
                    }
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            BarIconButton(
                                icon = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back),
                                enabled = activeTab.canGoBack || !activeTab.isHomePage,
                                testTag = "nav_back_button",
                                onClick = onBack
                            )
                            UrlAddressPill(
                                activeTab = activeTab,
                                secure = secure,
                                isIncognito = isIncognito,
                                focusRequester = addressBarFocusRequester,
                                onClick = onOpenKeyboard,
                                modifier = Modifier.weight(1f)
                            )
                            TabsCountButton(
                                tabCount = tabCount,
                                isIncognito = isIncognito,
                                onClick = onOpenTabs
                            )
                            if (!activeTab.isHomePage) {
                                BarIconButton(
                                    icon = Icons.Default.Fullscreen,
                                    contentDescription = stringResource(R.string.cd_hide_bar),
                                    testTag = "hide_bar_button",
                                    onClick = onHideBar
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            BarIconButton(
                                icon = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = stringResource(R.string.cd_forward),
                                enabled = activeTab.canGoForward,
                                testTag = "nav_forward_button",
                                onClick = onForward
                            )
                            BarIconButton(
                                icon = if (activeTab.isLoading) Icons.Default.Close else Icons.Default.Refresh,
                                contentDescription = if (activeTab.isLoading) stringResource(R.string.cd_stop) else stringResource(R.string.cd_reload),
                                enabled = !activeTab.isHomePage,
                                testTag = "nav_reload_button",
                                onClick = onReloadOrStop
                            )
                            BarIconButton(
                                icon = Icons.Default.Home,
                                contentDescription = stringResource(R.string.cd_home),
                                selected = activeTab.isHomePage,
                                testTag = "nav_home_button",
                                onClick = onHome
                            )
                            AdBlockPillButton(
                                enabled = adBlockerEnabled,
                                blockedCount = activeTab.blockedOnPage,
                                onClick = onToggleAdBlock
                            )
                            BarIconButton(
                                icon = if (isBookmarked) Icons.Default.Star else Icons.Outlined.StarBorder,
                                contentDescription = stringResource(R.string.cd_bookmark_toggle),
                                enabled = !activeTab.isHomePage,
                                selected = isBookmarked,
                                tintOverride = if (isBookmarked) WarningAmber else null,
                                testTag = "bookmark_star_button",
                                onClick = onToggleBookmark
                            )
                            BarIconButton(
                                icon = Icons.Default.Bookmarks,
                                contentDescription = stringResource(R.string.cd_bookmarks_history),
                                testTag = "library_button",
                                onClick = onOpenLibrary
                            )
                            BarIconButton(
                                icon = Icons.Default.Settings,
                                contentDescription = stringResource(R.string.cd_settings),
                                testTag = "settings_button",
                                onClick = onOpenSettings
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = activeTab.isLoading && activeTab.progress in 1..99) {
                LinearProgressIndicator(
                    progress = { activeTab.progress / 100f },
                    color = if (isIncognito) IncognitoViolet else MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                )
            }
        }
    }
}

@Composable
private fun UrlAddressPill(
    activeTab: BrowserTab,
    secure: Boolean,
    isIncognito: Boolean,
    focusRequester: FocusRequester,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    TvFocusableSurface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        defaultContainerColor = MaterialTheme.colorScheme.surfaceContainer,
        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        minHeight = 48.dp,
        scaleOnFocus = 1.02f,
        modifier = modifier
            .focusRequester(focusRequester)
            .testTag("address_bar_button")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Icon(
                imageVector = when {
                    isIncognito -> Icons.Default.Security
                    activeTab.isHomePage -> Icons.Default.Public
                    secure -> Icons.Default.Lock
                    else -> Icons.Default.Public
                },
                contentDescription = null,
                tint = when {
                    isIncognito -> IncognitoViolet
                    secure -> SuccessEmerald
                    else -> WarningAmber
                },
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = if (activeTab.isHomePage) strings.searchHint else activeTab.url,
                style = MaterialTheme.typography.labelMedium,
                color = if (activeTab.isHomePage) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (isIncognito) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .background(
                            color = IncognitoViolet.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = strings.incognitoBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = IncognitoViolet,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun BarIconButton(
    icon: ImageVector,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    selected: Boolean = false,
    tintOverride: Color? = null
) {
    TvFocusableSurface(
        onClick = onClick,
        enabled = enabled,
        selected = selected,
        shape = RoundedCornerShape(14.dp),
        minWidth = 48.dp,
        minHeight = 48.dp,
        modifier = Modifier.testTag(testTag)
    ) { isFocused ->
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = when {
                    !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                    tintOverride != null -> tintOverride
                    isFocused || selected -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.onSurface
                },
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun AdBlockPillButton(
    enabled: Boolean,
    blockedCount: Int,
    onClick: () -> Unit
) {
    TvFocusableSurface(
        onClick = onClick,
        selected = enabled,
        shape = RoundedCornerShape(14.dp),
        minWidth = 48.dp,
        minHeight = 48.dp,
        modifier = Modifier.testTag("ad_block_toggle_button")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Shield,
                contentDescription = stringResource(R.string.cd_ad_block),
                tint = if (enabled) SuccessEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            if (blockedCount > 0 || enabled) {
                Text(
                    text = if (enabled) blockedCount.toString() else "OFF",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (enabled) SuccessEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun TabsCountButton(
    tabCount: Int,
    isIncognito: Boolean,
    onClick: () -> Unit
) {
    TvFocusableSurface(
        onClick = onClick,
        selected = isIncognito,
        shape = RoundedCornerShape(14.dp),
        minWidth = 48.dp,
        minHeight = 48.dp,
        modifier = Modifier.testTag("tabs_button")
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                text = tabCount.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = if (isIncognito) IncognitoViolet else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
