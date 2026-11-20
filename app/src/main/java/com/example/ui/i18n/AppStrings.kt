package com.example.ui.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.model.AppLanguage
import com.example.data.model.CacheStrategy
import com.example.data.model.PointerSpeed
import com.example.data.model.TvNavigationMode
import com.example.data.model.UserAgentMode
import java.util.Locale

data class AppStrings(
    val startPageName: String,
    val incognitoBadge: String,
    val searchHint: String,
    val controlsPill: String,
    val startPagePrivateTitle: String,
    val startPagePrivateSubtitle: String,
    val searchEngineLabel: String,
    val blockedCountSuffix: String,
    val shieldOff: String,
    val ecoRamBadge: String,
    val searchBarPlaceholder: (String) -> String,
    val quickIncognito: String,
    val quickLibrary: String,
    val quickSettings: String,
    val quickRemoteGuide: String,
    val speedDialTitle: String,
    val pinnedSitesCount: (Int) -> String,
    val addSite: String,
    val jumpBackIn: String,
    // Keyboard
    val typeUrlHint: String,
    val goButton: String,
    val searchButton: String,
    val spaceKey: String,
    // Library
    val bookmarksTab: (Int) -> String,
    val historyTab: (Int) -> String,
    val pinCurrentOrCustom: String,
    val addNewBookmark: String,
    val titleField: String,
    val urlField: String,
    val saveToSpeedDial: String,
    val clearAllHistory: String,
    val emptyBookmarksTitle: String,
    val emptyBookmarksSubtitle: String,
    val emptyHistoryTitle: String,
    val emptyHistorySubtitle: String,
    // Tabs
    val openTabsTitle: (Int) -> String,
    val ecoRamSubtitle: String,
    val standardRamSubtitle: String,
    val newTabButton: String,
    val newIncognitoButton: String,
    val activeTag: String,
    val ecoSleepTag: String,
    // Error
    val pageLoadErrorTitle: String,
    val retryButton: String,
    // Remote Guide
    val remoteGuideTitle: String,
    val gotItButton: String,
    val shortcutArrowsKey: String,
    val shortcutArrowsDesc: String,
    val shortcutOkKey: String,
    val shortcutOkDesc: String,
    val shortcutTopKey: String,
    val shortcutTopDesc: String,
    val shortcutBookmarkKey: String,
    val shortcutBookmarkDesc: String,
    val shortcutBackKey: String,
    val shortcutBackDesc: String,
    // Settings
    val settingsTitle: String,
    val settingsShieldSubtitle: (Int) -> String,
    val sectionLanguage: String,
    val languageDescription: String,
    val sectionPrivacy: String,
    val settingAdBlockTitle: String,
    val settingAdBlockSub: String,
    val settingCookiesTitle: String,
    val settingCookiesSub: String,
    val setting3pCookiesTitle: String,
    val setting3pCookiesSub: String,
    val clearCookiesBtn: String,
    val clearCacheBtn: String,
    val clearHistoryBtn: String,
    val nukeSiteDataBtn: String,
    val sectionRemote: String,
    val dpadModeLabel: String,
    val pointerSpeedLabel: String,
    val sectionDisplay: String,
    val textSizeLabel: String,
    val textSizeSub: (Int) -> String,
    val forceDarkTitle: String,
    val forceDarkSub: String,
    val javascriptTitle: String,
    val javascriptSub: String,
    val userAgentLabel: String,
    val sectionPerformance: String,
    val lowRamTitle: String,
    val lowRamSub: String,
    val cacheStrategyLabel: String,
    val searchEngineTitle: String,
    val homepageTitle: String,
    val homepageInputLabel: String,
    val saveBtn: String,
    // Banners
    val bannerIncognitoOpened: String,
    val bannerBookmarkRemoved: String,
    val bannerBookmarkAdded: String,
    val bannerBookmarkSaved: (String) -> String,
    val bannerHistoryCleared: String,
    val bannerCookiesCleared: String,
    val bannerCacheCleared: String,
    val bannerAllDataCleared: String,
    val bannerRemoteMode: (String) -> String,
    val bannerAdBlockOn: String,
    val bannerAdBlockOff: String,
    val bannerHomepageUpdated: String,
    val bannerLanguageUpdated: (String) -> String,
    // Enum labels
    val navModeLabel: (TvNavigationMode) -> String,
    val navModeDesc: (TvNavigationMode) -> String,
    val pointerSpeedName: (PointerSpeed) -> String,
    val cacheStrategyName: (CacheStrategy) -> String,
    val userAgentName: (UserAgentMode) -> String
)

val LocalAppStrings = staticCompositionLocalOf { EnglishStrings }

fun resolveStrings(language: AppLanguage): AppStrings {
    val resolved = when (language) {
        AppLanguage.SYSTEM -> {
            val code = Locale.getDefault().language.lowercase(Locale.ROOT)
            when {
                code.startsWith("pt") -> AppLanguage.PORTUGUESE
                code.startsWith("es") -> AppLanguage.SPANISH
                else -> AppLanguage.ENGLISH
            }
        }
        else -> language
    }
    return when (resolved) {
        AppLanguage.PORTUGUESE -> PortugueseStrings
        AppLanguage.SPANISH -> SpanishStrings
        AppLanguage.ENGLISH, AppLanguage.SYSTEM -> EnglishStrings
    }
}

val EnglishStrings = AppStrings(
    startPageName = "Start Page",
    incognitoBadge = "Incognito",
    searchHint = "Search or enter web address…",
    controlsPill = "Controls",
    startPagePrivateTitle = "BeamTV Private Session",
    startPagePrivateSubtitle = "No history or local cache will be saved in this tab",
    searchEngineLabel = "Search Engine",
    blockedCountSuffix = "Blocked",
    shieldOff = "Shield Off",
    ecoRamBadge = "Eco RAM",
    searchBarPlaceholder = { engine -> "Search $engine or enter a web address…" },
    quickIncognito = "New Incognito Tab",
    quickLibrary = "Bookmarks & History",
    quickSettings = "Privacy & Display",
    quickRemoteGuide = "Remote Controls",
    speedDialTitle = "Speed Dial",
    pinnedSitesCount = { count -> "$count pinned sites" },
    addSite = "Add Site",
    jumpBackIn = "Jump Back In",
    typeUrlHint = "Type URL or search query…",
    goButton = "GO",
    searchButton = "SEARCH",
    spaceKey = "SPACE",
    bookmarksTab = { count -> "Bookmarks ($count)" },
    historyTab = { count -> "History ($count)" },
    pinCurrentOrCustom = "Pin Current or Custom Site",
    addNewBookmark = "Add New Bookmark",
    titleField = "Title",
    urlField = "URL",
    saveToSpeedDial = "Save to Speed Dial",
    clearAllHistory = "Clear All History",
    emptyBookmarksTitle = "No bookmarks saved yet",
    emptyBookmarksSubtitle = "Press the star button while browsing any site to pin it here for quick TV access.",
    emptyHistoryTitle = "Browsing history is clear",
    emptyHistorySubtitle = "Visited pages appear here unless you are browsing in Incognito Mode.",
    openTabsTitle = { count -> "Open Tabs ($count)" },
    ecoRamSubtitle = "Eco RAM active — background tabs suspend automatically",
    standardRamSubtitle = "Standard multi-tab memory mode",
    newTabButton = "New Tab",
    newIncognitoButton = "Incognito Tab",
    activeTag = "ACTIVE",
    ecoSleepTag = "ECO SLEEP",
    pageLoadErrorTitle = "Page could not be loaded",
    retryButton = "Retry",
    remoteGuideTitle = "TV Remote Shortcuts",
    gotItButton = "Got It",
    shortcutArrowsKey = "D-Pad Arrows",
    shortcutArrowsDesc = "Move Virtual Pointer or smooth-scroll page (auto-scrolls near top/bottom edges)",
    shortcutOkKey = "OK / Center",
    shortcutOkDesc = "Click element under the cursor or activate focused toolbar button",
    shortcutTopKey = "UP at Top Edge / MENU",
    shortcutTopDesc = "Jump straight up to the Top Control Bar or toggle fullscreen controls",
    shortcutBookmarkKey = "BOOKMARK / F2",
    shortcutBookmarkDesc = "Quick-open Bookmarks & Browsing History drawer",
    shortcutBackKey = "BACK",
    shortcutBackDesc = "Close overlays, exit fullscreen video, or navigate to previous page",
    settingsTitle = "BeamTV Settings & Privacy",
    settingsShieldSubtitle = { count -> "Shield blocked $count ad/tracker requests this session" },
    sectionLanguage = "Language / Idioma",
    languageDescription = "Choose interface language (applies instantly across all menus)",
    sectionPrivacy = "Privacy, Ad Blocker & Cookies",
    settingAdBlockTitle = "Built-in Ad & Tracker Blocker",
    settingAdBlockSub = "Blocks ad networks, trackers, and hides ad banners for faster TV loading",
    settingCookiesTitle = "Accept Site Cookies",
    settingCookiesSub = "Required by some streaming & login sites; disable for strict privacy",
    setting3pCookiesTitle = "Allow Third-Party Cookies",
    setting3pCookiesSub = "Keep off to prevent cross-site ad tracking",
    clearCookiesBtn = "Clear Cookies",
    clearCacheBtn = "Clear Cache",
    clearHistoryBtn = "Clear History",
    nukeSiteDataBtn = "Nuke All Site Data",
    sectionRemote = "TV Remote & Pointer Navigation",
    dpadModeLabel = "D-Pad Control Mode",
    pointerSpeedLabel = "Virtual Pointer Speed",
    sectionDisplay = "Display, Accessibility & Web Compatibility",
    textSizeLabel = "Page Text Size",
    textSizeSub = { pct -> "Adjust readability for 10-foot viewing ($pct%)" },
    forceDarkTitle = "Force Dark Web Pages",
    forceDarkSub = "Dim bright white websites for comfortable evening TV viewing",
    javascriptTitle = "Enable JavaScript",
    javascriptSub = "Required for video streaming and interactive web apps",
    userAgentLabel = "Browser Identity (User-Agent)",
    sectionPerformance = "Performance, Search & Homepage",
    lowRamTitle = "Low-Memory Eco Tab Suspension",
    lowRamSub = "Suspends background tabs to keep RAM usage low on 32-bit/64-bit TV boxes",
    cacheStrategyLabel = "Caching Strategy",
    searchEngineTitle = "Default Search Engine",
    homepageTitle = "Homepage Preference",
    homepageInputLabel = "Homepage URL or about:home",
    saveBtn = "Save",
    bannerIncognitoOpened = "Incognito tab opened — history & cache disabled",
    bannerBookmarkRemoved = "Removed from Bookmarks",
    bannerBookmarkAdded = "Pinned to Bookmarks & Speed Dial",
    bannerBookmarkSaved = { title -> "Saved bookmark: $title" },
    bannerHistoryCleared = "Browsing history cleared",
    bannerCookiesCleared = "All browser cookies cleared",
    bannerCacheCleared = "Page cache cleared",
    bannerAllDataCleared = "History, cookies, storage, and cache cleared",
    bannerRemoteMode = { mode -> "Remote Mode: $mode" },
    bannerAdBlockOn = "Ad & Tracker Blocker enabled",
    bannerAdBlockOff = "Ad Blocker paused",
    bannerHomepageUpdated = "Homepage updated",
    bannerLanguageUpdated = { lang -> "Language: $lang" },
    navModeLabel = { it.label },
    navModeDesc = { it.description },
    pointerSpeedName = { it.label },
    cacheStrategyName = { it.label },
    userAgentName = { it.label }
)

val PortugueseStrings = AppStrings(
    startPageName = "Página Inicial",
    incognitoBadge = "Anônimo",
    searchHint = "Pesquisar ou digitar endereço…",
    controlsPill = "Controles",
    startPagePrivateTitle = "Sessão Privada BeamTV",
    startPagePrivateSubtitle = "Nenhum histórico ou cache local será salvo nesta aba",
    searchEngineLabel = "Buscador",
    blockedCountSuffix = "Bloqueados",
    shieldOff = "Escudo Off",
    ecoRamBadge = "Eco RAM",
    searchBarPlaceholder = { engine -> "Pesquisar no $engine ou digitar site…" },
    quickIncognito = "Nova Aba Anônima",
    quickLibrary = "Favoritos e Histórico",
    quickSettings = "Privacidade e Tela",
    quickRemoteGuide = "Controles Remotos",
    speedDialTitle = "Acesso Rápido",
    pinnedSitesCount = { count -> "$count sites fixados" },
    addSite = "Adicionar Site",
    jumpBackIn = "Continuar Navegando",
    typeUrlHint = "Digite URL ou termo de busca…",
    goButton = "IR",
    searchButton = "BUSCAR",
    spaceKey = "ESPAÇO",
    bookmarksTab = { count -> "Favoritos ($count)" },
    historyTab = { count -> "Histórico ($count)" },
    pinCurrentOrCustom = "Fixar Site Atual ou Personalizado",
    addNewBookmark = "Adicionar Novo Favorito",
    titleField = "Título",
    urlField = "URL",
    saveToSpeedDial = "Salvar no Acesso Rápido",
    clearAllHistory = "Limpar Todo o Histórico",
    emptyBookmarksTitle = "Nenhum favorito salvo ainda",
    emptyBookmarksSubtitle = "Pressione a estrela enquanto navega para fixar o site aqui na TV.",
    emptyHistoryTitle = "Histórico de navegação limpo",
    emptyHistorySubtitle = "Os sites visitados aparecem aqui, exceto no Modo Anônimo.",
    openTabsTitle = { count -> "Abas Abertas ($count)" },
    ecoRamSubtitle = "Eco RAM ativo — abas em segundo plano são suspensas automaticamente",
    standardRamSubtitle = "Modo padrão multi-abas em memória",
    newTabButton = "Nova Aba",
    newIncognitoButton = "Aba Anônima",
    activeTag = "ATIVA",
    ecoSleepTag = "ECO SLEEP",
    pageLoadErrorTitle = "Não foi possível carregar a página",
    retryButton = "Tentar Novamente",
    remoteGuideTitle = "Atalhos do Controle Remoto",
    gotItButton = "Entendi",
    shortcutArrowsKey = "Setas Direcionais",
    shortcutArrowsDesc = "Move o ponteiro virtual ou rola a página (rola automático nas bordas)",
    shortcutOkKey = "OK / Centro",
    shortcutOkDesc = "Clica no elemento sob o cursor ou ativa o botão selecionado",
    shortcutTopKey = "CIMA na borda / MENU",
    shortcutTopDesc = "Sobe para a barra superior ou mostra/oculta os controles",
    shortcutBookmarkKey = "BOOKMARK / F2",
    shortcutBookmarkDesc = "Abre rapidamente Favoritos e Histórico de Navegação",
    shortcutBackKey = "VOLTAR",
    shortcutBackDesc = "Fecha menus, sai do vídeo em tela cheia ou volta à página anterior",
    settingsTitle = "Configurações e Privacidade",
    settingsShieldSubtitle = { count -> "Escudo bloqueou $count anúncios/rastreadores nesta sessão" },
    sectionLanguage = "Idioma / Language",
    languageDescription = "Escolha o idioma da interface (aplicado imediatamente)",
    sectionPrivacy = "Privacidade, Bloqueador e Cookies",
    settingAdBlockTitle = "Bloqueador de Anúncios Integrado",
    settingAdBlockSub = "Bloqueia redes de anúncios e rastreadores para carregar páginas mais rápido",
    settingCookiesTitle = "Aceitar Cookies dos Sites",
    settingCookiesSub = "Necessário em sites de streaming e login; desative para privacidade máxima",
    setting3pCookiesTitle = "Permitir Cookies de Terceiros",
    setting3pCookiesSub = "Mantenha desativado para evitar rastreamento entre sites",
    clearCookiesBtn = "Limpar Cookies",
    clearCacheBtn = "Limpar Cache",
    clearHistoryBtn = "Limpar Histórico",
    nukeSiteDataBtn = "Apagar Todos os Dados",
    sectionRemote = "Controle Remoto e Navegação",
    dpadModeLabel = "Modo do D-Pad",
    pointerSpeedLabel = "Velocidade do Ponteiro",
    sectionDisplay = "Tela, Acessibilidade e Compatibilidade",
    textSizeLabel = "Tamanho do Texto na Página",
    textSizeSub = { pct -> "Ajuste a leitura à distância na TV ($pct%)" },
    forceDarkTitle = "Forçar Modo Escuro nos Sites",
    forceDarkSub = "Escurece sites muito claros para conforto visual na TV",
    javascriptTitle = "Ativar JavaScript",
    javascriptSub = "Necessário para streaming de vídeo e aplicativos web",
    userAgentLabel = "Identidade do Navegador (User-Agent)",
    sectionPerformance = "Desempenho, Busca e Página Inicial",
    lowRamTitle = "Suspensão Eco RAM (Economia de Memória)",
    lowRamSub = "Suspende abas inativas para rodar leve em TV Box 32-bit e 64-bit",
    cacheStrategyLabel = "Estratégia de Cache",
    searchEngineTitle = "Mecanismo de Busca Padrão",
    homepageTitle = "Página Inicial",
    homepageInputLabel = "URL Inicial ou about:home",
    saveBtn = "Salvar",
    bannerIncognitoOpened = "Aba anônima aberta — histórico e cache desativados",
    bannerBookmarkRemoved = "Removido dos Favoritos",
    bannerBookmarkAdded = "Fixado nos Favoritos e Acesso Rápido",
    bannerBookmarkSaved = { title -> "Favorito salvo: $title" },
    bannerHistoryCleared = "Histórico de navegação limpo",
    bannerCookiesCleared = "Todos os cookies foram apagados",
    bannerCacheCleared = "Cache de páginas limpo",
    bannerAllDataCleared = "Histórico, cookies, armazenamento e cache apagados",
    bannerRemoteMode = { mode -> "Modo Remoto: $mode" },
    bannerAdBlockOn = "Bloqueador de anúncios ativado",
    bannerAdBlockOff = "Bloqueador de anúncios pausado",
    bannerHomepageUpdated = "Página inicial atualizada",
    bannerLanguageUpdated = { lang -> "Idioma: $lang" },
    navModeLabel = { mode ->
        when (mode) {
            TvNavigationMode.VIRTUAL_CURSOR -> "Ponteiro Virtual"
            TvNavigationMode.DPAD_SCROLL -> "Rolagem Direta (D-Pad)"
        }
    },
    navModeDesc = { mode ->
        when (mode) {
            TvNavigationMode.VIRTUAL_CURSOR -> "As setas movem o cursor na tela; OK clica nos links"
            TvNavigationMode.DPAD_SCROLL -> "As setas rolam a página suavemente; OK alterna para o ponteiro"
        }
    },
    pointerSpeedName = { speed ->
        when (speed) {
            PointerSpeed.SLOW -> "Lenta"
            PointerSpeed.NORMAL -> "Normal"
            PointerSpeed.FAST -> "Rápida"
        }
    },
    cacheStrategyName = { strategy ->
        when (strategy) {
            CacheStrategy.SMART_CACHE -> "Cache Inteligente"
            CacheStrategy.CACHE_FIRST -> "Priorizar Cache"
            CacheStrategy.NETWORK_ONLY -> "Sempre Online"
        }
    },
    userAgentName = { ua ->
        when (ua) {
            UserAgentMode.TV_DESKTOP -> "Desktop (TV 1080p)"
            UserAgentMode.ANDROID_TV -> "Android TV"
            UserAgentMode.MOBILE -> "Celular (Mobile)"
        }
    }
)

val SpanishStrings = AppStrings(
    startPageName = "Inicio",
    incognitoBadge = "Incógnito",
    searchHint = "Buscar o escribir dirección web…",
    controlsPill = "Controles",
    startPagePrivateTitle = "Sesión Privada BeamTV",
    startPagePrivateSubtitle = "No se guardará historial ni caché local en esta pestaña",
    searchEngineLabel = "Buscador",
    blockedCountSuffix = "Bloqueados",
    shieldOff = "Escudo Off",
    ecoRamBadge = "Eco RAM",
    searchBarPlaceholder = { engine -> "Buscar en $engine o escribir sitio web…" },
    quickIncognito = "Nueva Pestaña Incógnito",
    quickLibrary = "Marcadores e Historial",
    quickSettings = "Privacidad y Pantalla",
    quickRemoteGuide = "Control Remoto",
    speedDialTitle = "Acceso Rápido",
    pinnedSitesCount = { count -> "$count sitios fijados" },
    addSite = "Añadir Sitio",
    jumpBackIn = "Seguir Navegando",
    typeUrlHint = "Escribe URL o búsqueda…",
    goButton = "IR",
    searchButton = "BUSCAR",
    spaceKey = "ESPACIO",
    bookmarksTab = { count -> "Marcadores ($count)" },
    historyTab = { count -> "Historial ($count)" },
    pinCurrentOrCustom = "Fijar Sitio Actual o Personalizado",
    addNewBookmark = "Añadir Nuevo Marcador",
    titleField = "Título",
    urlField = "URL",
    saveToSpeedDial = "Guardar en Acceso Rápido",
    clearAllHistory = "Borrar Todo el Historial",
    emptyBookmarksTitle = "Aún no hay marcadores guardados",
    emptyBookmarksSubtitle = "Pulsa la estrella mientras navegas para fijar el sitio aquí.",
    emptyHistoryTitle = "Historial de navegación limpio",
    emptyHistorySubtitle = "Los sitios visitados aparecen aquí salvo en Modo Incógnito.",
    openTabsTitle = { count -> "Pestañas Abiertas ($count)" },
    ecoRamSubtitle = "Eco RAM activo — las pestañas en segundo plano se suspenden",
    standardRamSubtitle = "Modo estándar multipestaña en memoria",
    newTabButton = "Nueva Pestaña",
    newIncognitoButton = "Pestaña Incógnito",
    activeTag = "ACTIVA",
    ecoSleepTag = "ECO SLEEP",
    pageLoadErrorTitle = "No se pudo cargar la página",
    retryButton = "Reintentar",
    remoteGuideTitle = "Atajos del Control Remoto",
    gotItButton = "Entendido",
    shortcutArrowsKey = "Flechas D-Pad",
    shortcutArrowsDesc = "Mueve el puntero virtual o desplaza la página (auto-scroll en bordes)",
    shortcutOkKey = "OK / Centro",
    shortcutOkDesc = "Pulsa el elemento bajo el cursor o activa el botón enfocado",
    shortcutTopKey = "ARRIBA en borde / MENU",
    shortcutTopDesc = "Sube a la barra superior o muestra/oculta controles",
    shortcutBookmarkKey = "BOOKMARK / F2",
    shortcutBookmarkDesc = "Abre rápidamente Marcadores e Historial",
    shortcutBackKey = "ATRÁS",
    shortcutBackDesc = "Cierra menús, sale de pantalla completa o vuelve atrás",
    settingsTitle = "Ajustes y Privacidad",
    settingsShieldSubtitle = { count -> "El escudo bloqueó $count anuncios/rastreadores en esta sesión" },
    sectionLanguage = "Idioma / Language",
    languageDescription = "Elige el idioma de la interfaz (se aplica al instante)",
    sectionPrivacy = "Privacidad, Bloqueador y Cookies",
    settingAdBlockTitle = "Bloqueador de Anuncios Integrado",
    settingAdBlockSub = "Bloquea redes publicitarias y rastreadores para cargar más rápido",
    settingCookiesTitle = "Aceptar Cookies de Sitios",
    settingCookiesSub = "Necesario en sitios de streaming; desactívalo para mayor privacidad",
    setting3pCookiesTitle = "Permitir Cookies de Terceros",
    setting3pCookiesSub = "Mantén desactivado para evitar rastreo entre sitios",
    clearCookiesBtn = "Borrar Cookies",
    clearCacheBtn = "Borrar Caché",
    clearHistoryBtn = "Borrar Historial",
    nukeSiteDataBtn = "Borrar Todos los Datos",
    sectionRemote = "Control Remoto y Navegación",
    dpadModeLabel = "Modo del D-Pad",
    pointerSpeedLabel = "Velocidad del Puntero",
    sectionDisplay = "Pantalla, Accesibilidad y Compatibilidad",
    textSizeLabel = "Tamaño de Texto en Página",
    textSizeSub = { pct -> "Ajusta la lectura en TV a distancia ($pct%)" },
    forceDarkTitle = "Forzar Modo Oscuro Web",
    forceDarkSub = "Oscurece páginas claras para mayor comodidad nocturna",
    javascriptTitle = "Activar JavaScript",
    javascriptSub = "Necesario para video en streaming y aplicaciones web",
    userAgentLabel = "Identidad del Navegador (User-Agent)",
    sectionPerformance = "Rendimiento, Búsqueda e Inicio",
    lowRamTitle = "Suspensión Eco RAM (Bajo Consumo)",
    lowRamSub = "Suspende pestañas inactivas para optimizar TV Box de 32/64 bits",
    cacheStrategyLabel = "Estrategia de Caché",
    searchEngineTitle = "Buscador Predeterminado",
    homepageTitle = "Página de Inicio",
    homepageInputLabel = "URL Inicial o about:home",
    saveBtn = "Guardar",
    bannerIncognitoOpened = "Pestaña incógnito abierta — historial y caché desactivados",
    bannerBookmarkRemoved = "Eliminado de Marcadores",
    bannerBookmarkAdded = "Fijado en Marcadores y Acceso Rápido",
    bannerBookmarkSaved = { title -> "Marcador guardado: $title" },
    bannerHistoryCleared = "Historial de navegación borrado",
    bannerCookiesCleared = "Todas las cookies han sido borradas",
    bannerCacheCleared = "Caché de páginas borrada",
    bannerAllDataCleared = "Historial, cookies, almacenamiento y caché borrados",
    bannerRemoteMode = { mode -> "Modo Remoto: $mode" },
    bannerAdBlockOn = "Bloqueador de anuncios activado",
    bannerAdBlockOff = "Bloqueador de anuncios pausado",
    bannerHomepageUpdated = "Página de inicio actualizada",
    bannerLanguageUpdated = { lang -> "Idioma: $lang" },
    navModeLabel = { mode ->
        when (mode) {
            TvNavigationMode.VIRTUAL_CURSOR -> "Puntero Virtual"
            TvNavigationMode.DPAD_SCROLL -> "Desplazamiento D-Pad"
        }
    },
    navModeDesc = { mode ->
        when (mode) {
            TvNavigationMode.VIRTUAL_CURSOR -> "Las flechas mueven el cursor; OK pulsa enlaces"
            TvNavigationMode.DPAD_SCROLL -> "Las flechas desplazan la página; OK cambia a puntero"
        }
    },
    pointerSpeedName = { speed ->
        when (speed) {
            PointerSpeed.SLOW -> "Lenta"
            PointerSpeed.NORMAL -> "Normal"
            PointerSpeed.FAST -> "Rápida"
        }
    },
    cacheStrategyName = { strategy ->
        when (strategy) {
            CacheStrategy.SMART_CACHE -> "Caché Inteligente"
            CacheStrategy.CACHE_FIRST -> "Priorizar Caché"
            CacheStrategy.NETWORK_ONLY -> "Siempre En Línea"
        }
    },
    userAgentName = { ua ->
        when (ua) {
            UserAgentMode.TV_DESKTOP -> "Escritorio (TV 1080p)"
            UserAgentMode.ANDROID_TV -> "Android TV"
            UserAgentMode.MOBILE -> "Móvil (Mobile)"
        }
    }
)
