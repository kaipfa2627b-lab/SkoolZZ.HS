package com.example

import android.app.admin.DevicePolicyManager
import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.SkoolzzDomainRules
import com.example.ui.AppSection
import com.example.ui.SkoolzzViewModel
import com.example.ui.components.AllAppsLauncherOverlay
import com.example.ui.components.DraggableMiniWindow
import com.example.ui.components.SkoolzzGlassBottomDock
import com.example.ui.components.SkoolzzLeftDrawer
import com.example.ui.components.SkoolzzPermanentSidebar
import com.example.kiosk.KioskSystemRightsHelper
import com.example.ui.components.SkoolzzStatusBar
import com.example.ui.components.SmokeAtmosphereBackground
import com.example.ui.components.SubpageGlassSheet
import com.example.ui.screens.CeLernordnerScreen
import com.example.ui.screens.CentralSearchOverlay
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DeviceSyncScreen
import com.example.ui.screens.DocsCollegeBlockScreen
import com.example.ui.screens.FachbuchScreen
import com.example.ui.screens.NpcBackgroundOverlay
import com.example.ui.screens.OnboardingSetupOverlay
import com.example.ui.screens.PinLockOverlay
import com.example.ui.screens.PresentationsScreen
import com.example.ui.screens.ScannerScreen
import com.example.ui.screens.SchoolModeScreen
import com.example.ui.screens.SessionReauthOverlay
import com.example.ui.screens.SettingsPrivacyScreen
import com.example.ui.screens.TimetableBreakScreen
import com.example.ui.theme.SkoolzzTheme
import kotlinx.coroutines.delay

class MainActivity : FragmentActivity() {

    private val viewModel: SkoolzzViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        com.example.util.configureAppCheck(this, intent)
        com.example.kiosk.AppRecoveryManager.installCrashRecovery(this)
        val kioskModeManager = com.example.kiosk.KioskModeManager(this)
        enableEdgeToEdge()
        viewModel.handleIncomingOpenIntent(intent)

        setContent {
            SkoolzzAppRoot(
                viewModel = viewModel,
                onApplySchoolModeWindow = { active ->
                    if (active) {
                        kioskModeManager.enterSchoolMode(this@MainActivity)
                    } else {
                        kioskModeManager.exitSchoolModeAuthorized(this@MainActivity)
                    }
                    KioskSystemRightsHelper.syncStatusBarShield(this@MainActivity, active)
                },
                onLaunchBiometric = { title, onSuccess ->
                    promptBiometric(title, onSuccess)
                }
            )
        }
    }

    private fun promptBiometric(title: String, onSuccess: () -> Unit) {
        val manager = BiometricManager.from(this)
        val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.DEVICE_CREDENTIAL
        if (manager.canAuthenticate(authenticators) != BiometricManager.BIOMETRIC_SUCCESS) {
            viewModel.showBanner("Biometrie auf diesem Gerät nicht eingerichtet – bitte App-PIN verwenden.")
            return
        }
        val executor = ContextCompat.getMainExecutor(this)
        val prompt = BiometricPrompt(
            this,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    onSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    viewModel.showBanner(errString.toString())
                }
            }
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle("\$koolZZ HS Sicherheitsprüfung")
            .setAllowedAuthenticators(authenticators)
            .build()
        prompt.authenticate(info)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModel.handleIncomingOpenIntent(intent)
    }

    override fun onStop() {
        super.onStop()
        // Lock when screen turns off or app backgrounds under PIN/School Mode rules
        viewModel.lockForScreenOff()
    }
}

@Composable
fun SkoolzzAppRoot(
    viewModel: SkoolzzViewModel,
    onApplySchoolModeWindow: (Boolean) -> Unit = {},
    onLaunchBiometric: (String, () -> Unit) -> Unit = { _, _ -> }
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val currentSection by viewModel.currentSection.collectAsStateWithLifecycle()
    val status by viewModel.systemStatus.collectAsStateWithLifecycle()
    val periods by viewModel.periods.collectAsStateWithLifecycle()
    val homework by viewModel.homework.collectAsStateWithLifecycle()
    val materials by viewModel.materials.collectAsStateWithLifecycle()
    val recentMaterials by viewModel.recentThreeMaterials.collectAsStateWithLifecycle()
    val glossary by viewModel.glossary.collectAsStateWithLifecycle()
    val ceFolders by viewModel.ceFolders.collectAsStateWithLifecycle()
    val presentations by viewModel.presentations.collectAsStateWithLifecycle()
    val pairedDevices by viewModel.pairedDevices.collectAsStateWithLifecycle()
    val cheatSheets by viewModel.cheatSheets.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val syncQueue by viewModel.syncQueue.collectAsStateWithLifecycle()
    val aiHistory by viewModel.aiHistory.collectAsStateWithLifecycle()
    val openConflicts by viewModel.openConflicts.collectAsStateWithLifecycle()
    val isEditDashboard by viewModel.isEditDashboard.collectAsStateWithLifecycle()
    val isSearchOpen by viewModel.isSearchOpen.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val highlightedId by viewModel.highlightedMaterialId.collectAsStateWithLifecycle()
    val miniWindowMaterial by viewModel.miniWindowMaterial.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val pendingAiConsent by viewModel.pendingAiConsent.collectAsStateWithLifecycle()
    val isNpcActive by viewModel.isNpcModeActive.collectAsStateWithLifecycle()
    val isPinUnlocked by viewModel.isPinUnlocked.collectAsStateWithLifecycle()
    val showSchoolRestorePrompt by viewModel.showSchoolRestorePrompt.collectAsStateWithLifecycle()
    val lastScanAnalysis by viewModel.lastScanAnalysis.collectAsStateWithLifecycle()
    val bannerMessage by viewModel.statusBannerMessage.collectAsStateWithLifecycle()
    val breakDismissed by viewModel.breakDismissedForPeriod.collectAsStateWithLifecycle()
    val nowMillis by viewModel.nowMillis.collectAsStateWithLifecycle()
    val supabaseTestStatus by viewModel.supabaseTestStatus.collectAsStateWithLifecycle()

    LaunchedEffect(settings.isSchoolModeActive) {
        onApplySchoolModeWindow(settings.isSchoolModeActive)
    }

    val isReauth30DaysDue = SkoolzzDomainRules.isReauth30DaysDue(settings.lastAuthTimestampMillis, nowMillis)

    var isDrawerOpen by remember { mutableStateOf(false) }
    var isAllAppsOpen by remember { mutableStateOf(false) }
    var isSubpageStatusRevealed by remember { mutableStateOf(false) }
    var isStatusExpanded by remember { mutableStateOf(false) }

    // Auto-collapse subpage status bar after a few seconds without touch
    LaunchedEffect(isSubpageStatusRevealed, currentSection) {
        if (isSubpageStatusRevealed && currentSection != AppSection.DASHBOARD) {
            delay(4000L)
            isSubpageStatusRevealed = false
            isStatusExpanded = false
        }
    }

    SkoolzzTheme(
        themeStyle = settings.themeStyle,
        darkTheme = settings.isDarkMode,
        highContrast = settings.highContrast,
        fontScale = settings.fontScaleMultiplier
    ) {
        // First-Use External AI Service Disclosure
        if (pendingAiConsent != null) {
            val pending = pendingAiConsent!!
            AlertDialog(
                onDismissRequest = { viewModel.dismissAiConsent() },
                title = { Text("KI-Assistent (Supabase / Gemini AI)") },
                text = {
                    Text(
                        "Für „${pending.title}“ werden bereinigte Daten (ohne E-Mail/Telefonnummer) über deine konfigurierte Supabase Edge Function (skoolzz-ai) oder direkt per Gemini AI (Firebase AI Logic) verarbeitet. Im Datenschutzmodus kannst du externe KI-Anfragen jederzeit vollständig blockieren."
                    )
                },
                confirmButton = {
                    Button(onClick = { pending.action() }) { Text("Einverstanden & fortfahren") }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.dismissAiConsent() }) { Text("Abbrechen") }
                }
            )
        }

        if (showSchoolRestorePrompt) {
            AlertDialog(
                onDismissRequest = { viewModel.dismissSchoolRestorePrompt() },
                title = { Text("Vorherige Schulsitzung wiederherstellen?") },
                text = { Text("Beim letzten Mal war der Schulmodus aktiv. Möchtest du dort weitermachen oder neu starten?") },
                confirmButton = {
                    Button(onClick = { viewModel.startSchoolMode(restoreLast = true) }) { Text("Wiederherstellen") }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.dismissSchoolRestorePrompt() }) { Text("Neu starten") }
                }
            )
        }

        SmokeAtmosphereBackground(dimLevel = settings.smokeDimLevel) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                if (event.changes.any { it.pressed }) {
                                    viewModel.touchActivityTimer()
                                }
                            }
                        }
                    }
                    .pointerInput(currentSection) {
                        detectVerticalDragGestures { _, dragAmount ->
                            viewModel.touchActivityTimer()
                            if (dragAmount > 22f && currentSection != AppSection.DASHBOARD) {
                                isSubpageStatusRevealed = true
                            }
                        }
                    }
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    val isWideTablet = maxWidth >= 700.dp
                    val showBottomDock = (isWideTablet || currentSection == AppSection.DASHBOARD) && !settings.isSchoolModeActive
                    val showPermanentSidebar = isWideTablet &&
                        currentSection != AppSection.DASHBOARD &&
                        !settings.isSchoolModeActive

                    Column(modifier = Modifier.fillMaxSize()) {
                        val showStatusBar = true
                        SkoolzzStatusBar(
                            status = status,
                            syncQueue = syncQueue,
                            visible = showStatusBar,
                            expanded = isStatusExpanded,
                            isDashboard = currentSection == AppSection.DASHBOARD,
                            onToggleExpanded = { isStatusExpanded = !isStatusExpanded },
                            onOpenMenu = { isDrawerOpen = true }
                        )

                        if (bannerMessage != null) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.92f)
                            ) {
                                Text(
                                    text = bannerMessage!!,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            if (showPermanentSidebar) {
                                SkoolzzPermanentSidebar(
                                    currentSection = currentSection,
                                    dateText = status.dateNoYearText,
                                    onSelectSection = { viewModel.navigateTo(it) }
                                )
                            }

                            // Horizontal Transition Animation between sections per spec 7.3
                            AnimatedContent(
                                targetState = currentSection,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                transitionSpec = {
                                    (slideInHorizontally(tween(240)) { it / 4 } + fadeIn(tween(200))) togetherWith
                                        (slideOutHorizontally(tween(220)) { -it / 4 } + fadeOut(tween(180)))
                                },
                                label = "section_transition"
                            ) { section ->
                                val renderSubpage: @Composable () -> Unit = {
                                    when (section) {
                            AppSection.DASHBOARD -> DashboardScreen(
                                status = status,
                                settings = settings,
                                periods = periods,
                                homework = homework,
                                recentMaterials = recentMaterials,
                                nowMillis = nowMillis,
                                isEditMode = isEditDashboard,
                                breakDismissed = breakDismissed,
                                onOpenMenu = { isDrawerOpen = true },
                                onOpenSearch = { viewModel.setSearchOpen(true) },
                                onToggleEditMode = { viewModel.setEditDashboard(it) },
                                onMoveTile = { idx, delta -> viewModel.moveDashboardTile(idx, delta) },
                                onToggleTileSpan = { id -> viewModel.toggleTileSpan(id) },
                                onResetLayout = { viewModel.resetDashboardLayout() },
                                onNavigate = { viewModel.navigateTo(it) },
                                onOpenMaterial = { viewModel.openMaterialById(it) },
                                onStartBreak = { viewModel.startBreakNow(20) },
                                onStartLessonNow = { viewModel.startLessonNowAdjustingToday() },
                                onDismissBreakPrompt = { viewModel.dismissBreakDecisionForNow() },
                                onStartNpcMode = { viewModel.setNpcMode(true) }
                            )

                            AppSection.CE_LERNORDNER -> CeLernordnerScreen(
                                materials = materials,
                                homework = homework,
                                glossary = glossary,
                                ceFolders = ceFolders,
                                maxBookPages = settings.fachbuchTotalPages,
                                tutorialStep = settings.tutorialStepIndex,
                                highlightedMaterialId = highlightedId,
                                aiState = aiState,
                                onOpenMenu = { isDrawerOpen = true },
                                onBack = { viewModel.navigateBack() },
                                onAdvanceTutorial = { viewModel.advanceTutorialStep(it) },
                                onCreateCeFolder = { s, ce, ch, sp, ep, n ->
                                    viewModel.createCeFolder(s, ce, ch, sp, ep, n)
                                },
                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                onTogglePackage = { viewModel.toggleLearningPackage(it) },
                                onSummarizePackage = { ce, docs, attachments -> viewModel.summarizeLearningPackage(ce, docs, attachments) },
                                onCompleteHomework = { viewModel.completeHomework(it) },
                                onAddHomework = { t, ce, d, days -> viewModel.addHomework(t, ce, d, days) },
                                onAiExtractHomework = { raw, ce, attachments -> viewModel.extractHomeworkWithAi(raw, ce, attachments) },
                                onDoubleTapGlossary = { viewModel.explainGlossaryDeep(it) },
                                onOpenMiniWindow = { viewModel.openMiniWindow(it) },
                                onClearAiState = { viewModel.clearAiState() }
                            )

                            AppSection.FACHBUCH -> FachbuchScreen(
                                materials = materials,
                                ceFolders = ceFolders,
                                savedPage = settings.fachbuchLastPage,
                                bookmarks = settings.fachbuchBookmarks,
                                totalPages = settings.fachbuchTotalPages,
                                fachbuchPdfPath = settings.fachbuchPdfPath,
                                onOpenMenu = { isDrawerOpen = true },
                                onBack = { viewModel.navigateBack() },
                                onSavePage = { viewModel.saveFachbuchPage(it) },
                                onToggleBookmark = { viewModel.toggleFachbuchBookmark(it) },
                                onImportFachbuchPdf = { viewModel.importFachbuchPdf(it) },
                                onOpenMiniWindow = { viewModel.openMiniWindow(it) },
                                onNavigateToCe = { viewModel.navigateTo(AppSection.CE_LERNORDNER) }
                            )

                            AppSection.DOCS_BLOCK -> DocsCollegeBlockScreen(
                                materials = materials,
                                ceFolders = ceFolders,
                                crashDraft = settings.collegeBlockCrashDraft,
                                aiState = aiState,
                                onOpenMenu = { isDrawerOpen = true },
                                onBack = { viewModel.navigateBack() },
                                onSaveCrashDraft = { viewModel.saveCollegeBlockDraft(it) },
                                onUpdateMaterial = { m, txt -> viewModel.updateMaterialContent(m, txt) },
                                onCreateNoteOrWorksheet = { t, ce, cat, orig, ed -> viewModel.createNoteOrWorksheet(t, ce, cat, orig, ed) },
                                onImportPdfUri = { uri -> viewModel.importPdfDocument(uri) },
                                onOpenMiniWindow = { viewModel.openMiniWindow(it) },
                                onDoubleTapAnatomyImage = {
                                    viewModel.analyzeSampleAnatomyDrawable(R.drawable.img_anatomy_heart_1796644912426, "Herz-Kreislauf-System")
                                },
                                onAiExtractToCollegeblock = { title, ce, existing, attachments, onInsert ->
                                    viewModel.extractNoteWithAi(title, ce, existing, attachments, onInsert)
                                },
                                onAiSummarizePdf = { pdf -> viewModel.summarizePdfWithAi(pdf) },
                                onNavigateToScanner = { viewModel.navigateTo(AppSection.SCANNER) },
                                onClearAiState = { viewModel.clearAiState() }
                            )

                            AppSection.SCANNER -> ScannerScreen(
                                ceFolders = ceFolders,
                                aiState = aiState,
                                lastScanAnalysis = lastScanAnalysis,
                                onOpenMenu = { isDrawerOpen = true },
                                onBack = { viewModel.navigateBack() },
                                onRunAiScanAnalysis = { bmp, notes -> viewModel.runScanAiAnalysis(bmp, notes) },
                                onSaveScanBitmap = { viewModel.saveScanBitmapLocally(it) },
                                onSaveScanToLibrary = { t, ce, o, c, u, path ->
                                    viewModel.saveScanResultToLibrary(t, ce, o, c, u, path)
                                },
                                onClearAiState = { viewModel.clearAiState() }
                            )

                            AppSection.STUNDENPLAN -> TimetableBreakScreen(
                                periods = periods,
                                settings = settings,
                                nowMillis = nowMillis,
                                aiState = aiState,
                                onOpenMenu = { isDrawerOpen = true },
                                onBack = { viewModel.navigateBack() },
                                onStartBreak = { viewModel.startBreakNow(it) },
                                onStartLessonNow = { viewModel.startLessonNowAdjustingToday() },
                                onUpdatePeriod = { p, r, c, s -> viewModel.updatePeriodRoomOrSub(p, r, c, s) },
                                onAddPeriod = { s, ce, r, t, sh, sm, eh, em -> viewModel.addPeriod(s, ce, r, t, sh, sm, eh, em) },
                                onAiImportTimetable = { raw, attachments -> viewModel.parseTimetableWithAi(raw, attachments) },
                                onClearAiState = { viewModel.clearAiState() }
                            )

                            AppSection.PRESENTATIONS -> PresentationsScreen(
                                presentations = presentations,
                                aiState = aiState,
                                onOpenMenu = { isDrawerOpen = true },
                                onBack = { viewModel.navigateBack() },
                                onGenerateDeck = { t, members, dur, theme, attachments ->
                                    viewModel.generateAiPresentation(t, members, dur, theme, attachments)
                                },
                                onUpdateSlides = { deck, slides -> viewModel.updateSingleSlide(deck, slides) },
                                onClearAiState = { viewModel.clearAiState() }
                            )

                            AppSection.SCHULMODUS -> SchoolModeScreen(
                                settings = settings,
                                onOpenMenu = { isDrawerOpen = true },
                                onBack = { viewModel.navigateBack() },
                                onActivateSchoolMode = { viewModel.startSchoolMode(restoreLast = false) },
                                onExitSchoolModeWithPin = { viewModel.exitSchoolMode(it) },
                                onExitSchoolModeWithBiometric = {
                                    onLaunchBiometric("Schulmodus beenden") { viewModel.exitSchoolModeViaBiometric() }
                                },
                                onNavigateAllowed = { viewModel.navigateTo(it) }
                            )

                            AppSection.GERAETE_SYNC -> DeviceSyncScreen(
                                devices = pairedDevices,
                                cheatSheets = cheatSheets,
                                syncQueue = syncQueue,
                                openConflicts = openConflicts,
                                settings = settings,
                                status = status,
                                watchSnapshotJson = viewModel.buildCurrentWatchSnapshotJson(),
                                supabaseTestStatus = supabaseTestStatus,
                                onOpenMenu = { isDrawerOpen = true },
                                onBack = { viewModel.navigateBack() },
                                onPairDevice = { n, t, p -> viewModel.pairNewDevice(n, t, p) },
                                onRenameDevice = { d, n -> viewModel.renameDevice(d, n) },
                                onRevokeDevice = { viewModel.lockAndRevokeDevice(it) },
                                onAddCheatSheet = { t, ce, pts -> viewModel.addCheatSheet(t, ce, pts) },
                                onResolveConflictLocal = { viewModel.resolveConflictKeepLocal(it) },
                                onResolveConflictRemote = { viewModel.resolveConflictKeepRemote(it) },
                                onResolveConflictMerge = { viewModel.resolveConflictMergeBoth(it) },
                                onUpdateSupabaseConfig = { url, key -> viewModel.updateSupabaseConfig(url, key) },
                                onTestSupabaseConnection = { url, key -> viewModel.testSupabaseConnection(url, key) }
                            )

                            AppSection.EINSTELLUNGEN -> SettingsPrivacyScreen(
                                settings = settings,
                                materials = materials,
                                notifications = notifications,
                                aiHistory = aiHistory,
                                deviceKeyFingerprint = viewModel.deviceKeyFingerprint,
                                isReauth30DaysDue = isReauth30DaysDue,
                                onOpenMenu = { isDrawerOpen = true },
                                onBack = { viewModel.navigateBack() },
                                onUpdatePrivacyMode = { viewModel.setPrivacyMode(it) },
                                onUpdateTheme = { st, dk, hc -> viewModel.updateTheme(st, dk, hc) },
                                onUpdateFontScale = { viewModel.updateFontScale(it) },
                                onUpdateSmokeDim = { viewModel.updateSmokeDim(it) },
                                onUpdateProfile = { e, n, a, l -> viewModel.updateProfile(e, n, a, l) },
                                onUpdatePin = { en, np -> viewModel.updatePinSettings(en, np) },
                                onUpdateAccountPassword = { viewModel.updateAccountPassword(it) },
                                onMarkNotificationRead = { viewModel.markNotificationRead(it) },
                                onDeleteNotification = { viewModel.deleteNotification(it) },
                                onClearAllNotifications = { viewModel.clearAllNotifications() },
                                onDeleteAiHistoryEntry = { viewModel.deleteAiHistoryEntry(it) },
                                onClearAllAiHistory = { viewModel.clearAllAiHistory() },
                                onSignOutSession = { viewModel.signOutSession() },
                                onResetAllToZero = { viewModel.resetAllAppDataToZero() }
                            )
                            else -> Unit
                        }
                                }
                                if (section == AppSection.DASHBOARD) {
                                    DashboardScreen(
                                        status = status,
                                        settings = settings,
                                        periods = periods,
                                        homework = homework,
                                        recentMaterials = recentMaterials,
                                        nowMillis = nowMillis,
                                        isEditMode = isEditDashboard,
                                        breakDismissed = breakDismissed,
                                        onOpenMenu = { isDrawerOpen = true },
                                        onOpenSearch = { viewModel.setSearchOpen(true) },
                                        onToggleEditMode = { viewModel.setEditDashboard(it) },
                                        onMoveTile = { idx, delta -> viewModel.moveDashboardTile(idx, delta) },
                                        onToggleTileSpan = { id -> viewModel.toggleTileSpan(id) },
                                        onResetLayout = { viewModel.resetDashboardLayout() },
                                        onNavigate = { viewModel.navigateTo(it) },
                                        onOpenMaterial = { viewModel.openMaterialById(it) },
                                        onStartBreak = { viewModel.startBreakNow(20) },
                                        onStartLessonNow = { viewModel.startLessonNowAdjustingToday() },
                                        onDismissBreakPrompt = { viewModel.dismissBreakDecisionForNow() },
                                        onStartNpcMode = { viewModel.setNpcMode(true) }
                                    )
                                } else {
                                    val sheetGlow = when (section) {
                                        AppSection.CE_LERNORDNER, AppSection.SCHULMODUS -> com.example.ui.theme.WarningAmber
                                        AppSection.FACHBUCH, AppSection.DOCS_BLOCK, AppSection.GERAETE_SYNC, AppSection.PRESENTATIONS -> com.example.ui.theme.TurquoiseGlow
                                        AppSection.STUNDENPLAN -> com.example.ui.theme.SkyCyan
                                        else -> com.example.ui.theme.CobaltContainer
                                    }
                                    SubpageGlassSheet(glowColor = sheetGlow) {
                                        renderSubpage()
                                    }
                                }
                            }
                        }
                        if (showBottomDock) {
                            SkoolzzGlassBottomDock(
                                currentSection = currentSection,
                                nowMillis = nowMillis,
                                onNavigate = { viewModel.navigateTo(it) },
                                onOpenAllApps = { isAllAppsOpen = true }
                            )
                        }
                    }
                }

                // Draggable transparent mini-window for documents & textbook pages
                DraggableMiniWindow(
                    material = miniWindowMaterial,
                    onClose = { viewModel.closeMiniWindow() }
                )

                // Fullscreen Search Overlay (Dashboard only)
                if (isSearchOpen) {
                    CentralSearchOverlay(
                        query = searchQuery,
                        spellSuggestion = viewModel.normalizeSpellQuery(searchQuery),
                        history = settings.searchHistory,
                        results = searchResults,
                        onQueryChange = { viewModel.updateSearchQuery(it) },
                        onCommitQuery = { viewModel.commitSearchQuery(it) },
                        onSelectResult = { viewModel.openMaterialById(it) },
                        onClose = { viewModel.setSearchOpen(false) }
                    )
                }

                // Left 1/3-width Drawer (no edge swipe, opens via Menu icon only)
                SkoolzzLeftDrawer(
                    isOpen = isDrawerOpen,
                    currentSection = currentSection,
                    dateText = status.dateNoYearText,
                    onSelectSection = { viewModel.navigateTo(it) },
                    onClose = { isDrawerOpen = false }
                )

                AllAppsLauncherOverlay(
                    isOpen = isAllAppsOpen,
                    onSelectSection = { viewModel.navigateTo(it) },
                    onClose = { isAllAppsOpen = false }
                )

                // 20-Character 2D NPC Background System (double-tap exits)
                if (isNpcActive) {
                    NpcBackgroundOverlay(onDoubleTapExit = { viewModel.setNpcMode(false) })
                }

                // First-Launch Registration & Login (exclusively in Tablet & Smartphone Haupt-App)
                if (!settings.onboardingCompleted) {
                    OnboardingSetupOverlay(
                        onCompleteSetup = { email, name, password, avatar, lockAvatar, pin, enablePin, subj, ce, room, teacher, start, end, sbUrl, sbKey ->
                            viewModel.completeOnboardingSetup(
                                email = email,
                                displayName = name,
                                password = password,
                                avatarIndex = avatar,
                                lockAvatar = lockAvatar,
                                appPin = pin,
                                enablePin = enablePin,
                                firstSubject = subj,
                                firstCe = ce,
                                firstRoom = room,
                                firstTeacher = teacher,
                                firstStartTime = start,
                                firstEndTime = end,
                                supabaseUrl = sbUrl,
                                supabaseAnonKey = sbKey
                            )
                        },
                        onSignIn = { email, secret, sbUrl, sbKey, onResult ->
                            viewModel.signInFromAuthScreen(email, secret, sbUrl, sbKey, onResult)
                        }
                    )
                }

                // 4-Digit App PIN Lock Overlay
                if (settings.onboardingCompleted && settings.isPinLockEnabled && !isPinUnlocked) {
                    PinLockOverlay(
                        settings = settings,
                        nowMillis = nowMillis,
                        onSubmitPin = { viewModel.submitPinAttempt(it) },
                        onTriggerBiometric = {
                            onLaunchBiometric("\$koolZZ HS entsperren") { viewModel.unlockViaBiometric() }
                        },
                        onRequestSuperPuk = { viewModel.requestSuperPukRecovery() },
                        onRecoverSuperPuk = { puk, newPin -> viewModel.recoverWithSuperPuk(puk, newPin) }
                    )
                }

                // 30-Day Reauth or 90-Day Inactivity Auto-Logout Overlay
                if (settings.onboardingCompleted && (!settings.isSignedIn || isReauth30DaysDue)) {
                    SessionReauthOverlay(
                        settings = settings,
                        isLoggedOut90Days = !settings.isSignedIn,
                        onReauthenticate = { viewModel.reauthenticateSession(it) },
                        onBiometricReauth = {
                            onLaunchBiometric("Sitzung bestätigen") { viewModel.reauthenticateViaBiometric() }
                        }
                    )
                }
            }
        }
    }
}
