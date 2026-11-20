package com.example.ui.viewmodel

import android.app.Application
import android.os.Looper
import android.view.View
import android.webkit.WebChromeClient
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AppLanguage
import com.example.data.model.BookmarkEntity
import com.example.data.model.BrowserSettings
import com.example.data.model.CacheStrategy
import com.example.data.model.HistoryEntity
import com.example.data.model.PointerSpeed
import com.example.data.model.SearchEngine
import com.example.data.model.TvNavigationMode
import com.example.data.model.UserAgentMode
import com.example.data.repository.BrowserRepository
import com.example.engine.BrowserTab
import com.example.engine.UrlResolver
import com.example.engine.WebTabCallbacks
import com.example.engine.WebViewHostManager
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.resolveStrings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class BrowserOverlay {
    NONE,
    KEYBOARD,
    LIBRARY,
    TABS,
    SETTINGS,
    REMOTE_GUIDE
}

enum class LibraryTab {
    BOOKMARKS,
    HISTORY
}

data class CursorState(
    val normX: Float = 0.5f,
    val normY: Float = 0.45f,
    val clickPulseId: Long = 0L,
    val isWebContentFocused: Boolean = false
)

data class BrowserUiState(
    val tabs: List<BrowserTab> = listOf(BrowserTab()),
    val activeTabIndex: Int = 0,
    val isTopBarVisible: Boolean = true,
    val overlay: BrowserOverlay = BrowserOverlay.NONE,
    val activeLibraryTab: LibraryTab = LibraryTab.BOOKMARKS,
    val keyboardInitialText: String = "",
    val totalAdsBlocked: Int = 0,
    val cursor: CursorState = CursorState(),
    val statusBanner: String? = null
) {
    val activeTab: BrowserTab
        get() = tabs.getOrElse(activeTabIndex) { tabs.first() }
}

class BrowserViewModel(application: Application) : AndroidViewModel(application), WebTabCallbacks {

    private val repository = BrowserRepository.create(application)
    val webViewManager = WebViewHostManager(application, this)

    private val _uiState = MutableStateFlow(BrowserUiState())
    val uiState: StateFlow<BrowserUiState> = _uiState.asStateFlow()

    val bookmarks: StateFlow<List<BookmarkEntity>> = repository.bookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val history: StateFlow<List<HistoryEntity>> = repository.history
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<BrowserSettings> = repository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BrowserSettings())

    val isCurrentPageBookmarked: StateFlow<Boolean> = combine(
        _uiState,
        bookmarks
    ) { state, saved ->
        val currentUrl = state.activeTab.url
        saved.any { it.url == currentUrl }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _fullscreenView = MutableStateFlow<View?>(null)
    val fullscreenView: StateFlow<View?> = _fullscreenView.asStateFlow()
    private var customViewCallback: WebChromeClient.CustomViewCallback? = null

    private val _focusTopBarEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val focusTopBarEvents: SharedFlow<Unit> = _focusTopBarEvents.asSharedFlow()

    private var viewportWidthPx: Int = 1280
    private var viewportHeightPx: Int = 720
    private var lastDpadKey: Int = -1
    private var dpadRepeatCount: Int = 0
    private var lastDpadTimestamp: Long = 0L
    private var prewarmScheduled: Boolean = false

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.ensureStarterBookmarksSeeded()
        }
        viewModelScope.launch {
            repository.settings.collect { latest ->
                webViewManager.updateSettings(latest)
            }
        }
    }

    fun scheduleIdleWebViewPrewarm() {
        if (prewarmScheduled) return
        prewarmScheduled = true
        Looper.myQueue().addIdleHandler {
            webViewManager.prewarmStandbyWebView()
            false
        }
    }

    private fun currentStrings(): AppStrings = resolveStrings(settings.value.appLanguage)

    fun updateViewportSize(widthPx: Int, heightPx: Int) {
        if (widthPx > 0 && heightPx > 0) {
            viewportWidthPx = widthPx
            viewportHeightPx = heightPx
        }
    }

    fun navigateTo(rawInput: String) {
        val resolvedUrl = UrlResolver.resolveInput(rawInput, settings.value.searchEngine)
        val activeTab = _uiState.value.activeTab
        _uiState.update { state ->
            val updatedTabs = state.tabs.mapIndexed { idx, tab ->
                if (idx == state.activeTabIndex) {
                    tab.copy(
                        url = resolvedUrl,
                        title = if (resolvedUrl == BrowserSettings.HOME_URL) {
                            currentStrings().startPageName
                        } else {
                            UrlResolver.formatDisplayHost(resolvedUrl)
                        },
                        isLoading = resolvedUrl != BrowserSettings.HOME_URL,
                        progress = if (resolvedUrl == BrowserSettings.HOME_URL) 0 else 15,
                        blockedOnPage = 0,
                        errorMessage = null,
                        isSuspended = false
                    )
                } else tab
            }
            state.copy(
                tabs = updatedTabs,
                overlay = BrowserOverlay.NONE,
                cursor = state.cursor.copy(
                    isWebContentFocused = resolvedUrl != BrowserSettings.HOME_URL
                )
            )
        }
        if (resolvedUrl != BrowserSettings.HOME_URL) {
            webViewManager.loadUrl(activeTab.id, resolvedUrl)
        }
    }

    fun goHome() {
        val home = settings.value.homepageUrl.ifBlank { BrowserSettings.HOME_URL }
        if (home == BrowserSettings.HOME_URL) {
            _uiState.update { state ->
                val updatedTabs = state.tabs.mapIndexed { idx, tab ->
                    if (idx == state.activeTabIndex) {
                        tab.copy(
                            url = BrowserSettings.HOME_URL,
                            title = currentStrings().startPageName,
                            isLoading = false,
                            progress = 0,
                            blockedOnPage = 0,
                            errorMessage = null
                        )
                    } else tab
                }
                state.copy(
                    tabs = updatedTabs,
                    isTopBarVisible = true,
                    overlay = BrowserOverlay.NONE,
                    cursor = state.cursor.copy(isWebContentFocused = false)
                )
            }
        } else {
            navigateTo(home)
        }
    }

    fun goBack(): Boolean {
        val state = _uiState.value
        if (fullscreenView.value != null) {
            exitFullscreen()
            return true
        }
        if (state.overlay != BrowserOverlay.NONE) {
            closeOverlay()
            return true
        }
        val activeTab = state.activeTab
        val webView = webViewManager.getActiveWebView(activeTab.id)
        if (!activeTab.isHomePage && webView != null && webView.canGoBack()) {
            webView.goBack()
            return true
        }
        if (!activeTab.isHomePage) {
            goHome()
            return true
        }
        return false
    }

    fun goForward() {
        val activeTab = _uiState.value.activeTab
        val webView = webViewManager.getActiveWebView(activeTab.id)
        if (webView != null && webView.canGoForward()) {
            webView.goForward()
        }
    }

    fun reloadOrStop() {
        val activeTab = _uiState.value.activeTab
        if (activeTab.isHomePage) return
        val webView = webViewManager.getActiveWebView(activeTab.id) ?: return
        if (activeTab.isLoading) {
            webView.stopLoading()
            updateTab(activeTab.id) { it.copy(isLoading = false, progress = 0) }
        } else {
            webView.reload()
        }
    }

    fun openNewTab(isIncognito: Boolean = false) {
        val currentActiveId = _uiState.value.activeTab.id
        val suspendedStates = webViewManager.suspendInactiveTabs(
            activeTabId = "",
            lowMemoryMode = settings.value.lowMemoryMode
        )
        val newTab = BrowserTab(
            title = currentStrings().startPageName,
            isIncognito = isIncognito
        )
        _uiState.update { state ->
            val updatedExisting = state.tabs.map { tab ->
                val saved = suspendedStates[tab.id]
                if (saved != null && tab.id == currentActiveId) {
                    tab.copy(isSuspended = true, savedState = saved)
                } else tab
            }
            val nextTabs = updatedExisting + newTab
            state.copy(
                tabs = nextTabs,
                activeTabIndex = nextTabs.lastIndex,
                overlay = BrowserOverlay.NONE,
                isTopBarVisible = true,
                cursor = state.cursor.copy(isWebContentFocused = false),
                statusBanner = if (isIncognito) currentStrings().bannerIncognitoOpened else null
            )
        }
    }

    fun switchTab(index: Int) {
        val state = _uiState.value
        if (index !in state.tabs.indices || index == state.activeTabIndex) {
            closeOverlay()
            return
        }
        val targetTab = state.tabs[index]
        val savedStates = webViewManager.suspendInactiveTabs(
            activeTabId = targetTab.id,
            lowMemoryMode = settings.value.lowMemoryMode
        )
        _uiState.update { cur ->
            val updated = cur.tabs.map { tab ->
                val bundle = savedStates[tab.id]
                when {
                    tab.id == targetTab.id -> tab.copy(isSuspended = false)
                    bundle != null -> tab.copy(isSuspended = true, savedState = bundle)
                    else -> tab
                }
            }
            cur.copy(
                tabs = updated,
                activeTabIndex = index,
                overlay = BrowserOverlay.NONE,
                cursor = cur.cursor.copy(isWebContentFocused = !targetTab.isHomePage)
            )
        }
    }

    fun closeTab(index: Int) {
        val state = _uiState.value
        if (index !in state.tabs.indices) return
        val closing = state.tabs[index]
        webViewManager.removeTab(closing.id)

        if (closing.isIncognito && state.tabs.count { it.isIncognito } <= 1) {
            repository.clearCookies()
            repository.clearWebStorage()
        }

        if (state.tabs.size == 1) {
            val replacement = BrowserTab(title = currentStrings().startPageName, isIncognito = false)
            _uiState.update {
                it.copy(
                    tabs = listOf(replacement),
                    activeTabIndex = 0,
                    overlay = BrowserOverlay.NONE,
                    isTopBarVisible = true,
                    cursor = it.cursor.copy(isWebContentFocused = false)
                )
            }
            return
        }

        val remaining = state.tabs.toMutableList().apply { removeAt(index) }
        val nextIndex = when {
            index < state.activeTabIndex -> state.activeTabIndex - 1
            state.activeTabIndex >= remaining.size -> remaining.lastIndex
            else -> state.activeTabIndex
        }
        _uiState.update {
            it.copy(
                tabs = remaining,
                activeTabIndex = nextIndex,
                cursor = it.cursor.copy(isWebContentFocused = !remaining[nextIndex].isHomePage)
            )
        }
    }

    fun toggleCurrentBookmark() {
        val tab = _uiState.value.activeTab
        if (tab.isHomePage) return
        val currentlyBookmarked = isCurrentPageBookmarked.value
        viewModelScope.launch {
            repository.toggleBookmark(tab.title, tab.url, currentlyBookmarked)
            val s = currentStrings()
            showBanner(if (currentlyBookmarked) s.bannerBookmarkRemoved else s.bannerBookmarkAdded)
        }
    }

    fun addBookmark(title: String, url: String) {
        val normalized = UrlResolver.resolveInput(url, settings.value.searchEngine)
        viewModelScope.launch {
            repository.addBookmark(title, normalized, pinToSpeedDial = true)
            showBanner(currentStrings().bannerBookmarkSaved(title))
        }
    }

    fun deleteBookmark(id: Long) {
        viewModelScope.launch {
            repository.deleteBookmark(id)
        }
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch {
            repository.deleteHistoryItem(id)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
            showBanner(currentStrings().bannerHistoryCleared)
        }
    }

    fun clearCookies() {
        repository.clearCookies()
        showBanner(currentStrings().bannerCookiesCleared)
    }

    fun clearCache() {
        webViewManager.clearAllCaches()
        showBanner(currentStrings().bannerCacheCleared)
    }

    fun clearAllSiteData() {
        viewModelScope.launch {
            repository.clearHistory()
            repository.clearCookies()
            repository.clearWebStorage()
            webViewManager.clearAllCaches()
            showBanner(currentStrings().bannerAllDataCleared)
        }
    }

    fun openKeyboard(initialText: String = "") {
        val current = initialText.ifEmpty {
            val tab = _uiState.value.activeTab
            if (tab.isHomePage) "" else tab.url
        }
        _uiState.update {
            it.copy(
                overlay = BrowserOverlay.KEYBOARD,
                keyboardInitialText = current,
                isTopBarVisible = true
            )
        }
    }

    fun openLibrary(tab: LibraryTab = LibraryTab.BOOKMARKS) {
        _uiState.update {
            it.copy(
                overlay = BrowserOverlay.LIBRARY,
                activeLibraryTab = tab
            )
        }
    }

    fun openTabs() {
        _uiState.update { it.copy(overlay = BrowserOverlay.TABS) }
    }

    fun openSettings() {
        _uiState.update { it.copy(overlay = BrowserOverlay.SETTINGS) }
    }

    fun openRemoteGuide() {
        _uiState.update { it.copy(overlay = BrowserOverlay.REMOTE_GUIDE) }
    }

    fun closeOverlay() {
        _uiState.update { it.copy(overlay = BrowserOverlay.NONE) }
    }

    fun toggleTopBar() {
        _uiState.update {
            val next = !it.isTopBarVisible
            it.copy(
                isTopBarVisible = next,
                cursor = it.cursor.copy(
                    isWebContentFocused = !next && !it.activeTab.isHomePage
                )
            )
        }
        if (_uiState.value.isTopBarVisible) {
            _focusTopBarEvents.tryEmit(Unit)
        }
    }

    fun exitWebPointerFocusToBar() {
        _uiState.update {
            it.copy(
                isTopBarVisible = true,
                cursor = it.cursor.copy(isWebContentFocused = false)
            )
        }
        _focusTopBarEvents.tryEmit(Unit)
    }

    fun toggleNavigationMode() {
        viewModelScope.launch {
            val nextMode = if (settings.value.navigationMode == TvNavigationMode.VIRTUAL_CURSOR) {
                TvNavigationMode.DPAD_SCROLL
            } else {
                TvNavigationMode.VIRTUAL_CURSOR
            }
            repository.updateSettings { it.copy(navigationMode = nextMode) }
            val s = currentStrings()
            showBanner(s.bannerRemoteMode(s.navModeLabel(nextMode)))
        }
    }

    fun toggleAdBlocker() {
        viewModelScope.launch {
            val next = !settings.value.adBlockerEnabled
            repository.updateSettings { it.copy(adBlockerEnabled = next) }
            val s = currentStrings()
            showBanner(if (next) s.bannerAdBlockOn else s.bannerAdBlockOff)
        }
    }

    fun updateLanguage(language: AppLanguage) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(appLanguage = language) }
            val newStrings = resolveStrings(language)
            showBanner(newStrings.bannerLanguageUpdated(language.label))
        }
    }

    fun adjustTextZoom(delta: Int) {
        viewModelScope.launch {
            repository.updateSettings {
                it.copy(textZoomPercent = (it.textZoomPercent + delta).coerceIn(75, 200))
            }
        }
    }

    fun updateSearchEngine(engine: SearchEngine) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(searchEngine = engine) }
        }
    }

    fun updatePointerSpeed(speed: PointerSpeed) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(pointerSpeed = speed) }
        }
    }

    fun updateCacheStrategy(strategy: CacheStrategy) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(cacheStrategy = strategy) }
        }
    }

    fun updateUserAgent(mode: UserAgentMode) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(userAgentMode = mode) }
            if (!_uiState.value.activeTab.isHomePage) {
                webViewManager.getActiveWebView(_uiState.value.activeTab.id)?.reload()
            }
        }
    }

    fun updateHomepage(url: String) {
        viewModelScope.launch {
            val clean = if (url.isBlank() || url.equals(BrowserSettings.HOME_URL, ignoreCase = true)) {
                BrowserSettings.HOME_URL
            } else {
                UrlResolver.resolveInput(url, settings.value.searchEngine)
            }
            repository.updateSettings { it.copy(homepageUrl = clean) }
            showBanner(currentStrings().bannerHomepageUpdated)
        }
    }

    fun updateBooleanSetting(transform: (BrowserSettings) -> BrowserSettings) {
        viewModelScope.launch {
            repository.updateSettings(transform)
        }
    }

    fun handleWebDpadDirection(keyCode: Int): Boolean {
        val state = _uiState.value
        if (state.activeTab.isHomePage || !state.cursor.isWebContentFocused || state.overlay != BrowserOverlay.NONE) {
            return false
        }

        val now = System.currentTimeMillis()
        if (keyCode == lastDpadKey && (now - lastDpadTimestamp) < 280L) {
            dpadRepeatCount = (dpadRepeatCount + 1).coerceAtMost(14)
        } else {
            dpadRepeatCount = 0
        }
        lastDpadKey = keyCode
        lastDpadTimestamp = now

        val tabId = state.activeTab.id
        val mode = settings.value.navigationMode

        if (mode == TvNavigationMode.DPAD_SCROLL) {
            val scrollStep = 140f + dpadRepeatCount * 22f
            when (keyCode) {
                android.view.KeyEvent.KEYCODE_DPAD_UP -> {
                    val webView = webViewManager.getActiveWebView(tabId)
                    if (webView != null && webView.scrollY <= 4) {
                        exitWebPointerFocusToBar()
                    } else {
                        webViewManager.scrollBy(tabId, 0f, -scrollStep)
                    }
                    return true
                }
                android.view.KeyEvent.KEYCODE_DPAD_DOWN -> {
                    webViewManager.scrollBy(tabId, 0f, scrollStep)
                    return true
                }
                android.view.KeyEvent.KEYCODE_DPAD_LEFT -> {
                    webViewManager.scrollBy(tabId, -scrollStep, 0f)
                    return true
                }
                android.view.KeyEvent.KEYCODE_DPAD_RIGHT -> {
                    webViewManager.scrollBy(tabId, scrollStep, 0f)
                    return true
                }
                android.view.KeyEvent.KEYCODE_DPAD_CENTER,
                android.view.KeyEvent.KEYCODE_ENTER -> {
                    toggleNavigationMode()
                    return true
                }
            }
            return false
        }

        val speed = settings.value.pointerSpeed
        val stepPx = (speed.stepPx + dpadRepeatCount * 4.5f).coerceAtMost(speed.maxStepPx)
        val dxNorm = stepPx / viewportWidthPx.coerceAtLeast(1)
        val dyNorm = stepPx / viewportHeightPx.coerceAtLeast(1)

        var nextX = state.cursor.normX
        var nextY = state.cursor.normY

        when (keyCode) {
            android.view.KeyEvent.KEYCODE_DPAD_LEFT -> {
                nextX = (nextX - dxNorm).coerceIn(0.01f, 0.99f)
            }
            android.view.KeyEvent.KEYCODE_DPAD_RIGHT -> {
                nextX = (nextX + dxNorm).coerceIn(0.01f, 0.99f)
            }
            android.view.KeyEvent.KEYCODE_DPAD_UP -> {
                if (nextY <= 0.03f) {
                    val webView = webViewManager.getActiveWebView(tabId)
                    if (webView != null && webView.scrollY > 8) {
                        webViewManager.scrollBy(tabId, 0f, -stepPx * 3.5f)
                    } else {
                        exitWebPointerFocusToBar()
                    }
                    return true
                }
                nextY = (nextY - dyNorm).coerceIn(0.01f, 0.99f)
                if (nextY < 0.08f) {
                    webViewManager.scrollBy(tabId, 0f, -stepPx * 2.2f)
                }
            }
            android.view.KeyEvent.KEYCODE_DPAD_DOWN -> {
                nextY = (nextY + dyNorm).coerceIn(0.01f, 0.99f)
                if (nextY > 0.90f) {
                    webViewManager.scrollBy(tabId, 0f, stepPx * 2.5f)
                }
            }
            android.view.KeyEvent.KEYCODE_DPAD_CENTER,
            android.view.KeyEvent.KEYCODE_ENTER -> {
                clickAtCursor()
                return true
            }
            else -> return false
        }

        _uiState.update {
            it.copy(cursor = it.cursor.copy(normX = nextX, normY = nextY))
        }
        return true
    }

    fun clickAtCursor() {
        val state = _uiState.value
        val xPx = state.cursor.normX * viewportWidthPx
        val yPx = state.cursor.normY * viewportHeightPx
        webViewManager.dispatchTapAt(state.activeTab.id, xPx, yPx)
        _uiState.update {
            it.copy(cursor = it.cursor.copy(clickPulseId = System.currentTimeMillis()))
        }
    }

    fun dismissBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }

    private fun showBanner(message: String) {
        _uiState.update { it.copy(statusBanner = message) }
    }

    fun exitFullscreen() {
        customViewCallback?.onCustomViewHidden()
        customViewCallback = null
        _fullscreenView.value = null
    }

    fun onTrimMemory() {
        webViewManager.trimMemory(_uiState.value.activeTab.id)
    }

    override fun onPageStarted(tabId: String, url: String) {
        updateTab(tabId) {
            it.copy(
                url = url,
                isLoading = true,
                progress = 15,
                blockedOnPage = 0,
                errorMessage = null
            )
        }
    }

    override fun onPageFinished(
        tabId: String,
        url: String,
        title: String,
        canGoBack: Boolean,
        canGoForward: Boolean
    ) {
        val tab = _uiState.value.tabs.firstOrNull { it.id == tabId }
        updateTab(tabId) {
            it.copy(
                url = url,
                title = title,
                isLoading = false,
                progress = 100,
                canGoBack = canGoBack,
                canGoForward = canGoForward
            )
        }
        if (tab != null && !tab.isIncognito) {
            viewModelScope.launch(Dispatchers.IO) {
                repository.recordHistory(title, url)
            }
        }
    }

    override fun onProgressChanged(tabId: String, progress: Int) {
        updateTab(tabId) {
            it.copy(
                progress = progress,
                isLoading = progress in 1..99
            )
        }
    }

    override fun onTitleReceived(tabId: String, title: String) {
        updateTab(tabId) { it.copy(title = title) }
    }

    override fun onAdBlocked(tabId: String) {
        _uiState.update { state ->
            val updatedTabs = state.tabs.map { tab ->
                if (tab.id == tabId) tab.copy(blockedOnPage = tab.blockedOnPage + 1) else tab
            }
            state.copy(
                tabs = updatedTabs,
                totalAdsBlocked = state.totalAdsBlocked + 1
            )
        }
    }

    override fun onPageError(tabId: String, description: String) {
        updateTab(tabId) {
            it.copy(
                isLoading = false,
                progress = 0,
                errorMessage = description
            )
        }
    }

    override fun onEnterFullscreen(view: View, callback: WebChromeClient.CustomViewCallback) {
        customViewCallback = callback
        _fullscreenView.value = view
    }

    override fun onExitFullscreen() {
        customViewCallback = null
        _fullscreenView.value = null
    }

    private fun updateTab(tabId: String, transform: (BrowserTab) -> BrowserTab) {
        _uiState.update { state ->
            state.copy(tabs = state.tabs.map { if (it.id == tabId) transform(it) else it })
        }
    }

    override fun onCleared() {
        super.onCleared()
        webViewManager.destroyAll()
    }
}
