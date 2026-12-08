package com.example.ui.screens

import android.content.Intent
import android.os.Build
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.data.ai.PresentationSlide
import com.example.data.local.PresentationEntity
import com.example.data.local.SubjectPeriodEntity
import com.example.data.preferences.UserSettingsState
import com.example.ui.AiUiState
import com.example.ui.components.AiAttachmentBar
import com.example.ui.components.Skoolzz3DBadgePill
import com.example.ui.components.Skoolzz3DIconBadgeTile
import com.example.ui.components.Skoolzz3DPrimaryButton
import com.example.ui.components.Skoolzz3DSecondaryButton
import com.example.ui.components.Skoolzz3DTextField
import com.example.ui.components.Skoolzz3DUnderglowCard
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.LocalSkoolzzColors
import com.example.ui.theme.PinkAccent
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.TurquoiseGlow
import com.example.ui.theme.TurquoiseNeon
import com.example.ui.theme.VioletAccent
import com.example.ui.theme.WarningAmber
import com.example.util.AiAttachmentItem
import com.example.util.PresentationExporter
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

@Composable
fun TimetableBreakScreen(
    periods: List<SubjectPeriodEntity>,
    settings: UserSettingsState,
    nowMillis: Long,
    aiState: AiUiState,
    onOpenMenu: () -> Unit,
    onBack: () -> Unit,
    onStartBreak: (Int) -> Unit,
    onStartLessonNow: () -> Unit,
    onUpdatePeriod: (SubjectPeriodEntity, String, Boolean, String) -> Unit,
    onAddPeriod: (String, String, String, String, Int, Int, Int, Int) -> Unit,
    onAiImportTimetable: (String, List<AiAttachmentItem>) -> Unit,
    onClearAiState: () -> Unit
) {
    BackHandler { onBack() }

    var editingPeriod by remember { mutableStateOf<SubjectPeriodEntity?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var rawPlanText by remember { mutableStateOf("") }
    var timetableAttachments by remember { mutableStateOf<List<AiAttachmentItem>>(emptyList()) }

    val breakEndMillis = settings.breakStartMillis + settings.breakDurationMinutes * 60_000L
    val isBreakRunning = settings.breakStartMillis > 0L && nowMillis < breakEndMillis
    val remainingSec = ((breakEndMillis - nowMillis) / 1000L).coerceAtLeast(0L)

    if (editingPeriod != null) {
        val target = editingPeriod!!
        var room by remember { mutableStateOf(target.room) }
        var subNote by remember { mutableStateOf(target.substitutionNote) }
        var cancelled by remember { mutableStateOf(target.isCancelled) }

        AlertDialog(
            onDismissRequest = { editingPeriod = null },
            title = { Text("Stunde anpassen (nur heute)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Skoolzz3DTextField(value = room, onValueChange = { room = it }, label = "Raumänderung", singleLine = true, modifier = Modifier.fillMaxWidth())
                    Skoolzz3DTextField(value = subNote, onValueChange = { subNote = it }, label = "Vertretung / Hinweis", singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = cancelled, onCheckedChange = { cancelled = it })
                        Text("Stunde entfällt heute")
                    }
                }
            },
            confirmButton = {
                Skoolzz3DPrimaryButton(onClick = {
                    onUpdatePeriod(target, room, cancelled, subNote)
                    editingPeriod = null
                }) { Text("Übernehmen", color = Color.White) }
            },
            dismissButton = { Skoolzz3DSecondaryButton(onClick = { editingPeriod = null }) { Text("Abbrechen") } }
        )
    }

    if (showAddDialog) {
        var subject by remember { mutableStateOf("") }
        var ce by remember { mutableStateOf("") }
        var room by remember { mutableStateOf("") }
        var teacher by remember { mutableStateOf("") }
        var startTime by remember { mutableStateOf("08:00") }
        var endTime by remember { mutableStateOf("09:30") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Unterrichtsstunde eintragen") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Skoolzz3DTextField(value = subject, onValueChange = { subject = it }, label = "Fach / Thema", placeholder = "z. B. Pflegeprozess", singleLine = true, modifier = Modifier.fillMaxWidth())
                    Skoolzz3DTextField(value = ce, onValueChange = { ce = it }, label = "CE (optional)", placeholder = "z. B. CE 01", singleLine = true, modifier = Modifier.fillMaxWidth())
                    Skoolzz3DTextField(value = room, onValueChange = { room = it }, label = "Raum", placeholder = "z. B. R 204", singleLine = true, modifier = Modifier.fillMaxWidth())
                    Skoolzz3DTextField(value = teacher, onValueChange = { teacher = it }, label = "Lehrkraft", placeholder = "z. B. Lehrkraft", singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Skoolzz3DTextField(value = startTime, onValueChange = { startTime = it }, label = "Start (HH:MM)", singleLine = true, modifier = Modifier.weight(1f))
                        Skoolzz3DTextField(value = endTime, onValueChange = { endTime = it }, label = "Ende (HH:MM)", singleLine = true, modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                Skoolzz3DPrimaryButton(enabled = subject.isNotBlank(), onClick = {
                    val sParts = startTime.split(":").mapNotNull { it.trim().toIntOrNull() }
                    val eParts = endTime.split(":").mapNotNull { it.trim().toIntOrNull() }
                    val sh = sParts.getOrNull(0)?.coerceIn(0, 23) ?: 8
                    val sm = sParts.getOrNull(1)?.coerceIn(0, 59) ?: 0
                    val eh = eParts.getOrNull(0)?.coerceIn(0, 23) ?: 9
                    val em = eParts.getOrNull(1)?.coerceIn(0, 59) ?: 30
                    onAddPeriod(subject.trim(), ce.trim().ifBlank { "Ohne CE" }, room.trim().ifBlank { "—" }, teacher.trim().ifBlank { "—" }, sh, sm, eh, em)
                    showAddDialog = false
                }) { Text("Hinzufügen", color = Color.White) }
            },
            dismissButton = { Skoolzz3DSecondaryButton(onClick = { showAddDialog = false }) { Text("Abbrechen") } }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SectionTopBar(
            title = "Stundenplan & Pausen",
            subtitle = "PFA 26.27b • Offline-Plan (ohne Google-Kalender-Sync)",
            onOpenMenu = onOpenMenu,
            onBack = onBack,
            eyebrowColor = CobaltPrimary,
            trailingAction = {
                Skoolzz3DPrimaryButton(
                    onClick = { showAddDialog = true },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Stunde hinzufügen", tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Stunde", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Skoolzz3DUnderglowCard(glowColor = if (isBreakRunning) PinkAccent else TurquoiseGlow) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Skoolzz3DIconBadgeTile(
                                icon = Icons.Default.Coffee,
                                iconTint = if (isBreakRunning) PinkAccent else TurquoiseNeon,
                                glowColor = if (isBreakRunning) PinkAccent else TurquoiseGlow,
                                size = 40.dp,
                                cornerRadius = 11.dp,
                                iconSize = 20.dp
                            )
                            Text(
                                if (isBreakRunning) "Pausentimer (läuft anhand Startzeitpunkt weiter)" else "Pausensteuerung",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isBreakRunning) PinkAccent else TurquoiseNeon
                            )
                        }
                        Skoolzz3DBadgePill(text = if (isBreakRunning) "Aktiv" else "Bereit")
                    }
                    Spacer(Modifier.height(10.dp))
                    if (isBreakRunning) {
                        val min = remainingSec / 60
                        val sec = remainingSec % 60
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = String.format(Locale.GERMAN, "%02d:%02d", min, sec),
                                style = MaterialTheme.typography.displayLarge,
                                color = PinkAccent
                            )
                            ComicBubbleGumCloudAnimation()
                        }
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { 1f - (remainingSec.toFloat() / (settings.breakDurationMinutes * 60f).coerceAtLeast(1f)) },
                            modifier = Modifier.fillMaxWidth().height(8.dp),
                            color = PinkAccent
                        )
                        Spacer(Modifier.height(10.dp))
                        Skoolzz3DPrimaryButton(onClick = onStartLessonNow) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Pause beenden • Unterricht beginnt jetzt", color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Skoolzz3DPrimaryButton(onClick = { onStartBreak(15) }, modifier = Modifier.testTag("start_break_15")) {
                                Icon(Icons.Default.Coffee, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("15 Min Pause", color = Color.White, fontWeight = FontWeight.SemiBold)
                            }
                            Skoolzz3DSecondaryButton(onClick = { onStartBreak(20) }) {
                                Text("20 Min Pause", fontWeight = FontWeight.SemiBold)
                            }
                            Skoolzz3DSecondaryButton(onClick = onStartLessonNow) {
                                Text("Unterricht jetzt", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            if (periods.isEmpty()) {
                item {
                    Skoolzz3DUnderglowCard(glowColor = SkyCyan) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Skoolzz3DIconBadgeTile(
                                icon = Icons.Default.Schedule,
                                iconTint = CobaltPrimary,
                                glowColor = SkyCyan,
                                size = 48.dp,
                                cornerRadius = 14.dp,
                                iconSize = 24.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Noch keine Stunden eingetragen (0)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    "Tippe oben rechts auf +, um eine Stunde anzulegen, oder nutze unten die KI-Stundenplan-Erkennung.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            items(periods, key = { it.id }) { p ->
                Skoolzz3DUnderglowCard(
                    glowColor = if (p.isCancelled) LocalSkoolzzColors.current.overdue else CobaltContainer
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = String.format(Locale.GERMAN, "%02d:%02d – %02d:%02d • %s", p.startHour, p.startMinute, p.endHour, p.endMinute, p.ceCode),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (p.isCancelled) LocalSkoolzzColors.current.overdue else TurquoiseNeon,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (p.isCancelled) "[AUSFALL] ${p.subjectName}" else p.subjectName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Raum ${p.room} • ${p.teacher}" + if (p.substitutionNote.isNotBlank()) " • Vertretung: ${p.substitutionNote}" else "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Skoolzz3DSecondaryButton(
                            onClick = { editingPeriod = p },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Raum oder Vertretung ändern", tint = CobaltPrimary, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            item {
                Skoolzz3DUnderglowCard(glowColor = WarningAmber) {
                    Text("KI-Stundenplan-Erkennung (Foto-, Datei- & Text-Import)", style = MaterialTheme.typography.labelMedium, color = CobaltPrimary, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    AiAttachmentBar(
                        attachments = timetableAttachments,
                        onAddAttachment = { timetableAttachments = timetableAttachments + it },
                        onRemoveAttachment = { id -> timetableAttachments = timetableAttachments.filterNot { it.id == id } },
                        title = "Stundenplan-Foto, Screenshot oder PDF/Datei anhängen"
                    )
                    Spacer(Modifier.height(10.dp))
                    Skoolzz3DTextField(
                        value = rawPlanText,
                        onValueChange = { rawPlanText = it },
                        label = "Optional: Stundenplan-Text einfügen",
                        singleLine = false,
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    Skoolzz3DPrimaryButton(
                        enabled = rawPlanText.isNotBlank() || timetableAttachments.isNotEmpty(),
                        onClick = { onAiImportTimetable(rawPlanText, timetableAttachments) },
                        modifier = Modifier.testTag("ai_import_timetable_button")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Mit KI erkennen", color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            if (aiState !is AiUiState.Idle) {
                item { AiOutputBannerCard(aiState = aiState, onDismiss = onClearAiState) }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun ComicBubbleGumCloudAnimation() {
    val transition = rememberInfiniteTransition(label = "smoke_cloud")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "drift"
    )
    Canvas(modifier = Modifier.size(width = 110.dp, height = 54.dp)) {
        // Harmless comic bubblegum-stick with colorful smoke clouds
        drawRoundRect(
            color = Color(0xFFF8FAFC),
            topLeft = Offset(8f, size.height * 0.58f),
            size = Size(38f, 10f),
            cornerRadius = CornerRadius(5f, 5f)
        )
        drawRoundRect(
            color = PinkAccent,
            topLeft = Offset(40f, size.height * 0.58f),
            size = Size(8f, 10f),
            cornerRadius = CornerRadius(3f, 3f)
        )
        val puffs = listOf(TurquoiseNeon, VioletAccent, PinkAccent)
        puffs.forEachIndexed { idx, color ->
            val progress = (drift + idx * 0.33f) % 1f
            val cx = 56f + progress * 48f
            val cy = size.height * 0.52f - progress * 34f
            drawCircle(
                color = color.copy(alpha = (1f - progress) * 0.7f),
                radius = 7f + progress * 9f,
                center = Offset(cx, cy)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PresentationsScreen(
    presentations: List<PresentationEntity>,
    aiState: AiUiState,
    onOpenMenu: () -> Unit,
    onBack: () -> Unit,
    onGenerateDeck: (String, List<String>, Int, String, List<AiAttachmentItem>) -> Unit,
    onUpdateSlides: (PresentationEntity, List<PresentationSlide>) -> Unit,
    onClearAiState: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    var topic by remember { mutableStateOf("") }
    var membersRaw by remember { mutableStateOf("") }
    var durationMin by remember { mutableIntStateOf(12) }
    var selectedTheme by remember { mutableStateOf("Türkis-Klinik Modern") }
    var deckAttachments by remember { mutableStateOf<List<AiAttachmentItem>>(emptyList()) }
    var absentMember by remember { mutableStateOf("") }
    var activeDeck by remember(presentations) { mutableStateOf(presentations.firstOrNull()) }
    var editingSlide by remember { mutableStateOf<PresentationSlide?>(null) }
    var viewOriginalUnchanged by remember { mutableStateOf(false) }
    var personalFilterMember by remember { mutableStateOf<String?>(null) }

    var ttsReady by remember { mutableStateOf(false) }
    var isSpeaking by remember { mutableStateOf(false) }
    var spokenTextQueue by remember { mutableStateOf("") }
    var spokenOffset by remember { mutableIntStateOf(0) }
    var lastRangeStart by remember { mutableIntStateOf(0) }

    val tts = remember {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.language = Locale.GERMAN
                engine?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {}
                    override fun onDone(utteranceId: String?) {
                        isSpeaking = false
                        spokenOffset = 0
                        lastRangeStart = 0
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        isSpeaking = false
                    }

                    override fun onRangeStart(utteranceId: String?, start: Int, end: Int, frame: Int) {
                        lastRangeStart = start
                    }
                })
                ttsReady = true
            }
        }
        engine
    }
    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    if (editingSlide != null && activeDeck != null) {
        val s = editingSlide!!
        var titleText by remember { mutableStateOf(s.title) }
        var scriptText by remember { mutableStateOf(s.speakerScript) }
        AlertDialog(
            onDismissRequest = { editingSlide = null },
            title = { Text("Folie #${s.slideNumber} bearbeiten") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Skoolzz3DTextField(value = titleText, onValueChange = { titleText = it }, label = "Folientitel", modifier = Modifier.fillMaxWidth())
                    Skoolzz3DTextField(value = scriptText, onValueChange = { scriptText = it }, label = "Sprechertext", singleLine = false, minLines = 3, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Skoolzz3DPrimaryButton(onClick = {
                    val parsed = decodeSlides(activeDeck!!.slidesJson).map {
                        if (it.slideNumber == s.slideNumber) it.copy(title = titleText, speakerScript = scriptText) else it
                    }
                    onUpdateSlides(activeDeck!!, parsed)
                    editingSlide = null
                }) { Text("Speichern", color = Color.White) }
            },
            dismissButton = { Skoolzz3DSecondaryButton(onClick = { editingSlide = null }) { Text("Abbrechen") } }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SectionTopBar(
            title = "KI-Präsentationen",
            subtitle = "Gruppenfolien, Sprechertexte & Quellen direkt auf Folien",
            onOpenMenu = onOpenMenu,
            onBack = onBack,
            eyebrowColor = CobaltPrimary,
            trailingAction = { Skoolzz3DBadgePill(text = "${presentations.size} Decks") }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Skoolzz3DUnderglowCard(glowColor = CobaltContainer) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Skoolzz3DIconBadgeTile(
                            icon = Icons.Default.Slideshow,
                            iconTint = CobaltPrimary,
                            glowColor = CobaltContainer,
                            size = 40.dp,
                            cornerRadius = 11.dp,
                            iconSize = 20.dp
                        )
                        Text("Neue Gruppenpräsentation erstellen", style = MaterialTheme.typography.titleMedium, color = CobaltPrimary, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(10.dp))
                    Skoolzz3DTextField(
                        value = topic,
                        onValueChange = { topic = it },
                        label = "Thema",
                        placeholder = "z. B. Vitalzeichenkontrolle & Früherkennung",
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Skoolzz3DTextField(
                        value = membersRaw,
                        onValueChange = { membersRaw = it },
                        label = "Teilnehmer (kommagetrennt)",
                        placeholder = "z. B. Name 1, Name 2, Name 3",
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Dauer: $durationMin Min", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        Skoolzz3DSecondaryButton(onClick = { durationMin = (durationMin - 2).coerceAtLeast(4) }) { Text("-2m", fontWeight = FontWeight.SemiBold) }
                        Skoolzz3DSecondaryButton(onClick = { durationMin = (durationMin + 2).coerceAtMost(45) }) { Text("+2m", fontWeight = FontWeight.SemiBold) }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("Design-Vorlage:", style = MaterialTheme.typography.labelSmall, color = CobaltPrimary, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("Türkis-Klinik Modern", "Minimal-Hell", "Anatomie-Dunkel").forEach { themeOption ->
                            FilterChip(
                                selected = selectedTheme == themeOption,
                                onClick = { selectedTheme = themeOption },
                                label = { Text(themeOption) }
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    AiAttachmentBar(
                        attachments = deckAttachments,
                        onAddAttachment = { deckAttachments = deckAttachments + it },
                        onRemoveAttachment = { id -> deckAttachments = deckAttachments.filterNot { it.id == id } },
                        title = "Quelle, Foto oder PDF für Folien anhängen (optional)"
                    )
                    Spacer(Modifier.height(10.dp))
                    Skoolzz3DPrimaryButton(
                        enabled = topic.isNotBlank() || deckAttachments.isNotEmpty(),
                        onClick = {
                            val list = membersRaw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.ifEmpty { listOf("Team PFA") }
                            val effectiveTopic = topic.trim().ifBlank { deckAttachments.firstOrNull()?.displayName ?: "Lernpräsentation" }
                            onGenerateDeck(effectiveTopic, list, durationMin, selectedTheme, deckAttachments)
                        },
                        modifier = Modifier.fillMaxWidth().testTag("generate_presentation_button")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Präsentation aus Schulmaterialien generieren", color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            if (aiState !is AiUiState.Idle) {
                item { AiOutputBannerCard(aiState = aiState, onDismiss = onClearAiState) }
            }

            activeDeck?.let { deck ->
                val rawSlides = if (viewOriginalUnchanged && deck.originalSlidesJson.isNotBlank()) {
                    decodeSlides(deck.originalSlidesJson)
                } else {
                    decodeSlides(deck.slidesJson)
                }
                val isPersonalReadOnly = personalFilterMember != null
                val displayedSlides = if (personalFilterMember != null) {
                    rawSlides.filter { it.assignedMember == personalFilterMember }
                } else {
                    rawSlides
                }
                val allMembers = decodeSlides(deck.slidesJson).map { it.assignedMember }.distinct()
                val overviewRows = decodeGroupOverview(deck.groupOverviewJson)

                item {
                    Skoolzz3DUnderglowCard(glowColor = TurquoiseGlow) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(deck.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("${deck.participantCount} Personen • ${deck.totalDurationMinutes} Min • ${deck.themeName}", style = MaterialTheme.typography.labelMedium, color = TurquoiseNeon)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Skoolzz3DSecondaryButton(
                                    onClick = {
                                        val pdf = PresentationExporter.exportLandscapePdf(context, deck.title, deck.ceCode, rawSlides)
                                        if (pdf != null) {
                                            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", pdf)
                                            val send = Intent(Intent.ACTION_SEND).apply {
                                                type = "application/pdf"
                                                putExtra(Intent.EXTRA_STREAM, uri)
                                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                            }
                                            context.startActivity(Intent.createChooser(send, "Präsentation als PDF teilen"))
                                        }
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                ) { Text("PDF", fontWeight = FontWeight.SemiBold) }
                                Skoolzz3DSecondaryButton(
                                    onClick = {
                                        val pptx = PresentationExporter.exportPptx(context, deck.title, rawSlides)
                                        if (pptx != null) {
                                            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", pptx)
                                            val send = Intent(Intent.ACTION_SEND).apply {
                                                type = "application/vnd.openxmlformats-officedocument.presentationml.presentation"
                                                putExtra(Intent.EXTRA_STREAM, uri)
                                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                            }
                                            context.startActivity(Intent.createChooser(send, "PowerPoint (.pptx) teilen"))
                                        }
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                ) { Text(".pptx", fontWeight = FontWeight.SemiBold) }
                                IconButton(onClick = {
                                    val summary = buildString {
                                        appendLine("${deck.title} (Klasse PFA 26.27b)")
                                        rawSlides.forEach {
                                            appendLine("\nFolie ${it.slideNumber}: ${it.title} [${it.assignedMember}]")
                                            appendLine("Sprechertext: ${it.speakerScript}")
                                            appendLine("Quelle: ${it.sourceCitation}")
                                        }
                                    }
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, deck.title)
                                        putExtra(Intent.EXTRA_TEXT, summary)
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Präsentation teilen (Gmail / WhatsApp)"))
                                }) {
                                    Icon(Icons.Default.Share, contentDescription = "Text teilen", tint = CobaltPrimary)
                                }
                            }
                        }

                        if (overviewRows.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            Surface(color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f), shape = RoundedCornerShape(12.dp)) {
                                Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("Gruppenübersicht (Gesamt: ${deck.totalDurationMinutes} Min)", style = MaterialTheme.typography.labelMedium, color = TurquoiseNeon, fontWeight = FontWeight.Bold)
                                    overviewRows.forEach { row ->
                                        Text(
                                            text = "• ${row.member}: Folien ${row.slides} • ${row.minutes} Min",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Skoolzz3DPrimaryButton(onClick = {
                                viewOriginalUnchanged = false
                                personalFilterMember = null
                            }) { Text("Team-Deck", color = Color.White, fontWeight = FontWeight.SemiBold) }
                            Skoolzz3DSecondaryButton(onClick = {
                                viewOriginalUnchanged = !viewOriginalUnchanged
                                personalFilterMember = null
                            }) {
                                Text(if (viewOriginalUnchanged) "Original aktiv" else "Original", fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("Persönliche Version (schreibgeschützt, verändert Original nicht):", style = MaterialTheme.typography.labelSmall)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            allMembers.forEach { m ->
                                Skoolzz3DSecondaryButton(onClick = {
                                    viewOriginalUnchanged = false
                                    personalFilterMember = if (personalFilterMember == m) null else m
                                }) { Text(m) }
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                        Text("Abwesendes Mitglied für TTS-Vorlesen wählen:", style = MaterialTheme.typography.labelSmall)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            allMembers.forEach { m ->
                                Skoolzz3DSecondaryButton(onClick = {
                                    absentMember = m
                                    spokenOffset = 0
                                    lastRangeStart = 0
                                }) { Text(m) }
                            }
                        }
                        if (absentMember.isNotBlank() && ttsReady) {
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Skoolzz3DPrimaryButton(onClick = {
                                    if (isSpeaking) {
                                        tts.stop()
                                        isSpeaking = false
                                        spokenOffset = (spokenOffset + lastRangeStart - 45).coerceAtLeast(0)
                                    } else {
                                        val memberIdx = allMembers.indexOf(absentMember).coerceAtLeast(0)
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                                            val germanVoices = tts.voices?.filter { it.locale?.language == "de" }?.sortedBy { it.name }.orEmpty()
                                            if (germanVoices.isNotEmpty()) {
                                                tts.voice = germanVoices[memberIdx % germanVoices.size]
                                            }
                                        }
                                        val script = rawSlides.filter { it.assignedMember == absentMember }.joinToString(". ") { it.speakerScript }
                                        spokenTextQueue = script
                                        val toSpeak = script.drop(spokenOffset.coerceAtMost(script.length))
                                        lastRangeStart = 0
                                        tts.speak(toSpeak, TextToSpeech.QUEUE_FLUSH, null, "absent_tts")
                                        isSpeaking = true
                                    }
                                }) {
                                    Icon(if (isSpeaking) Icons.Default.Pause else Icons.Default.RecordVoiceOver, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (isSpeaking) "Pause (-3s)" else "$absentMember vorlesen", color = Color.White, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }

                items(displayedSlides, key = { it.slideNumber }) { s ->
                    val badgeColor = runCatching { Color(android.graphics.Color.parseColor(s.memberColorHex)) }.getOrDefault(TurquoiseNeon)
                    Skoolzz3DUnderglowCard(glowColor = badgeColor) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Folie ${s.slideNumber} • ${s.assignedMember} (${s.estimatedMinutes} Min)", style = MaterialTheme.typography.labelMedium, color = badgeColor, fontWeight = FontWeight.Bold)
                            if (!viewOriginalUnchanged && !isPersonalReadOnly) {
                                IconButton(onClick = { editingSlide = s }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Folie bearbeiten", tint = CobaltPrimary)
                                }
                            }
                        }
                        Text(s.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        s.bulletPoints.forEach { bp ->
                            Text("• $bp", style = MaterialTheme.typography.bodyMedium)
                        }
                        Spacer(Modifier.height(6.dp))
                        Surface(color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.52f), shape = RoundedCornerShape(10.dp)) {
                            Text("Sprechertext: ${s.speakerScript}", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(8.dp))
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("Quelle: ${s.sourceCitation}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } ?: item {
                Skoolzz3DUnderglowCard(glowColor = SkyCyan) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Skoolzz3DIconBadgeTile(
                            icon = Icons.Default.Slideshow,
                            iconTint = CobaltPrimary,
                            glowColor = SkyCyan,
                            size = 48.dp,
                            cornerRadius = 14.dp,
                            iconSize = 24.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Noch keine Präsentation erstellt (0)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                "Gib oben Thema, Gruppenmitglieder und Design ein, um ein Foliendeck mit Sprechertexten und Export (.pdf / .pptx) zu erzeugen.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

private data class GroupOverviewRow(
    val member: String,
    val slides: String,
    val minutes: Int
)

private fun decodeGroupOverview(json: String): List<GroupOverviewRow> {
    return runCatching {
        val obj = JSONObject(json)
        val arr = obj.optJSONArray("members") ?: return emptyList()
        (0 until arr.length()).map { i ->
            val m = arr.getJSONObject(i)
            GroupOverviewRow(
                member = m.optString("member", "Team"),
                slides = m.optString("slides", ""),
                minutes = m.optInt("minutes", 0)
            )
        }
    }.getOrDefault(emptyList())
}

private fun decodeSlides(json: String): List<PresentationSlide> {
    return runCatching {
        val arr = JSONArray(json)
        (0 until arr.length()).map { i ->
            val o: JSONObject = arr.getJSONObject(i)
            val bArr = o.optJSONArray("bulletPoints")
            val bullets = if (bArr != null) (0 until bArr.length()).map { bArr.getString(it) } else emptyList()
            PresentationSlide(
                slideNumber = o.optInt("slideNumber", i + 1),
                title = o.optString("title", "Folie ${i + 1}"),
                bulletPoints = bullets,
                assignedMember = o.optString("assignedMember", "Team"),
                memberColorHex = o.optString("memberColorHex", "#00E5CC"),
                speakerScript = o.optString("speakerScript", ""),
                estimatedMinutes = o.optInt("estimatedMinutes", 2),
                sourceCitation = o.optString("sourceCitation", "PFA 26.27b")
            )
        }
    }.getOrDefault(emptyList())
}
