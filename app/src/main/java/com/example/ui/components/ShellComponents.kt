package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.LearningMaterialEntity
import com.example.data.local.SyncQueueEntity
import com.example.ui.AppSection
import com.example.ui.SystemStatusInfo
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.LightOutlineVariant
import com.example.ui.theme.LightSurfaceLow
import com.example.ui.theme.LocalSkoolzzColors
import com.example.ui.theme.PinkAccent
import com.example.ui.theme.TurquoiseNeon
import com.example.ui.theme.WarningAmber
import java.util.Calendar
import kotlin.math.roundToInt

@Composable
fun SmokeAtmosphereBackground(
    dimLevel: Float,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val ext = LocalSkoolzzColors.current
    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        if (ext.isDark) {
            Image(
                painter = painterResource(id = R.drawable.img_smoke_bg_1796644911253),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                alpha = (1f - dimLevel).coerceIn(0.18f, 0.75f)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                MaterialTheme.colorScheme.background.copy(alpha = 0.35f),
                                MaterialTheme.colorScheme.background.copy(alpha = 0.55f)
                            )
                        )
                    )
            )
        } else {
            // Stitch Daylight Sky Atmospheric Backdrop
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFFF7FAFF),
                                Color(0xFFEEF5FF),
                                Color(0xFFF2FBF9)
                            )
                        )
                    )
            )
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x3D60A5FA), Color.Transparent),
                        center = Offset(size.width * 0.14f, size.height * 0.12f),
                        radius = size.maxDimension * 0.55f
                    ),
                    center = Offset(size.width * 0.14f, size.height * 0.12f),
                    radius = size.maxDimension * 0.55f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x382DD4BF), Color.Transparent),
                        center = Offset(size.width * 0.86f, size.height * 0.18f),
                        radius = size.maxDimension * 0.52f
                    ),
                    center = Offset(size.width * 0.86f, size.height * 0.18f),
                    radius = size.maxDimension * 0.52f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x2EFBBF24), Color.Transparent),
                        center = Offset(size.width * 0.50f, size.height * 0.92f),
                        radius = size.maxDimension * 0.55f
                    ),
                    center = Offset(size.width * 0.50f, size.height * 0.92f),
                    radius = size.maxDimension * 0.55f
                )
            }
        }
        content()
    }
}

@Composable
fun NeonGlassCard(
    modifier: Modifier = Modifier,
    accentColor: Color = LocalSkoolzzColors.current.neonBorder,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val ext = LocalSkoolzzColors.current
    val shape = RoundedCornerShape(24.dp)
    val cardModifier = if (onClick != null) {
        modifier
            .clip(shape)
            .clickable(onClick = onClick)
    } else modifier

    val borderStroke = if (ext.isDark) {
        BorderStroke(1.2.dp, accentColor)
    } else {
        BorderStroke(1.dp, Color.White.copy(alpha = 0.96f))
    }

    Surface(
        modifier = cardModifier,
        shape = shape,
        color = ext.glassSurface,
        border = borderStroke,
        shadowElevation = if (ext.isDark) 2.dp else 8.dp,
        tonalElevation = if (ext.isDark) 2.dp else 0.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun SkoolzzStatusBar(
    status: SystemStatusInfo,
    syncQueue: List<SyncQueueEntity>,
    visible: Boolean,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    onOpenMenu: (() -> Unit)? = null
) {
    val ext = LocalSkoolzzColors.current
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut()
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .testTag("skoolzz_status_bar")
                .clickable { onToggleExpanded() },
            shape = RoundedCornerShape(18.dp),
            color = if (ext.isDark) ext.glassSurface.copy(alpha = 0.92f) else Color.White.copy(alpha = 0.78f),
            border = BorderStroke(
                1.dp,
                if (ext.isDark) ext.neonBorder.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.95f)
            ),
            shadowElevation = if (ext.isDark) 0.dp else 4.dp
        ) {
            BoxWithConstraints {
                val isWideHeader = maxWidth >= 600.dp
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            if (onOpenMenu != null && isWideHeader) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (ext.isDark) MaterialTheme.colorScheme.surfaceVariant else Color.White.copy(alpha = 0.9f),
                                    border = BorderStroke(1.dp, LightOutlineVariant.copy(alpha = 0.5f))
                                ) {
                                    IconButton(
                                        onClick = onOpenMenu,
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Menu,
                                            contentDescription = "Seitenmenü",
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                            Column {
                                Text(
                                    text = "${status.clockText}  •  ${status.dateNoYearText}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "KLASSE PFA 26.27B • LERNWERKBANK",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (isWideHeader) {
                                Text(
                                    text = "Ausbildungs-Tisch",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = if (ext.isDark) MaterialTheme.colorScheme.surfaceVariant else Color.White.copy(alpha = 0.9f),
                                border = BorderStroke(1.dp, LightOutlineVariant.copy(alpha = 0.55f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (status.isWifi) Icons.Default.Wifi else Icons.Default.WifiOff,
                                        contentDescription = if (status.isWifi) "WLAN aktiv" else "Kein WLAN",
                                        tint = if (status.isWifi) MaterialTheme.colorScheme.primary else ext.overdue,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    val syncIcon = when {
                                        !status.isOnline -> Icons.Default.CloudOff
                                        status.isSyncing -> Icons.Default.CloudSync
                                        else -> Icons.Default.CloudDone
                                    }
                                    val syncTint = when {
                                        !status.isOnline -> ext.overdue
                                        status.isSyncing -> PinkAccent
                                        else -> ext.success
                                    }
                                    Icon(
                                        imageVector = syncIcon,
                                        contentDescription = "Sync-Status",
                                        tint = syncTint,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (status.isCharging) Icons.Default.BatteryChargingFull else Icons.Default.BatteryStd,
                                            contentDescription = "Akkustand",
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = "${status.batteryPercent}%",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (expanded) {
                        Spacer(Modifier.height(8.dp))
                        HorizontalDivider(color = LightOutlineVariant.copy(alpha = 0.4f))
                        Spacer(Modifier.height(6.dp))
                        val pendingCount = syncQueue.count { it.status != "SYNCED" }
                        Text(
                            text = "Verbindung: ${if (status.isOnline) "Online (${if (status.isWifi) "WLAN" else "Mobilfunk — Große Dateien pausiert"})" else "Offline"} • Sync: ${status.lastSyncLabel} • Warteschlange: $pendingCount offen",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SkoolzzPermanentSidebar(
    currentSection: AppSection,
    dateText: String,
    onSelectSection: (AppSection) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalSkoolzzColors.current
    Surface(
        modifier = modifier
            .width(248.dp)
            .fillMaxHeight()
            .padding(start = 14.dp, top = 6.dp, bottom = 10.dp),
        color = if (ext.isDark) MaterialTheme.colorScheme.surface.copy(alpha = 0.95f) else Color.White.copy(alpha = 0.84f),
        border = BorderStroke(
            1.dp,
            if (ext.isDark) ext.neonBorder.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.96f)
        ),
        shape = RoundedCornerShape(24.dp),
        shadowElevation = if (ext.isDark) 4.dp else 10.dp
    ) {
        SidebarNavigationList(
            currentSection = currentSection,
            dateText = dateText,
            showCloseButton = false,
            onSelectSection = onSelectSection,
            onClose = {}
        )
    }
}

@Composable
fun SkoolzzLeftDrawer(
    isOpen: Boolean,
    currentSection: AppSection,
    dateText: String,
    onSelectSection: (AppSection) -> Unit,
    onClose: () -> Unit
) {
    val ext = LocalSkoolzzColors.current
    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = isOpen,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onClose
                    )
            )
        }

        AnimatedVisibility(
            visible = isOpen,
            enter = slideInHorizontally(
                initialOffsetX = { -it },
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
            ),
            exit = slideOutHorizontally(targetOffsetX = { -it })
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.36f)
                    .widthIn(min = 256.dp, max = 330.dp)
                    .testTag("left_navigation_drawer"),
                color = if (ext.isDark) MaterialTheme.colorScheme.surface.copy(alpha = 0.98f) else Color.White.copy(alpha = 0.94f),
                border = BorderStroke(
                    1.dp,
                    if (ext.isDark) ext.neonBorder.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.98f)
                ),
                shape = RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp),
                shadowElevation = 14.dp
            ) {
                Box(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
                    SidebarNavigationList(
                        currentSection = currentSection,
                        dateText = dateText,
                        showCloseButton = true,
                        onSelectSection = {
                            onSelectSection(it)
                            onClose()
                        },
                        onClose = onClose
                    )
                }
            }
        }
    }
}

@Composable
private fun SidebarNavigationList(
    currentSection: AppSection,
    dateText: String,
    showCloseButton: Boolean,
    onSelectSection: (AppSection) -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 14.dp)
    ) {
        // Header: Logo + Datum only (per spec)
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "\$koolZZ HS",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (showCloseButton) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("drawer_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Menü schließen",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        HorizontalDivider(color = LightOutlineVariant.copy(alpha = 0.45f))
        Spacer(Modifier.height(10.dp))

        val mainItems = listOf(
            Triple(AppSection.DASHBOARD, Icons.Default.Dashboard, CobaltPrimary),
            Triple(AppSection.CE_LERNORDNER, Icons.Default.FolderSpecial, AmberTertiary),
            Triple(AppSection.FACHBUCH, Icons.AutoMirrored.Filled.MenuBook, CobaltContainer),
            Triple(AppSection.DOCS_BLOCK, Icons.Default.EditNote, TurquoiseNeon),
            Triple(AppSection.SCANNER, Icons.Default.DocumentScanner, CobaltPrimary),
            Triple(AppSection.STUNDENPLAN, Icons.Default.Schedule, WarningAmber),
            Triple(AppSection.PRESENTATIONS, Icons.Default.Slideshow, TurquoiseNeon),
            Triple(AppSection.SCHULMODUS, Icons.Default.Lock, AmberTertiary)
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            mainItems.forEach { (section, icon, iconTint) ->
                DrawerNavItem(
                    label = section.label,
                    icon = icon,
                    iconTint = iconTint,
                    selected = currentSection == section,
                    onClick = { onSelectSection(section) }
                )
            }
        }

        HorizontalDivider(color = LightOutlineVariant.copy(alpha = 0.45f))
        Spacer(Modifier.height(8.dp))

        DrawerNavItem(
            label = "Geräteübersicht & Sync",
            icon = Icons.Default.Devices,
            iconTint = TurquoiseNeon,
            selected = currentSection == AppSection.GERAETE_SYNC,
            onClick = { onSelectSection(AppSection.GERAETE_SYNC) }
        )
        DrawerNavItem(
            label = "Einstellungen",
            icon = Icons.Default.Settings,
            iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
            selected = currentSection == AppSection.EINSTELLUNGEN,
            onClick = { onSelectSection(AppSection.EINSTELLUNGEN) }
        )
    }
}

@Composable
private fun DrawerNavItem(
    label: String,
    icon: ImageVector,
    iconTint: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    val ext = LocalSkoolzzColors.current
    val bg = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
    val iconBoxBg = when {
        selected -> Color.White.copy(alpha = 0.22f)
        ext.isDark -> MaterialTheme.colorScheme.surfaceVariant
        else -> Color.White.copy(alpha = 0.95f)
    }
    val iconBoxBorder = when {
        selected -> BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
        ext.isDark -> null
        else -> BorderStroke(1.dp, LightOutlineVariant.copy(alpha = 0.45f))
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        color = bg,
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = iconBoxBg,
                border = iconBoxBorder,
                shadowElevation = if (!selected && !ext.isDark) 3.dp else 0.dp,
                modifier = Modifier.size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (selected) Color.White else iconTint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SkoolzzGlassBottomDock(
    currentSection: AppSection,
    nowMillis: Long,
    onNavigate: (AppSection) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalSkoolzzColors.current
    val cal = remember(nowMillis) { Calendar.getInstance().apply { timeInMillis = nowMillis } }
    val dayShort = remember(nowMillis) {
        when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "Mo"
            Calendar.TUESDAY -> "Di"
            Calendar.WEDNESDAY -> "Mi"
            Calendar.THURSDAY -> "Do"
            Calendar.FRIDAY -> "Fr"
            Calendar.SATURDAY -> "Sa"
            else -> "So"
        }
    }
    val dayNumber = cal.get(Calendar.DAY_OF_MONTH).toString()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = 10.dp, top = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = if (ext.isDark) ext.glassSurface else Color.White.copy(alpha = 0.84f),
            border = BorderStroke(
                1.dp,
                if (ext.isDark) ext.neonBorder.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.96f)
            ),
            shadowElevation = if (ext.isDark) 6.dp else 12.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DockTileButton(
                    icon = Icons.Default.Dashboard,
                    label = "Dashboard",
                    tint = CobaltPrimary,
                    selected = currentSection == AppSection.DASHBOARD,
                    onClick = { onNavigate(AppSection.DASHBOARD) }
                )
                DockTileButton(
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    label = "Fachbuch",
                    tint = CobaltContainer,
                    selected = currentSection == AppSection.FACHBUCH,
                    onClick = { onNavigate(AppSection.FACHBUCH) }
                )
                DockTileButton(
                    icon = Icons.Default.FolderSpecial,
                    label = "CE-Ordner",
                    tint = AmberTertiary,
                    selected = currentSection == AppSection.CE_LERNORDNER,
                    onClick = { onNavigate(AppSection.CE_LERNORDNER) }
                )
                DockTileButton(
                    icon = Icons.Default.EditNote,
                    label = "Collegeblock",
                    tint = TurquoiseNeon,
                    selected = currentSection == AppSection.DOCS_BLOCK,
                    onClick = { onNavigate(AppSection.DOCS_BLOCK) }
                )
                // Calendar live day badge matching Stitch bottom dock ("Mo 7")
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (currentSection == AppSection.STUNDENPLAN) MaterialTheme.colorScheme.primary else if (ext.isDark) MaterialTheme.colorScheme.surfaceVariant else Color.White.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, LightOutlineVariant.copy(alpha = 0.5f)),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onNavigate(AppSection.STUNDENPLAN) }
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = dayShort,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (currentSection == AppSection.STUNDENPLAN) Color.White else MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = dayNumber,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (currentSection == AppSection.STUNDENPLAN) Color.White else MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                DockTileButton(
                    icon = Icons.Default.DocumentScanner,
                    label = "Scanner",
                    tint = MaterialTheme.colorScheme.onSurface,
                    selected = currentSection == AppSection.SCANNER,
                    onClick = { onNavigate(AppSection.SCANNER) }
                )
            }
        }
    }
}

@Composable
private fun DockTileButton(
    icon: ImageVector,
    label: String,
    tint: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    val ext = LocalSkoolzzColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = when {
            selected -> MaterialTheme.colorScheme.primary
            ext.isDark -> MaterialTheme.colorScheme.surfaceVariant
            else -> Color.White.copy(alpha = 0.94f)
        },
        border = if (selected) null else BorderStroke(1.dp, LightOutlineVariant.copy(alpha = 0.5f)),
        shadowElevation = if (selected) 6.dp else 3.dp,
        modifier = Modifier
            .size(46.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) Color.White else tint,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
fun DraggableMiniWindow(
    material: LearningMaterialEntity?,
    onClose: () -> Unit
) {
    if (material == null) return
    val ext = LocalSkoolzzColors.current
    var offsetX by remember(material.id) { mutableFloatStateOf(40f) }
    var offsetY by remember(material.id) { mutableFloatStateOf(140f) }

    Box(modifier = Modifier.fillMaxSize()) {
        Surface(
            modifier = Modifier
                .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                .widthIn(min = 248.dp, max = 340.dp)
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        offsetX += dragAmount.x
                        offsetY += dragAmount.y
                    }
                },
            shape = RoundedCornerShape(22.dp),
            color = if (ext.isDark) MaterialTheme.colorScheme.surface.copy(alpha = 0.96f) else Color(0xFFFDFBF7),
            border = BorderStroke(
                1.4.dp,
                if (ext.isDark) MaterialTheme.colorScheme.primary.copy(alpha = 0.65f) else Color(0xFFE5DCBF)
            ),
            shadowElevation = 14.dp
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = "Mini-Fenster • ${material.ceCode}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Mini-Fenster schließen", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = material.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                HorizontalDivider(color = LightSurfaceLow)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = material.originalContent,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 6,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
