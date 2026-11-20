package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.BrowserSettings
import com.example.data.model.CacheStrategy
import com.example.data.model.PointerSpeed
import com.example.data.model.SearchEngine
import com.example.data.model.TvNavigationMode
import com.example.data.model.UserAgentMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.browserSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "beamtv_settings"
)

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val HOMEPAGE_URL = stringPreferencesKey("homepage_url")
        val SEARCH_ENGINE = stringPreferencesKey("search_engine")
        val AD_BLOCKER_ENABLED = booleanPreferencesKey("ad_blocker_enabled")
        val TEXT_ZOOM_PERCENT = intPreferencesKey("text_zoom_percent")
        val JAVASCRIPT_ENABLED = booleanPreferencesKey("javascript_enabled")
        val COOKIES_ENABLED = booleanPreferencesKey("cookies_enabled")
        val THIRD_PARTY_COOKIES_ENABLED = booleanPreferencesKey("third_party_cookies_enabled")
        val CACHE_STRATEGY = stringPreferencesKey("cache_strategy")
        val NAVIGATION_MODE = stringPreferencesKey("navigation_mode")
        val POINTER_SPEED = stringPreferencesKey("pointer_speed")
        val USER_AGENT_MODE = stringPreferencesKey("user_agent_mode")
        val FORCE_DARK_WEB = booleanPreferencesKey("force_dark_web")
        val LOW_MEMORY_MODE = booleanPreferencesKey("low_memory_mode")
    }

    val settingsFlow: Flow<BrowserSettings> = context.browserSettingsDataStore.data.map { prefs ->
        prefs.toBrowserSettings()
    }

    suspend fun updateSettings(transform: (BrowserSettings) -> BrowserSettings) {
        context.browserSettingsDataStore.edit { prefs ->
            val current = prefs.toBrowserSettings()
            val updated = transform(current)
            prefs[Keys.APP_LANGUAGE] = updated.appLanguage.name
            prefs[Keys.HOMEPAGE_URL] = updated.homepageUrl.ifBlank { BrowserSettings.HOME_URL }
            prefs[Keys.SEARCH_ENGINE] = updated.searchEngine.name
            prefs[Keys.AD_BLOCKER_ENABLED] = updated.adBlockerEnabled
            prefs[Keys.TEXT_ZOOM_PERCENT] = updated.textZoomPercent.coerceIn(75, 200)
            prefs[Keys.JAVASCRIPT_ENABLED] = updated.javascriptEnabled
            prefs[Keys.COOKIES_ENABLED] = updated.cookiesEnabled
            prefs[Keys.THIRD_PARTY_COOKIES_ENABLED] = updated.thirdPartyCookiesEnabled
            prefs[Keys.CACHE_STRATEGY] = updated.cacheStrategy.name
            prefs[Keys.NAVIGATION_MODE] = updated.navigationMode.name
            prefs[Keys.POINTER_SPEED] = updated.pointerSpeed.name
            prefs[Keys.USER_AGENT_MODE] = updated.userAgentMode.name
            prefs[Keys.FORCE_DARK_WEB] = updated.forceDarkWeb
            prefs[Keys.LOW_MEMORY_MODE] = updated.lowMemoryMode
        }
    }

    private fun Preferences.toBrowserSettings(): BrowserSettings {
        return BrowserSettings(
            appLanguage = this[Keys.APP_LANGUAGE].toEnumOrDefault(AppLanguage.SYSTEM),
            homepageUrl = this[Keys.HOMEPAGE_URL] ?: BrowserSettings.HOME_URL,
            searchEngine = this[Keys.SEARCH_ENGINE].toEnumOrDefault(SearchEngine.DUCKDUCKGO),
            adBlockerEnabled = this[Keys.AD_BLOCKER_ENABLED] ?: true,
            textZoomPercent = (this[Keys.TEXT_ZOOM_PERCENT] ?: 115).coerceIn(75, 200),
            javascriptEnabled = this[Keys.JAVASCRIPT_ENABLED] ?: true,
            cookiesEnabled = this[Keys.COOKIES_ENABLED] ?: true,
            thirdPartyCookiesEnabled = this[Keys.THIRD_PARTY_COOKIES_ENABLED] ?: false,
            cacheStrategy = this[Keys.CACHE_STRATEGY].toEnumOrDefault(CacheStrategy.SMART_CACHE),
            navigationMode = this[Keys.NAVIGATION_MODE].toEnumOrDefault(TvNavigationMode.VIRTUAL_CURSOR),
            pointerSpeed = this[Keys.POINTER_SPEED].toEnumOrDefault(PointerSpeed.NORMAL),
            userAgentMode = this[Keys.USER_AGENT_MODE].toEnumOrDefault(UserAgentMode.TV_DESKTOP),
            forceDarkWeb = this[Keys.FORCE_DARK_WEB] ?: false,
            lowMemoryMode = this[Keys.LOW_MEMORY_MODE] ?: true
        )
    }

    private inline fun <reified T : Enum<T>> String?.toEnumOrDefault(default: T): T {
        if (this == null) return default
        return runCatching { enumValueOf<T>(this) }.getOrDefault(default)
    }
}
