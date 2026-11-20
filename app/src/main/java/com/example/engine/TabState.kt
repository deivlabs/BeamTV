package com.example.engine

import android.os.Bundle
import com.example.data.model.BrowserSettings
import java.util.UUID

data class BrowserTab(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "Start Page",
    val url: String = BrowserSettings.HOME_URL,
    val isLoading: Boolean = false,
    val progress: Int = 0,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val isIncognito: Boolean = false,
    val blockedOnPage: Int = 0,
    val isSuspended: Boolean = false,
    val savedState: Bundle? = null,
    val errorMessage: String? = null
) {
    val isHomePage: Boolean
        get() = url.isBlank() || url == BrowserSettings.HOME_URL
}
