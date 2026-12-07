package com.example.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "skoolzz_settings")

enum class AppThemeStyle(val label: String) {
    TURKIS_NEON("Türkis-Neon"),
    VIOLETT_AKZENT("Cyber-Violett"),
    KLINIK_SMARAGD("Klinik-Smaragd")
}

enum class DashboardTileId(val title: String) {
    CLOCK_DATE("Uhr & Datum"),
    TIMETABLE("Stundenplan"),
    HOMEWORK("Hausaufgaben"),
    RECENT_MATERIALS("Letzte Lernmaterialien"),
    QUICK_LINKS("Schnellzugriffe")
}

data class DashboardTileLayout(
    val id: DashboardTileId,
    val spanColumns: Int = 1, // 1 or 2
    val isCompactHeight: Boolean = false
)

data class UserSettingsState(
    val onboardingCompleted: Boolean = false,
    val email: String = "",
    val displayName: String = "",
    val avatarIndex: Int = 0,
    val isAvatarLocked: Boolean = false,
    val appPinHash: String = "",
    val isPinLockEnabled: Boolean = false,
    val failedPinAttempts: Int = 0,
    val pinCooldownUntilMillis: Long = 0L,
    val superPukCode: String = "",
    val privacyModeEnabled: Boolean = false,
    val externalAiDisclosureAccepted: Boolean = false,
    val themeStyle: AppThemeStyle = AppThemeStyle.TURKIS_NEON,
    val isDarkMode: Boolean = false,
    val highContrast: Boolean = false,
    val fontScaleMultiplier: Float = 1.0f,
    val smokeDimLevel: Float = 0.45f,
    val searchHistory: List<String> = emptyList(),
    val tutorialStepIndex: Int = 0,
    val breakStartMillis: Long = 0L,
    val breakDurationMinutes: Int = 20,
    val isSchoolModeActive: Boolean = false,
    val lastSchoolSection: String = "DASHBOARD",
    val collegeBlockCrashDraft: String = "",
    val dashboardLayout: List<DashboardTileLayout> = defaultDashboardLayout(),
    val isSignedIn: Boolean = true,
    val lastAuthTimestampMillis: Long = System.currentTimeMillis(),
    val lastInteractionTimestampMillis: Long = System.currentTimeMillis(),
    val lastSyncEpochMillis: Long = 0L,
    val superPukExpiresAtMillis: Long = 0L,
    val superPukLastSentAtMillis: Long = 0L,
    val supabaseUrl: String = "",
    val supabaseAnonKey: String = "",
    val supabaseAccessToken: String = "",
    val supabaseUserId: String = "",
    val fachbuchLastPage: Int = 0,
    val fachbuchBookmarks: Set<Int> = emptySet(),
    val fachbuchPdfPath: String = "",
    val fachbuchTotalPages: Int = 688,
    val accountPasswordHash: String = ""
)

fun defaultDashboardLayout(): List<DashboardTileLayout> = listOf(
    DashboardTileLayout(DashboardTileId.CLOCK_DATE, spanColumns = 2),
    DashboardTileLayout(DashboardTileId.TIMETABLE, spanColumns = 1),
    DashboardTileLayout(DashboardTileId.HOMEWORK, spanColumns = 1),
    DashboardTileLayout(DashboardTileId.RECENT_MATERIALS, spanColumns = 2),
    DashboardTileLayout(DashboardTileId.QUICK_LINKS, spanColumns = 2)
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val EMAIL = stringPreferencesKey("email")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val AVATAR_INDEX = intPreferencesKey("avatar_index")
        val AVATAR_LOCKED = booleanPreferencesKey("avatar_locked")
        val APP_PIN = stringPreferencesKey("app_pin")
        val APP_PIN_HASH = stringPreferencesKey("app_pin_hash")
        val PIN_LOCK_ENABLED = booleanPreferencesKey("pin_lock_enabled")
        val FAILED_PIN_ATTEMPTS = intPreferencesKey("failed_pin_attempts")
        val PIN_COOLDOWN_UNTIL = longPreferencesKey("pin_cooldown_until")
        val SUPER_PUK = stringPreferencesKey("super_puk")
        val PRIVACY_MODE = booleanPreferencesKey("privacy_mode")
        val AI_DISCLOSURE = booleanPreferencesKey("ai_disclosure")
        val THEME_STYLE = stringPreferencesKey("theme_style")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val SMOKE_DIM = floatPreferencesKey("smoke_dim")
        val SEARCH_HISTORY = stringPreferencesKey("search_history")
        val TUTORIAL_STEP = intPreferencesKey("tutorial_step")
        val BREAK_START = longPreferencesKey("break_start")
        val BREAK_DURATION = intPreferencesKey("break_duration")
        val SCHOOL_MODE = booleanPreferencesKey("school_mode")
        val LAST_SCHOOL_SECTION = stringPreferencesKey("last_school_section")
        val CRASH_DRAFT = stringPreferencesKey("college_block_crash_draft")
        val DASHBOARD_LAYOUT = stringPreferencesKey("dashboard_layout")
        val SIGNED_IN = booleanPreferencesKey("signed_in")
        val LAST_AUTH = longPreferencesKey("last_auth_ts")
        val LAST_INTERACTION = longPreferencesKey("last_interaction_ts")
        val LAST_SYNC_EPOCH = longPreferencesKey("last_sync_epoch")
        val SUPER_PUK_EXPIRES = longPreferencesKey("super_puk_expires")
        val SUPER_PUK_LAST_SENT = longPreferencesKey("super_puk_last_sent")
        val SUPABASE_URL = stringPreferencesKey("supabase_url")
        val SUPABASE_ANON_KEY = stringPreferencesKey("supabase_anon_key")
        val SUPABASE_ACCESS_TOKEN = stringPreferencesKey("supabase_access_token")
        val SUPABASE_USER_ID = stringPreferencesKey("supabase_user_id")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val FACHBUCH_LAST_PAGE = intPreferencesKey("fachbuch_last_page")
        val FACHBUCH_BOOKMARKS = stringPreferencesKey("fachbuch_bookmarks")
        val FACHBUCH_PDF_PATH = stringPreferencesKey("fachbuch_pdf_path")
        val FACHBUCH_TOTAL_PAGES = intPreferencesKey("fachbuch_total_pages")
        val ACCOUNT_PASSWORD_HASH = stringPreferencesKey("account_password_hash")
    }

    val settingsFlow: Flow<UserSettingsState> = context.dataStore.data.map { prefs ->
        val themeName = prefs[Keys.THEME_STYLE] ?: AppThemeStyle.TURKIS_NEON.name
        val themeStyle = AppThemeStyle.entries.firstOrNull { it.name == themeName }
            ?: AppThemeStyle.TURKIS_NEON
        val historyRaw = prefs[Keys.SEARCH_HISTORY].orEmpty()
        val history = if (historyRaw.isBlank()) emptyList() else historyRaw.split("||").take(3)
        val layoutRaw = prefs[Keys.DASHBOARD_LAYOUT].orEmpty()
        val layout = parseLayout(layoutRaw) ?: defaultDashboardLayout()
        val now = System.currentTimeMillis()
        val bookmarksRaw = prefs[Keys.FACHBUCH_BOOKMARKS].orEmpty()
        val bookmarks = bookmarksRaw.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()

        val buildUrlRaw = com.example.BuildConfig.SUPABASE_URL.trim()
        val buildKeyRaw = com.example.BuildConfig.SUPABASE_ANON_KEY.trim()
        val resolvedBuildUrl = when {
            buildUrlRaw.startsWith("https://") -> buildUrlRaw
            buildKeyRaw.startsWith("https://") -> buildKeyRaw
            else -> ""
        }
        val resolvedBuildKey = when {
            buildUrlRaw.startsWith("https://") -> buildKeyRaw
            buildKeyRaw.startsWith("https://") -> buildUrlRaw
            else -> buildKeyRaw
        }.takeIf { it.isNotBlank() && !it.startsWith("PLACEHOLDER") && !it.startsWith("https://") }.orEmpty()

        UserSettingsState(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            email = prefs[Keys.EMAIL].orEmpty(),
            displayName = prefs[Keys.DISPLAY_NAME].orEmpty(),
            avatarIndex = prefs[Keys.AVATAR_INDEX] ?: 0,
            isAvatarLocked = prefs[Keys.AVATAR_LOCKED] ?: false,
            appPinHash = prefs[Keys.APP_PIN_HASH].orEmpty().ifBlank {
                val legacy = prefs[Keys.APP_PIN].orEmpty()
                if (legacy.length == 4) com.example.kiosk.PinAuthenticationManager.hashPin(legacy) else ""
            },
            isPinLockEnabled = prefs[Keys.PIN_LOCK_ENABLED] ?: false,
            failedPinAttempts = prefs[Keys.FAILED_PIN_ATTEMPTS] ?: 0,
            pinCooldownUntilMillis = prefs[Keys.PIN_COOLDOWN_UNTIL] ?: 0L,
            superPukCode = prefs[Keys.SUPER_PUK].orEmpty(),
            privacyModeEnabled = prefs[Keys.PRIVACY_MODE] ?: false,
            externalAiDisclosureAccepted = prefs[Keys.AI_DISCLOSURE] ?: false,
            themeStyle = themeStyle,
            isDarkMode = prefs[Keys.DARK_MODE] ?: false,
            highContrast = prefs[Keys.HIGH_CONTRAST] ?: false,
            fontScaleMultiplier = prefs[Keys.FONT_SCALE] ?: 1.0f,
            smokeDimLevel = prefs[Keys.SMOKE_DIM] ?: 0.45f,
            searchHistory = history,
            tutorialStepIndex = prefs[Keys.TUTORIAL_STEP] ?: 0,
            breakStartMillis = prefs[Keys.BREAK_START] ?: 0L,
            breakDurationMinutes = prefs[Keys.BREAK_DURATION] ?: 20,
            isSchoolModeActive = prefs[Keys.SCHOOL_MODE] ?: false,
            lastSchoolSection = prefs[Keys.LAST_SCHOOL_SECTION] ?: "DASHBOARD",
            collegeBlockCrashDraft = prefs[Keys.CRASH_DRAFT].orEmpty(),
            dashboardLayout = layout,
            isSignedIn = prefs[Keys.SIGNED_IN] ?: true,
            lastAuthTimestampMillis = prefs[Keys.LAST_AUTH] ?: now,
            lastInteractionTimestampMillis = prefs[Keys.LAST_INTERACTION] ?: now,
            lastSyncEpochMillis = prefs[Keys.LAST_SYNC_EPOCH] ?: 0L,
            superPukExpiresAtMillis = prefs[Keys.SUPER_PUK_EXPIRES] ?: 0L,
            superPukLastSentAtMillis = prefs[Keys.SUPER_PUK_LAST_SENT] ?: 0L,
            supabaseUrl = prefs[Keys.SUPABASE_URL].orEmpty().ifBlank { resolvedBuildUrl },
            supabaseAnonKey = prefs[Keys.SUPABASE_ANON_KEY].orEmpty().ifBlank { resolvedBuildKey },
            supabaseAccessToken = prefs[Keys.SUPABASE_ACCESS_TOKEN].orEmpty(),
            supabaseUserId = prefs[Keys.SUPABASE_USER_ID].orEmpty(),
            fachbuchLastPage = prefs[Keys.FACHBUCH_LAST_PAGE] ?: 0,
            fachbuchBookmarks = bookmarks,
            fachbuchPdfPath = prefs[Keys.FACHBUCH_PDF_PATH].orEmpty(),
            fachbuchTotalPages = (prefs[Keys.FACHBUCH_TOTAL_PAGES] ?: 688).coerceAtLeast(1),
            accountPasswordHash = prefs[Keys.ACCOUNT_PASSWORD_HASH].orEmpty()
        )
    }

    suspend fun updatePrivacyMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.PRIVACY_MODE] = enabled }
    }

    suspend fun acceptAiDisclosure() {
        context.dataStore.edit { it[Keys.AI_DISCLOSURE] = true }
    }

    suspend fun updateTheme(style: AppThemeStyle, darkMode: Boolean, highContrast: Boolean) {
        context.dataStore.edit {
            it[Keys.THEME_STYLE] = style.name
            it[Keys.DARK_MODE] = darkMode
            it[Keys.HIGH_CONTRAST] = highContrast
        }
    }

    suspend fun updateFontScale(scale: Float) {
        context.dataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.3f) }
    }

    suspend fun updateSmokeDim(dim: Float) {
        context.dataStore.edit { it[Keys.SMOKE_DIM] = dim.coerceIn(0.2f, 0.85f) }
    }

    suspend fun addSearchQuery(query: String) {
        val clean = query.trim()
        if (clean.isEmpty()) return
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.SEARCH_HISTORY].orEmpty()
                .split("||")
                .filter { it.isNotBlank() && !it.equals(clean, ignoreCase = true) }
            val updated = (listOf(clean) + current).take(3)
            prefs[Keys.SEARCH_HISTORY] = updated.joinToString("||")
        }
    }

    suspend fun setTutorialStep(step: Int) {
        context.dataStore.edit { it[Keys.TUTORIAL_STEP] = step }
    }

    suspend fun setBreakTimer(startMillis: Long, durationMinutes: Int) {
        context.dataStore.edit {
            it[Keys.BREAK_START] = startMillis
            it[Keys.BREAK_DURATION] = durationMinutes
        }
    }

    suspend fun setSchoolMode(active: Boolean, lastSection: String) {
        context.dataStore.edit {
            it[Keys.SCHOOL_MODE] = active
            it[Keys.LAST_SCHOOL_SECTION] = lastSection
        }
    }

    suspend fun saveCollegeBlockDraft(draft: String) {
        context.dataStore.edit { it[Keys.CRASH_DRAFT] = draft }
    }

    suspend fun saveDashboardLayout(layout: List<DashboardTileLayout>) {
        val encoded = layout.joinToString(";") { "${it.id.name}:${it.spanColumns}:${it.isCompactHeight}" }
        context.dataStore.edit { it[Keys.DASHBOARD_LAYOUT] = encoded }
    }

    suspend fun resetDashboardLayout() {
        context.dataStore.edit { it.remove(Keys.DASHBOARD_LAYOUT) }
    }

    suspend fun updateProfile(email: String, displayName: String, avatarIndex: Int, lockAvatar: Boolean) {
        context.dataStore.edit {
            it[Keys.EMAIL] = email
            it[Keys.DISPLAY_NAME] = displayName
            if (!(it[Keys.AVATAR_LOCKED] ?: false)) {
                it[Keys.AVATAR_INDEX] = avatarIndex
                if (lockAvatar) it[Keys.AVATAR_LOCKED] = true
            }
        }
    }

    suspend fun updatePinSettings(enabled: Boolean, newPin: String? = null) {
        context.dataStore.edit {
            it[Keys.PIN_LOCK_ENABLED] = enabled
            if (newPin != null && newPin.length == 4) {
                it[Keys.APP_PIN_HASH] = com.example.kiosk.PinAuthenticationManager.hashPin(newPin)
                it.remove(Keys.APP_PIN)
                it[Keys.FAILED_PIN_ATTEMPTS] = 0
                it[Keys.PIN_COOLDOWN_UNTIL] = 0L
            }
        }
    }

    suspend fun recordPinAttempt(success: Boolean, nowMillis: Long) {
        context.dataStore.edit { prefs ->
            if (success) {
                prefs[Keys.FAILED_PIN_ATTEMPTS] = 0
                prefs[Keys.PIN_COOLDOWN_UNTIL] = 0L
                prefs[Keys.LAST_INTERACTION] = nowMillis
            } else {
                val nextAttempts = (prefs[Keys.FAILED_PIN_ATTEMPTS] ?: 0) + 1
                prefs[Keys.FAILED_PIN_ATTEMPTS] = nextAttempts
                prefs[Keys.PIN_COOLDOWN_UNTIL] = nowMillis + 60_000L // 1 Minute Wartezeit
            }
        }
    }

    suspend fun issueOneTimeSuperPuk(code: String, nowMillis: Long) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SUPER_PUK] = code
            prefs[Keys.SUPER_PUK_EXPIRES] = nowMillis + 10 * 60_000L // 10 Minuten gültig
            prefs[Keys.SUPER_PUK_LAST_SENT] = nowMillis
        }
    }

    suspend fun consumeSuperPuk() {
        context.dataStore.edit { prefs ->
            prefs[Keys.SUPER_PUK] = ""
            prefs[Keys.SUPER_PUK_EXPIRES] = 0L
        }
    }

    suspend fun recordInteraction(nowMillis: Long) {
        context.dataStore.edit { it[Keys.LAST_INTERACTION] = nowMillis }
    }

    suspend fun setSignedIn(signedIn: Boolean, nowMillis: Long) {
        context.dataStore.edit {
            it[Keys.SIGNED_IN] = signedIn
            if (signedIn) {
                it[Keys.LAST_AUTH] = nowMillis
                it[Keys.LAST_INTERACTION] = nowMillis
            }
        }
    }

    suspend fun updateLastSyncEpoch(epochMillis: Long) {
        context.dataStore.edit { it[Keys.LAST_SYNC_EPOCH] = epochMillis }
    }

    suspend fun updateSupabaseConfig(url: String, anonKey: String) {
        context.dataStore.edit {
            it[Keys.SUPABASE_URL] = url.trim()
            it[Keys.SUPABASE_ANON_KEY] = anonKey.trim()
        }
    }

    suspend fun updateSupabaseSession(accessToken: String, userId: String) {
        context.dataStore.edit {
            it[Keys.SUPABASE_ACCESS_TOKEN] = accessToken.trim()
            it[Keys.SUPABASE_USER_ID] = userId.trim()
        }
    }

    suspend fun saveFachbuchPage(page: Int) {
        context.dataStore.edit { it[Keys.FACHBUCH_LAST_PAGE] = page.coerceAtLeast(0) }
    }

    suspend fun saveFachbuchBookmarks(bookmarks: Set<Int>) {
        context.dataStore.edit {
            it[Keys.FACHBUCH_BOOKMARKS] = bookmarks.sorted().joinToString(",")
        }
    }

    suspend fun saveFachbuchPdf(path: String, totalPages: Int) {
        context.dataStore.edit {
            it[Keys.FACHBUCH_PDF_PATH] = path
            it[Keys.FACHBUCH_TOTAL_PAGES] = totalPages.coerceAtLeast(1)
        }
    }

    suspend fun saveAccountPasswordHash(hash: String) {
        context.dataStore.edit { it[Keys.ACCOUNT_PASSWORD_HASH] = hash }
    }

    suspend fun completeOnboarding(
        email: String,
        displayName: String,
        passwordHash: String,
        avatarIndex: Int,
        lockAvatar: Boolean,
        appPin: String,
        enablePin: Boolean,
        supabaseUrl: String,
        supabaseAnonKey: String
    ) {
        val now = System.currentTimeMillis()
        context.dataStore.edit {
            it[Keys.ONBOARDING_COMPLETED] = true
            it[Keys.EMAIL] = email.trim()
            it[Keys.DISPLAY_NAME] = displayName.trim()
            if (passwordHash.isNotBlank()) it[Keys.ACCOUNT_PASSWORD_HASH] = passwordHash
            it[Keys.AVATAR_INDEX] = avatarIndex
            it[Keys.AVATAR_LOCKED] = lockAvatar
            if (appPin.length == 4) {
                it[Keys.APP_PIN_HASH] = com.example.kiosk.PinAuthenticationManager.hashPin(appPin)
                it.remove(Keys.APP_PIN)
                it[Keys.PIN_LOCK_ENABLED] = enablePin
            } else {
                it[Keys.PIN_LOCK_ENABLED] = false
            }
            if (supabaseUrl.isNotBlank()) it[Keys.SUPABASE_URL] = supabaseUrl.trim()
            if (supabaseAnonKey.isNotBlank()) it[Keys.SUPABASE_ANON_KEY] = supabaseAnonKey.trim()
            it[Keys.SIGNED_IN] = true
            it[Keys.LAST_AUTH] = now
            it[Keys.LAST_INTERACTION] = now
        }
    }

    suspend fun resetAllToZero() {
        context.dataStore.edit { it.clear() }
    }

    private fun parseLayout(raw: String): List<DashboardTileLayout>? {
        if (raw.isBlank()) return null
        return raw.split(";").mapNotNull { entry ->
            val parts = entry.split(":")
            if (parts.size != 3) return@mapNotNull null
            val id = DashboardTileId.entries.firstOrNull { it.name == parts[0] } ?: return@mapNotNull null
            DashboardTileLayout(
                id = id,
                spanColumns = parts[1].toIntOrNull()?.coerceIn(1, 2) ?: 1,
                isCompactHeight = parts[2].toBooleanStrictOrNull() ?: false
            )
        }.takeIf { it.size == DashboardTileId.entries.size }
    }
}
