package com.example.data.model

enum class AppLanguage(val label: String) {
    SYSTEM("Auto (Sistema)"),
    PORTUGUESE("Português (Brasil)"),
    ENGLISH("English"),
    SPANISH("Español")
}

enum class SearchEngine(val label: String, val searchTemplate: String) {
    DUCKDUCKGO("DuckDuckGo", "https://duckduckgo.com/?q=%s"),
    GOOGLE("Google", "https://www.google.com/search?q=%s"),
    BRAVE("Brave Search", "https://search.brave.com/search?q=%s"),
    BING("Bing", "https://www.bing.com/search?q=%s")
}

enum class TvNavigationMode(val label: String, val description: String) {
    VIRTUAL_CURSOR("Virtual Pointer", "D-pad moves an on-screen cursor; Center clicks links"),
    DPAD_SCROLL("D-Pad Smooth Scroll", "D-pad smoothly scrolls page; Center switches to pointer")
}

enum class PointerSpeed(val label: String, val stepPx: Float, val maxStepPx: Float) {
    SLOW("Slow", 14f, 34f),
    NORMAL("Normal", 22f, 54f),
    FAST("Fast", 34f, 76f)
}

enum class CacheStrategy(val label: String, val description: String) {
    SMART_CACHE("Smart Cache", "Standard HTTP caching for fast repeat loads"),
    CACHE_FIRST("Cache Priority", "Prefer cached assets when offline or slow"),
    NETWORK_ONLY("Always Fresh", "Bypass cache for live dashboards")
}

enum class UserAgentMode(val label: String, val userAgent: String) {
    TV_DESKTOP(
        "Desktop (1080p TV)",
        "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
    ),
    ANDROID_TV(
        "Android TV",
        "Mozilla/5.0 (Linux; Android 14; TV) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
    ),
    MOBILE(
        "Mobile",
        "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
    )
}

data class BrowserSettings(
    val appLanguage: AppLanguage = AppLanguage.SYSTEM,
    val homepageUrl: String = HOME_URL,
    val searchEngine: SearchEngine = SearchEngine.DUCKDUCKGO,
    val adBlockerEnabled: Boolean = true,
    val textZoomPercent: Int = 115,
    val javascriptEnabled: Boolean = true,
    val cookiesEnabled: Boolean = true,
    val thirdPartyCookiesEnabled: Boolean = false,
    val cacheStrategy: CacheStrategy = CacheStrategy.SMART_CACHE,
    val navigationMode: TvNavigationMode = TvNavigationMode.VIRTUAL_CURSOR,
    val pointerSpeed: PointerSpeed = PointerSpeed.NORMAL,
    val userAgentMode: UserAgentMode = UserAgentMode.TV_DESKTOP,
    val forceDarkWeb: Boolean = false,
    val lowMemoryMode: Boolean = true
) {
    companion object {
        const val HOME_URL = "about:home"
    }
}
