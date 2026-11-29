@file:OptIn(ExperimentalFoundationApi::class)

package com.helium.launcher.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.helium.launcher.LauncherViewModel
import com.helium.launcher.data.AppEntry
import com.helium.launcher.ui.components.HeliumWallpaper
import com.helium.launcher.ui.theme.HeliumTheme
import com.helium.launcher.ui.theme.paletteFor
import com.helium.launcher.util.HeliumSystem
import kotlinx.coroutines.launch

@Composable
fun HeliumRoot(viewModel: LauncherViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val apps by viewModel.apps.collectAsStateWithLifecycle()
    val battery by viewModel.battery.collectAsStateWithLifecycle()
    val nextAlarm by viewModel.nextAlarm.collectAsStateWithLifecycle()
    val wallpaper by viewModel.wallpaper.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val thinking by viewModel.thinking.collectAsStateWithLifecycle()
    val widgetIds by viewModel.widgetIds.collectAsStateWithLifecycle()
    val resumeTick by viewModel.resumeTick.collectAsStateWithLifecycle()
    val typedKey by viewModel.typedApiKey.collectAsStateWithLifecycle()
    val homeRequests by viewModel.homeRequests.collectAsStateWithLifecycle()

    val builtInKey = com.helium.launcher.BuildConfig.GEMINI_API_KEY.isNotBlank()
    val keyConfigured = builtInKey || typedKey.isNotBlank()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val palette = remember(settings.themeId) { paletteFor(settings.themeId) }

    val homeApps = remember(apps, settings) { viewModel.homeApps(settings) }
    val dockApps = remember(apps) { viewModel.dockApps() }
    val autoApps = remember(apps, settings) { viewModel.homeApps(settings) }

    var aiOpen by rememberSaveable { mutableStateOf(false) }
    var settingsOpen by rememberSaveable { mutableStateOf(false) }
    var menuApp by remember { mutableStateOf<AppEntry?>(null) }
    var onboardingOpen by rememberSaveable { mutableStateOf(!settings.onboarded) }

    val pagerState = rememberPagerState(initialPage = 1, pageCount = { 3 })

    val rootView = LocalView.current
    LaunchedEffect(palette.light) {
        val window = (context as? Activity)?.window ?: return@LaunchedEffect
        val controller = WindowCompat.getInsetsController(window, rootView)
        controller.isAppearanceLightStatusBars = palette.light
        controller.isAppearanceLightNavigationBars = palette.light
    }

    LaunchedEffect(homeRequests) {
        if (homeRequests > 0) {
            aiOpen = false
            settingsOpen = false
            menuApp = null
            pagerState.animateScrollToPage(1)
        }
    }

    val isDefaultHome = remember(resumeTick, settingsOpen, onboardingOpen) {
        HeliumSystem.isDefaultHome(context)
    }

    val roleLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.onResume()
    }

    val requestHomeRole: () -> Unit = {
        val intent = HeliumSystem.homeRoleIntent(context)
        if (intent != null) {
            runCatching { roleLauncher.launch(intent) }
        }
    }

    val openHome: () -> Unit = { scope.launch { pagerState.animateScrollToPage(1) } }
    val openDrawer: () -> Unit = { scope.launch { pagerState.animateScrollToPage(2) } }
    val openWidgets: () -> Unit = { scope.launch { pagerState.animateScrollToPage(0) } }

    BackHandler(enabled = menuApp != null) { menuApp = null }
    BackHandler(enabled = settingsOpen) { settingsOpen = false }
    BackHandler(enabled = aiOpen) { aiOpen = false }
    BackHandler(enabled = onboardingOpen) {
        onboardingOpen = false
        viewModel.completeOnboarding()
    }
    // Back never leaves the launcher: from any page or overlay it returns home.
    BackHandler(enabled = menuApp == null && !settingsOpen && !aiOpen && !onboardingOpen) {
        if (pagerState.currentPage != 1) openHome()
    }

    HeliumTheme(palette = palette) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.background.first()),
        ) {
            HeliumWallpaper(
                presetId = settings.wallpaperPreset,
                custom = wallpaper,
                modifier = Modifier.fillMaxSize(),
            )

            VerticalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                userScrollEnabled = !aiOpen && !settingsOpen && !onboardingOpen,
            ) { page ->
                when (page) {
                    0 -> WidgetBoardPage(
                        autoApps = autoApps,
                        battery = battery,
                        nextAlarm = nextAlarm,
                        widgetIds = widgetIds,
                        onAddWidget = { id -> viewModel.addWidget(id) },
                        onRemoveWidget = { id -> viewModel.removeWidget(id) },
                        onLaunch = { app -> viewModel.launchApp(app) },
                        onOpenHome = openHome,
                        loadIcon = { entry -> viewModel.iconFor(entry) },
                    )

                    1 -> HomePage(
                        apps = homeApps,
                        dock = dockApps,
                        settings = settings,
                        battery = battery,
                        nextAlarm = nextAlarm,
                        appCount = apps.size,
                        isDefaultHome = isDefaultHome,
                        onLaunch = { app -> viewModel.launchApp(app) },
                        onAppMenu = { app -> menuApp = app },
                        onHoldEmpty = { aiOpen = true },
                        onOpenAi = { aiOpen = true },
                        onOpenSettings = { settingsOpen = true },
                        onOpenDrawer = openDrawer,
                        onOpenWidgets = openWidgets,
                        onSetHome = requestHomeRole,
                        loadIcon = { entry -> viewModel.iconFor(entry) },
                    )

                    else -> AppDrawerPage(
                        apps = apps.filter { it.key !in settings.hidden },
                        settings = settings,
                        isActive = pagerState.currentPage == 2,
                        onLaunch = { app -> viewModel.launchApp(app) },
                        onAppMenu = { app -> menuApp = app },
                        onOpenSettings = { settingsOpen = true },
                        onOpenHome = openHome,
                        loadIcon = { entry -> viewModel.iconFor(entry) },
                    )
                }
            }

            if (onboardingOpen) {
                OnboardingOverlay(
                    isDefaultHome = isDefaultHome,
                    onSetHome = requestHomeRole,
                    onFinish = {
                        viewModel.completeOnboarding()
                        onboardingOpen = false
                    },
                )
            }

            if (aiOpen) {
                AiOverlay(
                    messages = messages,
                    thinking = thinking,
                    keyConfigured = keyConfigured,
                    onSend = { prompt -> viewModel.askHelium(prompt) },
                    onClose = { aiOpen = false },
                    onOpenSettings = {
                        aiOpen = false
                        settingsOpen = true
                    },
                    onOpenAiStudio = { HeliumSystem.openAiStudio(context) },
                    onClear = { viewModel.clearChat() },
                )
            }

            if (settingsOpen) {
                SettingsOverlay(
                    settings = settings,
                    appCount = apps.size,
                    isDefaultHome = isDefaultHome,
                    aiKeyConfigured = keyConfigured,
                    builtInKey = builtInKey,
                    onClose = { settingsOpen = false },
                    onTheme = { id -> viewModel.setTheme(id) },
                    onSort = { mode -> viewModel.setSortMode(mode) },
                    onColumns = { value -> viewModel.setColumns(value) },
                    onHomeCount = { value -> viewModel.setHomeCount(value) },
                    onLabels = { value -> viewModel.setShowLabels(value) },
                    onWallpaperPreset = { id -> viewModel.setWallpaperPreset(id) },
                    onPickPhoto = { uri -> viewModel.setWallpaperFromUri(uri) },
                    onClearWallpaper = { viewModel.clearCustomWallpaper() },
                    onSaveKey = { key -> viewModel.saveApiKey(key) },
                    onModel = { model -> viewModel.setAiModel(model) },
                    onSetHome = requestHomeRole,
                    onReloadApps = { viewModel.refreshApps(force = true) },
                    onResetLayout = { viewModel.resetLayout() },
                    onUnhide = { key -> viewModel.unhideApp(key) },
                    onOpenAppInfo = { HeliumSystem.openAppInfo(context, context.packageName) },
                    onOpenAiStudio = { HeliumSystem.openAiStudio(context) },
                )
            }

            menuApp?.let { entry ->
                AppMenuOverlay(
                    entry = entry,
                    pinned = settings.pinned.contains(entry.key),
                    onDismiss = { menuApp = null },
                    onOpen = {
                        viewModel.launchApp(entry)
                        menuApp = null
                    },
                    onInfo = {
                        viewModel.openAppInfo(entry)
                        menuApp = null
                    },
                    onTogglePin = {
                        viewModel.togglePinned(entry)
                        menuApp = null
                    },
                    onHide = {
                        viewModel.hideApp(entry)
                        menuApp = null
                    },
                    onUninstall = {
                        viewModel.uninstall(entry)
                        menuApp = null
                    },
                )
            }
        }
    }
}
