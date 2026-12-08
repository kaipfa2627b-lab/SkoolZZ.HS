package com.example.kiosk

import android.app.role.RoleManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.PixelFormat
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import androidx.core.content.FileProvider
import com.example.MainActivity
import java.io.File

data class OsKioskRightsStatus(
    val isDefaultHomeLauncher: Boolean,
    val isAccessibilityGuardActive: Boolean,
    val canDrawOverlays: Boolean,
    val canWriteSettings: Boolean,
    val canInstallUpdates: Boolean,
    val isDeviceOwner: Boolean
)

/**
 * Checks, requests, and applies OS-level permissions so $koolZZ HS can act like a tablet operating
 * system during School Mode and install local in-place APK updates directly.
 */
object KioskSystemRightsHelper {

    private var statusBarShieldView: View? = null

    fun readStatus(context: Context): OsKioskRightsStatus {
        val appCtx = context.applicationContext
        val owner = DeviceOwnerManager(appCtx).readStatus().isDeviceOwner
        return OsKioskRightsStatus(
            isDefaultHomeLauncher = isDefaultHomeLauncher(appCtx),
            isAccessibilityGuardActive = isAccessibilityGuardEnabled(appCtx),
            canDrawOverlays = canDrawOverlays(appCtx),
            canWriteSettings = canWriteSettings(appCtx),
            canInstallUpdates = canRequestPackageInstalls(appCtx),
            isDeviceOwner = owner
        )
    }

    fun isDefaultHomeLauncher(context: Context): Boolean {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
        }
        val resolveInfo = pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        val homePkg = resolveInfo?.activityInfo?.packageName
        if (homePkg == context.packageName) return true
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            if (roleManager?.isRoleHeld(RoleManager.ROLE_HOME) == true) return true
        }
        return false
    }

    fun isAccessibilityGuardEnabled(context: Context): Boolean {
        val expectedComponent = ComponentName(context, SkoolzzKioskAccessibilityService::class.java).flattenToString()
        val expectedShort = ComponentName(context, SkoolzzKioskAccessibilityService::class.java).flattenToShortString()
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ).orEmpty()
        return enabledServices.split(':').any { entry ->
            entry.equals(expectedComponent, ignoreCase = true) ||
                entry.equals(expectedShort, ignoreCase = true)
        }
    }

    fun canDrawOverlays(context: Context): Boolean =
        Settings.canDrawOverlays(context)

    fun canWriteSettings(context: Context): Boolean =
        Settings.System.canWrite(context)

    fun canRequestPackageInstalls(context: Context): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else true

    fun requestDefaultHomeRoleOrSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
                val roleIntent = roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
                if (context is android.app.Activity) {
                    runCatching {
                        context.startActivityForResult(roleIntent, 9012)
                        return
                    }
                }
            }
        }
        val homeSettings = Intent(Settings.ACTION_HOME_SETTINGS).apply {
            if (context !is android.app.Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(homeSettings) }.onFailure {
            val fallback = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(fallback) }
        }
    }

    fun openAccessibilitySettings(context: Context) {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
            if (context !is android.app.Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openOverlaySettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        ).apply {
            if (context !is android.app.Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openWriteSettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_WRITE_SETTINGS,
            Uri.parse("package:${context.packageName}")
        ).apply {
            if (context !is android.app.Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openUnknownAppSourcesSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).apply {
                if (context !is android.app.Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(intent) }
        }
    }

    /**
     * Installs an APK update in-place via Android PackageInstaller chooser using FileProvider.
     */
    fun installLocalApkFile(context: Context, apkFile: File): Result<Unit> = runCatching {
        require(apkFile.exists() && apkFile.length() > 0L) {
            "Update-Datei nicht gefunden oder leer."
        }
        if (!canRequestPackageInstalls(context)) {
            openUnknownAppSourcesSettings(context)
            error("Bitte zuerst 'Installation aus unbekannten Quellen' für \$koolZZ HS erlauben und erneut tippen.")
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(installIntent)
    }

    /**
     * Blocks swipe-down on the top system status/notification shade during School Mode when overlay permission is granted.
     */
    fun syncStatusBarShield(context: Context, enable: Boolean) {
        val appCtx = context.applicationContext
        val wm = appCtx.getSystemService(Context.WINDOW_SERVICE) as? WindowManager ?: return
        if (!enable) {
            statusBarShieldView?.let { view ->
                runCatching { wm.removeViewImmediate(view) }
            }
            statusBarShieldView = null
            return
        }
        if (!canDrawOverlays(appCtx) || statusBarShieldView != null) return

        val overlayType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val density = appCtx.resources.displayMetrics.density
        val shieldHeightPx = (38f * density).toInt().coerceAtLeast(48)
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            shieldHeightPx,
            overlayType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 0
            y = 0
        }

        val shield = View(appCtx).apply {
            isClickable = true
            contentDescription = "Schulmodus Statusleisten-Sperre"
            setBackgroundColor(android.graphics.Color.TRANSPARENT)
        }
        runCatching {
            wm.addView(shield, params)
            statusBarShieldView = shield
        }
    }

    fun bringAppToForeground(context: Context) {
        val intent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
        }
        runCatching { context.startActivity(intent) }
    }
}
