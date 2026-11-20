package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BookmarkEntity
import com.example.data.model.HistoryEntity
import com.example.engine.UrlResolver
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.WarningAmber
import com.example.ui.viewmodel.LibraryTab
import java.text.DateFormat
import java.util.Date

@Composable
fun LibraryDrawer(
    initialTab: LibraryTab,
    bookmarks: List<BookmarkEntity>,
    history: List<HistoryEntity>,
    currentPageTitle: String,
    currentPageUrl: String,
    canPinCurrentPage: Boolean,
    onSelectUrl: (String) -> Unit,
    onAddBookmark: (String, String) -> Unit,
    onDeleteBookmark: (Long) -> Unit,
    onDeleteHistory: (Long) -> Unit,
    onClearHistory: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onDismiss)
    val strings = LocalAppStrings.current

    var selectedTab by remember(initialTab) { mutableStateOf(initialTab) }
    var showAddForm by remember { mutableStateOf(false) }
    var newTitle by remember(currentPageTitle) { mutableStateOf(if (canPinCurrentPage) currentPageTitle else "") }
    var newUrl by remember(currentPageUrl) { mutableStateOf(if (canPinCurrentPage) currentPageUrl else "https://") }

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
                .fillMaxHeight(0.88f)
                .widthIn(max = 820.dp)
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
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TvFocusableSurface(
                            onClick = { selectedTab = LibraryTab.BOOKMARKS },
                            selected = selectedTab == LibraryTab.BOOKMARKS,
                            modifier = Modifier.testTag("library_tab_bookmarks")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                            ) {
                                Icon(Icons.Default.Bookmarks, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text(strings.bookmarksTab(bookmarks.size), style = MaterialTheme.typography.labelLarge)
                            }
                        }

                        TvFocusableSurface(
                            onClick = { selectedTab = LibraryTab.HISTORY },
                            selected = selectedTab == LibraryTab.HISTORY,
                            modifier = Modifier.testTag("library_tab_history")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                            ) {
                                Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text(strings.historyTab(history.size), style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }

                    TvFocusableSurface(
                        onClick = onDismiss,
                        minWidth = 48.dp,
                        minHeight = 48.dp,
                        modifier = Modifier.testTag("library_close_button")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(12.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Close library")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (selectedTab == LibraryTab.BOOKMARKS) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TvFocusableSurface(
                            onClick = { showAddForm = !showAddForm },
                            selected = showAddForm,
                            modifier = Modifier.testTag("library_toggle_add_bookmark")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Text(
                                    text = if (canPinCurrentPage) strings.pinCurrentOrCustom else strings.addNewBookmark,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }

                    if (showAddForm) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(14.dp)
                            ) {
                                OutlinedTextField(
                                    value = newTitle,
                                    onValueChange = { newTitle = it },
                                    label = { Text(strings.titleField) },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("add_bookmark_title_input")
                                )
                                OutlinedTextField(
                                    value = newUrl,
                                    onValueChange = { newUrl = it },
                                    label = { Text(strings.urlField) },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("add_bookmark_url_input")
                                )
                                TvFocusableSurface(
                                    onClick = {
                                        if (newUrl.isNotBlank()) {
                                            onAddBookmark(newTitle.ifBlank { newUrl }, newUrl)
                                            showAddForm = false
                                        }
                                    },
                                    selected = true,
                                    modifier = Modifier.testTag("save_bookmark_button")
                                ) {
                                    Box(modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
                                        Text(strings.saveToSpeedDial, style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (bookmarks.isEmpty()) {
                        EmptyLibraryState(
                            icon = Icons.Default.Star,
                            title = strings.emptyBookmarksTitle,
                            subtitle = strings.emptyBookmarksSubtitle
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(bookmarks, key = { it.id }) { item ->
                                LibraryRow(
                                    title = item.title,
                                    subtitle = item.url,
                                    isStarred = true,
                                    onOpen = { onSelectUrl(item.url) },
                                    onDelete = { onDeleteBookmark(item.id) },
                                    testTagPrefix = "bookmark_row_${item.id}"
                                )
                            }
                        }
                    }
                } else {
                    if (history.isNotEmpty()) {
                        Row(
                            horizontalArrangement = Arrangement.End,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            TvFocusableSurface(
                                onClick = onClearHistory,
                                modifier = Modifier.testTag("clear_history_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = strings.clearAllHistory,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    if (history.isEmpty()) {
                        EmptyLibraryState(
                            icon = Icons.Default.History,
                            title = strings.emptyHistoryTitle,
                            subtitle = strings.emptyHistorySubtitle
                        )
                    } else {
                        val formatter = remember { DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT) }
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(history, key = { it.id }) { entry ->
                                LibraryRow(
                                    title = entry.title,
                                    subtitle = "${UrlResolver.formatDisplayHost(entry.url)} • ${formatter.format(Date(entry.visitedAt))}",
                                    isStarred = false,
                                    onOpen = { onSelectUrl(entry.url) },
                                    onDelete = { onDeleteHistory(entry.id) },
                                    testTagPrefix = "history_row_${entry.id}"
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
private fun LibraryRow(
    title: String,
    subtitle: String,
    isStarred: Boolean,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
    testTagPrefix: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        TvFocusableSurface(
            onClick = onOpen,
            shape = RoundedCornerShape(14.dp),
            defaultContainerColor = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier
                .weight(1f)
                .testTag("${testTagPrefix}_open")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Icon(
                    imageVector = if (isStarred) Icons.Default.Star else Icons.Default.Public,
                    contentDescription = null,
                    tint = if (isStarred) WarningAmber else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        TvFocusableSurface(
            onClick = onDelete,
            shape = RoundedCornerShape(14.dp),
            minWidth = 48.dp,
            minHeight = 56.dp,
            modifier = Modifier.testTag("${testTagPrefix}_delete")
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(14.dp)) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Remove $title",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun EmptyLibraryState(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(48.dp)
            )
            Text(title, style = MaterialTheme.typography.titleLarge)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
