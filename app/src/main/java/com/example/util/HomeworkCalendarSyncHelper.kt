package com.example.util

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.CalendarContract
import androidx.core.content.ContextCompat
import com.example.data.local.HomeworkEntity
import java.util.TimeZone

data class CalendarSyncOutcome(
    val syncedCount: Int,
    val calendarLabel: String,
    val message: String
)

/**
 * Syncs ONLY Homework deadlines (explicitly never timetable/subject periods)
 * to the Android Google/system Calendar provider or via Calendar Insert Intent.
 */
object HomeworkCalendarSyncHelper {

    fun hasCalendarPermissions(context: Context): Boolean {
        val readOk = ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) ==
            PackageManager.PERMISSION_GRANTED
        val writeOk = ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_CALENDAR) ==
            PackageManager.PERMISSION_GRANTED
        return readOk && writeOk
    }

    fun openCalendarInsertForHomework(context: Context, hw: HomeworkEntity): Boolean {
        val intent = Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            putExtra(CalendarContract.Events.TITLE, "[\$koolZZ Hausaufgabe] ${hw.title}")
            putExtra(CalendarContract.Events.DESCRIPTION, "${hw.ceCode}\n${hw.description}\n[SKOOLZZ_HW_ID:${hw.id}]")
            putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, hw.dueEpochMillis)
            putExtra(CalendarContract.EXTRA_EVENT_END_TIME, hw.dueEpochMillis + 3_600_000L)
            putExtra(CalendarContract.Events.AVAILABILITY, CalendarContract.Events.AVAILABILITY_FREE)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    /**
     * Synchronisiert ausschließlich Hausaufgaben (`HomeworkEntity`, niemals Stundenplan-Unterricht!)
     * direkt mit dem primären Google-/Android-Kalender des Geräts.
     */
    fun syncHomeworkWithDeviceGoogleCalendar(
        context: Context,
        homeworkList: List<HomeworkEntity>
    ): CalendarSyncOutcome {
        if (!hasCalendarPermissions(context)) {
            return CalendarSyncOutcome(0, "", "Kalenderberechtigung fehlt.")
        }
        if (homeworkList.isEmpty()) {
            return CalendarSyncOutcome(0, "", "Keine Hausaufgaben zum Synchronisieren vorhanden.")
        }

        val resolver = context.contentResolver
        val calProjection = arrayOf(
            CalendarContract.Calendars._ID,
            CalendarContract.Calendars.CALENDAR_DISPLAY_NAME,
            CalendarContract.Calendars.ACCOUNT_TYPE,
            CalendarContract.Calendars.IS_PRIMARY
        )
        var targetCalId: Long? = null
        var targetCalName = ""

        runCatching {
            resolver.query(
                CalendarContract.Calendars.CONTENT_URI,
                calProjection,
                "${CalendarContract.Calendars.CALENDAR_ACCESS_LEVEL} >= ?",
                arrayOf(CalendarContract.Calendars.CAL_ACCESS_CONTRIBUTOR.toString()),
                "${CalendarContract.Calendars.IS_PRIMARY} DESC"
            )?.use { cursor ->
                while (cursor.moveToNext()) {
                    val id = cursor.getLong(0)
                    val name = cursor.getString(1).orEmpty()
                    val acctType = cursor.getString(2).orEmpty()
                    val isPrimary = cursor.getInt(3) == 1
                    if (targetCalId == null || (acctType == "com.google" && isPrimary)) {
                        targetCalId = id
                        targetCalName = name.ifBlank { acctType }
                        if (acctType == "com.google" && isPrimary) break
                    }
                }
            }
        }

        val calId = targetCalId ?: return CalendarSyncOutcome(
            syncedCount = 0,
            calendarLabel = "",
            message = "Kein beschreibbarer Google-/Android-Kalender auf dem Gerät gefunden."
        )

        val tzId = TimeZone.getDefault().id
        var created = 0
        var updated = 0

        homeworkList.forEach { hw ->
            val marker = "[SKOOLZZ_HW_ID:${hw.id}]"
            val titlePrefix = if (hw.isCompleted) "[\$koolZZ Erledigt]" else "[\$koolZZ Hausaufgabe]"
            val eventTitle = "$titlePrefix ${hw.title}"
            val eventDesc = "${hw.ceCode}\n${hw.description}\n$marker"

            var existingEventId: Long? = null
            runCatching {
                resolver.query(
                    CalendarContract.Events.CONTENT_URI,
                    arrayOf(CalendarContract.Events._ID),
                    "${CalendarContract.Events.CALENDAR_ID} = ? AND ${CalendarContract.Events.DESCRIPTION} LIKE ?",
                    arrayOf(calId.toString(), "%$marker%"),
                    null
                )?.use { c ->
                    if (c.moveToFirst()) existingEventId = c.getLong(0)
                }
            }

            val values = ContentValues().apply {
                put(CalendarContract.Events.CALENDAR_ID, calId)
                put(CalendarContract.Events.TITLE, eventTitle)
                put(CalendarContract.Events.DESCRIPTION, eventDesc)
                put(CalendarContract.Events.DTSTART, hw.dueEpochMillis)
                put(CalendarContract.Events.DTEND, hw.dueEpochMillis + 3_600_000L)
                put(CalendarContract.Events.EVENT_TIMEZONE, tzId)
                put(CalendarContract.Events.AVAILABILITY, CalendarContract.Events.AVAILABILITY_FREE)
            }

            if (existingEventId != null) {
                val rows = runCatching {
                    resolver.update(
                        CalendarContract.Events.CONTENT_URI,
                        values,
                        "${CalendarContract.Events._ID} = ?",
                        arrayOf(existingEventId.toString())
                    )
                }.getOrDefault(0)
                if (rows > 0) updated++
            } else {
                val uri = runCatching {
                    resolver.insert(CalendarContract.Events.CONTENT_URI, values)
                }.getOrNull()
                if (uri != null) created++
            }
        }

        val total = created + updated
        return CalendarSyncOutcome(
            syncedCount = total,
            calendarLabel = targetCalName,
            message = "Kalender „$targetCalName“ synchronisiert: $created neu, $updated aktualisiert (ohne Stundenplan)."
        )
    }
}
