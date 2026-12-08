package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.CalendarMonth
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
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.HomeworkEntity
import com.example.data.local.LearningMaterialEntity
import com.example.data.local.SubjectPeriodEntity
import com.example.data.preferences.DashboardTileId
import com.example.data.preferences.DashboardTileLayout
import com.example.data.preferences.UserSettingsState
import com.example.ui.AppSection
import com.example.ui.SystemStatusInfo
import com.example.ui.components.NeonGlassCard
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.LightOutlineVariant
import com.example.ui.theme.LightSurfaceLow
import com.example.ui.theme.LocalSkoolzzColors
import com.example.ui.theme.PinkAccent
import com.example.ui.theme.TurquoiseNeon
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
    val ext = LocalSkoolzzColors.current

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
                .padding(top = 4.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (ext.isDark) ext.glassSurface else Color.White.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, if (ext.isDark) ext.neonBorder else LightOutlineVariant.copy(alpha = 0.6f)),
                shadowElevation = if (ext.isDark) 0.dp else 4.dp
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
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onOpenSearch)
                    .testTag("dashboard_search_bar"),
                shape = RoundedCornerShape(16.dp),
                color = if (ext.isDark) ext.glassSurface else Color.White.copy(alpha = 0.90f),
                border = BorderStroke(1.dp, if (ext.isDark) ext.neonBorder else LightOutlineVariant.copy(alpha = 0.65f)),
                shadowElevation = if (ext.isDark) 0.dp else 4.dp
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
                        text = "Fachbuch, CE-Ordner oder Notizen durchsuchen…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (ext.isDark) ext.glassSurface else Color.White.copy(alpha = 0.86f),
                border = BorderStroke(1.dp, if (ext.isDark) ext.neonBorder.copy(alpha = 0.5f) else Color.White),
                shadowElevation = if (ext.isDark) 0.dp else 3.dp
            ) {
                IconButton(
                    onClick = onStartNpcMode,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("npc_mode_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.GroupWork,
                        contentDescription = "NPC-Hintergrundmodus starten",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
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
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (ext.isDark) ext.glassSurface else Color.White.copy(alpha = 0.86f),
                    border = BorderStroke(1.dp, if (ext.isDark) ext.neonBorder.copy(alpha = 0.5f) else Color.White),
                    shadowElevation = if (ext.isDark) 0.dp else 3.dp
                ) {
                    IconButton(
                        onClick = { onToggleEditMode(true) },
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("edit_dashboard_button")
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = "Dashboard bearbeiten", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        // Responsive 2x2 Desktop Widget Grid + App Icon Launcher Grid
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 600.dp
            val columns = if (isWide) 2 else 1

            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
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
                                    fachbuchLastPage = settings.fachbuchLastPage,
                                    fachbuchTotalPages = settings.fachbuchTotalPages,
                                    onOpenFachbuch = { onNavigate(AppSection.FACHBUCH) },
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
                                    onOpenMaterial = onOpenMaterial,
                                    onOpenSearch = onOpenSearch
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
                    color = MaterialTheme.colorScheme.primary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (isWideScreen) {
                        IconButton(onClick = onToggleWidth, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Default.SwapHoriz, contentDescription = "Breite ändern", tint = PinkAccent, modifier = Modifier.size(18.dp))
                        }
                    }
                    IconButton(onClick = onMoveUp, enabled = index > 0, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.ArrowUpward, contentDescription = "Nach oben", tint = if (index > 0) MaterialTheme.colorScheme.primary else Color.Gray, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onMoveDown, enabled = index < total - 1, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.ArrowDownward, contentDescription = "Nach unten", tint = if (index < total - 1) MaterialTheme.colorScheme.primary else Color.Gray, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
        content()
    }
}

@Composable
private fun SplitPaneGlassWidget(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    leftPane: @Composable () -> Unit,
    rightPane: @Composable () -> Unit
) {
    val ext = LocalSkoolzzColors.current
    val shape = RoundedCornerShape(24.dp)
    val baseMod = if (onClick != null) {
        modifier.clip(shape).clickable(onClick = onClick)
    } else modifier

    Surface(
        modifier = baseMod.fillMaxWidth(),
        shape = shape,
        color = ext.glassSurface,
        border = BorderStroke(1.dp, if (ext.isDark) ext.neonBorder else Color.White.copy(alpha = 0.96f)),
        shadowElevation = if (ext.isDark) 2.dp else 10.dp
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val sideBySide = maxWidth >= 340.dp
            if (sideBySide) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                ) {
                    Surface(
                        color = if (ext.isDark) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f) else LightSurfaceLow.copy(alpha = 0.85f),
                        modifier = Modifier
                            .width(126.dp)
                            .fillMaxHeight()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            leftPane()
                        }
                    }
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(LightOutlineVariant.copy(alpha = 0.4f))
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rightPane()
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    leftPane()
                    HorizontalDivider(color = LightOutlineVariant.copy(alpha = 0.4f))
                    rightPane()
                }
            }
        }
    }
}

@Composable
private fun WidgetBadgePill(text: String) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun ClockAndDateTile(
    status: SystemStatusInfo,
    isSchoolMode: Boolean,
    fachbuchLastPage: Int,
    fachbuchTotalPages: Int,
    onOpenFachbuch: () -> Unit,
    onOpenSchoolMode: () -> Unit
) {
    val ext = LocalSkoolzzColors.current
    SplitPaneGlassWidget(
        modifier = Modifier.testTag("tile_clock_date"),
        onClick = onOpenFachbuch,
        leftPane = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color.White),
                    shadowElevation = 6.dp
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_fachbuch_cover_1796644911234),
                        contentDescription = "Fachbuch Pflegefachassistenz Cover",
                        modifier = Modifier.size(width = 76.dp, height = 106.dp),
                        contentScale = ContentScale.Crop
                    )
                }
                Text(
                    text = "$fachbuchLastPage / $fachbuchTotalPages S.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        },
        rightPane = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "HEUTE IM LERNFOKUS",
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberTertiary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = status.clockText,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${status.dateNoYearText} • Klasse PFA 26.27b",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                WidgetBadgePill("$fachbuchTotalPages S.")
            }

            HorizontalDivider(color = LightOutlineVariant.copy(alpha = 0.4f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isSchoolMode) "Kiosk-Schutz aktiv" else "Gesamtausgabe bereit",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (ext.isDark) TurquoiseNeon else AmberTertiary
                )
                OutlinedButton(
                    onClick = onOpenSchoolMode,
                    border = BorderStroke(1.dp, if (isSchoolMode) PinkAccent else MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                    modifier = Modifier.testTag("school_mode_chip")
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(if (isSchoolMode) "Schulmodus aktiv" else "Schulanfang")
                }
            }
        }
    )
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
    val ext = LocalSkoolzzColors.current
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

    SplitPaneGlassWidget(
        modifier = Modifier.testTag("tile_timetable"),
        onClick = onOpenTimetable,
        leftPane = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (ext.isDark) MaterialTheme.colorScheme.surface else Color.White,
                    border = BorderStroke(1.dp, Color.White),
                    shadowElevation = 5.dp,
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = CobaltPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Text(
                    text = activePeriods.size.toString(),
                    style = MaterialTheme.typography.headlineLarge,
                    color = CobaltPrimary
                )
                Text(
                    text = "Stunden heute",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
            }
        },
        rightPane = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "HEUTE IM STUNDENPLAN",
                        style = MaterialTheme.typography.labelSmall,
                        color = CobaltPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Stundenplan",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                WidgetBadgePill(
                    currentPeriod?.let {
                        String.format(Locale.GERMAN, "%02d:%02d–%02d:%02d", it.startHour, it.startMinute, it.endHour, it.endMinute)
                    } ?: "${periods.size} Stunden"
                )
            }

            if (isBreakRunning) {
                val min = remainingBreakSec / 60
                val sec = remainingBreakSec % 60
                Text(
                    text = String.format(Locale.GERMAN, "Pause läuft • %02d:%02d", min, sec),
                    style = MaterialTheme.typography.titleMedium,
                    color = PinkAccent
                )
                LinearProgressIndicator(
                    progress = { 1f - (remainingBreakSec.toFloat() / (settings.breakDurationMinutes * 60f).coerceAtLeast(1f)) },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                    color = PinkAccent
                )
                Button(onClick = onStartLessonNow) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Pause beenden")
                }
            } else if (currentPeriod != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (ext.isDark) MaterialTheme.colorScheme.surfaceVariant else Color.White.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, LightOutlineVariant.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = currentPeriod.subjectName,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${currentPeriod.ceCode} • Raum ${currentPeriod.room}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CobaltPrimary
                        )
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                            color = CobaltPrimary
                        )
                        if (nextPeriod != null) {
                            Text(
                                text = "Danach: ${nextPeriod.subjectName} (${nextPeriod.teacher})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                if (showBreakStartHint) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(onClick = onStartBreak) {
                            Icon(Icons.Default.Coffee, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (showDecisionPrompt) "Pause jetzt" else "Pause starten")
                        }
                        if (showDecisionPrompt) {
                            OutlinedButton(onClick = onDismissBreakPrompt) {
                                Text("Weiter")
                            }
                        }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (ext.isDark) MaterialTheme.colorScheme.surfaceVariant else Color.White.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, LightOutlineVariant.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                        Text(
                            text = "Noch kein Stundenplan eingerichtet (0)",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Tippen, um Stunden anzulegen oder per KI zu erkennen.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    )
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

    SplitPaneGlassWidget(
        modifier = Modifier.testTag("tile_homework"),
        onClick = onOpenHomeworkArea,
        leftPane = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (ext.isDark) MaterialTheme.colorScheme.surface else Color.White,
                    border = BorderStroke(1.dp, Color.White),
                    shadowElevation = 5.dp,
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.AssignmentTurnedIn,
                            contentDescription = null,
                            tint = TurquoiseNeon,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Text(
                    text = openTasks.size.toString(),
                    style = MaterialTheme.typography.headlineLarge,
                    color = TurquoiseNeon
                )
                Text(
                    text = "Offene Aufgaben",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
            }
        },
        rightPane = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "AUFGABEN & ABGABEN",
                        style = MaterialTheme.typography.labelSmall,
                        color = TurquoiseNeon,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Hausaufgaben",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                WidgetBadgePill("${openTasks.size} offen")
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (ext.isDark) MaterialTheme.colorScheme.surfaceVariant else Color.White.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, LightOutlineVariant.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                            color = ext.success,
                            fontWeight = FontWeight.SemiBold
                        )
                    } else {
                        openTasks.take(3).forEach { task ->
                            val isOverdue = task.dueEpochMillis < nowMillis
                            Row(
                                modifier = Modifier.fillMaxWidth(),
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
                                    shape = RoundedCornerShape(8.dp),
                                    color = (if (isOverdue) ext.overdue else CobaltPrimary).copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = (if (isOverdue) "Überfällig " else "") + dateFmt.format(Date(task.dueEpochMillis)),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isOverdue) ext.overdue else CobaltPrimary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            // Note: Explicitly NO manual "Erledigt" button inside the Dashboard Homework tile per spec!
        }
    )
}

@Composable
private fun RecentMaterialsTile(
    recentMaterials: List<LearningMaterialEntity>,
    onOpenMaterial: (Long) -> Unit,
    onOpenSearch: () -> Unit
) {
    val ext = LocalSkoolzzColors.current
    SplitPaneGlassWidget(
        modifier = Modifier.testTag("tile_recent_materials"),
        leftPane = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (ext.isDark) MaterialTheme.colorScheme.surface else Color.White,
                    border = BorderStroke(1.dp, Color.White),
                    shadowElevation = 5.dp,
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.DocumentScanner,
                            contentDescription = null,
                            tint = AmberTertiary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Text(
                    text = recentMaterials.take(3).size.toString(),
                    style = MaterialTheme.typography.headlineLarge,
                    color = AmberTertiary
                )
                Text(
                    text = "Zuletzt offen",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
            }
        },
        rightPane = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "WERKBANK-ABLAGE",
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberTertiary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Letzte 3 Lernmaterialien",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                WidgetBadgePill("${recentMaterials.take(3).size} aktiv")
            }

            if (recentMaterials.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (ext.isDark) MaterialTheme.colorScheme.surfaceVariant else Color.White.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, LightOutlineVariant.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth().clickable { onOpenSearch() }
                ) {
                    Text(
                        text = "Noch keine Lernmaterialien geöffnet (0). Tippen für Suche.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    recentMaterials.take(3).forEach { item ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onOpenMaterial(item.id) },
                            color = if (ext.isDark) MaterialTheme.colorScheme.surfaceVariant else Color.White.copy(alpha = 0.92f),
                            border = BorderStroke(1.dp, LightOutlineVariant.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = item.ceCode,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CobaltPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.bodySmall,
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
    )
}

@Composable
private fun QuickLinksTile(
    onNavigate: (AppSection) -> Unit
) {
    // Exactly 6 fixed quick shortcuts with icon & text (matching Stitch Desktop App Launcher grid)
    val shortcuts: List<Triple<String, Pair<ImageVector, Color>, AppSection>> = listOf(
        Triple("Fachbuch", Icons.AutoMirrored.Filled.MenuBook to CobaltPrimary, AppSection.FACHBUCH),
        Triple("CE-Ordner", Icons.Default.FolderSpecial to AmberTertiary, AppSection.CE_LERNORDNER),
        Triple("Collegeblock", Icons.Default.EditNote to TurquoiseNeon, AppSection.DOCS_BLOCK),
        Triple("Arbeitsblätter", Icons.Default.Description to CobaltContainer, AppSection.DOCS_BLOCK),
        Triple("Scanner", Icons.Default.DocumentScanner to TurquoiseNeon, AppSection.SCANNER),
        Triple("KI-Decks", Icons.Default.Slideshow to CobaltPrimary, AppSection.PRESENTATIONS)
    )

    NeonGlassCard(modifier = Modifier.fillMaxWidth().testTag("tile_quick_links")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "DESKTOP-APPS & SCHNELLZUGRIFFE",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "6 Werkzeuge",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(12.dp))
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val singleRow = maxWidth >= 520.dp
            if (singleRow) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    shortcuts.forEach { (label, iconPair, section) ->
                        DesktopAppIconTile(
                            label = label,
                            icon = iconPair.first,
                            iconTint = iconPair.second,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(section) }
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        shortcuts.take(3).forEach { (label, iconPair, section) ->
                            DesktopAppIconTile(
                                label = label,
                                icon = iconPair.first,
                                iconTint = iconPair.second,
                                modifier = Modifier.weight(1f),
                                onClick = { onNavigate(section) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        shortcuts.drop(3).forEach { (label, iconPair, section) ->
                            DesktopAppIconTile(
                                label = label,
                                icon = iconPair.first,
                                iconTint = iconPair.second,
                                modifier = Modifier.weight(1f),
                                onClick = { onNavigate(section) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DesktopAppIconTile(
    label: String,
    icon: ImageVector,
    iconTint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val ext = LocalSkoolzzColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag("shortcut_$label"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = if (ext.isDark) MaterialTheme.colorScheme.surfaceVariant else Color.White.copy(alpha = 0.90f),
            border = BorderStroke(1.dp, if (ext.isDark) ext.neonBorder.copy(alpha = 0.45f) else Color.White),
            shadowElevation = if (ext.isDark) 2.dp else 8.dp,
            modifier = Modifier.size(58.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}
