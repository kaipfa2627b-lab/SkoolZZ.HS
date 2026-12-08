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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GroupWork
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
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
import com.example.ui.components.OsAppLaunchEntry
import com.example.ui.components.Skoolzz3DBadgePill
import com.example.ui.components.Skoolzz3DIconBadgeTile
import com.example.ui.components.Skoolzz3DPrimaryButton
import com.example.ui.components.Skoolzz3DSecondaryButton
import com.example.ui.components.SkoolzzOsAppIcon
import com.example.ui.components.SkoolzzOsAppsList
import com.example.ui.components.skoolzzUnderglow
import com.example.ui.theme.AlataFamily
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.LightOutlineVariant
import com.example.ui.theme.LightSurfaceLow
import com.example.ui.theme.LocalSkoolzzColors
import com.example.ui.theme.PinkAccent
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.SlateBevelShadow
import com.example.ui.theme.SourceCodeProFamily
import com.example.ui.theme.TurquoiseGlow
import com.example.ui.theme.TurquoiseNeon
import com.example.ui.theme.WarningAmber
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
                Skoolzz3DPrimaryButton(onClick = {
                    onResetLayout()
                    showResetConfirm = false
                }) { Text("Zurücksetzen", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Abbrechen") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Raised 3D Quick-Control Strip (School Mode, NPC Mode, Edit Layout)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (settings.isSchoolModeActive) PinkAccent.copy(alpha = 0.16f) else if (ext.isDark) ext.glassSurface else Color.White,
                    border = BorderStroke(
                        1.5.dp,
                        if (settings.isSchoolModeActive) PinkAccent else if (ext.isDark) ext.neonBorder.copy(alpha = 0.6f) else LightOutlineVariant.copy(alpha = 0.85f)
                    ),
                    modifier = Modifier
                        .shadow(
                            elevation = 6.dp,
                            shape = RoundedCornerShape(12.dp),
                            ambientColor = if (settings.isSchoolModeActive) PinkAccent else CobaltContainer,
                            spotColor = SlateBevelShadow
                        )
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onNavigate(AppSection.SCHULMODUS) }
                        .testTag("school_mode_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = if (settings.isSchoolModeActive) PinkAccent else CobaltPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (settings.isSchoolModeActive) "Schulmodus aktiv" else "Schulanfang",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (settings.isSchoolModeActive) PinkAccent else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (ext.isDark) ext.glassSurface else Color.White,
                    border = BorderStroke(1.5.dp, if (ext.isDark) ext.neonBorder.copy(alpha = 0.55f) else LightOutlineVariant.copy(alpha = 0.85f)),
                    modifier = Modifier.shadow(
                        elevation = 6.dp,
                        shape = RoundedCornerShape(12.dp),
                        ambientColor = TurquoiseGlow,
                        spotColor = SlateBevelShadow
                    )
                ) {
                    IconButton(
                        onClick = onStartNpcMode,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("npc_mode_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.GroupWork,
                            contentDescription = "NPC-Hintergrundmodus starten",
                            tint = TurquoiseNeon,
                            modifier = Modifier.size(18.dp)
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
                    Skoolzz3DPrimaryButton(
                        onClick = { onToggleEditMode(false) },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("edit_done_button")
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Fertig", color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (ext.isDark) ext.glassSurface else Color.White,
                        border = BorderStroke(1.5.dp, if (ext.isDark) ext.neonBorder.copy(alpha = 0.55f) else LightOutlineVariant.copy(alpha = 0.85f)),
                        modifier = Modifier.shadow(
                            elevation = 6.dp,
                            shape = RoundedCornerShape(12.dp),
                            ambientColor = CobaltContainer,
                            spotColor = SlateBevelShadow
                        )
                    ) {
                        IconButton(
                            onClick = { onToggleEditMode(true) },
                            modifier = Modifier.size(36.dp).testTag("edit_dashboard_button")
                        ) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = "Dashboard bearbeiten",
                                tint = CobaltPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Responsive 2x2 Desktop Widget Grid + 6-Icon Floating Desktop Row (1:1 HTML parity)
        BoxWithConstraints(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            val isWide = maxWidth >= 600.dp
            val columns = if (isWide) 2 else 1

            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                modifier = Modifier
                    .widthIn(max = 1152.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp)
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
                                    onOpenSearch = onOpenSearch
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
                                    onOpenSearch = onOpenSearch,
                                    onOpenScanner = { onNavigate(AppSection.SCANNER) },
                                    onOpenPresentations = { onNavigate(AppSection.PRESENTATIONS) }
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
    glowColor: Color = CobaltContainer,
    onClick: (() -> Unit)? = null,
    leftPane: @Composable () -> Unit,
    rightPane: @Composable () -> Unit
) {
    val ext = LocalSkoolzzColors.current
    val shape = RoundedCornerShape(24.dp)
    val baseMod = modifier
        .fillMaxWidth()
        .then(if (!ext.isDark) Modifier.skoolzzUnderglow(glowColor = glowColor, alpha = 0.28f) else Modifier)
        .shadow(
            elevation = if (ext.isDark) 6.dp else 16.dp,
            shape = shape,
            ambientColor = glowColor,
            spotColor = glowColor
        )
        .clip(shape)
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)

    Surface(
        modifier = baseMod,
        shape = shape,
        color = if (ext.isDark) ext.glassSurface else Color(0xDBFFFFFF),
        border = BorderStroke(
            width = if (ext.isDark) 1.4.dp else 1.8.dp,
            color = if (ext.isDark) glowColor.copy(alpha = 0.6f) else Color.White
        ),
        shadowElevation = 0.dp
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
                        color = if (ext.isDark) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f) else LightSurfaceLow.copy(alpha = 0.88f),
                        modifier = Modifier
                            .width(146.dp)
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
                            .width(1.2.dp)
                            .fillMaxHeight()
                            .background(LightOutlineVariant.copy(alpha = 0.45f))
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rightPane()
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    leftPane()
                    HorizontalDivider(color = LightOutlineVariant.copy(alpha = 0.45f))
                    rightPane()
                }
            }
        }
    }
}

@Composable
private fun ClockAndDateTile(
    status: SystemStatusInfo,
    isSchoolMode: Boolean,
    fachbuchLastPage: Int,
    fachbuchTotalPages: Int,
    onOpenFachbuch: () -> Unit,
    onOpenSearch: () -> Unit
) {
    val ext = LocalSkoolzzColors.current
    SplitPaneGlassWidget(
        modifier = Modifier.testTag("tile_clock_date"),
        glowColor = CobaltContainer,
        onClick = onOpenFachbuch,
        leftPane = {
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
                    modifier = Modifier.size(width = 104.dp, height = 148.dp),
                    contentScale = ContentScale.Crop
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
                        text = "Fachbuch Pflegefachassistenz",
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = AlataFamily,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Gesamtausgabe mit $fachbuchTotalPages Seiten bereitgelegt",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "$fachbuchLastPage / $fachbuchTotalPages S.",
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = SourceCodeProFamily,
                    color = TurquoiseNeon,
                    fontWeight = FontWeight.Bold
                )
            }

            // Raised 3D Search Bar (rounded-md = 12.dp + 1.5.dp border + 5.dp shadow)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .shadow(
                        elevation = 5.dp,
                        shape = RoundedCornerShape(12.dp),
                        ambientColor = CobaltContainer.copy(alpha = 0.35f),
                        spotColor = SlateBevelShadow
                    )
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onOpenSearch)
                    .testTag("dashboard_search_bar"),
                shape = RoundedCornerShape(12.dp),
                color = if (ext.isDark) MaterialTheme.colorScheme.surfaceVariant else Color.White,
                border = BorderStroke(1.5.dp, LightOutlineVariant.copy(alpha = 0.80f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Suche öffnen",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Fachbuch, CE-Ordner oder Notizen...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            HorizontalDivider(color = LightOutlineVariant.copy(alpha = 0.48f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isSchoolMode) "Kiosk-Schutz aktiv" else "Lesezeichen: S. $fachbuchLastPage",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = AmberTertiary
                )
                Skoolzz3DPrimaryButton(
                    onClick = onOpenFachbuch,
                    contentPadding = PaddingValues(horizontal = 13.dp, vertical = 7.dp)
                ) {
                    Text("3D-Buch aufklappen", style = MaterialTheme.typography.labelMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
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

    SplitPaneGlassWidget(
        modifier = Modifier.testTag("tile_timetable"),
        glowColor = SkyCyan,
        onClick = onOpenTimetable,
        leftPane = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Skoolzz3DIconBadgeTile(
                    icon = Icons.Default.CalendarMonth,
                    iconTint = CobaltPrimary,
                    glowColor = SkyCyan,
                    size = 48.dp,
                    cornerRadius = 16.dp,
                    iconSize = 24.dp
                )
                Text(
                    text = activePeriods.size.toString(),
                    style = MaterialTheme.typography.headlineLarge,
                    fontFamily = AlataFamily,
                    color = CobaltPrimary
                )
                Text(
                    text = "Stunden heute",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = SimpleDateFormat("EE, d. MMM", Locale.GERMAN).format(Date(nowMillis)),
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = SourceCodeProFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
                        text = "Stundenplan — Klasse PFA 26.27b",
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = AlataFamily,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(6.dp))
                Skoolzz3DBadgePill("${activePeriods.size} Stunden")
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
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                    color = PinkAccent
                )
                Skoolzz3DPrimaryButton(onClick = onStartLessonNow) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Pause beenden", color = Color.White, fontWeight = FontWeight.Bold)
                }
            } else {
                // Inner 2-row bordered summary box matching HTML 1 lines 268-277
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (ext.isDark) MaterialTheme.colorScheme.surfaceVariant else Color.White,
                    border = BorderStroke(1.4.dp, LightOutlineVariant.copy(alpha = 0.75f)),
                    modifier = Modifier.shadow(
                        elevation = 4.dp,
                        shape = RoundedCornerShape(12.dp),
                        ambientColor = SkyCyan.copy(alpha = 0.35f),
                        spotColor = SlateBevelShadow
                    )
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (currentPeriod != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = String.format(Locale.GERMAN, "%02d:%02d–%02d:%02d", currentPeriod.startHour, currentPeriod.startMinute, currentPeriod.endHour, currentPeriod.endMinute),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = SourceCodeProFamily,
                                    color = CobaltPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${currentPeriod.subjectName} • ${currentPeriod.room}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            HorizontalDivider(color = LightOutlineVariant.copy(alpha = 0.45f))
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = nextPeriod?.let { String.format(Locale.GERMAN, "%02d:%02d–%02d:%02d", it.startHour, it.startMinute, it.endHour, it.endMinute) } ?: "Danach",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = SourceCodeProFamily,
                                    color = CobaltPrimary
                                )
                                Text(
                                    text = nextPeriod?.let { "${it.subjectName} (${it.teacher})" } ?: "Frei für Wiederholung",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "0 Stunden",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = SourceCodeProFamily,
                                    color = CobaltPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Noch kein Stundenplan (0)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            HorizontalDivider(color = LightOutlineVariant.copy(alpha = 0.45f))
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Lernzeit",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = SourceCodeProFamily,
                                    color = CobaltPrimary
                                )
                                Text(
                                    text = "Tippen zum Anlegen / KI-Import",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                if (showBreakStartHint) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Skoolzz3DPrimaryButton(onClick = onStartBreak) {
                            Icon(Icons.Default.Coffee, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (showDecisionPrompt) "Pause jetzt" else "Pause starten", color = Color.White)
                        }
                        if (showDecisionPrompt) {
                            Skoolzz3DSecondaryButton(onClick = onDismissBreakPrompt) {
                                Text("Weiter")
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = LightOutlineVariant.copy(alpha = 0.48f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (activePeriods.isEmpty()) "Kein Pflichtunterricht" else "${activePeriods.size} Stunden aktiv",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Skoolzz3DPrimaryButton(
                    onClick = onOpenTimetable,
                    contentPadding = PaddingValues(horizontal = 13.dp, vertical = 7.dp)
                ) {
                    Text("Stundenplan", style = MaterialTheme.typography.labelMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Default.Apps, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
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
        glowColor = TurquoiseGlow,
        onClick = onOpenHomeworkArea,
        leftPane = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Skoolzz3DIconBadgeTile(
                    icon = Icons.Default.AssignmentTurnedIn,
                    iconTint = TurquoiseNeon,
                    glowColor = TurquoiseGlow,
                    size = 48.dp,
                    cornerRadius = 16.dp,
                    iconSize = 24.dp
                )
                Text(
                    text = openTasks.size.toString(),
                    style = MaterialTheme.typography.headlineLarge,
                    fontFamily = AlataFamily,
                    color = TurquoiseNeon
                )
                Text(
                    text = "Offene Aufgaben",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "PFA 26.27b",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = SourceCodeProFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = AlataFamily,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Skoolzz3DBadgePill("${openTasks.size} offen")
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (ext.isDark) MaterialTheme.colorScheme.surfaceVariant else Color.White,
                border = BorderStroke(1.4.dp, LightOutlineVariant.copy(alpha = 0.75f)),
                modifier = Modifier.shadow(
                    elevation = 4.dp,
                    shape = RoundedCornerShape(12.dp),
                    ambientColor = TurquoiseGlow.copy(alpha = 0.35f),
                    spotColor = SlateBevelShadow
                )
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (homework.isEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("0 offen", style = MaterialTheme.typography.labelMedium, fontFamily = SourceCodeProFamily, color = TurquoiseNeon, fontWeight = FontWeight.Bold)
                            Text("Noch keine Hausaufgaben (0)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        HorizontalDivider(color = LightOutlineVariant.copy(alpha = 0.45f))
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Abgaben", style = MaterialTheme.typography.labelMedium, fontFamily = SourceCodeProFamily, color = CobaltPrimary)
                            Text("Über CE-Ordner hinzufügen", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else if (openTasks.isEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Erledigt", style = MaterialTheme.typography.labelMedium, fontFamily = SourceCodeProFamily, color = TurquoiseNeon, fontWeight = FontWeight.Bold)
                            Text("Alle Aufgaben abgehakt", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        openTasks.take(2).forEachIndexed { idx, task ->
                            if (idx > 0) HorizontalDivider(color = LightOutlineVariant.copy(alpha = 0.45f))
                            val isOverdue = task.dueEpochMillis < nowMillis
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = (if (isOverdue) "Überfällig " else "") + dateFmt.format(Date(task.dueEpochMillis)),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = SourceCodeProFamily,
                                    color = if (isOverdue) ext.overdue else CobaltPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${task.title} • ${task.ceCode}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = LightOutlineVariant.copy(alpha = 0.48f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (openTasks.isEmpty()) "Alles erledigt" else "${openTasks.size} Abgaben",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Skoolzz3DPrimaryButton(
                    onClick = onOpenHomeworkArea,
                    contentPadding = PaddingValues(horizontal = 13.dp, vertical = 7.dp)
                ) {
                    Text("Aufgaben öffnen", style = MaterialTheme.typography.labelMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Default.Checklist, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
        }
    )
}

@Composable
private fun RecentMaterialsTile(
    recentMaterials: List<LearningMaterialEntity>,
    onOpenMaterial: (Long) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenScanner: () -> Unit,
    onOpenPresentations: () -> Unit
) {
    val ext = LocalSkoolzzColors.current
    val shownCount = recentMaterials.take(3).size
    SplitPaneGlassWidget(
        modifier = Modifier.testTag("tile_recent_materials"),
        glowColor = WarningAmber,
        onClick = onOpenScanner,
        leftPane = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Skoolzz3DIconBadgeTile(
                    icon = Icons.Default.DocumentScanner,
                    iconTint = AmberTertiary,
                    glowColor = WarningAmber,
                    size = 48.dp,
                    cornerRadius = 16.dp,
                    iconSize = 24.dp
                )
                Text(
                    text = if (shownCount > 0) shownCount.toString() else "3",
                    style = MaterialTheme.typography.headlineLarge,
                    fontFamily = AlataFamily,
                    color = AmberTertiary
                )
                Text(
                    text = if (shownCount > 0) "Zuletzt offen" else "Werkzeuge",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Griffbereit",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = SourceCodeProFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
                        text = "WERKBANK-SCHUBLADE",
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberTertiary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Schnell-Werkzeuge",
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = AlataFamily,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Skoolzz3DBadgePill(if (shownCount > 0) "$shownCount aktiv" else "3 aktiv")
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (ext.isDark) MaterialTheme.colorScheme.surfaceVariant else Color.White,
                border = BorderStroke(1.4.dp, LightOutlineVariant.copy(alpha = 0.75f)),
                modifier = Modifier.shadow(
                    elevation = 4.dp,
                    shape = RoundedCornerShape(12.dp),
                    ambientColor = WarningAmber.copy(alpha = 0.35f),
                    spotColor = SlateBevelShadow
                )
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (recentMaterials.isEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenScanner() }
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Scanner", style = MaterialTheme.typography.labelMedium, fontFamily = SourceCodeProFamily, color = AmberTertiary, fontWeight = FontWeight.Bold)
                            Text("Arbeitsblätter digitalisieren", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        HorizontalDivider(color = LightOutlineVariant.copy(alpha = 0.45f))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenPresentations() }
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("KI-Decks", style = MaterialTheme.typography.labelMedium, fontFamily = SourceCodeProFamily, color = TurquoiseNeon, fontWeight = FontWeight.Bold)
                            Text("Präsentationen & Lernkarten", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        recentMaterials.take(2).forEachIndexed { idx, item ->
                            if (idx > 0) HorizontalDivider(color = LightOutlineVariant.copy(alpha = 0.45f))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenMaterial(item.id) }
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(item.ceCode, style = MaterialTheme.typography.labelMedium, fontFamily = SourceCodeProFamily, color = AmberTertiary, fontWeight = FontWeight.Bold)
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = LightOutlineVariant.copy(alpha = 0.48f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "In der Schublade",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.clickable { onOpenSearch() }
                )
                Skoolzz3DPrimaryButton(
                    onClick = onOpenScanner,
                    contentPadding = PaddingValues(horizontal = 13.dp, vertical = 7.dp)
                ) {
                    Text("Werkzeuge öffnen", style = MaterialTheme.typography.labelMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Default.Build, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
        }
    )
}

@Composable
private fun QuickLinksTile(
    onNavigate: (AppSection) -> Unit
) {
    // Showcase standalone OS App Icons directly with clean centered labels below (like Lenovo/Android desktop)
    val shortcuts = remember {
        SkoolzzOsAppsList.filter {
            it.section != AppSection.SCHULMODUS
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 6.dp)
            .testTag("tile_quick_links"),
        contentAlignment = Alignment.Center
    ) {
        val singleRow = maxWidth >= 660.dp
        val fourColRow = maxWidth >= 420.dp
        if (singleRow) {
            Row(
                modifier = Modifier.widthIn(max = 960.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
            ) {
                shortcuts.forEach { spec ->
                    DesktopAppIconTile(
                        spec = spec,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(spec.section) }
                    )
                }
            }
        } else {
            val cols = if (fourColRow) 4 else 4
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                shortcuts.chunked(cols).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { spec ->
                            DesktopAppIconTile(
                                spec = spec,
                                modifier = Modifier.weight(1f),
                                onClick = { onNavigate(spec.section) }
                            )
                        }
                        repeat((cols - rowItems.size).coerceAtLeast(0)) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DesktopAppIconTile(
    spec: OsAppLaunchEntry,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag("shortcut_${spec.title}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            modifier = Modifier.skoolzzUnderglow(glowColor = spec.glowColor, alpha = 0.28f, verticalOffsetDp = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            SkoolzzOsAppIcon(
                icon = spec.icon,
                topColor = spec.topColor,
                bottomColor = spec.bottomColor,
                glowColor = spec.glowColor,
                size = 62.dp,
                cornerRadius = 18.dp,
                iconSize = 29.dp,
                badgeText = spec.badge,
                contentDescription = spec.title
            )
        }
        Text(
            text = spec.title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}
