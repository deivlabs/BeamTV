package com.example

import com.example.data.model.AppLanguage
import com.example.data.model.BrowserSettings
import com.example.data.model.SearchEngine
import com.example.engine.AdBlocker
import com.example.engine.UrlResolver
import com.example.ui.i18n.resolveStrings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BrowserEngineTest {

    @Test
    fun `adBlocker blocks known ad networks and subdomains`() {
        assertTrue(AdBlocker.shouldBlock("https://pagead2.googlesyndication.com/pagead/js/adsbygoogle.js", "wikipedia.org"))
        assertTrue(AdBlocker.shouldBlock("https://cdn.doubleclick.net/pixel.gif", "npr.org"))
        assertTrue(AdBlocker.shouldBlock("https://widgets.outbrain.com/outbrain.js", "example.com"))
        assertTrue(AdBlocker.shouldBlock("HTTPS://ADS.YAHOO.COM/pixel", "example.com"))
    }

    @Test
    fun `adBlocker allows legitimate page content and same-origin assets`() {
        assertFalse(AdBlocker.shouldBlock("https://en.wikipedia.org/wiki/Main_Page", "en.wikipedia.org"))
        assertFalse(AdBlocker.shouldBlock("https://upload.wikimedia.org/wikipedia/commons/thumb.png", "en.wikipedia.org"))
        assertFalse(AdBlocker.shouldBlock("about:home", null))
    }

    @Test
    fun `urlResolver handles domains, LAN IPs, home url, and search queries`() {
        assertEquals(BrowserSettings.HOME_URL, UrlResolver.resolveInput("", SearchEngine.DUCKDUCKGO))
        assertEquals("https://wikipedia.org", UrlResolver.resolveInput("wikipedia.org", SearchEngine.DUCKDUCKGO))
        assertEquals("http://192.168.1.1", UrlResolver.resolveInput("192.168.1.1", SearchEngine.DUCKDUCKGO))
        assertEquals(
            "https://duckduckgo.com/?q=nasa+live+stream",
            UrlResolver.resolveInput("nasa live stream", SearchEngine.DUCKDUCKGO)
        )
        assertEquals(
            "https://www.google.com/search?q=android+tv",
            UrlResolver.resolveInput("android tv", SearchEngine.GOOGLE)
        )
    }

    @Test
    fun `urlResolver formats display host and detects https security`() {
        assertEquals("en.wikipedia.org", UrlResolver.formatDisplayHost("https://www.en.wikipedia.org/wiki/TV"))
        assertEquals("Start Page", UrlResolver.formatDisplayHost(BrowserSettings.HOME_URL))
        assertTrue(UrlResolver.isSecure("https://duckduckgo.com"))
        assertFalse(UrlResolver.isSecure("http://192.168.1.1"))
    }

    @Test
    fun `language resolver returns localized strings for pt, es, and en`() {
        assertEquals("Página Inicial", resolveStrings(AppLanguage.PORTUGUESE).startPageName)
        assertEquals("Inicio", resolveStrings(AppLanguage.SPANISH).startPageName)
        assertEquals("Start Page", resolveStrings(AppLanguage.ENGLISH).startPageName)
    }
}
