package com.example.ui.screens

import android.Manifest
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CeFolderEntity
import com.example.data.local.GlossaryEntryEntity
import com.example.data.local.HomeworkEntity
import com.example.data.local.LearningMaterialEntity
import com.example.ui.AiUiState
import com.example.ui.components.AiAttachmentBar
import com.example.ui.components.NeonGlassCard
import com.example.util.AiAttachmentItem
import com.example.ui.theme.LocalSkoolzzColors
import com.example.ui.theme.PinkAccent
import com.example.ui.theme.TurquoiseNeon
import com.example.ui.theme.VioletAccent
import com.example.util.HomeworkCalendarSyncHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FolderOff
import androidx.compose.material.icons.filled.Sanitizer
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.draw.shadow
import com.example.ui.components.PillSegmentedTabs
import com.example.ui.components.Skoolzz3DBadgePill
import com.example.ui.components.Skoolzz3DIconBadgeTile
import com.example.ui.components.Skoolzz3DPrimaryButton
import com.example.ui.components.Skoolzz3DSecondaryButton
import com.example.ui.components.Skoolzz3DTextField
import com.example.ui.components.Skoolzz3DUnderglowCard
import com.example.ui.theme.AlataFamily
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.LightOutlineVariant
import com.example.ui.theme.LightSurfaceLow
import com.example.ui.theme.SlateBevelShadow
import com.example.ui.theme.SourceCodeProFamily
import com.example.ui.theme.TurquoiseContainer
import com.example.ui.theme.TurquoiseDim
import com.example.ui.theme.TurquoiseGlow
import com.example.ui.theme.WarningAmber

@Composable
fun SectionTopBar(
    title: String,
    subtitle: String,
    onOpenMenu: () -> Unit,
    onBack: () -> Unit,
    eyebrowColor: Color = AmberTertiary,
    trailingAction: @Composable () -> Unit = {}
) {
    val ext = LocalSkoolzzColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(top = 14.dp, bottom = 6.dp)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val compact = maxWidth < 680.dp
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (compact) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (ext.isDark) ext.glassSurface else Color.White,
                        border = BorderStroke(1.6.dp, if (ext.isDark) ext.neonBorder.copy(alpha = 0.55f) else LightOutlineVariant.copy(alpha = 0.85f)),
                        modifier = Modifier.shadow(
                            elevation = 6.dp,
                            shape = RoundedCornerShape(12.dp),
                            ambientColor = CobaltContainer,
                            spotColor = SlateBevelShadow
                        )
                    ) {
                        IconButton(onClick = onOpenMenu, modifier = Modifier.size(38.dp)) {
                            Icon(Icons.Default.Menu, contentDescription = "Menü öffnen", tint = CobaltPrimary, modifier = Modifier.size(18.dp))
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (ext.isDark) ext.glassSurface else Color.White,
                    border = BorderStroke(1.6.dp, if (ext.isDark) ext.neonBorder.copy(alpha = 0.55f) else LightOutlineVariant.copy(alpha = 0.85f)),
                    modifier = Modifier.shadow(
                        elevation = 6.dp,
                        shape = RoundedCornerShape(12.dp),
                        ambientColor = CobaltContainer,
                        spotColor = SlateBevelShadow
                    )
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Zurück", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = subtitle.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = eyebrowColor,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineMedium,
                        fontFamily = AlataFamily,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                trailingAction()
            }
        }
        Spacer(Modifier.height(10.dp))
        HorizontalDivider(color = LightOutlineVariant.copy(alpha = 0.48f))
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun CeLernordnerScreen(
    materials: List<LearningMaterialEntity>,
    homework: List<HomeworkEntity>,
    glossary: List<GlossaryEntryEntity>,
    ceFolders: List<CeFolderEntity> = emptyList(),
    maxBookPages: Int = FachbuchCatalog.DEFAULT_TOTAL_PAGES,
    tutorialStep: Int,
    highlightedMaterialId: Long?,
    aiState: AiUiState,
    onOpenMenu: () -> Unit,
    onBack: () -> Unit,
    onAdvanceTutorial: (Int) -> Unit,
    onCreateCeFolder: (String, String, String, Int, Int, String) -> Unit = { _, _, _, _, _, _ -> },
    onToggleFavorite: (LearningMaterialEntity) -> Unit,
    onTogglePackage: (LearningMaterialEntity) -> Unit,
    onSummarizePackage: (String, List<LearningMaterialEntity>, List<AiAttachmentItem>) -> Unit,
    onCompleteHomework: (HomeworkEntity) -> Unit,
    onAddHomework: (String, String, String, Int) -> Unit,
    onAiExtractHomework: (String, String, List<AiAttachmentItem>) -> Unit = { _, _, _ -> },
    onDoubleTapGlossary: (GlossaryEntryEntity) -> Unit,
    onOpenMiniWindow: (LearningMaterialEntity) -> Unit,
    onClearAiState: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val folderLabels = remember(ceFolders) {
        listOf("Alle") + ceFolders.map { "${it.ceCode} • ${it.subjectName}" }.distinct()
    }
    var selectedCe by remember(folderLabels) { mutableStateOf(folderLabels.first()) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddHomeworkDialog by remember { mutableStateOf(false) }
    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var calendarSyncStatus by remember { mutableStateOf<String?>(null) }
    var packageAttachments by remember { mutableStateOf<List<AiAttachmentItem>>(emptyList()) }
    var homeworkAttachments by remember { mutableStateOf<List<AiAttachmentItem>>(emptyList()) }
    var homeworkAiRawText by remember { mutableStateOf("") }

    val calendarPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.READ_CALENDAR] == true &&
            grants[Manifest.permission.WRITE_CALENDAR] == true
        if (granted) {
            scope.launch {
                val res = withContext(Dispatchers.IO) {
                    HomeworkCalendarSyncHelper.syncHomeworkWithDeviceGoogleCalendar(context, homework)
                }
                calendarSyncStatus = res.message
            }
        } else {
            calendarSyncStatus = "Kalenderberechtigung verweigert – tippe direkt auf das Kalender-Symbol pro Aufgabe."
        }
    }

    val tutorialSteps = listOf(
        "Schritt 1: Erstelle dein erstes Fach bzw. deine erste Mappe und teile ihr ein CE samt Fachbuch-Seitenbereich zu.",
        "Schritt 2: Markiere Dokumente als Lernpaket-Baustein oder Favorit.",
        "Schritt 3: Tippe auf „Lernpaket KI-Zusammenfassung“, um Quellen gemeinsam zusammenzufassen.",
        "Schritt 4: Im Glossar liefert Doppeltippen auf einen Begriff eine vertiefte Pflege-Erklärung."
    )

    if (showCreateFolderDialog) {
        var subjectInput by remember { mutableStateOf("") }
        var ceInput by remember { mutableStateOf("") }
        var chapterInput by remember { mutableStateOf("") }
        var startPageInput by remember { mutableStateOf("9") }
        var endPageInput by remember { mutableStateOf("72") }
        var notesInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateFolderDialog = false },
            title = { Text("Fach / Mappe erstellen") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Lege Fach, CE und Seitenbereich im Fachbuch fest. Beim Klick auf „Erstellen“ wird dieses Kapitel dem Fachbuch zugeteilt.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Skoolzz3DTextField(
                        value = subjectInput,
                        onValueChange = { subjectInput = it },
                        label = "Fach / Mappe",
                        placeholder = "z. B. Hygiene",
                        modifier = Modifier.fillMaxWidth()
                    )
                    Skoolzz3DTextField(
                        value = ceInput,
                        onValueChange = { ceInput = it },
                        label = "CE-Bezeichnung",
                        placeholder = "z. B. CE 01",
                        modifier = Modifier.fillMaxWidth()
                    )
                    Skoolzz3DTextField(
                        value = chapterInput,
                        onValueChange = { chapterInput = it },
                        label = "Kapitelname im Fachbuch (optional)",
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Skoolzz3DTextField(
                            value = startPageInput,
                            onValueChange = { startPageInput = it.filter(Char::isDigit).take(4) },
                            label = "Buchseite ab",
                            modifier = Modifier.weight(1f)
                        )
                        Skoolzz3DTextField(
                            value = endPageInput,
                            onValueChange = { endPageInput = it.filter(Char::isDigit).take(4) },
                            label = "Buchseite bis",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Skoolzz3DTextField(
                        value = notesInput,
                        onValueChange = { notesInput = it },
                        label = "Mappen-Notiz / Lernfokus (optional)",
                        singleLine = false,
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Skoolzz3DPrimaryButton(
                    enabled = subjectInput.isNotBlank() && ceInput.isNotBlank(),
                    onClick = {
                        val sp = (startPageInput.toIntOrNull() ?: 1).coerceIn(1, maxBookPages)
                        val ep = (endPageInput.toIntOrNull() ?: sp).coerceIn(sp, maxBookPages)
                        onCreateCeFolder(subjectInput, ceInput, chapterInput, sp, ep, notesInput)
                        selectedCe = "${ceInput.trim()} • ${subjectInput.trim()}"
                        showCreateFolderDialog = false
                    },
                    modifier = Modifier.testTag("confirm_create_ce_folder")
                ) { Text("Erstellen", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showCreateFolderDialog = false }) { Text("Abbrechen") } }
        )
    }

    if (showAddHomeworkDialog) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var ce by remember { mutableStateOf(ceFolders.firstOrNull()?.let { "${it.ceCode} • ${it.subjectName}" } ?: "") }
        AlertDialog(
            onDismissRequest = { showAddHomeworkDialog = false },
            title = { Text("Neue Hausaufgabe (PFA 26.27b)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Skoolzz3DTextField(value = title, onValueChange = { title = it }, label = "Aufgabe")
                    Skoolzz3DTextField(value = ce, onValueChange = { ce = it }, label = "CE-Bereich / Mappe", placeholder = "z. B. CE 01")
                    Skoolzz3DTextField(value = desc, onValueChange = { desc = it }, label = "Beschreibung", singleLine = false, minLines = 2)
                }
            },
            confirmButton = {
                Skoolzz3DPrimaryButton(
                    enabled = title.isNotBlank(),
                    onClick = {
                        onAddHomework(title, ce.ifBlank { "Ohne CE" }, desc, 2)
                        showAddHomeworkDialog = false
                    }
                ) { Text("Speichern", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showAddHomeworkDialog = false }) { Text("Abbrechen") } }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SectionTopBar(
            title = "CE-Lernordner",
            subtitle = "Curriculare Einheiten • Klasse PFA 26.27b",
            eyebrowColor = AmberTertiary,
            onOpenMenu = onOpenMenu,
            onBack = onBack,
            trailingAction = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (selectedTab == 1) {
                        Skoolzz3DPrimaryButton(
                            onClick = { showAddHomeworkDialog = true },
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Aufgabe hinzufügen", tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Aufgabe", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Skoolzz3DPrimaryButton(
                            onClick = { showCreateFolderDialog = true },
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
                            modifier = Modifier.testTag("create_ce_folder_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Fach / Mappe erstellen", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        )

        PillSegmentedTabs(
            tabs = listOf("Materialien", "Aufgaben", "Glossar"),
            selectedIndex = selectedTab,
            onSelect = { selectedTab = it }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { Spacer(Modifier.height(4.dp)) }

            val selectedPrefix = selectedCe.substringBefore(" •")
            val filtered = materials.filter {
                it.category != com.example.data.local.MaterialCategory.FACHBUCH.name &&
                    (selectedCe == "Alle" || it.ceCode.startsWith(selectedPrefix, ignoreCase = true))
            }.sortedByDescending { it.lessonDateLabel }
            val packageDocs = filtered.filter { it.isLearningPackage }.ifEmpty { filtered.take(2) }

            if (selectedTab == 0) {
                // 2-column row matching ce_lernordner_hell_freundlich.html 1:1
                item {
                    val ext = LocalSkoolzzColors.current
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val twoCols = maxWidth >= 520.dp
                        if (twoCols) {
                            Row(
                                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                if (tutorialStep < tutorialSteps.size) {
                                    Skoolzz3DUnderglowCard(
                                        modifier = Modifier.weight(1f).fillMaxHeight(),
                                        glowColor = TurquoiseGlow,
                                        containerColor = if (ext.isDark) ext.glassSurface else LightSurfaceLow.copy(alpha = 0.88f),
                                        cornerRadius = 18.dp,
                                        elevation = 14.dp
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Row(
                                                modifier = Modifier.weight(1f),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Skoolzz3DIconBadgeTile(
                                                    icon = Icons.Default.CreateNewFolder,
                                                    iconTint = TurquoiseNeon,
                                                    glowColor = TurquoiseGlow,
                                                    size = 40.dp,
                                                    cornerRadius = 12.dp,
                                                    iconSize = 20.dp
                                                )
                                                Column {
                                                    Text(
                                                        "SCHRITT-FÜR-SCHRITT-EINFÜHRUNG",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = TurquoiseNeon,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        "Erste CE-Mappe anlegen",
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.width(6.dp))
                                            Skoolzz3DBadgePill("${tutorialStep + 1} / ${tutorialSteps.size}")
                                        }
                                        Spacer(Modifier.height(10.dp))
                                        Text(
                                            tutorialSteps[tutorialStep],
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(Modifier.weight(1f))
                                        Spacer(Modifier.height(12.dp))
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (ext.isDark) Color(0xFF0F766E) else TurquoiseContainer,
                                                border = BorderStroke(1.5.dp, Color.White),
                                                modifier = Modifier
                                                    .shadow(6.dp, RoundedCornerShape(12.dp), ambientColor = TurquoiseGlow, spotColor = TurquoiseNeon)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .clickable { onAdvanceTutorial(tutorialStep + 1) }
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = if (ext.isDark) Color.White else TurquoiseDim, modifier = Modifier.size(16.dp))
                                                    Text("Erledigt", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = if (ext.isDark) Color.White else TurquoiseDim)
                                                }
                                            }
                                        }
                                    }
                                }

                                Skoolzz3DUnderglowCard(
                                    modifier = Modifier.weight(1f).fillMaxHeight(),
                                    glowColor = WarningAmber,
                                    containerColor = if (ext.isDark) ext.glassSurface else LightSurfaceLow.copy(alpha = 0.88f),
                                    cornerRadius = 18.dp,
                                    elevation = 14.dp
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Skoolzz3DIconBadgeTile(
                                                icon = Icons.Default.AutoAwesome,
                                                iconTint = AmberTertiary,
                                                glowColor = WarningAmber,
                                                size = 40.dp,
                                                cornerRadius = 12.dp,
                                                iconSize = 20.dp
                                            )
                                            Column {
                                                Text(
                                                    "KI-LERNHILFE",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = AmberTertiary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    "Lernpaket KI-Zusammenfassung",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                        Spacer(Modifier.width(6.dp))
                                        Surface(
                                            shape = CircleShape,
                                            color = if (ext.isDark) MaterialTheme.colorScheme.surfaceVariant else Color.White,
                                            border = BorderStroke(1.3.dp, LightOutlineVariant.copy(alpha = 0.75f)),
                                            shadowElevation = 3.dp
                                        ) {
                                            Text(
                                                "${packageDocs.size} Dok.",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontFamily = SourceCodeProFamily,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        "Sobald Dokumente in einer CE liegen oder ein Foto/PDF angehängt wird, erstellt die Lernwerkbank kompakte Prüfungszettel.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    AiAttachmentBar(
                                        attachments = packageAttachments,
                                        onAddAttachment = { packageAttachments = packageAttachments + it },
                                        onRemoveAttachment = { id -> packageAttachments = packageAttachments.filterNot { it.id == id } },
                                        title = "Foto oder Datei für KI-Auslese anhängen"
                                    )
                                    Spacer(Modifier.weight(1f))
                                    Spacer(Modifier.height(12.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                        Skoolzz3DSecondaryButton(
                                            onClick = { onSummarizePackage(selectedCe, packageDocs, packageAttachments) },
                                            enabled = packageDocs.isNotEmpty() || packageAttachments.isNotEmpty(),
                                            modifier = Modifier.testTag("summarize_ce_package_button")
                                        ) {
                                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = AmberTertiary, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Zusammenfassung starten", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                if (tutorialStep < tutorialSteps.size) {
                                    Skoolzz3DUnderglowCard(glowColor = TurquoiseGlow, cornerRadius = 18.dp) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Skoolzz3DIconBadgeTile(Icons.Default.CreateNewFolder, TurquoiseNeon, TurquoiseGlow, size = 38.dp, cornerRadius = 12.dp, iconSize = 18.dp)
                                            Text("Schritt-für-Schritt-Einführung (${tutorialStep + 1}/${tutorialSteps.size})", style = MaterialTheme.typography.labelMedium, color = TurquoiseNeon, fontWeight = FontWeight.Bold)
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Text(tutorialSteps[tutorialStep], style = MaterialTheme.typography.bodyMedium)
                                        Spacer(Modifier.height(10.dp))
                                        Skoolzz3DPrimaryButton(onClick = { onAdvanceTutorial(tutorialStep + 1) }) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Erledigt", color = Color.White, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                Skoolzz3DUnderglowCard(
                                    glowColor = WarningAmber,
                                    containerColor = if (ext.isDark) ext.glassSurface else LightSurfaceLow.copy(alpha = 0.88f),
                                    cornerRadius = 18.dp
                                ) {
                                    Text("KI-LERNHILFE", style = MaterialTheme.typography.labelSmall, color = AmberTertiary, fontWeight = FontWeight.Bold)
                                    Text("Lernpaket KI-Zusammenfassung (${packageDocs.size} Dok.)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(8.dp))
                                    AiAttachmentBar(
                                        attachments = packageAttachments,
                                        onAddAttachment = { packageAttachments = packageAttachments + it },
                                        onRemoveAttachment = { id -> packageAttachments = packageAttachments.filterNot { it.id == id } },
                                        title = "Foto oder Datei anhängen (KI liest direkt aus)"
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Skoolzz3DPrimaryButton(
                                        onClick = { onSummarizePackage(selectedCe, packageDocs, packageAttachments) },
                                        enabled = packageDocs.isNotEmpty() || packageAttachments.isNotEmpty(),
                                        modifier = Modifier.fillMaxWidth().testTag("summarize_ce_package_button")
                                    ) {
                                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("Zusammenfassung starten", color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                if (ceFolders.isEmpty()) {
                    item {
                        Skoolzz3DUnderglowCard(
                            glowColor = CobaltContainer,
                            containerColor = Color(0xECFFFFFF),
                            cornerRadius = 18.dp,
                            elevation = 12.dp
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Skoolzz3DIconBadgeTile(
                                    icon = Icons.Default.FolderOff,
                                    iconTint = AmberTertiary,
                                    glowColor = WarningAmber,
                                    size = 48.dp,
                                    cornerRadius = 16.dp,
                                    iconSize = 24.dp
                                )
                                Text("Noch keine eigenen Mappen / CEs (0)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    "Solange noch kein Fach bzw. keine Mappe erstellt wurde, befinden sich keine CEs, Ordner oder Arbeitsblätter auf dem Tablet — nur das leere Fachbuch. Tippe oben auf „Fach / Mappe erstellen“, um dein erstes CE festzulegen.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    item {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            folderLabels.forEach { ce ->
                                FilterChip(
                                    selected = selectedCe == ce,
                                    onClick = { selectedCe = ce },
                                    label = { Text(if (ce == "Alle") "Alle (Mappen)" else ce.substringBefore(" •")) }
                                )
                            }
                        }
                    }
                }

                if (aiState !is AiUiState.Idle) {
                    item { AiOutputBannerCard(aiState = aiState, onDismiss = onClearAiState) }
                }

                items(filtered, key = { it.id }) { mat ->
                    val isHighlighted = highlightedMaterialId == mat.id
                    NeonGlassCard(
                        accentColor = if (isHighlighted) PinkAccent else LocalSkoolzzColors.current.neonBorder
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${mat.ceCode} • ${mat.lessonDateLabel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Text(mat.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                if (isHighlighted) {
                                    Text("Fundstelle 10s markiert", style = MaterialTheme.typography.labelSmall, color = PinkAccent)
                                }
                            }
                            Row {
                                IconButton(onClick = { onOpenMiniWindow(mat) }) {
                                    Icon(Icons.Default.OpenInNew, contentDescription = "Als Mini-Fenster öffnen", tint = TurquoiseNeon)
                                }
                                IconButton(onClick = { onToggleFavorite(mat) }) {
                                    Icon(
                                        if (mat.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                                        contentDescription = "Favorit umschalten",
                                        tint = if (mat.isFavorite) PinkAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(mat.originalContent, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = mat.isLearningPackage,
                                onClick = { onTogglePackage(mat) },
                                label = { Text(if (mat.isLearningPackage) "Im Lernpaket" else "Zu Lernpaket") }
                            )
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item {
                        NeonGlassCard {
                            Text("Noch keine Materialien in „$selectedCe“ (0)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Erstelle Notizen im Collegeblock, importiere eine PDF oder nutze den Scanner, um diesen Ordner zu füllen.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else if (selectedTab == 1) {
                item {
                    Skoolzz3DUnderglowCard(glowColor = WarningAmber, cornerRadius = 18.dp) {
                        Text(
                            "KI-Aufgaben-Import (Foto, PDF oder Notiz)",
                            style = MaterialTheme.typography.labelMedium,
                            color = CobaltPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        AiAttachmentBar(
                            attachments = homeworkAttachments,
                            onAddAttachment = { homeworkAttachments = homeworkAttachments + it },
                            onRemoveAttachment = { id -> homeworkAttachments = homeworkAttachments.filterNot { it.id == id } },
                            title = "Aufgabenblatt-Foto, Tafelbild oder Datei anhängen"
                        )
                        Spacer(Modifier.height(8.dp))
                        Skoolzz3DTextField(
                            value = homeworkAiRawText,
                            onValueChange = { homeworkAiRawText = it },
                            label = "Optional: Aufgabentext ergänzen",
                            singleLine = false,
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(10.dp))
                        Skoolzz3DPrimaryButton(
                            enabled = homeworkAiRawText.isNotBlank() || homeworkAttachments.isNotEmpty(),
                            onClick = {
                                val fallbackCe = if (selectedCe == "Alle") "Ohne CE" else selectedCe
                                onAiExtractHomework(homeworkAiRawText, fallbackCe, homeworkAttachments)
                            },
                            modifier = Modifier.testTag("extract_homework_ai_button")
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Per KI auslesen & anlegen", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                if (aiState !is AiUiState.Idle) {
                    item { AiOutputBannerCard(aiState = aiState, onDismiss = onClearAiState) }
                }
                if (homework.isNotEmpty()) {
                    item {
                        NeonGlassCard(accentColor = TurquoiseNeon) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Nur Hausaufgaben (nie Stundenplan)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TurquoiseNeon,
                                    modifier = Modifier.weight(1f)
                                )
                                Skoolzz3DSecondaryButton(
                                    onClick = {
                                        if (HomeworkCalendarSyncHelper.hasCalendarPermissions(context)) {
                                            scope.launch {
                                                val res = withContext(Dispatchers.IO) {
                                                    HomeworkCalendarSyncHelper.syncHomeworkWithDeviceGoogleCalendar(context, homework)
                                                }
                                                calendarSyncStatus = res.message
                                            }
                                        } else {
                                            calendarPermLauncher.launch(
                                                arrayOf(
                                                    Manifest.permission.READ_CALENDAR,
                                                    Manifest.permission.WRITE_CALENDAR
                                                )
                                            )
                                        }
                                    },
                                    modifier = Modifier.testTag("sync_all_homework_calendar_button")
                                ) {
                                    Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = TurquoiseNeon, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Google Kalender syncen", fontWeight = FontWeight.Bold)
                                }
                            }
                            if (!calendarSyncStatus.isNullOrBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(calendarSyncStatus!!, style = MaterialTheme.typography.labelSmall, color = TurquoiseNeon)
                            }
                        }
                    }
                }
                if (homework.isEmpty()) {
                    item {
                        Skoolzz3DUnderglowCard(glowColor = TurquoiseGlow, cornerRadius = 18.dp) {
                            Text("Noch keine Hausaufgaben (0)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Tippe oben rechts auf +, um eine Hausaufgabe für PFA 26.27b anzulegen. Aufgaben lassen sich direkt in deinen Kalender übernehmen.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                items(homework, key = { it.id }) { task ->
                    Skoolzz3DUnderglowCard(
                        glowColor = if (task.isCompleted) LocalSkoolzzColors.current.success else TurquoiseGlow,
                        cornerRadius = 18.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(task.ceCode, style = MaterialTheme.typography.labelSmall, color = CobaltPrimary, fontWeight = FontWeight.Bold)
                                Text(task.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(task.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                IconButton(
                                    onClick = { HomeworkCalendarSyncHelper.openCalendarInsertForHomework(context, task) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Default.CalendarMonth, contentDescription = "Hausaufgabe in Kalender eintragen", tint = TurquoiseNeon)
                                }
                                if (!task.isCompleted) {
                                    Skoolzz3DPrimaryButton(onClick = { onCompleteHomework(task) }) {
                                        Text("Erledigt", color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    Skoolzz3DBadgePill("Gespeichert")
                                }
                            }
                        }
                    }
                }
            } else {
                item {
                    Text(
                        "Tipp: Doppeltippen auf einen Begriff startet die vertiefte Pflegepraxis-Erklärung.",
                        style = MaterialTheme.typography.labelMedium,
                        color = TurquoiseNeon
                    )
                }
                if (aiState !is AiUiState.Idle) {
                    item { AiOutputBannerCard(aiState = aiState, onDismiss = onClearAiState) }
                }
                if (glossary.isEmpty()) {
                    item {
                        NeonGlassCard {
                            Text("Noch keine Glossarbegriffe (0)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Glossar-Einträge erscheinen, sobald Pflege-Begriffe aus deinen Materialien oder Analysen angelegt wurden.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                items(glossary, key = { it.id }) { entry ->
                    NeonGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .combinedClickable(
                                onClick = {},
                                onDoubleClick = { onDoubleTapGlossary(entry) }
                            )
                    ) {
                        Text(entry.ceCode, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text(entry.term, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(entry.simpleExplanation, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(6.dp))
                        Text(entry.nursingExample, style = MaterialTheme.typography.bodyMedium, color = TurquoiseNeon)
                        if (entry.detailedExplanation.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                color = VioletAccent.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "Vertiefung: ${entry.detailedExplanation}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun FachbuchScreen(
    materials: List<LearningMaterialEntity>,
    ceFolders: List<CeFolderEntity> = emptyList(),
    savedPage: Int,
    bookmarks: Set<Int>,
    totalPages: Int,
    fachbuchPdfPath: String,
    onOpenMenu: () -> Unit,
    onBack: () -> Unit,
    onSavePage: (Int) -> Unit,
    onToggleBookmark: (Int) -> Unit,
    onImportFachbuchPdf: (Uri) -> Unit,
    onOpenMiniWindow: (LearningMaterialEntity) -> Unit,
    onNavigateToCe: () -> Unit
) {
    BackHandler { onBack() }

    val pdfPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) onImportFachbuchPdf(uri)
    }

    val assignedUnits = remember(ceFolders) { FachbuchCatalog.unitsFromFolders(ceFolders) }
    var currentPage by remember(savedPage) { mutableIntStateOf(savedPage.coerceIn(0, totalPages)) }
    var bookSearch by remember { mutableStateOf("") }
    var pageInput by remember(savedPage) { mutableStateOf(currentPage.toString()) }
    var showPovReader by remember { mutableStateOf(false) }

    val activeUnit = FachbuchCatalog.unitForPage(currentPage.coerceAtLeast(1), assignedUnits)

    if (showPovReader) {
        FachbuchPovBookModal(
            totalPages = totalPages,
            savedLastPage = currentPage,
            bookmarks = bookmarks,
            pdfPath = fachbuchPdfPath,
            ceFolders = ceFolders,
            onPageChanged = { newPage ->
                currentPage = newPage
                pageInput = newPage.toString()
                onSavePage(newPage)
            },
            onToggleBookmark = onToggleBookmark,
            onClose = { showPovReader = false }
        )
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        val ext = LocalSkoolzzColors.current
        SectionTopBar(
            title = "Fachbuch Pflegefachassistenz",
            subtitle = "Offline-Lernreader • Zuletzt auf Seite $currentPage / $totalPages",
            eyebrowColor = AmberTertiary,
            onOpenMenu = onOpenMenu,
            onBack = onBack,
            trailingAction = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Skoolzz3DBadgePill("$totalPages Seiten offline")
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (ext.isDark) ext.glassSurface else Color.White,
                        border = BorderStroke(1.5.dp, if (currentPage in bookmarks) PinkAccent else LightOutlineVariant.copy(alpha = 0.85f)),
                        modifier = Modifier.shadow(6.dp, RoundedCornerShape(12.dp), ambientColor = PinkAccent, spotColor = SlateBevelShadow)
                    ) {
                        IconButton(
                            onClick = { onToggleBookmark(currentPage) },
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                if (currentPage in bookmarks) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = "Lesezeichen",
                                tint = PinkAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        )

        BoxWithConstraints(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 10.dp)) {
            val splitColumns = maxWidth >= 560.dp
            val visibleUnits = assignedUnits.filter { unit ->
                bookSearch.isBlank() ||
                    unit.title.contains(bookSearch, ignoreCase = true) ||
                    unit.ceCode.contains(bookSearch, ignoreCase = true) ||
                    unit.coreConcepts.any { it.contains(bookSearch, ignoreCase = true) }
            }

            if (splitColumns) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Left Cover + Page Jump + 2D-POV + PDF Panel (1:1 HTML fachbuch_reader)
                    Column(
                        modifier = Modifier.widthIn(min = 244.dp, max = 290.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Skoolzz3DUnderglowCard(
                            glowColor = CobaltContainer,
                            containerColor = if (ext.isDark) ext.glassSurface else LightSurfaceLow.copy(alpha = 0.88f),
                            cornerRadius = 18.dp,
                            elevation = 14.dp
                        ) {
                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(2.dp, Color.White),
                                    modifier = Modifier.shadow(
                                        elevation = 12.dp,
                                        shape = RoundedCornerShape(12.dp),
                                        ambientColor = CobaltContainer,
                                        spotColor = CobaltPrimary
                                    )
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_fachbuch_cover_1796644911234),
                                        contentDescription = "Fachbuch Pflegefachassistenz Cover",
                                        modifier = Modifier.size(width = 152.dp, height = 204.dp),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Skoolzz3DTextField(
                                value = pageInput,
                                onValueChange = { pageInput = it.filter(Char::isDigit).take(4) },
                                placeholder = "Seite 0–$totalPages",
                                modifier = Modifier.weight(1f)
                            )
                            Skoolzz3DPrimaryButton(
                                onClick = {
                                    val target = (pageInput.toIntOrNull() ?: 0).coerceIn(0, totalPages)
                                    currentPage = target
                                    onSavePage(target)
                                },
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                            ) { Text("Aufrufen", color = Color.White, fontWeight = FontWeight.Bold) }
                        }

                        Skoolzz3DPrimaryButton(
                            onClick = { showPovReader = true },
                            modifier = Modifier.fillMaxWidth().testTag("open_fachbuch_pov_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Im Fachbuch blättern (2D-POV)", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Skoolzz3DSecondaryButton(
                            onClick = { pdfPickerLauncher.launch(arrayOf("application/pdf")) },
                            modifier = Modifier.fillMaxWidth().testTag("import_fachbuch_pdf_button")
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = AmberTertiary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Als PDF importieren", fontWeight = FontWeight.Bold)
                        }
                    }

                    // Right Search + Active Page + TOC Column
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            Skoolzz3DTextField(
                                value = bookSearch,
                                onValueChange = { bookSearch = it },
                                placeholder = "Im Fachbuch suchen (Thema, Pflegebegriff, Kapitel)…",
                                leadingIcon = {
                                    Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        item {
                            Skoolzz3DUnderglowCard(
                                glowColor = CobaltContainer,
                                containerColor = if (ext.isDark) ext.glassSurface else LightSurfaceLow.copy(alpha = 0.88f),
                                cornerRadius = 18.dp,
                                elevation = 12.dp
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                                        Text(
                                            text = if (activeUnit != null) "Buchseite $currentPage • ${activeUnit.ceCode} – ${activeUnit.title}" else "Buchseite $currentPage",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (activeUnit != null) TurquoiseNeon else MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = activeUnit?.practiceNote ?: "Noch kein CE zugeteilt • Inhaltsverzeichnis bereit",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Skoolzz3DPrimaryButton(onClick = onNavigateToCe) {
                                            Text(if (assignedUnits.isEmpty()) "Mappe / CE erstellen" else "CE-Ordner", color = Color.White, fontWeight = FontWeight.Bold)
                                        }
                                        materials.firstOrNull()?.let { mat ->
                                            Skoolzz3DSecondaryButton(onClick = { onOpenMiniWindow(mat) }) {
                                                Text("Mini-Fenster", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            Skoolzz3DUnderglowCard(
                                glowColor = TurquoiseGlow,
                                containerColor = if (ext.isDark) ext.glassSurface else LightSurfaceLow.copy(alpha = 0.88f),
                                cornerRadius = 18.dp,
                                elevation = 12.dp
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Inhaltsverzeichnis (${assignedUnits.size} eigene CE) & Lesezeichen",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = if (bookmarks.isEmpty()) "0 Lesezeichen" else bookmarks.sorted().joinToString(", S. ", prefix = "S. "),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontFamily = SourceCodeProFamily,
                                        color = TurquoiseNeon,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (ext.isDark) MaterialTheme.colorScheme.surfaceVariant else Color.White,
                                    border = BorderStroke(1.5.dp, LightOutlineVariant.copy(alpha = 0.72f)),
                                    modifier = Modifier.shadow(4.dp, RoundedCornerShape(12.dp), ambientColor = TurquoiseGlow.copy(alpha = 0.25f), spotColor = SlateBevelShadow)
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        if (visibleUnits.isEmpty()) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Skoolzz3DIconBadgeTile(
                                                    icon = Icons.AutoMirrored.Filled.MenuBook,
                                                    iconTint = CobaltPrimary,
                                                    glowColor = CobaltContainer,
                                                    size = 38.dp,
                                                    cornerRadius = 12.dp,
                                                    iconSize = 18.dp
                                                )
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        if (assignedUnits.isEmpty()) "Noch keine CE-Kapitel zugeteilt (0)" else "Keine passenden Kapitel zur Suche",
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        "Erstelle im Bereich CE-Lernordner ein Fach bzw. eine Mappe – beim Speichern teilt sich das CE automatisch dem gewählten Buchbereich zu.",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        } else {
                                            visibleUnits.forEachIndexed { idx, unit ->
                                                val (badgeIcon, badgeTint, badgeGlow) = when (idx % 3) {
                                                    0 -> Triple(Icons.AutoMirrored.Filled.MenuBook, CobaltPrimary, CobaltContainer)
                                                    1 -> Triple(Icons.Default.Favorite, TurquoiseNeon, TurquoiseGlow)
                                                    else -> Triple(Icons.Default.Sanitizer, AmberTertiary, WarningAmber)
                                                }
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clickable {
                                                            currentPage = unit.startPage
                                                            pageInput = unit.startPage.toString()
                                                            onSavePage(unit.startPage)
                                                        }
                                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(
                                                        modifier = Modifier.weight(1f),
                                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Skoolzz3DIconBadgeTile(
                                                            icon = badgeIcon,
                                                            iconTint = badgeTint,
                                                            glowColor = badgeGlow,
                                                            size = 32.dp,
                                                            cornerRadius = 10.dp,
                                                            iconSize = 16.dp
                                                        )
                                                        Text("${unit.ceCode} • ${unit.title}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                                    }
                                                    Text(
                                                        "S. ${unit.startPage}–${unit.endPage}",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontFamily = SourceCodeProFamily,
                                                        color = CobaltPrimary,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                                if (idx < visibleUnits.lastIndex) {
                                                    HorizontalDivider(color = LightOutlineVariant.copy(alpha = 0.45f))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        item { Spacer(Modifier.height(16.dp)) }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Skoolzz3DUnderglowCard(glowColor = CobaltContainer, cornerRadius = 18.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(2.dp, Color.White),
                                    modifier = Modifier.shadow(8.dp, RoundedCornerShape(12.dp), ambientColor = CobaltContainer, spotColor = CobaltPrimary)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_fachbuch_cover_1796644911234),
                                        contentDescription = "Fachbuch Pflegefachassistenz Cover",
                                        modifier = Modifier.size(width = 88.dp, height = 116.dp),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Pflegefachassistent • Gesamtausgabe", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = if (fachbuchPdfPath.isNotBlank()) "Importierte PDF • $totalPages Seiten (Offline)" else "Offline verfügbar • $totalPages Seiten (Cover S. 0)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TurquoiseNeon
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Skoolzz3DTextField(
                                            value = pageInput,
                                            onValueChange = { pageInput = it.filter(Char::isDigit).take(4) },
                                            placeholder = "Seite (0–$totalPages)",
                                            modifier = Modifier.width(120.dp)
                                        )
                                        Skoolzz3DPrimaryButton(onClick = {
                                            val target = (pageInput.toIntOrNull() ?: 0).coerceIn(0, totalPages)
                                            currentPage = target
                                            onSavePage(target)
                                        }) { Text("Aufrufen", color = Color.White, fontWeight = FontWeight.Bold) }
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Skoolzz3DPrimaryButton(
                                    onClick = { showPovReader = true },
                                    modifier = Modifier.weight(1f).testTag("open_fachbuch_pov_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Im Fachbuch blättern (2D-POV)", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                                Skoolzz3DSecondaryButton(
                                    onClick = { pdfPickerLauncher.launch(arrayOf("application/pdf")) },
                                    modifier = Modifier.testTag("import_fachbuch_pdf_button")
                                ) {
                                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = AmberTertiary, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("PDF", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    item {
                        Skoolzz3DTextField(
                            value = bookSearch,
                            onValueChange = { bookSearch = it },
                            placeholder = "Im Fachbuch suchen…",
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        Skoolzz3DUnderglowCard(glowColor = TurquoiseGlow, cornerRadius = 18.dp) {
                            if (activeUnit != null) {
                                Text(
                                    "Aktuelle Buchseite $currentPage • ${activeUnit.ceCode} – ${activeUnit.title}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TurquoiseNeon
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(activeUnit.practiceNote, style = MaterialTheme.typography.bodyLarge)
                            } else {
                                Text(
                                    "Buchseite $currentPage • Noch kein CE zugeteilt",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TurquoiseNeon
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "Solange noch keine eigene Mappe mit CE für diesen Seitenbereich angelegt wurde, sind im Fachbuch keine CE-Kapitel vorab eingetragen.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Skoolzz3DPrimaryButton(onClick = onNavigateToCe) {
                                    Text(if (assignedUnits.isEmpty()) "Mappe / CE erstellen" else "CE-Lernordner öffnen", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                                materials.firstOrNull()?.let { mat ->
                                    Skoolzz3DSecondaryButton(onClick = { onOpenMiniWindow(mat) }) {
                                        Text("Mini-Fenster", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            "Inhaltsverzeichnis (${assignedUnits.size} eigene CE) & Lesezeichen (${bookmarks.sorted().joinToString(", S. ", prefix = "S. ")})",
                            style = MaterialTheme.typography.labelMedium,
                            color = TurquoiseNeon
                        )
                    }

                    if (visibleUnits.isEmpty()) {
                        item {
                            Skoolzz3DUnderglowCard(glowColor = CobaltContainer, cornerRadius = 18.dp) {
                                Text(
                                    if (assignedUnits.isEmpty()) "Noch keine CE-Kapitel zugeteilt (0)" else "Keine passenden Kapitel zur Suche",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Erstelle im Bereich CE-Lernordner ein Fach bzw. eine Mappe – beim Speichern teilt sich das CE automatisch dem gewählten Buchbereich zu.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    items(visibleUnits, key = { it.number }) { unit ->
                        Skoolzz3DUnderglowCard(
                            glowColor = TurquoiseGlow,
                            cornerRadius = 16.dp,
                            onClick = {
                                currentPage = unit.startPage
                                pageInput = unit.startPage.toString()
                                onSavePage(unit.startPage)
                            }
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${unit.ceCode} • ${unit.title}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Text("S. ${unit.startPage}–${unit.endPage}", style = MaterialTheme.typography.labelMedium, fontFamily = SourceCodeProFamily, color = CobaltPrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    item { Spacer(Modifier.height(24.dp)) }
                }
            }
        }
    }
}

@Composable
fun AiOutputBannerCard(
    aiState: AiUiState,
    onDismiss: () -> Unit
) {
    val ext = LocalSkoolzzColors.current
    val border = when (aiState) {
        is AiUiState.Error -> ext.overdue
        is AiUiState.Success -> ext.success
        else -> TurquoiseNeon
    }
    NeonGlassCard(accentColor = border) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val header = when (aiState) {
                is AiUiState.Loading -> "KI arbeitet: ${aiState.taskName}…"
                is AiUiState.Streaming -> "KI-Ausgabe: ${aiState.taskName}"
                is AiUiState.Success -> "Ergebnis: ${aiState.taskName}"
                is AiUiState.Error -> "Hinweis / Fehler"
                AiUiState.Idle -> ""
            }
            Text(header, style = MaterialTheme.typography.labelMedium, color = border)
            TextButton(onClick = onDismiss) { Text("Schließen") }
        }
        val body = when (aiState) {
            is AiUiState.Loading -> "Verbindung über Supabase / Gemini AI…"
            is AiUiState.Streaming -> aiState.text
            is AiUiState.Success -> aiState.text
            is AiUiState.Error -> aiState.message
            AiUiState.Idle -> ""
        }
        Text(body, style = MaterialTheme.typography.bodyMedium)
        if (aiState is AiUiState.Success && !aiState.notice.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
            ) {
                Text(
                    text = aiState.notice,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}
