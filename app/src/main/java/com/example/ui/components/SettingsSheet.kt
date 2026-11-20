package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.BrowserSettings
import com.example.data.model.CacheStrategy
import com.example.data.model.PointerSpeed
import com.example.data.model.SearchEngine
import com.example.data.model.TvNavigationMode
import com.example.data.model.UserAgentMode
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.SuccessEmerald

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsSheet(
    settings: BrowserSettings,
    totalAdsBlocked: Int,
    onUpdateSettings: ((BrowserSettings) -> BrowserSettings) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onAdjustTextZoom: (Int) -> Unit,
    onSelectSearchEngine: (SearchEngine) -> Unit,
    onSelectPointerSpeed: (PointerSpeed) -> Unit,
    onSelectCacheStrategy: (CacheStrategy) -> Unit,
    onSelectUserAgent: (UserAgentMode) -> Unit,
    onUpdateHomepage: (String) -> Unit,
    onClearCookies: () -> Unit,
    onClearCache: () -> Unit,
    onClearHistory: () -> Unit,
    onClearAllSiteData: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onDismiss)
    val strings = LocalAppStrings.current

    var homepageDraft by remember(settings.homepageUrl) { mutableStateOf(settings.homepageUrl) }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(MidnightBg.copy(alpha = 0.86f))
            .padding(20.dp)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .widthIn(max = 860.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text(
                            text = strings.settingsTitle,
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = strings.settingsShieldSubtitle(totalAdsBlocked),
                            style = MaterialTheme.typography.bodyMedium,
                            color = SuccessEmerald
                        )
                    }
                    TvFocusableSurface(
                        onClick = onDismiss,
                        minWidth = 48.dp,
                        minHeight = 48.dp,
                        modifier = Modifier.testTag("settings_close_button")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(12.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Close settings")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    // Section: Language / Idioma
                    item {
                        SettingsSectionCard(title = strings.sectionLanguage) {
                            Text(
                                text = strings.languageDescription,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AppLanguage.entries.forEach { language ->
                                    SelectionChipButton(
                                        label = language.label,
                                        selected = settings.appLanguage == language,
                                        testTag = "language_${language.name}",
                                        onClick = { onSelectLanguage(language) }
                                    )
                                }
                            }
                        }
                    }

                    // Section: Privacy & Ad Blocking
                    item {
                        SettingsSectionCard(title = strings.sectionPrivacy) {
                            SettingsToggleRow(
                                title = strings.settingAdBlockTitle,
                                subtitle = strings.settingAdBlockSub,
                                checked = settings.adBlockerEnabled,
                                testTag = "setting_adblock_toggle",
                                onToggle = {
                                    onUpdateSettings { it.copy(adBlockerEnabled = !it.adBlockerEnabled) }
                                }
                            )
                            SettingsToggleRow(
                                title = strings.settingCookiesTitle,
                                subtitle = strings.settingCookiesSub,
                                checked = settings.cookiesEnabled,
                                testTag = "setting_cookies_toggle",
                                onToggle = {
                                    onUpdateSettings { it.copy(cookiesEnabled = !it.cookiesEnabled) }
                                }
                            )
                            SettingsToggleRow(
                                title = strings.setting3pCookiesTitle,
                                subtitle = strings.setting3pCookiesSub,
                                checked = settings.thirdPartyCookiesEnabled,
                                testTag = "setting_3p_cookies_toggle",
                                onToggle = {
                                    onUpdateSettings {
                                        it.copy(thirdPartyCookiesEnabled = !it.thirdPartyCookiesEnabled)
                                    }
                                }
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ActionChipButton(strings.clearCookiesBtn, "clear_cookies_button", onClearCookies)
                                ActionChipButton(strings.clearCacheBtn, "clear_cache_button", onClearCache)
                                ActionChipButton(strings.clearHistoryBtn, "clear_history_settings_button", onClearHistory)
                                ActionChipButton(
                                    label = strings.nukeSiteDataBtn,
                                    testTag = "nuke_all_data_button",
                                    isDanger = true,
                                    onClick = onClearAllSiteData
                                )
                            }
                        }
                    }

                    // Section: Remote Control & Navigation
                    item {
                        SettingsSectionCard(title = strings.sectionRemote) {
                            Text(strings.dpadModeLabel, style = MaterialTheme.typography.titleMedium)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                TvNavigationMode.entries.forEach { mode ->
                                    SelectionChipButton(
                                        label = strings.navModeLabel(mode),
                                        selected = settings.navigationMode == mode,
                                        testTag = "nav_mode_${mode.name}",
                                        onClick = {
                                            onUpdateSettings { it.copy(navigationMode = mode) }
                                        }
                                    )
                                }
                            }
                            Text(
                                text = strings.navModeDesc(settings.navigationMode),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(6.dp))
                            Text(strings.pointerSpeedLabel, style = MaterialTheme.typography.titleMedium)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PointerSpeed.entries.forEach { speed ->
                                    SelectionChipButton(
                                        label = strings.pointerSpeedName(speed),
                                        selected = settings.pointerSpeed == speed,
                                        testTag = "pointer_speed_${speed.name}",
                                        onClick = { onSelectPointerSpeed(speed) }
                                    )
                                }
                            }
                        }
                    }

                    // Section: Display & Compatibility
                    item {
                        SettingsSectionCard(title = strings.sectionDisplay) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(strings.textSizeLabel, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        strings.textSizeSub(settings.textZoomPercent),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    TvFocusableSurface(
                                        onClick = { onAdjustTextZoom(-10) },
                                        minWidth = 48.dp,
                                        minHeight = 48.dp,
                                        modifier = Modifier.testTag("zoom_out_button")
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(12.dp)) {
                                            Icon(Icons.Default.Remove, contentDescription = "Decrease text size")
                                        }
                                    }
                                    Text(
                                        text = "${settings.textZoomPercent}%",
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    )
                                    TvFocusableSurface(
                                        onClick = { onAdjustTextZoom(10) },
                                        minWidth = 48.dp,
                                        minHeight = 48.dp,
                                        modifier = Modifier.testTag("zoom_in_button")
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(12.dp)) {
                                            Icon(Icons.Default.Add, contentDescription = "Increase text size")
                                        }
                                    }
                                }
                            }

                            SettingsToggleRow(
                                title = strings.forceDarkTitle,
                                subtitle = strings.forceDarkSub,
                                checked = settings.forceDarkWeb,
                                testTag = "setting_force_dark_toggle",
                                onToggle = {
                                    onUpdateSettings { it.copy(forceDarkWeb = !it.forceDarkWeb) }
                                }
                            )

                            SettingsToggleRow(
                                title = strings.javascriptTitle,
                                subtitle = strings.javascriptSub,
                                checked = settings.javascriptEnabled,
                                testTag = "setting_js_toggle",
                                onToggle = {
                                    onUpdateSettings { it.copy(javascriptEnabled = !it.javascriptEnabled) }
                                }
                            )

                            Text(strings.userAgentLabel, style = MaterialTheme.typography.titleMedium)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                UserAgentMode.entries.forEach { ua ->
                                    SelectionChipButton(
                                        label = strings.userAgentName(ua),
                                        selected = settings.userAgentMode == ua,
                                        testTag = "ua_${ua.name}",
                                        onClick = { onSelectUserAgent(ua) }
                                    )
                                }
                            }
                        }
                    }

                    // Section: Performance, Search & Homepage
                    item {
                        SettingsSectionCard(title = strings.sectionPerformance) {
                            SettingsToggleRow(
                                title = strings.lowRamTitle,
                                subtitle = strings.lowRamSub,
                                checked = settings.lowMemoryMode,
                                testTag = "setting_low_ram_toggle",
                                onToggle = {
                                    onUpdateSettings { it.copy(lowMemoryMode = !it.lowMemoryMode) }
                                }
                            )

                            Text(strings.cacheStrategyLabel, style = MaterialTheme.typography.titleMedium)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CacheStrategy.entries.forEach { strategy ->
                                    SelectionChipButton(
                                        label = strings.cacheStrategyName(strategy),
                                        selected = settings.cacheStrategy == strategy,
                                        testTag = "cache_${strategy.name}",
                                        onClick = { onSelectCacheStrategy(strategy) }
                                    )
                                }
                            }

                            Text(strings.searchEngineTitle, style = MaterialTheme.typography.titleMedium)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                SearchEngine.entries.forEach { engine ->
                                    SelectionChipButton(
                                        label = engine.label,
                                        selected = settings.searchEngine == engine,
                                        testTag = "search_engine_${engine.name}",
                                        onClick = { onSelectSearchEngine(engine) }
                                    )
                                }
                            }

                            Text(strings.homepageTitle, style = MaterialTheme.typography.titleMedium)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedTextField(
                                    value = homepageDraft,
                                    onValueChange = { homepageDraft = it },
                                    singleLine = true,
                                    label = { Text(strings.homepageInputLabel) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("homepage_input")
                                )
                                TvFocusableSurface(
                                    onClick = { onUpdateHomepage(homepageDraft) },
                                    selected = true,
                                    modifier = Modifier.testTag("save_homepage_button")
                                ) {
                                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                                        Text(strings.saveBtn, style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                                TvFocusableSurface(
                                    onClick = {
                                        homepageDraft = BrowserSettings.HOME_URL
                                        onUpdateHomepage(BrowserSettings.HOME_URL)
                                    },
                                    modifier = Modifier.testTag("reset_homepage_button")
                                ) {
                                    Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp)) {
                                        Text(strings.startPageName, style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(18.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            content()
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onToggle: () -> Unit
) {
    TvFocusableSurface(
        onClick = onToggle,
        shape = RoundedCornerShape(14.dp),
        defaultContainerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Switch(
                checked = checked,
                onCheckedChange = null
            )
        }
    }
}

@Composable
private fun SelectionChipButton(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    TvFocusableSurface(
        onClick = onClick,
        selected = selected,
        shape = RoundedCornerShape(12.dp),
        minHeight = 48.dp,
        modifier = Modifier.testTag(testTag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ActionChipButton(
    label: String,
    testTag: String,
    onClick: () -> Unit,
    isDanger: Boolean = false
) {
    TvFocusableSurface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        defaultContainerColor = if (isDanger) {
            MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        minHeight = 48.dp,
        modifier = Modifier.testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            if (isDanger) {
                Icon(
                    Icons.Default.DeleteForever,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (isDanger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
