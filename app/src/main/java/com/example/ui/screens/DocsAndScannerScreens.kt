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

import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import com.example.ui.components.AiAttachmentBar
import com.example.ui.components.AnimatedLinedCollegeblock
import com.example.ui.components.PillSegmentedTabs
import com.example.ui.components.Skoolzz3DBadgePill
import com.example.ui.components.Skoolzz3DIconBadgeTile
import com.example.ui.components.Skoolzz3DPrimaryButton
import com.example.ui.components.Skoolzz3DSecondaryButton
import com.example.ui.components.Skoolzz3DTextField
import com.example.ui.components.Skoolzz3DUnderglowCard
import com.example.util.AiAttachmentItem
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.LightOutlineVariant
import com.example.ui.theme.LightSurfaceLow
import com.example.ui.theme.SlateBevelShadow
import com.example.ui.theme.TurquoiseGlow
import com.example.ui.theme.WarningAmber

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
    onAiExtractToCollegeblock: (String, String, String, List<AiAttachmentItem>, (String) -> Unit) -> Unit = { _, _, _, _, _ -> },
    onAiSummarizePdf: (LearningMaterialEntity) -> Unit = {},
    onNavigateToScanner: () -> Unit = {},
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
    var blockAttachments by remember { mutableStateOf<List<AiAttachmentItem>>(emptyList()) }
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
        val ext = LocalSkoolzzColors.current
        SectionTopBar(
            title = "PDFs, Docs & Collegeblock",
            subtitle = "Autosave & Absturzwiederherstellung aktiv",
            eyebrowColor = TurquoiseNeon,
            onOpenMenu = onOpenMenu,
            onBack = onBack,
            trailingAction = {
                Skoolzz3DBadgePill("Autosave aktiv")
            }
        )

        PillSegmentedTabs(
            tabs = listOf("Arbeitsblätter", "Collegeblock", "PDFs"),
            selectedIndex = selectedTab,
            onSelect = { selectedTab = it }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { Spacer(Modifier.height(4.dp)) }

            if (selectedTab == 0) {
                if (aiState !is AiUiState.Idle) {
                    item { AiOutputBannerCard(aiState = aiState, onDismiss = onClearAiState) }
                }

                // Side-by-side 2-column grid matching pdfs_docs_collegeblock_hell_freundlich.html (7:5 ratio)
                item {
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val twoCols = maxWidth >= 540.dp
                        val anatomyCard: @Composable (Modifier) -> Unit = { mod ->
                            Skoolzz3DUnderglowCard(
                                modifier = mod,
                                glowColor = TurquoiseGlow,
                                containerColor = if (ext.isDark) ext.glassSurface else LightSurfaceLow.copy(alpha = 0.88f),
                                cornerRadius = 18.dp,
                                elevation = 14.dp
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                                        Text(
                                            "INTERAKTIVE GRAFIK",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TurquoiseNeon,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            "Anatomische Abbildung (Doppeltippen für KI-Erklärung)",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Skoolzz3DIconBadgeTile(
                                        icon = Icons.Default.Psychology,
                                        iconTint = TurquoiseNeon,
                                        glowColor = TurquoiseGlow,
                                        size = 40.dp,
                                        cornerRadius = 12.dp,
                                        iconSize = 20.dp
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                HorizontalDivider(color = LightOutlineVariant.copy(alpha = 0.45f))
                                Spacer(Modifier.height(12.dp))
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (ext.isDark) MaterialTheme.colorScheme.surfaceVariant else Color.White,
                                    border = BorderStroke(1.5.dp, LightOutlineVariant.copy(alpha = 0.72f)),
                                    modifier = Modifier.shadow(6.dp, RoundedCornerShape(14.dp), ambientColor = TurquoiseGlow.copy(alpha = 0.35f), spotColor = SlateBevelShadow)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_anatomy_heart_1796644912426),
                                        contentDescription = "Anatomische Herz-Kreislauf-Abbildung",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(214.dp)
                                            .padding(6.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .combinedClickable(
                                                onClick = {},
                                                onDoubleClick = onDoubleTapAnatomyImage
                                            )
                                            .testTag("anatomy_double_tap_image"),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                        }

                        val worksheetCard: @Composable (Modifier) -> Unit = { mod ->
                            val ws = selectedWorksheet
                            if (ws == null) {
                                Skoolzz3DUnderglowCard(
                                    modifier = mod,
                                    glowColor = CobaltContainer,
                                    containerColor = if (ext.isDark) ext.glassSurface else LightSurfaceLow.copy(alpha = 0.88f),
                                    cornerRadius = 18.dp,
                                    elevation = 14.dp
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp, horizontal = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Skoolzz3DIconBadgeTile(
                                            icon = Icons.Default.Description,
                                            iconTint = CobaltPrimary,
                                            glowColor = CobaltContainer,
                                            size = 48.dp,
                                            cornerRadius = 16.dp,
                                            iconSize = 24.dp
                                        )
                                        Text(
                                            "Noch keine Arbeitsblätter oder Scans (0)",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            "Scanne ein Arbeitsblatt im \$koolZZ Scanner oder erstelle eine neue Collegeblock-Seite.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                        Skoolzz3DPrimaryButton(onClick = onNavigateToScanner) {
                                            Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Zum Scanner", color = Color.White, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            } else {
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
                                Skoolzz3DUnderglowCard(
                                    modifier = mod,
                                    glowColor = PinkAccent,
                                    containerColor = if (ext.isDark) ext.glassSurface else LightSurfaceLow.copy(alpha = 0.88f),
                                    cornerRadius = 18.dp,
                                    elevation = 14.dp
                                ) {
                                    Text("Original & digitale Lösung (${ws.ceCode})", style = MaterialTheme.typography.labelMedium, color = TurquoiseNeon, fontWeight = FontWeight.Bold)
                                    Text(ws.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    if (decryptedScanBmp != null) {
                                        Spacer(Modifier.height(6.dp))
                                        Image(
                                            bitmap = decryptedScanBmp!!.asImageBitmap(),
                                            contentDescription = "Verschlüsselt gespeichertes Scan-Bild",
                                            modifier = Modifier.fillMaxWidth().height(110.dp).clip(RoundedCornerShape(10.dp)),
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(ws.originalContent, style = MaterialTheme.typography.bodySmall, maxLines = 4)
                                    Spacer(Modifier.height(8.dp))
                                    Skoolzz3DTextField(
                                        value = digitalSolution,
                                        onValueChange = {
                                            digitalSolution = it
                                            onUpdateMaterial(ws, it)
                                        },
                                        label = "Digitale Lösung (Autosave)",
                                        singleLine = false,
                                        minLines = 3,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Skoolzz3DSecondaryButton(onClick = { onOpenMiniWindow(ws) }) {
                                        Icon(Icons.Default.OpenInNew, contentDescription = null, tint = CobaltPrimary, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Mini-Fenster", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        if (twoCols) {
                            Row(
                                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                anatomyCard(Modifier.weight(0.58f).fillMaxHeight())
                                worksheetCard(Modifier.weight(0.42f).fillMaxHeight())
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                anatomyCard(Modifier.fillMaxWidth())
                                worksheetCard(Modifier.fillMaxWidth())
                            }
                        }
                    }
                }
            } else if (selectedTab == 1) {
                if (aiState !is AiUiState.Idle) {
                    item { AiOutputBannerCard(aiState = aiState, onDismiss = onClearAiState) }
                }
                item {
                    Skoolzz3DUnderglowCard(
                        glowColor = TurquoiseGlow,
                        containerColor = if (ext.isDark) ext.glassSurface else LightSurfaceLow.copy(alpha = 0.88f),
                        cornerRadius = 18.dp,
                        elevation = 14.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(
                                    "Collegeblock • Neue Mitschrift (PFA 26.27b)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Skoolzz3DBadgePill("Autosave")
                        }
                        Spacer(Modifier.height(10.dp))
                        Skoolzz3DTextField(
                            value = blockTitle,
                            onValueChange = { blockTitle = it },
                            label = "Thema / Überschrift",
                            placeholder = "z. B. Mitschrift Pflegepraxis",
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(10.dp))
                        AiAttachmentBar(
                            attachments = blockAttachments,
                            onAddAttachment = { blockAttachments = blockAttachments + it },
                            onRemoveAttachment = { id -> blockAttachments = blockAttachments.filterNot { it.id == id } },
                            title = "Foto, Tafelbild oder Datei anhängen (KI liest aus)"
                        )
                        Spacer(Modifier.height(10.dp))
                        AnimatedLinedCollegeblock(
                            text = blockText,
                            onTextChange = {
                                blockText = it
                                onSaveCrashDraft(it)
                            },
                            onAiTranscribeInk = { inkBmp ->
                                onAiExtractToCollegeblock(
                                    blockTitle.ifBlank { "Handschrift-Mitschrift" },
                                    blockCe.ifBlank { "Ohne CE" },
                                    blockText,
                                    listOf(
                                        AiAttachmentItem(
                                            displayName = "Handschrift-Seite.png",
                                            mimeType = "image/png",
                                            bitmap = inkBmp
                                        )
                                    )
                                ) { extractedNote ->
                                    val updated = if (blockText.isBlank()) extractedNote else "$blockText\n\n$extractedNote"
                                    blockText = updated
                                    onSaveCrashDraft(updated)
                                }
                            }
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
                        Spacer(Modifier.height(12.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Skoolzz3DSecondaryButton(
                                enabled = blockAttachments.isNotEmpty() || blockText.isNotBlank(),
                                onClick = {
                                    onAiExtractToCollegeblock(
                                        blockTitle,
                                        blockCe.ifBlank { "Ohne CE" },
                                        blockText,
                                        blockAttachments
                                    ) { extractedNote ->
                                        val updated = if (blockText.isBlank()) extractedNote else "$blockText\n\n$extractedNote"
                                        blockText = updated
                                        onSaveCrashDraft(updated)
                                    }
                                },
                                modifier = Modifier.testTag("collegeblock_ai_extract_button")
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = CobaltPrimary, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Per KI auslesen & einfügen", fontWeight = FontWeight.Bold)
                            }
                            Skoolzz3DPrimaryButton(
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
                                Icon(Icons.Default.Save, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (blockCe.isBlank()) "Lokal ablegen" else "Im CE-Ordner ablegen", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                if (aiState !is AiUiState.Idle) {
                    item { AiOutputBannerCard(aiState = aiState, onDismiss = onClearAiState) }
                }
                item {
                    Skoolzz3DPrimaryButton(
                        onClick = { pdfPickerLauncher.launch(arrayOf("application/pdf")) },
                        modifier = Modifier.fillMaxWidth().testTag("import_pdf_button")
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("PDF importieren (Dokumentauswahl)", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                item {
                    Skoolzz3DUnderglowCard(
                        glowColor = CobaltContainer,
                        containerColor = if (ext.isDark) ext.glassSurface else LightSurfaceLow.copy(alpha = 0.88f),
                        cornerRadius = 18.dp,
                        elevation = 14.dp
                    ) {
                        Text("PDF-Einzelseiten-Ablage & Renderer", style = MaterialTheme.typography.labelMedium, color = TurquoiseNeon, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        if (pdfs.isEmpty()) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Skoolzz3DIconBadgeTile(
                                    icon = Icons.Default.PictureAsPdf,
                                    iconTint = AmberTertiary,
                                    glowColor = WarningAmber,
                                    size = 48.dp,
                                    cornerRadius = 16.dp,
                                    iconSize = 24.dp
                                )
                                Text("Noch keine PDF-Dokumente (0)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    "Wähle oben eine PDF-Datei aus, um Seiten anzuzeigen, Volltext zu durchsuchen oder einzelne Seiten abzulegen.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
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
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Skoolzz3DSecondaryButton(onClick = { selectedPdfPage = (safePage - 1).coerceAtLeast(1) }) { Text("Vorherige", fontWeight = FontWeight.Bold) }
                                Skoolzz3DSecondaryButton(onClick = { selectedPdfPage = (safePage + 1).coerceAtMost(pdf.totalPages.coerceAtLeast(1)) }) { Text("Nächste", fontWeight = FontWeight.Bold) }
                                Skoolzz3DSecondaryButton(onClick = { onAiSummarizePdf(pdf) }) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = CobaltPrimary, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Per KI auslesen", fontWeight = FontWeight.Bold)
                                }
                                Skoolzz3DPrimaryButton(onClick = {
                                    onCreateNoteOrWorksheet(
                                        "${pdf.title} (S. $safePage)",
                                        pdf.ceCode,
                                        MaterialCategory.PDF,
                                        pdf.originalContent,
                                        "Einzeln gespeicherte PDF-Seite $safePage"
                                    )
                                }) {
                                    Text("Seite $safePage speichern", color = Color.White, fontWeight = FontWeight.Bold)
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
        val ext = LocalSkoolzzColors.current
        SectionTopBar(
            title = "\$koolZZ Scanner",
            subtitle = "Offline-Erfassung & KI-Prüfung (bleibt nach Scan geöffnet)",
            eyebrowColor = CobaltPrimary,
            onOpenMenu = onOpenMenu,
            onBack = onBack,
            trailingAction = {
                Skoolzz3DBadgePill("Offline ML-Kit bereit")
            }
        )

        val captureCard: @Composable (Modifier) -> Unit = { mod ->
            Column(modifier = mod, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Skoolzz3DUnderglowCard(
                    glowColor = TurquoiseGlow,
                    containerColor = if (ext.isDark) ext.glassSurface else LightSurfaceLow.copy(alpha = 0.88f),
                    cornerRadius = 18.dp,
                    elevation = 14.dp
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Skoolzz3DIconBadgeTile(
                            icon = Icons.Default.PhotoCamera,
                            iconTint = TurquoiseNeon,
                            glowColor = TurquoiseGlow,
                            size = 40.dp,
                            cornerRadius = 12.dp,
                            iconSize = 20.dp
                        )
                        Column {
                            Text("SCHRITT 1", style = MaterialTheme.typography.labelSmall, color = TurquoiseNeon, fontWeight = FontWeight.Bold)
                            Text("1. Live-Scanner (CameraX + Offline ML-Kit OCR/QR)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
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
                        Spacer(Modifier.height(12.dp))
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(186.dp)
                                .shadow(4.dp, RoundedCornerShape(14.dp), ambientColor = CobaltContainer.copy(alpha = 0.25f), spotColor = SlateBevelShadow)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (ext.isDark) MaterialTheme.colorScheme.surfaceVariant else Color(0xF5FFFFFF)),
                            contentAlignment = Alignment.Center
                        ) {
                            val strokeColor = CobaltContainer.copy(alpha = 0.55f)
                            ComposeCanvas(modifier = Modifier.fillMaxSize()) {
                                drawRoundRect(
                                    color = strokeColor,
                                    cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                                    style = Stroke(
                                        width = 1.8.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                                    )
                                )
                            }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Skoolzz3DIconBadgeTile(
                                    icon = Icons.Default.CenterFocusStrong,
                                    iconTint = CobaltPrimary,
                                    glowColor = CobaltContainer,
                                    size = 48.dp,
                                    cornerRadius = 16.dp,
                                    iconSize = 24.dp
                                )
                                Text(
                                    "Arbeitsblatt, Tafelbild oder QR-Code vor die Kamera halten oder Datei importieren.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Skoolzz3DPrimaryButton(
                            onClick = {
                                if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                    showLiveCamera = !showLiveCamera
                                } else {
                                    cameraPermLauncher.launch(Manifest.permission.CAMERA)
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 9.dp),
                            modifier = Modifier.weight(1f).testTag("scanner_camera_button")
                        ) {
                            Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (showLiveCamera) "Kamera zu" else "CameraX", color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                        Skoolzz3DSecondaryButton(
                            onClick = {
                                photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 9.dp),
                            modifier = Modifier.weight(1f).testTag("scanner_gallery_button")
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = CobaltPrimary, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Foto-Picker", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                        Skoolzz3DSecondaryButton(
                            onClick = {
                                if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                    cameraLauncher.launch(null)
                                } else {
                                    val sample = BitmapFactory.decodeResource(context.resources, R.drawable.img_anatomy_heart_1796644912426)
                                    if (sample != null) processNewScanBitmap(sample)
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 9.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Schnellfoto", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (pages.isNotEmpty()) {
                    Skoolzz3DUnderglowCard(glowColor = CobaltContainer, cornerRadius = 18.dp) {
                        Text("2. Vorschau & Seitenreihenfolge (${pages.size} Seiten)", style = MaterialTheme.typography.labelMedium, color = TurquoiseNeon, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            itemsIndexed(pages, key = { _, item -> item.id }) { idx, page ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.5.dp, if (page.qualityWarning != null) PinkAccent else CobaltPrimary),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shadowElevation = 6.dp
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
                        Spacer(Modifier.height(10.dp))
                        Skoolzz3DPrimaryButton(
                            onClick = { onRunAiScanAnalysis(pages.firstOrNull()?.bitmap, ocrNotes) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("KI-OCR & CE-Zuordnung prüfen", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        val detailsCard: @Composable (Modifier) -> Unit = { mod ->
            Column(modifier = mod, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (aiState !is AiUiState.Idle) {
                    AiOutputBannerCard(aiState = aiState, onDismiss = onClearAiState)
                }

                if (qrDetectedLink.isNotBlank()) {
                    Skoolzz3DUnderglowCard(glowColor = CobaltContainer, cornerRadius = 18.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.QrCode2, contentDescription = null, tint = CobaltPrimary)
                                Spacer(Modifier.width(8.dp))
                                Text("QR (nicht im Dok. gespeichert): $qrDetectedLink", style = MaterialTheme.typography.bodyMedium)
                            }
                            Skoolzz3DSecondaryButton(onClick = {
                                val firstTarget = qrDetectedLink.substringBefore(" | ").trim()
                                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(firstTarget))) }
                            }) { Text("Öffnen", fontWeight = FontWeight.Bold) }
                        }
                    }
                }

                if (ocrHeadings.isNotEmpty()) {
                    Skoolzz3DUnderglowCard(glowColor = CobaltContainer, cornerRadius = 18.dp) {
                        Text("Erkannte Überschriften (Tippen übernimmt Titel):", style = MaterialTheme.typography.labelSmall, color = CobaltPrimary, fontWeight = FontWeight.Bold)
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

                Skoolzz3DUnderglowCard(
                    glowColor = WarningAmber,
                    containerColor = if (ext.isDark) ext.glassSurface else LightSurfaceLow.copy(alpha = 0.88f),
                    cornerRadius = 18.dp,
                    elevation = 14.dp
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Skoolzz3DIconBadgeTile(
                            icon = Icons.Default.FactCheck,
                            iconTint = AmberTertiary,
                            glowColor = WarningAmber,
                            size = 40.dp,
                            cornerRadius = 12.dp,
                            iconSize = 20.dp
                        )
                        Column {
                            Text("SCHRITT 3", style = MaterialTheme.typography.labelSmall, color = AmberTertiary, fontWeight = FontWeight.Bold)
                            Text("3. Dokumentdetails & Zuordnung", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Skoolzz3DTextField(
                            value = docTitle,
                            onValueChange = { docTitle = it },
                            label = "Dokumentname",
                            placeholder = "z. B. Arbeitsblatt",
                            modifier = Modifier.weight(1f)
                        )
                        Skoolzz3DTextField(
                            value = selectedCe,
                            onValueChange = { selectedCe = it },
                            label = "CE / Mappe (optional)",
                            placeholder = "eigene Mappe",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (ceFolders.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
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
                    }
                    Spacer(Modifier.height(10.dp))
                    Skoolzz3DTextField(
                        value = ocrNotes,
                        onValueChange = { ocrNotes = it },
                        label = "Korrigierter OCR-Text (Original bleibt unverändert)",
                        placeholder = "Erkannter Text erscheint hier zur Prüfung und KI-Korrektur...",
                        singleLine = false,
                        minLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (uncertainWords.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text("Unsichere Fachbegriffe prüfen: $uncertainWords", style = MaterialTheme.typography.labelSmall, color = PinkAccent)
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                        Skoolzz3DSecondaryButton(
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
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = AmberTertiary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("PDF", fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(10.dp))
                        Skoolzz3DPrimaryButton(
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
                            modifier = Modifier.testTag("scanner_save_button")
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Speichern", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (exportMessage != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(exportMessage!!, style = MaterialTheme.typography.bodyMedium, color = LocalSkoolzzColors.current.success)
                    }
                }
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 10.dp)) {
            val splitColumns = maxWidth >= 560.dp
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (splitColumns) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            captureCard(Modifier.weight(0.43f))
                            detailsCard(Modifier.weight(0.57f))
                        }
                    }
                } else {
                    item { captureCard(Modifier.fillMaxWidth()) }
                    item { detailsCard(Modifier.fillMaxWidth()) }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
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
