package com.example.sync

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.aistudio.skoolzzhs.shared.data.SkoolzzContracts
import com.aistudio.skoolzzhs.shared.data.WatchStateUpdate
import com.aistudio.skoolzzhs.shared.sync.SupabaseEndpointConfig
import com.aistudio.skoolzzhs.shared.sync.SupabaseSyncClient
import com.example.data.local.NotificationLogEntity
import com.example.data.local.SkoolzzDatabase
import com.example.data.local.SyncConflictEntity
import com.example.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.flow.first
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class SkoolzzSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val db = SkoolzzDatabase.getInstance(applicationContext)
        val prefs = UserPreferencesRepository(applicationContext)
        val settings = prefs.settingsFlow.first()

        val queue = db.deviceSyncDao().observeSyncQueue().first()
        val pending = queue.filter { it.status != "SYNCED" }
        val totalBytes = pending.sumOf { it.payloadSizeBytes }
        if (totalBytes > 100L * 1024L * 1024L) {
            db.deviceSyncDao().insertNotification(
                NotificationLogEntity(
                    title = "Großes Backup (> 100 MB)",
                    message = "WLAN-Backup überschreitet 100 MB. Synchronisierung wird fortgesetzt, solange WLAN aktiv ist.",
                    isImportantSynced = true,
                    isRead = false
                )
            )
        }

        val config = SupabaseEndpointConfig(
            projectUrl = settings.supabaseUrl.trim(),
            anonKey = settings.supabaseAnonKey.trim(),
            accessToken = settings.supabaseAccessToken.trim()
        )
        if (!config.isConfigured) {
            // Kein Cloud-Endpunkt konfiguriert -> lokal belassen ohne falschen Cloud-Status
            return Result.success()
        }

        val client = SupabaseSyncClient()
        var anyFailed = false
        pending.forEach { item ->
            val recordId = if (item.entityType == SkoolzzContracts.ENTITY_WATCH_SNAPSHOT) {
                "watch_snapshot_latest"
            } else {
                "sync_${item.id}"
            }
            val jsonBody = JSONObject().apply {
                put("record_id", recordId)
                put("entity_type", item.entityType)
                put("summary", item.summary)
                if (item.payloadJson.isNotBlank()) {
                    put("payload", item.payloadJson)
                }
                put("updated_at_millis", item.createdAtMillis)
                put("device_owner", settings.email.ifBlank { "local_device" })
            }.toString()
            val outcome = client.pushRecord(
                config = config,
                table = "skoolzz_sync_records",
                jsonBody = jsonBody,
                payloadBytes = item.payloadSizeBytes,
                isWifiConnected = true
            )
            if (!outcome.pushedToCloud) {
                anyFailed = true
            }
        }

        if (anyFailed) {
            return Result.retry()
        }
        db.deviceSyncDao().markAllSynced()

        // Pull-Synchronisierung: Watch-Status & Konflikterkennung gegenüber neueren Remote-Einträgen
        val pulled = client.pullRecords(config = config, table = "skoolzz_sync_records")
        if (pulled.isNotEmpty()) {
            val localMaterials = db.learningMaterialDao().observeAllMaterials().first()
            val existingConflicts = db.deviceSyncDao().observeOpenConflicts().first()
            val localHomework = db.homeworkDao().observeAllHomework().first()

            val newestWatchState = pulled
                .filter { it.entityType == SkoolzzContracts.ENTITY_WATCH_STATE && it.updatedAtMillis > settings.lastSyncEpochMillis }
                .maxByOrNull { it.updatedAtMillis }
            if (newestWatchState != null && newestWatchState.payload.isNotBlank()) {
                WatchStateUpdate.fromJson(newestWatchState.payload)?.let { watchUpdate ->
                    if (watchUpdate.updatedAtMillis > settings.breakStartMillis) {
                        prefs.setBreakTimer(watchUpdate.breakStartMillis, watchUpdate.breakDurationMinutes)
                    }
                    watchUpdate.completedHomeworkIds.forEach { id ->
                        localHomework.firstOrNull { it.id == id && !it.isCompleted }?.let { hw ->
                            db.homeworkDao().update(hw.copy(isCompleted = true, updatedAtMillis = watchUpdate.updatedAtMillis))
                        }
                    }
                    watchUpdate.reopenedHomeworkIds.forEach { id ->
                        localHomework.firstOrNull { it.id == id && it.isCompleted }?.let { hw ->
                            db.homeworkDao().update(hw.copy(isCompleted = false, updatedAtMillis = watchUpdate.updatedAtMillis))
                        }
                    }
                }
            }

            pulled.forEach { remote ->
                if (remote.updatedAtMillis > settings.lastSyncEpochMillis &&
                    remote.deviceOwner != settings.email &&
                    remote.entityType == SkoolzzContracts.ENTITY_SCAN &&
                    remote.deviceOwner.startsWith("SKZ-S-", ignoreCase = true)
                ) {
                    val parsedTitle = remote.summary.substringBeforeLast(" (").ifBlank { "Scanner-Cloud-Import" }
                    val parsedCe = remote.summary.substringAfterLast("(", "").substringBeforeLast(")").ifBlank { "Ohne CE" }
                    val alreadyImported = localMaterials.any {
                        it.category == com.example.data.local.MaterialCategory.SCAN.name &&
                            it.title == parsedTitle &&
                            it.originalContent == remote.payload
                    }
                    if (!alreadyImported) {
                        db.learningMaterialDao().insert(
                            com.example.data.local.LearningMaterialEntity(
                                title = parsedTitle,
                                ceCode = parsedCe,
                                topicGroup = "Scanner Cloud-Sync",
                                category = com.example.data.local.MaterialCategory.SCAN.name,
                                chapterTitle = "Synchronisiert von ${remote.deviceOwner}",
                                originalContent = remote.payload,
                                editableContent = remote.payload,
                                ocrCorrectedText = remote.payload,
                                lastOpenedMillis = remote.updatedAtMillis,
                                updatedAtMillis = remote.updatedAtMillis
                            )
                        )
                        db.deviceSyncDao().insertNotification(
                            NotificationLogEntity(
                                title = "Neuer Scanner-Import: $parsedTitle",
                                message = "Über Supabase von ${remote.deviceOwner} empfangen ($parsedCe).",
                                isImportantSynced = true,
                                isRead = false
                            )
                        )
                    }
                } else if (remote.updatedAtMillis > settings.lastSyncEpochMillis &&
                    remote.deviceOwner != settings.email &&
                    remote.entityType in listOf("DOC", "MATERIAL", "SCAN")
                ) {
                    val matchingMaterial = localMaterials.firstOrNull {
                        remote.summary.contains(it.title, ignoreCase = true)
                    }
                    if (matchingMaterial != null &&
                        matchingMaterial.updatedAtMillis > settings.lastSyncEpochMillis &&
                        existingConflicts.none { it.entityTitle == matchingMaterial.title && it.remoteTimestampMillis == remote.updatedAtMillis }
                    ) {
                        db.deviceSyncDao().insertConflict(
                            SyncConflictEntity(
                                entityType = remote.entityType,
                                entityTitle = matchingMaterial.title,
                                localMaterialId = matchingMaterial.id,
                                sourceDevice = remote.deviceOwner.ifBlank { "Zweitgerät" },
                                localContent = matchingMaterial.editableContent.ifBlank { matchingMaterial.originalContent },
                                remoteContent = remote.summary,
                                remoteTimestampMillis = remote.updatedAtMillis
                            )
                        )
                    }
                }
            }
        }

        val remoteDevices = client.pullDeviceStatuses(config)
        if (remoteDevices.isNotEmpty()) {
            val localDevices = db.deviceSyncDao().observePairedDevices().first()
            remoteDevices.filter { it.isRevoked }.forEach { revoked ->
                localDevices.firstOrNull {
                    "DEV-${it.id}" == revoked.deviceCode || it.deviceName.equals(revoked.deviceName, ignoreCase = true)
                }?.let { match ->
                    if (!match.isLockedOrRevoked) {
                        db.deviceSyncDao().updateDevice(match.copy(isLockedOrRevoked = true, isConnected = false))
                    }
                }
            }
        }

        prefs.updateLastSyncEpoch(System.currentTimeMillis())
        return Result.success()
    }

    companion object {
        private const val PERIODIC_WORK_NAME = "skoolzz_wifi_daily_sync"
        private const val IMMEDIATE_WORK_NAME = "skoolzz_wifi_immediate_sync"

        private fun wifiConstraints(): Constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.UNMETERED)
            .build()

        fun scheduleDailyWifiBackup(context: Context) {
            val request = PeriodicWorkRequestBuilder<SkoolzzSyncWorker>(24, TimeUnit.HOURS)
                .setConstraints(wifiConstraints())
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                PERIODIC_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        fun enqueueImmediateWifiSync(context: Context) {
            val request = OneTimeWorkRequestBuilder<SkoolzzSyncWorker>()
                .setConstraints(wifiConstraints())
                .build()
            WorkManager.getInstance(context).enqueueUniqueWork(
                IMMEDIATE_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                request
            )
        }
    }
}
