package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.engine.BrowserTab
import com.example.engine.UrlResolver
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.IncognitoViolet
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.SuccessEmerald

@Composable
fun TabsDrawer(
    tabs: List<BrowserTab>,
    activeTabIndex: Int,
    lowMemoryMode: Boolean,
    onSelectTab: (Int) -> Unit,
    onCloseTab: (Int) -> Unit,
    onNewTab: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onDismiss)
    val strings = LocalAppStrings.current

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(MidnightBg.copy(alpha = 0.86f))
            .padding(20.dp)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.84f)
                .widthIn(max = 760.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text(
                            text = strings.openTabsTitle(tabs.size),
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = if (lowMemoryMode) strings.ecoRamSubtitle else strings.standardRamSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    TvFocusableSurface(
                        onClick = onDismiss,
                        minWidth = 48.dp,
                        minHeight = 48.dp,
                        modifier = Modifier.testTag("tabs_close_drawer_button")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(12.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Close tabs drawer")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TvFocusableSurface(
                        onClick = { onNewTab(false) },
                        selected = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("new_tab_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(strings.newTabButton, style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    TvFocusableSurface(
                        onClick = { onNewTab(true) },
                        defaultContainerColor = IncognitoViolet.copy(alpha = 0.16f),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("new_incognito_tab_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Icon(
                                Icons.Default.Security,
                                contentDescription = null,
                                tint = IncognitoViolet
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                strings.newIncognitoButton,
                                style = MaterialTheme.typography.labelLarge,
                                color = IncognitoViolet
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    itemsIndexed(tabs, key = { _, tab -> tab.id }) { index, tab ->
                        val isActive = index == activeTabIndex
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            TvFocusableSurface(
                                onClick = { onSelectTab(index) },
                                selected = isActive,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("tab_item_$index")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                                ) {
                                    Icon(
                                        imageVector = if (tab.isIncognito) Icons.Default.Security else Icons.Default.Public,
                                        contentDescription = null,
                                        tint = if (tab.isIncognito) IncognitoViolet else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (tab.isHomePage) strings.startPageName else tab.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (tab.isHomePage) strings.startPageName else UrlResolver.formatDisplayHost(tab.url),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (isActive) {
                                        Text(
                                            text = strings.activeTag,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SuccessEmerald
                                        )
                                    } else if (tab.isSuspended) {
                                        Text(
                                            text = strings.ecoSleepTag,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            TvFocusableSurface(
                                onClick = { onCloseTab(index) },
                                minWidth = 48.dp,
                                minHeight = 56.dp,
                                modifier = Modifier.testTag("close_tab_item_$index")
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(14.dp)) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Close tab ${tab.title}"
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
