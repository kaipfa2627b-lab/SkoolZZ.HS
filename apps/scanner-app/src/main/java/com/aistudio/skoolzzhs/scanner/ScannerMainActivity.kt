package com.aistudio.skoolzzhs.scanner

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Base64
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.aistudio.skoolzzhs.shared.data.DocumentPerspectiveHelper
import com.aistudio.skoolzzhs.shared.data.QrMatrixHelper
import com.aistudio.skoolzzhs.shared.data.SkoolzzContracts
import com.aistudio.skoolzzhs.shared.design.SkoolzzPalette
import com.aistudio.skoolzzhs.shared.security.SkoolzzVaultCrypto
import com.aistudio.skoolzzhs.shared.sync.SupabaseEndpointConfig
import com.aistudio.skoolzzhs.shared.sync.SupabaseSyncClient
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

private const val SCANNER_PREFS = "skoolzz_scanner_prefs"
private const val KEY_IS_PAIRED = "is_paired"
private const val KEY_DEVICE_CODE = "scanner_device_code"
private const val KEY_PAIRED_HOST = "paired_host"
private const val KEY_SUPABASE_URL = "sb_url"
private const val KEY_SUPABASE_KEY = "sb_key"
private const val KEY_SUPABASE_TOKEN = "sb_token"

class ScannerMainActivity : ComponentActivity() {

    private var unlockTrigger by mutableStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleUnlockIntent(intent)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = SkoolzzPalette.PrimaryCobalt,
                    onPrimary = Color.White,
                    primaryContainer = SkoolzzPalette.PrimaryContainerBlue,
                    secondary = SkoolzzPalette.TealFriendly,
                    onSecondary = Color.White,
                    secondaryContainer = SkoolzzPalette.TealContainer,
                    onSecondaryContainer = SkoolzzPalette.TealContainerText,
                    tertiary = SkoolzzPalette.AmberTertiary,
                    onTertiary = Color.White,
                    background = SkoolzzPalette.LightBackground,
                    onBackground = SkoolzzPalette.LightTextPrimary,
                    surface = SkoolzzPalette.LightSurface,
                    onSurface = SkoolzzPalette.LightTextPrimary,
                    surfaceVariant = SkoolzzPalette.LightSurfaceSoft,
                    onSurfaceVariant = SkoolzzPalette.LightTextSecondary,
                    outline = SkoolzzPalette.LightOutline,
                    outlineVariant = SkoolzzPalette.LightOutlineVariant
                )
            ) {
                ScannerAppRoot(unlockTrigger = unlockTrigger)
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
        if (data.scheme == SkoolzzContracts.SCANNER_UNLOCK_SCHEME && data.host == SkoolzzContracts.PAIRING_HOST_UNLOCK) {
            val prefs = getSharedPreferences(SCANNER_PREFS, Context.MODE_PRIVATE)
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
fun ScannerAppRoot(unlockTrigger: Int = 0) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(SCANNER_PREFS, Context.MODE_PRIVATE) }

    val deviceCode = remember {
        prefs.getString(KEY_DEVICE_CODE, null) ?: run {
            val generated = "SKZ-S-${(1000..9999).random()}"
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

    // Strikte QR-Sperre: Bis die Scanner-App mit der Haupt-App verbunden ist, wird nur der QR-Code gezeigt!
    if (!isPaired) {
        ScannerQrOnlyLockScreen(
            deviceCode = deviceCode,
            onVerifyAckCode = { entered ->
                if (entered.trim() == SkoolzzContracts.computePairingAckCode(deviceCode)) {
                    prefs.edit()
                        .putBoolean(KEY_IS_PAIRED, true)
                        .putString(KEY_PAIRED_HOST, "Haupt-App")
                        .apply()
                    pairedHost = "Haupt-App"
                    isPaired = true
                    true
                } else {
                    false
                }
            }
        )
        return
    }

    val supabaseConfig = remember(unlockTrigger) {
        SupabaseEndpointConfig(
            projectUrl = prefs.getString(KEY_SUPABASE_URL, "").orEmpty(),
            anonKey = prefs.getString(KEY_SUPABASE_KEY, "").orEmpty(),
            accessToken = prefs.getString(KEY_SUPABASE_TOKEN, "").orEmpty()
        )
    }

    LaunchedEffect(supabaseConfig, isPaired) {
        if (isPaired && supabaseConfig.isConfigured && supabaseConfig.accessToken.isNotBlank()) {
            val statuses = SupabaseSyncClient().pullDeviceStatuses(supabaseConfig)
            if (statuses.any { it.isRevoked && it.deviceCode.equals(deviceCode, ignoreCase = true) }) {
                prefs.edit().putBoolean(KEY_IS_PAIRED, false).apply()
                isPaired = false
            }
        }
    }

    StandaloneScannerScreen(
        pairedHost = pairedHost,
        deviceCode = deviceCode,
        supabaseConfig = supabaseConfig,
        onDisconnect = {
            prefs.edit().putBoolean(KEY_IS_PAIRED, false).apply()
            isPaired = false
        }
    )
}

@Composable
private fun ScannerQrOnlyLockScreen(
    deviceCode: String,
    onVerifyAckCode: (String) -> Boolean
) {
    val qrPayload = remember(deviceCode) {
        SkoolzzContracts.buildDevicePairQrPayload("SCANNER", deviceCode)
    }
    val matrix = remember(qrPayload) { QrMatrixHelper.encodeQrVersion3(qrPayload) }
    var ackInput by remember { mutableStateOf("") }
    var ackError by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(
                        SkoolzzPalette.LightBackground,
                        SkoolzzPalette.LightBackgroundWarm,
                        SkoolzzPalette.LightBackgroundMint
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = SkoolzzPalette.LightSurface,
            border = BorderStroke(1.4.dp, SkoolzzPalette.TealFriendly.copy(alpha = 0.45f)),
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = SkoolzzPalette.TealFriendly.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "NUR PER HAUPT-APP VERBINDBAR",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = SkoolzzPalette.TealFriendly,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Text(
                    text = "\$koolZZ Scanner verbinden",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = SkoolzzPalette.LightTextPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Scanne diesen QR-Code mit der Tablet- oder Smartphone-Haupt-App. Vor der Verbindung bleibt die Scanner-App gesperrt. Registrierung & Anmeldung sind nur in der Haupt-App möglich.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SkoolzzPalette.LightTextSecondary,
                    textAlign = TextAlign.Center
                )

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    border = BorderStroke(2.dp, SkoolzzPalette.TealFriendly.copy(alpha = 0.55f))
                ) {
                    Box(modifier = Modifier.padding(14.dp)) {
                        Canvas(modifier = Modifier.size(188.dp)) {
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
                }

                Text(
                    text = "Geräte-ID: $deviceCode",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = SkoolzzPalette.VioletFriendly
                )

                OutlinedTextField(
                    value = ackInput,
                    onValueChange = {
                        ackInput = it.filter(Char::isDigit).take(6)
                        ackError = null
                    },
                    label = { Text("6-stelliger Kopplungscode aus Haupt-App") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (ackError != null) {
                    Text(ackError!!, color = SkoolzzPalette.OverdueRed, style = MaterialTheme.typography.labelSmall)
                }
                Button(
                    enabled = ackInput.length == 6,
                    onClick = {
                        if (!onVerifyAckCode(ackInput)) {
                            ackError = "Code stimmt nicht mit der Haupt-App überein."
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SkoolzzPalette.TealFriendly, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Mit Haupt-App verbinden")
                }
            }
        }
    }
}

private data class StandaloneScanPage(
    val id: Long,
    val originalBitmap: Bitmap,
    val bitmap: Bitmap,
    val qualityWarning: String?,
    val signatureHash: Int,
    val isStraightened: Boolean = false
)

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun StandaloneScannerScreen(
    pairedHost: String,
    deviceCode: String,
    supabaseConfig: SupabaseEndpointConfig,
    onDisconnect: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val syncClient = remember { SupabaseSyncClient() }
    val lifecycleOwner = LocalLifecycleOwner.current
    val pages = remember { mutableStateListOf<StandaloneScanPage>() }
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    var ocrText by remember { mutableStateOf("") }
    var detectedQrLink by remember { mutableStateOf("") }
    var docTitle by remember { mutableStateOf("") }
    var selectedCe by remember { mutableStateOf("") }
    var statusText by remember { mutableStateOf("Verbunden mit $pairedHost • Bereit für freundliches Scannen.") }
    var zoomBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var retakeIndex by remember { mutableStateOf<Int?>(null) }
    var showDuplicateAlert by remember { mutableStateOf(false) }

    val imageCapture = remember { ImageCapture.Builder().build() }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasCameraPermission = granted
    }

    fun addOrReplaceBitmap(bmp: Bitmap) {
        val warning = evaluateScanQuality(bmp)
        val sig = bmp.width * 31 + bmp.height + bmp.getPixel(bmp.width / 2, bmp.height / 2)
        val item = StandaloneScanPage(System.nanoTime(), bmp, bmp, warning, sig, isStraightened = false)
        val replaceIdx = retakeIndex
        if (replaceIdx != null && replaceIdx in pages.indices) {
            pages[replaceIdx] = item
            retakeIndex = null
            statusText = "Seite ${replaceIdx + 1} neu aufgenommen."
        } else {
            pages.add(item)
        }
        runMlKitOcrAndQr(
            bmp,
            onOcr = { text -> ocrText = if (ocrText.isBlank()) text else "$ocrText\n\n$text" },
            onQr = { link -> detectedQrLink = link }
        )
    }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }?.let { bmp ->
                addOrReplaceBitmap(bmp)
            }
        }
    }

    fun performSaveAndNotify() {
        val finalTitle = docTitle.ifBlank { "Schulscan (${pages.size.coerceAtLeast(1)} S.)" }
        val finalCe = selectedCe.trim().ifBlank { "Ohne CE" }
        val scanDir = File(context.filesDir, "encrypted_scans").apply { mkdirs() }
        val firstBytes = pages.firstOrNull()?.let { first ->
            val baos = ByteArrayOutputStream()
            first.bitmap.compress(Bitmap.CompressFormat.JPEG, 90, baos)
            val raw = baos.toByteArray()
            val encrypted = SkoolzzVaultCrypto.encryptBytes(raw)
            File(scanDir, "scan_${System.currentTimeMillis()}.enc").writeBytes(encrypted)
            raw
        }
        val handoffUri = firstBytes?.let { createEncryptedHandoffUri(context, it) }
        sendOpenInMainNotification(context, finalTitle, finalCe, ocrText, handoffUri)
        if (supabaseConfig.isConfigured) {
            coroutineScope.launch {
                val jsonBody = JSONObject().apply {
                    put("record_id", "scan_${System.currentTimeMillis()}")
                    put("entity_type", SkoolzzContracts.ENTITY_SCAN)
                    put("summary", "$finalTitle ($finalCe)")
                    put("payload", ocrText.take(2000))
                    put("updated_at_millis", System.currentTimeMillis())
                    put("device_owner", deviceCode)
                }.toString()
                syncClient.pushRecord(
                    config = supabaseConfig,
                    table = "skoolzz_sync_records",
                    jsonBody = jsonBody,
                    payloadBytes = jsonBody.length.toLong(),
                    isWifiConnected = true
                )
            }
        }
        statusText = if (supabaseConfig.isConfigured) {
            "Verschlüsselt gespeichert, über Supabase synchronisiert & an Haupt-App gesendet."
        } else {
            "Verschlüsselt gespeichert & an Haupt-App gesendet. Scanner bleibt geöffnet."
        }
    }

    if (zoomBitmap != null) {
        AlertDialog(
            onDismissRequest = { zoomBitmap = null },
            title = { Text("Scan-Vollbildvorschau") },
            text = {
                Image(
                    bitmap = zoomBitmap!!.asImageBitmap(),
                    contentDescription = "Scan-Vorschau",
                    modifier = Modifier.fillMaxWidth().height(340.dp).clip(RoundedCornerShape(10.dp)),
                    contentScale = ContentScale.Fit
                )
            },
            confirmButton = { TextButton(onClick = { zoomBitmap = null }) { Text("Schließen") } }
        )
    }

    if (showDuplicateAlert) {
        AlertDialog(
            onDismissRequest = { showDuplicateAlert = false },
            title = { Text("Doppelte Seite erkannt") },
            text = { Text("Mindestens zwei gescannte Seiten wirken identisch. Dennoch speichern?") },
            confirmButton = {
                Button(onClick = {
                    showDuplicateAlert = false
                    performSaveAndNotify()
                }) { Text("Trotzdem speichern") }
            },
            dismissButton = { TextButton(onClick = { showDuplicateAlert = false }) { Text("Prüfen") } }
        )
    }

    val ocrHeadings = remember(ocrText) {
        ocrText.lines().map { it.trim() }.filter { it.length in 5..52 }.distinct().take(6)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(
                        SkoolzzPalette.LightBackground,
                        SkoolzzPalette.LightBackgroundWarm,
                        SkoolzzPalette.LightBackgroundMint
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "\$koolZZ HS Scanner",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = SkoolzzPalette.TealFriendly
                    )
                    Text(
                        if (retakeIndex != null) "Modus: Seite ${(retakeIndex ?: 0) + 1} neu aufnehmen" else statusText,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (retakeIndex != null) SkoolzzPalette.PinkFriendly else SkoolzzPalette.LightTextSecondary
                    )
                }
                TextButton(onClick = onDisconnect) {
                    Text("Trennen", color = SkoolzzPalette.OverdueRed)
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = SkoolzzPalette.LightSurface,
                border = BorderStroke(1.2.dp, SkoolzzPalette.TealFriendly.copy(alpha = 0.45f)),
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth().height(230.dp)
            ) {
                if (hasCameraPermission) {
                    AndroidView(
                        factory = { ctx ->
                            val previewView = PreviewView(ctx)
                            val providerFuture = ProcessCameraProvider.getInstance(ctx)
                            providerFuture.addListener({
                                val provider = providerFuture.get()
                                val preview = Preview.Builder().build().also {
                                    it.surfaceProvider = previewView.surfaceProvider
                                }
                                runCatching {
                                    provider.unbindAll()
                                    provider.bindToLifecycle(
                                        lifecycleOwner,
                                        CameraSelector.DEFAULT_BACK_CAMERA,
                                        preview,
                                        imageCapture
                                    )
                                }
                            }, ContextCompat.getMainExecutor(ctx))
                            previewView
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Button(onClick = { permLauncher.launch(Manifest.permission.CAMERA) }) {
                            Text("Kamera für Live-Scan freigeben")
                        }
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    enabled = hasCameraPermission,
                    onClick = {
                        imageCapture.takePicture(
                            ContextCompat.getMainExecutor(context),
                            object : ImageCapture.OnImageCapturedCallback() {
                                override fun onCaptureSuccess(image: ImageProxy) {
                                    val bmp = image.toBitmap()
                                    image.close()
                                    addOrReplaceBitmap(bmp)
                                }

                                override fun onError(exception: ImageCaptureException) {
                                    statusText = "Aufnahme fehlgeschlagen: ${exception.message}"
                                }
                            }
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) { Text(if (retakeIndex != null) "Seite ersetzen" else "Seite aufnehmen") }
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Foto-Picker") }
            }
        }

        if (pages.isNotEmpty()) {
            item {
                Text("Gescannte Seiten (${pages.size}) • Doppeltipp = Vorschau", style = MaterialTheme.typography.labelMedium, color = SkoolzzPalette.TealFriendly)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(pages, key = { _, p -> p.id }) { idx, page ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, if (page.qualityWarning != null) SkoolzzPalette.PinkFriendly else SkoolzzPalette.TealFriendly.copy(alpha = 0.55f)),
                            color = SkoolzzPalette.LightSurface
                        ) {
                            Column(modifier = Modifier.padding(8.dp).width(142.dp)) {
                                Image(
                                    bitmap = page.bitmap.asImageBitmap(),
                                    contentDescription = "Seite ${idx + 1}",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(84.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .combinedClickable(
                                            onClick = {},
                                            onDoubleClick = { zoomBitmap = page.bitmap }
                                        ),
                                    contentScale = ContentScale.Crop
                                )
                                Text("Seite ${idx + 1}", style = MaterialTheme.typography.labelSmall, color = SkoolzzPalette.LightTextPrimary)
                                page.qualityWarning?.let {
                                    Text(it, style = MaterialTheme.typography.labelSmall, color = SkoolzzPalette.PinkFriendly)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(enabled = idx > 0, onClick = {
                                        val m = pages.removeAt(idx)
                                        pages.add(idx - 1, m)
                                    }, modifier = Modifier.weight(1f)) { Text("<") }
                                    OutlinedButton(enabled = idx < pages.size - 1, onClick = {
                                        val m = pages.removeAt(idx)
                                        pages.add(idx + 1, m)
                                    }, modifier = Modifier.weight(1f)) { Text(">") }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(onClick = { retakeIndex = idx }, modifier = Modifier.weight(1f)) { Text("Neu") }
                                    OutlinedButton(onClick = { pages.removeAt(idx) }, modifier = Modifier.weight(1f)) { Text("×") }
                                }
                                OutlinedButton(
                                    onClick = {
                                        if (page.isStraightened) {
                                            pages[idx] = page.copy(
                                                bitmap = page.originalBitmap,
                                                isStraightened = false
                                            )
                                            statusText = "Seite ${idx + 1}: Original wiederhergestellt."
                                        } else {
                                            coroutineScope.launch {
                                                val warped = withContext(Dispatchers.Default) {
                                                    DocumentPerspectiveHelper.straightenDocumentBitmap(page.originalBitmap)
                                                }
                                                if (idx in pages.indices) {
                                                    pages[idx] = page.copy(
                                                        bitmap = warped.straightenedBitmap,
                                                        isStraightened = warped.quad.wasAdjusted
                                                    )
                                                    statusText = if (warped.quad.wasAdjusted) {
                                                        "Seite ${idx + 1} entzerrt (Konfidenz ${warped.quad.confidencePercent}%)."
                                                    } else {
                                                        "Seite ${idx + 1} bereits optimal ausgerichtet."
                                                    }
                                                }
                                            }
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(if (page.isStraightened) "Original" else "Entzerren")
                                }
                            }
                        }
                    }
                }
            }
        }

        if (detectedQrLink.isNotBlank()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SkoolzzPalette.VioletFriendly.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, SkoolzzPalette.VioletFriendly)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("QR (nicht im Dok. gespeichert): $detectedQrLink", modifier = Modifier.weight(1f), color = SkoolzzPalette.LightTextPrimary)
                        OutlinedButton(onClick = {
                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(detectedQrLink))) }
                        }) { Text("Öffnen") }
                    }
                }
            }
        }

        if (ocrHeadings.isNotEmpty()) {
            item {
                Text("Erkanntes Inhaltsverzeichnis (Tippen fügt Überschrift als Titel ein):", style = MaterialTheme.typography.labelSmall, color = SkoolzzPalette.VioletFriendly)
                Spacer(Modifier.height(4.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ocrHeadings.forEach { h ->
                        FilterChip(
                            selected = docTitle == h,
                            onClick = { docTitle = h },
                            label = { Text(h.take(28)) }
                        )
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SkoolzzPalette.LightSurface,
                border = BorderStroke(1.dp, SkoolzzPalette.TealFriendly.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    OutlinedTextField(
                        value = docTitle,
                        onValueChange = { docTitle = it },
                        label = { Text("Dokumentname") },
                        placeholder = { Text("z. B. Arbeitsblatt") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = selectedCe,
                        onValueChange = { selectedCe = it },
                        label = { Text("CE / Mappe (optional)") },
                        placeholder = { Text("z. B. eigene Mappe oder leer lassen") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = ocrText,
                        onValueChange = { ocrText = it },
                        label = { Text("ML Kit OCR-Text (lokal)") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                val hasDupes = pages.map { it.signatureHash }.distinct().size < pages.size
                                if (hasDupes) {
                                    showDuplicateAlert = true
                                } else {
                                    performSaveAndNotify()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SkoolzzPalette.TealFriendly, contentColor = Color.White),
                            modifier = Modifier.weight(1f)
                        ) { Text("Speichern & an App senden") }

                        OutlinedButton(
                            enabled = pages.isNotEmpty() || ocrText.isNotBlank(),
                            onClick = {
                                val file = exportMultiPageScanPdf(context, docTitle, ocrText, pages.map { it.bitmap })
                                if (file != null) {
                                    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                                    val send = Intent(Intent.ACTION_SEND).apply {
                                        type = "application/pdf"
                                        putExtra(Intent.EXTRA_STREAM, uri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(Intent.createChooser(send, "Mehrseitiges Scan-PDF teilen"))
                                }
                            }
                        ) { Text("PDF") }
                    }
                }
            }
        }
    }
}

private fun createEncryptedHandoffUri(context: Context, rawJpegBytes: ByteArray): Uri? {
    return runCatching {
        val dir = File(context.filesDir, "handoff").apply { mkdirs() }
        val file = File(dir, "handoff_${System.currentTimeMillis()}.enc")
        val b64 = Base64.encodeToString(rawJpegBytes, Base64.NO_WRAP)
        val encryptedPayload = SkoolzzVaultCrypto.encryptWithPassphrase(b64, SkoolzzContracts.SCANNER_HANDOFF_PASSPHRASE)
        file.writeText(encryptedPayload, Charsets.UTF_8)
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }.getOrNull()
}

private fun exportMultiPageScanPdf(context: Context, title: String, text: String, bitmaps: List<Bitmap>): File? {
    return runCatching {
        val dir = File(context.filesDir, "exports").apply { mkdirs() }
        val file = File(dir, "scanner_export_${System.currentTimeMillis()}.pdf")
        val doc = PdfDocument()
        val safeTitle = title.ifBlank { "Schulscan" }
        val p1 = doc.startPage(PdfDocument.PageInfo.Builder(595, 842, 1).create())
        val c1 = p1.canvas
        val titlePaint = Paint().apply { textSize = 16f; isFakeBoldText = true; isAntiAlias = true }
        val bodyPaint = Paint().apply { textSize = 12f; isAntiAlias = true }
        c1.drawText("$safeTitle (${bitmaps.size.coerceAtLeast(1)} Seiten)", 40f, 50f, titlePaint)
        var y = 80f
        text.lines().filter { it.isNotBlank() }.take(14).forEach { line ->
            c1.drawText(line.take(78), 40f, y, bodyPaint)
            y += 18f
        }
        bitmaps.firstOrNull()?.let { bmp ->
            val scaled = Bitmap.createScaledBitmap(bmp, 480, 340, true)
            c1.drawBitmap(scaled, 40f, (y + 12f).coerceAtMost(460f), null)
        }
        doc.finishPage(p1)

        bitmaps.drop(1).forEachIndexed { idx, bmp ->
            val p = doc.startPage(PdfDocument.PageInfo.Builder(595, 842, idx + 2).create())
            p.canvas.drawText("$safeTitle • Seite ${idx + 2}", 40f, 45f, titlePaint)
            p.canvas.drawBitmap(Bitmap.createScaledBitmap(bmp, 515, 720, true), 40f, 70f, null)
            doc.finishPage(p)
        }
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        file
    }.getOrNull()
}

private fun evaluateScanQuality(bmp: Bitmap): String? {
    if (bmp.width < 240 || bmp.height < 240) return "Zu geringe Auflösung"
    var sumLuma = 0L
    var count = 0
    val stepX = (bmp.width / 16).coerceAtLeast(1)
    val stepY = (bmp.height / 16).coerceAtLeast(1)
    for (x in 0 until bmp.width step stepX) {
        for (y in 0 until bmp.height step stepY) {
            val px = bmp.getPixel(x, y)
            val luma = ((px shr 16 and 0xFF) + (px shr 8 and 0xFF) + (px and 0xFF)) / 3
            sumLuma += luma
            count++
        }
    }
    val avg = if (count > 0) sumLuma / count else 128L
    return if (avg < 35L) "Zu dunkel / Schatten prüfen" else null
}

private fun runMlKitOcrAndQr(
    bmp: Bitmap,
    onOcr: (String) -> Unit,
    onQr: (String) -> Unit
) {
    val input = InputImage.fromBitmap(bmp, 0)
    TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        .process(input)
        .addOnSuccessListener { visionText ->
            if (visionText.text.isNotBlank()) onOcr(visionText.text)
        }
    BarcodeScanning.getClient()
        .process(input)
        .addOnSuccessListener { barcodes ->
            val link = barcodes.firstOrNull { !it.rawValue.isNullOrBlank() }?.rawValue.orEmpty()
            if (link.isNotBlank()) onQr(link)
        }
}

private fun sendOpenInMainNotification(
    context: Context,
    title: String,
    ce: String,
    ocr: String,
    handoffUri: Uri?
) {
    val channelId = "skoolzz_standalone_scanner"
    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        nm.createNotificationChannel(NotificationChannel(channelId, "Scanner-Ergebnisse", NotificationManager.IMPORTANCE_LOW))
    }
    val deepUri = Uri.Builder()
        .scheme(SkoolzzContracts.DEEP_LINK_SCHEME)
        .authority(SkoolzzContracts.DEEP_LINK_HOST_OPEN)
        .appendQueryParameter("title", title)
        .appendQueryParameter("ce", ce)
        .appendQueryParameter("ocr", ocr.take(500))
        .apply {
            if (handoffUri != null) {
                appendQueryParameter("handoffUri", handoffUri.toString())
            }
        }
        .build()
    val intent = Intent(Intent.ACTION_VIEW, deepUri).apply {
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        if (handoffUri != null) {
            clipData = android.content.ClipData.newRawUri("scan_handoff", handoffUri)
        }
    }
    val pending = PendingIntent.getActivity(context, 401, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    val notif = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(android.R.drawable.ic_menu_camera)
        .setContentTitle("$title ($ce)")
        .setContentText("Verschlüsselt gespeichert • Tippen für Haupt-App")
        .addAction(0, "In \$koolZZ HS öffnen", pending)
        .setContentIntent(pending)
        .build()
    runCatching { nm.notify(401, notif) }
}
