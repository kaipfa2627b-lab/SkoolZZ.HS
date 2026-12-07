package com.aistudio.skoolzzhs.shared.data

/**
 * Gemeinsame schulische & Synchronisierungs-Verträge für Haupt-App, Scanner-App und Smartwatch-App.
 */
object SkoolzzContracts {
    const val ACTIVE_CLASS_NAME = "PFA 26.27b"
    const val MAX_PAIRED_ENDPOINTS = 4
    const val DEEP_LINK_SCHEME = "skoolzz"
    const val DEEP_LINK_HOST_OPEN = "open"
    const val EXTRA_MATERIAL_ID = "OPEN_MATERIAL_ID"
    const val EXTRA_IMPORT_TITLE = "SCAN_IMPORT_TITLE"
    const val EXTRA_IMPORT_CE = "SCAN_IMPORT_CE"
    const val EXTRA_IMPORT_OCR = "SCAN_IMPORT_OCR"
    const val LARGE_DOWNLOAD_WARNING_BYTES = 100L * 1024L * 1024L // 100 MB
    const val SCANNER_HANDOFF_PASSPHRASE = "skoolzz_ipc_fileprovider_handoff_v1"
    const val SCANNER_UNLOCK_SCHEME = "skoolzz-scanner"
    const val WATCH_UNLOCK_SCHEME = "skoolzz-watch"
    const val PAIRING_HOST_UNLOCK = "unlock"
    const val ENTITY_WATCH_SNAPSHOT = "WATCH_SNAPSHOT"
    const val ENTITY_WATCH_STATE = "WATCH_STATE"
    const val ENTITY_SCAN = "SCAN"

    fun buildDevicePairQrPayload(endpointType: String, deviceCode: String): String =
        "$DEEP_LINK_SCHEME://pair?type=${endpointType.trim()}&id=${deviceCode.trim()}"

    fun computePairingAckCode(deviceCode: String): String {
        val input = "${deviceCode.trim().uppercase()}::SKOOLZZ-PFA2627B-PAIR"
        var hash = 2166136261L
        for (ch in input) {
            hash = (hash xor ch.code.toLong()) * 16777619L
            hash = hash and 0x7FFFFFFFL
        }
        val sixDigits = (hash % 900_000L) + 100_000L
        return sixDigits.toString()
    }

    data class ParsedPairQr(
        val endpointType: String,
        val deviceCode: String
    )

    fun parsePairQrPayload(raw: String): ParsedPairQr? {
        val clean = raw.trim()
        if (clean.isBlank()) return null
        if (clean.startsWith("SKZ-W-", ignoreCase = true)) {
            return ParsedPairQr("WATCH_WEAROS", clean.uppercase())
        }
        if (clean.startsWith("SKZ-S-", ignoreCase = true)) {
            return ParsedPairQr("SCANNER", clean.uppercase())
        }
        if (clean.startsWith("$DEEP_LINK_SCHEME://pair", ignoreCase = true)) {
            val query = clean.substringAfter("?", "")
            val params = query.split("&").mapNotNull { kv ->
                val parts = kv.split("=", limit = 2)
                if (parts.size == 2) parts[0] to parts[1] else null
            }.toMap()
            val id = params["id"]?.trim().orEmpty()
            val type = params["type"]?.trim().orEmpty().ifBlank {
                when {
                    id.startsWith("SKZ-W-", ignoreCase = true) -> "WATCH_WEAROS"
                    id.startsWith("SKZ-S-", ignoreCase = true) -> "SCANNER"
                    else -> "PHONE_MAIN"
                }
            }
            if (id.isNotBlank()) return ParsedPairQr(type, id.uppercase())
        }
        return null
    }

    val KNOWN_CE_CODES: List<String> = emptyList()
}

data class WatchPeriodPayload(
    val subjectName: String,
    val ceCode: String,
    val room: String,
    val startHour: Int,
    val startMinute: Int,
    val endHour: Int,
    val endMinute: Int
)

data class WatchHomeworkPayload(
    val id: Long,
    val title: String,
    val dueLabel: String,
    val isOverdue: Boolean,
    val isCompleted: Boolean
)

data class WatchCheatSheetPayload(
    val title: String,
    val ceCode: String,
    val concisePoints: String
)

data class WatchSyncedSnapshot(
    val currentSubject: String,
    val currentRoom: String,
    val currentTimeRange: String,
    val nextSubject: String,
    val breakStartMillis: Long,
    val breakDurationMinutes: Int,
    val openHomeworkCount: Int,
    val overdueCount: Int,
    val periods: List<WatchPeriodPayload> = emptyList(),
    val homework: List<WatchHomeworkPayload> = emptyList(),
    val cheatSheets: List<WatchCheatSheetPayload> = emptyList(),
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    fun toJson(): String = buildString {
        append('{')
        appendJsonString("currentSubject", currentSubject); append(',')
        appendJsonString("currentRoom", currentRoom); append(',')
        appendJsonString("currentTimeRange", currentTimeRange); append(',')
        appendJsonString("nextSubject", nextSubject); append(',')
        appendJsonNumber("breakStartMillis", breakStartMillis); append(',')
        appendJsonNumber("breakDurationMinutes", breakDurationMinutes.toLong()); append(',')
        appendJsonNumber("openHomeworkCount", openHomeworkCount.toLong()); append(',')
        appendJsonNumber("overdueCount", overdueCount.toLong()); append(',')
        appendJsonNumber("updatedAtMillis", updatedAtMillis); append(',')
        append("\"periods\":[")
        periods.forEachIndexed { idx, p ->
            if (idx > 0) append(',')
            append('{')
            appendJsonString("subjectName", p.subjectName); append(',')
            appendJsonString("ceCode", p.ceCode); append(',')
            appendJsonString("room", p.room); append(',')
            appendJsonNumber("startHour", p.startHour.toLong()); append(',')
            appendJsonNumber("startMinute", p.startMinute.toLong()); append(',')
            appendJsonNumber("endHour", p.endHour.toLong()); append(',')
            appendJsonNumber("endMinute", p.endMinute.toLong())
            append('}')
        }
        append("],\"homework\":[")
        homework.forEachIndexed { idx, h ->
            if (idx > 0) append(',')
            append('{')
            appendJsonNumber("id", h.id); append(',')
            appendJsonString("title", h.title); append(',')
            appendJsonString("dueLabel", h.dueLabel); append(',')
            appendJsonBool("isOverdue", h.isOverdue); append(',')
            appendJsonBool("isCompleted", h.isCompleted)
            append('}')
        }
        append("],\"cheatSheets\":[")
        cheatSheets.forEachIndexed { idx, c ->
            if (idx > 0) append(',')
            append('{')
            appendJsonString("title", c.title); append(',')
            appendJsonString("ceCode", c.ceCode); append(',')
            appendJsonString("concisePoints", c.concisePoints)
            append('}')
        }
        append("]}")
    }

    companion object {
        fun fromJson(raw: String): WatchSyncedSnapshot? = runCatching {
            val parsed = MiniJsonParser(raw).parseValue() as? Map<*, *> ?: return null
            val periods = (parsed["periods"] as? List<*>)?.mapNotNull { item ->
                val p = item as? Map<*, *> ?: return@mapNotNull null
                WatchPeriodPayload(
                    subjectName = p.str("subjectName"),
                    ceCode = p.str("ceCode"),
                    room = p.str("room"),
                    startHour = p.int("startHour"),
                    startMinute = p.int("startMinute"),
                    endHour = p.int("endHour"),
                    endMinute = p.int("endMinute")
                )
            } ?: emptyList()

            val homework = (parsed["homework"] as? List<*>)?.mapNotNull { item ->
                val h = item as? Map<*, *> ?: return@mapNotNull null
                WatchHomeworkPayload(
                    id = h.long("id"),
                    title = h.str("title"),
                    dueLabel = h.str("dueLabel"),
                    isOverdue = h.bool("isOverdue"),
                    isCompleted = h.bool("isCompleted")
                )
            } ?: emptyList()

            val cheatSheets = (parsed["cheatSheets"] as? List<*>)?.mapNotNull { item ->
                val c = item as? Map<*, *> ?: return@mapNotNull null
                WatchCheatSheetPayload(
                    title = c.str("title"),
                    ceCode = c.str("ceCode"),
                    concisePoints = c.str("concisePoints")
                )
            } ?: emptyList()

            WatchSyncedSnapshot(
                currentSubject = parsed.str("currentSubject"),
                currentRoom = parsed.str("currentRoom"),
                currentTimeRange = parsed.str("currentTimeRange"),
                nextSubject = parsed.str("nextSubject"),
                breakStartMillis = parsed.long("breakStartMillis"),
                breakDurationMinutes = parsed.int("breakDurationMinutes", 20),
                openHomeworkCount = parsed.int("openHomeworkCount"),
                overdueCount = parsed.int("overdueCount"),
                periods = periods,
                homework = homework,
                cheatSheets = cheatSheets,
                updatedAtMillis = parsed.long("updatedAtMillis")
            )
        }.getOrNull()
    }
}

data class WatchStateUpdate(
    val breakStartMillis: Long,
    val breakDurationMinutes: Int,
    val completedHomeworkIds: List<Long> = emptyList(),
    val reopenedHomeworkIds: List<Long> = emptyList(),
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    fun toJson(): String = buildString {
        append('{')
        appendJsonNumber("breakStartMillis", breakStartMillis); append(',')
        appendJsonNumber("breakDurationMinutes", breakDurationMinutes.toLong()); append(',')
        appendJsonNumber("updatedAtMillis", updatedAtMillis); append(',')
        append("\"completedHomeworkIds\":[")
        completedHomeworkIds.forEachIndexed { idx, id ->
            if (idx > 0) append(',')
            append(id)
        }
        append("],\"reopenedHomeworkIds\":[")
        reopenedHomeworkIds.forEachIndexed { idx, id ->
            if (idx > 0) append(',')
            append(id)
        }
        append("]}")
    }

    companion object {
        fun fromJson(raw: String): WatchStateUpdate? = runCatching {
            val parsed = MiniJsonParser(raw).parseValue() as? Map<*, *> ?: return null
            val completed = (parsed["completedHomeworkIds"] as? List<*>)?.mapNotNull { (it as? Number)?.toLong() } ?: emptyList()
            val reopened = (parsed["reopenedHomeworkIds"] as? List<*>)?.mapNotNull { (it as? Number)?.toLong() } ?: emptyList()
            WatchStateUpdate(
                breakStartMillis = parsed.long("breakStartMillis"),
                breakDurationMinutes = parsed.int("breakDurationMinutes", 20),
                completedHomeworkIds = completed,
                reopenedHomeworkIds = reopened,
                updatedAtMillis = parsed.long("updatedAtMillis")
            )
        }.getOrNull()
    }
}

private fun StringBuilder.appendEscaped(value: String) {
    append('"')
    for (ch in value) {
        when (ch) {
            '"' -> append("\\\"")
            '\\' -> append("\\\\")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            else -> if (ch.code < 0x20) {
                append("\\u").append(ch.code.toString(16).padStart(4, '0'))
            } else {
                append(ch)
            }
        }
    }
    append('"')
}

private fun StringBuilder.appendJsonString(key: String, value: String) {
    appendEscaped(key); append(':'); appendEscaped(value)
}

private fun StringBuilder.appendJsonNumber(key: String, value: Long) {
    appendEscaped(key); append(':').append(value)
}

private fun StringBuilder.appendJsonBool(key: String, value: Boolean) {
    appendEscaped(key); append(':').append(value)
}

private fun Map<*, *>.str(key: String, default: String = ""): String =
    (this[key] as? String) ?: default

private fun Map<*, *>.long(key: String, default: Long = 0L): Long =
    (this[key] as? Number)?.toLong() ?: default

private fun Map<*, *>.int(key: String, default: Int = 0): Int =
    (this[key] as? Number)?.toInt() ?: default

private fun Map<*, *>.bool(key: String, default: Boolean = false): Boolean =
    (this[key] as? Boolean) ?: default

private class MiniJsonParser(private val src: String) {
    private var idx = 0

    fun parseValue(): Any? {
        skipWs()
        if (idx >= src.length) return null
        return when (src[idx]) {
            '{' -> parseObject()
            '[' -> parseArray()
            '"' -> parseString()
            't', 'f' -> parseBoolean()
            'n' -> parseNull()
            else -> parseNumber()
        }
    }

    private fun parseObject(): Map<String, Any?> {
        idx++ // '{'
        val map = LinkedHashMap<String, Any?>()
        skipWs()
        if (idx < src.length && src[idx] == '}') {
            idx++
            return map
        }
        while (idx < src.length) {
            skipWs()
            val key = parseString()
            skipWs()
            if (idx < src.length && src[idx] == ':') idx++
            val value = parseValue()
            map[key] = value
            skipWs()
            if (idx < src.length && src[idx] == ',') {
                idx++
            } else {
                if (idx < src.length && src[idx] == '}') idx++
                break
            }
        }
        return map
    }

    private fun parseArray(): List<Any?> {
        idx++ // '['
        val list = ArrayList<Any?>()
        skipWs()
        if (idx < src.length && src[idx] == ']') {
            idx++
            return list
        }
        while (idx < src.length) {
            list.add(parseValue())
            skipWs()
            if (idx < src.length && src[idx] == ',') {
                idx++
            } else {
                if (idx < src.length && src[idx] == ']') idx++
                break
            }
        }
        return list
    }

    private fun parseString(): String {
        if (idx >= src.length || src[idx] != '"') error("Expected '\"' at $idx")
        idx++
        val sb = StringBuilder()
        while (idx < src.length) {
            val ch = src[idx++]
            when (ch) {
                '"' -> return sb.toString()
                '\\' -> {
                    if (idx >= src.length) break
                    when (val esc = src[idx++]) {
                        '"' -> sb.append('"')
                        '\\' -> sb.append('\\')
                        '/' -> sb.append('/')
                        'n' -> sb.append('\n')
                        'r' -> sb.append('\r')
                        't' -> sb.append('\t')
                        'b' -> sb.append('\b')
                        'f' -> sb.append('\u000C')
                        'u' -> if (idx + 4 <= src.length) {
                            sb.append(src.substring(idx, idx + 4).toInt(16).toChar())
                            idx += 4
                        }
                        else -> sb.append(esc)
                    }
                }
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun parseBoolean(): Boolean {
        return if (src.startsWith("true", idx)) {
            idx += 4
            true
        } else {
            idx += 5
            false
        }
    }

    private fun parseNull(): Any? {
        idx += 4
        return null
    }

    private fun parseNumber(): Number {
        val start = idx
        if (idx < src.length && src[idx] == '-') idx++
        while (idx < src.length && src[idx].isDigit()) idx++
        var isFloat = false
        if (idx < src.length && src[idx] == '.') {
            isFloat = true
            idx++
            while (idx < src.length && src[idx].isDigit()) idx++
        }
        if (idx < src.length && (src[idx] == 'e' || src[idx] == 'E')) {
            isFloat = true
            idx++
            if (idx < src.length && (src[idx] == '+' || src[idx] == '-')) idx++
            while (idx < src.length && src[idx].isDigit()) idx++
        }
        val token = src.substring(start, idx)
        return if (isFloat) token.toDouble() else token.toLong()
    }

    private fun skipWs() {
        while (idx < src.length && src[idx].isWhitespace()) idx++
    }
}
