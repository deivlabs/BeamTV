package com.example.ui.components

import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.model.TvNavigationMode
import com.example.engine.BrowserTab
import com.example.engine.WebViewHostManager
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.IncognitoViolet
import com.example.ui.theme.MidnightBg
import com.example.ui.viewmodel.CursorState

@Composable
fun WebViewport(
    activeTab: BrowserTab,
    webViewManager: WebViewHostManager,
    cursorState: CursorState,
    navigationMode: TvNavigationMode,
    isTopBarVisible: Boolean,
    fullscreenVideoView: View?,
    onViewportSized: (Int, Int) -> Unit,
    onShowTopBar: () -> Unit,
    onRetry: () -> Unit,
    onGoHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightBg)
            .onSizeChanged { size ->
                onViewportSized(size.width, size.height)
            }
    ) {
        if (fullscreenVideoView != null) {
            AndroidView(
                factory = { ctx ->
                    FrameLayout(ctx).apply {
                        setBackgroundColor(android.graphics.Color.BLACK)
                        (fullscreenVideoView.parent as? ViewGroup)?.removeView(fullscreenVideoView)
                        addView(
                            fullscreenVideoView,
                            FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            key(activeTab.id) {
                AndroidView(
                    factory = { ctx ->
                        FrameLayout(ctx).apply {
                            val wv = webViewManager.getOrCreateWebView(activeTab)
                            (wv.parent as? ViewGroup)?.removeView(wv)
                            addView(
                                wv,
                                FrameLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                            )
                        }
                    },
                    update = { container ->
                        val wv = webViewManager.getOrCreateWebView(activeTab)
                        if (wv.parent !== container) {
                            (wv.parent as? ViewGroup)?.removeView(wv)
                            container.removeAllViews()
                            container.addView(
                                wv,
                                FrameLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                            )
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            if (activeTab.errorMessage != null) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MidnightBg.copy(alpha = 0.94f))
                        .padding(32.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(56.dp)
                        )
                        Text(
                            text = strings.pageLoadErrorTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = activeTab.errorMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            TvFocusableSurface(
                                onClick = onRetry,
                                selected = true,
                                modifier = Modifier.testTag("error_retry_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(strings.retryButton, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                            TvFocusableSurface(
                                onClick = onGoHome,
                                modifier = Modifier.testTag("error_home_button")
                            ) {
                                Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                                    Text(strings.startPageName, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }

            VirtualCursorOverlay(
                cursor = cursorState,
                visible = navigationMode == TvNavigationMode.VIRTUAL_CURSOR && cursorState.isWebContentFocused,
                accentColor = if (activeTab.isIncognito) IncognitoViolet else MaterialTheme.colorScheme.primary
            )

            if (!isTopBarVisible) {
                TvFocusableSurface(
                    onClick = onShowTopBar,
                    shape = RoundedCornerShape(14.dp),
                    defaultContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                    minWidth = 48.dp,
                    minHeight = 48.dp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(14.dp)
                        .testTag("show_bar_fab")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = stringResource(R.string.cd_show_bar),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = strings.controlsPill,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}
