package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subject_periods")
data class SubjectPeriodEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectName: String,
    val ceCode: String,
    val room: String,
    val teacher: String,
    val startHour: Int,
    val startMinute: Int,
    val endHour: Int,
    val endMinute: Int,
    val isCancelled: Boolean = false,
    val isSubstitution: Boolean = false,
    val substitutionNote: String = "",
    val orderIndex: Int = 0
)

@Entity(tableName = "homework")
data class HomeworkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val ceCode: String,
    val description: String,
    val dueEpochMillis: Long,
    val isCompleted: Boolean = false,
    val aiConfidenceCompleted: Boolean = false,
    val syncedWithCalendar: Boolean = true,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

enum class MaterialCategory {
    FACHBUCH,
    CE_ORDNER,
    PDF,
    COLLEGEBLOCK,
    ARBEITSBLATT,
    SCAN
}

@Entity(tableName = "learning_materials")
data class LearningMaterialEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val ceCode: String,
    val topicGroup: String,
    val category: String, // MaterialCategory.name
    val chapterTitle: String = "",
    val pageNumber: Int = 1,
    val totalPages: Int = 1,
    val originalContent: String,
    val editableContent: String,
    val ocrCorrectedText: String = "",
    val uncertainWords: String = "",
    val aiSummary: String = "",
    val imageUri: String = "",
    val isFavorite: Boolean = false,
    val isHiddenOrArchived: Boolean = false,
    val isLearningPackage: Boolean = false,
    val lessonDateLabel: String = "07.12.2026 • 1.-2. Std.",
    val lastOpenedMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "glossary_entries")
data class GlossaryEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val term: String,
    val ceCode: String,
    val simpleExplanation: String,
    val nursingExample: String,
    val detailedExplanation: String = ""
)

@Entity(tableName = "presentations")
data class PresentationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val ceCode: String,
    val themeName: String,
    val participantCount: Int,
    val totalDurationMinutes: Int,
    val slidesJson: String,
    val groupOverviewJson: String,
    val originalSlidesJson: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "paired_devices")
data class PairedDeviceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val deviceName: String,
    val endpointType: String, // TABLET_MAIN, PHONE_MAIN, PHONE_SCANNER, WATCH_WEAROS
    val isConnected: Boolean = true,
    val isLockedOrRevoked: Boolean = false,
    val lastSyncMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "watch_cheat_sheets")
data class WatchCheatSheetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val ceCode: String,
    val concisePoints: String,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "notification_logs")
data class NotificationLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val message: String,
    val isImportantSynced: Boolean = false,
    val isRead: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "sync_queue")
data class SyncQueueEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val entityType: String,
    val summary: String,
    val payloadSizeBytes: Long,
    val payloadJson: String = "",
    val status: String = "PENDING", // PENDING, RETRYING, SYNCED
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "ai_task_history")
data class AiTaskHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val taskTitle: String,
    val status: String, // RUNNING, COMPLETED, FAILED
    val resultPreview: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val completedAtMillis: Long = 0L
)

@Entity(tableName = "sync_conflicts")
data class SyncConflictEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val entityType: String,
    val entityTitle: String,
    val localMaterialId: Long = 0L,
    val sourceDevice: String,
    val localContent: String,
    val remoteContent: String,
    val remoteTimestampMillis: Long = System.currentTimeMillis(),
    val isResolved: Boolean = false
)

@Entity(tableName = "ce_folders")
data class CeFolderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectName: String,
    val ceCode: String,
    val chapterTitle: String = "",
    val startPage: Int = 1,
    val endPage: Int = 1,
    val notes: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)


