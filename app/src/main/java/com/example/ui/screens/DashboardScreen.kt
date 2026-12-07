package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.GroupWork
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.HomeworkEntity
import com.example.data.local.LearningMaterialEntity
import com.example.data.local.SubjectPeriodEntity
import com.example.data.preferences.DashboardTileId
import com.example.data.preferences.DashboardTileLayout
import com.example.data.preferences.UserSettingsState
import com.example.ui.AppSection
import com.example.ui.SystemStatusInfo
import com.example.ui.components.NeonGlassCard
import com.example.ui.theme.LocalSkoolzzColors
import com.example.ui.theme.PinkAccent
import com.example.ui.theme.TurquoiseNeon
import com.example.ui.theme.VioletAccent
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    status: SystemStatusInfo,
    settings: UserSettingsState,
    periods: List<SubjectPeriodEntity>,
    homework: List<HomeworkEntity>,
    recentMaterials: List<LearningMaterialEntity>,
    nowMillis: Long,
    isEditMode: Boolean,
    breakDismissed: Boolean,
    onOpenMenu: () -> Unit,
    onOpenSearch: () -> Unit,
    onToggleEditMode: (Boolean) -> Unit,
    onMoveTile: (Int, Int) -> Unit,
    onToggleTileSpan: (DashboardTileId) -> Unit,
    onResetLayout: () -> Unit,
    onNavigate: (AppSection) -> Unit,
    onOpenMaterial: (Long) -> Unit,
    onStartBreak: () -> Unit,
    onStartLessonNow: () -> Unit,
    onDismissBreakPrompt: () -> Unit,
    onStartNpcMode: () -> Unit
) {
    var showResetConfirm by remember { mutableStateOf(false) }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Standardlayout wiederherstellen?") },
            text = { Text("Nur die Dashboard-Anordnung wird auf das Standardlayout zurückgesetzt. Alle Lerninhalte bleiben unverändert.") },
            confirmButton = {
                Button(onClick = {
                    onResetLayout()
                    showResetConfirm = false
                }) { Text("Zurücksetzen") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Abbrechen") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp)
    ) {
        // Fixed Top Header + Central Search Bar (exclusively on Dashboard!)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = LocalSkoolzzColors.current.glassSurface,
                border = BorderStroke(1.dp, LocalSkoolzzColors.current.neonBorder)
            ) {
                IconButton(
                    onClick = onOpenMenu,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("menu_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Menü öffnen",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Pinned Search Bar (tapping opens fullscreen search modal; no voice icon per spec)
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .clickable(onClick = onOpenSearch)
                    .testTag("dashboard_search_bar"),
                shape = RoundedCornerShape(24.dp),
                color = LocalSkoolzzColors.current.glassSurface,
                border = BorderStroke(1.2.dp, LocalSkoolzzColors.current.neonBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Suche öffnen",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Alles durchsuchen (PDF, CE, Fachbuch, Docs)…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(
                onClick = onStartNpcMode,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("npc_mode_button")
            ) {
                Icon(
                    imageVector = Icons.Default.GroupWork,
                    contentDescription = "NPC-Hintergrundmodus starten",
                    tint = VioletAccent
                )
            }

            if (isEditMode) {
                IconButton(
                    onClick = { showResetConfirm = true },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("reset_layout_button")
                ) {
                    Icon(Icons.Default.RestartAlt, contentDescription = "Standardlayout wiederherstellen", tint = PinkAccent)
                }
                FilledTonalButton(
                    onClick = { onToggleEditMode(false) },
                    modifier = Modifier.testTag("edit_done_button")
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Fertig")
                }
            } else {
                IconButton(
                    onClick = { onToggleEditMode(true) },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("edit_dashboard_button")
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "Dashboard bearbeiten", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // Responsive Grid fitting cleanly on screen
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 600.dp
            val columns = if (isWide) 2 else 1

            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                settings.dashboardLayout.forEachIndexed { index, tile ->
                    val spanCount = if (isWide) tile.spanColumns.coerceIn(1, 2) else 1
                    item(
                        key = tile.id.name,
                        span = { GridItemSpan(spanCount) }
                    ) {
                        DashboardTileContainer(
                            tile = tile,
                            index = index,
                            total = settings.dashboardLayout.size,
                            isEditMode = isEditMode,
                            isWideScreen = isWide,
                            onMoveUp = { onMoveTile(index, -1) },
                            onMoveDown = { onMoveTile(index, 1) },
                            onToggleWidth = { onToggleTileSpan(tile.id) }
                        ) {
                            when (tile.id) {
                                DashboardTileId.CLOCK_DATE -> ClockAndDateTile(
                                    status = status,
                                    isSchoolMode = settings.isSchoolModeActive,
                                    onOpenSchoolMode = { onNavigate(AppSection.SCHULMODUS) }
                                )
                                DashboardTileId.TIMETABLE -> TimetableTile(
                                    periods = periods,
                                    settings = settings,
                                    nowMillis = nowMillis,
                                    breakDismissed = breakDismissed,
                                    onOpenTimetable = { onNavigate(AppSection.STUNDENPLAN) },
                                    onStartBreak = onStartBreak,
                                    onStartLessonNow = onStartLessonNow,
                                    onDismissBreakPrompt = onDismissBreakPrompt
                                )
                                DashboardTileId.HOMEWORK -> HomeworkTile(
                                    homework = homework,
                                    nowMillis = nowMillis,
                                    onOpenHomeworkArea = { onNavigate(AppSection.CE_LERNORDNER) }
                                )
                                DashboardTileId.RECENT_MATERIALS -> RecentMaterialsTile(
                                    recentMaterials = recentMaterials,
                                    onOpenMaterial = onOpenMaterial
                                )
                                DashboardTileId.QUICK_LINKS -> QuickLinksTile(
                                    onNavigate = onNavigate
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardTileContainer(
    tile: DashboardTileLayout,
    index: Int,
    total: Int,
    isEditMode: Boolean,
    isWideScreen: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onToggleWidth: () -> Unit,
    content: @Composable () -> Unit
) {
    Column {
        AnimatedVisibility(visible = isEditMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = tile.id.title,
                    style = MaterialTheme.typography.labelMedium,
                    color = TurquoiseNeon
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (isWideScreen) {
                        IconButton(onClick = onToggleWidth, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Default.SwapHoriz, contentDescription = "Breite ändern", tint = PinkAccent, modifier = Modifier.size(18.dp))
                        }
                    }
                    IconButton(onClick = onMoveUp, enabled = index > 0, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.ArrowUpward, contentDescription = "Nach oben", tint = if (index > 0) TurquoiseNeon else Color.Gray, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onMoveDown, enabled = index < total - 1, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.ArrowDownward, contentDescription = "Nach unten", tint = if (index < total - 1) TurquoiseNeon else Color.Gray, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
        content()
    }
}

@Composable
private fun ClockAndDateTile(
    status: SystemStatusInfo,
    isSchoolMode: Boolean,
    onOpenSchoolMode: () -> Unit
) {
    NeonGlassCard(
        modifier = Modifier.fillMaxWidth().testTag("tile_clock_date")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                // Large digital clock without seconds + weekday, day and month without year
                Text(
                    text = status.clockText,
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = status.dateNoYearText,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Klasse PFA 26.27b • Pflegefachassistenz",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            OutlinedButton(
                onClick = onOpenSchoolMode,
                border = BorderStroke(1.dp, if (isSchoolMode) PinkAccent else LocalSkoolzzColors.current.neonBorder),
                modifier = Modifier.testTag("school_mode_chip")
            ) {
                Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (isSchoolMode) "Schulmodus aktiv" else "Schulanfang")
            }
        }
    }
}

@Composable
private fun TimetableTile(
    periods: List<SubjectPeriodEntity>,
    settings: UserSettingsState,
    nowMillis: Long,
    breakDismissed: Boolean,
    onOpenTimetable: () -> Unit,
    onStartBreak: () -> Unit,
    onStartLessonNow: () -> Unit,
    onDismissBreakPrompt: () -> Unit
) {
    val cal = remember(nowMillis) { Calendar.getInstance().apply { timeInMillis = nowMillis } }
    val nowMinutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    val activePeriods = periods.filter { !it.isCancelled }
    val currentPeriod = activePeriods.firstOrNull { p ->
        val start = p.startHour * 60 + p.startMinute
        val end = p.endHour * 60 + p.endMinute
        nowMinutes in start..end
    } ?: activePeriods.firstOrNull { (it.startHour * 60 + it.startMinute) > nowMinutes } ?: activePeriods.firstOrNull()

    val nextPeriod = if (currentPeriod != null) {
        val idx = activePeriods.indexOf(currentPeriod)
        activePeriods.getOrNull(idx + 1)
    } else null

    val breakEndMillis = settings.breakStartMillis + settings.breakDurationMinutes * 60_000L
    val isBreakRunning = settings.breakStartMillis > 0L && nowMillis < breakEndMillis
    val remainingBreakSec = ((breakEndMillis - nowMillis) / 1000L).coerceAtLeast(0L)

    val minutesToEnd = currentPeriod?.let { (it.endHour * 60 + it.endMinute) - nowMinutes } ?: 99
    val showBreakStartHint = !isBreakRunning && minutesToEnd in 1..10
    val showDecisionPrompt = !isBreakRunning && !breakDismissed && minutesToEnd in 1..5

    val progress = if (currentPeriod != null) {
        val start = (currentPeriod.startHour * 60 + currentPeriod.startMinute).toFloat()
        val end = (currentPeriod.endHour * 60 + currentPeriod.endMinute).toFloat()
        val total = (end - start).coerceAtLeast(1f)
        ((nowMinutes - start) / total).coerceIn(0f, 1f)
    } else 0f

    NeonGlassCard(
        modifier = Modifier.fillMaxWidth().testTag("tile_timetable"),
        onClick = onOpenTimetable
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Stundenplan", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text(
                text = currentPeriod?.let { String.format(Locale.GERMAN, "%02d:%02d – %02d:%02d", it.startHour, it.startMinute, it.endHour, it.endMinute) } ?: if (periods.isEmpty()) "0 Stunden" else "Planfrei",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(6.dp))

        if (isBreakRunning) {
            val min = remainingBreakSec / 60
            val sec = remainingBreakSec % 60
            Text(
                text = String.format(Locale.GERMAN, "Pause läuft • %02d:%02d", min, sec),
                style = MaterialTheme.typography.titleLarge,
                color = PinkAccent
            )
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { 1f - (remainingBreakSec.toFloat() / (settings.breakDurationMinutes * 60f).coerceAtLeast(1f)) },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                color = PinkAccent
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = onStartLessonNow
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Pause beenden")
            }
        } else if (currentPeriod != null) {
            Text(
                text = currentPeriod.subjectName,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${currentPeriod.ceCode} • Raum ${currentPeriod.room}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(8.dp))
            if (nextPeriod != null) {
                Text(
                    text = "Danach: ${nextPeriod.subjectName} (${nextPeriod.teacher})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (showBreakStartHint) {
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(onClick = onStartBreak) {
                        Icon(Icons.Default.Coffee, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (showDecisionPrompt) "Pause jetzt beginnen" else "Pause starten")
                    }
                    if (showDecisionPrompt) {
                        OutlinedButton(onClick = onDismissBreakPrompt) {
                            Text("Nein, weiter Unterricht")
                        }
                    }
                }
            }
        } else {
            Text(
                text = "Noch kein Stundenplan eingerichtet (0)",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Tippen, um Stunden manuell hinzuzufügen oder per Foto-/Text-KI zu erkennen.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun HomeworkTile(
    homework: List<HomeworkEntity>,
    nowMillis: Long,
    onOpenHomeworkArea: () -> Unit
) {
    val ext = LocalSkoolzzColors.current
    val openTasks = remember(homework) {
        homework.filter { !it.isCompleted }.sortedBy { it.dueEpochMillis }
    }
    val dateFmt = remember { SimpleDateFormat("dd.MM.", Locale.GERMAN) }

    NeonGlassCard(
        modifier = Modifier.fillMaxWidth().testTag("tile_homework"),
        onClick = onOpenHomeworkArea
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Hausaufgaben", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text("${openTasks.size} offen", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(8.dp))
        if (homework.isEmpty()) {
            Text(
                text = "Noch keine Hausaufgaben eingetragen (0).",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else if (openTasks.isEmpty()) {
            Text(
                text = "Alle Aufgaben erledigt.",
                style = MaterialTheme.typography.bodyMedium,
                color = ext.success
            )
        } else {
            openTasks.take(3).forEach { task ->
                val isOverdue = task.dueEpochMillis < nowMillis
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isOverdue) ext.overdue else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = task.ceCode,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = (if (isOverdue) ext.overdue else MaterialTheme.colorScheme.primary).copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = (if (isOverdue) "Überfällig " else "") + dateFmt.format(Date(task.dueEpochMillis)),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isOverdue) ext.overdue else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
            // Note: Explicitly NO manual "Erledigt" button inside the Dashboard Homework tile per spec!
        }
    }
}

@Composable
private fun RecentMaterialsTile(
    recentMaterials: List<LearningMaterialEntity>,
    onOpenMaterial: (Long) -> Unit
) {
    NeonGlassCard(modifier = Modifier.fillMaxWidth().testTag("tile_recent_materials")) {
        Text("Letzte 3 Lernmaterialien", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(8.dp))
        if (recentMaterials.isEmpty()) {
            Text("Noch keine Lernmaterialien geöffnet.", style = MaterialTheme.typography.bodyMedium)
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                recentMaterials.take(3).forEach { item ->
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onOpenMaterial(item.id) },
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, LocalSkoolzzColors.current.neonBorder.copy(alpha = 0.35f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = item.ceCode,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickLinksTile(
    onNavigate: (AppSection) -> Unit
) {
    // Exactly 6 fixed quick shortcuts with icon & text (no user customization or AI suggestions per spec)
    val shortcuts: List<Triple<String, ImageVector, AppSection>> = listOf(
        Triple("Fachbuch", Icons.AutoMirrored.Filled.MenuBook, AppSection.FACHBUCH),
        Triple("CE-Ordner", Icons.Default.FolderSpecial, AppSection.CE_LERNORDNER),
        Triple("Collegeblock", Icons.Default.EditNote, AppSection.DOCS_BLOCK),
        Triple("Arbeitsblätter", Icons.Default.Description, AppSection.DOCS_BLOCK),
        Triple("Scanner", Icons.Default.DocumentScanner, AppSection.SCANNER),
        Triple("KI-Decks", Icons.Default.Slideshow, AppSection.PRESENTATIONS)
    )

    NeonGlassCard(modifier = Modifier.fillMaxWidth().testTag("tile_quick_links")) {
        Text("Schnellzugriffe", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            shortcuts.take(3).forEach { (label, icon, section) ->
                QuickShortcutPill(label, icon, Modifier.weight(1f)) { onNavigate(section) }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            shortcuts.drop(3).forEach { (label, icon, section) ->
                QuickShortcutPill(label, icon, Modifier.weight(1f)) { onNavigate(section) }
            }
        }
    }
}

@Composable
private fun QuickShortcutPill(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("shortcut_$label"),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, LocalSkoolzzColors.current.neonBorder.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
