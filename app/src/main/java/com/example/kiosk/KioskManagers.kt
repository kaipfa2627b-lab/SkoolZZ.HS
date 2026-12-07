package com.example.kiosk

import android.app.Activity
import android.app.admin.DeviceAdminReceiver
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Build
import android.view.WindowManager
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.aistudio.skoolzzhs.shared.security.SkoolzzVaultCrypto

enum class TabletOperatingMode(val label: String) {
    SCHULMODUS_AKTIV("SCHULMODUS_AKTIV"),
    SCHULENDE_AUTORISIERT("SCHULENDE_AUTORISIERT"),
    NORMALER_TABLETMODUS("NORMALER_TABLETMODUS")
}

data class DeviceOwnerStatus(
    val isDeviceOwner: Boolean,
    val isAdminActive: Boolean,
    val isLockTaskPermitted: Boolean,
    val provisioningCommand: String
)

data class KioskChecklistItem(
    val title: String,
    val isReady: Boolean,
    val detail: String
)

/**
 * Verifies 4-digit PINs using SHA-256 hashes (never stores or logs plaintext PINs).
 */
object PinAuthenticationManager {
    fun hashPin(rawPin: String): String {
        val clean = rawPin.trim()
        if (clean.length != 4 || !clean.all(Char::isDigit)) return ""
        return SkoolzzVaultCrypto.sha256Hex("skoolzz_pin_v1:$clean".toByteArray(Charsets.UTF_8))
    }

    fun verifyPin(enteredPin: String, storedHashOrLegacy: String): Boolean {
        val cleanEntered = enteredPin.trim()
        val stored = storedHashOrLegacy.trim()
        if (cleanEntered.length != 4 || !cleanEntered.all(Char::isDigit) || stored.isBlank()) {
            return false
        }
        return if (stored.length == 4 && stored.all(Char::isDigit)) {
            cleanEntered == stored
        } else {
            hashPin(cleanEntered) == stored
        }
    }
}

/**
 * Synchronous durable operating-state store shared across UI, BootReceiver, and AppRecoveryManager.
 */
class TabletStateManager(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getOperatingMode(): TabletOperatingMode {
        val raw = prefs.getString(KEY_OPERATING_MODE, TabletOperatingMode.NORMALER_TABLETMODUS.name)
        return TabletOperatingMode.entries.firstOrNull { it.name == raw }
            ?: TabletOperatingMode.NORMALER_TABLETMODUS
    }

    fun setOperatingMode(mode: TabletOperatingMode) {
        prefs.edit()
            .putString(KEY_OPERATING_MODE, mode.name)
            .apply()
    }

    fun getLastActiveSection(): String =
        prefs.getString(KEY_LAST_SECTION, "DASHBOARD") ?: "DASHBOARD"

    fun setLastActiveSection(sectionName: String) {
        prefs.edit().putString(KEY_LAST_SECTION, sectionName).apply()
    }

    fun shouldAutoStartOnBoot(): Boolean =
        getOperatingMode() == TabletOperatingMode.SCHULMODUS_AKTIV

    fun isRecoveryLoopBlocked(): Boolean =
        prefs.getBoolean(KEY_RECOVERY_LOOP_BLOCKED, false)

    fun clearRecoveryLoopBlock() {
        prefs.edit()
            .putBoolean(KEY_RECOVERY_LOOP_BLOCKED, false)
            .putString(KEY_CRASH_TIMESTAMPS, "")
            .apply()
    }

    /**
     * Records a crash timestamp and returns true if an automatic relaunch is safe
     * (bounded to at most 2 crashes within a 60-second sliding window).
     */
    fun recordCrashAndCanRelaunch(nowMillis: Long): Boolean {
        val existing = prefs.getString(KEY_CRASH_TIMESTAMPS, "").orEmpty()
            .split(",")
            .mapNotNull { it.trim().toLongOrNull() }
            .filter { nowMillis - it in 0L..LOOP_WINDOW_MILLIS }
        val updated = existing + nowMillis
        val exceeded = updated.size > MAX_CRASHES_IN_WINDOW
        prefs.edit()
            .putString(KEY_CRASH_TIMESTAMPS, updated.takeLast(5).joinToString(","))
            .putBoolean(KEY_RECOVERY_LOOP_BLOCKED, exceeded)
            .commit()
        return !exceeded && shouldAutoStartOnBoot()
    }

    companion object {
        private const val PREFS_NAME = "skoolzz_kiosk_state"
        private const val KEY_OPERATING_MODE = "operating_mode"
        private const val KEY_LAST_SECTION = "last_section"
        private const val KEY_CRASH_TIMESTAMPS = "crash_timestamps"
        private const val KEY_RECOVERY_LOOP_BLOCKED = "recovery_loop_blocked"
        private const val LOOP_WINDOW_MILLIS = 60_000L
        private const val MAX_CRASHES_IN_WINDOW = 2
    }
}

class SkoolzzDeviceAdminReceiver : DeviceAdminReceiver() {
    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
    }
}

/**
 * Manages Android DevicePolicyManager policies when the app has been provisioned as Device Owner.
 */
class DeviceOwnerManager(private val context: Context) {
    private val appContext = context.applicationContext
    private val dpm: DevicePolicyManager? = appContext.getSystemService(DevicePolicyManager::class.java)
    private val adminComponent: ComponentName = ComponentName(appContext, SkoolzzDeviceAdminReceiver::class.java)

    fun readStatus(): DeviceOwnerStatus {
        val isOwner = runCatching { dpm?.isDeviceOwnerApp(appContext.packageName) == true }.getOrDefault(false)
        val isAdmin = runCatching { dpm?.isAdminActive(adminComponent) == true }.getOrDefault(false)
        val isLockPermitted = runCatching { dpm?.isLockTaskPermitted(appContext.packageName) == true }.getOrDefault(false)
        val cmd = "adb shell dpm set-device-owner ${appContext.packageName}/${SkoolzzDeviceAdminReceiver::class.java.name}"
        return DeviceOwnerStatus(
            isDeviceOwner = isOwner,
            isAdminActive = isAdmin,
            isLockTaskPermitted = isLockPermitted,
            provisioningCommand = cmd
        )
    }

    fun applyDeviceOwnerKioskPolicies() {
        val manager = dpm ?: return
        if (!manager.isDeviceOwnerApp(appContext.packageName)) return
        runCatching {
            manager.setLockTaskPackages(adminComponent, arrayOf(appContext.packageName))
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                // Keep emergency / global power actions accessible per §3 & §11 while blocking Home/Overview/Notifications.
                manager.setLockTaskFeatures(adminComponent, DevicePolicyManager.LOCK_TASK_FEATURE_GLOBAL_ACTIONS)
            }
            manager.setStatusBarDisabled(adminComponent, true)
        }
    }

    fun clearDeviceOwnerKioskPolicies() {
        val manager = dpm ?: return
        if (!manager.isDeviceOwnerApp(appContext.packageName)) return
        runCatching {
            manager.setStatusBarDisabled(adminComponent, false)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                manager.setLockTaskFeatures(adminComponent, DevicePolicyManager.LOCK_TASK_FEATURE_NONE)
            }
        }
    }
}

/**
 * Controls immersive fullscreen display & landscape locking during School Mode.
 */
object FullscreenManager {
    fun applyKioskFullscreen(activity: Activity, enable: Boolean) {
        activity.requestedOrientation = if (enable) {
            ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        } else {
            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
        val window = activity.window ?: return
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        if (enable) {
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }
}

/**
 * Coordinates entering and exiting School Mode / Lock Task Mode cleanly.
 */
class KioskModeManager(context: Context) {
    private val appContext = context.applicationContext
    private val deviceOwnerManager = DeviceOwnerManager(appContext)
    private val stateManager = TabletStateManager(appContext)

    fun enterSchoolMode(activity: Activity) {
        stateManager.setOperatingMode(TabletOperatingMode.SCHULMODUS_AKTIV)
        deviceOwnerManager.applyDeviceOwnerKioskPolicies()
        FullscreenManager.applyKioskFullscreen(activity, true)
        val dpm = activity.getSystemService(DevicePolicyManager::class.java)
        if (dpm?.isLockTaskPermitted(activity.packageName) == true) {
            runCatching { activity.startLockTask() }
        }
    }

    fun exitSchoolModeAuthorized(activity: Activity) {
        stateManager.setOperatingMode(TabletOperatingMode.SCHULENDE_AUTORISIERT)
        runCatching { activity.stopLockTask() }
        deviceOwnerManager.clearDeviceOwnerKioskPolicies()
        FullscreenManager.applyKioskFullscreen(activity, false)
        stateManager.setOperatingMode(TabletOperatingMode.NORMALER_TABLETMODUS)
    }

    fun getDeviceOwnerStatus(): DeviceOwnerStatus = deviceOwnerManager.readStatus()
}

/**
 * Validates PIN / Biometric authorization before permitting School Mode exit.
 */
object SecureExitManager {
    sealed class ExitAuthorizationResult {
        data object Authorized : ExitAuthorizationResult()
        data object CooldownActive : ExitAuthorizationResult()
        data object LockedForSuperPuk : ExitAuthorizationResult()
        data object InvalidPin : ExitAuthorizationResult()
    }

    fun authorizePinExit(
        enteredPin: String,
        storedPinHash: String,
        failedAttempts: Int,
        cooldownUntilMillis: Long,
        nowMillis: Long
    ): ExitAuthorizationResult {
        if (failedAttempts >= 5) return ExitAuthorizationResult.LockedForSuperPuk
        if (nowMillis < cooldownUntilMillis) return ExitAuthorizationResult.CooldownActive
        return if (PinAuthenticationManager.verifyPin(enteredPin, storedPinHash)) {
            ExitAuthorizationResult.Authorized
        } else {
            ExitAuthorizationResult.InvalidPin
        }
    }
}

/**
 * Computes readiness checklist items for durable Tablet Kiosk operation (§13).
 */
class DeviceConfigurationManager(private val context: Context) {
    private val deviceOwnerManager = DeviceOwnerManager(context)
    private val stateManager = TabletStateManager(context)

    fun buildChecklist(pinConfigured: Boolean): List<KioskChecklistItem> {
        val owner = deviceOwnerManager.readStatus()
        val mode = stateManager.getOperatingMode()
        return listOf(
            KioskChecklistItem(
                title = "App-PIN (SHA-256) eingerichtet",
                isReady = pinConfigured,
                detail = if (pinConfigured) "4-stellige PIN gehasht hinterlegt" else "Bitte zuerst 4-stellige App-PIN festlegen"
            ),
            KioskChecklistItem(
                title = "Device-Owner-Verwaltung (MDM / ADB)",
                isReady = owner.isDeviceOwner,
                detail = if (owner.isDeviceOwner) {
                    "Device Owner aktiv – vollständiger Lock Task Mode verfügbar"
                } else {
                    "Standard-Installation: Systemleisten-Vollsperre erfordert Provisionierung"
                }
            ),
            KioskChecklistItem(
                title = "Neustart-Automatik (BootReceiver)",
                isReady = true,
                detail = "Zustand: ${mode.label} • Neustart-Schutz aktiv"
            )
        )
    }
}
