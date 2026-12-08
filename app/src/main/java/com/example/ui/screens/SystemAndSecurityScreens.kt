package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SyncProblem
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.aistudio.skoolzzhs.shared.data.SkoolzzContracts
import com.example.data.local.AiTaskHistoryEntity
import com.example.data.local.LearningMaterialEntity
import com.example.data.local.MaterialCategory
import com.example.data.local.NotificationLogEntity
import com.example.data.local.PairedDeviceEntity
import com.example.data.local.SyncConflictEntity
import com.example.data.local.SyncQueueEntity
import com.example.data.local.WatchCheatSheetEntity
import com.example.data.preferences.AppThemeStyle
import com.example.data.preferences.UserSettingsState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.ui.draw.shadow
import com.example.ui.AppSection
import com.example.ui.SystemStatusInfo
import com.example.ui.components.NeonGlassCard
import com.example.ui.components.Skoolzz3DBadgePill
import com.example.ui.components.Skoolzz3DIconBadgeTile
import com.example.ui.components.Skoolzz3DPrimaryButton
import com.example.ui.components.Skoolzz3DSecondaryButton
import com.example.ui.components.Skoolzz3DTextField
import com.example.ui.components.Skoolzz3DUnderglowCard
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.LightOutlineVariant
import com.example.ui.theme.LocalSkoolzzColors
import com.example.ui.theme.OverdueRed
import com.example.ui.theme.PinkAccent
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.SlateBevelShadow
import com.example.ui.theme.TurquoiseGlow
import com.example.ui.theme.TurquoiseNeon
import com.example.ui.theme.VioletAccent
import com.example.ui.theme.WarningAmber
import com.example.util.QrMatrixHelper
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.delay
import java.util.concurrent.Executors
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SchoolModeScreen(
    settings: UserSettingsState,
    onOpenMenu: () -> Unit,
    onBack: () -> Unit,
    onActivateSchoolMode: () -> Unit,
    onExitSchoolModeWithPin: (String) -> Boolean,
    onExitSchoolModeWithBiometric: () -> Unit,
    onNavigateAllowed: (AppSection) -> Unit
) {
    val context = LocalContext.current
    BackHandler {
        // Im aktiven Schulmodus bleibt der Nutzer in der fokussierten Schuloberfläche
        if (!settings.isSchoolModeActive) {
            onBack()
        }
    }

    val kioskManager = remember(context) { com.example.kiosk.KioskModeManager(context) }
    val stateManager = remember(context) { com.example.kiosk.TabletStateManager(context) }
    val configManager = remember(context) { com.example.kiosk.DeviceConfigurationManager(context) }
    val ownerStatus = remember(settings.isSchoolModeActive) { kioskManager.getDeviceOwnerStatus() }
    val operatingMode = remember(settings.isSchoolModeActive) { stateManager.getOperatingMode() }
    val checklist = remember(settings.isSchoolModeActive, settings.appPinHash) {
        configManager.buildChecklist(pinConfigured = settings.appPinHash.isNotBlank())
    }
    var osRights by remember { mutableStateOf(com.example.kiosk.KioskSystemRightsHelper.readStatus(context)) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                osRights = com.example.kiosk.KioskSystemRightsHelper.readStatus(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val clipboard = LocalClipboardManager.current
    var loopBlocked by remember(settings.isSchoolModeActive) { mutableStateOf(stateManager.isRecoveryLoopBlocked()) }
    var kioskActionFeedback by remember { mutableStateOf<String?>(null) }

    var exitStep by remember { mutableIntStateOf(0) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }

    if (exitStep == 2) {
        AlertDialog(
            onDismissRequest = { exitStep = 0; pinInput = ""; pinError = null },
            title = { Text("Schulende bestätigen (Schritt 2/2)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Bitte vierstellige App-PIN eingeben, um den Schulmodus zu beenden (Fehlversuche: ${settings.failedPinAttempts}/5).")
                    Skoolzz3DTextField(
                        value = pinInput,
                        onValueChange = { pinInput = it.filter(Char::isDigit).take(4) },
                        label = "4-stellige PIN",
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (pinError != null) {
                        Text(pinError!!, color = OverdueRed, style = MaterialTheme.typography.labelSmall)
                    }
                }
            },
            confirmButton = {
                Skoolzz3DPrimaryButton(onClick = {
                    if (onExitSchoolModeWithPin(pinInput)) {
                        exitStep = 0
                        pinInput = ""
                        pinError = null
                    } else {
                        pinError = if (settings.failedPinAttempts >= 4) {
                            "PIN falsch – zu viele Fehlversuche. Bitte Super-PUK im PIN-Schutz nutzen."
                        } else {
                            "PIN ist falsch oder Wartezeit aktiv. Schulmodus bleibt aktiv."
                        }
                        pinInput = ""
                    }
                }) { Text("Schulende", color = Color.White, fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = {
                Skoolzz3DSecondaryButton(onClick = { exitStep = 0 }) { Text("Abbrechen") }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SectionTopBar(
            title = "Schulmodus & Kiosk",
            subtitle = "Betriebszustand: ${operatingMode.label} (PFA 26.27b)",
            onOpenMenu = onOpenMenu,
            onBack = onBack,
            eyebrowColor = CobaltPrimary,
            trailingAction = {
                Skoolzz3DBadgePill(
                    text = if (settings.isSchoolModeActive) "Kiosk aktiv" else operatingMode.label
                )
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Skoolzz3DUnderglowCard(
                    glowColor = if (settings.isSchoolModeActive) TurquoiseGlow else CobaltContainer
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Skoolzz3DIconBadgeTile(
                            icon = Icons.Default.Lock,
                            iconTint = if (settings.isSchoolModeActive) TurquoiseNeon else CobaltPrimary,
                            glowColor = if (settings.isSchoolModeActive) TurquoiseGlow else CobaltContainer,
                            size = 44.dp,
                            cornerRadius = 12.dp,
                            iconSize = 22.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (settings.isSchoolModeActive) "Schulmodus aktiv (Querformat & Kiosk)" else "Schulmodus bereit (${operatingMode.label})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                if (ownerStatus.isDeviceOwner) "Android Device Owner aktiv" else "Immersiver Kiosk & OS-Schutz",
                                style = MaterialTheme.typography.labelSmall,
                                color = TurquoiseNeon
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        if (ownerStatus.isDeviceOwner) {
                            "Android Device Owner aktiv: Lock Task Mode, Statusleisten-Sperre und BootReceiver sind aktiv. System-Notfallfunktionen bleiben erhalten."
                        } else {
                            "Standard-Installation: Immersive Vollbild-Oberfläche, BootReceiver und 10-Min-Inaktivitätssperre sind aktiv. Eine vollständige System-/Home-Button-Sperre erfordert Device-Owner-Provisionierung vorab."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (loopBlocked) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Schutz vor Neustartschleife ausgelöst: Automatischer Absturz-Neustart wurde pausiert, damit das Tablet bedienbar bleibt.",
                            style = MaterialTheme.typography.labelSmall,
                            color = OverdueRed
                        )
                        Spacer(Modifier.height(4.dp))
                        Skoolzz3DSecondaryButton(
                            onClick = {
                                stateManager.clearRecoveryLoopBlock()
                                loopBlocked = false
                                kioskActionFeedback = "Absturz-Neustartschutz zurückgesetzt."
                            }
                        ) {
                            Text("Neustart-Sperre aufheben", fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    if (!settings.isSchoolModeActive) {
                        Skoolzz3DPrimaryButton(
                            onClick = onActivateSchoolMode,
                            modifier = Modifier.testTag("activate_school_mode")
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Schulanfang starten", color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Skoolzz3DPrimaryButton(
                                    onClick = { exitStep = if (exitStep == 0) 1 else 2 },
                                    containerColor = PinkAccent,
                                    topHighlightColor = Color(0xFFE2509C),
                                    bottomBevelColor = Color(0xFF8C1453)
                                ) {
                                    Icon(Icons.Default.ExitToApp, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        if (exitStep == 1) "Schritt 2: PIN" else "Schulende (2 Schritte)",
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Skoolzz3DSecondaryButton(onClick = onExitSchoolModeWithBiometric) {
                                    Icon(Icons.Default.Fingerprint, contentDescription = null, tint = CobaltPrimary, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Biometrie", fontWeight = FontWeight.SemiBold)
                                }
                            }
                            Skoolzz3DSecondaryButton(
                                onClick = { exitStep = 2 },
                                borderColor = OverdueRed,
                                glowColor = OverdueRed,
                                modifier = Modifier.testTag("school_mode_emergency_exit")
                            ) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = OverdueRed, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Notausgang (direkt per PIN)", color = OverdueRed, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            item {
                Skoolzz3DUnderglowCard(glowColor = TurquoiseGlow) {
                    Text("Freigegebene Lernkategorien im Schulmodus", style = MaterialTheme.typography.labelMedium, color = TurquoiseNeon, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Skoolzz3DSecondaryButton(onClick = { onNavigateAllowed(AppSection.FACHBUCH) }) {
                            Text("Fachbuch", fontWeight = FontWeight.SemiBold)
                        }
                        Skoolzz3DSecondaryButton(onClick = { onNavigateAllowed(AppSection.CE_LERNORDNER) }) {
                            Text("CE-Ordner", fontWeight = FontWeight.SemiBold)
                        }
                        Skoolzz3DSecondaryButton(onClick = { onNavigateAllowed(AppSection.DOCS_BLOCK) }) {
                            Text("Collegeblock", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            item {
                Skoolzz3DUnderglowCard(glowColor = CobaltContainer) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Skoolzz3DIconBadgeTile(
                            icon = Icons.Default.Security,
                            iconTint = CobaltPrimary,
                            glowColor = CobaltContainer,
                            size = 38.dp,
                            cornerRadius = 11.dp,
                            iconSize = 20.dp
                        )
                        Text("Kiosk-Einrichtung & Systemstatus (§13)", style = MaterialTheme.typography.titleSmall, color = CobaltPrimary, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                    checklist.forEach { item ->
                        Text(
                            text = "${if (item.isReady) "[OK]" else "[Offen]"} ${item.title}: ${item.detail}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (item.isReady) MaterialTheme.colorScheme.onSurface else OverdueRed
                        )
                        Spacer(Modifier.height(4.dp))
                    }
                    if (!ownerStatus.isDeviceOwner) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "ADB/MDM Provisionierungsbefehl (bei Tablet-Ersteinrichtung ohne Nutzerkonten):\n${ownerStatus.provisioningCommand}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Skoolzz3DSecondaryButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(ownerStatus.provisioningCommand))
                                    kioskActionFeedback = "ADB-Befehl in Zwischenablage kopiert (siehe auch kiosk/setup_device_owner.sh)."
                                },
                                modifier = Modifier.testTag("copy_adb_owner_cmd_button")
                            ) {
                                Text("ADB-Befehl kopieren", fontWeight = FontWeight.SemiBold)
                            }
                            if (settings.isSchoolModeActive) {
                                Skoolzz3DSecondaryButton(
                                    onClick = {
                                        val act = context as? android.app.Activity
                                        val ok = act?.let { runCatching { it.startLockTask(); true }.getOrDefault(false) } ?: false
                                        kioskActionFeedback = if (ok) {
                                            "Android App-Fixierung (Screen Pinning) angefordert."
                                        } else {
                                            "App-Fixierung wird von diesem System nicht direkt unterstützt."
                                        }
                                    },
                                    modifier = Modifier.testTag("screen_pinning_fallback_button")
                                ) {
                                    Text("App auf Bildschirm fixieren", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                    if (!kioskActionFeedback.isNullOrBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(kioskActionFeedback!!, style = MaterialTheme.typography.labelSmall, color = TurquoiseNeon, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            item {
                Skoolzz3DUnderglowCard(glowColor = TurquoiseGlow) {
                    Text(
                        "Betriebssystem-Rechte & App-Wechsel-Sperre",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = CobaltPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Damit \$koolZZ HS im Schulmodus wie ein geschlossenes Tablet-Betriebssystem arbeitet und fremde Apps blockiert:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))

                    val itemsList = listOf(
                        Triple(
                            "Standard-Startbildschirm (OS-Launcher)",
                            osRights.isDefaultHomeLauncher,
                            { com.example.kiosk.KioskSystemRightsHelper.requestDefaultHomeRoleOrSettings(context) }
                        ),
                        Triple(
                            "App-Wechsel-Sperre (Bedienungshilfe)",
                            osRights.isAccessibilityGuardActive,
                            { com.example.kiosk.KioskSystemRightsHelper.openAccessibilitySettings(context) }
                        ),
                        Triple(
                            "Statusleisten-Overlay (Über Apps einblenden)",
                            osRights.canDrawOverlays,
                            { com.example.kiosk.KioskSystemRightsHelper.openOverlaySettings(context) }
                        ),
                        Triple(
                            "Systemeinstellungen schreiben",
                            osRights.canWriteSettings,
                            { com.example.kiosk.KioskSystemRightsHelper.openWriteSettings(context) }
                        )
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        itemsList.forEachIndexed { idx, (label, active, onConfigure) ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White,
                                border = BorderStroke(1.2.dp, LightOutlineVariant.copy(alpha = 0.65f)),
                                modifier = Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(12.dp), ambientColor = CobaltContainer, spotColor = SlateBevelShadow)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                        Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            if (active) "Status: Aktiv" else "Status: Offen – jetzt erlauben",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (active) LocalSkoolzzColors.current.success else OverdueRed
                                        )
                                    }
                                    Skoolzz3DSecondaryButton(
                                        onClick = onConfigure,
                                        borderColor = if (active) TurquoiseNeon.copy(alpha = 0.6f) else CobaltContainer,
                                        modifier = Modifier.testTag("os_kiosk_right_btn_$idx")
                                    ) {
                                        Text(if (active) "Prüfen" else "Einrichten", fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DeviceSyncScreen(
    devices: List<PairedDeviceEntity>,
    cheatSheets: List<WatchCheatSheetEntity>,
    syncQueue: List<SyncQueueEntity>,
    openConflicts: List<SyncConflictEntity>,
    settings: UserSettingsState,
    status: SystemStatusInfo,
    watchSnapshotJson: String,
    supabaseTestStatus: String? = null,
    onOpenMenu: () -> Unit,
    onBack: () -> Unit,
    onPairDevice: (String, String, String) -> Unit,
    onRenameDevice: (PairedDeviceEntity, String) -> Unit,
    onRevokeDevice: (PairedDeviceEntity) -> Unit,
    onAddCheatSheet: (String, String, String) -> Unit,
    onResolveConflictLocal: (SyncConflictEntity) -> Unit,
    onResolveConflictRemote: (SyncConflictEntity) -> Unit,
    onResolveConflictMerge: (SyncConflictEntity) -> Unit,
    onUpdateSupabaseConfig: (String, String) -> Unit,
    onTestSupabaseConnection: (String, String) -> Unit = { _, _ -> }
) {
    BackHandler { onBack() }

    var showPairDialog by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<PairedDeviceEntity?>(null) }
    var showAddSpickerDialog by remember { mutableStateOf(false) }
    var supabaseUrlInput by remember(settings.supabaseUrl) { mutableStateOf(settings.supabaseUrl) }
    var supabaseKeyInput by remember(settings.supabaseAnonKey) { mutableStateOf(settings.supabaseAnonKey) }

    if (showPairDialog) {
        val context = LocalContext.current
        val lifecycleOwner = LocalLifecycleOwner.current
        var pairTab by remember { mutableIntStateOf(0) } // 0 = QR von Uhr/Scanner scannen, 1 = Eigenen QR zeigen
        var hasCameraPermission by remember {
            mutableStateOf(
                ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
            )
        }
        val camPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            hasCameraPermission = granted
        }

        var scannedRawCode by remember { mutableStateOf("") }
        var detectedType by remember { mutableStateOf("WATCH_WEAROS") }
        var detectedDeviceId by remember { mutableStateOf("") }
        var confirmedAckCode by remember { mutableStateOf<String?>(null) }
        var name by remember { mutableStateOf("") }
        var pin by remember { mutableStateOf("") }
        var type by remember { mutableStateOf("WATCH_WEAROS") }

        val qrIssuedAt = remember { System.currentTimeMillis() }
        val qrToken = remember {
            val rnd = (1000..9999).random()
            "skoolzz://pair?type=PHONE_MAIN&id=SKZ-M-$rnd"
        }
        val qrMatrix = remember(qrToken) { QrMatrixHelper.encodeQrVersion3(qrToken) }
        var remainingTokenSec by remember { mutableLongStateOf(300L) }
        LaunchedEffect(qrIssuedAt) {
            while (remainingTokenSec > 0L) {
                remainingTokenSec = ((qrIssuedAt + 300_000L - System.currentTimeMillis()) / 1000L).coerceAtLeast(0L)
                delay(1000L)
            }
        }

        AlertDialog(
            onDismissRequest = { showPairDialog = false },
            title = { Text("Uhr & Scanner per QR verbinden") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TabRow(selectedTabIndex = pairTab) {
                        Tab(selected = pairTab == 0, onClick = { pairTab = 0 }, text = { Text("QR scannen") })
                        Tab(selected = pairTab == 1, onClick = { pairTab = 1 }, text = { Text("Mein QR") })
                    }

                    if (pairTab == 0) {
                        if (confirmedAckCode != null) {
                            Surface(
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        "Verbindung bereit für $detectedDeviceId!",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        "6-stelliger Bestätigungscode für Uhr / Scanner:",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Text(
                                        text = confirmedAckCode!!,
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    val scheme = if (detectedType == "SCANNER") {
                                        SkoolzzContracts.SCANNER_UNLOCK_SCHEME
                                    } else {
                                        SkoolzzContracts.WATCH_UNLOCK_SCHEME
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            val uriBuilder = Uri.Builder()
                                                .scheme(scheme)
                                                .authority(SkoolzzContracts.PAIRING_HOST_UNLOCK)
                                                .appendQueryParameter("id", detectedDeviceId)
                                                .appendQueryParameter("ack", confirmedAckCode!!)
                                                .appendQueryParameter("host", settings.displayName.ifBlank { "Haupt-App" })
                                            if (settings.supabaseUrl.startsWith("https://") && settings.supabaseAnonKey.isNotBlank()) {
                                                uriBuilder.appendQueryParameter("sbUrl", settings.supabaseUrl.trim())
                                                uriBuilder.appendQueryParameter("sbKey", settings.supabaseAnonKey.trim())
                                                if (settings.supabaseAccessToken.isNotBlank()) {
                                                    uriBuilder.appendQueryParameter("sbToken", settings.supabaseAccessToken.trim())
                                                }
                                            }
                                            if (detectedType != "SCANNER" && watchSnapshotJson.isNotBlank()) {
                                                uriBuilder.appendQueryParameter("snapshot", watchSnapshotJson)
                                            }
                                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uriBuilder.build())) }
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            if (detectedType == "SCANNER") "Scanner-App auf diesem Gerät öffnen"
                                            else "Direkt-Link an Uhr senden"
                                        )
                                    }
                                }
                            }
                        } else {
                            Text(
                                "Halte die Kamera auf den QR-Code der Uhr-App oder Scanner-App (oder tippe unten die Geräte-ID ein):",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth().height(175.dp)
                            ) {
                                if (hasCameraPermission) {
                                    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
                                    DisposableEffect(Unit) {
                                        onDispose { cameraExecutor.shutdown() }
                                    }
                                    AndroidView(
                                        factory = { ctx ->
                                            val previewView = PreviewView(ctx)
                                            val providerFuture = ProcessCameraProvider.getInstance(ctx)
                                            providerFuture.addListener({
                                                val provider = providerFuture.get()
                                                val preview = Preview.Builder().build().also {
                                                    it.surfaceProvider = previewView.surfaceProvider
                                                }
                                                val analyzer = ImageAnalysis.Builder()
                                                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                                    .build()
                                                    .apply {
                                                        setAnalyzer(cameraExecutor) { imageProxy ->
                                                            processPairingBarcodeFrame(imageProxy) { rawQr ->
                                                                val parsed = SkoolzzContracts.parsePairQrPayload(rawQr)
                                                                if (parsed != null) {
                                                                    scannedRawCode = rawQr
                                                                    detectedDeviceId = parsed.deviceCode
                                                                    detectedType = parsed.endpointType
                                                                    type = parsed.endpointType
                                                                    if (name.isBlank()) {
                                                                        name = if (parsed.endpointType == "WATCH_WEAROS") {
                                                                            "Smartwatch ${parsed.deviceCode.takeLast(4)}"
                                                                        } else {
                                                                            "Scanner ${parsed.deviceCode.takeLast(4)}"
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                runCatching {
                                                    provider.unbindAll()
                                                    provider.bindToLifecycle(
                                                        lifecycleOwner,
                                                        CameraSelector.DEFAULT_BACK_CAMERA,
                                                        preview,
                                                        analyzer
                                                    )
                                                }
                                            }, ContextCompat.getMainExecutor(ctx))
                                            previewView
                                        },
                                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp))
                                    )
                                } else {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Button(onClick = { camPermLauncher.launch(Manifest.permission.CAMERA) }) {
                                            Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Kamera für QR-Scan öffnen")
                                        }
                                    }
                                }
                            }

                            Skoolzz3DTextField(
                                value = scannedRawCode,
                                onValueChange = { raw ->
                                    scannedRawCode = raw
                                    SkoolzzContracts.parsePairQrPayload(raw)?.let { parsed ->
                                        detectedDeviceId = parsed.deviceCode
                                        detectedType = parsed.endpointType
                                        type = parsed.endpointType
                                        if (name.isBlank()) {
                                            name = if (parsed.endpointType == "WATCH_WEAROS") {
                                                "Smartwatch ${parsed.deviceCode.takeLast(4)}"
                                            } else {
                                                "Scanner ${parsed.deviceCode.takeLast(4)}"
                                            }
                                        }
                                    }
                                },
                                label = "Erkannter QR oder ID (z. B. SKZ-W-1234)",
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Skoolzz3DTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = "Gerätename",
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Skoolzz3DTextField(
                                value = pin,
                                onValueChange = { pin = it.filter(Char::isDigit).take(4) },
                                label = "App-PIN (falls aktiviert)",
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    } else {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                        ) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Surface(color = Color.White, shape = RoundedCornerShape(6.dp)) {
                                    Canvas(modifier = Modifier.size(92.dp).padding(5.dp)) {
                                        val dim = qrMatrix.size
                                        val cell = size.width / dim
                                        for (r in 0 until dim) {
                                            for (c in 0 until dim) {
                                                if (qrMatrix[r][c]) {
                                                    drawRect(
                                                        color = Color(0xFF0F2933),
                                                        topLeft = Offset(c * cell, r * cell),
                                                        size = androidx.compose.ui.geometry.Size(cell, cell)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    "Einmal-QR-Token\nGültig: ${remainingTokenSec / 60}:${(remainingTokenSec % 60).toString().padStart(2, '0')} Min\n(max. 4 Endpunkte)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("PHONE_MAIN" to "Smartphone", "SCANNER" to "Scanner", "WATCH_WEAROS" to "Watch").forEach { (k, lbl) ->
                                FilterChip(selected = type == k, onClick = { type = k }, label = { Text(lbl) })
                            }
                        }
                        Skoolzz3DTextField(value = name, onValueChange = { name = it }, label = "Gerätename", placeholder = "z. B. Mein Smartphone", singleLine = true, modifier = Modifier.fillMaxWidth())
                        Skoolzz3DTextField(
                            value = pin,
                            onValueChange = { pin = it.filter(Char::isDigit).take(4) },
                            label = "PIN-Bestätigung (falls PIN aktiv)",
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                if (confirmedAckCode != null) {
                    Skoolzz3DPrimaryButton(onClick = { showPairDialog = false }) { Text("Fertig", color = Color.White) }
                } else if (pairTab == 0) {
                    val targetId = detectedDeviceId.ifBlank {
                        SkoolzzContracts.parsePairQrPayload(scannedRawCode)?.deviceCode.orEmpty()
                    }
                    Skoolzz3DPrimaryButton(
                        enabled = targetId.isNotBlank() && name.isNotBlank(),
                        onClick = {
                            onPairDevice(name.trim(), type, pin)
                            detectedDeviceId = targetId
                            confirmedAckCode = SkoolzzContracts.computePairingAckCode(targetId)
                        }
                    ) { Text("Verbinden & Code erzeugen", color = Color.White) }
                } else {
                    Skoolzz3DPrimaryButton(enabled = remainingTokenSec > 0L && name.isNotBlank(), onClick = {
                        onPairDevice(name.trim(), type, pin)
                        showPairDialog = false
                    }) { Text("Koppeln bestätigen", color = Color.White) }
                }
            },
            dismissButton = {
                if (confirmedAckCode == null) {
                    Skoolzz3DSecondaryButton(onClick = { showPairDialog = false }) { Text("Abbrechen") }
                }
            }
        )
    }

    if (renameTarget != null) {
        val dev = renameTarget!!
        var updatedName by remember { mutableStateOf(dev.deviceName) }
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text("Gerät umbenennen") },
            text = { Skoolzz3DTextField(value = updatedName, onValueChange = { updatedName = it }, singleLine = true, modifier = Modifier.fillMaxWidth()) },
            confirmButton = {
                Skoolzz3DPrimaryButton(onClick = {
                    onRenameDevice(dev, updatedName)
                    renameTarget = null
                }) { Text("Speichern", color = Color.White) }
            },
            dismissButton = { Skoolzz3DSecondaryButton(onClick = { renameTarget = null }) { Text("Abbrechen") } }
        )
    }

    if (showAddSpickerDialog) {
        var title by remember { mutableStateOf("") }
        var ce by remember { mutableStateOf("") }
        var points by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddSpickerDialog = false },
            title = { Text("Neuer Uhr-Spicker (Wear OS)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Skoolzz3DTextField(value = title, onValueChange = { title = it }, label = "Titel", singleLine = true, modifier = Modifier.fillMaxWidth())
                    Skoolzz3DTextField(value = ce, onValueChange = { ce = it }, label = "CE (optional)", singleLine = true, modifier = Modifier.fillMaxWidth())
                    Skoolzz3DTextField(value = points, onValueChange = { points = it }, label = "Kurze Stichpunkte", singleLine = false, minLines = 2, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Skoolzz3DPrimaryButton(enabled = title.isNotBlank(), onClick = {
                    onAddCheatSheet(title, ce.trim().ifBlank { "Ohne CE" }, points)
                    showAddSpickerDialog = false
                }) { Text("Für Uhr speichern", color = Color.White) }
            },
            dismissButton = { Skoolzz3DSecondaryButton(onClick = { showAddSpickerDialog = false }) { Text("Abbrechen") } }
        )
    }

    val activeDeviceCount = devices.count { !it.isLockedOrRevoked }

    Column(modifier = Modifier.fillMaxSize()) {
        SectionTopBar(
            title = "Geräteübersicht & Sync",
            subtitle = "$activeDeviceCount/${SkoolzzContracts.MAX_PAIRED_ENDPOINTS} Endpunkte • Letzter Sync: ${status.lastSyncLabel}",
            onOpenMenu = onOpenMenu,
            onBack = onBack,
            eyebrowColor = TurquoiseNeon,
            trailingAction = {
                Skoolzz3DPrimaryButton(
                    onClick = { showPairDialog = true },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Gerät koppeln", tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Koppeln", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Skoolzz3DUnderglowCard(glowColor = CobaltContainer) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Skoolzz3DIconBadgeTile(
                            icon = Icons.Default.CloudDone,
                            iconTint = TurquoiseNeon,
                            glowColor = TurquoiseGlow,
                            size = 40.dp,
                            cornerRadius = 11.dp,
                            iconSize = 20.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Synchronisierungsstatus", style = MaterialTheme.typography.labelMedium, color = TurquoiseNeon, fontWeight = FontWeight.Bold)
                            Text(
                                text = when {
                                    !status.isOnline -> "Offline (Warteschlange pausiert)"
                                    status.isSyncing -> "Synchronisierung läuft…"
                                    else -> "Aktiv • Letzte Synchronisierung: ${status.lastSyncLabel}"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Große Dateien nur über WLAN (keine mobilen Daten; Warnung > 100 MB). Tägliches Cloud-Backup (7 Tage Aufbewahrung).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                val context = LocalContext.current
                val syncScope = rememberCoroutineScope()
                var watchHostInput by remember { mutableStateOf("") }
                var discoveredTargets by remember { mutableStateOf<List<com.example.sync.DiscoveredWatchTarget>>(emptyList()) }
                var isSearchingWatch by remember { mutableStateOf(false) }
                var isInstallingWatch by remember { mutableStateOf(false) }
                var watchInstallLog by remember { mutableStateOf<String?>(null) }
                var showHttpFallback by remember { mutableStateOf(false) }
                var httpApkUrl by remember { mutableStateOf<String?>(null) }
                val hasBundledApk = remember(context) { com.example.sync.WatchApkInstaller.hasBundledWatchApk(context) }

                Skoolzz3DUnderglowCard(glowColor = TurquoiseGlow) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Skoolzz3DIconBadgeTile(
                            icon = Icons.Default.Watch,
                            iconTint = TurquoiseNeon,
                            glowColor = TurquoiseGlow,
                            size = 42.dp,
                            cornerRadius = 12.dp,
                            iconSize = 22.dp
                        )
                        Text(
                            "Smartwatch-App automatisch vom Tablet installieren",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Ohne Datei-Explorer auf der Uhr: Tablet sendet die Uhr-APK direkt per WLAN-Debugging (ADB TCP Port 5555) an deine Smartwatch und startet \$koolZZ HS automatisch.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (!hasBundledApk) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Hinweis: Die gebündelte Uhr-APK wird über das Verteilungs-Build ('exportWebsiteApks') automatisch eingebettet.",
                            style = MaterialTheme.typography.labelSmall,
                            color = OverdueRed
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Auf der Uhr einmal aktivieren: Einstellungen → Entwickleroptionen → ADB-Debugging & Debugging über WLAN.",
                        style = MaterialTheme.typography.labelSmall,
                        color = CobaltPrimary
                    )
                    Spacer(Modifier.height(8.dp))
                    Skoolzz3DTextField(
                        value = watchHostInput,
                        onValueChange = { watchHostInput = it },
                        label = "Uhr IP:Port (z. B. 192.168.178.42:5555)",
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("watch_ip_input")
                    )
                    if (discoveredTargets.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            discoveredTargets.forEach { target ->
                                FilterChip(
                                    selected = watchHostInput == "${target.host}:${target.port}",
                                    onClick = { watchHostInput = "${target.host}:${target.port}" },
                                    label = { Text("${target.name} (${target.host}:${target.port})") }
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Skoolzz3DSecondaryButton(
                            enabled = !isSearchingWatch && !isInstallingWatch,
                            onClick = {
                                isSearchingWatch = true
                                watchInstallLog = "Suche Smartwatch im WLAN (NSD & Port 5555)…"
                                syncScope.launch {
                                    val found = com.example.sync.WatchApkInstaller.discoverWatchAdbTargets(context)
                                    discoveredTargets = found
                                    if (found.isNotEmpty() && watchHostInput.isBlank()) {
                                        watchHostInput = "${found.first().host}:${found.first().port}"
                                    }
                                    watchInstallLog = if (found.isEmpty()) {
                                        "Keine Uhr auf Port 5555 automatisch gefunden – IP-Adresse der Uhr oben manuell eintragen."
                                    } else {
                                        "${found.size} mögliche Smartwatch-Adresse(n) gefunden."
                                    }
                                    isSearchingWatch = false
                                }
                            },
                            modifier = Modifier.testTag("watch_discover_button")
                        ) {
                            Text(if (isSearchingWatch) "Suche läuft…" else "Uhr im WLAN suchen", fontWeight = FontWeight.SemiBold)
                        }

                        Skoolzz3DPrimaryButton(
                            enabled = !isInstallingWatch && hasBundledApk,
                            onClick = {
                                val parts = watchHostInput.trim().split(":")
                                val host = parts.getOrNull(0).orEmpty()
                                val port = parts.getOrNull(1)?.toIntOrNull() ?: 5555
                                isInstallingWatch = true
                                watchInstallLog = "Starte Direkt-Installation auf $host:$port…"
                                syncScope.launch {
                                    val res = com.example.sync.WatchApkInstaller.installWatchApkOverWifiAdb(
                                        context = context,
                                        host = host,
                                        port = port,
                                        onProgress = { msg -> watchInstallLog = msg }
                                    )
                                    watchInstallLog = res.getOrElse { "Fehler: ${it.message}" }
                                    isInstallingWatch = false
                                }
                            },
                            modifier = Modifier.testTag("watch_auto_install_button")
                        ) {
                            Text(if (isInstallingWatch) "Installiere…" else "Automatisch auf Uhr installieren", color = Color.White, fontWeight = FontWeight.SemiBold)
                        }

                        Skoolzz3DSecondaryButton(
                            onClick = {
                                showHttpFallback = !showHttpFallback
                                if (showHttpFallback) {
                                    val urlRes = com.example.sync.WatchApkInstaller.startLocalApkHttpServer(context)
                                    httpApkUrl = urlRes.getOrNull()
                                    if (urlRes.isFailure) {
                                        watchInstallLog = "HTTP-Server: ${urlRes.exceptionOrNull()?.message}"
                                    }
                                } else {
                                    com.example.sync.WatchApkInstaller.stopLocalApkHttpServer()
                                    httpApkUrl = null
                                }
                            }
                        ) {
                            Text(if (showHttpFallback) "WLAN-Link schließen" else "WLAN-Download-Link / QR", fontWeight = FontWeight.SemiBold)
                        }
                    }

                    if (!watchInstallLog.isNullOrBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = watchInstallLog!!,
                            style = MaterialTheme.typography.labelSmall,
                            color = TurquoiseNeon
                        )
                    }

                    if (showHttpFallback && !httpApkUrl.isNullOrBlank()) {
                        Spacer(Modifier.height(8.dp))
                        val qr = remember(httpApkUrl) { QrMatrixHelper.encodeQrVersion3(httpApkUrl!!) }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, TurquoiseNeon.copy(alpha = 0.5f))
                        ) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Surface(color = Color.White, shape = RoundedCornerShape(6.dp)) {
                                    Canvas(modifier = Modifier.size(84.dp).padding(4.dp)) {
                                        val dim = qr.size
                                        val cell = size.width / dim
                                        for (r in 0 until dim) {
                                            for (c in 0 until dim) {
                                                if (qr[r][c]) {
                                                    drawRect(
                                                        color = Color(0xFF0F2933),
                                                        topLeft = Offset(c * cell, r * cell),
                                                        size = androidx.compose.ui.geometry.Size(cell, cell)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    "Uhr-Browser-Download:\n$httpApkUrl\nEinfach auf der Smartwatch aufrufen oder scannen.",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }
            }

            if (devices.isEmpty()) {
                item {
                    NeonGlassCard {
                        Text("0 Geräte gekoppelt (nicht verbunden)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text("Tippe oben rechts auf +, um ein Smartphone, eine Scanner-App oder Smartwatch zu koppeln.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // Note: Per spec, Device Overview has NO manual sync or disconnect buttons — only name, status, rename, and lost-device lock/revoke!
            items(devices, key = { it.id }) { dev ->
                NeonGlassCard(
                    accentColor = if (dev.isLockedOrRevoked) OverdueRed else TurquoiseNeon
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                if (dev.endpointType == "WATCH_WEAROS") Icons.Default.Watch else Icons.Default.Devices,
                                contentDescription = null,
                                tint = if (dev.isLockedOrRevoked) OverdueRed else TurquoiseNeon
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(dev.deviceName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = when {
                                        dev.isLockedOrRevoked -> "Gesperrt & abgemeldet (Geräteverlust)"
                                        dev.isConnected -> "Verbunden (${dev.endpointType})"
                                        else -> "Getrennt"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (dev.isLockedOrRevoked) OverdueRed else LocalSkoolzzColors.current.success
                                )
                            }
                        }
                        if (!dev.isLockedOrRevoked) {
                            Row {
                                IconButton(onClick = { renameTarget = dev }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Gerät umbenennen", tint = TurquoiseNeon)
                                }
                                IconButton(onClick = { onRevokeDevice(dev) }) {
                                    Icon(Icons.Default.Block, contentDescription = "Verlorenes Gerät sperren", tint = OverdueRed)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Uhr-Spicker (Offline-Cache Wear OS)", style = MaterialTheme.typography.labelMedium, color = VioletAccent)
                    TextButton(onClick = { showAddSpickerDialog = true }) { Text("+ Spicker") }
                }
            }

            if (cheatSheets.isEmpty()) {
                item {
                    NeonGlassCard(accentColor = VioletAccent) {
                        Text("Noch keine Uhr-Spicker angelegt (0).", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            items(cheatSheets, key = { it.id }) { sheet ->
                NeonGlassCard(accentColor = VioletAccent) {
                    Text("${sheet.title} (${sheet.ceCode})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(sheet.concisePoints, style = MaterialTheme.typography.bodyMedium)
                }
            }

            if (openConflicts.isNotEmpty()) {
                item {
                    Text("Offene Versionskonflikte (beide Versionen bleiben bis Auswahl erhalten)", style = MaterialTheme.typography.labelMedium, color = PinkAccent, fontWeight = FontWeight.Bold)
                }
                items(openConflicts, key = { it.id }) { conflict ->
                    Skoolzz3DUnderglowCard(glowColor = PinkAccent) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.SyncProblem, contentDescription = null, tint = PinkAccent)
                            Spacer(Modifier.width(8.dp))
                            Text("${conflict.entityTitle} (${conflict.sourceDevice})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("Lokal: ${conflict.localContent.take(100)}", style = MaterialTheme.typography.bodyMedium)
                        Text("Remote: ${conflict.remoteContent.take(100)}", style = MaterialTheme.typography.bodyMedium, color = TurquoiseNeon)
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Skoolzz3DSecondaryButton(onClick = { onResolveConflictLocal(conflict) }) { Text("Lokal") }
                            Skoolzz3DSecondaryButton(onClick = { onResolveConflictRemote(conflict) }) { Text("Remote") }
                            Skoolzz3DPrimaryButton(onClick = { onResolveConflictMerge(conflict) }) { Text("Beide", color = Color.White) }
                        }
                    }
                }
            }

            item {
                Skoolzz3DUnderglowCard(glowColor = CobaltContainer) {
                    Text("Supabase-Backend (Auth, Sync & Edge AI)", style = MaterialTheme.typography.labelMedium, color = CobaltPrimary, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    val authLabel = when {
                        settings.supabaseAccessToken.isNotBlank() -> "Supabase Auth aktiv (Sitzungstoken gespeichert)"
                        settings.supabaseUrl.startsWith("https://") -> "Projekt-URL gesetzt (Anon-Zugriff / Anmeldung ausstehend)"
                        else -> "Noch nicht verbunden (reiner Offline-Betrieb)"
                    }
                    Text(authLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    Skoolzz3DTextField(
                        value = supabaseUrlInput,
                        onValueChange = { supabaseUrlInput = it },
                        label = "Supabase Projekt-URL (z. B. https://xyz.supabase.co)",
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Skoolzz3DTextField(
                        value = supabaseKeyInput,
                        onValueChange = { supabaseKeyInput = it },
                        label = "Supabase Anon Key",
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Skoolzz3DPrimaryButton(
                            onClick = { onUpdateSupabaseConfig(supabaseUrlInput, supabaseKeyInput) },
                            modifier = Modifier.weight(1f).testTag("supabase_save_button")
                        ) {
                            Text("Speichern", color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                        Skoolzz3DSecondaryButton(
                            onClick = { onTestSupabaseConnection(supabaseUrlInput, supabaseKeyInput) },
                            modifier = Modifier.weight(1f).testTag("supabase_test_button")
                        ) {
                            Text("Verbindung prüfen", fontWeight = FontWeight.SemiBold)
                        }
                    }
                    if (!supabaseTestStatus.isNullOrBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = supabaseTestStatus,
                            style = MaterialTheme.typography.labelSmall,
                            color = TurquoiseNeon,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            item {
                Text("Interne Sync-Warteschlange (${syncQueue.count { it.status != "SYNCED" }} offen)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsPrivacyScreen(
    settings: UserSettingsState,
    materials: List<LearningMaterialEntity>,
    notifications: List<NotificationLogEntity>,
    aiHistory: List<AiTaskHistoryEntity>,
    deviceKeyFingerprint: String,
    isReauth30DaysDue: Boolean,
    onOpenMenu: () -> Unit,
    onBack: () -> Unit,
    onUpdatePrivacyMode: (Boolean) -> Unit,
    onUpdateTheme: (AppThemeStyle, Boolean, Boolean) -> Unit,
    onUpdateFontScale: (Float) -> Unit,
    onUpdateSmokeDim: (Float) -> Unit,
    onUpdateProfile: (String, String, Int, Boolean) -> Unit,
    onUpdatePin: (Boolean, String?) -> Unit,
    onUpdateAccountPassword: (String) -> Unit,
    onMarkNotificationRead: (NotificationLogEntity) -> Unit,
    onDeleteNotification: (NotificationLogEntity) -> Unit,
    onClearAllNotifications: () -> Unit,
    onDeleteAiHistoryEntry: (Long) -> Unit,
    onClearAllAiHistory: () -> Unit,
    onSignOutSession: () -> Unit,
    onResetAllToZero: () -> Unit
) {
    BackHandler { onBack() }

    var emailInput by remember(settings.email) { mutableStateOf(settings.email) }
    var nameInput by remember(settings.displayName) { mutableStateOf(settings.displayName) }
    var avatarIdx by remember(settings.avatarIndex) { mutableIntStateOf(settings.avatarIndex) }
    var newPinInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var showResetZeroDialog by remember { mutableStateOf(false) }

    if (showResetZeroDialog) {
        AlertDialog(
            onDismissRequest = { showResetZeroDialog = false },
            title = { Text("Alle Daten auf 0 zurücksetzen?") },
            text = { Text("Löscht Stundenplan, Hausaufgaben, Scans, Notizen, Geräte & Einstellungen und startet den Einrichtungs-Assistenten neu. Nur das Fachbuch bleibt erhalten.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = OverdueRed),
                    onClick = {
                        showResetZeroDialog = false
                        onResetAllToZero()
                    }
                ) { Text("Alles auf 0 setzen") }
            },
            dismissButton = { TextButton(onClick = { showResetZeroDialog = false }) { Text("Abbrechen") } }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SectionTopBar(
            title = "Einstellungen & Datenschutz",
            subtitle = "Konto, Design, Sicherheit & Speicher",
            onOpenMenu = onOpenMenu,
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                NeonGlassCard {
                    Text("Datenschutz & KI-Kontrolle", style = MaterialTheme.typography.labelMedium, color = TurquoiseNeon)
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Datenschutzmodus", style = MaterialTheme.typography.titleMedium)
                            Text("Blockiert externe KI-Dienste vollständig. Keine Nutzungsanalyse.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = settings.privacyModeEnabled,
                            onCheckedChange = onUpdatePrivacyMode,
                            modifier = Modifier.testTag("privacy_mode_switch")
                        )
                    }
                }
            }

            item {
                NeonGlassCard {
                    Text("Design, Hell-/Dunkelmodus & Lesbarkeit", style = MaterialTheme.typography.labelMedium, color = TurquoiseNeon)
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        AppThemeStyle.entries.forEach { style ->
                            FilterChip(
                                selected = settings.themeStyle == style,
                                onClick = { onUpdateTheme(style, settings.isDarkMode, settings.highContrast) },
                                label = { Text(style.label) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Dunkles Anthrazit-Design")
                        Switch(
                            checked = settings.isDarkMode,
                            onCheckedChange = { onUpdateTheme(settings.themeStyle, it, settings.highContrast) }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Hoher Kontrast")
                        Switch(
                            checked = settings.highContrast,
                            onCheckedChange = { onUpdateTheme(settings.themeStyle, settings.isDarkMode, it) }
                        )
                    }
                    Text("Schriftgröße & Zeilenabstand (${(settings.fontScaleMultiplier * 100).toInt()}%)", style = MaterialTheme.typography.labelSmall)
                    Slider(
                        value = settings.fontScaleMultiplier,
                        onValueChange = onUpdateFontScale,
                        valueRange = 0.85f..1.3f
                    )
                    Text("Rauchwolken-Abdunklung (${(settings.smokeDimLevel * 100).toInt()}%)", style = MaterialTheme.typography.labelSmall)
                    Slider(
                        value = settings.smokeDimLevel,
                        onValueChange = onUpdateSmokeDim,
                        valueRange = 0.2f..0.85f
                    )
                }
            }

            item {
                NeonGlassCard {
                    Text("Konto & Vierstellige App-PIN", style = MaterialTheme.typography.labelMedium, color = VioletAccent)
                    Spacer(Modifier.height(8.dp))
                    Skoolzz3DTextField(value = emailInput, onValueChange = { emailInput = it }, label = "E-Mail-Adresse (PFA 26.27b)", singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    Skoolzz3DTextField(value = nameInput, onValueChange = { nameInput = it }, label = "Anzeigename", singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    if (!settings.isAvatarLocked) {
                        Text("Profilbild fest wählen (später nicht änderbar):", style = MaterialTheme.typography.labelSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Pflege-Stern", "Herz-Puls", "Buch-Neon").forEachIndexed { idx, label ->
                                FilterChip(selected = avatarIdx == idx, onClick = { avatarIdx = idx }, label = { Text(label) })
                            }
                        }
                    } else {
                        Text("Profilbild ist dauerhaft festgelegt.", style = MaterialTheme.typography.labelSmall, color = TurquoiseNeon)
                    }
                    Spacer(Modifier.height(8.dp))
                    Skoolzz3DPrimaryButton(onClick = { onUpdateProfile(emailInput, nameInput, avatarIdx, true) }) {
                        Text("Profil bestätigen & speichern", color = Color.White, fontWeight = FontWeight.SemiBold)
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("4-stellige App-PIN aktivieren")
                        Switch(checked = settings.isPinLockEnabled, onCheckedChange = { onUpdatePin(it, null) })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Skoolzz3DTextField(
                            value = newPinInput,
                            onValueChange = { newPinInput = it.filter(Char::isDigit).take(4) },
                            label = "Neue 4-stellige PIN",
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Skoolzz3DPrimaryButton(
                            enabled = newPinInput.length == 4,
                            onClick = {
                                onUpdatePin(settings.isPinLockEnabled, newPinInput)
                                newPinInput = ""
                            }
                        ) { Text("Setzen", color = Color.White, fontWeight = FontWeight.SemiBold) }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Skoolzz3DTextField(
                            value = passwordInput,
                            onValueChange = { passwordInput = it },
                            label = "Kontopasswort (min. 6 Zeichen)",
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Skoolzz3DPrimaryButton(
                            enabled = passwordInput.length >= 6,
                            onClick = {
                                onUpdateAccountPassword(passwordInput)
                                passwordInput = ""
                            }
                        ) { Text("Sichern", color = Color.White, fontWeight = FontWeight.SemiBold) }
                    }
                }
            }

            item {
                val context = LocalContext.current
                val docsCount = materials.count { it.category == MaterialCategory.COLLEGEBLOCK.name || it.category == MaterialCategory.ARBEITSBLATT.name }
                val pdfCount = materials.count { it.category == MaterialCategory.PDF.name }
                val scanCount = materials.count { it.category == MaterialCategory.SCAN.name }
                var updateStatusMsg by remember { mutableStateOf<String?>(null) }
                val apkPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                    if (uri == null) return@rememberLauncherForActivityResult
                    val copyRes = runCatching {
                        val updatesDir = java.io.File(context.filesDir, "updates").apply { mkdirs() }
                        val targetFile = java.io.File(updatesDir, "skoolzz_update.apk")
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            targetFile.outputStream().use { output -> input.copyTo(output) }
                        } ?: error("Konnte ausgewählte Datei nicht lesen.")
                        targetFile
                    }
                    copyRes.fold(
                        onSuccess = { file ->
                            val installRes = com.example.kiosk.KioskSystemRightsHelper.installLocalApkFile(context, file)
                            updateStatusMsg = installRes.fold(
                                onSuccess = { "Update-Installationsdialog geöffnet – einfach auf 'Aktualisieren' tippen." },
                                onFailure = { it.message ?: "Installation fehlgeschlagen." }
                            )
                        },
                        onFailure = { err ->
                            updateStatusMsg = err.message ?: "Fehler beim Lesen der Update-APK."
                        }
                    )
                }

                Skoolzz3DUnderglowCard(glowColor = TurquoiseGlow) {
                    Text("Speicherübersicht & Hardware-Verschlüsselung", style = MaterialTheme.typography.labelMedium, color = TurquoiseNeon, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text("Dokumente: $docsCount • PDFs: $pdfCount • Scans/Bilder: $scanCount • Fachbuch: Offline-Index • Sonstiges: Cache", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(6.dp))
                    Text("E2EE Geräteschlüssel (AES-256-GCM / Keystore): $deviceKeyFingerprint", style = MaterialTheme.typography.labelSmall, color = TurquoiseNeon)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (isReauth30DaysDue) "30-Tage-Bestätigung fällig – bitte Sitzung erneuern." else "Sitzung gültig (30-Tage-Prüfung & 90-Tage-Inaktivitätsschutz aktiv).",
                        style = MaterialTheme.typography.labelSmall
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Skoolzz3DSecondaryButton(onClick = onSignOutSession) { Text("Sitzung abmelden") }
                        Skoolzz3DSecondaryButton(
                            onClick = { showResetZeroDialog = true },
                            borderColor = OverdueRed,
                            glowColor = OverdueRed
                        ) {
                            Text("Alles auf 0 zurücksetzen", color = OverdueRed, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                Skoolzz3DUnderglowCard(glowColor = CobaltContainer) {
                    Text("App-Update (.apk) direkt installieren", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Alle neuen Versionen (v2.0) behalten deine Daten beim Drüberinstallieren. Wähle eine heruntergeladene .apk Update-Datei aus – sie startet direkt die Aktualisierung.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Skoolzz3DPrimaryButton(
                            onClick = {
                                apkPickerLauncher.launch(arrayOf("application/vnd.android.package-archive", "application/octet-stream", "*/*"))
                            },
                            modifier = Modifier.testTag("install_apk_update_button")
                        ) {
                            Text("Update-APK (.apk) auswählen & installieren", color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                        if (!com.example.kiosk.KioskSystemRightsHelper.canRequestPackageInstalls(context)) {
                            Skoolzz3DSecondaryButton(onClick = {
                                com.example.kiosk.KioskSystemRightsHelper.openUnknownAppSourcesSettings(context)
                            }) {
                                Text("Installationsrecht erlauben", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    if (!updateStatusMsg.isNullOrBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(updateStatusMsg!!, style = MaterialTheme.typography.labelSmall, color = TurquoiseNeon, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("KI-Aufgabenverlauf (7 Tage Aufbewahrung)", style = MaterialTheme.typography.labelMedium, color = VioletAccent)
                    if (aiHistory.isNotEmpty()) {
                        TextButton(onClick = onClearAllAiHistory) { Text("Verlauf leeren") }
                    }
                }
            }
            items(aiHistory, key = { it.id }) { task ->
                NeonGlassCard(accentColor = VioletAccent) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${task.taskTitle} • ${task.status}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            if (task.resultPreview.isNotBlank()) {
                                Text(task.resultPreview, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        IconButton(onClick = { onDeleteAiHistoryEntry(task.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "KI-Eintrag löschen", tint = OverdueRed)
                        }
                    }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Benachrichtigungsverlauf (7 Tage)", style = MaterialTheme.typography.labelMedium, color = PinkAccent)
                    if (notifications.isNotEmpty()) {
                        TextButton(onClick = onClearAllNotifications) { Text("Alle löschen") }
                    }
                }
            }
            items(notifications, key = { it.id }) { log ->
                NeonGlassCard(
                    onClick = { onMarkNotificationRead(log) },
                    accentColor = if (!log.isRead && log.isImportantSynced) PinkAccent else LocalSkoolzzColors.current.neonBorder
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Notifications, contentDescription = null, tint = if (!log.isRead) PinkAccent else TurquoiseNeon)
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(log.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(log.message, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        IconButton(onClick = { onDeleteNotification(log) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Meldung löschen", tint = OverdueRed)
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun PinLockOverlay(
    settings: UserSettingsState,
    nowMillis: Long,
    onSubmitPin: (String) -> Boolean,
    onTriggerBiometric: () -> Unit,
    onRequestSuperPuk: () -> Pair<Boolean, String>,
    onRecoverSuperPuk: (String, String) -> Boolean
) {
    var pin by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var showPukFlow by remember { mutableStateOf(false) }
    var pukInput by remember { mutableStateOf("") }
    var newPinInput by remember { mutableStateOf("") }
    var pukInfoMsg by remember { mutableStateOf<String?>(null) }

    val cooldownRemainingSec = ((settings.pinCooldownUntilMillis - nowMillis) / 1000L).coerceAtLeast(0L)
    val needsSuperPuk = settings.failedPinAttempts >= 5

    Surface(
        modifier = Modifier.fillMaxSize().testTag("pin_lock_overlay"),
        color = MaterialTheme.colorScheme.background.copy(alpha = 0.98f)
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Skoolzz3DUnderglowCard(modifier = Modifier.fillMaxWidth(), glowColor = CobaltContainer) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Skoolzz3DIconBadgeTile(
                        icon = Icons.Default.Security,
                        iconTint = CobaltPrimary,
                        glowColor = CobaltContainer,
                        size = 42.dp,
                        cornerRadius = 12.dp,
                        iconSize = 22.dp
                    )
                    Text("\$koolZZ HS • PIN-Schutz", style = MaterialTheme.typography.titleLarge, color = CobaltPrimary, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))

                if (needsSuperPuk || showPukFlow) {
                    Text(
                        "Super-PUK-Wiederherstellung per bestätigter E-Mail (${settings.email}). Einmalcode 10 Minuten gültig (Rate-Limit 60s).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PinkAccent
                    )
                    Spacer(Modifier.height(8.dp))
                    Skoolzz3DSecondaryButton(onClick = {
                        val (_, msg) = onRequestSuperPuk()
                        pukInfoMsg = msg
                    }) {
                        Text("Einmal-Super-PUK anfordern", fontWeight = FontWeight.SemiBold)
                    }
                    if (pukInfoMsg != null) {
                        Spacer(Modifier.height(6.dp))
                        Text(pukInfoMsg!!, style = MaterialTheme.typography.labelSmall, color = TurquoiseNeon)
                    }
                    Spacer(Modifier.height(8.dp))
                    Skoolzz3DTextField(value = pukInput, onValueChange = { pukInput = it }, label = "Super-PUK-Code", singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    Skoolzz3DTextField(
                        value = newPinInput,
                        onValueChange = { newPinInput = it.filter(Char::isDigit).take(4) },
                        label = "Neue 4-stellige PIN",
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (errorMsg != null) {
                        Spacer(Modifier.height(4.dp))
                        Text(errorMsg!!, color = OverdueRed, style = MaterialTheme.typography.labelSmall)
                    }
                    Spacer(Modifier.height(10.dp))
                    Skoolzz3DPrimaryButton(
                        enabled = newPinInput.length == 4,
                        onClick = {
                            if (onRecoverSuperPuk(pukInput, newPinInput)) {
                                showPukFlow = false
                                errorMsg = null
                            } else {
                                errorMsg = "Super-PUK ungültig oder abgelaufen."
                            }
                        }
                    ) { Text("PIN neu festlegen", color = Color.White, fontWeight = FontWeight.SemiBold) }
                } else {
                    Text(
                        if (cooldownRemainingSec > 0L) "Wartezeit nach Fehlversuch: ${cooldownRemainingSec}s" else "Bitte vierstellige App-PIN eingeben (Fehlversuche: ${settings.failedPinAttempts}/5).",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(8.dp))
                    Skoolzz3DTextField(
                        value = pin,
                        onValueChange = { pin = it.filter(Char::isDigit).take(4) },
                        label = "App-PIN",
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (errorMsg != null) {
                        Spacer(Modifier.height(4.dp))
                        Text(errorMsg!!, color = OverdueRed, style = MaterialTheme.typography.labelSmall)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Skoolzz3DPrimaryButton(
                            enabled = cooldownRemainingSec == 0L && pin.length == 4,
                            onClick = {
                                if (!onSubmitPin(pin)) {
                                    errorMsg = "PIN falsch. 1 Minute Wartezeit gestartet."
                                    pin = ""
                                }
                            }
                        ) { Text("Entsperren", color = Color.White, fontWeight = FontWeight.SemiBold) }
                        Skoolzz3DSecondaryButton(onClick = onTriggerBiometric) {
                            Icon(Icons.Default.Fingerprint, contentDescription = "Biometrie", tint = CobaltPrimary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Biometrie", fontWeight = FontWeight.SemiBold)
                        }
                        TextButton(onClick = { showPukFlow = true }) { Text("Super-PUK") }
                    }
                }
            }
        }
    }
}

@Composable
fun SessionReauthOverlay(
    settings: UserSettingsState,
    isLoggedOut90Days: Boolean,
    onReauthenticate: (String) -> Boolean,
    onBiometricReauth: () -> Unit
) {
    var input by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }

    Surface(
        modifier = Modifier.fillMaxSize().testTag("session_reauth_overlay"),
        color = MaterialTheme.colorScheme.background.copy(alpha = 0.98f)
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Skoolzz3DUnderglowCard(modifier = Modifier.fillMaxWidth(), glowColor = PinkAccent) {
                Text(
                    if (isLoggedOut90Days) "Automatische Abmeldung nach 90 Tagen Inaktivität"
                    else "30-Tage-Sicherheitsbestätigung (${settings.email})",
                    style = MaterialTheme.typography.titleLarge,
                    color = PinkAccent,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Bitte bestätige deine aktuelle Sitzung mit App-PIN, Passwort oder Biometrie.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(10.dp))
                Skoolzz3DTextField(
                    value = input,
                    onValueChange = { input = it },
                    label = "App-PIN oder Passwort",
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (err != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(err!!, color = OverdueRed, style = MaterialTheme.typography.labelSmall)
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Skoolzz3DPrimaryButton(onClick = {
                        if (!onReauthenticate(input)) {
                            err = "Anmeldedaten ungültig."
                        }
                    }) { Text("Anmelden", color = Color.White, fontWeight = FontWeight.SemiBold) }
                    Skoolzz3DSecondaryButton(onClick = onBiometricReauth) { Text("Biometrie", fontWeight = FontWeight.SemiBold) }
                }
            }
        }
    }
}

private data class NpcWalker(
    val id: Int,
    var xFraction: Float,
    var yFraction: Float,
    var vx: Float,
    var vy: Float,
    val color: Color,
    val itemType: Int // 0 = Buch, 1 = Stift, 2 = Sticker
)

@Composable
fun NpcBackgroundOverlay(
    onDoubleTapExit: () -> Unit
) {
    BackHandler { onDoubleTapExit() }
    // 20 recognizable 2D top-down NPC characters carrying books, pens, and stickers; screen locked & dimmed; double-tap exits!
    val walkers = remember {
        val palette = listOf(TurquoiseNeon, VioletAccent, PinkAccent, Color(0xFF38BDF8), Color(0xFF2CE69B))
        List(20) { i ->
            val angle = i * 0.62f
            NpcWalker(
                id = i,
                xFraction = 0.1f + ((i * 37) % 80) / 100f,
                yFraction = 0.12f + ((i * 53) % 76) / 100f,
                vx = cos(angle) * 0.0045f,
                vy = sin(angle) * 0.0045f,
                color = palette[i % palette.size],
                itemType = i % 3
            )
        }
    }
    var tick by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            walkers.forEach { w ->
                w.xFraction += w.vx
                w.yFraction += w.vy
                if (w.xFraction < 0.05f || w.xFraction > 0.95f) w.vx = -w.vx
                if (w.yFraction < 0.08f || w.yFraction > 0.92f) w.vy = -w.vy
            }
            tick++
            delay(32L)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC06080C))
            .pointerInput(Unit) {
                detectTapGestures(onDoubleTap = { onDoubleTapExit() })
            }
            .testTag("npc_overlay")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            @Suppress("UNUSED_EXPRESSION")
            tick
            walkers.forEach { w ->
                val cx = size.width * w.xFraction
                val cy = size.height * w.yFraction
                // Top-down shoulders & head
                drawCircle(color = w.color.copy(alpha = 0.35f), radius = 22f, center = Offset(cx, cy))
                drawCircle(color = w.color, radius = 12f, center = Offset(cx, cy))
                // Harmless item (book, pen, sticker)
                val itemColor = when (w.itemType) {
                    0 -> Color.White
                    1 -> PinkAccent
                    else -> VioletAccent
                }
                drawCircle(color = itemColor, radius = 5f, center = Offset(cx + 15f, cy - 6f))
            }
        }
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp),
            shape = RoundedCornerShape(20.dp),
            color = Color(0xCC12161F),
            border = BorderStroke(1.dp, TurquoiseNeon.copy(alpha = 0.6f))
        ) {
            Text(
                text = "20 Lern-Figuren aktiv • Doppeltippen beendet den Modus",
                style = MaterialTheme.typography.labelMedium,
                color = TurquoiseNeon,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
            )
        }
    }
}

@androidx.annotation.OptIn(ExperimentalGetImage::class)
private fun processPairingBarcodeFrame(
    imageProxy: androidx.camera.core.ImageProxy,
    onDetected: (String) -> Unit
) {
    val mediaImage = imageProxy.image
    if (mediaImage == null) {
        imageProxy.close()
        return
    }
    val input = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
    BarcodeScanning.getClient()
        .process(input)
        .addOnSuccessListener { barcodes ->
            val raw = barcodes.firstOrNull { !it.rawValue.isNullOrBlank() }?.rawValue
            if (!raw.isNullOrBlank()) {
                onDetected(raw)
            }
        }
        .addOnCompleteListener {
            imageProxy.close()
        }
}
