package com.example.ui.screens

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.MainActivity
import com.example.R
import com.example.data.ai.ScanAnalysisResult
import com.example.data.local.CeFolderEntity
import com.example.data.local.LearningMaterialEntity
import com.example.data.local.MaterialCategory
import com.example.ui.AiUiState
import com.example.ui.components.NeonGlassCard
import com.example.ui.theme.LocalSkoolzzColors
import com.example.ui.theme.PinkAccent
import com.example.ui.theme.TurquoiseNeon
import com.example.ui.theme.VioletAccent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.aistudio.skoolzzhs.shared.data.DocumentPerspectiveHelper
import com.example.util.CameraXLiveScannerPreview
import com.example.util.LocalOcrQrAnalyzer
import com.example.util.PdfReaderHelper
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun DocsCollegeBlockScreen(
    materials: List<LearningMaterialEntity>,
    ceFolders: List<CeFolderEntity> = emptyList(),
    crashDraft: String,
    aiState: AiUiState,
    onOpenMenu: () -> Unit,
    onBack: () -> Unit,
    onSaveCrashDraft: (String) -> Unit,
    onUpdateMaterial: (LearningMaterialEntity, String) -> Unit,
    onCreateNoteOrWorksheet: (String, String, MaterialCategory, String, String) -> Unit,
    onImportPdfUri: (Uri) -> Unit,
    onOpenMiniWindow: (LearningMaterialEntity) -> Unit,
    onDoubleTapAnatomyImage: () -> Unit,
    onClearAiState: () -> Unit
) {
    BackHandler { onBack() }

    val pdfPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) onImportPdfUri(uri)
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    val worksheets = materials.filter {
        it.category == MaterialCategory.ARBEITSBLATT.name || it.category == MaterialCategory.SCAN.name
    }
    val pdfs = materials.filter { it.category == MaterialCategory.PDF.name }

    var selectedWorksheet by remember(worksheets) { mutableStateOf(worksheets.firstOrNull()) }
    var digitalSolution by remember(selectedWorksheet?.id) {
        mutableStateOf(selectedWorksheet?.editableContent.orEmpty())
    }
    var blockText by remember { mutableStateOf(crashDraft) }
    LaunchedEffect(crashDraft) {
        if (blockText.isEmpty() && crashDraft.isNotEmpty()) {
            blockText = crashDraft
        }
    }
    var blockTitle by remember { mutableStateOf("") }
    var blockCe by remember(ceFolders) {
        mutableStateOf(ceFolders.firstOrNull()?.let { "${it.ceCode} • ${it.subjectName}" } ?: "")
    }
    var selectedPdfPage by remember { mutableIntStateOf(1) }

    Column(modifier = Modifier.fillMaxSize()) {
        SectionTopBar(
            title = "PDFs, Docs & Collegeblock",
            subtitle = "Autosave & Absturzwiederherstellung aktiv",
            onOpenMenu = onOpenMenu,
            onBack = onBack
        )

        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Arbeitsblätter") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Collegeblock") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("PDFs") })
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Spacer(Modifier.height(4.dp)) }

            if (selectedTab == 0) {
                item {
                    Text(
                        "Original & digitale Lösung nebeneinander • Doppeltipp auf Abbildung startet KI-Bildanalyse",
                        style = MaterialTheme.typography.labelMedium,
                        color = TurquoiseNeon
                    )
                }

                if (aiState !is AiUiState.Idle) {
                    item { AiOutputBannerCard(aiState = aiState, onDismiss = onClearAiState) }
                }

                item {
                    NeonGlassCard(accentColor = VioletAccent) {
                        Text("Anatomische Abbildung (Doppeltippen für KI-Erklärung)", style = MaterialTheme.typography.labelMedium, color = VioletAccent)
                        Spacer(Modifier.height(6.dp))
                        Image(
                            painter = painterResource(id = R.drawable.img_anatomy_heart_1796644912426),
                            contentDescription = "Anatomische Herz-Kreislauf-Abbildung",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .combinedClickable(
                                    onClick = {},
                                    onDoubleClick = onDoubleTapAnatomyImage
                                )
                                .testTag("anatomy_double_tap_image"),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                selectedWorksheet?.let { ws ->
                    item {
                        var decryptedScanBmp by remember(ws.imageUri) { mutableStateOf<Bitmap?>(null) }
                        LaunchedEffect(ws.imageUri) {
                            if (ws.imageUri.endsWith(".enc", ignoreCase = true)) {
                                decryptedScanBmp = withContext(Dispatchers.IO) {
                                    PdfReaderHelper.loadEncryptedScanBitmap(ws.imageUri)
                                }
                            } else {
                                decryptedScanBmp = null
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            NeonGlassCard(modifier = Modifier.weight(1f)) {
                                Text("Original (unverändert)", style = MaterialTheme.typography.labelMedium, color = TurquoiseNeon)
                                Spacer(Modifier.height(4.dp))
                                Text(ws.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                if (decryptedScanBmp != null) {
                                    Spacer(Modifier.height(6.dp))
                                    Image(
                                        bitmap = decryptedScanBmp!!.asImageBitmap(),
                                        contentDescription = "Verschlüsselt gespeichertes Scan-Bild",
                                        modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(10.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(ws.originalContent, style = MaterialTheme.typography.bodyMedium)
                                Spacer(Modifier.height(8.dp))
                                OutlinedButton(onClick = { onOpenMiniWindow(ws) }) {
                                    Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Mini-Fenster")
                                }
                            }
                            NeonGlassCard(modifier = Modifier.weight(1f), accentColor = PinkAccent) {
                                Text("Digitale Lösung (Autosave)", style = MaterialTheme.typography.labelMedium, color = PinkAccent)
                                Spacer(Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = digitalSolution,
                                    onValueChange = {
                                        digitalSolution = it
                                        onUpdateMaterial(ws, it)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    minLines = 5,
                                    label = { Text("Lösung eintragen") }
                                )
                            }
                        }
                    }
                } ?: item {
                    NeonGlassCard {
                        Text("Noch keine Arbeitsblätter oder Scans (0)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Nutze den Scanner oder erstelle ein Dokument im Collegeblock, um Original & digitale Lösung nebeneinander zu bearbeiten.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else if (selectedTab == 1) {
                item {
                    NeonGlassCard {
                        Text("Digitaler Collegeblock (speichert auch unvollständige Sätze sofort)", style = MaterialTheme.typography.labelMedium, color = TurquoiseNeon)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = blockTitle,
                            onValueChange = { blockTitle = it },
                            label = { Text("Thema / Überschrift") },
                            placeholder = { Text("z. B. Mitschrift Pflegepraxis") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = blockText,
                            onValueChange = {
                                blockText = it
                                onSaveCrashDraft(it)
                            },
                            label = { Text("Mitschrift (Absturz-Wiederherstellung aktiv)") },
                            minLines = 7,
                            modifier = Modifier.fillMaxWidth().testTag("collegeblock_input")
                        )
                        if (ceFolders.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                ceFolders.forEach { folder ->
                                    val label = "${folder.ceCode} • ${folder.subjectName}"
                                    FilterChip(
                                        selected = blockCe == label,
                                        onClick = { blockCe = label },
                                        label = { Text(folder.ceCode) }
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Button(
                            enabled = blockText.isNotBlank(),
                            onClick = {
                                onCreateNoteOrWorksheet(
                                    blockTitle.ifBlank { "Collegeblock-Notiz" },
                                    blockCe.ifBlank { "Ohne CE" },
                                    MaterialCategory.COLLEGEBLOCK,
                                    blockText,
                                    blockText
                                )
                                onSaveCrashDraft("")
                                blockText = ""
                            }
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (blockCe.isBlank()) "Lokal ablegen" else "Im CE-Ordner ablegen")
                        }
                    }
                }
            } else {
                item {
                    Button(
                        onClick = { pdfPickerLauncher.launch(arrayOf("application/pdf")) },
                        modifier = Modifier.fillMaxWidth().testTag("import_pdf_button")
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("PDF importieren (Dokumentauswahl)")
                    }
                }
                item {
                    NeonGlassCard {
                        Text("PDF-Einzelseiten-Ablage & Renderer", style = MaterialTheme.typography.labelMedium, color = TurquoiseNeon)
                        Spacer(Modifier.height(6.dp))
                        if (pdfs.isEmpty()) {
                            Text(
                                "Noch keine PDFs importiert (0). Wähle oben eine PDF-Datei aus, um Seiten anzuzeigen, Volltext zu durchsuchen oder einzelne Seiten abzulegen.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        pdfs.forEach { pdf ->
                            val safePage = selectedPdfPage.coerceIn(1, pdf.totalPages.coerceAtLeast(1))
                            var renderedBmp by remember(pdf.imageUri, safePage) { mutableStateOf<Bitmap?>(null) }
                            LaunchedEffect(pdf.imageUri, safePage) {
                                if (pdf.imageUri.endsWith(".pdf", ignoreCase = true)) {
                                    renderedBmp = withContext(Dispatchers.IO) {
                                        PdfReaderHelper.renderPdfPage(pdf.imageUri, safePage - 1)
                                    }
                                }
                            }
                            Text(pdf.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${pdf.chapterTitle} • Seite $safePage von ${pdf.totalPages}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(6.dp))
                            if (renderedBmp != null) {
                                Image(
                                    bitmap = renderedBmp!!.asImageBitmap(),
                                    contentDescription = "Gerenderte PDF-Seite $safePage",
                                    modifier = Modifier.fillMaxWidth().height(260.dp).clip(RoundedCornerShape(12.dp)),
                                    contentScale = ContentScale.Fit
                                )
                                Spacer(Modifier.height(8.dp))
                            } else {
                                Text(pdf.originalContent, style = MaterialTheme.typography.bodyMedium)
                                Spacer(Modifier.height(8.dp))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { selectedPdfPage = (safePage - 1).coerceAtLeast(1) }) { Text("Vorherige") }
                                OutlinedButton(onClick = { selectedPdfPage = (safePage + 1).coerceAtMost(pdf.totalPages.coerceAtLeast(1)) }) { Text("Nächste") }
                                FilledTonalButton(onClick = {
                                    onCreateNoteOrWorksheet(
                                        "${pdf.title} (S. $safePage)",
                                        pdf.ceCode,
                                        MaterialCategory.PDF,
                                        pdf.originalContent,
                                        "Einzeln gespeicherte PDF-Seite $safePage"
                                    )
                                }) {
                                    Text("Seite $safePage speichern")
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

private data class ScannedPageItem(
    val id: Long,
    val originalBitmap: Bitmap,
    val bitmap: Bitmap,
    val qualityWarning: String?,
    val signatureHash: Int,
    val isStraightened: Boolean = false
)

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun ScannerScreen(
    ceFolders: List<CeFolderEntity> = emptyList(),
    aiState: AiUiState,
    lastScanAnalysis: ScanAnalysisResult?,
    onOpenMenu: () -> Unit,
    onBack: () -> Unit,
    onRunAiScanAnalysis: (Bitmap?, String) -> Unit,
    onSaveScanBitmap: (Bitmap) -> String,
    onSaveScanToLibrary: (String, String, String, String, String, String) -> Unit,
    onClearAiState: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pages = remember { mutableStateListOf<ScannedPageItem>() }
    var docTitle by remember { mutableStateOf("") }
    var selectedCe by remember(ceFolders) {
        mutableStateOf(ceFolders.firstOrNull()?.let { "${it.ceCode} • ${it.subjectName}" } ?: "")
    }
    var ocrNotes by remember { mutableStateOf("") }
    var uncertainWords by remember { mutableStateOf("") }
    var qrDetectedLink by remember { mutableStateOf("") }
    var retakeIndex by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(lastScanAnalysis) {
        val analysis = lastScanAnalysis ?: return@LaunchedEffect
        if (analysis.title.isNotBlank()) docTitle = analysis.title
        if (analysis.suggestedCeCode.isNotBlank()) {
            val match = ceFolders.firstOrNull { it.ceCode.equals(analysis.suggestedCeCode, ignoreCase = true) }
            selectedCe = if (match != null) {
                "${match.ceCode} • ${match.subjectName}"
            } else {
                analysis.suggestedCeCode
            }
        }
        if (analysis.correctedOcrText.isNotBlank()) ocrNotes = analysis.correctedOcrText
        if (analysis.uncertainWords.isNotBlank()) uncertainWords = analysis.uncertainWords
        if (analysis.qrNotice.isNotBlank()) qrDetectedLink = analysis.qrNotice
    }

    val ocrHeadings = remember(ocrNotes) {
        ocrNotes.lines().map { it.trim() }.filter { it.length in 5..52 }.distinct().take(6)
    }

    var showDuplicateAlert by remember { mutableStateOf(false) }
    var showLiveCamera by remember { mutableStateOf(false) }
    var exportMessage by remember { mutableStateOf<String?>(null) }
    var previewZoomBitmap by remember { mutableStateOf<Bitmap?>(null) }

    fun processNewScanBitmap(bmp: Bitmap) {
        val hash = bmp.width * 31 + bmp.height + bmp.getPixel(bmp.width / 2, bmp.height / 2)
        val quickWarn = LocalOcrQrAnalyzer.evaluateQuality(bmp)
        val newItem = ScannedPageItem(System.nanoTime(), bmp, bmp, quickWarn, hash, isStraightened = false)
        val replaceIdx = retakeIndex
        if (replaceIdx != null && replaceIdx in pages.indices) {
            pages[replaceIdx] = newItem
            retakeIndex = null
            exportMessage = "Seite ${replaceIdx + 1} neu aufgenommen."
        } else {
            pages.add(newItem)
        }
        scope.launch {
            val res = LocalOcrQrAnalyzer.analyzeBitmapOffline(bmp)
            if (res.ocrText.isNotBlank()) {
                ocrNotes = if (ocrNotes.isBlank()) res.ocrText else "$ocrNotes\n\n${res.ocrText}"
            }
            if (res.qrLinks.isNotEmpty()) {
                qrDetectedLink = res.qrLinks.joinToString(" | ")
            }
            if (res.qualityWarning != null) {
                exportMessage = res.qualityWarning
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp ->
        if (bmp != null) processNewScanBitmap(bmp)
    }

    val cameraPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            showLiveCamera = true
        } else {
            exportMessage = "Kameraberechtigung verweigert. Nutze alternativ den Foto-Picker."
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            }.getOrNull()?.let { bmp ->
                processNewScanBitmap(bmp)
            }
        }
    }

    val notificationPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    if (previewZoomBitmap != null) {
        AlertDialog(
            onDismissRequest = { previewZoomBitmap = null },
            title = { Text("Seiten-Vollbildvorschau") },
            text = {
                Image(
                    bitmap = previewZoomBitmap!!.asImageBitmap(),
                    contentDescription = "Vollbildvorschau Scan",
                    modifier = Modifier.fillMaxWidth().height(340.dp).clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Fit
                )
            },
            confirmButton = { TextButton(onClick = { previewZoomBitmap = null }) { Text("Schließen") } }
        )
    }

    if (showDuplicateAlert) {
        AlertDialog(
            onDismissRequest = { showDuplicateAlert = false },
            title = { Text("Doppelte Seite im aktuellen Scan erkannt") },
            text = { Text("Mindestens zwei Seiten wirken identisch. Möchtest du dennoch speichern oder eine Seite entfernen?") },
            confirmButton = {
                Button(onClick = {
                    showDuplicateAlert = false
                    val path = pages.firstOrNull()?.let { onSaveScanBitmap(it.bitmap) } ?: ""
                    val finalTitle = docTitle.ifBlank { "Schulscan ${pages.size} S." }
                    onSaveScanToLibrary(finalTitle, selectedCe, ocrNotes, ocrNotes, uncertainWords, path)
                    postScannerNotification(context, finalTitle, selectedCe)
                    exportMessage = "Scan gespeichert. Scanner bleibt geöffnet."
                }) { Text("Trotzdem speichern") }
            },
            dismissButton = {
                TextButton(onClick = { showDuplicateAlert = false }) { Text("Prüfen") }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SectionTopBar(
            title = "\$koolZZ Scanner",
            subtitle = "Offline-Erfassung & KI-Prüfung (bleibt nach Scan geöffnet)",
            onOpenMenu = onOpenMenu,
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                NeonGlassCard {
                    Text("1. Live-Scanner (CameraX + Offline ML-Kit OCR/QR)", style = MaterialTheme.typography.labelMedium, color = TurquoiseNeon)
                    Spacer(Modifier.height(8.dp))
                    if (showLiveCamera) {
                        CameraXLiveScannerPreview(
                            onCaptured = { bmp ->
                                processNewScanBitmap(bmp)
                                showLiveCamera = false
                            },
                            onError = { err ->
                                exportMessage = err
                                showLiveCamera = false
                            }
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                    showLiveCamera = !showLiveCamera
                                } else {
                                    cameraPermLauncher.launch(Manifest.permission.CAMERA)
                                }
                            },
                            modifier = Modifier.weight(1f).testTag("scanner_camera_button")
                        ) {
                            Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (showLiveCamera) "Kamera zu" else "CameraX")
                        }
                        FilledTonalButton(
                            onClick = {
                                photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier.weight(1f).testTag("scanner_gallery_button")
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Foto-Picker")
                        }
                        OutlinedButton(
                            onClick = {
                                if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                    cameraLauncher.launch(null)
                                } else {
                                    val sample = BitmapFactory.decodeResource(context.resources, R.drawable.img_anatomy_heart_1796644912426)
                                    if (sample != null) processNewScanBitmap(sample)
                                }
                            }
                        ) {
                            Text("Schnellfoto")
                        }
                    }
                }
            }

            if (pages.isNotEmpty()) {
                item {
                    NeonGlassCard {
                        Text("2. Vorschau & Seitenreihenfolge (${pages.size} Seiten)", style = MaterialTheme.typography.labelMedium, color = TurquoiseNeon)
                        Spacer(Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            itemsIndexed(pages, key = { _, item -> item.id }) { idx, page ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, if (page.qualityWarning != null) PinkAccent else MaterialTheme.colorScheme.primary),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Column(modifier = Modifier.padding(8.dp).width(140.dp)) {
                                        Image(
                                            bitmap = page.bitmap.asImageBitmap(),
                                            contentDescription = "Gescannte Seite ${idx + 1} (Doppeltippen für Vollbild)",
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(90.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .combinedClickable(
                                                    onClick = {},
                                                    onDoubleClick = { previewZoomBitmap = page.bitmap }
                                                ),
                                            contentScale = ContentScale.Crop
                                        )
                                        Text("Seite ${idx + 1}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                                        if (page.qualityWarning != null) {
                                            Text(page.qualityWarning, style = MaterialTheme.typography.labelSmall, color = PinkAccent)
                                        }
                                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                            IconButton(
                                                enabled = idx > 0,
                                                onClick = {
                                                    val moved = pages.removeAt(idx)
                                                    pages.add(idx - 1, moved)
                                                },
                                                modifier = Modifier.size(32.dp)
                                            ) { Icon(Icons.Default.ArrowBack, contentDescription = "Links", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(16.dp)) }
                                            IconButton(
                                                enabled = idx < pages.size - 1,
                                                onClick = {
                                                    val moved = pages.removeAt(idx)
                                                    pages.add(idx + 1, moved)
                                                },
                                                modifier = Modifier.size(32.dp)
                                            ) { Icon(Icons.Default.ArrowForward, contentDescription = "Rechts", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(16.dp)) }
                                            IconButton(
                                                onClick = { pages.removeAt(idx) },
                                                modifier = Modifier.size(32.dp)
                                            ) { Icon(Icons.Default.Delete, contentDescription = "Entfernen", tint = PinkAccent, modifier = Modifier.size(16.dp)) }
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                                            TextButton(
                                                onClick = { retakeIndex = idx; showLiveCamera = true },
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(if (retakeIndex == idx) "Aktiv" else "Neu")
                                            }
                                            TextButton(
                                                onClick = {
                                                    if (page.isStraightened) {
                                                        pages[idx] = page.copy(
                                                            bitmap = page.originalBitmap,
                                                            isStraightened = false
                                                        )
                                                        exportMessage = "Seite ${idx + 1}: Original wiederhergestellt."
                                                    } else {
                                                        scope.launch {
                                                            val warped = withContext(Dispatchers.Default) {
                                                                DocumentPerspectiveHelper.straightenDocumentBitmap(page.originalBitmap)
                                                            }
                                                            if (idx in pages.indices) {
                                                                pages[idx] = page.copy(
                                                                    bitmap = warped.straightenedBitmap,
                                                                    isStraightened = warped.quad.wasAdjusted
                                                                )
                                                                exportMessage = if (warped.quad.wasAdjusted) {
                                                                    "Seite ${idx + 1} begradigt (Konfidenz ${warped.quad.confidencePercent}%)."
                                                                } else {
                                                                    "Seite ${idx + 1} bereits optimal ausgerichtet."
                                                                }
                                                            }
                                                        }
                                                    }
                                                },
                                                modifier = Modifier.weight(1f).testTag("scanner_straighten_page_$idx")
                                            ) {
                                                Text(if (page.isStraightened) "Original" else "Entzerren")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = { onRunAiScanAnalysis(pages.firstOrNull()?.bitmap, ocrNotes) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("KI-OCR & CE-Zuordnung prüfen")
                        }
                    }
                }
            }

            if (aiState !is AiUiState.Idle) {
                item { AiOutputBannerCard(aiState = aiState, onDismiss = onClearAiState) }
            }

            if (qrDetectedLink.isNotBlank()) {
                item {
                    NeonGlassCard(accentColor = VioletAccent) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.QrCode2, contentDescription = null, tint = VioletAccent)
                                Spacer(Modifier.width(8.dp))
                                Text("QR (nicht im Dok. gespeichert): $qrDetectedLink", style = MaterialTheme.typography.bodyMedium)
                            }
                            OutlinedButton(onClick = {
                                val firstTarget = qrDetectedLink.substringBefore(" | ").trim()
                                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(firstTarget))) }
                            }) { Text("Öffnen") }
                        }
                    }
                }
            }

            if (ocrHeadings.isNotEmpty()) {
                item {
                    NeonGlassCard {
                        Text("Erkannte Überschriften (Tippen übernimmt Titel):", style = MaterialTheme.typography.labelSmall, color = VioletAccent)
                        Spacer(Modifier.height(4.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            ocrHeadings.forEach { heading ->
                                FilterChip(
                                    selected = docTitle == heading,
                                    onClick = { docTitle = heading },
                                    label = { Text(heading.take(28)) }
                                )
                            }
                        }
                    }
                }
            }

            item {
                NeonGlassCard {
                    Text("3. Dokumentdetails & Zuordnung", style = MaterialTheme.typography.labelMedium, color = TurquoiseNeon)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = docTitle,
                        onValueChange = { docTitle = it },
                        label = { Text("Dokumentname") },
                        placeholder = { Text("z. B. Arbeitsblatt") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("Eigene Mappe / CE-Zuordnung (erst nach Mappen-Erstellung):", style = MaterialTheme.typography.labelSmall)
                    if (ceFolders.isNotEmpty()) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            ceFolders.forEach { folder ->
                                val label = "${folder.ceCode} • ${folder.subjectName}"
                                FilterChip(
                                    selected = selectedCe == label,
                                    onClick = { selectedCe = label },
                                    label = { Text(folder.ceCode) }
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                    }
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
                        value = ocrNotes,
                        onValueChange = { ocrNotes = it },
                        label = { Text("Korrigierter OCR-Text (Original bleibt unverändert)") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (uncertainWords.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text("Unsichere Fachbegriffe prüfen: $uncertainWords", style = MaterialTheme.typography.labelSmall, color = PinkAccent)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                if (Build.VERSION.SDK_INT >= 33 &&
                                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                ) {
                                    notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                                val hasDupes = pages.map { it.signatureHash }.distinct().size < pages.size
                                val finalCe = selectedCe.trim().ifBlank { "Ohne CE" }
                                if (hasDupes) {
                                    showDuplicateAlert = true
                                } else {
                                    val savedPath = pages.firstOrNull()?.let { onSaveScanBitmap(it.bitmap) }.orEmpty()
                                    val finalTitle = docTitle.ifBlank { "Schulscan (${pages.size} S.)" }
                                    onSaveScanToLibrary(finalTitle, finalCe, ocrNotes, ocrNotes, uncertainWords, savedPath)
                                    postScannerNotification(context, finalTitle, finalCe)
                                    exportMessage = "Lokal gespeichert & Benachrichtigung gesendet. Scanner bleibt geöffnet."
                                }
                            },
                            modifier = Modifier.weight(1f).testTag("scanner_save_button")
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Speichern")
                        }
                        OutlinedButton(
                            onClick = {
                                val file = exportScanPdf(context, docTitle, ocrNotes, pages.map { it.bitmap })
                                if (file != null) {
                                    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "application/pdf"
                                        putExtra(Intent.EXTRA_STREAM, uri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Scan als PDF exportieren"))
                                }
                            }
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("PDF")
                        }
                    }
                    if (exportMessage != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(exportMessage!!, style = MaterialTheme.typography.bodyMedium, color = LocalSkoolzzColors.current.success)
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

private fun exportScanPdf(context: Context, title: String, text: String, bitmaps: List<Bitmap>): File? {
    return runCatching {
        val dir = File(context.filesDir, "exports").apply { mkdirs() }
        val file = File(dir, "skoolzz_scan_${System.currentTimeMillis()}.pdf")
        val doc = PdfDocument()
        val safeTitle = title.ifBlank { "Schulscan" }
        val pageOneInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val p1 = doc.startPage(pageOneInfo)
        val c1: Canvas = p1.canvas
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
            val pInfo = PdfDocument.PageInfo.Builder(595, 842, idx + 2).create()
            val page = doc.startPage(pInfo)
            val canvas = page.canvas
            canvas.drawText("$safeTitle • Seite ${idx + 2}", 40f, 45f, titlePaint)
            val scaled = Bitmap.createScaledBitmap(bmp, 515, 720, true)
            canvas.drawBitmap(scaled, 40f, 70f, null)
            doc.finishPage(page)
        }
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        file
    }.getOrNull()
}

private fun postScannerNotification(context: Context, docTitle: String, ceCode: String) {
    val channelId = "skoolzz_scanner_channel"
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val ch = NotificationChannel(channelId, "Scanner & Lernhinweise", NotificationManager.IMPORTANCE_LOW)
        manager.createNotificationChannel(ch)
    }
    if (Build.VERSION.SDK_INT >= 33 &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
    ) {
        return
    }
    val openIntent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra("OPEN_LATEST_SCAN", true)
    }
    val pending = PendingIntent.getActivity(
        context,
        101,
        openIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    val notification = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(R.mipmap.ic_launcher)
        .setContentTitle("$docTitle ($ceCode)")
        .setContentText("Scan verschlüsselt lokal gespeichert • Tippen zum Öffnen")
        .addAction(0, "In \$koolZZ HS öffnen", pending)
        .setContentIntent(pending)
        .setAutoCancel(false)
        .build()

    runCatching { NotificationManagerCompat.from(context).notify(2026, notification) }
}
