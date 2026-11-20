package com.example.engine

import android.webkit.WebResourceResponse
import java.io.ByteArrayInputStream
import java.util.Locale

object AdBlocker {

    private val blockedHosts: HashSet<String> = hashSetOf(
        "doubleclick.net",
        "googlesyndication.com",
        "googleadservices.com",
        "adservice.google.com",
        "pagead2.googlesyndication.com",
        "tpc.googlesyndication.com",
        "adnxs.com",
        "ads.yahoo.com",
        "advertising.com",
        "taboola.com",
        "outbrain.com",
        "criteo.com",
        "criteo.net",
        "pubmatic.com",
        "rubiconproject.com",
        "openx.net",
        "casalemedia.com",
        "smartadserver.com",
        "amazon-adsystem.com",
        "media.net",
        "quantserve.com",
        "scorecardresearch.com",
        "zedo.com",
        "bidswitch.net",
        "adform.net",
        "adcolony.com",
        "applovin.com",
        "chartboost.com",
        "inmobi.com",
        "vungle.com",
        "unityads.unity3d.com",
        "moatads.com",
        "adsafeprotected.com",
        "doubleverify.com",
        "hotjar.com",
        "mixpanel.com",
        "segment.io",
        "amplitude.com",
        "omtrdc.net",
        "2mdn.net",
        "serving-sys.com",
        "popads.net",
        "popcash.net",
        "propellerads.com",
        "revcontent.com",
        "mgid.com",
        "sharethrough.com",
        "triplelift.com",
        "spotxchange.com",
        "teads.tv",
        "an.facebook.com",
        "pixel.facebook.com",
        "ads.twitter.com",
        "analytics.twitter.com",
        "ads-api.tiktok.com",
        "analytics.tiktok.com"
    )

    private val blockedPathPatterns = arrayOf(
        "/pagead/",
        "/adserver",
        "/adsystem",
        "/doubleclick",
        "/googlesyndication",
        "/bannerad",
        "/popunder",
        "ad_banner",
        "ads.js",
        "adsbygoogle.js",
        "prebid.js",
        "gpt.js"
    )

    fun shouldBlock(url: String?, pageHost: String? = null): Boolean {
        if (url.isNullOrBlank()) return false
        if (!url.startsWith("http://", ignoreCase = true) && !url.startsWith("https://", ignoreCase = true)) {
            return false
        }

        val host = extractHost(url) ?: return false
        if (pageHost != null && host.equals(pageHost, ignoreCase = true)) {
            return matchesBlockedPath(url)
        }

        if (isHostBlocked(host)) return true
        return matchesBlockedPath(url)
    }

    private fun matchesBlockedPath(url: String): Boolean {
        for (i in blockedPathPatterns.indices) {
            if (url.contains(blockedPathPatterns[i], ignoreCase = true)) {
                return true
            }
        }
        return false
    }

    internal fun isHostBlocked(host: String): Boolean {
        var current = host.lowercase(Locale.US)
        while (current.isNotEmpty()) {
            if (blockedHosts.contains(current)) return true
            val dotIndex = current.indexOf('.')
            if (dotIndex < 0) break
            current = current.substring(dotIndex + 1)
        }
        return false
    }

    internal fun extractHost(url: String): String? {
        val schemeIdx = url.indexOf("://")
        if (schemeIdx < 0) return null
        val start = schemeIdx + 3
        var end = url.length
        for (i in start until url.length) {
            val c = url[i]
            if (c == '/' || c == ':' || c == '?' || c == '#') {
                end = i
                break
            }
        }
        if (end <= start) return null
        val rawHost = url.substring(start, end).lowercase(Locale.US)
        return if (rawHost.startsWith("www.")) rawHost.substring(4) else rawHost
    }

    fun emptyResponse(): WebResourceResponse {
        return WebResourceResponse(
            "text/plain",
            "utf-8",
            ByteArrayInputStream(ByteArray(0))
        )
    }

    const val COSMETIC_AD_HIDE_JS = """
        (function() {
            if (window.__beamTvAdHide) return;
            window.__beamTvAdHide = true;
            var style = document.createElement('style');
            style.id = 'beamtv-adblock-style';
            style.textContent = 'ins.adsbygoogle, [id^="google_ads_"], [id^="div-gpt-ad"], .ad-container, .ad-banner, .adsbygoogle, iframe[src*="doubleclick"], iframe[src*="googlesyndication"], [aria-label="advertisement"] { display: none !important; visibility: hidden !important; height: 0 !important; }';
            (document.head || document.documentElement).appendChild(style);
        })();
    """

    const val FORCE_DARK_JS = """
        (function() {
            var existing = document.getElementById('beamtv-dark-style');
            if (!existing) {
                var s = document.createElement('style');
                s.id = 'beamtv-dark-style';
                s.textContent = 'html { filter: invert(0.92) hue-rotate(180deg) !important; background: #0A0E17 !important; } img, video, picture, canvas, svg, [style*="background-image"] { filter: invert(1) hue-rotate(180deg) !important; }';
                (document.head || document.documentElement).appendChild(s);
            }
        })();
    """

    const val REMOVE_FORCE_DARK_JS = """
        (function() {
            var existing = document.getElementById('beamtv-dark-style');
            if (existing) existing.remove();
        })();
    """
}
