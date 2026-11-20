package com.example.engine

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.data.model.BrowserSettings
import com.example.data.model.CacheStrategy
import kotlin.math.roundToInt

interface WebTabCallbacks {
    fun onPageStarted(tabId: String, url: String)
    fun onPageFinished(tabId: String, url: String, title: String, canGoBack: Boolean, canGoForward: Boolean)
    fun onProgressChanged(tabId: String, progress: Int)
    fun onTitleReceived(tabId: String, title: String)
    fun onAdBlocked(tabId: String)
    fun onPageError(tabId: String, description: String)
    fun onEnterFullscreen(view: View, callback: WebChromeClient.CustomViewCallback)
    fun onExitFullscreen()
}

class WebViewHostManager(
    private val context: Context,
    private val callbacks: WebTabCallbacks
) {
    private val webViews = LinkedHashMap<String, WebView>()
    private var standbyWebView: WebView? = null
    private var currentSettings: BrowserSettings = BrowserSettings()
    private var lastAppliedForceDark: Boolean = false
    private var isWarmedUp: Boolean = false

    fun prewarmStandbyWebView() {
        if (isWarmedUp) return
        isWarmedUp = true
        runCatching {
            applyCookiePolicy(currentSettings)
            if (standbyWebView == null && webViews.isEmpty()) {
                standbyWebView = WebView(context).apply {
                    setBackgroundColor(Color.parseColor("#0A0E17"))
                    setLayerType(View.LAYER_TYPE_HARDWARE, null)
                    isFocusable = false
                    isFocusableInTouchMode = false
                    scrollBarStyle = View.SCROLLBARS_INSIDE_OVERLAY
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, true)
                    }
                    applySettingsToWebView(this, currentSettings, isIncognito = false)
                }
            }
        }
    }

    fun updateSettings(settings: BrowserSettings) {
        val forceDarkChanged = settings.forceDarkWeb != lastAppliedForceDark
        currentSettings = settings
        lastAppliedForceDark = settings.forceDarkWeb
        applyCookiePolicy(settings)
        webViews.values.forEach { webView ->
            applySettingsToWebView(webView, settings)
            if (forceDarkChanged) {
                if (settings.forceDarkWeb) {
                    webView.evaluateJavascript(AdBlocker.FORCE_DARK_JS, null)
                } else {
                    webView.evaluateJavascript(AdBlocker.REMOVE_FORCE_DARK_JS, null)
                }
            }
        }
    }

    fun getOrCreateWebView(tab: BrowserTab): WebView {
        val existing = webViews[tab.id]
        if (existing != null) {
            applySettingsToWebView(existing, currentSettings, tab.isIncognito)
            return existing
        }
        val reused = standbyWebView?.also { standbyWebView = null }
        val created = attachTabClients(
            webView = reused ?: createBareWebView(),
            tabId = tab.id,
            isIncognito = tab.isIncognito
        )
        webViews[tab.id] = created
        if (tab.savedState != null) {
            created.restoreState(tab.savedState)
        } else if (!tab.isHomePage) {
            created.loadUrl(tab.url)
        }
        return created
    }

    fun getActiveWebView(tabId: String): WebView? = webViews[tabId]

    fun loadUrl(tabId: String, url: String) {
        val webView = webViews[tabId] ?: return
        if (url != BrowserSettings.HOME_URL) {
            webView.loadUrl(url)
        }
    }

    fun suspendInactiveTabs(activeTabId: String, lowMemoryMode: Boolean): Map<String, Bundle> {
        if (!lowMemoryMode) return emptyMap()
        val savedStates = mutableMapOf<String, Bundle>()
        val iterator = webViews.entries.iterator()
        while (iterator.hasNext()) {
            val (tabId, webView) = iterator.next()
            if (tabId != activeTabId) {
                val bundle = Bundle()
                webView.saveState(bundle)
                savedStates[tabId] = bundle
                (webView.parent as? ViewGroup)?.removeView(webView)
                webView.stopLoading()
                webView.clearHistory()
                webView.removeAllViews()
                webView.destroy()
                iterator.remove()
            }
        }
        return savedStates
    }

    fun removeTab(tabId: String) {
        val webView = webViews.remove(tabId) ?: return
        (webView.parent as? ViewGroup)?.removeView(webView)
        webView.stopLoading()
        webView.removeAllViews()
        webView.destroy()
    }

    fun trimMemory(activeTabId: String?) {
        standbyWebView?.let {
            it.destroy()
            standbyWebView = null
        }
        webViews.entries.forEach { (id, webView) ->
            if (id != activeTabId) {
                webView.freeMemory()
            }
        }
        webViews[activeTabId]?.clearCache(false)
    }

    fun clearAllCaches() {
        webViews.values.forEach { it.clearCache(true) }
    }

    fun dispatchTapAt(tabId: String, xPx: Float, yPx: Float) {
        val webView = webViews[tabId] ?: return
        if (webView.width <= 0 || webView.height <= 0) return
        val clampedX = xPx.coerceIn(1f, (webView.width - 1).toFloat())
        val clampedY = yPx.coerceIn(1f, (webView.height - 1).toFloat())
        val downTime = SystemClock.uptimeMillis()
        val down = MotionEvent.obtain(downTime, downTime, MotionEvent.ACTION_DOWN, clampedX, clampedY, 0)
        val up = MotionEvent.obtain(downTime, downTime + 45L, MotionEvent.ACTION_UP, clampedX, clampedY, 0)
        webView.dispatchTouchEvent(down)
        webView.dispatchTouchEvent(up)
        down.recycle()
        up.recycle()
    }

    fun scrollBy(tabId: String, dxPx: Float, dyPx: Float) {
        val webView = webViews[tabId] ?: return
        webView.scrollBy(dxPx.roundToInt(), dyPx.roundToInt())
    }

    fun destroyAll() {
        standbyWebView?.destroy()
        standbyWebView = null
        webViews.values.forEach { webView ->
            (webView.parent as? ViewGroup)?.removeView(webView)
            webView.stopLoading()
            webView.removeAllViews()
            webView.destroy()
        }
        webViews.clear()
    }

    private fun createBareWebView(): WebView {
        return WebView(context).apply {
            setBackgroundColor(Color.parseColor("#0A0E17"))
            setLayerType(View.LAYER_TYPE_HARDWARE, null)
            isFocusable = false
            isFocusableInTouchMode = false
            scrollBarStyle = View.SCROLLBARS_INSIDE_OVERLAY
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, true)
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun attachTabClients(
        webView: WebView,
        tabId: String,
        isIncognito: Boolean
    ): WebView {
        return webView.apply {
            applySettingsToWebView(this, currentSettings, isIncognito)

            webViewClient = object : WebViewClient() {
                private var currentHost: String? = null

                override fun shouldInterceptRequest(
                    view: WebView?,
                    request: WebResourceRequest?
                ): WebResourceResponse? {
                    val reqUrl = request?.url?.toString() ?: return null
                    if (currentSettings.adBlockerEnabled && AdBlocker.shouldBlock(reqUrl, currentHost)) {
                        callbacks.onAdBlocked(tabId)
                        return AdBlocker.emptyResponse()
                    }
                    return super.shouldInterceptRequest(view, request)
                }

                override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                    val targetUrl = url ?: return
                    currentHost = AdBlocker.extractHost(targetUrl)
                    callbacks.onPageStarted(tabId, targetUrl)
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    val targetUrl = url ?: return
                    val title = view?.title.orEmpty().ifBlank { UrlResolver.formatDisplayHost(targetUrl) }
                    if (currentSettings.adBlockerEnabled && currentSettings.javascriptEnabled) {
                        view?.evaluateJavascript(AdBlocker.COSMETIC_AD_HIDE_JS, null)
                    }
                    if (currentSettings.forceDarkWeb && currentSettings.javascriptEnabled) {
                        view?.evaluateJavascript(AdBlocker.FORCE_DARK_JS, null)
                    }
                    callbacks.onPageFinished(
                        tabId = tabId,
                        url = targetUrl,
                        title = title,
                        canGoBack = view?.canGoBack() == true,
                        canGoForward = view?.canGoForward() == true
                    )
                }

                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: WebResourceError?
                ) {
                    if (request?.isForMainFrame == true) {
                        callbacks.onPageError(
                            tabId,
                            error?.description?.toString() ?: "Unable to load page"
                        )
                    }
                }
            }

            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    callbacks.onProgressChanged(tabId, newProgress)
                }

                override fun onReceivedTitle(view: WebView?, title: String?) {
                    if (!title.isNullOrBlank()) {
                        callbacks.onTitleReceived(tabId, title)
                    }
                }

                override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                    if (view != null && callback != null) {
                        callbacks.onEnterFullscreen(view, callback)
                    }
                }

                override fun onHideCustomView() {
                    callbacks.onExitFullscreen()
                }
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun applySettingsToWebView(
        webView: WebView,
        settings: BrowserSettings,
        isIncognito: Boolean = false
    ) {
        val ws = webView.settings
        ws.javaScriptEnabled = settings.javascriptEnabled
        ws.domStorageEnabled = !isIncognito
        ws.databaseEnabled = !isIncognito
        ws.useWideViewPort = true
        ws.loadWithOverviewMode = true
        ws.setSupportZoom(true)
        ws.builtInZoomControls = true
        ws.displayZoomControls = false
        ws.mediaPlaybackRequiresUserGesture = false
        ws.javaScriptCanOpenWindowsAutomatically = false
        ws.setSupportMultipleWindows(false)
        ws.offscreenPreRaster = !settings.lowMemoryMode
        ws.textZoom = settings.textZoomPercent.coerceIn(75, 200)
        ws.userAgentString = settings.userAgentMode.userAgent
        ws.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
        ws.cacheMode = when {
            isIncognito -> WebSettings.LOAD_NO_CACHE
            settings.cacheStrategy == CacheStrategy.SMART_CACHE -> WebSettings.LOAD_DEFAULT
            settings.cacheStrategy == CacheStrategy.CACHE_FIRST -> WebSettings.LOAD_CACHE_ELSE_NETWORK
            else -> WebSettings.LOAD_NO_CACHE
        }
        applyCookiePolicy(settings, webView)
    }

    private fun applyCookiePolicy(settings: BrowserSettings, webView: WebView? = null) {
        runCatching {
            val cm = CookieManager.getInstance()
            cm.setAcceptCookie(settings.cookiesEnabled)
            if (webView != null) {
                cm.setAcceptThirdPartyCookies(
                    webView,
                    settings.cookiesEnabled && settings.thirdPartyCookiesEnabled
                )
            } else {
                webViews.values.forEach { wv ->
                    cm.setAcceptThirdPartyCookies(
                        wv,
                        settings.cookiesEnabled && settings.thirdPartyCookiesEnabled
                    )
                }
            }
        }
    }
}
