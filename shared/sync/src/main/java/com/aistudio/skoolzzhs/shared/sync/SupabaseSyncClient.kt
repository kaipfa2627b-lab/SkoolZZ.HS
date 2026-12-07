package com.aistudio.skoolzzhs.shared.sync

import com.aistudio.skoolzzhs.shared.data.SkoolzzContracts
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class SupabaseEndpointConfig(
    val projectUrl: String,
    val anonKey: String,
    val accessToken: String = ""
) {
    val isConfigured: Boolean
        get() = projectUrl.trim().startsWith("https://") && anonKey.isNotBlank()

    val bearerToken: String
        get() {
            val jwt = accessToken.trim()
            if (jwt.isNotBlank()) return jwt
            val key = anonKey.trim()
            // Neue Supabase sb_publishable_-Keys sind keine JWTs und dürfen nicht als Bearer-Token gesendet werden
            return if (key.startsWith("sb_publishable_")) "" else key
        }
}

data class SupabaseAuthResult(
    val success: Boolean,
    val accessToken: String = "",
    val userId: String = "",
    val message: String = ""
)

data class SupabaseEdgeResult(
    val success: Boolean,
    val responseBody: String = "",
    val statusCode: Int = 0,
    val errorMessage: String = ""
)

data class SyncPushResult(
    val pushedToCloud: Boolean,
    val statusNote: String
)

data class PulledSyncRecord(
    val recordId: String,
    val entityType: String,
    val summary: String,
    val updatedAtMillis: Long,
    val deviceOwner: String,
    val payload: String = ""
)

data class PulledDeviceStatus(
    val deviceCode: String,
    val deviceName: String,
    val endpointType: String,
    val isRevoked: Boolean,
    val lastSeenMillis: Long
)

data class SupabaseConnectionCheckResult(
    val reachable: Boolean,
    val schemaReady: Boolean,
    val statusCode: Int = 0,
    val message: String
)

/**
 * Schlanker Supabase-Client (Auth, PostgREST-Sync & Edge Functions) ohne fest einkodierte Geheimnisse.
 * Nutzt ausschließlich laufzeitseitig konfigurierte URL + Anon-Key sowie optionale Nutzer-JWTs.
 */
class SupabaseSyncClient {

    suspend fun signUpWithEmail(
        config: SupabaseEndpointConfig,
        email: String,
        password: String,
        displayName: String
    ): SupabaseAuthResult = withContext(Dispatchers.IO) {
        if (!config.isConfigured) {
            return@withContext SupabaseAuthResult(
                success = false,
                message = "Supabase noch nicht konfiguriert – lokal gespeichert."
            )
        }
        runCatching {
            val endpoint = "${config.projectUrl.trimEnd('/')}/auth/v1/signup"
            val payload = JSONObject().apply {
                put("email", email.trim())
                put("password", password)
                if (displayName.isNotBlank()) {
                    put("data", JSONObject().put("display_name", displayName.trim()))
                }
            }.toString()

            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 8000
                readTimeout = 8000
                doOutput = true
                setRequestProperty("apikey", config.anonKey.trim())
                setRequestProperty("Content-Type", "application/json")
            }
            conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            val raw = readResponseBody(conn, code)
            conn.disconnect()

            val obj = runCatching { JSONObject(raw) }.getOrNull()
            if (code in 200..299) {
                val token = obj?.optString("access_token").orEmpty()
                val userId = obj?.optJSONObject("user")?.optString("id")
                    ?.ifBlank { obj.optString("id") }.orEmpty()
                val note = if (token.isNotBlank()) {
                    "Supabase-Konto registriert & angemeldet."
                } else {
                    "Supabase-Konto angelegt (ggf. E-Mail-Bestätigung erforderlich)."
                }
                SupabaseAuthResult(success = true, accessToken = token, userId = userId, message = note)
            } else {
                val errMsg = obj?.optString("msg")
                    ?.ifBlank { obj.optString("error_description") }
                    ?.ifBlank { obj.optString("message") }
                    ?: "Supabase-Registrierung fehlgeschlagen (HTTP $code)."
                SupabaseAuthResult(success = false, message = errMsg)
            }
        }.getOrElse { err ->
            SupabaseAuthResult(
                success = false,
                message = "Supabase-Auth offline: ${err.localizedMessage ?: "Verbindungsfehler"}"
            )
        }
    }

    suspend fun signInWithPassword(
        config: SupabaseEndpointConfig,
        email: String,
        password: String
    ): SupabaseAuthResult = withContext(Dispatchers.IO) {
        if (!config.isConfigured) {
            return@withContext SupabaseAuthResult(
                success = false,
                message = "Supabase nicht konfiguriert – lokale Anmeldung genutzt."
            )
        }
        runCatching {
            val endpoint = "${config.projectUrl.trimEnd('/')}/auth/v1/token?grant_type=password"
            val payload = JSONObject().apply {
                put("email", email.trim())
                put("password", password)
            }.toString()

            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 8000
                readTimeout = 8000
                doOutput = true
                setRequestProperty("apikey", config.anonKey.trim())
                setRequestProperty("Content-Type", "application/json")
            }
            conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            val raw = readResponseBody(conn, code)
            conn.disconnect()

            val obj = runCatching { JSONObject(raw) }.getOrNull()
            if (code in 200..299) {
                val token = obj?.optString("access_token").orEmpty()
                val userId = obj?.optJSONObject("user")?.optString("id").orEmpty()
                SupabaseAuthResult(
                    success = token.isNotBlank(),
                    accessToken = token,
                    userId = userId,
                    message = if (token.isNotBlank()) "Über Supabase Auth angemeldet." else "Kein Sitzungstoken erhalten."
                )
            } else {
                val errMsg = obj?.optString("error_description")
                    ?.ifBlank { obj.optString("msg") }
                    ?.ifBlank { obj.optString("message") }
                    ?: "Supabase-Anmeldung fehlgeschlagen (HTTP $code)."
                SupabaseAuthResult(success = false, message = errMsg)
            }
        }.getOrElse { err ->
            SupabaseAuthResult(
                success = false,
                message = "Supabase-Login offline: ${err.localizedMessage ?: "Verbindungsfehler"}"
            )
        }
    }

    suspend fun signOut(config: SupabaseEndpointConfig): Boolean = withContext(Dispatchers.IO) {
        if (!config.isConfigured || config.accessToken.isBlank()) return@withContext false
        runCatching {
            val endpoint = "${config.projectUrl.trimEnd('/')}/auth/v1/logout"
            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 6000
                readTimeout = 6000
                setRequestProperty("apikey", config.anonKey.trim())
                setRequestProperty("Authorization", "Bearer ${config.accessToken.trim()}")
            }
            val code = conn.responseCode
            conn.disconnect()
            code in 200..299
        }.getOrDefault(false)
    }

    suspend fun updateUserPassword(
        config: SupabaseEndpointConfig,
        newPassword: String
    ): SupabaseAuthResult = withContext(Dispatchers.IO) {
        if (!config.isConfigured || config.accessToken.isBlank()) {
            return@withContext SupabaseAuthResult(
                success = false,
                message = "Keine aktive Supabase-Sitzung für Passwort-Synchronisierung."
            )
        }
        if (newPassword.length < 6) {
            return@withContext SupabaseAuthResult(
                success = false,
                message = "Passwort muss mindestens 6 Zeichen lang sein."
            )
        }
        runCatching {
            val endpoint = "${config.projectUrl.trimEnd('/')}/auth/v1/user"
            val payload = JSONObject().put("password", newPassword).toString()
            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "PUT"
                connectTimeout = 8000
                readTimeout = 8000
                doOutput = true
                setRequestProperty("apikey", config.anonKey.trim())
                setRequestProperty("Authorization", "Bearer ${config.accessToken.trim()}")
                setRequestProperty("Content-Type", "application/json")
            }
            conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            val raw = readResponseBody(conn, code)
            conn.disconnect()
            if (code in 200..299) {
                SupabaseAuthResult(success = true, message = "Kontopasswort in Supabase aktualisiert.")
            } else {
                val msg = runCatching { JSONObject(raw).optString("msg") }.getOrNull().orEmpty()
                    .ifBlank { "Supabase-Passwortänderung fehlgeschlagen (HTTP $code)." }
                SupabaseAuthResult(success = false, message = msg)
            }
        }.getOrElse { err ->
            SupabaseAuthResult(
                success = false,
                message = "Supabase-Passwortänderung offline: ${err.localizedMessage ?: "Verbindungsfehler"}"
            )
        }
    }

    suspend fun invokeEdgeFunction(
        config: SupabaseEndpointConfig,
        functionName: String,
        jsonBody: String,
        timeoutMs: Int = 18_000
    ): SupabaseEdgeResult = withContext(Dispatchers.IO) {
        if (!config.isConfigured) {
            return@withContext SupabaseEdgeResult(
                success = false,
                errorMessage = "Supabase-Projekt-URL oder Anon-Key nicht konfiguriert."
            )
        }
        runCatching {
            val endpoint = "${config.projectUrl.trimEnd('/')}/functions/v1/${functionName.trim()}"
            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = timeoutMs
                readTimeout = timeoutMs
                doOutput = true
                setRequestProperty("apikey", config.anonKey.trim())
                if (config.bearerToken.isNotBlank()) {
                    setRequestProperty("Authorization", "Bearer ${config.bearerToken}")
                }
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Accept", "application/json")
            }
            conn.outputStream.use { it.write(jsonBody.toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            val raw = readResponseBody(conn, code)
            conn.disconnect()
            if (code in 200..299 && raw.isNotBlank()) {
                SupabaseEdgeResult(success = true, responseBody = raw, statusCode = code)
            } else {
                SupabaseEdgeResult(
                    success = false,
                    responseBody = raw,
                    statusCode = code,
                    errorMessage = "Supabase Edge Function '$functionName' HTTP $code"
                )
            }
        }.getOrElse { err ->
            SupabaseEdgeResult(
                success = false,
                errorMessage = err.localizedMessage ?: "Netzwerkfehler bei Supabase Edge Function"
            )
        }
    }

    suspend fun pushRecord(
        config: SupabaseEndpointConfig,
        table: String,
        jsonBody: String,
        payloadBytes: Long,
        isWifiConnected: Boolean
    ): SyncPushResult = withContext(Dispatchers.IO) {
        if (!isWifiConnected && payloadBytes > 512_000L) {
            return@withContext SyncPushResult(
                pushedToCloud = false,
                statusNote = "Große Datei (>500 KB) wartet auf WLAN (keine mobilen Daten)."
            )
        }
        if (payloadBytes > SkoolzzContracts.LARGE_DOWNLOAD_WARNING_BYTES) {
            return@withContext SyncPushResult(
                pushedToCloud = false,
                statusNote = "Übertragung > 100 MB erfordert Nutzerbestätigung im WLAN."
            )
        }
        if (!config.isConfigured) {
            return@withContext SyncPushResult(
                pushedToCloud = false,
                statusNote = "Lokal in Sync-Warteschlange gesichert (Supabase-Projekt-URL noch nicht hinterlegt)."
            )
        }
        runCatching {
            val endpoint = "${config.projectUrl.trimEnd('/')}/rest/v1/$table"
            var code = executePost(endpoint, config, jsonBody)
            if (code == 400) {
                val stripped = runCatching {
                    JSONObject(jsonBody).apply { remove("payload") }.toString()
                }.getOrNull()
                if (stripped != null && stripped != jsonBody) {
                    code = executePost(endpoint, config, stripped)
                }
            }
            if (code in 200..299) {
                SyncPushResult(true, "Supabase-Sync erfolgreich (HTTP $code).")
            } else {
                SyncPushResult(false, "Supabase-Sync HTTP $code – erneuter Versuch geplant.")
            }
        }.getOrElse { err ->
            SyncPushResult(false, "Offline / Sync-Fehler: ${err.localizedMessage ?: "Unbekannt"}")
        }
    }

    private fun executePost(
        endpoint: String,
        config: SupabaseEndpointConfig,
        jsonBody: String,
        onConflictColumn: String = "record_id"
    ): Int {
        val targetUrl = buildUpsertUrl(endpoint, onConflictColumn)
        val conn = (URL(targetUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 8000
            readTimeout = 8000
            doOutput = true
            setRequestProperty("apikey", config.anonKey.trim())
            if (config.bearerToken.isNotBlank()) {
                setRequestProperty("Authorization", "Bearer ${config.bearerToken}")
            }
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Prefer", "resolution=merge-duplicates,return=minimal")
        }
        conn.outputStream.use { it.write(jsonBody.toByteArray(Charsets.UTF_8)) }
        val code = conn.responseCode
        conn.disconnect()
        return code
    }

    suspend fun syncDeviceStatus(
        config: SupabaseEndpointConfig,
        deviceCode: String,
        deviceName: String,
        endpointType: String,
        isRevoked: Boolean,
        lastSeenMillis: Long = System.currentTimeMillis()
    ): SyncPushResult = withContext(Dispatchers.IO) {
        if (!config.isConfigured || config.accessToken.isBlank()) {
            return@withContext SyncPushResult(false, "Gerätestatus lokal gespeichert (keine aktive Supabase-Sitzung).")
        }
        runCatching {
            val endpoint = "${config.projectUrl.trimEnd('/')}/rest/v1/skoolzz_devices"
            val body = JSONObject().apply {
                put("device_code", deviceCode)
                put("device_name", deviceName)
                put("endpoint_type", endpointType)
                put("is_revoked", isRevoked)
                put("last_seen_millis", lastSeenMillis)
            }.toString()
            val code = executePost(endpoint, config, body, onConflictColumn = "owner_id,device_code")
            if (code in 200..299) {
                SyncPushResult(true, "Gerätestatus in Supabase synchronisiert (HTTP $code).")
            } else {
                SyncPushResult(false, "Geräte-Sync HTTP $code")
            }
        }.getOrElse { err ->
            SyncPushResult(false, "Geräte-Sync offline: ${err.localizedMessage ?: "Unbekannt"}")
        }
    }

    suspend fun pullDeviceStatuses(config: SupabaseEndpointConfig): List<PulledDeviceStatus> = withContext(Dispatchers.IO) {
        if (!config.isConfigured || config.accessToken.isBlank()) return@withContext emptyList()
        runCatching {
            val url = "${config.projectUrl.trimEnd('/')}/rest/v1/skoolzz_devices?select=device_code,device_name,endpoint_type,is_revoked,last_seen_millis"
            val (code, body) = executeGet(url, config)
            if (code !in 200..299 || body.isBlank()) return@runCatching emptyList()
            val arr = JSONArray(body)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                PulledDeviceStatus(
                    deviceCode = obj.optString("device_code"),
                    deviceName = obj.optString("device_name"),
                    endpointType = obj.optString("endpoint_type"),
                    isRevoked = obj.optBoolean("is_revoked", false),
                    lastSeenMillis = obj.optLong("last_seen_millis", 0L)
                )
            }
        }.getOrDefault(emptyList())
    }

    suspend fun deleteOwnRecords(
        config: SupabaseEndpointConfig,
        table: String = "skoolzz_sync_records"
    ): Boolean = withContext(Dispatchers.IO) {
        if (!config.isConfigured || config.accessToken.isBlank()) return@withContext false
        runCatching {
            val endpoint = "${config.projectUrl.trimEnd('/')}/rest/v1/$table?updated_at_millis=gte.0"
            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "DELETE"
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("apikey", config.anonKey.trim())
                setRequestProperty("Authorization", "Bearer ${config.accessToken.trim()}")
                setRequestProperty("Prefer", "return=minimal")
            }
            val code = conn.responseCode
            conn.disconnect()
            code in 200..299
        }.getOrDefault(false)
    }

    suspend fun pullRecords(
        config: SupabaseEndpointConfig,
        table: String,
        limit: Int = 50
    ): List<PulledSyncRecord> = withContext(Dispatchers.IO) {
        if (!config.isConfigured) return@withContext emptyList()
        runCatching {
            val baseUrl = "${config.projectUrl.trimEnd('/')}/rest/v1/$table"
            var resp = executeGet(
                "$baseUrl?select=record_id,entity_type,summary,payload,updated_at_millis,device_owner&order=updated_at_millis.desc&limit=$limit",
                config
            )
            if (resp.first == 400) {
                resp = executeGet(
                    "$baseUrl?select=record_id,entity_type,summary,updated_at_millis,device_owner&order=updated_at_millis.desc&limit=$limit",
                    config
                )
            }
            val body = resp.second
            if (resp.first !in 200..299 || body.isBlank()) return@runCatching emptyList()
            val arr = JSONArray(body)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                PulledSyncRecord(
                    recordId = obj.optString("record_id"),
                    entityType = obj.optString("entity_type"),
                    summary = obj.optString("summary"),
                    updatedAtMillis = obj.optLong("updated_at_millis"),
                    deviceOwner = obj.optString("device_owner"),
                    payload = obj.optString("payload")
                )
            }
        }.getOrDefault(emptyList())
    }

    suspend fun testConnection(config: SupabaseEndpointConfig): SupabaseConnectionCheckResult =
        withContext(Dispatchers.IO) {
            val cleanUrl = config.projectUrl.trim()
            if (!cleanUrl.startsWith("https://") || config.anonKey.isBlank()) {
                return@withContext SupabaseConnectionCheckResult(
                    reachable = false,
                    schemaReady = false,
                    message = "Bitte gültige https://-Projekt-URL und Anon-Key angeben."
                )
            }
            runCatching {
                val baseUrl = "${cleanUrl.trimEnd('/')}/rest/v1/skoolzz_sync_records?select=record_id&limit=1"
                val (code, body) = executeGet(baseUrl, config)
                when {
                    code in 200..299 -> SupabaseConnectionCheckResult(
                        reachable = true,
                        schemaReady = true,
                        statusCode = code,
                        message = "Verbunden! Tabelle skoolzz_sync_records ist bereit (HTTP $code)."
                    )
                    code == 401 || code == 403 -> SupabaseConnectionCheckResult(
                        reachable = true,
                        schemaReady = true,
                        statusCode = code,
                        message = "Supabase erreichbar (HTTP $code). RLS aktiv: bitte in der App anmelden oder Anon-Key prüfen."
                    )
                    code == 404 || body.contains("PGRST205") || body.contains("does not exist", ignoreCase = true) ->
                        SupabaseConnectionCheckResult(
                            reachable = true,
                            schemaReady = false,
                            statusCode = code,
                            message = "Supabase erreichbar, aber SQL-Schema fehlt noch (supabase/migrations/20261207000000_skoolzz_schema.sql ausführen)."
                        )
                    else -> SupabaseConnectionCheckResult(
                        reachable = true,
                        schemaReady = false,
                        statusCode = code,
                        message = "Supabase-Antwort HTTP $code: ${body.take(120)}"
                    )
                }
            }.getOrElse { err ->
                SupabaseConnectionCheckResult(
                    reachable = false,
                    schemaReady = false,
                    message = "Keine Verbindung zu Supabase: ${err.localizedMessage ?: "Netzwerkfehler"}"
                )
            }
        }

    private fun executeGet(endpoint: String, config: SupabaseEndpointConfig): Pair<Int, String> {
        val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("apikey", config.anonKey.trim())
            if (config.bearerToken.isNotBlank()) {
                setRequestProperty("Authorization", "Bearer ${config.bearerToken}")
            }
            setRequestProperty("Accept", "application/json")
        }
        val code = conn.responseCode
        val body = readResponseBody(conn, code)
        conn.disconnect()
        return code to body
    }

    private fun readResponseBody(conn: HttpURLConnection, code: Int): String = runCatching {
        val stream = if (code in 200..299) conn.inputStream else conn.errorStream
        stream?.bufferedReader()?.use { it.readText() }.orEmpty()
    }.getOrDefault("")

    companion object {
        fun buildUpsertUrl(endpoint: String, onConflictColumn: String = "record_id"): String {
            val clean = endpoint.trim()
            if (onConflictColumn.isBlank() || clean.contains("on_conflict=")) return clean
            val sep = if (clean.contains('?')) '&' else '?'
            return "$clean${sep}on_conflict=$onConflictColumn"
        }
    }
}
