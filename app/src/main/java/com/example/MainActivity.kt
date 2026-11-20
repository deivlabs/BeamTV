package com.example

import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.LibraryDrawer
import com.example.ui.components.RemoteGuideDialog
import com.example.ui.components.SettingsSheet
import com.example.ui.components.StartPage
import com.example.ui.components.TabsDrawer
import com.example.ui.components.TopControlBar
import com.example.ui.components.TvVirtualKeyboard
import com.example.ui.components.WebViewport
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.resolveStrings
import com.example.ui.theme.BeamTvTheme
import com.example.ui.theme.MidnightBg
import com.example.ui.viewmodel.BrowserOverlay
import com.example.ui.viewmodel.BrowserViewModel
import com.example.ui.viewmodel.LibraryTab
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private val viewModel: BrowserViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BeamTvApp(viewModel = viewModel)
        }
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= TRIM_MEMORY_RUNNING_MODERATE) {
            viewModel.onTrimMemory()
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_MENU,
                KeyEvent.KEYCODE_MEDIA_TOP_MENU -> {
                    viewModel.toggleTopBar()
                    return true
                }
                KeyEvent.KEYCODE_BOOKMARK,
                KeyEvent.KEYCODE_F2 -> {
                    viewModel.openLibrary(LibraryTab.BOOKMARKS)
                    return true
                }
                KeyEvent.KEYCODE_MEDIA_REWIND -> {
                    if (viewModel.goBack()) return true
                }
                KeyEvent.KEYCODE_MEDIA_FAST_FORWARD -> {
                    viewModel.goForward()
                    return true
                }
                KeyEvent.KEYCODE_DPAD_UP,
                KeyEvent.KEYCODE_DPAD_DOWN,
                KeyEvent.KEYCODE_DPAD_LEFT,
                KeyEvent.KEYCODE_DPAD_RIGHT,
                KeyEvent.KEYCODE_DPAD_CENTER,
                KeyEvent.KEYCODE_ENTER -> {
                    if (viewModel.handleWebDpadDirection(event.keyCode)) {
                        return true
                    }
                }
            }
        }
        return super.dispatchKeyEvent(event)
    }
}

@Composable
fun BeamTvApp(viewModel: BrowserViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val isBookmarked by viewModel.isCurrentPageBookmarked.collectAsStateWithLifecycle()
    val fullscreenView by viewModel.fullscreenView.collectAsStateWithLifecycle()

    val activeTab = uiState.activeTab
    val addressBarFocusRequester = remember { FocusRequester() }
    val appStrings = remember(settings.appLanguage) { resolveStrings(settings.appLanguage) }

    LaunchedEffect(Unit) {
        viewModel.scheduleIdleWebViewPrewarm()
        viewModel.focusTopBarEvents.collect {
            runCatching { addressBarFocusRequester.requestFocus() }
        }
    }

    LaunchedEffect(uiState.statusBanner) {
        if (uiState.statusBanner != null) {
            delay(2800)
            viewModel.dismissBanner()
        }
    }

    BackHandler(
        enabled = fullscreenView != null ||
            uiState.overlay != BrowserOverlay.NONE ||
            !activeTab.isHomePage
    ) {
        viewModel.goBack()
    }

    CompositionLocalProvider(LocalAppStrings provides appStrings) {
        BeamTvTheme(isIncognito = activeTab.isIncognito) {
            Scaffold(
                containerColor = MidnightBg,
                contentWindowInsets = WindowInsets.safeDrawing,
                modifier = Modifier.fillMaxSize()
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MidnightBg)
                        .padding(innerPadding)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        AnimatedVisibility(visible = uiState.isTopBarVisible && fullscreenView == null) {
                            TopControlBar(
                                activeTab = activeTab,
                                tabCount = uiState.tabs.size,
                                isBookmarked = isBookmarked,
                                adBlockerEnabled = settings.adBlockerEnabled,
                                navigationMode = settings.navigationMode,
                                addressBarFocusRequester = addressBarFocusRequester,
                                onBack = { viewModel.goBack() },
                                onForward = { viewModel.goForward() },
                                onReloadOrStop = { viewModel.reloadOrStop() },
                                onHome = { viewModel.goHome() },
                                onOpenKeyboard = { viewModel.openKeyboard() },
                                onToggleAdBlock = { viewModel.toggleAdBlocker() },
                                onToggleBookmark = { viewModel.toggleCurrentBookmark() },
                                onToggleNavMode = { viewModel.toggleNavigationMode() },
                                onOpenTabs = { viewModel.openTabs() },
                                onOpenLibrary = { viewModel.openLibrary() },
                                onOpenSettings = { viewModel.openSettings() },
                                onHideBar = { viewModel.toggleTopBar() }
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            if (activeTab.isHomePage) {
                                StartPage(
                                    bookmarks = bookmarks,
                                    history = history,
                                    settings = settings,
                                    isIncognito = activeTab.isIncognito,
                                    totalAdsBlocked = uiState.totalAdsBlocked,
                                    onOpenKeyboard = { viewModel.openKeyboard("") },
                                    onNavigateUrl = { viewModel.navigateTo(it) },
                                    onOpenIncognitoTab = { viewModel.openNewTab(isIncognito = true) },
                                    onOpenLibrary = { viewModel.openLibrary(LibraryTab.BOOKMARKS) },
                                    onOpenSettings = { viewModel.openSettings() },
                                    onOpenRemoteGuide = { viewModel.openRemoteGuide() }
                                )
                            } else {
                                WebViewport(
                                    activeTab = activeTab,
                                    webViewManager = viewModel.webViewManager,
                                    cursorState = uiState.cursor,
                                    navigationMode = settings.navigationMode,
                                    isTopBarVisible = uiState.isTopBarVisible,
                                    fullscreenVideoView = fullscreenView,
                                    onViewportSized = { w, h -> viewModel.updateViewportSize(w, h) },
                                    onShowTopBar = { viewModel.toggleTopBar() },
                                    onRetry = { viewModel.reloadOrStop() },
                                    onGoHome = { viewModel.goHome() }
                                )
                            }
                        }
                    }

                    when (uiState.overlay) {
                        BrowserOverlay.KEYBOARD -> {
                            TvVirtualKeyboard(
                                initialText = uiState.keyboardInitialText,
                                bookmarks = bookmarks,
                                history = history,
                                onSubmit = { viewModel.navigateTo(it) },
                                onDismiss = { viewModel.closeOverlay() }
                            )
                        }
                        BrowserOverlay.LIBRARY -> {
                            LibraryDrawer(
                                initialTab = uiState.activeLibraryTab,
                                bookmarks = bookmarks,
                                history = history,
                                currentPageTitle = activeTab.title,
                                currentPageUrl = activeTab.url,
                                canPinCurrentPage = !activeTab.isHomePage,
                                onSelectUrl = { viewModel.navigateTo(it) },
                                onAddBookmark = { title, url -> viewModel.addBookmark(title, url) },
                                onDeleteBookmark = { viewModel.deleteBookmark(it) },
                                onDeleteHistory = { viewModel.deleteHistoryItem(it) },
                                onClearHistory = { viewModel.clearHistory() },
                                onDismiss = { viewModel.closeOverlay() }
                            )
                        }
                        BrowserOverlay.TABS -> {
                            TabsDrawer(
                                tabs = uiState.tabs,
                                activeTabIndex = uiState.activeTabIndex,
                                lowMemoryMode = settings.lowMemoryMode,
                                onSelectTab = { viewModel.switchTab(it) },
                                onCloseTab = { viewModel.closeTab(it) },
                                onNewTab = { incognito -> viewModel.openNewTab(incognito) },
                                onDismiss = { viewModel.closeOverlay() }
                            )
                        }
                        BrowserOverlay.SETTINGS -> {
                            SettingsSheet(
                                settings = settings,
                                totalAdsBlocked = uiState.totalAdsBlocked,
                                onUpdateSettings = { viewModel.updateBooleanSetting(it) },
                                onSelectLanguage = { viewModel.updateLanguage(it) },
                                onAdjustTextZoom = { viewModel.adjustTextZoom(it) },
                                onSelectSearchEngine = { viewModel.updateSearchEngine(it) },
                                onSelectPointerSpeed = { viewModel.updatePointerSpeed(it) },
                                onSelectCacheStrategy = { viewModel.updateCacheStrategy(it) },
                                onSelectUserAgent = { viewModel.updateUserAgent(it) },
                                onUpdateHomepage = { viewModel.updateHomepage(it) },
                                onClearCookies = { viewModel.clearCookies() },
                                onClearCache = { viewModel.clearCache() },
                                onClearHistory = { viewModel.clearHistory() },
                                onClearAllSiteData = { viewModel.clearAllSiteData() },
                                onDismiss = { viewModel.closeOverlay() }
                            )
                        }
                        BrowserOverlay.REMOTE_GUIDE -> {
                            RemoteGuideDialog(onDismiss = { viewModel.closeOverlay() })
                        }
                        BrowserOverlay.NONE -> Unit
                    }

                    AnimatedVisibility(
                        visible = uiState.statusBanner != null,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                            .padding(bottom = 24.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(14.dp),
                            tonalElevation = 10.dp,
                            modifier = Modifier.testTag("status_banner")
                        ) {
                            Text(
                                text = uiState.statusBanner.orEmpty(),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
