package com.example.data

import com.example.data.local.LearningMaterialEntity
import com.example.data.local.MaterialCategory

/**
 * Pure domain rules shared across ViewModel and unit tests.
 */
object SkoolzzDomainRules {

    const val PIN_COOLDOWN_MILLIS = 60_000L
    const val MAX_PIN_ATTEMPTS_BEFORE_PUK = 5
    const val REAUTH_INTERVAL_MILLIS = 30L * 86_400_000L
    const val INACTIVITY_LOGOUT_MILLIS = 90L * 86_400_000L
    const val MAX_PAIRED_ENDPOINTS = 4

    fun isPinCooldownActive(cooldownUntilMillis: Long, nowMillis: Long): Boolean =
        nowMillis < cooldownUntilMillis

    fun shouldRequireSuperPuk(failedAttempts: Int): Boolean =
        failedAttempts >= MAX_PIN_ATTEMPTS_BEFORE_PUK

    fun isSuperPukValid(
        enteredPuk: String,
        expectedPuk: String,
        expiresAtMillis: Long,
        nowMillis: Long
    ): Boolean {
        if (expectedPuk.isBlank() || enteredPuk.isBlank()) return false
        if (expiresAtMillis > 0L && nowMillis > expiresAtMillis) return false
        return enteredPuk.trim() == expectedPuk.trim()
    }

    fun isReauth30DaysDue(lastAuthMillis: Long, nowMillis: Long): Boolean =
        lastAuthMillis > 0L && (nowMillis - lastAuthMillis) >= REAUTH_INTERVAL_MILLIS

    fun isInactive90DaysDue(lastInteractionMillis: Long, nowMillis: Long): Boolean =
        lastInteractionMillis > 0L && (nowMillis - lastInteractionMillis) >= INACTIVITY_LOGOUT_MILLIS

    fun isBreakActive(breakStartMillis: Long, durationMinutes: Int, nowMillis: Long): Boolean {
        if (breakStartMillis <= 0L || durationMinutes <= 0) return false
        val end = breakStartMillis + durationMinutes * 60_000L
        return nowMillis in breakStartMillis until end
    }

    fun computeRemainingBreakSeconds(breakStartMillis: Long, durationMinutes: Int, nowMillis: Long): Long {
        if (breakStartMillis <= 0L) return 0L
        val end = breakStartMillis + durationMinutes * 60_000L
        return ((end - nowMillis) / 1000L).coerceAtLeast(0L)
    }

    fun normalizeMedicalSpellQuery(raw: String): String = raw.lowercase()
        .replace("tachikardie", "tachykardie")
        .replace("blutdruk", "blutdruck")
        .replace("hygene", "hygiene")
        .replace("desinfekzion", "desinfektion")
        .replace("dekupitus", "dekubitus")
        .replace("dyspno", "dyspnoe")
        .trim()

    /**
     * Central Search exclusively searches indexed learning materials
     * (Fachbuch, CE, PDF, Arbeitsblatt, Collegeblock, Scans) and strictly excludes
     * archived/hidden records, Watch cheat sheets, and Presentations.
     */
    fun searchMaterialsOnly(
        query: String,
        allMaterials: List<LearningMaterialEntity>
    ): List<Pair<LearningMaterialEntity, Boolean>> {
        val raw = query.trim()
        if (raw.isEmpty()) return emptyList()
        val normalized = normalizeMedicalSpellQuery(raw)
        val rawLower = raw.lowercase()

        return allMaterials
            .filter { !it.isHiddenOrArchived && it.category in MaterialCategory.entries.map { c -> c.name } }
            .mapNotNull { m ->
                val hayTitle = m.title.lowercase()
                val hayBody = (
                    m.originalContent + " " +
                        m.editableContent + " " +
                        m.ocrCorrectedText + " " +
                        m.chapterTitle + " " +
                        m.ceCode
                    ).lowercase()
                val matchesRaw = hayTitle.contains(rawLower) || hayBody.contains(rawLower)
                val matchesSpell = hayTitle.contains(normalized) || hayBody.contains(normalized)
                when {
                    matchesRaw -> m to false
                    matchesSpell -> m to true
                    else -> null
                }
            }
    }

    fun mergeConflictPreservingBoth(
        localContent: String,
        remoteContent: String,
        sourceDevice: String
    ): String = buildString {
        appendLine("--- Lokale Version ---")
        appendLine(localContent.trim())
        appendLine()
        appendLine("--- Version von $sourceDevice ---")
        append(remoteContent.trim())
    }
}
