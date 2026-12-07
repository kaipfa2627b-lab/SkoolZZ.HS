package com.example.kiosk

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.MainActivity

/**
 * Automatically relaunches $koolZZ HS after device power-on or reboot when SCHULMODUS_AKTIV is active.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_LOCKED_BOOT_COMPLETED) {
            return
        }
        val stateManager = TabletStateManager(context)
        if (!stateManager.shouldAutoStartOnBoot()) return

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra(EXTRA_RESTORED_FROM_BOOT, true)
        }
        runCatching { context.startActivity(launchIntent) }
    }

    companion object {
        const val EXTRA_RESTORED_FROM_BOOT = "extra_restored_from_boot"
    }
}

/**
 * Installs crash recovery with strict restart-loop protection when running in School Mode.
 */
object AppRecoveryManager {
    @Volatile
    private var installed = false

    fun installCrashRecovery(context: Context) {
        if (installed) return
        installed = true
        val appContext = context.applicationContext
        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()

        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            val stateManager = TabletStateManager(appContext)
            if (stateManager.recordCrashAndCanRelaunch(System.currentTimeMillis())) {
                scheduleRecoveryLaunch(appContext)
            }
            previousHandler?.uncaughtException(thread, throwable)
        }
    }

    private fun scheduleRecoveryLaunch(context: Context) {
        val intent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            putExtra(BootReceiver.EXTRA_RESTORED_FROM_BOOT, true)
        }
        val pending = PendingIntent.getActivity(
            context,
            8801,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
        alarm?.set(
            AlarmManager.RTC,
            System.currentTimeMillis() + 1200L,
            pending
        )
    }
}
