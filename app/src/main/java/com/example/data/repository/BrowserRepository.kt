package com.example.data.repository

import android.content.Context
import android.webkit.CookieManager
import android.webkit.WebStorage
import com.example.data.local.BrowserDao
import com.example.data.local.BrowserDatabase
import com.example.data.local.SettingsDataStore
import com.example.data.model.BookmarkEntity
import com.example.data.model.BrowserSettings
import com.example.data.model.HistoryEntity
import kotlinx.coroutines.flow.Flow

class BrowserRepository(
    private val dao: BrowserDao,
    private val settingsStore: SettingsDataStore
) {
    val bookmarks: Flow<List<BookmarkEntity>> = dao.observeBookmarks()
    val history: Flow<List<HistoryEntity>> = dao.observeHistory()
    val settings: Flow<BrowserSettings> = settingsStore.settingsFlow

    fun observeIsBookmarked(url: String): Flow<Boolean> = dao.observeIsBookmarked(url)

    suspend fun ensureStarterBookmarksSeeded() {
        if (dao.getBookmarkCount() == 0) {
            dao.insertBookmarksIfMissing(DEFAULT_STARTER_BOOKMARKS)
        }
    }

    suspend fun toggleBookmark(title: String, url: String, isCurrentlyBookmarked: Boolean) {
        if (url.isBlank() || url == BrowserSettings.HOME_URL) return
        if (isCurrentlyBookmarked) {
            dao.deleteBookmarkByUrl(url)
        } else {
            val cleanTitle = title.ifBlank { url.removePrefix("https://").removePrefix("http://").substringBefore("/") }
            dao.upsertBookmark(
                BookmarkEntity(
                    title = cleanTitle,
                    url = url,
                    accentHex = pickAccentForUrl(url),
                    isPinnedSpeedDial = true
                )
            )
        }
    }

    suspend fun addBookmark(title: String, url: String, pinToSpeedDial: Boolean = true) {
        if (url.isBlank() || url == BrowserSettings.HOME_URL) return
        dao.upsertBookmark(
            BookmarkEntity(
                title = title.ifBlank { url },
                url = url,
                accentHex = pickAccentForUrl(url),
                isPinnedSpeedDial = pinToSpeedDial
            )
        )
    }

    suspend fun deleteBookmark(id: Long) = dao.deleteBookmarkById(id)

    suspend fun recordHistory(title: String, url: String) {
        if (url.isBlank() || url == BrowserSettings.HOME_URL || url.startsWith("about:")) return
        dao.deleteHistoryByUrl(url)
        dao.insertHistory(
            HistoryEntity(
                title = title.ifBlank { url },
                url = url,
                visitedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteHistoryItem(id: Long) = dao.deleteHistoryById(id)

    suspend fun clearHistory() = dao.clearHistory()

    suspend fun updateSettings(transform: (BrowserSettings) -> BrowserSettings) {
        settingsStore.updateSettings(transform)
    }

    fun clearCookies() {
        runCatching {
            val cm = CookieManager.getInstance()
            cm.removeAllCookies(null)
            cm.flush()
        }
    }

    fun clearWebStorage() {
        runCatching {
            WebStorage.getInstance().deleteAllData()
        }
    }

    private fun pickAccentForUrl(url: String): Long {
        val palette = listOf(0xFF38BDF8, 0xFF34D399, 0xFFA78BFA, 0xFFFBBF24, 0xFFFB7185, 0xFF60A5FA)
        val idx = (url.hashCode() and 0x7FFFFFFF) % palette.size
        return palette[idx]
    }

    companion object {
        fun create(context: Context): BrowserRepository {
            val db = BrowserDatabase.getInstance(context)
            val store = SettingsDataStore(context)
            return BrowserRepository(db.browserDao(), store)
        }

        private val DEFAULT_STARTER_BOOKMARKS = listOf(
            BookmarkEntity(
                title = "DuckDuckGo",
                url = "https://duckduckgo.com",
                accentHex = 0xFFFB923C,
                isPinnedSpeedDial = true,
                createdAt = 1L
            ),
            BookmarkEntity(
                title = "Wikipedia",
                url = "https://www.wikipedia.org",
                accentHex = 0xFF38BDF8,
                isPinnedSpeedDial = true,
                createdAt = 2L
            ),
            BookmarkEntity(
                title = "YouTube",
                url = "https://www.youtube.com",
                accentHex = 0xFFFB7185,
                isPinnedSpeedDial = true,
                createdAt = 3L
            ),
            BookmarkEntity(
                title = "Internet Archive",
                url = "https://archive.org",
                accentHex = 0xFFA78BFA,
                isPinnedSpeedDial = true,
                createdAt = 4L
            ),
            BookmarkEntity(
                title = "NASA",
                url = "https://www.nasa.gov",
                accentHex = 0xFF60A5FA,
                isPinnedSpeedDial = true,
                createdAt = 5L
            ),
            BookmarkEntity(
                title = "NPR Text",
                url = "https://text.npr.org",
                accentHex = 0xFF34D399,
                isPinnedSpeedDial = true,
                createdAt = 6L
            )
        )
    }
}
