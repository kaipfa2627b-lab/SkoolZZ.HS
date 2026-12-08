package com.aistudio.skoolzzhs.watch

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.Card
import androidx.wear.compose.material3.CardDefaults
import androidx.wear.compose.material3.ColorScheme
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.OutlinedButton
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.TimeText
import com.aistudio.skoolzzhs.shared.data.QrMatrixHelper
import com.aistudio.skoolzzhs.shared.data.SkoolzzContracts
import com.aistudio.skoolzzhs.shared.data.WatchStateUpdate
import com.aistudio.skoolzzhs.shared.data.WatchSyncedSnapshot
import com.aistudio.skoolzzhs.shared.design.SkoolzzPalette
import com.aistudio.skoolzzhs.shared.sync.SupabaseEndpointConfig
import com.aistudio.skoolzzhs.shared.sync.SupabaseSyncClient
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.util.Calendar
import java.util.Locale

private const val WATCH_PREFS_NAME = "skoolzz_watch_prefs"
private const val KEY_IS_PAIRED = "is_paired"
private const val KEY_DEVICE_CODE = "watch_device_code"
private const val KEY_PAIRED_HOST = "paired_host"
private const val KEY_SNAPSHOT_JSON = "snapshot_json"
private const val KEY_BREAK_START = "break_start_millis"
private const val KEY_LAST_ALERT_MINUTE = "last_alert_minute"
private const val KEY_SUPABASE_URL = "sb_url"
private const val KEY_SUPABASE_KEY = "sb_key"
private const val KEY_SUPABASE_TOKEN = "sb_token"

class WatchMainActivity : ComponentActivity() {

    private var unlockTrigger by mutableStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleUnlockIntent(intent)
        setContent {
            MaterialTheme(
                colorScheme = ColorScheme(
                    primary = SkoolzzPalette.PrimaryCobalt,
                    onPrimary = Color.White,
                    secondary = SkoolzzPalette.TealFriendly,
                    onSecondary = Color.White,
                    tertiary = SkoolzzPalette.AmberTertiary,
                    onTertiary = Color.White,
                    background = SkoolzzPalette.LightBackground,
                    onBackground = SkoolzzPalette.LightTextPrimary,
                    surfaceContainer = SkoolzzPalette.LightSurface,
                    surfaceContainerLow = SkoolzzPalette.LightSurfaceContainerLow,
                    surfaceContainerHigh = SkoolzzPalette.LightSurfaceSoft,
                    onSurface = SkoolzzPalette.LightTextPrimary,
                    onSurfaceVariant = SkoolzzPalette.LightTextSecondary
                )
            ) {
                SmartwatchAppRoot(unlockTrigger = unlockTrigger)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleUnlockIntent(intent)
    }

    private fun handleUnlockIntent(intent: Intent?) {
        val data = intent?.data ?: return
        if (data.scheme == SkoolzzContracts.WATCH_UNLOCK_SCHEME && data.host == SkoolzzContracts.PAIRING_HOST_UNLOCK) {
            val prefs = getSharedPreferences(WATCH_PREFS_NAME, Context.MODE_PRIVATE)
            val deviceCode = prefs.getString(KEY_DEVICE_CODE, null).orEmpty()
            val id = data.getQueryParameter("id").orEmpty()
            val ack = data.getQueryParameter("ack").orEmpty()
            val host = data.getQueryParameter("host").orEmpty().ifBlank { "Haupt-App" }
            if (deviceCode.isNotBlank() &&
                id.equals(deviceCode, ignoreCase = true) &&
                ack == SkoolzzContracts.computePairingAckCode(deviceCode)
            ) {
                val editor = prefs.edit()
                    .putBoolean(KEY_IS_PAIRED, true)
                    .putString(KEY_PAIRED_HOST, host)
                data.getQueryParameter("snapshot")?.takeIf { it.isNotBlank() }?.let { rawSnap ->
                    WatchSyncedSnapshot.fromJson(rawSnap)?.let { parsed ->
                        editor.putString(KEY_SNAPSHOT_JSON, parsed.toJson())
                        if (parsed.breakStartMillis > 0L) {
                            editor.putLong(KEY_BREAK_START, parsed.breakStartMillis)
                        }
                    }
                }
                data.getQueryParameter("sbUrl")?.takeIf { it.isNotBlank() }?.let {
                    editor.putString(KEY_SUPABASE_URL, it.trim())
                }
                data.getQueryParameter("sbKey")?.takeIf { it.isNotBlank() }?.let {
                    editor.putString(KEY_SUPABASE_KEY, it.trim())
                }
                data.getQueryParameter("sbToken")?.takeIf { it.isNotBlank() }?.let {
                    editor.putString(KEY_SUPABASE_TOKEN, it.trim())
                }
                editor.apply()
                unlockTrigger++
            }
        }
    }
}

@Composable
fun SmartwatchAppRoot(unlockTrigger: Int = 0) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(WATCH_PREFS_NAME, Context.MODE_PRIVATE) }

    val deviceCode = remember {
        prefs.getString(KEY_DEVICE_CODE, null) ?: run {
            val generated = "SKZ-W-${(1000..9999).random()}"
            prefs.edit().putString(KEY_DEVICE_CODE, generated).apply()
            generated
        }
    }

    var isPaired by remember(unlockTrigger) {
        mutableStateOf(prefs.getBoolean(KEY_IS_PAIRED, false))
    }
    var pairedHost by remember(unlockTrigger) {
        mutableStateOf(prefs.getString(KEY_PAIRED_HOST, "Haupt-App") ?: "Haupt-App")
    }

    // Strikte QR-Sperre: Vor erfolgreicher Verbindung wird ausschließlich der QR-Code gezeigt!
    if (!isPaired) {
        WatchQrOnlyLockScreen(
            deviceCode = deviceCode,
            onVerifyAckCode = { entered ->
                if (entered.trim() == SkoolzzContracts.computePairingAckCode(deviceCode)) {
                    prefs.edit()
                        .putBoolean(KEY_IS_PAIRED, true)
                        .putString(KEY_PAIRED_HOST, "Haupt-App")
                        .apply()
                    pairedHost = "Haupt-App"
                    isPaired = true
                    triggerWatchVibration(context, short = false)
                    true
                } else {
                    false
                }
            }
        )
        return
    }

    // Ab hier ist die Uhr mit der Haupt-App verbunden: freundliches helles Wear OS Layout
    val coroutineScope = rememberCoroutineScope()
    val syncClient = remember { SupabaseSyncClient() }
    val supabaseConfig = remember(unlockTrigger) {
        SupabaseEndpointConfig(
            projectUrl = prefs.getString(KEY_SUPABASE_URL, "").orEmpty(),
            anonKey = prefs.getString(KEY_SUPABASE_KEY, "").orEmpty(),
            accessToken = prefs.getString(KEY_SUPABASE_TOKEN, "").orEmpty()
        )
    }

    var snapshot by remember(unlockTrigger) {
        mutableStateOf(
            prefs.getString(KEY_SNAPSHOT_JSON, null)?.let { WatchSyncedSnapshot.fromJson(it) }
        )
    }
    var breakStartMillis by remember(unlockTrigger) {
        mutableLongStateOf(prefs.getLong(KEY_BREAK_START, snapshot?.breakStartMillis ?: 0L))
    }

    val pagerState = rememberPagerState(pageCount = { 2 })
    var showManualSpicker by remember { mutableStateOf(false) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    fun pushWatchStateToCloud(newBreakStart: Long, snap: WatchSyncedSnapshot?) {
        if (!supabaseConfig.isConfigured) return
        val completedIds = snap?.homework?.filter { it.isCompleted }?.map { it.id }.orEmpty()
        val reopenedIds = snap?.homework?.filter { !it.isCompleted }?.map { it.id }.orEmpty()
        val stateUpdate = WatchStateUpdate(
            breakStartMillis = newBreakStart,
            breakDurationMinutes = snap?.breakDurationMinutes ?: 20,
            completedHomeworkIds = completedIds,
            reopenedHomeworkIds = reopenedIds,
            updatedAtMillis = System.currentTimeMillis()
        )
        coroutineScope.launch {
            val body = JSONObject().apply {
                put("record_id", "watch_state_${deviceCode}")
                put("entity_type", SkoolzzContracts.ENTITY_WATCH_STATE)
                put("summary", if (newBreakStart > 0L) "Pause aktiv (Uhr)" else "Uhr-Status aktualisiert")
                put("payload", stateUpdate.toJson())
                put("updated_at_millis", stateUpdate.updatedAtMillis)
                put("device_owner", deviceCode)
            }.toString()
            syncClient.pushRecord(
                config = supabaseConfig,
                table = "skoolzz_sync_records",
                jsonBody = body,
                payloadBytes = body.length.toLong(),
                isWifiConnected = true
            )
        }
    }

    LaunchedEffect(supabaseConfig, isPaired) {
        if (!isPaired || !supabaseConfig.isConfigured) return@LaunchedEffect
        while (true) {
            val deviceStatuses = syncClient.pullDeviceStatuses(supabaseConfig)
            if (deviceStatuses.any { it.isRevoked && it.deviceCode.equals(deviceCode, ignoreCase = true) }) {
                prefs.edit().putBoolean(KEY_IS_PAIRED, false).apply()
                isPaired = false
                break
            }
            val records = syncClient.pullRecords(supabaseConfig, "skoolzz_sync_records", limit = 20)
            val newestSnap = records
                .filter { it.entityType == SkoolzzContracts.ENTITY_WATCH_SNAPSHOT && it.payload.isNotBlank() }
                .maxByOrNull { it.updatedAtMillis }
            if (newestSnap != null) {
                val parsed = WatchSyncedSnapshot.fromJson(newestSnap.payload)
                if (parsed != null && parsed.updatedAtMillis > (snapshot?.updatedAtMillis ?: 0L)) {
                    snapshot = parsed
                    breakStartMillis = parsed.breakStartMillis
                    prefs.edit()
                        .putString(KEY_SNAPSHOT_JSON, parsed.toJson())
                        .putLong(KEY_BREAK_START, parsed.breakStartMillis)
                        .apply()
                }
            }
            delay(30_000L)
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            val now = System.currentTimeMillis()
            nowMillis = now
            val currentPeriods = snapshot?.periods.orEmpty()
            if (currentPeriods.isNotEmpty() && breakStartMillis == 0L) {
                val cal = Calendar.getInstance().apply { timeInMillis = now }
                val nowMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
                val activePeriod = currentPeriods.firstOrNull { p ->
                    val s = p.startHour * 60 + p.startMinute
                    val e = p.endHour * 60 + p.endMinute
                    nowMin in s..e
                }
                if (activePeriod != null) {
                    val minsLeft = (activePeriod.endHour * 60 + activePeriod.endMinute) - nowMin
                    val lastAlertMin = prefs.getInt(KEY_LAST_ALERT_MINUTE, -1)
                    if ((minsLeft == 10 || minsLeft == 5) && lastAlertMin != nowMin) {
                        prefs.edit().putInt(KEY_LAST_ALERT_MINUTE, nowMin).apply()
                        triggerWatchVibration(context, short = minsLeft == 10)
                    }
                }
            }
            delay(1000L)
        }
    }

    val tasks = snapshot?.homework.orEmpty()
    val cheatSheets = snapshot?.cheatSheets.orEmpty()

    AppScaffold(
        timeText = { TimeText() },
        modifier = Modifier.background(
            Brush.linearGradient(
                listOf(
                    SkoolzzPalette.LightBackground,
                    SkoolzzPalette.LightBackgroundWarm,
                    SkoolzzPalette.LightBackgroundMint
                )
            )
        )
    ) {
        if (showManualSpicker) {
            BackHandler { showManualSpicker = false }
            ScreenScaffold {
                TransformingLazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp)
                ) {
                    item {
                        Text(
                            "Uhr-Spicker",
                            color = SkoolzzPalette.TealFriendly,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (cheatSheets.isEmpty()) {
                        item {
                            Card(
                                onClick = {},
                                colors = CardDefaults.cardColors(containerColor = SkoolzzPalette.LightSurface)
                            ) {
                                Text(
                                    "Noch keine Spicker gesendet (0).",
                                    color = SkoolzzPalette.LightTextPrimary
                                )
                            }
                        }
                    } else {
                        items(cheatSheets.size) { idx ->
                            val sheet = cheatSheets[idx]
                            Card(
                                onClick = {},
                                colors = CardDefaults.cardColors(containerColor = SkoolzzPalette.LightSurface)
                            ) {
                                Column {
                                    Text("${sheet.title} (${sheet.ceCode})", fontWeight = FontWeight.Bold, color = SkoolzzPalette.LightTextPrimary)
                                    Text(sheet.concisePoints, color = SkoolzzPalette.LightTextSecondary)
                                }
                            }
                        }
                    }
                    item {
                        Button(
                            onClick = { showManualSpicker = false },
                            colors = ButtonDefaults.buttonColors(containerColor = SkoolzzPalette.TealFriendly, contentColor = Color.White),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Zurück")
                        }
                    }
                }
            }
        } else {
            HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                if (page == 0) {
                    val breakDur = snapshot?.breakDurationMinutes ?: 20
                    val breakEnd = breakStartMillis + breakDur * 60_000L
                    val breakActive = breakStartMillis > 0L && nowMillis < breakEnd
                    val remSec = ((breakEnd - nowMillis) / 1000L).coerceAtLeast(0L)

                    ScreenScaffold {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp, vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            if (breakActive) {
                                Text(
                                    text = String.format(Locale.GERMAN, "PAUSE %02d:%02d", remSec / 60, remSec % 60),
                                    color = SkoolzzPalette.PinkFriendly,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(6.dp))
                                Button(
                                    onClick = {
                                        breakStartMillis = 0L
                                        prefs.edit().putLong(KEY_BREAK_START, 0L).apply()
                                        pushWatchStateToCloud(0L, snapshot)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = SkoolzzPalette.TealFriendly, contentColor = Color.White)
                                ) {
                                    Text("Unterricht jetzt")
                                }
                            } else {
                                if (snapshot == null || snapshot?.currentSubject.isNullOrBlank()) {
                                    Text(
                                        "Verbunden ($pairedHost)",
                                        color = SkoolzzPalette.SuccessMint,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        "0 Stunden geladen",
                                        color = SkoolzzPalette.LightTextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        "Plan folgt nach Eingabe",
                                        color = SkoolzzPalette.LightTextSecondary,
                                        fontSize = 11.sp,
                                        textAlign = TextAlign.Center
                                    )
                                } else {
                                    val s = snapshot!!
                                    Text("${s.currentRoom} • ${s.currentTimeRange}", color = SkoolzzPalette.TealFriendly, textAlign = TextAlign.Center)
                                    Text(s.currentSubject, color = SkoolzzPalette.LightTextPrimary, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                                    if (s.nextSubject.isNotBlank()) {
                                        Text("Danach: ${s.nextSubject}", color = SkoolzzPalette.LightTextSecondary, textAlign = TextAlign.Center)
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Button(
                                    onClick = {
                                        val start = System.currentTimeMillis()
                                        breakStartMillis = start
                                        prefs.edit().putLong(KEY_BREAK_START, start).apply()
                                        triggerWatchVibration(context, short = false)
                                        pushWatchStateToCloud(start, snapshot)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = SkoolzzPalette.TealFriendly, contentColor = Color.White),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Pause jetzt")
                                }
                                Spacer(Modifier.height(4.dp))
                                OutlinedButton(
                                    onClick = { showManualSpicker = true },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Uhr-Spicker", color = SkoolzzPalette.VioletFriendly)
                                }
                            }
                        }
                    }
                } else {
                    ScreenScaffold {
                        TransformingLazyColumn(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp)
                        ) {
                            item {
                                Text(
                                    "Hausaufgaben (${tasks.count { !it.isCompleted }})",
                                    color = SkoolzzPalette.TealFriendly,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (tasks.isEmpty()) {
                                item {
                                    Card(
                                        onClick = {},
                                        colors = CardDefaults.cardColors(containerColor = SkoolzzPalette.LightSurface)
                                    ) {
                                        Text("0 Aufgaben synchronisiert.", color = SkoolzzPalette.LightTextPrimary)
                                    }
                                }
                            } else {
                                items(tasks.size) { idx ->
                                    val item = tasks[idx]
                                    Card(
                                        onClick = {
                                            val updatedList = tasks.mapIndexed { i, hw ->
                                                if (i == idx) hw.copy(isCompleted = !hw.isCompleted) else hw
                                            }
                                            val nextSnap = snapshot?.copy(
                                                homework = updatedList,
                                                openHomeworkCount = updatedList.count { !it.isCompleted }
                                            )
                                            if (nextSnap != null) {
                                                snapshot = nextSnap
                                                prefs.edit().putString(KEY_SNAPSHOT_JSON, nextSnap.toJson()).apply()
                                                triggerWatchVibration(context, short = true)
                                                pushWatchStateToCloud(breakStartMillis, nextSnap)
                                            }
                                        },
                                        colors = CardDefaults.cardColors(containerColor = SkoolzzPalette.LightSurface)
                                    ) {
                                        Column {
                                            Text(
                                                text = if (item.isCompleted) "✓ ${item.title}" else item.title,
                                                fontWeight = FontWeight.Bold,
                                                color = SkoolzzPalette.LightTextPrimary
                                            )
                                            Text(
                                                text = if (item.isCompleted) "Erledigt" else item.dueLabel,
                                                color = when {
                                                    item.isCompleted -> SkoolzzPalette.LightTextSecondary
                                                    item.isOverdue -> SkoolzzPalette.OverdueRed
                                                    else -> SkoolzzPalette.TealFriendly
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                            item {
                                OutlinedButton(
                                    onClick = {
                                        prefs.edit().putBoolean(KEY_IS_PAIRED, false).apply()
                                        isPaired = false
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Verbindung trennen", fontSize = 11.sp, color = SkoolzzPalette.OverdueRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Zeigt vor erfolgreicher Verbindung ausschließlich den QR-Code (plus optionales Code-Pad zur Offline-Bestätigung).
 */
@Composable
private fun WatchQrOnlyLockScreen(
    deviceCode: String,
    onVerifyAckCode: (String) -> Boolean
) {
    val qrPayload = remember(deviceCode) {
        SkoolzzContracts.buildDevicePairQrPayload("WATCH_WEAROS", deviceCode)
    }
    val matrix = remember(qrPayload) { QrMatrixHelper.encodeQrVersion3(qrPayload) }
    var showCodePad by remember { mutableStateOf(false) }
    var codeInput by remember { mutableStateOf("") }
    var codeError by remember { mutableStateOf(false) }

    AppScaffold(
        timeText = { TimeText() },
        modifier = Modifier.background(
            Brush.linearGradient(
                listOf(
                    SkoolzzPalette.LightBackground,
                    SkoolzzPalette.LightBackgroundWarm,
                    SkoolzzPalette.LightBackgroundMint
                )
            )
        )
    ) {
        ScreenScaffold {
            if (showCodePad) {
                BackHandler { showCodePad = false }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = codeInput.ifBlank { "Code aus Haupt-App" },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (codeError) SkoolzzPalette.OverdueRed else SkoolzzPalette.LightTextPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    val rows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("←", "0", "OK"))
                    rows.forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            row.forEach { key ->
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .padding(1.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (key == "OK") SkoolzzPalette.TealFriendly else SkoolzzPalette.LightSurface)
                                        .border(
                                            BorderStroke(1.dp, SkoolzzPalette.TealFriendly.copy(alpha = 0.35f)),
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable {
                                            codeError = false
                                            when (key) {
                                                "←" -> if (codeInput.isNotEmpty()) codeInput = codeInput.dropLast(1)
                                                "OK" -> {
                                                    if (!onVerifyAckCode(codeInput)) {
                                                        codeError = true
                                                        codeInput = ""
                                                    }
                                                }
                                                else -> if (codeInput.length < 6) codeInput += key
                                            }
                                        }
                                ) {
                                    Text(
                                        text = key,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (key == "OK") Color.White else SkoolzzPalette.LightTextPrimary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(SkoolzzPalette.LightSurfaceSoft)
                            .clickable { showCodePad = false }
                    ) {
                        Text("Zurück zum QR", fontSize = 10.sp, color = SkoolzzPalette.LightTextPrimary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "\$koolZZ Uhr • Scannen",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = SkoolzzPalette.TealFriendly
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .border(
                                BorderStroke(1.5.dp, SkoolzzPalette.TealFriendly.copy(alpha = 0.55f)),
                                RoundedCornerShape(12.dp)
                            )
                            .padding(7.dp)
                    ) {
                        Canvas(modifier = Modifier.size(92.dp)) {
                            val dim = matrix.size
                            val cell = size.width / dim
                            for (r in 0 until dim) {
                                for (c in 0 until dim) {
                                    if (matrix[r][c]) {
                                        drawRect(
                                            color = Color(0xFF0F2933),
                                            topLeft = Offset(c * cell, r * cell),
                                            size = Size(cell, cell)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "$deviceCode • Code eingeben",
                        fontSize = 10.sp,
                        color = SkoolzzPalette.LightTextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(3.dp))
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(SkoolzzPalette.TealFriendly)
                            .clickable { showCodePad = true }
                    ) {
                        Text(
                            text = "Code eingeben",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun triggerWatchVibration(context: Context, short: Boolean) {
    val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        context.getSystemService(android.os.VibratorManager::class.java)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    } ?: return
    val ms = if (short) 150L else 320L
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vibrator.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
    } else {
        @Suppress("DEPRECATION")
        vibrator.vibrate(ms)
    }
}
