package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.BatteryManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aistudio.skoolzzhs.shared.data.SkoolzzContracts
import com.aistudio.skoolzzhs.shared.data.WatchCheatSheetPayload
import com.aistudio.skoolzzhs.shared.data.WatchHomeworkPayload
import com.aistudio.skoolzzhs.shared.data.WatchPeriodPayload
import com.aistudio.skoolzzhs.shared.data.WatchSyncedSnapshot
import com.aistudio.skoolzzhs.shared.security.SkoolzzVaultCrypto
import com.aistudio.skoolzzhs.shared.sync.SupabaseEndpointConfig
import com.aistudio.skoolzzhs.shared.sync.SupabaseSyncClient
import com.example.data.SkoolzzDomainRules
import com.example.data.ai.AiRepository
import com.example.data.ai.GeneratedPresentation
import com.example.data.ai.PresentationSlide
import com.example.data.ai.ScanAnalysisResult
import com.example.data.ai.SkoolzzAiRepository
import com.example.data.local.AiTaskHistoryEntity
import com.example.data.local.CeFolderEntity
import com.example.data.local.GlossaryEntryEntity
import com.example.data.local.HomeworkEntity
import com.example.data.local.LearningMaterialEntity
import com.example.data.local.MaterialCategory
import com.example.data.local.NotificationLogEntity
import com.example.data.local.PairedDeviceEntity
import com.example.data.local.PresentationEntity
import com.example.data.local.SkoolzzDatabase
import com.example.data.local.SubjectPeriodEntity
import com.example.data.local.SyncConflictEntity
import com.example.data.local.SyncQueueEntity
import com.example.data.local.WatchCheatSheetEntity
import com.example.data.preferences.AppThemeStyle
import com.example.data.preferences.DashboardTileId
import com.example.data.preferences.DashboardTileLayout
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.preferences.UserSettingsState
import com.example.sync.SkoolzzSyncWorker
import com.example.util.AiAttachmentHelper
import com.example.util.AiAttachmentItem
import com.example.util.PdfReaderHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class AppSection(val label: String) {
    DASHBOARD("Dashboard"),
    CE_LERNORDNER("CE-Lernordner"),
    FACHBUCH("Fachbuch"),
    DOCS_BLOCK("PDFs, Docs & Block"),
    SCANNER("Scanner"),
    STUNDENPLAN("Stundenplan & Pausen"),
    PRESENTATIONS("KI-Präsentationen"),
    SCHULMODUS("Schulmodus"),
    GERAETE_SYNC("Geräte & Sync"),
    EINSTELLUNGEN("Einstellungen")
}

sealed interface AiUiState {
    data object Idle : AiUiState
    data class Loading(val taskName: String) : AiUiState
    data class Streaming(val taskName: String, val text: String) : AiUiState
    data class Success(val taskName: String, val text: String, val notice: String? = null) : AiUiState
    data class Error(val message: String) : AiUiState
}

data class SearchHit(
    val material: LearningMaterialEntity,
    val snippet: String,
    val matchReason: String
)

data class SystemStatusInfo(
    val clockText: String = "08:30",
    val dateNoYearText: String = "Montag, 7. Dezember",
    val isOnline: Boolean = true,
    val isWifi: Boolean = true,
    val batteryPercent: Int = 86,
    val isCharging: Boolean = false,
    val isSyncing: Boolean = false,
    val lastSyncLabel: String = "Nicht verbunden"
)

data class PendingAiAction(
    val title: String,
    val action: () -> Unit
)

class SkoolzzViewModel(application: Application) : AndroidViewModel(application) {

    private val db = SkoolzzDatabase.getInstance(application)
    private val prefs = UserPreferencesRepository(application)
    private val supabaseClient = SupabaseSyncClient()

    val settings: StateFlow<UserSettingsState> = prefs.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettingsState())

    private val aiRepo: AiRepository = SkoolzzAiRepository(
        supabaseClient = supabaseClient,
        configProvider = {
            val s = settings.value
            SupabaseEndpointConfig(
                projectUrl = s.supabaseUrl,
                anonKey = s.supabaseAnonKey,
                accessToken = s.supabaseAccessToken
            )
        },
        useFirebaseAi = true
    )

    val periods: StateFlow<List<SubjectPeriodEntity>> = db.subjectPeriodDao().observeAllPeriods()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val homework: StateFlow<List<HomeworkEntity>> = db.homeworkDao().observeAllHomework()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val materials: StateFlow<List<LearningMaterialEntity>> = db.learningMaterialDao().observeAllMaterials()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentThreeMaterials: StateFlow<List<LearningMaterialEntity>> = db.learningMaterialDao().observeRecentThree()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val glossary: StateFlow<List<GlossaryEntryEntity>> = db.glossaryDao().observeAllEntries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val presentations: StateFlow<List<PresentationEntity>> = db.presentationDao().observeAllPresentations()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pairedDevices: StateFlow<List<PairedDeviceEntity>> = db.deviceSyncDao().observePairedDevices()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cheatSheets: StateFlow<List<WatchCheatSheetEntity>> = db.deviceSyncDao().observeCheatSheets()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationLogEntity>> = db.deviceSyncDao().observeNotifications()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val syncQueue: StateFlow<List<SyncQueueEntity>> = db.deviceSyncDao().observeSyncQueue()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val aiHistory: StateFlow<List<AiTaskHistoryEntity>> = db.deviceSyncDao().observeAiHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val openConflicts: StateFlow<List<SyncConflictEntity>> = db.deviceSyncDao().observeOpenConflicts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val ceFolders: StateFlow<List<CeFolderEntity>> = db.ceFolderDao().observeAllFolders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val deviceKeyFingerprint: String = runCatching {
        SkoolzzVaultCrypto.ensureDeviceE2eeKeyFingerprint()
    }.getOrDefault("E2EE-LOCAL-INITIALIZING")

    private val tabletStateManager = com.example.kiosk.TabletStateManager(application)

    private val _currentSection = MutableStateFlow(AppSection.DASHBOARD)
    val currentSection: StateFlow<AppSection> = _currentSection.asStateFlow()

    private val _sectionHistory = MutableStateFlow<List<AppSection>>(emptyList())

    private val _systemStatus = MutableStateFlow(SystemStatusInfo())
    val systemStatus: StateFlow<SystemStatusInfo> = _systemStatus.asStateFlow()

    private val _isEditDashboard = MutableStateFlow(false)
    val isEditDashboard: StateFlow<Boolean> = _isEditDashboard.asStateFlow()

    private val _isSearchOpen = MutableStateFlow(false)
    val isSearchOpen: StateFlow<Boolean> = _isSearchOpen.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _highlightedMaterialId = MutableStateFlow<Long?>(null)
    val highlightedMaterialId: StateFlow<Long?> = _highlightedMaterialId.asStateFlow()

    private val _miniWindowMaterial = MutableStateFlow<LearningMaterialEntity?>(null)
    val miniWindowMaterial: StateFlow<LearningMaterialEntity?> = _miniWindowMaterial.asStateFlow()

    private val _selectedMaterialId = MutableStateFlow<Long?>(null)
    val selectedMaterialId: StateFlow<Long?> = _selectedMaterialId.asStateFlow()

    private val _aiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val aiState: StateFlow<AiUiState> = _aiState.asStateFlow()

    private val _pendingAiConsent = MutableStateFlow<PendingAiAction?>(null)
    val pendingAiConsent: StateFlow<PendingAiAction?> = _pendingAiConsent.asStateFlow()

    private val _isNpcModeActive = MutableStateFlow(false)
    val isNpcModeActive: StateFlow<Boolean> = _isNpcModeActive.asStateFlow()

    private val _isPinUnlocked = MutableStateFlow(true)
    val isPinUnlocked: StateFlow<Boolean> = _isPinUnlocked.asStateFlow()

    private val _showSchoolRestorePrompt = MutableStateFlow(false)
    val showSchoolRestorePrompt: StateFlow<Boolean> = _showSchoolRestorePrompt.asStateFlow()

    private val _lastScanAnalysis = MutableStateFlow<ScanAnalysisResult?>(null)
    val lastScanAnalysis: StateFlow<ScanAnalysisResult?> = _lastScanAnalysis.asStateFlow()

    private val _statusBannerMessage = MutableStateFlow<String?>(null)
    val statusBannerMessage: StateFlow<String?> = _statusBannerMessage.asStateFlow()

    private val _breakDismissedForPeriod = MutableStateFlow(false)
    val breakDismissedForPeriod: StateFlow<Boolean> = _breakDismissedForPeriod.asStateFlow()

    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())
    val nowMillis: StateFlow<Long> = _nowMillis.asStateFlow()

    private val _supabaseTestStatus = MutableStateFlow<String?>(null)
    val supabaseTestStatus: StateFlow<String?> = _supabaseTestStatus.asStateFlow()

    private var lastActivityMillis = System.currentTimeMillis()
    private var lastPersistedInteractionMillis = 0L

    val searchResults: StateFlow<List<SearchHit>> = combine(_searchQuery, materials) { query, all ->
        val raw = query.trim()
        if (raw.isEmpty()) return@combine emptyList()
        val normalized = SkoolzzDomainRules.normalizeMedicalSpellQuery(raw)
        SkoolzzDomainRules.searchMaterialsOnly(raw, all).map { (m, isSpellHit) ->
            val snippetSource = if (m.editableContent.isNotBlank()) m.editableContent else m.originalContent
            val snippet = snippetSource.take(120) + if (snippetSource.length > 120) "…" else ""
            val reason = if (isSpellHit) "Korrigiert zu „$normalized“" else m.category
            SearchHit(m, snippet, reason)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        startClockAndTelemetryLoop()
        runCatching { SkoolzzSyncWorker.scheduleDailyWifiBackup(getApplication()) }
        viewModelScope.launch {
            val sevenDaysAgo = System.currentTimeMillis() - (7L * 86_400_000L)
            db.deviceSyncDao().pruneNotificationsBefore(sevenDaysAgo)
            db.deviceSyncDao().pruneCompletedAiHistoryBefore(sevenDaysAgo)
        }
        viewModelScope.launch {
            val initial = prefs.settingsFlow.first()
            if (initial.isPinLockEnabled) {
                _isPinUnlocked.value = false
            }
            val wasSchoolActive = initial.isSchoolModeActive ||
                tabletStateManager.getOperatingMode() == com.example.kiosk.TabletOperatingMode.SCHULMODUS_AKTIV
            if (wasSchoolActive) {
                if (!initial.isSchoolModeActive) {
                    prefs.setSchoolMode(true, tabletStateManager.getLastActiveSection())
                }
                if (_currentSection.value != AppSection.SCHULMODUS) {
                    _showSchoolRestorePrompt.value = true
                }
            }
        }
    }

    private fun startClockAndTelemetryLoop() {
        viewModelScope.launch {
            val clockFmt = SimpleDateFormat("HH:mm", Locale.GERMAN)
            val dateFmt = SimpleDateFormat("EEEE, d. MMMM", Locale.GERMAN)
            while (true) {
                val now = System.currentTimeMillis()
                _nowMillis.value = now
                val ctx = getApplication<Application>()
                val batteryInfo = readBattery(ctx)
                val netInfo = readNetwork(ctx)
                _systemStatus.value = _systemStatus.value.copy(
                    clockText = clockFmt.format(Date(now)),
                    dateNoYearText = dateFmt.format(Date(now)),
                    batteryPercent = batteryInfo.first,
                    isCharging = batteryInfo.second,
                    isOnline = netInfo.first,
                    isWifi = netInfo.second
                )

                val currentSettings = settings.value
                // Check 90-day inactivity logout policy
                if (currentSettings.isSignedIn &&
                    SkoolzzDomainRules.isInactive90DaysDue(currentSettings.lastInteractionTimestampMillis, now)
                ) {
                    prefs.setSignedIn(signedIn = false, nowMillis = now)
                    _isPinUnlocked.value = false
                }

                // Check 10-minute inactivity lock in School Mode (paused during active break)
                val breakActive = SkoolzzDomainRules.isBreakActive(
                    currentSettings.breakStartMillis,
                    currentSettings.breakDurationMinutes,
                    now
                )
                if (currentSettings.isSchoolModeActive &&
                    currentSettings.isPinLockEnabled &&
                    !breakActive &&
                    _isPinUnlocked.value &&
                    (now - lastActivityMillis) > 600_000L
                ) {
                    _isPinUnlocked.value = false
                }
                delay(1000L)
            }
        }
    }

    fun registerUserInteraction() {
        val now = System.currentTimeMillis()
        lastActivityMillis = now
        lastPersistedInteractionMillis = now
        viewModelScope.launch {
            prefs.recordInteraction(now)
        }
    }

    fun touchActivityTimer() {
        val now = System.currentTimeMillis()
        lastActivityMillis = now
        if ((now - lastPersistedInteractionMillis) >= 30_000L) {
            lastPersistedInteractionMillis = now
            viewModelScope.launch {
                prefs.recordInteraction(now)
            }
        }
    }

    fun lockForScreenOff() {
        if (settings.value.isPinLockEnabled || settings.value.isSchoolModeActive) {
            _isPinUnlocked.value = false
        }
    }

    fun navigateTo(section: AppSection) {
        registerUserInteraction()
        if (_currentSection.value != section) {
            _sectionHistory.value = _sectionHistory.value + _currentSection.value
            _currentSection.value = section
            _isEditDashboard.value = false
        }
        if (settings.value.isSchoolModeActive) {
            tabletStateManager.setLastActiveSection(section.name)
            viewModelScope.launch {
                prefs.setSchoolMode(true, section.name)
            }
        }
    }

    fun navigateBack(): Boolean {
        registerUserInteraction()
        if (_isSearchOpen.value) {
            _isSearchOpen.value = false
            return true
        }
        val history = _sectionHistory.value
        if (history.isNotEmpty()) {
            _currentSection.value = history.last()
            _sectionHistory.value = history.dropLast(1)
            return true
        }
        if (_currentSection.value != AppSection.DASHBOARD) {
            _currentSection.value = AppSection.DASHBOARD
            return true
        }
        return false
    }

    fun handleIncomingOpenIntent(intent: Intent?) {
        val aliasSection = resolveSectionFromComponentName(intent?.component?.className)
        val explicitSectionName = intent?.getStringExtra("OPEN_SECTION")
            ?: intent?.data?.getQueryParameter("section")
        val explicitSection = explicitSectionName?.let { name ->
            runCatching { AppSection.valueOf(name) }.getOrNull()
        }

        val materialId = intent?.getLongExtra("OPEN_MATERIAL_ID", -1L) ?: -1L
        if (materialId > 0L) {
            openMaterialById(materialId)
            return
        }
        if (intent?.getBooleanExtra("OPEN_LATEST_SCAN", false) == true) {
            viewModelScope.launch {
                val latestScan = materials.value.firstOrNull { it.category == MaterialCategory.SCAN.name }
                if (latestScan != null) {
                    openMaterialById(latestScan.id)
                } else {
                    navigateTo(AppSection.SCANNER)
                }
            }
            return
        }
        val data = intent?.data
        if (data != null && data.scheme == SkoolzzContracts.DEEP_LINK_SCHEME && data.host == SkoolzzContracts.DEEP_LINK_HOST_OPEN && data.getQueryParameter("section") == null) {
            val title = data.getQueryParameter("title") ?: "Scanner-Import"
            val ce = data.getQueryParameter("ce") ?: "Bitte CE bestätigen"
            val ocr = data.getQueryParameter("ocr").orEmpty()
            val handoffUriStr = data.getQueryParameter("handoffUri").orEmpty()
            val encPath = data.getQueryParameter("encPath").orEmpty()

            var resolvedVaultPath = encPath
            if (handoffUriStr.isNotBlank()) {
                runCatching {
                    val uri = Uri.parse(handoffUriStr)
                    getApplication<Application>().contentResolver.openInputStream(uri)?.use { stream ->
                        val encryptedPayload = stream.readBytes().toString(Charsets.UTF_8)
                        val b64 = SkoolzzVaultCrypto.decryptWithPassphrase(
                            encryptedPayload,
                            SkoolzzContracts.SCANNER_HANDOFF_PASSPHRASE
                        )
                        val rawBytes = android.util.Base64.decode(b64, android.util.Base64.DEFAULT)
                        val dir = File(getApplication<Application>().filesDir, "scans").apply { mkdirs() }
                        val vaultFile = File(dir, "scan_handoff_${System.currentTimeMillis()}.enc")
                        vaultFile.writeBytes(SkoolzzVaultCrypto.encryptBytes(rawBytes))
                        resolvedVaultPath = vaultFile.absolutePath
                    }
                }
            }

            saveScanResultToLibrary(
                title = title,
                ceCode = ce,
                originalOcr = ocr,
                correctedOcr = ocr,
                uncertainWords = "",
                savedImagePath = resolvedVaultPath
            )
            navigateTo(AppSection.SCANNER)
            showBanner("Scan aus \$koolZZ Scanner verschlüsselt übernommen: $title")
            return
        }

        val targetSection = explicitSection ?: aliasSection
        if (targetSection != null) {
            navigateTo(targetSection)
        }
    }

    companion object {
        fun resolveSectionFromComponentName(componentClassName: String?): AppSection? {
            if (componentClassName.isNullOrBlank()) return null
            return when {
                componentClassName.endsWith("AppFachbuchAlias") -> AppSection.FACHBUCH
                componentClassName.endsWith("AppCeOrdnerAlias") -> AppSection.CE_LERNORDNER
                componentClassName.endsWith("AppCollegeblockAlias") -> AppSection.DOCS_BLOCK
                componentClassName.endsWith("AppStundenplanAlias") -> AppSection.STUNDENPLAN
                componentClassName.endsWith("AppLernkartenAlias") -> AppSection.PRESENTATIONS
                componentClassName.endsWith("AppSchulmodusAlias") -> AppSection.SCHULMODUS
                else -> null
            }
        }
    }

    fun openMaterialById(id: Long) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            db.learningMaterialDao().touchLastOpened(id, now)
            val mat = materials.value.firstOrNull { it.id == id }
            _selectedMaterialId.value = id
            _highlightedMaterialId.value = id
            val target = when (mat?.category) {
                MaterialCategory.FACHBUCH.name -> AppSection.FACHBUCH
                MaterialCategory.CE_ORDNER.name -> AppSection.CE_LERNORDNER
                else -> AppSection.DOCS_BLOCK
            }
            navigateTo(target)
            // 10-second highlight marker (not permanently saved)
            delay(10_000L)
            if (_highlightedMaterialId.value == id) {
                _highlightedMaterialId.value = null
            }
        }
    }

    fun openMiniWindow(material: LearningMaterialEntity) {
        _miniWindowMaterial.value = material
    }

    fun closeMiniWindow() {
        _miniWindowMaterial.value = null
    }

    // Dashboard Edit Mode
    fun setEditDashboard(editing: Boolean) {
        _isEditDashboard.value = editing
    }

    fun moveDashboardTile(index: Int, delta: Int) {
        val current = settings.value.dashboardLayout.toMutableList()
        val target = index + delta
        if (index in current.indices && target in current.indices) {
            val item = current.removeAt(index)
            current.add(target, item)
            viewModelScope.launch { prefs.saveDashboardLayout(current) }
        }
    }

    fun toggleTileSpan(id: DashboardTileId) {
        val updated = settings.value.dashboardLayout.map {
            if (it.id == id) it.copy(spanColumns = if (it.spanColumns == 2) 1 else 2) else it
        }
        viewModelScope.launch { prefs.saveDashboardLayout(updated) }
    }

    fun resetDashboardLayout() {
        viewModelScope.launch {
            prefs.resetDashboardLayout()
            showBanner("Standardlayout wiederhergestellt.")
        }
    }

    // Search
    fun setSearchOpen(open: Boolean) {
        _isSearchOpen.value = open
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun commitSearchQuery(query: String) {
        viewModelScope.launch { prefs.addSearchQuery(query) }
    }

    fun normalizeSpellQuery(raw: String): String =
        SkoolzzDomainRules.normalizeMedicalSpellQuery(raw)

    // Timetable & Break Timer
    fun startBreakNow(durationMinutes: Int = 20) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            prefs.setBreakTimer(now, durationMinutes)
            _breakDismissedForPeriod.value = false
            enqueueAndSync("TIMER", "Pause gestartet ($durationMinutes Min)")
            syncWatchSnapshot(overrideBreakStartMillis = now, overrideBreakMinutes = durationMinutes)
            showBanner("Pause gestartet ($durationMinutes Min). Timer läuft geräteübergreifend weiter.")
        }
    }

    fun startLessonNowAdjustingToday() {
        viewModelScope.launch {
            prefs.setBreakTimer(0L, 20)
            _breakDismissedForPeriod.value = false
            val cal = Calendar.getInstance()
            val curMinutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
            val all = periods.value
            val upcoming = all.firstOrNull { !it.isCancelled && (it.startHour * 60 + it.startMinute) >= curMinutes - 15 }
            if (upcoming != null) {
                val origDuration = (upcoming.endHour * 60 + upcoming.endMinute) - (upcoming.startHour * 60 + upcoming.startMinute)
                val safeDur = origDuration.coerceAtLeast(45)
                val newEndTotal = curMinutes + safeDur
                db.subjectPeriodDao().update(
                    upcoming.copy(
                        startHour = curMinutes / 60,
                        startMinute = curMinutes % 60,
                        endHour = (newEndTotal / 60).coerceAtMost(23),
                        endMinute = newEndTotal % 60
                    )
                )
            }
            enqueueAndSync("TIMETABLE", "Unterricht vorgezogen (nur heute)")
            syncWatchSnapshot(overrideBreakStartMillis = 0L, overrideBreakMinutes = 20)
            showBanner("Unterricht beginnt jetzt. Nur der heutige Plan wurde angepasst; Folgetage bleiben regulär.")
        }
    }

    fun dismissBreakDecisionForNow() {
        _breakDismissedForPeriod.value = true
    }

    fun updatePeriodRoomOrSub(period: SubjectPeriodEntity, newRoom: String, cancelled: Boolean, substitutionNote: String) {
        viewModelScope.launch {
            val wasCancelled = period.isCancelled
            db.subjectPeriodDao().update(
                period.copy(
                    room = newRoom,
                    isCancelled = cancelled,
                    isSubstitution = substitutionNote.isNotBlank(),
                    substitutionNote = substitutionNote
                )
            )
            if (!wasCancelled && cancelled) {
                // Automatische Anpassung der nachfolgenden Stunden heute bei Stundenausfall
                val allPeriods = periods.value.sortedBy { it.orderIndex }
                val idx = allPeriods.indexOfFirst { it.id == period.id }
                if (idx >= 0 && idx + 1 < allPeriods.size) {
                    val next = allPeriods[idx + 1]
                    if (!next.isCancelled) {
                        val durMin = ((next.endHour * 60 + next.endMinute) - (next.startHour * 60 + next.startMinute)).coerceAtLeast(45)
                        val newStartMin = (period.startHour * 60 + period.startMinute).coerceAtLeast(8 * 60)
                        val newEndMin = (newStartMin + durMin).coerceAtMost(22 * 60)
                        db.subjectPeriodDao().update(
                            next.copy(
                                startHour = newStartMin / 60,
                                startMinute = newStartMin % 60,
                                endHour = newEndMin / 60,
                                endMinute = newEndMin % 60,
                                substitutionNote = (if (next.substitutionNote.isBlank()) "" else "${next.substitutionNote} • ") + "Vorgezogen nach Ausfall"
                            )
                        )
                    }
                }
            }
            enqueueAndSync("TIMETABLE", "Planänderung: ${period.ceCode} ($newRoom)")
            syncWatchSnapshot()
        }
    }

    fun addPeriod(subjectName: String, ceCode: String, room: String, teacher: String, startH: Int, startM: Int, endH: Int, endM: Int) {
        viewModelScope.launch {
            db.subjectPeriodDao().insert(
                SubjectPeriodEntity(
                    subjectName = subjectName,
                    ceCode = ceCode,
                    room = room,
                    teacher = teacher,
                    startHour = startH,
                    startMinute = startM,
                    endHour = endH,
                    endMinute = endM,
                    orderIndex = periods.value.size
                )
            )
            enqueueAndSync("TIMETABLE", "Stunde hinzugefügt: $subjectName")
            syncWatchSnapshot()
        }
    }

    // Homework
    fun addHomework(title: String, ceCode: String, description: String, daysFromNow: Int) {
        viewModelScope.launch {
            val due = System.currentTimeMillis() + daysFromNow * 86_400_000L
            db.homeworkDao().insert(
                HomeworkEntity(
                    title = title,
                    ceCode = ceCode,
                    description = description,
                    dueEpochMillis = due
                )
            )
            enqueueAndSync("HOMEWORK", "Aufgabe: $title")
            syncWatchSnapshot()
        }
    }

    fun completeHomework(item: HomeworkEntity) {
        viewModelScope.launch {
            db.homeworkDao().update(item.copy(isCompleted = true, updatedAtMillis = System.currentTimeMillis()))
            enqueueAndSync("HOMEWORK", "Erledigt: ${item.title}")
            syncWatchSnapshot()
        }
    }

    // Materials & Docs Crash-Recovery Autosave
    fun saveCollegeBlockDraft(text: String) {
        viewModelScope.launch {
            prefs.saveCollegeBlockDraft(text)
        }
    }

    fun updateMaterialContent(material: LearningMaterialEntity, newEditableText: String) {
        viewModelScope.launch {
            db.learningMaterialDao().update(
                material.copy(
                    editableContent = newEditableText,
                    updatedAtMillis = System.currentTimeMillis(),
                    lastOpenedMillis = System.currentTimeMillis()
                )
            )
            enqueueAndSync("DOC", "Gespeichert: ${material.title}")
        }
    }

    fun toggleFavorite(material: LearningMaterialEntity) {
        viewModelScope.launch {
            db.learningMaterialDao().update(material.copy(isFavorite = !material.isFavorite))
        }
    }

    fun toggleLearningPackage(material: LearningMaterialEntity) {
        viewModelScope.launch {
            db.learningMaterialDao().update(material.copy(isLearningPackage = !material.isLearningPackage))
        }
    }

    fun createNoteOrWorksheet(title: String, ceCode: String, category: MaterialCategory, original: String, editable: String) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val id = db.learningMaterialDao().insert(
                LearningMaterialEntity(
                    title = title,
                    ceCode = ceCode,
                    topicGroup = "Eigenes Material",
                    category = category.name,
                    originalContent = original,
                    editableContent = editable,
                    lastOpenedMillis = now,
                    updatedAtMillis = now
                )
            )
            _selectedMaterialId.value = id
            enqueueAndSync("MATERIAL", title)
        }
    }

    fun advanceTutorialStep(nextStep: Int) {
        viewModelScope.launch { prefs.setTutorialStep(nextStep) }
    }

    // AI Execution Gate (Privacy Mode + First-Use External Service Disclosure)
    private fun runProtectedAi(taskTitle: String, block: suspend () -> Unit) {
        val s = settings.value
        if (s.privacyModeEnabled) {
            _aiState.value = AiUiState.Error("Datenschutzmodus aktiv: Externe KI-Verarbeitung ist blockiert.")
            return
        }
        if (!s.externalAiDisclosureAccepted) {
            _pendingAiConsent.value = PendingAiAction(taskTitle) {
                viewModelScope.launch {
                    prefs.acceptAiDisclosure()
                    _pendingAiConsent.value = null
                    launchAiJob(taskTitle, block)
                }
            }
            return
        }
        launchAiJob(taskTitle, block)
    }

    fun dismissAiConsent() {
        _pendingAiConsent.value = null
    }

    fun clearAiState() {
        _aiState.value = AiUiState.Idle
    }

    private fun launchAiJob(taskTitle: String, block: suspend () -> Unit) {
        viewModelScope.launch {
            _aiState.value = AiUiState.Loading(taskTitle)
            val historyId = db.deviceSyncDao().insertAiHistory(
                AiTaskHistoryEntity(
                    taskTitle = taskTitle,
                    status = "RUNNING",
                    createdAtMillis = System.currentTimeMillis()
                )
            )
            try {
                block()
                val doneStatus = if (_aiState.value is AiUiState.Error) "FAILED" else "COMPLETED"
                val preview = when (val st = _aiState.value) {
                    is AiUiState.Success -> st.text.take(140)
                    is AiUiState.Error -> st.message.take(140)
                    else -> ""
                }
                db.deviceSyncDao().updateAiHistory(
                    AiTaskHistoryEntity(
                        id = historyId,
                        taskTitle = taskTitle,
                        status = doneStatus,
                        resultPreview = preview,
                        completedAtMillis = System.currentTimeMillis()
                    )
                )
            } catch (e: TimeoutCancellationException) {
                db.deviceSyncDao().updateAiHistory(
                    AiTaskHistoryEntity(
                        id = historyId,
                        taskTitle = taskTitle,
                        status = "FAILED",
                        resultPreview = "KI-Zeitüberschreitung",
                        completedAtMillis = System.currentTimeMillis()
                    )
                )
                _aiState.value = AiUiState.Error("KI-Zeitüberschreitung. Bitte erneut versuchen.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val msg = e.localizedMessage ?: "KI-Anfrage fehlgeschlagen."
                db.deviceSyncDao().updateAiHistory(
                    AiTaskHistoryEntity(
                        id = historyId,
                        taskTitle = taskTitle,
                        status = "FAILED",
                        resultPreview = msg.take(140),
                        completedAtMillis = System.currentTimeMillis()
                    )
                )
                _aiState.value = AiUiState.Error(msg)
            }
        }
    }

    fun deleteAiHistoryEntry(id: Long) {
        viewModelScope.launch { db.deviceSyncDao().deleteAiHistoryById(id) }
    }

    fun clearAllAiHistory() {
        viewModelScope.launch { db.deviceSyncDao().clearAllAiHistory() }
    }

    fun importPdfDocument(uri: Uri) {
        viewModelScope.launch {
            val imported = PdfReaderHelper.importPdfFromUri(getApplication(), uri)
            if (imported == null) {
                showBanner("PDF konnte nicht importiert werden.")
                return@launch
            }
            val now = System.currentTimeMillis()
            val defaultCe = ceFolders.value.firstOrNull()?.let { "${it.ceCode} • ${it.subjectName}" } ?: "Ohne CE"
            val entity = LearningMaterialEntity(
                title = imported.displayName,
                ceCode = defaultCe,
                topicGroup = "PDF-Dokument",
                category = MaterialCategory.PDF.name,
                chapterTitle = "Importierte PDF (${imported.pageCount} Seiten)",
                pageNumber = 1,
                totalPages = imported.pageCount,
                originalContent = "PDF lokal gespeichert (${imported.fileSizeBytes / 1024} KB). OCR-Volltextindexierung läuft…",
                editableContent = "",
                imageUri = imported.localPath,
                lastOpenedMillis = now,
                updatedAtMillis = now
            )
            val id = db.learningMaterialDao().insert(entity)
            _selectedMaterialId.value = id
            if (imported.fileSizeBytes > 100L * 1024L * 1024L) {
                showBanner("Hinweis: PDF > 100 MB. Cloud-Sync erfolgt ausschließlich im WLAN.")
            } else {
                showBanner("PDF „${imported.displayName}“ (${imported.pageCount} Seiten) importiert. Indexiere Volltext…")
            }

            // Hintergrund-OCR für Zentrale Offline-Suche
            val extractedOcr = PdfReaderHelper.extractPdfOcrText(imported.localPath, maxPages = 5)
            if (extractedOcr.isNotBlank()) {
                db.learningMaterialDao().update(
                    entity.copy(
                        id = id,
                        originalContent = extractedOcr,
                        ocrCorrectedText = extractedOcr,
                        updatedAtMillis = System.currentTimeMillis()
                    )
                )
            }
            enqueueAndSync("PDF_IMPORT", imported.displayName)
        }
    }

    fun importFachbuchPdf(uri: Uri) {
        viewModelScope.launch {
            val imported = PdfReaderHelper.importPdfFromUri(getApplication(), uri, subDir = "fachbuch")
            if (imported == null) {
                showBanner("Fachbuch-PDF konnte nicht geladen werden.")
                return@launch
            }
            prefs.saveFachbuchPdf(imported.localPath, imported.pageCount)
            prefs.saveFachbuchPage(0)
            showBanner("Fachbuch-PDF geladen (${imported.pageCount} Seiten). Startet am Cover (S. 0).")
        }
    }

    fun saveFachbuchPage(page: Int) {
        viewModelScope.launch { prefs.saveFachbuchPage(page) }
    }

    fun toggleFachbuchBookmark(page: Int) {
        viewModelScope.launch {
            val current = settings.value.fachbuchBookmarks
            val updated = if (page in current) current - page else current + page
            prefs.saveFachbuchBookmarks(updated)
        }
    }

    fun summarizeLearningPackage(
        ceCode: String,
        docs: List<LearningMaterialEntity>,
        attachments: List<AiAttachmentItem> = emptyList()
    ) {
        if (docs.isEmpty() && attachments.isEmpty()) return
        val title = "KI-Lernpaket-Zusammenfassung ($ceCode)"
        runProtectedAi(title) {
            val extracted = AiAttachmentHelper.extractFromAttachments(getApplication(), attachments)
            val joinedDocs = docs.joinToString("\n\n") {
                "Dokument: ${it.title} (${it.chapterTitle}, S. ${it.pageNumber})\nOriginal: ${it.originalContent}\nNotizen: ${it.editableContent}"
            }
            val attachmentBlock = if (extracted.textContext.isNotBlank()) {
                "\n\nAngehängte Fotos/Dateien (${extracted.summaryNames.joinToString(", ")}):\n${extracted.textContext}"
            } else if (extracted.bitmaps.isNotEmpty()) {
                "\n\nAngehängte Bilder/Seiten (${extracted.summaryNames.joinToString(", ")}) bitte direkt mit auslesen."
            } else ""

            val prompt = """
                Fasse die folgenden Lernmaterialien und angehängten Fotos/Dateien für $ceCode zusammen.
                Nenne verwendete Quellen (Dokument/Anhang & Seite), kennzeichne etwaige Widersprüche oder Unsicherheiten klar und füge am Ende 3 Prüfungsfragen für PFA 26.27b hinzu.
                
                $joinedDocs$attachmentBlock
            """.trimIndent()

            val outcome = aiRepo.streamMultimodalAnalysis(prompt, extracted.bitmaps) { partial ->
                _aiState.value = AiUiState.Streaming(title, partial)
            }
            val result = outcome.value
            if (result.isBlank()) {
                _aiState.value = AiUiState.Error("Die KI hat keine Zusammenfassung zurückgegeben.")
            } else {
                docs.firstOrNull()?.let { first ->
                    db.learningMaterialDao().update(first.copy(aiSummary = result))
                }
                _aiState.value = AiUiState.Success(title, result, outcome.notice)
            }
        }
    }

    fun extractHomeworkWithAi(
        rawText: String,
        defaultCe: String,
        attachments: List<AiAttachmentItem> = emptyList()
    ) {
        if (rawText.isBlank() && attachments.isEmpty()) return
        val title = "KI-Hausaufgaben-Erkennung"
        val fallbackCe = defaultCe.ifBlank { "Ohne CE" }
        runProtectedAi(title) {
            val extracted = AiAttachmentHelper.extractFromAttachments(getApplication(), attachments)
            val combined = buildString {
                if (rawText.isNotBlank()) appendLine(rawText.trim())
                if (extracted.textContext.isNotBlank()) appendLine(extracted.textContext)
            }.trim()

            val prompt = """
                Extrahiere alle Aufgaben / Hausaufgaben für PFA 26.27b aus diesen Notizen oder angehängten Fotos/Dateien.
                Gib JEDE Aufgabe exakt als eigene Zeile in diesem Format aus:
                TITEL | CE | BESCHREIBUNG | TAGE_BIS_FAELLIG
                Beispiel: Vitalzeichen-Protokoll ergänzen | CE 01 | Fallbeispiel 2 auswerten | 2
                Wichtig (Zero-CE-Regel): Falls kein CE explizit im Material steht, trage „$fallbackCe“ ein.

                Eingabetext & Anhänge:
                ${combined.ifBlank { "(Aufgaben direkt aus angehängten Bildern/PDF-Seiten auslesen)" }}
            """.trimIndent()

            val outcome = aiRepo.streamMultimodalAnalysis(prompt, extracted.bitmaps) { partial ->
                _aiState.value = AiUiState.Streaming(title, partial)
            }
            val result = outcome.value
            val parsedTasks = parseStructuredHomeworkLines(result, fallbackCe)
            if (parsedTasks.isNotEmpty()) {
                val now = System.currentTimeMillis()
                parsedTasks.forEach { task ->
                    db.homeworkDao().insert(task.copy(updatedAtMillis = now))
                }
                enqueueAndSync("HOMEWORK", "KI-Import: ${parsedTasks.size} Aufgaben")
                syncWatchSnapshot()
                _aiState.value = AiUiState.Success(
                    title,
                    "${parsedTasks.size} Hausaufgabe(n) aus Anhang/Text erkannt und gespeichert:\n$result",
                    outcome.notice
                )
            } else {
                _aiState.value = AiUiState.Success(title, result, outcome.notice)
            }
        }
    }

    private fun parseStructuredHomeworkLines(raw: String, fallbackCe: String): List<HomeworkEntity> {
        val now = System.currentTimeMillis()
        val out = mutableListOf<HomeworkEntity>()
        raw.lines().forEach { line ->
            val trimmed = line.trim().removePrefix("- ").removePrefix("* ").trim()
            val parts = trimmed.split("|").map { it.trim() }
            if (parts.size >= 2 && parts[0].isNotBlank() && !parts[0].startsWith("[Beispielantwort")) {
                val taskTitle = parts[0]
                val ce = parts.getOrNull(1)?.ifBlank { fallbackCe } ?: fallbackCe
                val desc = parts.getOrNull(2).orEmpty()
                val days = parts.getOrNull(3)?.filter(Char::isDigit)?.toIntOrNull()?.coerceIn(1, 90) ?: 2
                out.add(
                    HomeworkEntity(
                        title = taskTitle,
                        ceCode = ce,
                        description = desc,
                        dueEpochMillis = now + days * 86_400_000L
                    )
                )
            }
        }
        return out
    }

    fun extractNoteWithAi(
        titleHint: String,
        ceCode: String,
        existingText: String,
        attachments: List<AiAttachmentItem>,
        onAppendExtractedText: (String) -> Unit
    ) {
        if (existingText.isBlank() && attachments.isEmpty()) return
        val title = "KI-Dokumentenauslese (Collegeblock)"
        runProtectedAi(title) {
            val extracted = AiAttachmentHelper.extractFromAttachments(getApplication(), attachments)
            val combined = buildString {
                if (titleHint.isNotBlank()) appendLine("Thema: $titleHint")
                if (ceCode.isNotBlank()) appendLine("CE-Bereich: $ceCode")
                if (existingText.isNotBlank()) appendLine("Vorhandene Notizen:\n$existingText")
                if (extracted.textContext.isNotBlank()) appendLine(extracted.textContext)
            }.trim()

            val prompt = """
                Lies die angehängten Fotos/Dateien (Arbeitsblätter, Tafelbilder, PDFs oder Texte) vollständig aus und erstelle strukturierte Unterrichtsnotizen für PFA 26.27b auf Deutsch.
                Gliedere übersichtlich mit kurzen Überschriften, wichtigsten Definitionen, Praxisregeln und Merksätzen, sodass der Text direkt in den Collegeblock übernommen werden kann.

                Material:
                ${combined.ifBlank { "(Inhalt direkt aus den angehängten Bildern/Seiten auslesen)" }}
            """.trimIndent()

            val outcome = aiRepo.streamMultimodalAnalysis(prompt, extracted.bitmaps) { partial ->
                _aiState.value = AiUiState.Streaming(title, partial)
            }
            val result = outcome.value
            if (result.isBlank()) {
                _aiState.value = AiUiState.Error("Die KI konnte keinen Text aus dem Anhang auslesen.")
            } else {
                onAppendExtractedText(result)
                _aiState.value = AiUiState.Success(
                    title,
                    "Inhalt erfolgreich ausgelesen und in den Collegeblock eingefügt.",
                    outcome.notice
                )
            }
        }
    }

    fun summarizePdfWithAi(pdf: LearningMaterialEntity) {
        val title = "KI-PDF-Auslese: ${pdf.title}"
        runProtectedAi(title) {
            val renderedPages = if (pdf.imageUri.endsWith(".pdf", ignoreCase = true)) {
                (0 until pdf.totalPages.coerceAtMost(3)).mapNotNull { idx ->
                    PdfReaderHelper.renderPdfPage(pdf.imageUri, idx, maxWidth = 1100)
                }
            } else emptyList()

            val prompt = """
                Lies dieses importierte PDF-Dokument (${pdf.title}, ${pdf.totalPages} Seiten, ${pdf.ceCode}) aus und fasse die Kernaussagen strukturiert für PFA 26.27b zusammen.
                Ergänze 3 kurze Wiederholungsfragen.

                Bereits extrahierter Text:
                ${pdf.originalContent}
            """.trimIndent()

            val outcome = aiRepo.streamMultimodalAnalysis(prompt, renderedPages) { partial ->
                _aiState.value = AiUiState.Streaming(title, partial)
            }
            val result = outcome.value
            if (result.isBlank()) {
                _aiState.value = AiUiState.Error("PDF konnte von der KI nicht ausgelesen werden.")
            } else {
                db.learningMaterialDao().update(pdf.copy(aiSummary = result))
                _aiState.value = AiUiState.Success(title, result, outcome.notice)
            }
        }
    }

    fun explainGlossaryDeep(entry: GlossaryEntryEntity) {
        val title = "Fachvertiefung: ${entry.term}"
        runProtectedAi(title) {
            val prompt = "Erkläre den Pflegefachbegriff '${entry.term}' (${entry.ceCode}) vertieft für Pflegefachassistenz PFA 26.27b mit konkreten Beobachtungsmerkmalen, Vitalzeichen-Relevanz und Abgrenzung."
            val outcome = aiRepo.streamTextAnalysis(prompt) { partial ->
                _aiState.value = AiUiState.Streaming(title, partial)
            }
            val result = outcome.value
            if (result.isNotBlank()) {
                db.glossaryDao().update(entry.copy(detailedExplanation = result))
                _aiState.value = AiUiState.Success(title, result, outcome.notice)
            } else {
                _aiState.value = AiUiState.Error("Keine vertiefte Erklärung erhalten.")
            }
        }
    }

    fun analyzeImageWithAi(bitmap: Bitmap, label: String) {
        val title = "KI-Bildanalyse: $label"
        runProtectedAi(title) {
            val outcome = aiRepo.analyzeImageDiagram(bitmap, label)
            val result = outcome.value
            if (result.isBlank()) {
                _aiState.value = AiUiState.Error("Bildanalyse lieferte kein Ergebnis.")
            } else {
                _aiState.value = AiUiState.Success(title, result, outcome.notice)
            }
        }
    }

    fun analyzeSampleAnatomyDrawable(resId: Int, label: String) {
        val bmp = BitmapFactory.decodeResource(getApplication<Application>().resources, resId)
        if (bmp != null) {
            analyzeImageWithAi(bmp, label)
        }
    }

    fun runScanAiAnalysis(bitmap: Bitmap?, ocrNotes: String) {
        val title = "Scanner KI-Analyse & OCR-Prüfung"
        runProtectedAi(title) {
            val outcome = aiRepo.analyzeScannedDocument(bitmap, ocrNotes)
            val analysis = outcome.value
            _lastScanAnalysis.value = analysis
            _aiState.value = AiUiState.Success(
                title,
                "Typ: ${analysis.documentType}\nVorgeschlagene CE: ${analysis.suggestedCeCode}\nTitel: ${analysis.title}",
                outcome.notice
            )
        }
    }

    fun saveScanResultToLibrary(
        title: String,
        ceCode: String,
        originalOcr: String,
        correctedOcr: String,
        uncertainWords: String,
        savedImagePath: String
    ): Long {
        var insertedId = 0L
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            insertedId = db.learningMaterialDao().insert(
                LearningMaterialEntity(
                    title = title,
                    ceCode = ceCode,
                    topicGroup = "Scanner-Import",
                    category = MaterialCategory.SCAN.name,
                    chapterTitle = "Gescannt am ${SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.GERMAN).format(Date(now))}",
                    originalContent = originalOcr,
                    editableContent = correctedOcr,
                    ocrCorrectedText = correctedOcr,
                    uncertainWords = uncertainWords,
                    imageUri = savedImagePath,
                    lastOpenedMillis = now,
                    updatedAtMillis = now
                )
            )
            db.deviceSyncDao().insertNotification(
                NotificationLogEntity(
                    title = title,
                    message = "$ceCode • Lokal gespeichert & für Sync vorgemerkt",
                    isImportantSynced = false,
                    isRead = true
                )
            )
            enqueueAndSync("SCAN", title)
        }
        return insertedId
    }

    fun generateAiPresentation(
        topic: String,
        participants: List<String>,
        totalMinutes: Int,
        themeName: String,
        attachments: List<AiAttachmentItem> = emptyList()
    ) {
        val title = "KI-Präsentation: $topic"
        runProtectedAi(title) {
            val extracted = AiAttachmentHelper.extractFromAttachments(getApplication(), attachments)
            val docsContext = materials.value.take(4).joinToString("\n") {
                "${it.title} (S. ${it.pageNumber}): ${it.originalContent}"
            }
            val sourceContext = buildString {
                if (docsContext.isNotBlank()) appendLine(docsContext)
                if (extracted.textContext.isNotBlank()) {
                    appendLine("\nAngehängte Dateien/Fotos (${extracted.summaryNames.joinToString(", ")}):")
                    appendLine(extracted.textContext)
                }
            }.trim()

            val outcome = aiRepo.generateGroupPresentation(
                topic = topic,
                participantNames = participants,
                totalMinutes = totalMinutes,
                themeName = themeName,
                sourceContext = sourceContext,
                attachmentImages = extracted.bitmaps
            )
            val generated: GeneratedPresentation = outcome.value
            val slidesJson = encodeSlidesJson(generated.slides)
            val overviewJson = buildGroupOverviewJson(generated.slides, totalMinutes)
            val defaultCe = ceFolders.value.firstOrNull()?.let { "${it.ceCode} • ${it.subjectName}" } ?: "Ohne CE"
            db.presentationDao().insert(
                PresentationEntity(
                    title = generated.title,
                    ceCode = defaultCe,
                    themeName = themeName,
                    participantCount = participants.size,
                    totalDurationMinutes = totalMinutes,
                    slidesJson = slidesJson,
                    groupOverviewJson = overviewJson,
                    originalSlidesJson = slidesJson
                )
            )
            enqueueAndSync("PRESENTATION", generated.title)
            _aiState.value = AiUiState.Success(
                title,
                "Präsentation „${generated.title}“ mit ${generated.slides.size} Folien erstellt und gespeichert.",
                outcome.notice
            )
        }
    }

    fun updateSingleSlide(presentation: PresentationEntity, updatedSlides: List<PresentationSlide>) {
        viewModelScope.launch {
            val originalPreserved = presentation.originalSlidesJson.ifBlank { presentation.slidesJson }
            db.presentationDao().update(
                presentation.copy(
                    slidesJson = encodeSlidesJson(updatedSlides),
                    groupOverviewJson = buildGroupOverviewJson(updatedSlides, presentation.totalDurationMinutes),
                    originalSlidesJson = originalPreserved
                )
            )
        }
    }

    fun parseTimetableWithAi(
        rawText: String,
        attachments: List<AiAttachmentItem> = emptyList()
    ) {
        if (rawText.isBlank() && attachments.isEmpty()) return
        val title = "KI-Stundenplan-Erkennung"
        runProtectedAi(title) {
            val extracted = AiAttachmentHelper.extractFromAttachments(getApplication(), attachments)
            val combinedInput = buildString {
                if (rawText.isNotBlank()) appendLine(rawText.trim())
                if (extracted.textContext.isNotBlank()) appendLine(extracted.textContext)
            }.trim()

            val prompt = """
                Extrahiere alle Unterrichtsstunden für PFA 26.27b aus diesem Text oder den angehängten Fotos/PDFs/Dateien.
                Gib JEDE Stunde exakt als eigene Zeile in diesem Format aus:
                FACH | CE | RAUM | LEHRKRAFT | HH:MM-HH:MM
                Beispiel: Herz-Kreislauf | CE 03 • Anatomie & Pflege | R 204 | Fr. Dr. Weber | 08:00-09:30
                Falls kein CE erkennbar ist, schreibe „Ohne CE“.

                Eingabetext & Anhänge:
                ${combinedInput.ifBlank { "(Stundenplan direkt aus dem angehängten Foto bzw. Dokument auslesen)" }}
            """.trimIndent()
            val outcome = aiRepo.streamMultimodalAnalysis(prompt, extracted.bitmaps) { partial ->
                _aiState.value = AiUiState.Streaming(title, partial)
            }
            val result = outcome.value
            val parsedPeriods = parseStructuredTimetableLines(result, startingIndex = periods.value.size)
            if (parsedPeriods.isNotEmpty()) {
                db.subjectPeriodDao().insertAll(parsedPeriods)
                enqueueAndSync("TIMETABLE", "KI-Import: ${parsedPeriods.size} Stunden")
                syncWatchSnapshot()
                _aiState.value = AiUiState.Success(
                    title,
                    "${parsedPeriods.size} Stunden erkannt und direkt in den Stundenplan eingetragen:\n$result",
                    outcome.notice
                )
            } else {
                _aiState.value = AiUiState.Success(title, result, outcome.notice)
            }
        }
    }

    private fun parseStructuredTimetableLines(raw: String, startingIndex: Int): List<SubjectPeriodEntity> {
        val timeRegex = Regex("(\\d{1,2}):(\\d{2})\\s*[-–]\\s*(\\d{1,2}):(\\d{2})")
        val out = mutableListOf<SubjectPeriodEntity>()
        raw.lines().forEach { line ->
            val parts = line.split("|").map { it.trim() }
            if (parts.size >= 4) {
                val timePart = parts.lastOrNull { timeRegex.containsMatchIn(it) } ?: return@forEach
                val m = timeRegex.find(timePart) ?: return@forEach
                val sh = m.groupValues[1].toIntOrNull()?.coerceIn(0, 23) ?: return@forEach
                val sm = m.groupValues[2].toIntOrNull()?.coerceIn(0, 59) ?: return@forEach
                val eh = m.groupValues[3].toIntOrNull()?.coerceIn(0, 23) ?: return@forEach
                val em = m.groupValues[4].toIntOrNull()?.coerceIn(0, 59) ?: return@forEach
                out.add(
                    SubjectPeriodEntity(
                        subjectName = parts[0].ifBlank { "Unterricht" },
                        ceCode = parts.getOrNull(1)?.ifBlank { "Ohne CE" } ?: "Ohne CE",
                        room = parts.getOrNull(2)?.ifBlank { "R 101" } ?: "R 101",
                        teacher = parts.getOrNull(3)?.ifBlank { "Lehrkraft" } ?: "Lehrkraft",
                        startHour = sh,
                        startMinute = sm,
                        endHour = eh,
                        endMinute = em,
                        orderIndex = startingIndex + out.size
                    )
                )
            }
        }
        return out
    }

    // Device Pairing (Max 4 Endpoints), Watch Cheat Sheets & Sync
    fun pairNewDevice(name: String, endpointType: String, pinConfirm: String) {
        viewModelScope.launch {
            val s = settings.value
            if (s.isPinLockEnabled && s.appPinHash.isNotBlank() &&
                !com.example.kiosk.PinAuthenticationManager.verifyPin(pinConfirm, s.appPinHash)
            ) {
                showBanner("Kopplung abgelehnt: Geräte-PIN stimmt nicht überein.")
                return@launch
            }
            val activeCount = db.deviceSyncDao().countActiveDevices()
            if (activeCount >= 4) {
                showBanner("Maximal 4 verbundene Endpunkte zulässig. Bitte zuerst ein Gerät sperren.")
                return@launch
            }
            val insertedId = db.deviceSyncDao().insertDevice(
                PairedDeviceEntity(
                    deviceName = name.ifBlank { "Neues Endgerät" },
                    endpointType = endpointType,
                    isConnected = true
                )
            )
            val cfg = SupabaseEndpointConfig(s.supabaseUrl.trim(), s.supabaseAnonKey.trim(), s.supabaseAccessToken.trim())
            if (cfg.isConfigured && cfg.accessToken.isNotBlank()) {
                supabaseClient.syncDeviceStatus(
                    config = cfg,
                    deviceCode = "DEV-$insertedId",
                    deviceName = name.ifBlank { "Neues Endgerät" },
                    endpointType = endpointType,
                    isRevoked = false
                )
            }
            enqueueAndSync("DEVICE_PAIR", "Gerät gekoppelt: $name")
            syncWatchSnapshot()
        }
    }

    fun renameDevice(device: PairedDeviceEntity, newName: String) {
        viewModelScope.launch {
            db.deviceSyncDao().updateDevice(device.copy(deviceName = newName.trim().ifEmpty { device.deviceName }))
        }
    }

    fun lockAndRevokeDevice(device: PairedDeviceEntity) {
        viewModelScope.launch {
            db.deviceSyncDao().updateDevice(
                device.copy(isLockedOrRevoked = true, isConnected = false)
            )
            db.deviceSyncDao().insertNotification(
                NotificationLogEntity(
                    title = "Sicherheitsmeldung: Gerät gesperrt",
                    message = "${device.deviceName} wurde sofort abgemeldet und für Sync gesperrt.",
                    isImportantSynced = true,
                    isRead = false
                )
            )
            val s = settings.value
            val cfg = SupabaseEndpointConfig(s.supabaseUrl.trim(), s.supabaseAnonKey.trim(), s.supabaseAccessToken.trim())
            if (cfg.isConfigured && cfg.accessToken.isNotBlank()) {
                supabaseClient.syncDeviceStatus(
                    config = cfg,
                    deviceCode = "DEV-${device.id}",
                    deviceName = device.deviceName,
                    endpointType = device.endpointType,
                    isRevoked = true
                )
            }
            enqueueAndSync("DEVICE_REVOKE", "Gerät gesperrt: ${device.deviceName}")
        }
    }

    fun addCheatSheet(title: String, ceCode: String, points: String) {
        viewModelScope.launch {
            db.deviceSyncDao().insertCheatSheet(
                WatchCheatSheetEntity(title = title, ceCode = ceCode, concisePoints = points)
            )
            enqueueAndSync("WATCH_SPICKER", title)
            syncWatchSnapshot()
        }
    }

    fun markNotificationRead(log: NotificationLogEntity) {
        viewModelScope.launch {
            db.deviceSyncDao().updateNotification(log.copy(isRead = true))
        }
    }

    fun deleteNotification(log: NotificationLogEntity) {
        viewModelScope.launch { db.deviceSyncDao().deleteNotification(log.id) }
    }

    fun clearAllNotifications() {
        viewModelScope.launch { db.deviceSyncDao().clearAllNotifications() }
    }

    fun resolveConflictKeepLocal(conflict: SyncConflictEntity) {
        viewModelScope.launch {
            db.deviceSyncDao().updateConflict(conflict.copy(isResolved = true))
            showBanner("Konflikt gelöst: Lokale Version beibehalten.")
        }
    }

    fun resolveConflictKeepRemote(conflict: SyncConflictEntity) {
        viewModelScope.launch {
            val mat = materials.value.firstOrNull { it.id == conflict.localMaterialId }
            if (mat != null) {
                db.learningMaterialDao().update(
                    mat.copy(
                        editableContent = conflict.remoteContent,
                        updatedAtMillis = System.currentTimeMillis()
                    )
                )
            }
            db.deviceSyncDao().updateConflict(conflict.copy(isResolved = true))
            showBanner("Konflikt gelöst: Version von ${conflict.sourceDevice} übernommen.")
        }
    }

    fun resolveConflictMergeBoth(conflict: SyncConflictEntity) {
        viewModelScope.launch {
            val merged = SkoolzzDomainRules.mergeConflictPreservingBoth(
                conflict.localContent,
                conflict.remoteContent,
                conflict.sourceDevice
            )
            val mat = materials.value.firstOrNull { it.id == conflict.localMaterialId }
            if (mat != null) {
                db.learningMaterialDao().update(
                    mat.copy(
                        editableContent = merged,
                        updatedAtMillis = System.currentTimeMillis()
                    )
                )
            }
            db.deviceSyncDao().updateConflict(conflict.copy(isResolved = true))
            showBanner("Beide Versionen verlustfrei zusammengeführt.")
        }
    }

    fun buildCurrentWatchSnapshotJson(
        overrideBreakStartMillis: Long? = null,
        overrideBreakMinutes: Int? = null
    ): String {
        val currentSettings = settings.value
        val now = System.currentTimeMillis()
        val sortedPeriods = periods.value.filter { !it.isCancelled }.sortedBy { it.startHour * 60 + it.startMinute }
        val cal = Calendar.getInstance().apply { timeInMillis = now }
        val nowMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val activePeriod = sortedPeriods.firstOrNull { p ->
            nowMin in (p.startHour * 60 + p.startMinute)..(p.endHour * 60 + p.endMinute)
        } ?: sortedPeriods.firstOrNull { p -> (p.startHour * 60 + p.startMinute) >= nowMin } ?: sortedPeriods.firstOrNull()
        val nextPeriod = activePeriod?.let { cur ->
            val idx = sortedPeriods.indexOf(cur)
            sortedPeriods.getOrNull(idx + 1)
        }
        val dateFmt = SimpleDateFormat("dd.MM.", Locale.GERMAN)
        val hwList = homework.value
        val sheets = cheatSheets.value
        val snap = WatchSyncedSnapshot(
            currentSubject = activePeriod?.subjectName.orEmpty(),
            currentRoom = activePeriod?.room.orEmpty(),
            currentTimeRange = activePeriod?.let {
                String.format(Locale.GERMAN, "%02d:%02d–%02d:%02d", it.startHour, it.startMinute, it.endHour, it.endMinute)
            }.orEmpty(),
            nextSubject = nextPeriod?.subjectName.orEmpty(),
            breakStartMillis = overrideBreakStartMillis ?: currentSettings.breakStartMillis,
            breakDurationMinutes = overrideBreakMinutes ?: currentSettings.breakDurationMinutes,
            openHomeworkCount = hwList.count { !it.isCompleted },
            overdueCount = hwList.count { !it.isCompleted && it.dueEpochMillis < now },
            periods = sortedPeriods.map {
                WatchPeriodPayload(it.subjectName, it.ceCode, it.room, it.startHour, it.startMinute, it.endHour, it.endMinute)
            },
            homework = hwList.map {
                WatchHomeworkPayload(
                    id = it.id,
                    title = it.title,
                    dueLabel = dateFmt.format(Date(it.dueEpochMillis)),
                    isOverdue = !it.isCompleted && it.dueEpochMillis < now,
                    isCompleted = it.isCompleted
                )
            },
            cheatSheets = sheets.map {
                WatchCheatSheetPayload(it.title, it.ceCode, it.concisePoints)
            },
            updatedAtMillis = now
        )
        return snap.toJson()
    }

    private fun syncWatchSnapshot(
        overrideBreakStartMillis: Long? = null,
        overrideBreakMinutes: Int? = null
    ) {
        viewModelScope.launch {
            val payloadJson = buildCurrentWatchSnapshotJson(overrideBreakStartMillis, overrideBreakMinutes)
            enqueueAndSync(
                entityType = SkoolzzContracts.ENTITY_WATCH_SNAPSHOT,
                summary = "Watch-Snapshot (${periods.value.size} Std., ${homework.value.count { !it.isCompleted }} Aufg.)",
                payloadJson = payloadJson
            )
        }
    }

    private fun enqueueAndSync(entityType: String, summary: String, payloadJson: String = "") {
        viewModelScope.launch {
            val sizeBase = if (payloadJson.isNotBlank()) payloadJson.length.toLong() else (summary.length * 16L)
            db.deviceSyncDao().enqueueSync(
                SyncQueueEntity(
                    entityType = entityType,
                    summary = summary,
                    payloadSizeBytes = sizeBase.coerceAtLeast(256L),
                    payloadJson = payloadJson,
                    status = if (_systemStatus.value.isOnline) "PENDING" else "RETRYING"
                )
            )
            val hasCloud = settings.value.supabaseUrl.startsWith("https://") && settings.value.supabaseAnonKey.isNotBlank()
            if (hasCloud && _systemStatus.value.isWifi) {
                _systemStatus.value = _systemStatus.value.copy(isSyncing = true)
                runCatching { SkoolzzSyncWorker.enqueueImmediateWifiSync(getApplication()) }
                delay(500L)
                val timeLabel = SimpleDateFormat("HH:mm", Locale.GERMAN).format(Date())
                _systemStatus.value = _systemStatus.value.copy(
                    isSyncing = false,
                    lastSyncLabel = "Heute, $timeLabel"
                )
            } else {
                _systemStatus.value = _systemStatus.value.copy(
                    isSyncing = false,
                    lastSyncLabel = if (hasCloud) "Wartet auf WLAN" else "Offline (nicht verbunden)"
                )
            }
        }
    }

    // Settings, PIN, School Mode, NPC
    fun setPrivacyMode(enabled: Boolean) {
        viewModelScope.launch { prefs.updatePrivacyMode(enabled) }
    }

    fun updateTheme(style: AppThemeStyle, darkMode: Boolean, highContrast: Boolean) {
        viewModelScope.launch { prefs.updateTheme(style, darkMode, highContrast) }
    }

    fun updateFontScale(scale: Float) {
        viewModelScope.launch { prefs.updateFontScale(scale) }
    }

    fun updateSmokeDim(dim: Float) {
        viewModelScope.launch { prefs.updateSmokeDim(dim) }
    }

    fun updateProfile(email: String, displayName: String, avatarIndex: Int, lockAvatar: Boolean) {
        viewModelScope.launch { prefs.updateProfile(email, displayName, avatarIndex, lockAvatar) }
    }

    fun updatePinSettings(enabled: Boolean, newPin: String? = null) {
        viewModelScope.launch { prefs.updatePinSettings(enabled, newPin) }
    }

    fun submitPinAttempt(entered: String): Boolean {
        val s = settings.value
        val now = System.currentTimeMillis()
        if (now < s.pinCooldownUntilMillis) return false
        val ok = com.example.kiosk.PinAuthenticationManager.verifyPin(entered, s.appPinHash)
        viewModelScope.launch { prefs.recordPinAttempt(ok, now) }
        if (ok) {
            _isPinUnlocked.value = true
            registerUserInteraction()
        }
        return ok
    }

    fun unlockViaBiometric() {
        _isPinUnlocked.value = true
        registerUserInteraction()
    }

    fun requestSuperPukRecovery(): Pair<Boolean, String> {
        val s = settings.value
        val now = System.currentTimeMillis()
        if ((now - s.superPukLastSentAtMillis) < 60_000L) {
            return false to "Bitte warte 60 Sekunden bis zur nächsten Einmalcode-Anfrage."
        }
        val code = (100_000 + SecureRandom().nextInt(900_000)).toString()
        val cfg = SupabaseEndpointConfig(
            projectUrl = s.supabaseUrl.trim(),
            anonKey = s.supabaseAnonKey.trim(),
            accessToken = s.supabaseAccessToken.trim()
        )
        viewModelScope.launch {
            prefs.issueOneTimeSuperPuk(code, now)
            var emailDispatched = false
            if (cfg.isConfigured && s.email.isNotBlank()) {
                val payload = JSONObject().apply {
                    put("email", s.email.trim())
                    put("code", code)
                    put("expiresMinutes", 10)
                }.toString()
                val res = SupabaseSyncClient().invokeEdgeFunction(cfg, "send-super-puk", payload)
                emailDispatched = res.success
            }
            db.deviceSyncDao().insertNotification(
                NotificationLogEntity(
                    title = if (emailDispatched) "Super-PUK per E-Mail & lokal erstellt" else "Super-PUK Einmalcode erstellt",
                    message = if (emailDispatched) {
                        "Einmalcode (10 Min gültig) an ${s.email} gesendet & im Protokoll gesichert: $code"
                    } else {
                        "Gültig für 10 Min für ${s.email}: $code"
                    },
                    isImportantSynced = emailDispatched,
                    isRead = false
                )
            )
        }
        val statusMsg = if (cfg.isConfigured && s.email.isNotBlank()) {
            "Einmalcode (10 Min gültig) wird an ${s.email} (Supabase Edge Function) gesendet und lokal protokolliert."
        } else {
            "Einmalcode (10 Min gültig) wurde angefordert und im lokalen Sicherheitsprotokoll hinterlegt."
        }
        return true to statusMsg
    }

    fun recoverWithSuperPuk(enteredPuk: String, newPin: String): Boolean {
        val s = settings.value
        val now = System.currentTimeMillis()
        if (SkoolzzDomainRules.isSuperPukValid(enteredPuk, s.superPukCode, s.superPukExpiresAtMillis, now) &&
            newPin.length == 4
        ) {
            viewModelScope.launch {
                prefs.consumeSuperPuk()
                prefs.updatePinSettings(enabled = s.isPinLockEnabled, newPin = newPin)
                db.deviceSyncDao().insertNotification(
                    NotificationLogEntity(
                        title = "Sicherheitsmeldung: PIN zurückgesetzt",
                        message = "App-PIN per einmaligem Super-PUK aktualisiert.",
                        isImportantSynced = true,
                        isRead = false
                    )
                )
            }
            _isPinUnlocked.value = true
            return true
        }
        return false
    }

    fun updateAccountPassword(rawPassword: String) {
        if (rawPassword.length < 6) {
            showBanner("Kontopasswort muss mindestens 6 Zeichen lang sein.")
            return
        }
        val hash = SkoolzzVaultCrypto.sha256Hex(rawPassword.toByteArray(Charsets.UTF_8))
        val s = settings.value
        val cfg = SupabaseEndpointConfig(s.supabaseUrl.trim(), s.supabaseAnonKey.trim(), s.supabaseAccessToken.trim())
        viewModelScope.launch {
            prefs.saveAccountPasswordHash(hash)
            if (cfg.isConfigured && cfg.accessToken.isNotBlank()) {
                val res = supabaseClient.updateUserPassword(cfg, rawPassword)
                showBanner(res.message)
            } else {
                showBanner("Kontopasswort sicher (SHA-256) hinterlegt.")
            }
        }
    }

    fun reauthenticateSession(pinOrPassword: String): Boolean {
        val s = settings.value
        val matchesPin = com.example.kiosk.PinAuthenticationManager.verifyPin(pinOrPassword, s.appPinHash)
        val matchesPass = s.accountPasswordHash.isNotBlank() &&
            SkoolzzVaultCrypto.sha256Hex(pinOrPassword.toByteArray(Charsets.UTF_8)) == s.accountPasswordHash
        val ok = matchesPin || matchesPass
        if (ok) {
            val now = System.currentTimeMillis()
            viewModelScope.launch { prefs.setSignedIn(signedIn = true, nowMillis = now) }
            _isPinUnlocked.value = true
        }
        return ok
    }

    fun reauthenticateViaBiometric() {
        val now = System.currentTimeMillis()
        viewModelScope.launch { prefs.setSignedIn(signedIn = true, nowMillis = now) }
        _isPinUnlocked.value = true
    }

    fun signOutSession() {
        val now = System.currentTimeMillis()
        val s = settings.value
        viewModelScope.launch {
            if (s.supabaseUrl.startsWith("https://") && s.supabaseAnonKey.isNotBlank() && s.supabaseAccessToken.isNotBlank()) {
                supabaseClient.signOut(SupabaseEndpointConfig(s.supabaseUrl, s.supabaseAnonKey, s.supabaseAccessToken))
            }
            prefs.updateSupabaseSession("", s.supabaseUserId)
            prefs.setSignedIn(signedIn = false, nowMillis = now)
        }
        _isPinUnlocked.value = false
    }

    fun updateSupabaseConfig(url: String, anonKey: String) {
        viewModelScope.launch {
            prefs.updateSupabaseConfig(url, anonKey)
            val configured = url.trim().startsWith("https://") && anonKey.trim().isNotBlank()
            if (configured && _systemStatus.value.isWifi && syncQueue.value.any { it.status != "SYNCED" }) {
                runCatching { SkoolzzSyncWorker.enqueueImmediateWifiSync(getApplication()) }
            }
            _systemStatus.value = _systemStatus.value.copy(
                lastSyncLabel = if (configured) "Bereit (WLAN)" else "Nicht verbunden"
            )
            showBanner(
                if (configured) "Supabase-Konfiguration (Auth, Sync & Edge) gespeichert."
                else "Cloud-Sync getrennt (reiner Offline-Betrieb)."
            )
        }
    }

    fun testSupabaseConnection(url: String, anonKey: String) {
        viewModelScope.launch {
            _supabaseTestStatus.value = "Prüfe Verbindung & Tabelle skoolzz_sync_records…"
            val cfg = SupabaseEndpointConfig(
                projectUrl = url.trim(),
                anonKey = anonKey.trim(),
                accessToken = settings.value.supabaseAccessToken.trim()
            )
            val res = supabaseClient.testConnection(cfg)
            _supabaseTestStatus.value = res.message
            showBanner(res.message)
        }
    }

    fun completeOnboardingSetup(
        email: String,
        displayName: String,
        password: String,
        avatarIndex: Int,
        lockAvatar: Boolean,
        appPin: String,
        enablePin: Boolean,
        firstSubject: String,
        firstCe: String,
        firstRoom: String,
        firstTeacher: String,
        firstStartTime: String,
        firstEndTime: String,
        supabaseUrl: String,
        supabaseAnonKey: String
    ) {
        val passwordHash = if (password.isNotBlank()) {
            SkoolzzVaultCrypto.sha256Hex(password.toByteArray(Charsets.UTF_8))
        } else ""
        viewModelScope.launch {
            prefs.completeOnboarding(
                email = email,
                displayName = displayName,
                passwordHash = passwordHash,
                avatarIndex = avatarIndex,
                lockAvatar = lockAvatar,
                appPin = appPin,
                enablePin = enablePin,
                supabaseUrl = supabaseUrl,
                supabaseAnonKey = supabaseAnonKey
            )
            if (firstSubject.isNotBlank()) {
                val startParts = firstStartTime.split(":").mapNotNull { it.trim().toIntOrNull() }
                val endParts = firstEndTime.split(":").mapNotNull { it.trim().toIntOrNull() }
                val sh = startParts.getOrNull(0)?.coerceIn(0, 23) ?: 8
                val sm = startParts.getOrNull(1)?.coerceIn(0, 59) ?: 0
                val eh = endParts.getOrNull(0)?.coerceIn(0, 23) ?: 9
                val em = endParts.getOrNull(1)?.coerceIn(0, 59) ?: 30
                db.subjectPeriodDao().insert(
                    SubjectPeriodEntity(
                        subjectName = firstSubject.trim(),
                        ceCode = firstCe.trim().ifBlank { "Ohne CE" },
                        room = firstRoom.trim().ifBlank { "—" },
                        teacher = firstTeacher.trim().ifBlank { "—" },
                        startHour = sh,
                        startMinute = sm,
                        endHour = eh,
                        endMinute = em,
                        orderIndex = 0
                    )
                )
            }
            val cfg = SupabaseEndpointConfig(supabaseUrl.trim(), supabaseAnonKey.trim())
            _systemStatus.value = _systemStatus.value.copy(
                lastSyncLabel = if (cfg.isConfigured) "Bereit (WLAN)" else "Nicht verbunden"
            )
            _isPinUnlocked.value = true
            _currentSection.value = AppSection.DASHBOARD

            if (cfg.isConfigured && email.isNotBlank() && password.length >= 6) {
                val authRes = supabaseClient.signUpWithEmail(cfg, email, password, displayName)
                if (authRes.success) {
                    prefs.updateSupabaseSession(authRes.accessToken, authRes.userId)
                    showBanner("${authRes.message} Fachbuch (S. 0–688) bereit.")
                } else {
                    showBanner("Lokal eingerichtet. Supabase-Hinweis: ${authRes.message}")
                }
            } else {
                showBanner("Registrierung abgeschlossen. Dein Fachbuch (S. 0–688) ist bereit.")
            }
        }
    }

    fun signInFromAuthScreen(
        email: String,
        passwordOrPin: String,
        supabaseUrl: String,
        supabaseAnonKey: String,
        onResult: (Boolean, String) -> Unit
    ) {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || passwordOrPin.length < 4) {
            onResult(false, "Bitte gültige E-Mail-Adresse und Passwort/PIN eingeben.")
            return
        }
        val current = settings.value
        val effectiveUrl = supabaseUrl.ifBlank { current.supabaseUrl }.trim()
        val effectiveKey = supabaseAnonKey.ifBlank { current.supabaseAnonKey }.trim()
        val cfg = SupabaseEndpointConfig(effectiveUrl, effectiveKey)
        val candidateHash = SkoolzzVaultCrypto.sha256Hex(passwordOrPin.toByteArray(Charsets.UTF_8))

        fun matchesLocalCredentials(): Boolean {
            if (current.accountPasswordHash.isBlank() && current.appPinHash.isBlank()) return false
            val emailMatch = current.email.isBlank() || current.email.equals(cleanEmail, ignoreCase = true)
            val passMatch = (current.accountPasswordHash.isNotBlank() && candidateHash == current.accountPasswordHash) ||
                com.example.kiosk.PinAuthenticationManager.verifyPin(passwordOrPin, current.appPinHash)
            return emailMatch && passMatch
        }

        viewModelScope.launch {
            var accessToken = ""
            var userId = current.supabaseUserId
            var banner = "Erfolgreich in \$koolZZ HS angemeldet."

            if (cfg.isConfigured && passwordOrPin.length >= 6) {
                val authRes = supabaseClient.signInWithPassword(cfg, cleanEmail, passwordOrPin)
                if (authRes.success) {
                    accessToken = authRes.accessToken
                    userId = authRes.userId
                    banner = authRes.message
                } else if (authRes.message.contains("offline", ignoreCase = true) && matchesLocalCredentials()) {
                    banner = "Offline lokal angemeldet (${authRes.message})"
                } else {
                    onResult(false, authRes.message)
                    return@launch
                }
            } else if (current.accountPasswordHash.isNotBlank() && !matchesLocalCredentials()) {
                onResult(false, "E-Mail oder Passwort/PIN stimmt nicht.")
                return@launch
            }

            prefs.completeOnboarding(
                email = cleanEmail,
                displayName = current.displayName.ifBlank { cleanEmail.substringBefore("@") },
                passwordHash = current.accountPasswordHash.ifBlank { candidateHash },
                avatarIndex = current.avatarIndex,
                lockAvatar = current.isAvatarLocked,
                appPin = "",
                enablePin = current.isPinLockEnabled,
                supabaseUrl = effectiveUrl,
                supabaseAnonKey = effectiveKey
            )
            if (accessToken.isNotBlank() || userId.isNotBlank()) {
                prefs.updateSupabaseSession(accessToken, userId)
            }
            _systemStatus.value = _systemStatus.value.copy(
                lastSyncLabel = if (cfg.isConfigured) "Bereit (WLAN)" else "Nicht verbunden"
            )
            _isPinUnlocked.value = true
            _currentSection.value = AppSection.DASHBOARD
            showBanner(banner)
            onResult(true, banner)
        }
    }

    fun resetAllAppDataToZero() {
        val s = settings.value
        val cfg = SupabaseEndpointConfig(s.supabaseUrl.trim(), s.supabaseAnonKey.trim(), s.supabaseAccessToken.trim())
        viewModelScope.launch {
            if (cfg.isConfigured && cfg.accessToken.isNotBlank()) {
                supabaseClient.deleteOwnRecords(cfg, "skoolzz_sync_records")
                supabaseClient.signOut(cfg)
            }
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                db.clearAllTables()
                SkoolzzDatabase.seedFachbuchOnly(db)
            }
            prefs.resetAllToZero()
            tabletStateManager.setOperatingMode(com.example.kiosk.TabletOperatingMode.NORMALER_TABLETMODUS)
            tabletStateManager.clearRecoveryLoopBlock()
            _currentSection.value = AppSection.DASHBOARD
            _sectionHistory.value = emptyList()
            _isPinUnlocked.value = true
            _systemStatus.value = _systemStatus.value.copy(lastSyncLabel = "Nicht verbunden")
            showBanner("Alle Daten auf 0 zurückgesetzt (Fachbuch bleibt erhalten).")
        }
    }

    fun clearRecoveryLoopBlock() {
        tabletStateManager.clearRecoveryLoopBlock()
    }

    fun createCeFolder(
        subjectName: String,
        ceCode: String,
        chapterTitle: String,
        startPage: Int,
        endPage: Int,
        notes: String
    ) {
        val cleanSubject = subjectName.trim()
        val cleanCe = ceCode.trim().ifBlank { cleanSubject }
        if (cleanSubject.isBlank() || cleanCe.isBlank()) {
            showBanner("Bitte Fachname und CE-Bezeichnung angeben.")
            return
        }
        val maxPages = settings.value.fachbuchTotalPages.coerceAtLeast(1)
        val safeStart = startPage.coerceIn(1, maxPages)
        val safeEnd = endPage.coerceIn(safeStart, maxPages)
        val cleanChapter = chapterTitle.trim().ifBlank { cleanSubject }

        viewModelScope.launch {
            db.ceFolderDao().insert(
                CeFolderEntity(
                    subjectName = cleanSubject,
                    ceCode = cleanCe,
                    chapterTitle = cleanChapter,
                    startPage = safeStart,
                    endPage = safeEnd,
                    notes = notes.trim()
                )
            )
            // Aktuelle CE-Zuteilung im Fachbuch-Datensatz aktualisieren
            val allFolders = db.ceFolderDao().observeAllFolders().first()
            val summaryCe = allFolders.joinToString(", ") { it.ceCode }.ifBlank { "" }
            val fachbuch = db.learningMaterialDao().observeAllMaterials().first()
                .firstOrNull { it.category == MaterialCategory.FACHBUCH.name }
            if (fachbuch != null) {
                db.learningMaterialDao().update(
                    fachbuch.copy(
                        ceCode = summaryCe,
                        updatedAtMillis = System.currentTimeMillis()
                    )
                )
            }
            enqueueAndSync("CE_FOLDER", "Mappe erstellt: $cleanSubject ($cleanCe, S. $safeStart–$safeEnd)")
            showBanner("Mappe „$cleanSubject“ ($cleanCe) erstellt und Fachbuch S. $safeStart–$safeEnd zugeteilt.")
        }
    }

    fun deleteCeFolder(folderId: Long) {
        viewModelScope.launch {
            db.ceFolderDao().deleteById(folderId)
            val remaining = db.ceFolderDao().observeAllFolders().first()
            val summaryCe = remaining.joinToString(", ") { it.ceCode }
            val fachbuch = db.learningMaterialDao().observeAllMaterials().first()
                .firstOrNull { it.category == MaterialCategory.FACHBUCH.name }
            if (fachbuch != null) {
                db.learningMaterialDao().update(
                    fachbuch.copy(
                        ceCode = summaryCe,
                        updatedAtMillis = System.currentTimeMillis()
                    )
                )
            }
            showBanner("Mappe entfernt – Fachbuch-Kapitel aktualisiert.")
        }
    }

    fun startSchoolMode(restoreLast: Boolean) {
        val currentSettings = settings.value
        if (currentSettings.appPinHash.isBlank()) {
            showBanner("Bitte zuerst unter Einstellungen eine 4-stellige App-PIN festlegen, bevor der Schulmodus gesperrt wird.")
            navigateTo(AppSection.EINSTELLUNGEN)
            return
        }
        viewModelScope.launch {
            _showSchoolRestorePrompt.value = false
            val savedSection = tabletStateManager.getLastActiveSection().ifBlank { currentSettings.lastSchoolSection }
            val targetSection = if (restoreLast) {
                AppSection.entries.firstOrNull { it.name == savedSection } ?: AppSection.SCHULMODUS
            } else {
                AppSection.SCHULMODUS
            }
            tabletStateManager.clearRecoveryLoopBlock()
            tabletStateManager.setOperatingMode(com.example.kiosk.TabletOperatingMode.SCHULMODUS_AKTIV)
            tabletStateManager.setLastActiveSection(targetSection.name)
            prefs.setSchoolMode(true, targetSection.name)
            navigateTo(targetSection)
        }
    }

    fun exitSchoolMode(enteredPin: String): Boolean {
        val s = settings.value
        val now = System.currentTimeMillis()
        when (
            com.example.kiosk.SecureExitManager.authorizePinExit(
                enteredPin = enteredPin,
                storedPinHash = s.appPinHash,
                failedAttempts = s.failedPinAttempts,
                cooldownUntilMillis = s.pinCooldownUntilMillis,
                nowMillis = now
            )
        ) {
            com.example.kiosk.SecureExitManager.ExitAuthorizationResult.Authorized -> {
                tabletStateManager.setOperatingMode(com.example.kiosk.TabletOperatingMode.SCHULENDE_AUTORISIERT)
                viewModelScope.launch {
                    prefs.recordPinAttempt(true, now)
                    prefs.setSchoolMode(false, AppSection.DASHBOARD.name)
                    tabletStateManager.setOperatingMode(com.example.kiosk.TabletOperatingMode.NORMALER_TABLETMODUS)
                    navigateTo(AppSection.DASHBOARD)
                }
                return true
            }
            com.example.kiosk.SecureExitManager.ExitAuthorizationResult.InvalidPin -> {
                viewModelScope.launch { prefs.recordPinAttempt(false, now) }
                return false
            }
            com.example.kiosk.SecureExitManager.ExitAuthorizationResult.CooldownActive -> {
                showBanner("PIN-Wartezeit aktiv (60 Sekunden nach Fehlversuch). Schulmodus bleibt aktiv.")
                return false
            }
            com.example.kiosk.SecureExitManager.ExitAuthorizationResult.LockedForSuperPuk -> {
                showBanner("5 Fehlversuche erreicht – bitte per Super-PUK entsperren.")
                return false
            }
        }
    }

    fun exitSchoolModeViaBiometric() {
        tabletStateManager.setOperatingMode(com.example.kiosk.TabletOperatingMode.SCHULENDE_AUTORISIERT)
        viewModelScope.launch {
            prefs.setSchoolMode(false, AppSection.DASHBOARD.name)
            tabletStateManager.setOperatingMode(com.example.kiosk.TabletOperatingMode.NORMALER_TABLETMODUS)
            navigateTo(AppSection.DASHBOARD)
        }
    }

    fun dismissSchoolRestorePrompt() {
        _showSchoolRestorePrompt.value = false
        // Regulärer Neustart beendet den Kiosk-/Schulmodus NIEMALS ohne PIN-Autorisierung (§9).
        tabletStateManager.setOperatingMode(com.example.kiosk.TabletOperatingMode.SCHULMODUS_AKTIV)
        tabletStateManager.setLastActiveSection(AppSection.SCHULMODUS.name)
        viewModelScope.launch {
            prefs.setSchoolMode(true, AppSection.SCHULMODUS.name)
            navigateTo(AppSection.SCHULMODUS)
        }
    }

    fun setNpcMode(active: Boolean) {
        _isNpcModeActive.value = active
    }

    fun showBanner(msg: String) {
        _statusBannerMessage.value = msg
        viewModelScope.launch {
            delay(4000L)
            if (_statusBannerMessage.value == msg) {
                _statusBannerMessage.value = null
            }
        }
    }

    fun saveScanBitmapLocally(bitmap: Bitmap): String {
        val dir = File(getApplication<Application>().filesDir, "scans").apply { mkdirs() }
        val ts = System.currentTimeMillis()
        val encFile = File(dir, "scan_$ts.enc")
        val baos = java.io.ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 92, baos)
        val rawBytes = baos.toByteArray()
        val enc = SkoolzzVaultCrypto.encryptBytes(rawBytes)
        encFile.writeBytes(enc)
        return encFile.absolutePath
    }

    private fun readBattery(context: Context): Pair<Int, Boolean> {
        val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val pct = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)?.takeIf { it in 0..100 } ?: 85
        val charging = bm?.isCharging ?: false
        return pct to charging
    }

    private fun readNetwork(context: Context): Pair<Boolean, Boolean> {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val network = cm?.activeNetwork ?: return false to false
        val caps = cm.getNetworkCapabilities(network) ?: return false to false
        val online = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        val wifi = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
        return online to wifi
    }

    private fun encodeSlidesJson(slides: List<PresentationSlide>): String {
        val arr = JSONArray()
        slides.forEach { s ->
            val obj = JSONObject().apply {
                put("slideNumber", s.slideNumber)
                put("title", s.title)
                put("bulletPoints", JSONArray(s.bulletPoints))
                put("assignedMember", s.assignedMember)
                put("memberColorHex", s.memberColorHex)
                put("speakerScript", s.speakerScript)
                put("estimatedMinutes", s.estimatedMinutes)
                put("sourceCitation", s.sourceCitation)
            }
            arr.put(obj)
        }
        return arr.toString()
    }

    private fun buildGroupOverviewJson(slides: List<PresentationSlide>, totalMinutes: Int): String {
        val byMember = slides.groupBy { it.assignedMember }
        val arr = JSONArray()
        byMember.forEach { (member, list) ->
            val obj = JSONObject().apply {
                put("member", member)
                put("slides", list.joinToString(", ") { "#${it.slideNumber}" })
                put("minutes", list.sumOf { it.estimatedMinutes })
                put("color", list.firstOrNull()?.memberColorHex ?: "#00E5CC")
            }
            arr.put(obj)
        }
        return JSONObject().apply {
            put("totalMinutes", totalMinutes)
            put("members", arr)
        }.toString()
    }
}
