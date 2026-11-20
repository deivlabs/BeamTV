package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.MidnightBg

@Composable
fun RemoteGuideDialog(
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
            .padding(24.dp)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(24.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(strings.remoteGuideTitle, style = MaterialTheme.typography.headlineSmall)
                    TvFocusableSurface(
                        onClick = onDismiss,
                        minWidth = 48.dp,
                        minHeight = 48.dp,
                        modifier = Modifier.testTag("remote_guide_close_button")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(12.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Close remote guide")
                        }
                    }
                }

                RemoteShortcutRow(
                    keyLabel = strings.shortcutArrowsKey,
                    description = strings.shortcutArrowsDesc
                )
                RemoteShortcutRow(
                    keyLabel = strings.shortcutOkKey,
                    description = strings.shortcutOkDesc
                )
                RemoteShortcutRow(
                    keyLabel = strings.shortcutTopKey,
                    description = strings.shortcutTopDesc
                )
                RemoteShortcutRow(
                    keyLabel = strings.shortcutBookmarkKey,
                    description = strings.shortcutBookmarkDesc
                )
                RemoteShortcutRow(
                    keyLabel = strings.shortcutBackKey,
                    description = strings.shortcutBackDesc
                )

                Spacer(modifier = Modifier.height(6.dp))
                TvFocusableSurface(
                    onClick = onDismiss,
                    selected = true,
                    modifier = Modifier
                        .align(Alignment.End)
                        .testTag("remote_guide_done_button")
                ) {
                    Box(modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)) {
                        Text(strings.gotItButton, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun RemoteShortcutRow(keyLabel: String, description: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .background(
                        MaterialTheme.colorScheme.primaryContainer,
                        RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = keyLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
