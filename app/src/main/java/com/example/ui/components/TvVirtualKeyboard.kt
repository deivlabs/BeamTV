package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardCapslock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SpaceBar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BookmarkEntity
import com.example.data.model.HistoryEntity
import com.example.engine.UrlResolver
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.MidnightBg

private val QwertyRow1 = listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p")
private val QwertyRow2 = listOf("a", "s", "d", "f", "g", "h", "j", "k", "l")
private val QwertyRow3 = listOf("z", "x", "c", "v", "b", "n", "m", ".", "-")

private val SymbolRow1 = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
private val SymbolRow2 = listOf(":", "/", "?", "&", "=", "_", "-", "+", "%")
private val SymbolRow3 = listOf("@", "#", "~", "(", ")", "'", "\"", ",", ".")

private val QuickUrlTokens = listOf("https://", ".com", ".org", ".net", ".tv", "/", "www.")

@Composable
fun TvVirtualKeyboard(
    initialText: String,
    bookmarks: List<BookmarkEntity>,
    history: List<HistoryEntity>,
    onSubmit: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onDismiss)
    val strings = LocalAppStrings.current

    var fieldValue by remember(initialText) {
        mutableStateOf(
            TextFieldValue(
                text = initialText,
                selection = TextRange(initialText.length)
            )
        )
    }
    var isShift by remember { mutableStateOf(false) }
    var isSymbols by remember { mutableStateOf(false) }
    val initialKeyFocus = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        runCatching { initialKeyFocus.requestFocus() }
    }

    val query = fieldValue.text.trim()
    val suggestions = remember(query, bookmarks, history) {
        if (query.isEmpty()) {
            bookmarks.take(5).map { it.title to it.url }
        } else {
            val matchedBookmarks = bookmarks
                .filter { it.title.contains(query, true) || it.url.contains(query, true) }
                .map { it.title to it.url }
            val matchedHistory = history
                .filter { it.title.contains(query, true) || it.url.contains(query, true) }
                .map { it.title to it.url }
            (matchedBookmarks + matchedHistory).distinctBy { it.second }.take(5)
        }
    }

    fun insertText(token: String) {
        val current = fieldValue
        val start = current.selection.min.coerceIn(0, current.text.length)
        val end = current.selection.max.coerceIn(0, current.text.length)
        val updated = current.text.substring(0, start) + token + current.text.substring(end)
        val cursorPos = start + token.length
        fieldValue = TextFieldValue(text = updated, selection = TextRange(cursorPos))
    }

    fun backspace() {
        val current = fieldValue
        val start = current.selection.min.coerceIn(0, current.text.length)
        val end = current.selection.max.coerceIn(0, current.text.length)
        if (start != end) {
            val updated = current.text.removeRange(start, end)
            fieldValue = TextFieldValue(text = updated, selection = TextRange(start))
        } else if (start > 0) {
            val updated = current.text.removeRange(start - 1, start)
            fieldValue = TextFieldValue(text = updated, selection = TextRange(start - 1))
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(MidnightBg.copy(alpha = 0.90f))
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 920.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Box(modifier = Modifier.weight(1f)) {
                                if (fieldValue.text.isEmpty()) {
                                    Text(
                                        text = strings.typeUrlHint,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                BasicTextField(
                                    value = fieldValue,
                                    onValueChange = { fieldValue = it },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.titleMedium.copy(
                                        color = MaterialTheme.colorScheme.onSurface
                                    ),
                                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Uri,
                                        imeAction = ImeAction.Go
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onGo = { onSubmit(fieldValue.text) }
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("virtual_keyboard_input")
                                )
                            }
                        }
                    }

                    TvFocusableSurface(
                        onClick = { fieldValue = TextFieldValue("") },
                        minWidth = 48.dp,
                        minHeight = 52.dp,
                        modifier = Modifier.testTag("keyboard_clear_button")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(12.dp)) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear address",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    TvFocusableSurface(
                        onClick = { onSubmit(fieldValue.text) },
                        selected = true,
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        minWidth = 88.dp,
                        minHeight = 52.dp,
                        modifier = Modifier.testTag("keyboard_go_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Text(
                                text = strings.goButton,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = strings.goButton,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    TvFocusableSurface(
                        onClick = onDismiss,
                        minWidth = 48.dp,
                        minHeight = 52.dp,
                        modifier = Modifier.testTag("keyboard_close_button")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(12.dp)) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close keyboard"
                            )
                        }
                    }
                }

                if (suggestions.isNotEmpty()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        items(suggestions, key = { it.second }) { (title, url) ->
                            TvFocusableSurface(
                                onClick = { onSubmit(url) },
                                shape = RoundedCornerShape(12.dp),
                                defaultContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                                minHeight = 48.dp,
                                modifier = Modifier.testTag("keyboard_suggestion_${url.hashCode()}")
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = UrlResolver.formatDisplayHost(url),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(QuickUrlTokens) { token ->
                        TvFocusableSurface(
                            onClick = { insertText(token) },
                            shape = RoundedCornerShape(10.dp),
                            defaultContainerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            minHeight = 48.dp,
                            modifier = Modifier.testTag("keyboard_token_$token")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = token,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                val row1 = if (isSymbols) SymbolRow1 else QwertyRow1
                val row2 = if (isSymbols) SymbolRow2 else QwertyRow2
                val row3 = if (isSymbols) SymbolRow3 else QwertyRow3

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        row1.forEachIndexed { idx, keyChar ->
                            val label = if (!isSymbols && isShift) keyChar.uppercase() else keyChar
                            TvKeyButton(
                                label = label,
                                modifier = Modifier
                                    .weight(1f)
                                    .then(if (idx == 0) Modifier.focusRequester(initialKeyFocus) else Modifier),
                                onClick = {
                                    insertText(label)
                                    if (isShift) isShift = false
                                }
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        row2.forEach { keyChar ->
                            val label = if (!isSymbols && isShift) keyChar.uppercase() else keyChar
                            TvKeyButton(
                                label = label,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    insertText(label)
                                    if (isShift) isShift = false
                                }
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TvFocusableSurface(
                            onClick = { isShift = !isShift },
                            selected = isShift,
                            shape = RoundedCornerShape(12.dp),
                            minHeight = 52.dp,
                            modifier = Modifier
                                .weight(1.3f)
                                .testTag("keyboard_shift_button")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(10.dp)) {
                                Icon(
                                    imageVector = Icons.Default.KeyboardCapslock,
                                    contentDescription = "Toggle uppercase",
                                    tint = if (isShift) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        row3.forEach { keyChar ->
                            val label = if (!isSymbols && isShift) keyChar.uppercase() else keyChar
                            TvKeyButton(
                                label = label,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    insertText(label)
                                    if (isShift) isShift = false
                                }
                            )
                        }

                        TvFocusableSurface(
                            onClick = { backspace() },
                            shape = RoundedCornerShape(12.dp),
                            minHeight = 52.dp,
                            modifier = Modifier
                                .weight(1.4f)
                                .testTag("keyboard_backspace_button")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(10.dp)) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Backspace,
                                    contentDescription = "Backspace"
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TvFocusableSurface(
                            onClick = { isSymbols = !isSymbols },
                            selected = isSymbols,
                            shape = RoundedCornerShape(12.dp),
                            minHeight = 52.dp,
                            modifier = Modifier
                                .weight(1.4f)
                                .testTag("keyboard_symbols_button")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = if (isSymbols) "ABC" else "123 / #",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }

                        TvFocusableSurface(
                            onClick = { insertText(" ") },
                            shape = RoundedCornerShape(12.dp),
                            minHeight = 52.dp,
                            modifier = Modifier
                                .weight(4f)
                                .testTag("keyboard_space_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SpaceBar,
                                    contentDescription = strings.spaceKey,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.spaceKey, style = MaterialTheme.typography.labelLarge)
                            }
                        }

                        TvFocusableSurface(
                            onClick = { insertText(".com") },
                            shape = RoundedCornerShape(12.dp),
                            minHeight = 52.dp,
                            modifier = Modifier
                                .weight(1.3f)
                                .testTag("keyboard_dotcom_button")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(10.dp)) {
                                Text(".com", style = MaterialTheme.typography.labelLarge)
                            }
                        }

                        TvFocusableSurface(
                            onClick = { onSubmit(fieldValue.text) },
                            selected = true,
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(12.dp),
                            minHeight = 52.dp,
                            modifier = Modifier
                                .weight(1.6f)
                                .testTag("keyboard_submit_button")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = strings.searchButton,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.Bold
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
private fun TvKeyButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TvFocusableSurface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        defaultContainerColor = MaterialTheme.colorScheme.surfaceContainer,
        minWidth = 34.dp,
        minHeight = 52.dp,
        modifier = modifier.testTag("keyboard_key_$label")
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
