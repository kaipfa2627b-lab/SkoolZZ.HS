package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SubjectPeriodDao {
    @Query("SELECT * FROM subject_periods ORDER BY orderIndex ASC, startHour ASC, startMinute ASC")
    fun observeAllPeriods(): Flow<List<SubjectPeriodEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(periods: List<SubjectPeriodEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(period: SubjectPeriodEntity): Long

    @Update
    suspend fun update(period: SubjectPeriodEntity)

    @Query("DELETE FROM subject_periods")
    suspend fun deleteAll()
}

@Dao
interface HomeworkDao {
    @Query("SELECT * FROM homework ORDER BY isCompleted ASC, dueEpochMillis ASC")
    fun observeAllHomework(): Flow<List<HomeworkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(homework: HomeworkEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<HomeworkEntity>)

    @Update
    suspend fun update(homework: HomeworkEntity)

    @Query("DELETE FROM homework WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface LearningMaterialDao {
    @Query("SELECT * FROM learning_materials ORDER BY lastOpenedMillis DESC")
    fun observeAllMaterials(): Flow<List<LearningMaterialEntity>>

    @Query("SELECT * FROM learning_materials WHERE isHiddenOrArchived = 0 ORDER BY lastOpenedMillis DESC LIMIT 3")
    fun observeRecentThree(): Flow<List<LearningMaterialEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(material: LearningMaterialEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(materials: List<LearningMaterialEntity>)

    @Update
    suspend fun update(material: LearningMaterialEntity)

    @Query("UPDATE learning_materials SET lastOpenedMillis = :timestamp WHERE id = :id")
    suspend fun touchLastOpened(id: Long, timestamp: Long)
}

@Dao
interface GlossaryDao {
    @Query("SELECT * FROM glossary_entries ORDER BY id ASC")
    fun observeAllEntries(): Flow<List<GlossaryEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<GlossaryEntryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: GlossaryEntryEntity): Long

    @Update
    suspend fun update(entry: GlossaryEntryEntity)
}

@Dao
interface PresentationDao {
    @Query("SELECT * FROM presentations ORDER BY createdAtMillis DESC")
    fun observeAllPresentations(): Flow<List<PresentationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(presentation: PresentationEntity): Long

    @Update
    suspend fun update(presentation: PresentationEntity)
}

@Dao
interface DeviceSyncDao {
    @Query("SELECT * FROM paired_devices ORDER BY id ASC")
    fun observePairedDevices(): Flow<List<PairedDeviceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllDevices(devices: List<PairedDeviceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDevice(device: PairedDeviceEntity): Long

    @Update
    suspend fun updateDevice(device: PairedDeviceEntity)

    @Query("SELECT COUNT(*) FROM paired_devices WHERE isLockedOrRevoked = 0")
    suspend fun countActiveDevices(): Int

    @Query("SELECT * FROM watch_cheat_sheets ORDER BY updatedAtMillis DESC")
    fun observeCheatSheets(): Flow<List<WatchCheatSheetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCheatSheet(sheet: WatchCheatSheetEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllCheatSheets(sheets: List<WatchCheatSheetEntity>)

    @Query("SELECT * FROM notification_logs ORDER BY createdAtMillis DESC")
    fun observeNotifications(): Flow<List<NotificationLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(log: NotificationLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllNotifications(logs: List<NotificationLogEntity>)

    @Update
    suspend fun updateNotification(log: NotificationLogEntity)

    @Query("DELETE FROM notification_logs WHERE id = :id")
    suspend fun deleteNotification(id: Long)

    @Query("DELETE FROM notification_logs")
    suspend fun clearAllNotifications()

    @Query("DELETE FROM notification_logs WHERE createdAtMillis < :cutoffMillis")
    suspend fun pruneNotificationsBefore(cutoffMillis: Long)

    @Query("SELECT * FROM sync_queue ORDER BY createdAtMillis DESC")
    fun observeSyncQueue(): Flow<List<SyncQueueEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun enqueueSync(item: SyncQueueEntity): Long

    @Query("UPDATE sync_queue SET status = 'SYNCED' WHERE status != 'SYNCED'")
    suspend fun markAllSynced()

    @Query("SELECT * FROM ai_task_history ORDER BY createdAtMillis DESC")
    fun observeAiHistory(): Flow<List<AiTaskHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAiHistory(item: AiTaskHistoryEntity): Long

    @Update
    suspend fun updateAiHistory(item: AiTaskHistoryEntity)

    @Query("DELETE FROM ai_task_history WHERE id = :id")
    suspend fun deleteAiHistoryById(id: Long)

    @Query("DELETE FROM ai_task_history")
    suspend fun clearAllAiHistory()

    @Query("DELETE FROM ai_task_history WHERE status = 'COMPLETED' AND createdAtMillis < :cutoffMillis")
    suspend fun pruneCompletedAiHistoryBefore(cutoffMillis: Long)

    @Query("SELECT * FROM sync_conflicts WHERE isResolved = 0 ORDER BY remoteTimestampMillis DESC")
    fun observeOpenConflicts(): Flow<List<SyncConflictEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConflict(conflict: SyncConflictEntity): Long

    @Update
    suspend fun updateConflict(conflict: SyncConflictEntity)
}

@Dao
interface CeFolderDao {
    @Query("SELECT * FROM ce_folders ORDER BY startPage ASC, createdAtMillis ASC")
    fun observeAllFolders(): Flow<List<CeFolderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(folder: CeFolderEntity): Long

    @Update
    suspend fun update(folder: CeFolderEntity)

    @Query("DELETE FROM ce_folders WHERE id = :id")
    suspend fun deleteById(id: Long)
}


