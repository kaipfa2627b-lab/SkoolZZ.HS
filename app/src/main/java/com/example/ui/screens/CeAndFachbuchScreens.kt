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
import com.example.ui.components.NeonGlassCard
import com.example.ui.theme.LocalSkoolzzColors
import com.example.ui.theme.PinkAccent
import com.example.ui.theme.TurquoiseNeon
import com.example.ui.theme.VioletAccent
import com.example.util.HomeworkCalendarSyncHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SectionTopBar(
    title: String,
    subtitle: String,
    onOpenMenu: () -> Unit,
    onBack: () -> Unit,
    trailingAction: @Composable () -> Unit = {}
) {
    val ext = LocalSkoolzzColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (ext.isDark) ext.glassSurface else Color.White.copy(alpha = 0.88f),
            border = BorderStroke(1.dp, if (ext.isDark) ext.neonBorder.copy(alpha = 0.5f) else Color.White),
            shadowElevation = if (ext.isDark) 0.dp else 4.dp
        ) {
            IconButton(onClick = onOpenMenu, modifier = Modifier.minimumInteractiveComponentSize()) {
                Icon(Icons.Default.Menu, contentDescription = "Menü öffnen", tint = MaterialTheme.colorScheme.primary)
            }
        }
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (ext.isDark) ext.glassSurface else Color.White.copy(alpha = 0.88f),
            border = BorderStroke(1.dp, if (ext.isDark) ext.neonBorder.copy(alpha = 0.5f) else Color.White),
            shadowElevation = if (ext.isDark) 0.dp else 4.dp
        ) {
            IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Zurück", tint = MaterialTheme.colorScheme.onSurface)
            }
        }
        Column(modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        }
        trailingAction()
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
    onSummarizePackage: (String, List<LearningMaterialEntity>) -> Unit,
    onCompleteHomework: (HomeworkEntity) -> Unit,
    onAddHomework: (String, String, String, Int) -> Unit,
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
                    OutlinedTextField(
                        value = subjectInput,
                        onValueChange = { subjectInput = it },
                        label = { Text("Fach / Mappe") },
                        placeholder = { Text("z. B. Hygiene") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = ceInput,
                        onValueChange = { ceInput = it },
                        label = { Text("CE-Bezeichnung") },
                        placeholder = { Text("z. B. CE 01") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = chapterInput,
                        onValueChange = { chapterInput = it },
                        label = { Text("Kapitelname im Fachbuch (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = startPageInput,
                            onValueChange = { startPageInput = it.filter(Char::isDigit).take(4) },
                            label = { Text("Buchseite ab") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = endPageInput,
                            onValueChange = { endPageInput = it.filter(Char::isDigit).take(4) },
                            label = { Text("Buchseite bis") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = notesInput,
                        onValueChange = { notesInput = it },
                        label = { Text("Mappen-Notiz / Lernfokus (optional)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = subjectInput.isNotBlank() && ceInput.isNotBlank(),
                    onClick = {
                        val sp = (startPageInput.toIntOrNull() ?: 1).coerceIn(1, maxBookPages)
                        val ep = (endPageInput.toIntOrNull() ?: sp).coerceIn(sp, maxBookPages)
                        onCreateCeFolder(subjectInput, ceInput, chapterInput, sp, ep, notesInput)
                        selectedCe = "${ceInput.trim()} • ${subjectInput.trim()}"
                        showCreateFolderDialog = false
                    },
                    modifier = Modifier.testTag("confirm_create_ce_folder")
                ) { Text("Erstellen") }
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
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Aufgabe") }, singleLine = true)
                    OutlinedTextField(value = ce, onValueChange = { ce = it }, label = { Text("CE-Bereich / Mappe") }, placeholder = { Text("z. B. CE 01") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Beschreibung") })
                }
            },
            confirmButton = {
                Button(
                    enabled = title.isNotBlank(),
                    onClick = {
                        onAddHomework(title, ce.ifBlank { "Ohne CE" }, desc, 2)
                        showAddHomeworkDialog = false
                    }
                ) { Text("Speichern") }
            },
            dismissButton = { TextButton(onClick = { showAddHomeworkDialog = false }) { Text("Abbrechen") } }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SectionTopBar(
            title = "CE-Lernordner",
            subtitle = "Curriculare Einheiten • Klasse PFA 26.27b",
            onOpenMenu = onOpenMenu,
            onBack = onBack,
            trailingAction = {
                IconButton(onClick = { showAddHomeworkDialog = true }, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(Icons.Default.Add, contentDescription = "Aufgabe hinzufügen", tint = TurquoiseNeon)
                }
            }
        )

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = if (LocalSkoolzzColors.current.isDark) MaterialTheme.colorScheme.surface.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.72f),
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Materialien") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Aufgaben") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Glossar") })
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Spacer(Modifier.height(4.dp)) }

            // Interactive Step-by-Step Tutorial (1 function per step, progress saved)
            if (tutorialStep < tutorialSteps.size) {
                item {
                    NeonGlassCard(accentColor = VioletAccent) {
                        Text("Schritt-für-Schritt-Einführung (${tutorialStep + 1}/${tutorialSteps.size})", style = MaterialTheme.typography.labelMedium, color = VioletAccent)
                        Spacer(Modifier.height(4.dp))
                        Text(tutorialSteps[tutorialStep], style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(8.dp))
                        FilledTonalButton(onClick = { onAdvanceTutorial(tutorialStep + 1) }) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Erledigt")
                        }
                    }
                }
            }

            if (selectedTab == 0) {
                item {
                    Button(
                        onClick = { showCreateFolderDialog = true },
                        modifier = Modifier.fillMaxWidth().testTag("create_ce_folder_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Fach / Mappe erstellen (CE & Fachbuch zuteilen)")
                    }
                }

                if (ceFolders.isEmpty()) {
                    item {
                        NeonGlassCard(accentColor = TurquoiseNeon) {
                            Text("Noch keine eigenen Mappen / CEs (0)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Solange noch kein Fach bzw. keine Mappe erstellt wurde, befinden sich keine CEs, Ordner oder Arbeitsblätter auf dem Tablet — nur das leere Fachbuch. Tippe oben auf „Fach / Mappe erstellen“, um dein erstes CE festzulegen.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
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

                val selectedPrefix = selectedCe.substringBefore(" •")
                val filtered = materials.filter {
                    it.category != com.example.data.local.MaterialCategory.FACHBUCH.name &&
                        (selectedCe == "Alle" || it.ceCode.startsWith(selectedPrefix, ignoreCase = true))
                }.sortedByDescending { it.lessonDateLabel }

                val packageDocs = filtered.filter { it.isLearningPackage }.ifEmpty { filtered.take(2) }
                item {
                    Button(
                        onClick = { onSummarizePackage(selectedCe, packageDocs) },
                        enabled = packageDocs.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth().testTag("summarize_ce_package_button")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Lernpaket KI-Zusammenfassung (${packageDocs.size} Dok.)")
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
                                OutlinedButton(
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
                                    Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Google Kalender syncen")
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
                        NeonGlassCard {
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
                    NeonGlassCard(
                        accentColor = if (task.isCompleted) LocalSkoolzzColors.current.success else LocalSkoolzzColors.current.neonBorder
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(task.ceCode, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Text(task.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(task.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { HomeworkCalendarSyncHelper.openCalendarInsertForHomework(context, task) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Default.CalendarMonth, contentDescription = "Hausaufgabe in Kalender eintragen", tint = TurquoiseNeon)
                                }
                                if (!task.isCompleted) {
                                    FilledTonalButton(onClick = { onCompleteHomework(task) }) {
                                        Text("Erledigt")
                                    }
                                } else {
                                    Text("Gespeichert", style = MaterialTheme.typography.labelMedium, color = LocalSkoolzzColors.current.success)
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
        SectionTopBar(
            title = "Fachbuch Pflegefachassistent",
            subtitle = "Offline-Lernreader • Zuletzt auf Seite $currentPage / $totalPages",
            onOpenMenu = onOpenMenu,
            onBack = onBack,
            trailingAction = {
                IconButton(
                    onClick = { onToggleBookmark(currentPage) },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        if (currentPage in bookmarks) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Lesezeichen",
                        tint = PinkAccent
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                NeonGlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_fachbuch_cover_1796644911234),
                            contentDescription = "Fachbuch Pflegefachassistent Cover",
                            modifier = Modifier
                                .size(width = 88.dp, height = 116.dp)
                                .clip(RoundedCornerShape(14.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Pflegefachassistent • Gesamtausgabe", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = if (fachbuchPdfPath.isNotBlank()) "Importierte PDF • $totalPages Seiten (Offline)" else "Offline verfügbar • $totalPages Seiten (Cover S. 0)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TurquoiseNeon
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = pageInput,
                                    onValueChange = { pageInput = it.filter(Char::isDigit).take(4) },
                                    label = { Text("Seite (0–$totalPages)") },
                                    singleLine = true,
                                    modifier = Modifier.width(120.dp)
                                )
                                Button(onClick = {
                                    val target = (pageInput.toIntOrNull() ?: 0).coerceIn(0, totalPages)
                                    currentPage = target
                                    onSavePage(target)
                                }) { Text("Aufrufen") }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { showPovReader = true },
                            modifier = Modifier.weight(1f).testTag("open_fachbuch_pov_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Im Fachbuch blättern (2D-POV)")
                        }
                        OutlinedButton(
                            onClick = { pdfPickerLauncher.launch(arrayOf("application/pdf")) },
                            modifier = Modifier.testTag("import_fachbuch_pdf_button")
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("PDF")
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = bookSearch,
                    onValueChange = { bookSearch = it },
                    label = { Text("Im Fachbuch suchen…") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                NeonGlassCard(accentColor = TurquoiseNeon) {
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
                        OutlinedButton(onClick = onNavigateToCe) {
                            Text(if (assignedUnits.isEmpty()) "Mappe / CE erstellen" else "CE-Lernordner öffnen")
                        }
                        materials.firstOrNull()?.let { mat ->
                            FilledTonalButton(onClick = { onOpenMiniWindow(mat) }) {
                                Text("Mini-Fenster")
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

            val visibleUnits = assignedUnits.filter { unit ->
                bookSearch.isBlank() ||
                    unit.title.contains(bookSearch, ignoreCase = true) ||
                    unit.ceCode.contains(bookSearch, ignoreCase = true) ||
                    unit.coreConcepts.any { it.contains(bookSearch, ignoreCase = true) }
            }
            if (visibleUnits.isEmpty()) {
                item {
                    NeonGlassCard {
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
                NeonGlassCard(
                    onClick = {
                        currentPage = unit.startPage
                        pageInput = unit.startPage.toString()
                        onSavePage(unit.startPage)
                    }
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${unit.ceCode} • ${unit.title}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        Text("S. ${unit.startPage}–${unit.endPage}", style = MaterialTheme.typography.labelMedium, color = TurquoiseNeon)
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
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
