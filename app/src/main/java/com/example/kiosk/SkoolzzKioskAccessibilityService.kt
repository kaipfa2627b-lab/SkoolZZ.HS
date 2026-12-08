package com.example.kiosk

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.example.MainActivity

/**
 * OS-level app-switch guard active ONLY when [TabletOperatingMode.SCHULMODUS_AKTIV] is enabled.
 * Whenever another app (Chrome, Launcher, Settings, Recents) takes window focus while School Mode
 * is active, it immediately returns $koolZZ HS to the foreground while preserving emergency/telecom
 * windows and system lock-task dialogs.
 */
class SkoolzzKioskAccessibilityService : AccessibilityService() {

    private var lastBringToFrontMillis = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString()?.trim().orEmpty()
        if (pkg.isBlank() || pkg == packageName) return
        if (pkg in ALLOWED_SYSTEM_PACKAGES) return

        val stateManager = TabletStateManager(this)
        if (stateManager.getOperatingMode() != TabletOperatingMode.SCHULMODUS_AKTIV) return

        // Avoid tight re-launch loops within 350ms
        val now = System.currentTimeMillis()
        if (now - lastBringToFrontMillis < 350L) return
        lastBringToFrontMillis = now

        val cls = event.className?.toString().orEmpty()
        // Allow Android's system package installer / permission / PIN dialogs triggered inside our own flow
        if (pkg == "com.android.systemui" && cls.contains("VolumeDialog", ignoreCase = true)) {
            return
        }

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            runCatching { performGlobalAction(GLOBAL_ACTION_DISMISS_NOTIFICATION_SHADE) }
        }

        val bringBack = Intent(this, MainActivity::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            )
            putExtra(EXTRA_KIOSK_GUARD_RETURN, true)
        }
        runCatching { startActivity(bringBack) }
    }

    override fun onInterrupt() {
        // No-op
    }

    companion object {
        const val EXTRA_KIOSK_GUARD_RETURN = "extra_kiosk_guard_return"

        private val ALLOWED_SYSTEM_PACKAGES = setOf(
            "com.android.phone",
            "com.android.server.telecom",
            "com.android.incallui",
            "com.google.android.dialer",
            "com.android.emergency",
            "com.android.permissioncontroller",
            "com.google.android.permissioncontroller",
            "com.android.biometric"
        )
    }
}
