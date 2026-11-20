package com.example.engine

import com.example.data.model.BrowserSettings
import com.example.data.model.SearchEngine
import java.net.URLEncoder
import java.util.Locale

object UrlResolver {

    private val ipv4Regex = Regex("^(\\d{1,3}\\.){3}\\d{1,3}(:\\d+)?(/.*)?$")
    private val hostLikeRegex = Regex("^[a-zA-Z0-9-]+(\\.[a-zA-Z0-9-]+)+(:\\d+)?(/.*)?$")

    fun resolveInput(rawInput: String, searchEngine: SearchEngine): String {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty() || trimmed.equals(BrowserSettings.HOME_URL, ignoreCase = true)) {
            return BrowserSettings.HOME_URL
        }
        val lower = trimmed.lowercase(Locale.US)
        if (lower.startsWith("http://") || lower.startsWith("https://") || lower.startsWith("about:")) {
            return trimmed
        }
        if (lower.startsWith("localhost") || ipv4Regex.matches(trimmed)) {
            return "http://$trimmed"
        }
        if (!trimmed.contains(' ') && hostLikeRegex.matches(trimmed)) {
            return "https://$trimmed"
        }
        val encoded = runCatching { URLEncoder.encode(trimmed, "UTF-8") }.getOrDefault(trimmed.replace(" ", "+"))
        return searchEngine.searchTemplate.replace("%s", encoded)
    }

    fun formatDisplayHost(url: String): String {
        if (url.isBlank() || url == BrowserSettings.HOME_URL) return "Start Page"
        return url.removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")
            .substringBefore('/')
            .ifBlank { url }
    }

    fun isSecure(url: String): Boolean {
        return url.startsWith("https://", ignoreCase = true) || url == BrowserSettings.HOME_URL
    }
}
