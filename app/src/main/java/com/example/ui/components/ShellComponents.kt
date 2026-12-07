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
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.ui.theme.LocalSkoolzzColors
import com.example.ui.theme.PinkAccent
import com.example.ui.theme.TurquoiseNeon
import com.example.ui.theme.VioletAccent
import kotlin.math.roundToInt

@Composable
fun SmokeAtmosphereBackground(
    dimLevel: Float,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val ext = LocalSkoolzzColors.current
    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Image(
            painter = painterResource(id = R.drawable.img_smoke_bg_1796644911253),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alpha = if (ext.isDark) (1f - dimLevel).coerceIn(0.18f, 0.75f) else 0.05f
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (ext.isDark) {
                        Brush.verticalGradient(
                            listOf(
                                MaterialTheme.colorScheme.background.copy(alpha = 0.35f),
                                MaterialTheme.colorScheme.background.copy(alpha = 0.55f)
                            )
                        )
                    } else {
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFFF6FCFB).copy(alpha = 0.92f),
                                Color(0xFFEAF7F5).copy(alpha = 0.94f),
                                Color(0xFFF3EEFF).copy(alpha = 0.92f)
                            )
                        )
                    }
                )
        )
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

    Surface(
        modifier = cardModifier,
        shape = shape,
        color = ext.glassSurface,
        border = BorderStroke(1.2.dp, accentColor),
        tonalElevation = 2.dp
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
    onToggleExpanded: () -> Unit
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
            color = ext.glassSurface.copy(alpha = 0.92f),
            border = BorderStroke(1.dp, ext.neonBorder.copy(alpha = 0.55f))
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${status.clockText}  •  ${status.dateNoYearText}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (status.isWifi) Icons.Default.Wifi else Icons.Default.WifiOff,
                            contentDescription = if (status.isWifi) "WLAN aktiv" else "Kein WLAN",
                            tint = if (status.isWifi) MaterialTheme.colorScheme.primary else ext.overdue,
                            modifier = Modifier.size(16.dp)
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = syncIcon,
                                contentDescription = "Sync-Status",
                                tint = syncTint,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = when {
                                    !status.isOnline -> "Offline"
                                    status.isSyncing -> "Synchronisierung läuft"
                                    else -> status.lastSyncLabel
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = syncTint
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (status.isCharging) Icons.Default.BatteryChargingFull else Icons.Default.BatteryStd,
                                contentDescription = "Akkustand",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${status.batteryPercent}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                if (expanded) {
                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider(color = ext.neonBorder.copy(alpha = 0.25f))
                    Spacer(Modifier.height(6.dp))
                    val pendingCount = syncQueue.count { it.status != "SYNCED" }
                    Text(
                        text = "Verbindung: ${if (status.isOnline) "Online (${if (status.isWifi) "WLAN" else "Mobilfunk — Große Dateien pausiert"})" else "Offline"} • Warteschlange: $pendingCount offen",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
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
                    .background(Color.Black.copy(alpha = 0.55f))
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
                    .widthIn(min = 248.dp, max = 340.dp)
                    .testTag("left_navigation_drawer"),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
                border = BorderStroke(1.dp, ext.neonBorder.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp),
                tonalElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    // Header: Logo + Datum only (no username, no avatar, no search field per spec)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "\$koolZZ HS",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = dateText,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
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

                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = TurquoiseNeon.copy(alpha = 0.25f))
                    Spacer(Modifier.height(10.dp))

                    val mainItems = listOf(
                        Triple(AppSection.DASHBOARD, Icons.Default.Dashboard, TurquoiseNeon),
                        Triple(AppSection.CE_LERNORDNER, Icons.Default.FolderSpecial, VioletAccent),
                        Triple(AppSection.FACHBUCH, Icons.AutoMirrored.Filled.MenuBook, Color(0xFF38BDF8)),
                        Triple(AppSection.DOCS_BLOCK, Icons.Default.EditNote, Color(0xFF2CE69B)),
                        Triple(AppSection.SCANNER, Icons.Default.DocumentScanner, PinkAccent),
                        Triple(AppSection.STUNDENPLAN, Icons.Default.Schedule, Color(0xFFFFB74D)),
                        Triple(AppSection.PRESENTATIONS, Icons.Default.Slideshow, VioletAccent),
                        Triple(AppSection.SCHULMODUS, Icons.Default.Lock, Color(0xFF38BDF8))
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
                                onClick = {
                                    onSelectSection(section)
                                    onClose()
                                }
                            )
                        }
                    }

                    HorizontalDivider(color = TurquoiseNeon.copy(alpha = 0.25f))
                    Spacer(Modifier.height(8.dp))

                    // Footer: Einstellungen, Sync-Status, Geräteübersicht
                    DrawerNavItem(
                        label = "Geräteübersicht & Sync",
                        icon = Icons.Default.Devices,
                        iconTint = TurquoiseNeon,
                        selected = currentSection == AppSection.GERAETE_SYNC,
                        onClick = {
                            onSelectSection(AppSection.GERAETE_SYNC)
                            onClose()
                        }
                    )
                    DrawerNavItem(
                        label = "Einstellungen",
                        icon = Icons.Default.Settings,
                        iconTint = PinkAccent,
                        selected = currentSection == AppSection.EINSTELLUNGEN,
                        onClick = {
                            onSelectSection(AppSection.EINSTELLUNGEN)
                            onClose()
                        }
                    )
                }
            }
        }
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
    val bg = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f) else Color.Transparent
    val border = if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)) else null
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        color = bg,
        border = border,
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) MaterialTheme.colorScheme.primary else iconTint,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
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
    var offsetX by remember(material.id) { mutableFloatStateOf(40f) }
    var offsetY by remember(material.id) { mutableFloatStateOf(140f) }

    Box(modifier = Modifier.fillMaxSize()) {
        Surface(
            modifier = Modifier
                .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                .widthIn(min = 240.dp, max = 320.dp)
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        offsetX += dragAmount.x
                        offsetY += dragAmount.y
                    }
                },
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
            border = BorderStroke(1.4.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)),
            shadowElevation = 12.dp
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Mini-Fenster • ${material.ceCode}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Mini-Fenster schließen", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = material.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = material.originalContent,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 5,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
