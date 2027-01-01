package ai.pskcodx

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import ai.pskcodx.ui.navigation.*
import ai.pskcodx.ui.onboarding.AlphaPreviewScreen
import ai.pskcodx.ui.settings.SettingsSection
import ai.pskcodx.data.local.TermuxSystemUpdate
import ai.pskcodx.ui.settings.terminal.LocalUpdateView
import ai.pskcodx.ui.settings.terminal.UpdateView
import ai.pskcodx.ui.settings.terminal.TermuxUpdatePrompt
import ai.pskcodx.ui.settings.terminal.dueTermuxUpdatePeriod
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.animation.togetherWith
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.luminance
import ai.pskcodx.theme.AppColors
import ai.pskcodx.theme.LocalBaseScheme
import ai.pskcodx.theme.LocalChatScheme
import ai.pskcodx.theme.ThemeTerminal
import ai.pskcodx.data.teams.TeamCore
import ai.pskcodx.ui.teams.usesChatSurface
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import ai.pskcodx.theme.GeminiTheme
import ai.pskcodx.ui.chat.ChatScreen
import ai.pskcodx.ui.browser.BrowserScreen
import ai.pskcodx.ui.chat.ChatViewModel
import ai.pskcodx.ui.chat.ChatViewModelHolder
import ai.pskcodx.data.service.BackgroundRecovery
import ai.pskcodx.ui.ide.IdeScreen
import ai.pskcodx.ui.components.pageSnapshotSource
import ai.pskcodx.ui.components.LocalBottomBar
import ai.pskcodx.ui.components.LocalChatPinActions
import ai.pskcodx.ui.components.rememberChatPinActions
import ai.pskcodx.ui.components.EmbeddedNavigation
import ai.pskcodx.ui.components.LocalEmbeddedNavigation
import ai.pskcodx.ui.components.LocalBottomSpace
import ai.pskcodx.ui.components.BottomNavigationBar
import ai.pskcodx.ui.components.rememberBottomBar
import ai.pskcodx.ui.components.overviewPage
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import ai.pskcodx.ui.components.hiddenWhileOffscreen
import ai.pskcodx.i18n.L

class MainActivity : ComponentActivity() {

    companion object {
        private var instanceRef: java.lang.ref.WeakReference<MainActivity>? = null

        val currentInstance: MainActivity?
            get() = instanceRef?.get()?.takeIf { !it.isFinishing && !it.isDestroyed }

        fun showToast(message: String) {
            ai.pskcodx.ui.components.AppToastHelper.showToast(message)
        }
    }

    private val chatViewModel: ChatViewModel by lazy { ChatViewModelHolder.get(application) }

    /** A two-finger tap anywhere opens/closes the page overview (only while the overview is in use, see setContent). */
    private val twoFingerTaps = kotlinx.coroutines.flow.MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    @Volatile private var twoFingerTapEnabled = false
    private val twoFingerTapDetector by lazy {
        ai.pskcodx.ui.components.TwoFingerTapDetector(android.view.ViewConfiguration.get(this).scaledTouchSlop.toFloat())
    }

    // The first finger of a two-finger tap was lifted: the page got a cancel, the rest of this touch is kept from it
    private var twoFingerTapSwallowing = false

    override fun dispatchTouchEvent(ev: android.view.MotionEvent): Boolean {
        if (ev.actionMasked == android.view.MotionEvent.ACTION_DOWN) twoFingerTapSwallowing = false
        val tap = twoFingerTapDetector.onTouch(ev)
        if (twoFingerTapSwallowing) {
            if (tap) twoFingerTaps.tryEmit(Unit)
            val action = ev.actionMasked
            if (action == android.view.MotionEvent.ACTION_UP || action == android.view.MotionEvent.ACTION_CANCEL) {
                twoFingerTapSwallowing = false
            }
            return true
        }
        // The first lift of a two-finger tap: the page gets a cancel instead, before any lift reaches it. Each finger
        // can be on a different button or card, and the one under the first lifted finger would take it as its tap.
        // Off in Settings; TalkBack owns multi-finger gestures (both checked only here, not on every touch).
        if (ev.actionMasked == android.view.MotionEvent.ACTION_POINTER_UP && twoFingerTapDetector.isTapCandidate(ev) &&
            twoFingerTapEnabled && chatViewModel.authPreferences.getPageOverviewTwoFingerTapSync() &&
            (getSystemService(ACCESSIBILITY_SERVICE) as? android.view.accessibility.AccessibilityManager)
                ?.isTouchExplorationEnabled != true
        ) {
            val cancel = android.view.MotionEvent.obtain(ev).apply { action = android.view.MotionEvent.ACTION_CANCEL }
            super.dispatchTouchEvent(cancel)
            cancel.recycle()
            twoFingerTapSwallowing = true
            return true
        }
        return super.dispatchTouchEvent(ev)
    }

    /** The app text size this activity started with (Settings → Appearance → App text size), and the saved one then. */
    private var appFontScale = 1f
    private var appFontScaleSaved = 1f

    override fun attachBaseContext(newBase: android.content.Context) {
        super.attachBaseContext(newBase)
        appFontScaleSaved = ai.pskcodx.theme.AppFontScale.read(newBase)
        appFontScale = ai.pskcodx.theme.AppFontScale.applyTo(this, newBase)
    }

    private var mainReady by mutableStateOf(false)

    /** Avoid creating the chat model, services and intent handlers until the preview is accepted. */
    private fun prepareMain(savedInstanceState: Bundle?) {
        BackgroundRecovery.onUserOpened(this)
        instanceRef = java.lang.ref.WeakReference(this)
        ai.pskcodx.data.jarvis.JarvisPreferences.init(this)
        // new user (the first-launch setup shows) or not: read before the first frame
        ai.pskcodx.ui.onboarding.FirstSetup.init(this)
        ai.pskcodx.data.context.GlobalContext.init(this)
        ai.pskcodx.data.memory.AgentMemory.init(this)
        ai.pskcodx.data.egm.EgmManager.init(this)
        ai.pskcodx.data.remote.inspector.NetworkInspectorManager.isEnabled =
            chatViewModel.authPreferences.getNetworkInspectorEnabledSync()
        ai.pskcodx.data.remote.inspector.NetworkInspectorManager.isFloatingBubbleEnabled =
            chatViewModel.authPreferences.getFloatingNetworkInspectorEnabledSync()

        try {
            android.webkit.WebView.enableSlowWholeDocumentDraw()
        } catch (_: Exception) {
        }
        // web data in a spare folder because an old PRIYO CODEX process is stuck closing: says so once
        ai.pskcodx.ui.browser.WebViewDataDir.noticeIfSpare(this)

        ai.pskcodx.data.service.PskCodexService.startForChatScreen(this)
        ai.pskcodx.data.daemon.IdeDaemonManager.init(this)
        ai.pskcodx.ui.browser.BrowserSessionManager.instance.init(this)
        ai.pskcodx.data.local.LocalTerminalBridge.instance.init(this)
        ai.pskcodx.data.notes.NotesRepository.init(this)
        ai.pskcodx.data.files.ExplorerPrefs.init(this)
        // temporary video / attachment / share copies left from earlier runs
        lifecycleScope.launch(kotlinx.coroutines.Dispatchers.IO) { ai.pskcodx.data.files.CacheJanitor.trimAll(applicationContext, force = true) }
        resetTerminalLauncherOnce()
        ai.pskcodx.data.preferences.TerminalLauncherManager.restoreTerminalActivity(this)
        // the Network Interceptor's on/off switch (its page, MCP presets and switcher item follow it)
        ai.pskcodx.data.netcap.NetcapFeature.init(this)
        ai.pskcodx.data.remote.AndroidLocalBridgeServer.instance.start(this)
        ai.pskcodx.data.jarvis.JarvisController.attach(application, chatViewModel)
        ai.pskcodx.data.teams.TeamCore.attach(application, chatViewModel)
        // Jarvis over other apps (Settings → Jarvis → Screen & look → Float over other apps)
        ai.pskcodx.ui.jarvis.JarvisFloating.attach(this)
        // the pet over other apps (Settings → Pets → Outside PRIYO CODEX)
        ai.pskcodx.ui.components.pet.PetFloating.attach(this, chatViewModel)
        ai.pskcodx.data.agent.ChatCompletionMonitor.start(application, chatViewModel)
        // Notifications and the in-app banner (Settings → Notifications & alerts)
        ai.pskcodx.data.attention.AgentNotifier.start(application, chatViewModel)
        ai.pskcodx.data.memory.MemorySync.start(chatViewModel)
        handleIncomingFileIntent(intent)
        handleJarvisIntent(intent)
        handleVoiceCallIntent(intent)
        // the capture notification's tap: the Network page (also on a cold start, through the first page shown)
        if (ai.pskcodx.ui.netcap.NetFloating.handleIntent(intent)) chatViewModel.requestViewMode("NETWORK")
        if (ai.pskcodx.data.media.YouTubeMediaSessionManager.handleNotificationIntent(intent)) chatViewModel.requestViewMode("BROWSER")
        // Home-screen shortcuts and widgets: the chat / page / script they asked for (not again when recreated); the
        // chat list they show is kept up to date from here on
        if (savedInstanceState == null) ai.pskcodx.data.homescreen.HomeRouter.handle(this, chatViewModel, intent)
        ai.pskcodx.data.homescreen.HomeSnapshot.start(application, chatViewModel)
        // links are signed one by one now: shortcuts and widgets made before get their signature once
        lifecycleScope.launch(kotlinx.coroutines.Dispatchers.IO) { ai.pskcodx.data.homescreen.HomeLinks.resignOnce(applicationContext) }
        ai.pskcodx.ui.homescreen.HomeWidgets.publishPreviews(this)
        ai.pskcodx.ui.homescreen.HomeWidgets.redrawOncePerVersion(this)
        // Voice call tile / shortcut: the floating call window stays away while this screen is up; the long-press menu
        // of the app icon gets "Voice call"
        lifecycle.addObserver(androidx.lifecycle.LifecycleEventObserver { _, event ->
            when (event) {
                androidx.lifecycle.Lifecycle.Event.ON_START -> {
                    ai.pskcodx.data.voice.VoiceCallLauncher.setAppVisible(true)
                    ai.pskcodx.data.attention.AttentionHub.setAppVisible(true)
                }
                androidx.lifecycle.Lifecycle.Event.ON_RESUME -> resumeJarvisTalk()
                androidx.lifecycle.Lifecycle.Event.ON_STOP -> {
                    pendingJarvisTalk = false
                    ai.pskcodx.data.voice.VoiceCallLauncher.setAppVisible(false)
                    ai.pskcodx.data.attention.AttentionHub.setAppVisible(false)
                }
                else -> Unit
            }
        })
        ai.pskcodx.data.voice.AgyVoicePreferences.init(this)
        ai.pskcodx.data.voice.VoiceCallLauncher.publishShortcut(this)
        ai.pskcodx.ui.voice.AgyVoiceBubble.attach(this)

        // Back that no screen handles (the chat root) puts the app in the background instead of closing it, on every
        // Android version. Registered before the main screens compose so their own BackHandlers run first.
        onBackPressedDispatcher.addCallback(this, object : androidx.activity.OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                moveTaskToBack(true)
            }
        })

        // Android 7-8 focus the first focusable view on their own (when the window opens and every time focus is
        // cleared). Inside Compose that is the first text field on screen, e.g. the Browser's address bar, whose search
        // panel and keyboard then open by themselves and come back after every Back. The plain content frame takes that
        // focus instead, so nothing is focused until the user taps, as on Android 9+.
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.P) {
            findViewById<android.view.View>(android.R.id.content).isFocusableInTouchMode = true
        }

        mainReady = true
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as PskCodexApplication
        if (!app.waitingForAlpha) prepareMain(savedInstanceState)

        setContent {
            if (!mainReady) {
                GeminiTheme {
                    AlphaPreviewScreen(onConfirmed = {
                        if (!mainReady) {
                            app.acceptAlpha()
                            prepareMain(null)
                        }
                    })
                }
                return@setContent
            }
            val initialThemeMode = remember { chatViewModel.authPreferences.getThemeModeSync() }
            val themeMode by chatViewModel.themeMode.collectAsState(initial = initialThemeMode)
            val isSystemDark = ai.pskcodx.theme.isSystemInDarkThemeRobust()
            val useDarkTheme = when (themeMode) {
                "DARK" -> true
                "LIGHT" -> false
                else -> isSystemDark
            }
            // the startup splash follows the app's own light / dark mode
            LaunchedEffect(themeMode) { ai.pskcodx.theme.ThemeManager.syncSystemNightMode(themeMode) }

            val requestedMode by chatViewModel.requestedViewMode.collectAsState()
            val initialViewMode = remember {
                when (chatViewModel.requestedViewMode.value) {
                    "IDE" -> AppViewMode.IDE
                    "TERMINAL" -> AppViewMode.TERMINAL
                    "BROWSER" -> AppViewMode.BROWSER
                    "NOTES" -> AppViewMode.NOTES
                    "FILES" -> AppViewMode.FILES
                    "RUN" -> AppViewMode.RUN
                    "TEAMS" -> AppViewMode.TEAMS
                    "NETWORK" -> if (ai.pskcodx.data.netcap.NetcapFeature.isActive(this@MainActivity)) AppViewMode.NETWORK else AppViewMode.CHAT
                    else -> AppViewMode.CHAT
                }
            }
            // The page overview: a card per page, opened from the switcher's pill or the overview pill
            var showPageOverview by remember { mutableStateOf(false) }
            var allPages by remember { mutableStateOf(false) }
            val history = rememberWindowHistory(initialViewMode)
            val nav = rememberWindowNavigation(history, chatViewModel, onRoot = { moveTaskToBack(true) }) { left ->
                if (!showPageOverview && chatViewModel.authPreferences.isPageOverviewInUseSync()) {
                    ai.pskcodx.ui.components.PageSnapshots.capture(this@MainActivity, left)
                }
            }
            val currentViewMode = history.pane
            val visitId = nav.visitId
            val visibleMode = history.activeMode.takeUnless { showPageOverview }
            LaunchedEffect(visitId) {
                showPageOverview = false
                ai.pskcodx.crash.CrashBreadcrumbs.add("page " + (history.activeMode?.name ?: "SETTINGS"))
            }
            val chatLink by chatViewModel.requestedMainChat.collectAsState()
            LaunchedEffect(chatLink) {
                val target = chatLink ?: return@LaunchedEffect
                if (chatViewModel.requestedMainChat.compareAndSet(target, null)) nav.openChatLink(target)
            }
            LaunchedEffect(requestedMode) {
                val requested = requestedMode ?: return@LaunchedEffect
                val mode = AppViewMode.entries.find { it.name == requested }
                if (mode != null && (mode != AppViewMode.NETWORK || ai.pskcodx.data.netcap.NetcapFeature.isActive(this@MainActivity))) {
                    nav.open(mode)
                }
                chatViewModel.requestedViewMode.compareAndSet(requested, null)
            }

            val floatingSwitcherOrientation by chatViewModel.floatingSwitcherOrientation.collectAsState()
            val savedSwitcherItems by chatViewModel.floatingSwitcherItems.collectAsState()
            // the Network page shows in the switcher and the page overview only while the Network Interceptor is on
            // (Settings → Network Interceptor) and its engine is on the phone
            val networkActive by ai.pskcodx.data.netcap.NetcapFeature.active.collectAsState()
            val floatingSwitcherItems = remember(savedSwitcherItems, networkActive) {
                if (networkActive) savedSwitcherItems else savedSwitcherItems.filter { it != "network" }
            }
            LaunchedEffect(networkActive) {
                // just turned on (and downloaded): the page joins the switcher once (the user can take it out again)
                if (networkActive && ai.pskcodx.data.netcap.NetcapFeature.takeAddToSwitcher(this@MainActivity)) {
                    val cur = chatViewModel.authPreferences.getFloatingSwitcherItemsSync()
                    if ("network" !in cur) chatViewModel.setFloatingSwitcherItems(cur + "network")
                }
            }
            val floatingSwitcherAutoCollapseSec by chatViewModel.floatingSwitcherAutoCollapseSec.collectAsState()
            val floatingSwitcherPosX by chatViewModel.floatingSwitcherPosX.collectAsState()
            val floatingSwitcherPosY by chatViewModel.floatingSwitcherPosY.collectAsState()
            val floatingSwitcherHandleIcon by chatViewModel.floatingSwitcherHandleIcon.collectAsState()
            val switcherPrefs = chatViewModel.authPreferences
            // The page overview opens from a tap on the switcher's pill ("SWITCHER"), from its own pill ("OWN_PILL"), or is off
            val pageOverviewMode by switcherPrefs.pageOverviewMode
                .collectAsState(initial = switcherPrefs.getPageOverviewModeSync())
            val pageOverviewKeepScroll by switcherPrefs.pageOverviewKeepScroll
                .collectAsState(initial = switcherPrefs.getPageOverviewKeepScrollSync())
            // off: the pills only keep above the keyboard, not above the chat's input box (Settings → Appearance)
            val switcherKeepAboveInput by switcherPrefs.floatingSwitcherKeepAboveInput
                .collectAsState(initial = switcherPrefs.getFloatingSwitcherKeepAboveInputSync())
            // locked: dragging either pill moves nothing (the open switcher's lock button, long-press or Settings)
            val switcherLocked by switcherPrefs.floatingSwitcherLocked
                .collectAsState(initial = switcherPrefs.getFloatingSwitcherLockedSync())
            val switcherStyle by switcherPrefs.floatingSwitcherStyle
                .collectAsState(initial = switcherPrefs.getFloatingSwitcherStyleSync())
            val switcherEdgeHandle = switcherStyle.equals("RIGHT_EDGE", ignoreCase = true)
            val switcherAppearance by switcherPrefs.switcherAppearance
                .collectAsState(initial = remember(switcherPrefs) { switcherPrefs.getSwitcherAppearanceSync() })
            val switcherShowLockButton by switcherPrefs.floatingSwitcherShowLockButton
                .collectAsState(initial = switcherPrefs.getFloatingSwitcherShowLockButtonSync())
            val switcherLongPressLock by switcherPrefs.floatingSwitcherLongPressLock
                .collectAsState(initial = switcherPrefs.getFloatingSwitcherLongPressLockSync())
            val switcherLongPressLockMs by switcherPrefs.floatingSwitcherLongPressLockMs
                .collectAsState(initial = switcherPrefs.getFloatingSwitcherLongPressLockMsSync())
            val pillMode = ai.pskcodx.data.preferences.PillMode.from(pageOverviewMode)
            val switcherTapOpensOverview = !pillMode.hasPanel
            val overviewPillEnabled = pillMode.separateOverview
            val overviewPillScale by switcherPrefs.overviewPillScale
                .collectAsState(initial = switcherPrefs.getOverviewPillScaleSync())
            val overviewPillPosX by switcherPrefs.overviewPillPosX
                .collectAsState(initial = switcherPrefs.getOverviewPillPositionSync().first)
            val overviewPillPosY by switcherPrefs.overviewPillPosY
                .collectAsState(initial = switcherPrefs.getOverviewPillPositionSync().second)
            val pageOverviewLayout by switcherPrefs.pageOverviewLayout
                .collectAsState(initial = switcherPrefs.getPageOverviewLayoutSync())
            // the page overview can be opened (from the switcher's tap or the overview pill): record the pages for it
            val bottomNavigation by switcherPrefs.bottomNavigation.collectAsState(
                initial = remember(switcherPrefs) { switcherPrefs.bottomNavigationSync() }
            )
            SideEffect { nav.chatTabs.config = bottomNavigation.takeIf { it.enabled } }
            val pageOverviewInUse = pillMode.hasOverview || bottomNavigation.enabled
            // Where the chat's bottom input area starts (root px); read only inside the switcher, so updates don't
            // recompose this whole screen.
            val chatBottomAreaTop = remember { mutableStateOf<Float?>(null) }
            val isFloatingDiagnosticsEnabled by chatViewModel.isFloatingDiagnosticsEnabled.collectAsState()
            val isNetworkInspectorEnabled by chatViewModel.isNetworkInspectorEnabled.collectAsState()
            val isFloatingNetworkInspectorEnabled by chatViewModel.isFloatingNetworkInspectorEnabled.collectAsState()
            var showNetworkInspectorDialog by remember { mutableStateOf(false) }

            var pendingUpdateInfo by remember { mutableStateOf<ai.pskcodx.data.updater.AppUpdateInfo?>(null) }
            val updateManager = remember { ai.pskcodx.data.updater.AppUpdateManager(this@MainActivity) }

            var appUpdateCheckDone by remember { mutableStateOf(false) }
            // beta updates turned off by themselves with this stable version: told once, after the app's update dialog
            var showBetaOffNotice by remember { mutableStateOf(false) }
            // the settings file was found damaged and rebuilt (AuthPreferences.rebuildSettings): told once, after the update notices
            val settingsResetNotice by ai.pskcodx.data.preferences.AuthPreferences.settingsResetNotice.collectAsState()

            LaunchedEffect(Unit) {
                showBetaOffNotice = ai.pskcodx.data.updater.BetaUpdates.offNoticeDue(this@MainActivity)
                updateManager.checkForUpdates().onSuccess { info ->
                    pendingUpdateInfo = info
                }
                appUpdateCheckDone = true
            }

            // The app in a community language: its update is looked for in the background each time the app comes to the
            // foreground (at most every 30 minutes), and offered through the start-up queue below (one dialog at a time)
            androidx.lifecycle.compose.LifecycleEventEffect(androidx.lifecycle.Lifecycle.Event.ON_START) {
                ai.pskcodx.i18n.LanguageUpdateCheck.start(this@MainActivity)
            }
            val languageUpdateOffer = ai.pskcodx.i18n.LanguageUpdateCheck.offer
            // the first-launch setup is done (or was never needed): until then it is the only thing on screen
            val setupDone by ai.pskcodx.ui.onboarding.FirstSetup.done.collectAsState()
            val analytics = remember { ai.pskcodx.data.analytics.AndroidAnalytics.get(this@MainActivity) }
            val analyticsState = analytics?.state?.collectAsState()?.value
            val publicPane = history.activeMode != AppViewMode.PRIVATE_SPACE
            if (analytics != null && publicPane) {
                androidx.lifecycle.compose.LifecycleResumeEffect(analytics) {
                    analytics.foreground(true)
                    onPauseOrDispose { analytics.foreground(false) }
                }
            }

            LaunchedEffect(isFloatingDiagnosticsEnabled) {
                if (isFloatingDiagnosticsEnabled) {
                    ai.pskcodx.data.remote.core.PskCodexLiveDiagnostics.start()
                } else {
                    ai.pskcodx.data.remote.core.PskCodexLiveDiagnostics.stop()
                }
            }

            // Jarvis (voice mode) needs to know which screen the user is on
            LaunchedEffect(currentViewMode) {
                ai.pskcodx.data.jarvis.JarvisController.screen.value = currentViewMode.name.lowercase()
            }

            // A two-finger tap opens the overview only while it is in use (Settings: the switcher pill or its own pill)
            SideEffect { twoFingerTapEnabled = pageOverviewInUse }
            // Overview turned off in Settings: free its page pictures
            LaunchedEffect(pageOverviewInUse) {
                if (!pageOverviewInUse) {
                    ai.pskcodx.ui.components.PageSnapshots.shots.clear()
                    showPageOverview = false
                }
            }

            val context = androidx.compose.ui.platform.LocalContext.current
            val view = androidx.compose.ui.platform.LocalView.current
            var showPermissionsDialog by remember {
                mutableStateOf(!ai.pskcodx.ui.components.PermissionUtils.hasNotificationPermission(context))
            }

            var isInstalledState by remember {
                mutableStateOf(
                    ai.pskcodx.data.local.LocalEnvironmentManager.isInstalled(
                        context
                    )
                )
            }
            var hasSkippedInstaller by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }

            // After the first setup, the install screen again only for someone who has nothing installed and didn't pick
            // something else in the setup (skip, a server, a PC). Remote mode runs everything on the server: nothing to
            // install on the phone.
            val showFullScreenInstaller = setupDone && !isInstalledState && !hasSkippedInstaller &&
                !ai.pskcodx.data.preferences.AuthPreferences.currentRemoteMode && ai.pskcodx.ui.onboarding.FirstSetup.linux == null
            // the welcome page's "newer version" card opened the update dialog
            var setupUpdateOpen by remember { mutableStateOf(false) }

            // TalkBack on: small buttons get a 48dp touch target (LocalTalkBackOn; nothing changes while it's off)
            val talkBackOnRoot = ai.pskcodx.ui.components.rememberTalkBackOn()
            // chat messages divide the app text size out again (Settings → Appearance; see AppFontScale)
            androidx.compose.runtime.CompositionLocalProvider(
                ai.pskcodx.theme.LocalAppFontScale provides appFontScale,
                ai.pskcodx.ui.components.LocalTalkBackOn provides talkBackOnRoot
            ) {
            GeminiTheme(darkTheme = useDarkTheme) {
                val mode = history.activeMode
                val terminalPanes = remember { mutableStateMapOf<AppViewMode, Unit>() }
                val teamsChat = if (mode == AppViewMode.TEAMS && history.top.teamsHistory?.top?.route?.usesChatSurface == true) {
                    TeamCore.startupState.collectAsState().value == TeamCore.StartupState.READY
                } else false
                val scheme = if (mode == AppViewMode.CHAT || teamsChat) LocalChatScheme.current else LocalBaseScheme.current
                val ideSurface = if (AppViewMode.IDE in terminalPanes) ThemeTerminal.bg else AppColors.editorBg
                val runSurface = if (AppViewMode.RUN in terminalPanes) ThemeTerminal.bg else AppColors.editorBg
                // Match the actual canvas at the bottom edge, including the area
                // below the capsule where Android draws its navigation controls.
                val pageSurface = when (mode) {
                    AppViewMode.IDE -> ideSurface
                    AppViewMode.RUN -> runSurface
                    AppViewMode.TERMINAL -> ThemeTerminal.bg
                    AppViewMode.NETWORK -> AppColors.background
                    AppViewMode.TEAMS -> if (teamsChat) scheme.material.surface else scheme.material.background
                    AppViewMode.CHAT, AppViewMode.BROWSER, AppViewMode.FILES, AppViewMode.NOTES,
                    AppViewMode.PRIVATE_SPACE, null -> scheme.material.surface
                }
                val barBackground = if (bottomNavigation.enabled) pageSurface else AppColors.background
                val terminal = mode == AppViewMode.TERMINAL
                val lightStatus = if (terminal) ThemeTerminal.isLight else !useDarkTheme
                // Apply after GeminiTheme so a theme refresh cannot repaint the system
                // gesture strip with the chat color while an editor palette is active.
                SideEffect {
                    val window = (context as? android.app.Activity)?.window
                    if (window != null && !view.isInEditMode) {
                        val controller = androidx.core.view.WindowCompat.getInsetsController(window, view)
                        window.statusBarColor = android.graphics.Color.TRANSPARENT
                        window.navigationBarColor = if (terminal) android.graphics.Color.TRANSPARENT else barBackground.toArgb()
                        controller.isAppearanceLightStatusBars = lightStatus
                        controller.isAppearanceLightNavigationBars = if (terminal) lightStatus else barBackground.luminance() > .18f
                    }
                }
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // The first setup, then the app: when the setup's last button is pressed it shrinks away as the app
                    // grows in (a single screen, nothing on top of it)
                    androidx.compose.animation.AnimatedContent(
                        targetState = setupDone,
                        transitionSpec = {
                            (androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(420, delayMillis = 140)) +
                                androidx.compose.animation.scaleIn(androidx.compose.animation.core.tween(520, delayMillis = 100, easing = ai.pskcodx.ui.onboarding.EnterEasing), initialScale = 1.06f)) togetherWith
                                (androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(260)) +
                                    androidx.compose.animation.scaleOut(androidx.compose.animation.core.tween(300, easing = ai.pskcodx.ui.onboarding.ExitEasing), targetScale = 0.92f))
                        },
                        label = "setupToApp"
                    ) { appReady ->
                    if (!appReady) {
                        ai.pskcodx.ui.onboarding.OnboardingHost(
                            viewModel = chatViewModel,
                            updateInfo = pendingUpdateInfo,
                            onOpenUpdate = { setupUpdateOpen = true },
                            onFinished = { linux ->
                                // what the setup did: notifications allowed, Linux installed (or another choice made)
                                showPermissionsDialog = !ai.pskcodx.ui.components.PermissionUtils.hasNotificationPermission(context)
                                isInstalledState = ai.pskcodx.data.local.LocalEnvironmentManager.isInstalled(context)
                                hasSkippedInstaller = true
                                when (linux) {
                                    ai.pskcodx.ui.onboarding.FirstSetup.Linux.SERVER -> chatViewModel.requestSettingsSection("SERVERS")
                                    ai.pskcodx.ui.onboarding.FirstSetup.Linux.PC -> chatViewModel.requestSettingsSection("CONNECT_PC")
                                    else -> Unit
                                }
                            }
                        )
                        // Required updates open immediately. Optional ones open from the welcome card.
                        pendingUpdateInfo?.takeIf { setupUpdateOpen || it.isRequired }?.let { updateInfo ->
                            ai.pskcodx.ui.updater.AppUpdateDialog(
                                updateInfo = updateInfo,
                                onDismiss = {
                                    setupUpdateOpen = false
                                    pendingUpdateInfo = null
                                }
                            )
                        }
                    } else if (showPermissionsDialog) {
                        ai.pskcodx.ui.components.AppPermissionsDialog(
                            onDismissOrCompleted = {
                                showPermissionsDialog = false
                                ai.pskcodx.data.service.PskCodexService.start(context, fromForeground = true)
                                ai.pskcodx.data.local.LocalServerManager.autoStartOnAppLaunch(context)
                            }
                        )
                    } else if (showFullScreenInstaller) {
                        ai.pskcodx.ui.onboarding.LinuxInstallScreen(
                            authPreferences = chatViewModel.authPreferences,
                            onFinished = { linux ->
                                isInstalledState = ai.pskcodx.data.local.LocalEnvironmentManager.isInstalled(context)
                                hasSkippedInstaller = true
                                ai.pskcodx.ui.onboarding.FirstSetup.setLinux(linux)
                                when (linux) {
                                    ai.pskcodx.ui.onboarding.FirstSetup.Linux.SERVER -> chatViewModel.requestSettingsSection("SERVERS")
                                    ai.pskcodx.ui.onboarding.FirstSetup.Linux.PC -> chatViewModel.requestSettingsSection("CONNECT_PC")
                                    else -> Unit
                                }
                                // installed now: the server starts (the agents were chosen before)
                                if (isInstalledState && ai.pskcodx.data.local.LocalServerManager.hasServerScript(context) &&
                                    ai.pskcodx.data.agent.AgentPreferences.hasChosenSync(context)
                                ) {
                                    ai.pskcodx.data.local.LocalServerManager.startServer(context, forceRestart = false)
                                }
                            },
                            // Back: not now (asked again at the next start)
                            onLater = { hasSkippedInstaller = true }
                        )
                    } else {
                        androidx.lifecycle.compose.LifecycleEventEffect(androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                            ai.pskcodx.data.local.LocalTerminalManager.onAppOpened(applicationContext)
                        }
                        val terminalSessions by ai.pskcodx.data.local.LocalTerminalManager.sessions.collectAsState()
                        var hasEverOpenedTerminal by remember { mutableStateOf(false) }
                        if (currentViewMode == AppViewMode.TERMINAL) {
                            hasEverOpenedTerminal = true
                        }

                        val focusCoordinator = remember { ai.pskcodx.ui.components.AppFocusCoordinator() }
                        val density = androidx.compose.ui.platform.LocalDensity.current
                        val imeInsets = androidx.compose.foundation.layout.WindowInsets.ime

                        var previousModeForFocus by remember { mutableStateOf(visibleMode) }
                        LaunchedEffect(visibleMode) {
                            val previous = previousModeForFocus
                            if (previous != visibleMode) {
                                val keyboardOpen = imeInsets.getBottom(density) > 0
                                previous?.let { focusCoordinator.onScreenLeaving(it, visibleMode != null && keyboardOpen) }
                                visibleMode?.let { focusCoordinator.onScreenEntering(it, keyboardOpen) }
                                previousModeForFocus = visibleMode
                            }
                        }

                        // Both navigation styles share activation, terminal prerequisites and history.
                        // Its Terminal needs a shell: SSH, server mode, or the local Linux tools (turned on here when
                        // installed but off); without any, it offers to install the Linux tools instead.
                        val switcherUseSsh by chatViewModel.useSshTerminal.collectAsState(initial = false)
                        val switcherToolsInstalled by chatViewModel.isLocalToolsInstalled.collectAsState(initial = false)
                        val switcherToolsEnabled by chatViewModel.isLocalToolsEnabled.collectAsState(initial = false)
                        var showSwitcherToolsInstall by remember { mutableStateOf(false) }
                        val openTerminalFromSwitcher: () -> Unit = {
                            val ready = switcherUseSsh ||
                                ai.pskcodx.data.preferences.AuthPreferences.currentRemoteMode ||
                                (switcherToolsInstalled && switcherToolsEnabled)
                            when {
                                ready -> {
                                    nav.open(AppViewMode.TERMINAL)
                                }
                                switcherToolsInstalled -> {
                                    chatViewModel.setLocalToolsEnabled(true)
                                    nav.open(AppViewMode.TERMINAL)
                                }
                                else -> showSwitcherToolsInstall = true
                            }
                        }
                        // A switcher Back follows the same caller without creating a new visit.
                        val switcherNavigateBack: () -> Unit = {
                            if (showPageOverview) showPageOverview = false
                            else if (history.hasCaller || history.top.isSettings) onBackPressedDispatcher.onBackPressed()
                        }
                        // A pill tap (overview mode): open the overview, picturing the shown page first; again closes it
                        fun toggleOverview(showAll: Boolean) {
                            if (showPageOverview) {
                                showPageOverview = false
                            } else {
                                allPages = showAll
                                ai.pskcodx.ui.components.PageSnapshots.capture(this@MainActivity, currentViewMode)
                                showPageOverview = true
                            }
                        }
                        val togglePageOverview: () -> Unit = { toggleOverview(false) }
                        // The two-finger shortcut follows the primary navigation style.
                        val currentTogglePageOverview by rememberUpdatedState<() -> Unit>({ toggleOverview(bottomNavigation.enabled) })
                        LaunchedEffect(Unit) { twoFingerTaps.collect { currentTogglePageOverview() } }
                        val openPageFromOverview: (String) -> Unit = { id ->
                            val mode = overviewPage(id)?.mode
                            if (mode != null && mode != history.activeMode) {
                                if (mode == AppViewMode.TERMINAL) openTerminalFromSwitcher()
                                else nav.open(mode)
                            }
                            showPageOverview = false
                        }
                        val bottomBar = rememberBottomBar(bottomNavigation, terminalPanes)
                        val pins = bottomNavigation.visiblePins(networkActive)
                        val chatPins = if (bottomNavigation.enabled) {
                            rememberChatPinActions(switcherPrefs, bottomNavigation.chats)
                        } else null
                        val openTab: (String) -> Unit = { id ->
                            val chat = bottomNavigation.chats[id]
                            when {
                                chat != null -> nav.selectHistoryChat(chat.id, chat.agent)
                                id == "chat" -> nav.openMainChatTab()
                                else -> openPageFromOverview(id)
                            }
                        }
                        val embeddedNavigation = if (bottomBar == null) null else EmbeddedNavigation(
                            bottomBar.height, pins, bottomNavigation, chatViewModel.currentConversation,
                            onOpen = openTab, onOverview = { toggleOverview(true) }
                        )
                        // The native views only need to leave TalkBack while covered.
                        val talkBackOn = ai.pskcodx.ui.components.LocalTalkBackOn.current
                        CompositionLocalProvider(
                            LocalChatPinActions provides chatPins,
                            LocalBottomBar provides bottomBar,
                            LocalBottomSpace provides (bottomBar?.space ?: 0.dp),
                            ai.pskcodx.ui.components.LocalAppFocusCoordinator provides focusCoordinator,
                            ai.pskcodx.ui.components.LocalNavigationGlass provides
                                ai.pskcodx.ui.components.rememberNavigationGlass(
                                    mode, showPageOverview || mode == null || (!bottomNavigation.showPills && (mode == AppViewMode.CHAT || bottomBar?.space == 0.dp)),
                                    surface = pageSurface
                                ),
                            // the page overview covers the pages: their native views (terminal, editor, WebView) leave TalkBack too
                            ai.pskcodx.ui.components.LocalCoveredForTalkBack provides ((showPageOverview || history.top.isSettings) && talkBackOn)
                        ) {
                            WindowContent(nav, chatViewModel, covered = showPageOverview) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                // Persistent Chat Screen (Never destroyed on toggle)
                                PaneBox(visibleMode == AppViewMode.CHAT,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .paneLayer(nav, AppViewMode.CHAT)
                                        // its drawing, for its picture in the page overview (without the floating pills over it)
                                        .pageSnapshotSource(AppViewMode.CHAT, pageOverviewInUse)
                                        // hidden or under the page overview: out of TalkBack's and the keyboard's reach (draws the same)
                                        .hiddenWhileOffscreen(visibleMode == AppViewMode.CHAT)
                                ) {
                                    // History search owns the keyboard. Keep the covered composer
                                    // at its resting height, including the tabs, until the drawer closes.
                                    val tabs = if (LocalBottomSpace.current > 0.dp || nav.drawer.open) embeddedNavigation else null
                                    CompositionLocalProvider(LocalEmbeddedNavigation provides tabs) {
                                        ChatScreen(
                                            viewModel = chatViewModel,
                                            windowVisible = visibleMode == AppViewMode.CHAT,
                                            onNavigateToIde = {
                                                nav.open(AppViewMode.IDE)
                                            },
                                            onNavigateToTerminal = {
                                                nav.open(AppViewMode.TERMINAL)
                                            },
                                            onNavigateToBrowser = {
                                                nav.open(AppViewMode.BROWSER)
                                            },
                                            onNavigateToNotes = {
                                                nav.open(AppViewMode.NOTES)
                                            },
                                            onNavigateToFiles = {
                                                nav.open(AppViewMode.FILES)
                                            },
                                            onBottomAreaTopChanged = { chatBottomAreaTop.value = it }
                                        )
                                    }
                                }

                                // Persistent IDE Screen (Retains open tabs, daemon connection & state)
                                PaneBox(visibleMode == AppViewMode.IDE,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .paneLayer(nav, AppViewMode.IDE)
                                        .then(if (bottomBar != null) Modifier.background(ideSurface)
                                            .windowInsetsPadding(bottomBar.ime) else Modifier)
                                        .padding(bottom = LocalBottomSpace.current)
                                        // its drawing, for its picture in the page overview (without the floating pills over it)
                                        .pageSnapshotSource(AppViewMode.IDE, pageOverviewInUse)
                                        // hidden or under the page overview: out of TalkBack's and the keyboard's reach (draws the same)
                                        .hiddenWhileOffscreen(visibleMode == AppViewMode.IDE)
                                ) {
                                    IdeScreen(
                                        viewModel = chatViewModel,
                                        isVisible = visibleMode == AppViewMode.IDE,
                                        onExecuteRunCommand = { cmd ->
                                            // Connect with terminal / chat execution
                                        },
                                        onNavigateToTerminal = {
                                            nav.open(AppViewMode.TERMINAL)
                                        },
                                        onNavigateToBrowser = {
                                            nav.open(AppViewMode.BROWSER)
                                        }
                                    )
                                }

                                // Persistent Terminal Screen (Retains terminal tmux sessions & state)
                                PaneBox(visibleMode == AppViewMode.TERMINAL,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .paneLayer(nav, AppViewMode.TERMINAL)
                                        .then(if (bottomBar != null) Modifier.background(ThemeTerminal.bg) else Modifier)
                                        .padding(bottom = LocalBottomSpace.current)
                                        // its drawing, for its picture in the page overview (without the floating pills over it)
                                        .pageSnapshotSource(AppViewMode.TERMINAL, pageOverviewInUse)
                                        // hidden or under the page overview: out of TalkBack's and the keyboard's reach (draws the same)
                                        .hiddenWhileOffscreen(visibleMode == AppViewMode.TERMINAL)
                                ) {
                                    if (currentViewMode == AppViewMode.TERMINAL || (hasEverOpenedTerminal && terminalSessions.isNotEmpty())) {
                                        ai.pskcodx.ui.components.LocalTerminalContent(
                                            onClose = { if (history.activeMode == AppViewMode.TERMINAL) nav.back(visitId) },
                                            isVisible = visibleMode == AppViewMode.TERMINAL
                                        )
                                    }
                                }

                                // Persistent Web Preview Browser Screen (Retains open tabs, WebViews, state & navigation)
                                PaneBox(visibleMode == AppViewMode.BROWSER,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .paneLayer(nav, AppViewMode.BROWSER)
                                        // its drawing, for its picture in the page overview (without the floating pills over it)
                                        .pageSnapshotSource(AppViewMode.BROWSER, pageOverviewInUse)
                                        // hidden or under the page overview: out of TalkBack's and the keyboard's reach (draws the same)
                                        .hiddenWhileOffscreen(visibleMode == AppViewMode.BROWSER)
                                ) {
                                    val tabs = if (LocalBottomSpace.current > 0.dp) embeddedNavigation else null
                                    CompositionLocalProvider(LocalEmbeddedNavigation provides tabs) {
                                        BrowserScreen(
                                            isVisible = visibleMode == AppViewMode.BROWSER,
                                            onClose = { if (history.activeMode == AppViewMode.BROWSER) nav.back(visitId) }
                                        )
                                    }
                                }

                                // Persistent Notes Screen (Notes & to-do lists; open note and scroll survive switching away)
                                PaneBox(visibleMode == AppViewMode.NOTES,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .paneLayer(nav, AppViewMode.NOTES)
                                        // its drawing, for its picture in the page overview (without the floating pills over it)
                                        .pageSnapshotSource(AppViewMode.NOTES, pageOverviewInUse)
                                        // hidden or under the page overview: out of TalkBack's and the keyboard's reach (draws the same)
                                        .hiddenWhileOffscreen(visibleMode == AppViewMode.NOTES)
                                ) {
                                    ai.pskcodx.ui.notes.NotesScreen(
                                        isVisible = visibleMode == AppViewMode.NOTES,
                                        onClose = { if (history.activeMode == AppViewMode.NOTES) nav.back(visitId) }
                                    )
                                }

                                // Persistent Files Screen (file explorer: folder, history and clipboard survive switching away)
                                var hasEverOpenedFiles by remember { mutableStateOf(false) }
                                if (currentViewMode == AppViewMode.FILES) hasEverOpenedFiles = true
                                PaneBox(visibleMode == AppViewMode.FILES,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .paneLayer(nav, AppViewMode.FILES)
                                        // its drawing, for its picture in the page overview (without the floating pills over it)
                                        .pageSnapshotSource(AppViewMode.FILES, pageOverviewInUse)
                                        // hidden or under the page overview: out of TalkBack's and the keyboard's reach (draws the same)
                                        .hiddenWhileOffscreen(visibleMode == AppViewMode.FILES)
                                ) {
                                    if (hasEverOpenedFiles) {
                                        ai.pskcodx.ui.files.FileExplorer(
                                            stateKey = "screen",
                                            // server / PC: a "This phone" tab too, to copy and move files between them
                                            allowPhoneTab = true,
                                            isVisible = visibleMode == AppViewMode.FILES,
                                            onClose = { if (history.activeMode == AppViewMode.FILES) nav.back(visitId) },
                                            onOpenedInIde = {
                                                nav.open(AppViewMode.IDE)
                                            },
                                            onOpenFolderInIde = { folder ->
                                                ai.pskcodx.data.files.IdeFileLauncher.openFolderAsProject(folder)
                                                chatViewModel.onProjectChanged(folder)
                                                nav.open(AppViewMode.IDE)
                                            },
                                            onProjectCreated = { proj ->
                                                ai.pskcodx.data.daemon.IdeDaemonManager.setActiveProject(proj)
                                                chatViewModel.onProjectChanged(proj.path)
                                                nav.open(AppViewMode.IDE)
                                            }
                                        )
                                    }
                                }

                                // Persistent Run Screen (a folder's commands and their live output; runs keep going on other screens)
                                var hasEverOpenedRun by remember { mutableStateOf(false) }
                                if (currentViewMode == AppViewMode.RUN) hasEverOpenedRun = true
                                LaunchedEffect(visibleMode) {
                                    ai.pskcodx.data.run.RunPanel.setVisible(visibleMode == AppViewMode.RUN)
                                }
                                // the chat header's Run icon, the IDE's "Open Run panel" and the bubble ask for it
                                LaunchedEffect(Unit) {
                                    ai.pskcodx.data.run.RunPanel.openRequests.collect {
                                        if (history.activeMode != AppViewMode.RUN) {
                                            nav.open(AppViewMode.RUN)
                                        }
                                    }
                                }
                                PaneBox(visibleMode == AppViewMode.RUN,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .paneLayer(nav, AppViewMode.RUN)
                                        .then(if (bottomBar != null) Modifier.background(runSurface) else Modifier)
                                        .padding(bottom = LocalBottomSpace.current)
                                        // its drawing, for its picture in the page overview (without the floating pills over it)
                                        .pageSnapshotSource(AppViewMode.RUN, pageOverviewInUse)
                                        // hidden or under the page overview: out of TalkBack's and the keyboard's reach (draws the same)
                                        .hiddenWhileOffscreen(visibleMode == AppViewMode.RUN)
                                ) {
                                    if (hasEverOpenedRun) {
                                        ai.pskcodx.ui.run.RunScreen(
                                            isVisible = visibleMode == AppViewMode.RUN,
                                            onClose = { if (history.activeMode == AppViewMode.RUN) nav.back(visitId) },
                                            onSendToChat = {
                                                nav.open(AppViewMode.CHAT)
                                            }
                                        )
                                    }
                                }

                                // Network Interceptor page: composed once opened, then kept (the list, filters and scroll stay); the
                                // capture bubble and the capture notification open it
                                var hasEverOpenedNetwork by remember { mutableStateOf(false) }
                                LaunchedEffect(networkActive) {
                                    if (!networkActive) {
                                        history.removeNetwork()
                                        hasEverOpenedNetwork = false
                                    }
                                }
                                if (currentViewMode == AppViewMode.NETWORK && networkActive) hasEverOpenedNetwork = true
                                val networkPageWanted by ai.pskcodx.ui.netcap.NetFloating.pageWanted.collectAsState()
                                LaunchedEffect(networkPageWanted) {
                                    if (networkPageWanted) {
                                        if (history.activeMode != AppViewMode.NETWORK && networkActive) {
                                            nav.open(AppViewMode.NETWORK)
                                        }
                                        ai.pskcodx.ui.netcap.NetFloating.pageShown()
                                    }
                                }
                                val networkScope = rememberCoroutineScope()
                                val openNetworkFileInIde: (String) -> Unit = { path ->
                                    networkScope.launch {
                                        val f = java.io.File(path)
                                        val textual = f.extension.lowercase() in setOf("json", "txt", "html", "xml", "js", "css", "http", "md", "csv", "svg")
                                        when (val r = ai.pskcodx.data.files.IdeFileLauncher.openLocal(path, f.name, f.length(), textual)) {
                                            is ai.pskcodx.data.files.IdeFileLauncher.Outcome.Opened -> {
                                                nav.open(AppViewMode.IDE)
                                            }
                                            is ai.pskcodx.data.files.IdeFileLauncher.Outcome.Failed -> showToast(r.message)
                                            is ai.pskcodx.data.files.IdeFileLauncher.Outcome.NeedsConfirm -> showToast(ai.pskcodx.i18n.L.netcap.ui.notTextFile)
                                        }
                                    }
                                }
                                val askAiFromNetwork: (String) -> Unit = { text ->
                                    ai.pskcodx.data.run.RunPanel.chatHandoff.value = text
                                    nav.open(AppViewMode.CHAT)
                                }
                                val openNetworkSettings: (Boolean) -> Unit = { cert ->
                                    if (cert) ai.pskcodx.ui.netcap.NetSettingsJump.toCert()
                                    nav.settings(SettingsSection.NETWORK_INTERCEPTOR)
                                }
                                // the separate Interceptor window asks for the IDE, the chat or Settings here
                                val handoff by ai.pskcodx.ui.netcap.NetHandoff.req.collectAsState()
                                LaunchedEffect(handoff) {
                                    when (val h = handoff ?: return@LaunchedEffect) {
                                        is ai.pskcodx.ui.netcap.NetHandoff.Req.Ide -> openNetworkFileInIde(h.path)
                                        is ai.pskcodx.ui.netcap.NetHandoff.Req.AskAi -> askAiFromNetwork(h.text)
                                        is ai.pskcodx.ui.netcap.NetHandoff.Req.Settings -> openNetworkSettings(h.cert)
                                    }
                                    ai.pskcodx.ui.netcap.NetHandoff.consume()
                                }
                                PaneBox(visibleMode == AppViewMode.NETWORK,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .paneLayer(nav, AppViewMode.NETWORK)
                                        .then(if (bottomBar != null) Modifier.background(AppColors.background) else Modifier)
                                        .padding(bottom = LocalBottomSpace.current)
                                        .pageSnapshotSource(AppViewMode.NETWORK, pageOverviewInUse)
                                        .hiddenWhileOffscreen(visibleMode == AppViewMode.NETWORK)
                                ) {
                                    if (hasEverOpenedNetwork) {
                                        ai.pskcodx.ui.netcap.NetworkScreen(
                                            isVisible = visibleMode == AppViewMode.NETWORK,
                                            onClose = { if (history.activeMode == AppViewMode.NETWORK) nav.back(visitId) },
                                            onOpenInIde = openNetworkFileInIde,
                                            onAskAi = askAiFromNetwork,
                                            onOpenSettings = openNetworkSettings,
                                            onMinimize = { explicit ->
                                                ai.pskcodx.ui.netcap.NetFloating.minimize(this@MainActivity, ai.pskcodx.ui.netcap.NetHostKind.MAIN, explicit)
                                            }
                                        )
                                    }
                                }

                                val teamsWanted by ai.pskcodx.ui.teams.TeamsNav.request.collectAsState()
                                LaunchedEffect(teamsWanted) {
                                    val target = teamsWanted ?: return@LaunchedEffect
                                    if (ai.pskcodx.ui.teams.TeamsNav.consume(target)) nav.open(AppViewMode.TEAMS, teams = target)
                                }
                                val teamsVisit = history.teamsVisit
                                val teamStates = androidx.compose.runtime.saveable.rememberSaveableStateHolder()
                                PaneBox(visibleMode == AppViewMode.TEAMS,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .paneLayer(nav, AppViewMode.TEAMS)
                                        .pageSnapshotSource(AppViewMode.TEAMS, pageOverviewInUse)
                                        .hiddenWhileOffscreen(visibleMode == AppViewMode.TEAMS)
                                ) {
                                    if (teamsVisit != null) teamStates.SaveableStateProvider(teamsVisit.id) {
                                        DisposableEffect(teamsVisit.id) {
                                            onDispose {
                                                if (history.stack.none { it.id == teamsVisit.id }) teamStates.removeState(teamsVisit.id)
                                            }
                                        }
                                        ai.pskcodx.ui.teams.TeamsScreen(
                                            vm = chatViewModel,
                                            visit = teamsVisit,
                                            isVisible = visibleMode == AppViewMode.TEAMS,
                                            onClose = { nav.back(teamsVisit.id) },
                                            onShowChat = { target ->
                                                if (nav.visitId == teamsVisit.id) nav.open(AppViewMode.CHAT, chat = target)
                                            }
                                        )
                                    }
                                }

                                // Private Space (passwords, keys, private notes): composed only while it is the page shown, so nothing of
                                // it exists off screen, and never pictured for the page overview (PageSnapshots skips it)
                                if (history.activeMode == AppViewMode.PRIVATE_SPACE) {
                                    // under the page overview: out of TalkBack's and the keyboard's reach
                                    PaneBox(!showPageOverview, Modifier.fillMaxSize()
                                        .background(pageSurface)
                                        .padding(bottom = LocalBottomSpace.current)
                                        .hiddenWhileOffscreen(!showPageOverview)) {
                                        ai.pskcodx.ui.privatespace.PrivateSpaceScreen(
                                            onClose = { if (history.activeMode == AppViewMode.PRIVATE_SPACE) nav.back(visitId) }
                                        )
                                    }
                                }

                                // Settings owns the whole viewport, including search, forms and previews.
                                CompositionLocalProvider(LocalBottomBar provides null, LocalBottomSpace provides 0.dp) {
                                    WindowSettingsLayer(chatViewModel, covered = showPageOverview)
                                }

                                // Chat and Browser measure the tabs inside their own footers.
                                if (bottomBar != null && mode != null && mode != AppViewMode.CHAT && mode != AppViewMode.BROWSER) {
                                    ai.pskcodx.theme.EtaSurface(scheme) {
                                        BottomNavigationBar(
                                            config = bottomNavigation,
                                            pins = pins,
                                            active = history.activeMode,
                                            covered = showPageOverview,
                                            surface = pageSurface,
                                            onOpen = openTab,
                                            onOverview = { toggleOverview(true) }
                                        )
                                    }
                                }
                                val pageOverviewScope = rememberCoroutineScope()
                                ai.pskcodx.ui.components.PageOverview(
                                    visible = showPageOverview,
                                    currentViewMode = history.activeMode,
                                    items = if (allPages) bottomNavigation.overview.filter { networkActive || it != "network" }
                                        else floatingSwitcherItems,
                                    layout = pageOverviewLayout,
                                    chatWorking = chatViewModel.isStreaming,
                                    chatConversation = chatViewModel.currentConversation,
                                    onOpenPage = openPageFromOverview,
                                    onLayoutChange = { layout ->
                                        pageOverviewScope.launch { switcherPrefs.savePageOverviewLayout(layout) }
                                    },
                                    // Reordering all pages must never unhide a user's hidden pill destinations.
                                    onReorder = { order ->
                                        if (allPages) lifecycleScope.launch {
                                            switcherPrefs.editBottomNavigation { it.withOverviewOrder(order) }
                                        } else chatViewModel.setFloatingSwitcherItems(order)
                                    },
                                    onDismiss = { showPageOverview = false },
                                    keepScroll = pageOverviewKeepScroll
                                )
                                if (bottomNavigation.showPills && mode != null) ai.pskcodx.ui.components.FloatingSwitcherWidget(
                                    currentViewMode = history.activeMode,
                                    orientation = floatingSwitcherOrientation,
                                    items = floatingSwitcherItems,
                                    autoCollapseTimeoutSec = floatingSwitcherAutoCollapseSec,
                                    savedPosXRatio = floatingSwitcherPosX,
                                    savedPosYRatio = floatingSwitcherPosY,
                                    handleIcon = floatingSwitcherHandleIcon,
                                    appearance = switcherAppearance,
                                    tapOpensOverview = switcherTapOpensOverview,
                                    onOpenOverview = togglePageOverview,
                                    positionLocked = switcherLocked,
                                    onPositionLockedChange = { locked ->
                                        lifecycleScope.launch { switcherPrefs.saveFloatingSwitcherLocked(locked) }
                                    },
                                    edgeHandleStyle = switcherEdgeHandle,
                                    showLockButtonInPanel = switcherShowLockButton,
                                    longPressLockEnabled = switcherLongPressLock,
                                    longPressLockMs = switcherLongPressLockMs,
                                    // the chat stays composed (moved off-screen) under other screens: use it only when shown
                                    bottomAreaTopPx = {
                                        if (visibleMode == AppViewMode.CHAT && switcherKeepAboveInput) chatBottomAreaTop.value else null
                                    },
                                    onNavigateToChat = {
                                        nav.open(AppViewMode.CHAT)
                                    },
                                    onNavigateToIde = {
                                        nav.open(AppViewMode.IDE)
                                    },
                                    onNavigateToBrowser = {
                                        nav.open(AppViewMode.BROWSER)
                                    },
                                    onNavigateToTerminal = openTerminalFromSwitcher,
                                    onNavigateToNotes = {
                                        nav.open(AppViewMode.NOTES)
                                    },
                                    onNavigateToFiles = {
                                        nav.open(AppViewMode.FILES)
                                    },
                                    onNavigateToRun = {
                                        nav.open(AppViewMode.RUN)
                                    },
                                    onNavigateToPrivateSpace = {
                                        nav.open(AppViewMode.PRIVATE_SPACE)
                                    },
                                    onNavigateToNetwork = {
                                        nav.open(AppViewMode.NETWORK)
                                    },
                                    onNavigateToTeams = {
                                        nav.open(AppViewMode.TEAMS)
                                    },
                                    onNavigateBack = switcherNavigateBack,
                                    onPositionSaved = { x, y ->
                                        chatViewModel.saveFloatingSwitcherPosition(x, y)
                                    },
                                    onOrientationChange = { chatViewModel.setFloatingSwitcherOrientation(it) }
                                )
                                // The overview pill: a second pill that only opens the page overview (Settings → Appearance)
                                if (bottomNavigation.showPills && mode != null && overviewPillEnabled) {
                                    val overviewPillScope = rememberCoroutineScope()
                                    ai.pskcodx.ui.components.FloatingSwitcherWidget(
                                        currentViewMode = history.activeMode,
                                        orientation = floatingSwitcherOrientation,
                                        items = floatingSwitcherItems,
                                        autoCollapseTimeoutSec = 0,
                                        savedPosXRatio = overviewPillPosX,
                                        savedPosYRatio = overviewPillPosY,
                                        handleIconOverride = ai.pskcodx.ui.components.PageOverviewPillIcon,
                                        appearance = ai.pskcodx.data.preferences.SwitcherAppearance(pillScale = overviewPillScale),
                                        tapOpensOverview = true,
                                        onOpenOverview = togglePageOverview,
                                        positionLocked = switcherLocked,
                                        onPositionLockedChange = { locked ->
                                            lifecycleScope.launch { switcherPrefs.saveFloatingSwitcherLocked(locked) }
                                        },
                                        longPressLockEnabled = switcherLongPressLock,
                                        longPressLockMs = switcherLongPressLockMs,
                                        bottomAreaTopPx = {
                                            if (visibleMode == AppViewMode.CHAT && switcherKeepAboveInput) chatBottomAreaTop.value else null
                                        },
                                        // it never opens the icon panel
                                        onNavigateToChat = {},
                                        onNavigateToIde = {},
                                        onNavigateToBrowser = {},
                                        onNavigateToTerminal = {},
                                        onNavigateBack = switcherNavigateBack,
                                        onPositionSaved = { x, y ->
                                            overviewPillScope.launch { switcherPrefs.saveOverviewPillPosition(x, y) }
                                        }
                                    )
                                }
                                if (showSwitcherToolsInstall) {
                                    ai.pskcodx.ui.settings.LocalToolsInstallDialog(
                                        authPreferences = chatViewModel.authPreferences,
                                        onOpenTerminal = {
                                            showSwitcherToolsInstall = false
                                            nav.open(AppViewMode.TERMINAL)
                                        },
                                        onDismiss = { showSwitcherToolsInstall = false }
                                    )
                                }

                                // Commands running: the screen stays on, and on other screens a bubble shows them (tap → Run)
                                ai.pskcodx.ui.run.RunBubbleHost(isRunScreen = visibleMode == AppViewMode.RUN)

                                // the built-in video player, full screen (from chat videos, tapped paths and Files)
                                ai.pskcodx.ui.components.FullscreenVideoHost()

                                // Files shared or opened from other apps: ask what to do (open in the editor, save to a folder)
                                val incomingFiles by ai.pskcodx.data.files.IncomingShare.pending.collectAsState()
                                val shareScope = rememberCoroutineScope()
                                incomingFiles?.let { items ->
                                    ai.pskcodx.ui.files.IncomingShareDialog(
                                        items = items,
                                        vm = chatViewModel,
                                        onChat = { agent, chat, prompt, selected ->
                                            if (agent in chatViewModel.enabledAgents.value && chatViewModel.sharedDraft.value == null) {
                                                if (chat == null) {
                                                    nav.rememberMainChat()
                                                    nav.open(AppViewMode.CHAT)
                                                    nav.drawer.closeForChat()
                                                    ai.pskcodx.ui.teams.TeamsNav.closeMainChat()
                                                    chatViewModel.startNewChat(agent)
                                                } else {
                                                    nav.selectHistoryChat(chat.id, agent)
                                                }
                                                val id = chat?.id ?: chatViewModel.currentConversation.value?.takeIf { it.agent == agent }?.id
                                                if (id != null) {
                                                    chatViewModel.stageShare(agent, id, selected, prompt)
                                                    ai.pskcodx.data.files.IncomingShare.clearIf(items)
                                                }
                                            } else ai.pskcodx.ui.components.AppToastHelper.showToast(L.capture.chatUnavailable, ai.pskcodx.ui.components.ChatToastType.INFO)
                                        },
                                        onOpenInEditor = { item -> openIncomingInEditor(item) },
                                        onPreviewMarkdown = { item -> item.uri?.let { chatViewModel.loadMarkdownFromUri(context, it) } },
                                        onOpenSavedInIde = { path, name, size ->
                                            shareScope.launch {
                                                when (val r = ai.pskcodx.data.files.IdeFileLauncher.open(path, name, size)) {
                                                    is ai.pskcodx.data.files.IdeFileLauncher.Outcome.Opened -> {
                                                        nav.open(AppViewMode.IDE)
                                                    }
                                                    is ai.pskcodx.data.files.IdeFileLauncher.Outcome.Failed ->
                                                        ai.pskcodx.ui.components.AppToastHelper.showToast(r.message, ai.pskcodx.ui.components.ChatToastType.ERROR)
                                                    is ai.pskcodx.data.files.IdeFileLauncher.Outcome.NeedsConfirm -> {
                                                        ai.pskcodx.data.files.ExplorerNav.open("screen", path.substringBeforeLast('/'))
                                                        nav.open(AppViewMode.FILES)
                                                    }
                                                }
                                            }
                                        },
                                        onShowInFiles = { folder ->
                                            ai.pskcodx.data.files.ExplorerNav.open("screen", folder)
                                            nav.open(AppViewMode.FILES)
                                        },
                                        onDismiss = { ai.pskcodx.data.files.IncomingShare.clear() }
                                    )
                                }

                                // Floating Video Player Overlay for active background/in-app playback controls
                                ai.pskcodx.ui.components.FloatingVideoPlayerOverlay()
                                ai.pskcodx.ui.components.AudioOverlay()
                                ai.pskcodx.ui.components.VoiceNoteLibrary()
                                ai.pskcodx.ui.components.OutboxHost(chatViewModel) { key ->
                                    nav.selectHistoryChat(key.chat, key.agent)
                                }
                                ai.pskcodx.ui.chat.PresetHost(chatViewModel) {
                                    nav.open(AppViewMode.CHAT)
                                    nav.drawer.closeForChat()
                                    ai.pskcodx.ui.teams.TeamsNav.closeMainChat()
                                }

                                // Jarvis: voice orb (only when Jarvis is turned on in Settings)
                                ai.pskcodx.ui.jarvis.JarvisOverlay()

                                // questions only the user may answer (Jarvis' looser approval modes, the AI reply language…)
                                ai.pskcodx.ui.components.UserConfirmHost()
                                // "Add to home screen" anywhere: the icon dialog first (Settings, chats, browser, mini apps)
                                ai.pskcodx.ui.homescreen.ShortcutIconHost(fallback = true)

                                // Real-time floating live diagnostics overlay (JVM Threads, OkHttp queues, connections, lag)
                                if (isFloatingDiagnosticsEnabled) {
                                    ai.pskcodx.ui.components.FloatingDiagnosticsOverlay(
                                        onDismiss = {
                                            chatViewModel.setFloatingDiagnosticsEnabled(false)
                                        }
                                    )
                                }

                                // Developer options → CPU & processes (nothing at all while it is off)
                                if (ai.pskcodx.data.debug.PerfMeter.enabled) {
                                    ai.pskcodx.ui.components.PerfMeterOverlay()
                                }

                                // Floating Network Inspector Bubble (In-app draggable bubble across all screens)
                                if (isNetworkInspectorEnabled && isFloatingNetworkInspectorEnabled) {
                                    ai.pskcodx.ui.components.FloatingNetworkInspectorBubble(
                                        onClick = { showNetworkInspectorDialog = true }
                                    )
                                }

                                // The floating pet (Gemmy and friends: drag/fling, tap, double-tap, long-press menu; reacts to the
                                // agent working). Shown after its one-time intro was answered and while on in Settings → Pets.
                                ai.pskcodx.ui.components.PetOverlay(
                                    prefs = chatViewModel.authPreferences,
                                    agentWorking = chatViewModel.isCurrentChatActivelyRunning,
                                    onOpenSettings = {
                                        nav.settings(SettingsSection.PETS)
                                    }
                                )

                                // another chat needs you or has finished: a small banner at the top
                                ai.pskcodx.ui.attention.AttentionBanner()

                                // the "Is PRIYO CODEX being good to you?" ask (Settings → Donate): after a reply finishes, days
                                // into using the app, at most twice in all; nothing at start-up
                                ai.pskcodx.ui.donate.DonateAskHost(
                                    prefs = chatViewModel.authPreferences,
                                    working = chatViewModel.isCurrentChatActivelyRunning
                                )

                                // Global Network Inspector Dialog
                                if (showNetworkInspectorDialog) {
                                    ai.pskcodx.ui.components.NetworkInspectorDialog(
                                        onDismiss = { showNetworkInspectorDialog = false }
                                    )
                                }

                                // The start-up notices, one at a time, a moment apart, never over another dialog (and never during
                                // the first setup, which is on screen instead): the app's update, beta updates turned off, the
                                // settings file rebuilt, the community language's update, then the ones for people who used the
                                // app before the setup existed: the security review and the Terminal icon. Termux updates come last.
                                // StartupGate holds the agy update question and menu tip until the queue is quiet.
                                val noticeScope = rememberCoroutineScope()
                                val prefsForNotices = chatViewModel.authPreferences
                                val linuxPeriod = dueTermuxUpdatePeriod(prefsForNotices)
                                var answeredPeriod by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf<Long?>(null) }
                                val linuxDue = linuxPeriod != null && linuxPeriod != answeredPeriod
                                val linuxUpdate by TermuxSystemUpdate.state.collectAsState()
                                var updateView by LocalUpdateView.current
                                val securityReviewDone by prefsForNotices.hasCompletedSecurityReview.collectAsState(initial = true)
                                val launcherQuestionDone by prefsForNotices.hasSeenTerminalLauncherOnboarding.collectAsState(initial = true)
                                val savedLauncherStyle by prefsForNotices.terminalLauncherStyle.collectAsState(
                                    initial = ai.pskcodx.data.preferences.TerminalLauncherManager.STYLE_ANTITERM
                                )
                                val gemmyIntroDone by prefsForNotices.hasSeenGemmyIntro.collectAsState(initial = true)
                                // "Meet Gemmy" isn't asked after the setup any more (new users pick it on the setup's "Make it
                                // yours" page). Someone from before who never answered it never saw Gemmy: it is marked as
                                // answered with Gemmy off, so Settings → Pets' switch works for them (the pet needs both).
                                LaunchedEffect(setupDone, gemmyIntroDone) {
                                    if (setupDone && !gemmyIntroDone) {
                                        prefsForNotices.setGemmyEnabled(false)
                                        prefsForNotices.setHasSeenGemmyIntro(true)
                                    }
                                }
                                // answered now (their saved flag follows a moment later)
                                var answeredNotices by remember { mutableStateOf(emptySet<String>()) }
                                val otherDialogOpen = showNetworkInspectorDialog || showSwitcherToolsInstall ||
                                    incomingFiles != null || updateView == UpdateView.EXPANDED
                                val dueNotice: String? = when {
                                    !appUpdateCheckDone -> null
                                    pendingUpdateInfo != null -> "update"
                                    showBetaOffNotice -> "beta_off"
                                    settingsResetNotice -> "settings_reset"
                                    languageUpdateOffer != null -> "language"
                                    publicPane && analyticsState?.loading == false &&
                                        analyticsState.record.consent == ai.pskcodx.analytics.Consent.UNDECIDED -> "analytics"
                                    !securityReviewDone && "security" !in answeredNotices -> "security"
                                    !launcherQuestionDone && "terminal_icon" !in answeredNotices -> "terminal_icon"
                                    linuxDue && !linuxUpdate.running -> "termux_update"
                                    else -> null
                                }
                                var shownNotice by remember { mutableStateOf<String?>(null) }
                                LaunchedEffect(dueNotice, otherDialogOpen) {
                                    if (dueNotice == null || otherDialogOpen) {
                                        shownNotice = null
                                        return@LaunchedEffect
                                    }
                                    if (shownNotice != dueNotice) {
                                        // a calm moment first (and after the one before closed: not the same dialog coming back)
                                        shownNotice = null
                                        kotlinx.coroutines.delay(if (dueNotice == "update") 300 else 700)
                                        shownNotice = dueNotice
                                    }
                                }
                                SideEffect {
                                    ai.pskcodx.ui.onboarding.StartupGate.set(appUpdateCheckDone && dueNotice == null && shownNotice == null && !otherDialogOpen)
                                }
                                ai.pskcodx.ui.settings.AgentUpdateHost(chatViewModel)
                                when (shownNotice) {
                                    "termux_update" -> if (linuxDue && !linuxUpdate.running && !otherDialogOpen) {
                                        TermuxUpdatePrompt(
                                            prefsForNotices, reminder = true,
                                            onStart = {
                                                answeredPeriod = linuxPeriod
                                                TermuxSystemUpdate.start(applicationContext, prefsForNotices)
                                                updateView = UpdateView.EXPANDED
                                            },
                                            onDismiss = { answeredPeriod = linuxPeriod }
                                        )
                                    }
                                    "update" -> pendingUpdateInfo?.let { updateInfo ->
                                        ai.pskcodx.ui.updater.AppUpdateDialog(
                                            updateInfo = updateInfo,
                                            onDismiss = { pendingUpdateInfo = null }
                                        )
                                    }
                                    // beta updates turned off by this stable version (once)
                                    "beta_off" -> ai.pskcodx.ui.updater.BetaOffNoticeDialog(onDismiss = {
                                        ai.pskcodx.data.updater.BetaUpdates.offNoticeShown(this@MainActivity)
                                        showBetaOffNotice = false
                                    })
                                    // the settings file was damaged and rebuilt (once)
                                    "settings_reset" -> ai.pskcodx.ui.components.SettingsResetNoticeDialog(onDismiss = {
                                        prefsForNotices.dismissSettingsResetNotice()
                                    })
                                    // a newer version of the community language on screen
                                    "language" -> languageUpdateOffer?.let { offer ->
                                        ai.pskcodx.ui.updater.LanguageUpdateDialog(
                                            offer = offer,
                                            onNotNow = { ai.pskcodx.i18n.LanguageUpdateCheck.notNow(this@MainActivity) },
                                            onDone = { ai.pskcodx.i18n.LanguageUpdateCheck.clear() }
                                        )
                                    }
                                    "analytics" -> if (analytics != null && dueNotice == "analytics") {
                                        ai.pskcodx.ui.onboarding.AnalyticsNotice(analytics)
                                    }
                                    "security" -> ai.pskcodx.ui.onboarding.SecurityReviewDialog(
                                        onComplete = {
                                            answeredNotices = answeredNotices + "security"
                                            noticeScope.launch { prefsForNotices.setHasCompletedSecurityReview(true) }
                                        }
                                    )
                                    // the separate Terminal icon became opt-in: asked again once, "hidden" preselected
                                    "terminal_icon" -> ai.pskcodx.ui.onboarding.TerminalLauncherOnboardingDialog(
                                        initialEnabled = remember { ai.pskcodx.data.preferences.TerminalLauncherManager.isLauncherEnabled(this@MainActivity) },
                                        initialStyle = remember(savedLauncherStyle) {
                                            ai.pskcodx.data.preferences.TerminalLauncherManager.getLauncherStyle(this@MainActivity, savedLauncherStyle)
                                        },
                                        onConfirm = { enabled, style ->
                                            answeredNotices = answeredNotices + "terminal_icon"
                                            noticeScope.launch {
                                                prefsForNotices.setTerminalLauncherEnabled(enabled)
                                                prefsForNotices.setTerminalLauncherStyle(style)
                                                prefsForNotices.setHasSeenTerminalLauncherOnboarding(true)
                                                ai.pskcodx.data.preferences.TerminalLauncherManager.applyLauncherSetting(this@MainActivity, enabled, style)
                                            }
                                        },
                                        onDismiss = {
                                            answeredNotices = answeredNotices + "terminal_icon"
                                            noticeScope.launch { prefsForNotices.setHasSeenTerminalLauncherOnboarding(true) }
                                        }
                                    )
                                    else -> Unit
                                }
                            }
                            }
                        }
                    }
                    }
                    ai.pskcodx.ui.vscreen.VScreenOverlay()
                }
            }
            }
        }
        // Guards Android's copy/paste bar bug (crash in LocalFloatingToolbarPopup), see SafeActionModeLayout
        ai.pskcodx.ui.components.SafeActionModeLayout.wrapContent(this)
    }


    // A view the app does not own (e.g. one the system puts in the window) can leave state that
    // cannot be read back on recreate; drop the old view state instead of crashing. Compose
    // rememberSaveable state is restored separately (SavedStateRegistry), so it is not lost.
    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        try {
            super.onRestoreInstanceState(savedInstanceState)
        } catch (e: RuntimeException) {
            android.util.Log.w("MainActivity", "Skipped restoring view state", e)
        }
    }

    override fun onStart() {
        super.onStart()
        if (mainReady) ai.pskcodx.data.local.LocalServerManager.onChatVisible(applicationContext)
    }

    override fun onResume() {
        super.onResume()
        if (!mainReady) return
        instanceRef = java.lang.ref.WeakReference(this)
        // the app text size was changed in the floating chat's Settings: start again with it
        if (ai.pskcodx.theme.AppFontScale.read(this) != appFontScaleSaved) {
            recreate()
            return
        }
        ai.pskcodx.data.service.PskCodexService.startForChatScreen(this)
        // the chroot's DNS: a network switch the callback missed while PRIYO CODEX was in the background (no root call when unchanged)
        val chroot = ai.pskcodx.data.local.chroot.ChrootManager
        if (chroot.isActiveNow()) chroot.scope.launch { chroot.refreshDns(applicationContext) }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (!mainReady) {
            // A launcher tap must not discard a pending file or share request.
            if (intent.action != Intent.ACTION_MAIN) setIntent(intent)
            return
        }
        handleIncomingFileIntent(intent)
        handleJarvisIntent(intent)
        handleVoiceCallIntent(intent)
        // the capture notification's tap: the Network page (also on a cold start, through the first page shown)
        if (ai.pskcodx.ui.netcap.NetFloating.handleIntent(intent)) chatViewModel.requestViewMode("NETWORK")
        if (ai.pskcodx.data.media.YouTubeMediaSessionManager.handleNotificationIntent(intent)) chatViewModel.requestViewMode("BROWSER")
        ai.pskcodx.data.homescreen.HomeRouter.handle(this, chatViewModel, intent)
    }

    /**
     * One time after the update that made the separate terminal icon opt-in: if the icon is on (most users only got it by
     * confirming the old first-launch dialog, which had it preselected), switch it off and show that dialog again with
     * "hidden" preselected, so people who really use it can turn it back on with one tap.
     */
    private fun resetTerminalLauncherOnce() {
        val prefs = chatViewModel.authPreferences
        if (!prefs.takeTerminalLauncherResetSync()) return
        val launcher = ai.pskcodx.data.preferences.TerminalLauncherManager
        if (!launcher.isLauncherEnabled(this)) return
        val previousStyle = launcher.getLauncherStyle(this)
        launcher.applyLauncherSetting(this, enabled = false, style = previousStyle)
        lifecycleScope.launch {
            prefs.setTerminalLauncherStyle(previousStyle)
            prefs.setTerminalLauncherEnabled(false)
            prefs.setHasSeenTerminalLauncherOnboarding(false)
        }
    }

    private var pendingJarvisTalk = false

    /** Only a signed request can start the microphone on this exported screen. */
    private fun handleJarvisIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(ai.pskcodx.data.jarvis.JarvisTileService.EXTRA_TALK, false) != true) return
        intent.removeExtra(ai.pskcodx.data.jarvis.JarvisTileService.EXTRA_TALK)
        if (!ai.pskcodx.data.security.AppIntentKey.isTrusted(this, intent, ai.pskcodx.data.security.AppIntentKey.JARVIS_TALK)) return
        pendingJarvisTalk = true
        if (lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.RESUMED)) resumeJarvisTalk()
    }

    /** Consume once on resume, after Jarvis attaches, even on a slow cold start. */
    private fun resumeJarvisTalk() {
        if (!pendingJarvisTalk) return
        pendingJarvisTalk = false
        ai.pskcodx.data.jarvis.JarvisLauncher.launch(this, inApp = true)
    }

    /** The Voice call tile or shortcut opened the app: the chat screen starts the call once the server is up (signed only). */
    private fun handleVoiceCallIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(ai.pskcodx.data.voice.VoiceCallLauncher.EXTRA_START_CALL, false) != true) return
        intent.removeExtra(ai.pskcodx.data.voice.VoiceCallLauncher.EXTRA_START_CALL)
        if (!ai.pskcodx.data.security.AppIntentKey.isTrusted(this, intent, ai.pskcodx.data.security.AppIntentKey.VOICE_CALL)) return
        ai.pskcodx.data.voice.VoiceCallLauncher.requestStart()
    }

    private var incomingFileJob: kotlinx.coroutines.Job? = null

    /**
     * Files opened with or shared to PRIYO CODEX. Shared conversations (.pskcodx) import directly; everything else (one file,
     * many files, or plain text / code) asks first: open in the code editor, preview, or save to a folder.
     */
    private fun handleIncomingFileIntent(intent: Intent?) {
        if (intent == null) return
        val action = intent.action
        if (action != Intent.ACTION_VIEW && action != Intent.ACTION_SEND && action != Intent.ACTION_SEND_MULTIPLE) return
        val share = ai.pskcodx.data.files.IncomingShare
        // links (OAuth callbacks, web pages) are not files
        val fileUris = share.urisOf(intent).filter { it.scheme == "content" || it.scheme == "file" }
        // another app can't make PRIYO CODEX open PRIYO CODEX's own private files (logins, keys, settings) for it
        val uris = fileUris.filter { ai.pskcodx.data.files.IncomingUriGuard.allowed(this, intent, it) }
        if (uris.size < fileUris.size) ai.pskcodx.data.files.IncomingUriGuard.toastRefused(this)
        if (fileUris.isNotEmpty() && uris.isEmpty()) return
        incomingFileJob?.cancel()
        if (uris.isEmpty()) {
            if (action == Intent.ACTION_SEND) {
                val text = intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString()
                if (!text.isNullOrBlank()) share.offer(listOf(share.textItem(text, intent.getStringExtra(Intent.EXTRA_SUBJECT))))
            }
            return
        }
        incomingFileJob = lifecycleScope.launch {
            val items = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                uris.map { share.describe(this@MainActivity, it, intent.type) }
            }
            if (items.size == 1) {
                val item = items.first()
                val lower = item.name.lowercase()
                if (lower.endsWith(".pskcodx")) {
                    chatViewModel.loadSharedConversationFromUri(this@MainActivity, item.uri!!, item.name)
                    return@launch
                }
                // a mini app package opened with / shared to "PRIYO CODEX" instead of "Mini app installer": install it
                if (lower.endsWith(".agapp") || intent.type == ai.pskcodx.data.miniapps.MiniAppSigning.MIME) {
                    val install = Intent(this@MainActivity, ai.pskcodx.ui.miniapps.MiniAppInstallActivity::class.java).setAction(Intent.ACTION_VIEW)
                        .setDataAndType(item.uri, ai.pskcodx.data.miniapps.MiniAppSigning.MIME).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    // a private uri got here only from PRIYO CODEX itself (checked above): the installer may open it too
                    if (ai.pskcodx.data.files.IncomingUriGuard.isPskCodexPrivate(this@MainActivity, item.uri!!)) ai.pskcodx.data.files.IncomingUriGuard.signOwn(this@MainActivity, install)
                    startActivity(install)
                    return@launch
                }
                // exported trajectories can arrive without the .pskcodx name: peek at the header
                val kind = item.kind
                if (kind == ai.pskcodx.data.files.FileKind.DATA || kind == ai.pskcodx.data.files.FileKind.TEXT ||
                    kind == ai.pskcodx.data.files.FileKind.BINARY
                ) {
                    val header = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        runCatching {
                            contentResolver.openInputStream(item.uri!!)?.bufferedReader(Charsets.UTF_8)?.use {
                                val chars = CharArray(150)
                                val read = it.read(chars, 0, chars.size)
                                if (read > 0) String(chars, 0, read) else ""
                            }.orEmpty()
                        }.getOrDefault("")
                    }
                    if (header.contains("\"pskcodx_trajectory\"")) {
                        chatViewModel.loadSharedConversationFromUri(this@MainActivity, item.uri!!, item.name)
                        return@launch
                    }
                }
            }
            val caption = intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString()?.takeIf { it.isNotBlank() && action != Intent.ACTION_VIEW }
            share.offer(if (caption == null) items else items + share.textItem(caption, null))
        }
    }

    /** "Open in code editor" from the share dialog. */
    private fun openIncomingInEditor(item: ai.pskcodx.data.files.IncomingItem) {
        val uri = item.uri
        when {
            item.text != null -> {
                ai.pskcodx.data.daemon.IdeDaemonManager.openOrSelectTab(
                    path = "shared-text:${System.currentTimeMillis()}/${item.name}",
                    name = item.name,
                    content = item.text,
                    isExternal = true
                )
                chatViewModel.requestViewMode("IDE")
            }
            // the IDE's image viewer reads a file path: keep a private copy for it
            item.kind == ai.pskcodx.data.files.FileKind.IMAGE && uri != null -> lifecycleScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                try {
                    val dir = java.io.File(cacheDir, "shared_open").apply { mkdirs() }
                    val dest = java.io.File(dir, item.name)
                    contentResolver.openInputStream(uri)?.use { input -> dest.outputStream().use { input.copyTo(it) } }
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                        ai.pskcodx.data.daemon.IdeDaemonManager.openOrSelectTab(dest.absolutePath, item.name, "")
                        chatViewModel.requestViewMode("IDE")
                    }
                } catch (e: Exception) {
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                        ai.pskcodx.ui.components.AppToastHelper.showToast(L.app.mainActivity.couldNotOpenName(item.name), ai.pskcodx.ui.components.ChatToastType.ERROR)
                    }
                }
            }
            uri != null -> chatViewModel.openFileInIdeDirectly(this, uri)
        }
    }
}
