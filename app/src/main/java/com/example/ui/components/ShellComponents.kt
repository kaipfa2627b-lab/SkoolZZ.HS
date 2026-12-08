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
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.ui.text.style.TextAlign
import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.util.AiAttachmentHelper
import com.example.util.AiAttachmentItem
import java.io.File
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.LearningMaterialEntity
import com.example.data.local.SyncQueueEntity
import com.example.ui.AppSection
import com.example.ui.SystemStatusInfo
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltDeep
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CobaltTopGloss
import com.example.ui.theme.LightOutlineVariant
import com.example.ui.theme.LightSurfaceLow
import com.example.ui.theme.LocalSkoolzzColors
import com.example.ui.theme.PinkAccent
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.SlateBevelShadow
import com.example.ui.theme.SourceCodeProFamily
import com.example.ui.theme.TurquoiseContainer
import com.example.ui.theme.TurquoiseDim
import com.example.ui.theme.TurquoiseGlow
import com.example.ui.theme.TurquoiseNeon
import com.example.ui.theme.WarningAmber
import java.util.Calendar
import kotlin.math.roundToInt

/**
 * Draws a soft colored radial underglow beneath cards, pedestals, docks, and sheets,
 * compatible with minSdk = 24.
 */
fun Modifier.skoolzzUnderglow(
    glowColor: Color,
    alpha: Float = 0.28f,
    verticalOffsetDp: Dp = 8.dp
): Modifier = this.drawBehind {
    val offsetPx = verticalOffsetDp.toPx()
    val radius = (size.maxDimension * 0.64f).coerceAtLeast(32f)
    val center = Offset(size.width / 2f, size.height - radius * 0.22f + offsetPx)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                glowColor.copy(alpha = alpha),
                glowColor.copy(alpha = alpha * 0.45f),
                Color.Transparent
            ),
            center = center,
            radius = radius
        ),
        center = center,
        radius = radius
    )
}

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

/**
 * 3D elevated glassmorphic card with indirect colored radial underglow, crisp 1.8dp bevel border,
 * top specular edge gloss, and deep colored shadow.
 */
@Composable
fun Skoolzz3DUnderglowCard(
    modifier: Modifier = Modifier,
    glowColor: Color = CobaltContainer,
    containerColor: Color = LocalSkoolzzColors.current.glassSurface,
    cornerRadius: Dp = 20.dp,
    elevation: Dp = 14.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val ext = LocalSkoolzzColors.current
    val shape = RoundedCornerShape(cornerRadius)
    val borderColor = if (ext.isDark) glowColor.copy(alpha = 0.65f) else Color.White
    val baseMod = modifier
        .then(if (!ext.isDark) Modifier.skoolzzUnderglow(glowColor = glowColor, alpha = 0.24f) else Modifier)
        .shadow(
            elevation = if (ext.isDark) 6.dp else elevation,
            shape = shape,
            ambientColor = glowColor,
            spotColor = glowColor
        )
        .clip(shape)
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)

    Surface(
        modifier = baseMod,
        shape = shape,
        color = containerColor,
        border = BorderStroke(if (ext.isDark) 1.4.dp else 1.8.dp, borderColor),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    if (ext.isDark) {
                        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.04f), Color.Transparent))
                    } else {
                        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.65f), Color.White.copy(alpha = 0.10f), Color(0xFFE3ECFA).copy(alpha = 0.25f)))
                    }
                )
        ) {
            Column(
                modifier = Modifier.padding(contentPadding),
                content = content
            )
        }
    }
}

@Composable
fun NeonGlassCard(
    modifier: Modifier = Modifier,
    accentColor: Color = CobaltContainer,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val ext = LocalSkoolzzColors.current
    Skoolzz3DUnderglowCard(
        modifier = modifier,
        glowColor = accentColor,
        containerColor = if (ext.isDark) ext.glassSurface else Color(0xECFFFFFF),
        cornerRadius = 18.dp,
        elevation = 12.dp,
        onClick = onClick,
        content = content
    )
}

/**
 * Tactile 3D Cobalt Primary Button matching HTML rounded-md (12.dp) buttons with specular top edge,
 * darker cobalt bottom 3D bevel border, and deep blue drop shadow.
 */
@Composable
fun Skoolzz3DPrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = CobaltPrimary,
    topHighlightColor: Color = CobaltTopGloss,
    bottomBevelColor: Color = CobaltDeep,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
    content: @Composable RowScope.() -> Unit
) {
    val shape = RoundedCornerShape(12.dp)
    val bgBrush = if (enabled) {
        Brush.verticalGradient(listOf(topHighlightColor, containerColor, Color(0xFF0048A0)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFCBD5E1), Color(0xFF94A3B8)))
    }
    val border = if (enabled) {
        BorderStroke(1.5.dp, bottomBevelColor)
    } else {
        BorderStroke(1.2.dp, Color(0xFF94A3B8))
    }

    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 40.dp)
            .shadow(
                elevation = if (enabled) 9.dp else 2.dp,
                shape = shape,
                ambientColor = containerColor,
                spotColor = containerColor
            )
            .clip(shape)
            .clickable(enabled = enabled, onClick = onClick),
        shape = shape,
        color = Color.Transparent,
        border = border,
        shadowElevation = 0.dp
    ) {
        Box(
            modifier = Modifier
                .background(bgBrush)
                .drawBehind {
                    // Bright top inner specular lip + subtle darker bottom 3D thickness
                    drawLine(
                        color = Color.White.copy(alpha = if (enabled) 0.45f else 0.25f),
                        start = Offset(4f, 1.5f),
                        end = Offset(size.width - 4f, 1.5f),
                        strokeWidth = 2.2f
                    )
                    drawLine(
                        color = bottomBevelColor.copy(alpha = 0.55f),
                        start = Offset(4f, size.height - 1.5f),
                        end = Offset(size.width - 4f, size.height - 1.5f),
                        strokeWidth = 3f
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier.padding(contentPadding),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                content = content
            )
        }
    }
}

/**
 * Tactile 3D Secondary/White Button matching HTML white bordered buttons with crisp 1.6.dp border,
 * raised top highlight, subtle slate bottom lip, and elevated 3D shadow.
 */
@Composable
fun Skoolzz3DSecondaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    borderColor: Color = LightOutlineVariant,
    glowColor: Color = CobaltContainer,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
    content: @Composable RowScope.() -> Unit
) {
    val ext = LocalSkoolzzColors.current
    val shape = RoundedCornerShape(12.dp)
    val bgBrush = if (ext.isDark) {
        Brush.verticalGradient(listOf(Color(0xFF232C3C), Color(0xFF19202D)))
    } else {
        Brush.verticalGradient(listOf(Color.White, Color(0xFFF6F9FF), Color(0xFFE7EEF9)))
    }
    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 40.dp)
            .shadow(
                elevation = if (enabled) 6.dp else 1.dp,
                shape = shape,
                ambientColor = glowColor.copy(alpha = 0.55f),
                spotColor = SlateBevelShadow
            )
            .clip(shape)
            .clickable(enabled = enabled, onClick = onClick),
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(
            width = 1.6.dp,
            color = if (ext.isDark) glowColor.copy(alpha = 0.55f) else borderColor.copy(alpha = 0.90f)
        ),
        shadowElevation = 0.dp
    ) {
        Box(
            modifier = Modifier
                .background(bgBrush)
                .drawBehind {
                    drawLine(
                        color = Color.White.copy(alpha = if (ext.isDark) 0.16f else 0.95f),
                        start = Offset(4f, 1.5f),
                        end = Offset(size.width - 4f, 1.5f),
                        strokeWidth = 2.2f
                    )
                    drawLine(
                        color = SlateBevelShadow.copy(alpha = if (ext.isDark) 0.25f else 0.55f),
                        start = Offset(4f, size.height - 1.5f),
                        end = Offset(size.width - 4f, size.height - 1.5f),
                        strokeWidth = 2.6f
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier.padding(contentPadding),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                content = content
            )
        }
    }
}

/**
 * Raised 3D square icon tile pedestal (used in Card headers, Left Split Panes, Sidebar items, Dock, and Desktop Icons).
 */
@Composable
fun Skoolzz3DIconBadgeTile(
    icon: ImageVector,
    iconTint: Color,
    glowColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    cornerRadius: Dp = 14.dp,
    iconSize: Dp = 22.dp,
    selected: Boolean = false,
    badgeText: String? = null,
    contentDescription: String? = null
) {
    val ext = LocalSkoolzzColors.current
    val shape = RoundedCornerShape(cornerRadius)
    Box(modifier = modifier) {
        Surface(
            modifier = Modifier
                .size(size)
                .shadow(
                    elevation = if (selected) 10.dp else 8.dp,
                    shape = shape,
                    ambientColor = glowColor,
                    spotColor = glowColor
                ),
            shape = shape,
            color = Color.Transparent,
            border = BorderStroke(
                width = 1.6.dp,
                color = when {
                    selected -> CobaltDeep
                    ext.isDark -> glowColor.copy(alpha = 0.65f)
                    else -> Color.White
                }
            ),
            shadowElevation = 0.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        when {
                            selected -> Brush.verticalGradient(listOf(CobaltTopGloss, CobaltPrimary, CobaltDeep))
                            ext.isDark -> Brush.verticalGradient(listOf(Color(0xFF263042), Color(0xFF1A2230)))
                            else -> Brush.verticalGradient(listOf(Color.White, Color(0xFFF6F9FF), Color(0xFFE7EFFC)))
                        }
                    )
                    .drawBehind {
                        drawLine(
                            color = Color.White.copy(alpha = if (selected) 0.35f else 0.9f),
                            start = Offset(3f, 1.5f),
                            end = Offset(this.size.width - 3f, 1.5f),
                            strokeWidth = 2f
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = if (selected) Color.White else iconTint,
                    modifier = Modifier.size(iconSize)
                )
            }
        }
        if (!badgeText.isNullOrBlank()) {
            Surface(
                shape = CircleShape,
                color = CobaltPrimary,
                border = BorderStroke(1.5.dp, Color.White),
                shadowElevation = 5.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 5.dp, y = (-5).dp)
                    .size(22.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = badgeText,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/**
 * 3D elevated Mint-Teal badge pill matching HTML `rounded-full bg-light-secondary-container text-light-on-secondary-container`.
 */
@Composable
fun Skoolzz3DBadgePill(
    text: String,
    modifier: Modifier = Modifier
) {
    val ext = LocalSkoolzzColors.current
    Surface(
        modifier = modifier.shadow(
            elevation = 4.dp,
            shape = CircleShape,
            ambientColor = TurquoiseGlow,
            spotColor = TurquoiseNeon
        ),
        shape = CircleShape,
        color = if (ext.isDark) Color(0xFF0F766E) else TurquoiseContainer,
        border = BorderStroke(1.2.dp, if (ext.isDark) TurquoiseGlow.copy(alpha = 0.55f) else Color.White)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontFamily = SourceCodeProFamily,
            fontWeight = FontWeight.Bold,
            color = if (ext.isDark) Color(0xFFCCFBF1) else TurquoiseDim,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

/**
 * Styled 3D TextField matching HTML `rounded-md bg-white/95 border border-light-outline-variant/60`.
 */
@Composable
fun Skoolzz3DTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    leadingIcon: @Composable (() -> Unit)? = null
) {
    val ext = LocalSkoolzzColors.current
    val shape = RoundedCornerShape(12.dp)
    Surface(
        modifier = modifier.shadow(
            elevation = 4.dp,
            shape = shape,
            ambientColor = CobaltContainer.copy(alpha = 0.25f),
            spotColor = SlateBevelShadow
        ),
        shape = shape,
        color = if (ext.isDark) MaterialTheme.colorScheme.surfaceVariant else Color(0xFAFFFFFF),
        border = BorderStroke(1.4.dp, if (ext.isDark) ext.neonBorder.copy(alpha = 0.45f) else LightOutlineVariant.copy(alpha = 0.78f))
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = label?.let { { Text(it) } },
            placeholder = placeholder?.let { { Text(it) } },
            singleLine = singleLine,
            minLines = minLines,
            visualTransformation = visualTransformation,
            leadingIcon = leadingIcon,
            shape = shape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CobaltPrimary,
                unfocusedBorderColor = Color.Transparent,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun PillSegmentedTabs(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { index, label ->
                val selected = index == selectedIndex
                if (selected) {
                    Skoolzz3DPrimaryButton(
                        onClick = { onSelect(index) },
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                } else {
                    Skoolzz3DSecondaryButton(
                        onClick = { onSelect(index) },
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 16.dp),
            color = LightOutlineVariant.copy(alpha = 0.48f)
        )
    }
}

@Composable
fun SubpageGlassSheet(
    modifier: Modifier = Modifier,
    glowColor: Color = CobaltContainer,
    content: @Composable ColumnScope.() -> Unit
) {
    val ext = LocalSkoolzzColors.current
    val shape = RoundedCornerShape(24.dp)
    Surface(
        modifier = modifier
            .fillMaxSize()
            .padding(start = 10.dp, end = 14.dp, top = 8.dp, bottom = 10.dp)
            .then(if (!ext.isDark) Modifier.skoolzzUnderglow(glowColor = glowColor, alpha = 0.22f) else Modifier)
            .shadow(
                elevation = if (ext.isDark) 6.dp else 16.dp,
                shape = shape,
                ambientColor = glowColor,
                spotColor = glowColor
            ),
        shape = shape,
        color = if (ext.isDark) MaterialTheme.colorScheme.surface.copy(alpha = 0.90f) else Color(0xDBFFFFFF),
        border = BorderStroke(
            width = if (ext.isDark) 1.4.dp else 2.dp,
            color = if (ext.isDark) glowColor.copy(alpha = 0.55f) else Color.White
        ),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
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
    isDashboard: Boolean = true,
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
                .shadow(
                    elevation = if (ext.isDark) 4.dp else 8.dp,
                    ambientColor = CobaltContainer.copy(alpha = 0.35f),
                    spotColor = CobaltContainer.copy(alpha = 0.25f)
                )
                .testTag("skoolzz_status_bar")
                .clickable { onToggleExpanded() },
            color = if (ext.isDark) MaterialTheme.colorScheme.surface.copy(alpha = 0.92f) else Color(0xDCFFFFFF),
            border = BorderStroke(1.2.dp, if (ext.isDark) ext.neonBorder.copy(alpha = 0.4f) else Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                BoxWithConstraints {
                    val isWideHeader = maxWidth >= 560.dp
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            if (onOpenMenu != null) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (ext.isDark) MaterialTheme.colorScheme.surfaceVariant else Color.White,
                                    border = BorderStroke(
                                        1.5.dp,
                                        if (ext.isDark) ext.neonBorder.copy(alpha = 0.55f) else LightOutlineVariant.copy(alpha = 0.85f)
                                    ),
                                    modifier = Modifier
                                        .shadow(
                                            elevation = 6.dp,
                                            shape = RoundedCornerShape(12.dp),
                                            ambientColor = CobaltContainer,
                                            spotColor = SlateBevelShadow
                                        )
                                ) {
                                    IconButton(
                                        onClick = onOpenMenu,
                                        modifier = Modifier
                                            .size(36.dp)
                                            .testTag("menu_button")
                                    ) {
                                        Icon(
                                            imageVector = if (isDashboard) Icons.Default.Menu else Icons.Default.GridView,
                                            contentDescription = "Menü öffnen",
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${status.clockText}  •  ${status.dateNoYearText}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = SourceCodeProFamily,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (isWideHeader) {
                                    Text(
                                        text = "KLASSE PFA 26.27B • LERNWERKBANK",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TurquoiseNeon,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (isWideHeader) {
                                Text(
                                    text = if (isDashboard) "Guten Morgen im Ausbildungs-Tisch" else "\$koolZZ HS • Laptop-Arbeitsplatz",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = if (ext.isDark) MaterialTheme.colorScheme.surfaceVariant else Color.White,
                                border = BorderStroke(
                                    1.5.dp,
                                    if (ext.isDark) ext.neonBorder.copy(alpha = 0.55f) else LightOutlineVariant.copy(alpha = 0.85f)
                                ),
                                modifier = Modifier.shadow(
                                    elevation = 5.dp,
                                    shape = CircleShape,
                                    ambientColor = CobaltContainer,
                                    spotColor = SlateBevelShadow
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    Icon(
                                        imageVector = if (status.isWifi) Icons.Default.Wifi else Icons.Default.WifiOff,
                                        contentDescription = if (status.isWifi) "WLAN aktiv" else "Kein WLAN",
                                        tint = if (status.isWifi) MaterialTheme.colorScheme.onSurface else ext.overdue,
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
                                        Text(
                                            text = "${status.batteryPercent} %",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontFamily = SourceCodeProFamily,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(Modifier.width(3.dp))
                                        Icon(
                                            imageVector = if (status.isCharging) Icons.Default.BatteryChargingFull else Icons.Default.BatteryStd,
                                            contentDescription = "Akkustand",
                                            tint = TurquoiseNeon,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                if (expanded) {
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (ext.isDark) ext.glassSurface else Color.White,
                        border = BorderStroke(1.4.dp, LightOutlineVariant.copy(alpha = 0.7f)),
                        shadowElevation = 4.dp
                    ) {
                        val pendingCount = syncQueue.count { it.status != "SYNCED" }
                        Text(
                            text = "Verbindung: ${if (status.isOnline) "Online (${if (status.isWifi) "WLAN" else "Mobilfunk — Große Dateien pausiert"})" else "Offline"} • Sync: ${status.lastSyncLabel} • Warteschlange: $pendingCount offen",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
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
    val shape = RoundedCornerShape(24.dp)
    Surface(
        modifier = modifier
            .width(234.dp)
            .fillMaxHeight()
            .padding(start = 14.dp, top = 8.dp, bottom = 10.dp)
            .then(if (!ext.isDark) Modifier.skoolzzUnderglow(glowColor = CobaltContainer, alpha = 0.24f) else Modifier)
            .shadow(
                elevation = if (ext.isDark) 6.dp else 16.dp,
                shape = shape,
                ambientColor = CobaltContainer,
                spotColor = CobaltContainer
            ),
        color = if (ext.isDark) MaterialTheme.colorScheme.surface.copy(alpha = 0.95f) else Color(0xDEFFFFFF),
        border = BorderStroke(
            width = if (ext.isDark) 1.4.dp else 1.8.dp,
            color = if (ext.isDark) ext.neonBorder.copy(alpha = 0.55f) else Color.White
        ),
        shape = shape,
        shadowElevation = 0.dp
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
                    .background(Color.Black.copy(alpha = 0.42f))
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
                    .fillMaxWidth(0.76f)
                    .widthIn(min = 250.dp, max = 330.dp)
                    .shadow(
                        elevation = 20.dp,
                        shape = RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp),
                        ambientColor = CobaltContainer,
                        spotColor = CobaltPrimary
                    )
                    .testTag("left_navigation_drawer"),
                color = if (ext.isDark) MaterialTheme.colorScheme.surface.copy(alpha = 0.98f) else Color(0xF5FFFFFF),
                border = BorderStroke(
                    width = 1.8.dp,
                    color = if (ext.isDark) ext.neonBorder.copy(alpha = 0.55f) else Color.White
                ),
                shape = RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp),
                shadowElevation = 0.dp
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
        HorizontalDivider(color = LightOutlineVariant.copy(alpha = 0.55f))
        Spacer(Modifier.height(10.dp))

        val mainItems = listOf(
            Triple(AppSection.DASHBOARD, Icons.Default.Dashboard, CobaltPrimary),
            Triple(AppSection.CE_LERNORDNER, Icons.Default.FolderSpecial, AmberTertiary),
            Triple(AppSection.FACHBUCH, Icons.AutoMirrored.Filled.MenuBook, CobaltContainer),
            Triple(AppSection.DOCS_BLOCK, Icons.Default.EditNote, TurquoiseNeon),
            Triple(AppSection.SCANNER, Icons.Default.DocumentScanner, CobaltPrimary),
            Triple(AppSection.STUNDENPLAN, Icons.Default.Schedule, SkyCyan),
            Triple(AppSection.PRESENTATIONS, Icons.Default.Slideshow, TurquoiseNeon),
            Triple(AppSection.SCHULMODUS, Icons.Default.Lock, AmberTertiary)
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(5.dp)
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

        HorizontalDivider(color = LightOutlineVariant.copy(alpha = 0.55f))
        Spacer(Modifier.height(8.dp))

        DrawerNavItem(
            label = "Geräteübersicht & Sync",
            icon = Icons.Default.Devices,
            iconTint = TurquoiseNeon,
            selected = currentSection == AppSection.GERAETE_SYNC,
            onClick = { onSelectSection(AppSection.GERAETE_SYNC) }
        )
        Spacer(Modifier.height(4.dp))
        DrawerNavItem(
            label = "Einstellungen & Datenschutz",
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
    val rowShape = RoundedCornerShape(12.dp)
    val rowBrush = if (selected) {
        Brush.verticalGradient(listOf(CobaltTopGloss, CobaltPrimary, Color(0xFF0047A0)))
    } else {
        Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .then(
                if (selected) {
                    Modifier.shadow(
                        elevation = 8.dp,
                        shape = rowShape,
                        ambientColor = CobaltContainer,
                        spotColor = CobaltPrimary
                    )
                } else Modifier
            )
            .clip(rowShape)
            .clickable(onClick = onClick),
        color = Color.Transparent,
        border = if (selected) BorderStroke(1.4.dp, CobaltDeep) else null,
        shape = rowShape
    ) {
        Row(
            modifier = Modifier
                .background(rowBrush)
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selected) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White.copy(alpha = 0.22f),
                    border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.40f)),
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            } else {
                Skoolzz3DIconBadgeTile(
                    icon = icon,
                    iconTint = iconTint,
                    glowColor = iconTint,
                    size = 32.dp,
                    cornerRadius = 10.dp,
                    iconSize = 18.dp,
                    contentDescription = label
                )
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
fun SkoolzzOsAppIcon(
    icon: ImageVector,
    topColor: Color,
    bottomColor: Color,
    glowColor: Color,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    cornerRadius: Dp = 17.dp,
    iconSize: Dp = 28.dp,
    iconTint: Color = Color.White,
    selected: Boolean = false,
    badgeText: String? = null
) {
    val tileShape = RoundedCornerShape(cornerRadius)
    Box(modifier = modifier.size(size)) {
        Surface(
            shape = tileShape,
            color = Color.Transparent,
            border = BorderStroke(
                width = if (selected) 2.2.dp else 1.5.dp,
                color = if (selected) Color.White else Color.White.copy(alpha = 0.72f)
            ),
            modifier = Modifier
                .fillMaxSize()
                .shadow(
                    elevation = if (selected) 14.dp else 9.dp,
                    shape = tileShape,
                    ambientColor = glowColor.copy(alpha = 0.65f),
                    spotColor = bottomColor.copy(alpha = 0.85f)
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(topColor, bottomColor))),
                contentAlignment = Alignment.Center
            ) {
                // Glossy top specular lip like modern tablet OS app icons
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(size * 0.44f)
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.30f), Color.Transparent)
                            )
                        )
                )
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = iconTint,
                    modifier = Modifier.size(iconSize)
                )
            }
        }
        if (!badgeText.isNullOrBlank()) {
            Surface(
                shape = CircleShape,
                color = PinkAccent,
                border = BorderStroke(1.5.dp, Color.White),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 4.dp, y = (-4).dp)
                    .size(20.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

data class OsAppLaunchEntry(
    val title: String,
    val subtitle: String,
    val section: AppSection,
    val icon: ImageVector,
    val topColor: Color,
    val bottomColor: Color,
    val glowColor: Color,
    val badge: String? = null
)

val SkoolzzOsAppsList: List<OsAppLaunchEntry> = listOf(
    OsAppLaunchEntry(
        title = "Fachbuch",
        subtitle = "Reader & Lernseiten",
        section = AppSection.FACHBUCH,
        icon = Icons.AutoMirrored.Filled.MenuBook,
        topColor = Color(0xFF2563EB),
        bottomColor = Color(0xFF1D4ED8),
        glowColor = CobaltContainer
    ),
    OsAppLaunchEntry(
        title = "CE-Ordner",
        subtitle = "Lernfelder & Hausaufgaben",
        section = AppSection.CE_LERNORDNER,
        icon = Icons.Default.FolderSpecial,
        topColor = Color(0xFFF59E0B),
        bottomColor = Color(0xFFD97706),
        glowColor = WarningAmber
    ),
    OsAppLaunchEntry(
        title = "Collegeblock",
        subtitle = "Liniert • Stift & KI",
        section = AppSection.DOCS_BLOCK,
        icon = Icons.Default.EditNote,
        topColor = Color(0xFF14B8A6),
        bottomColor = Color(0xFF0F766E),
        glowColor = TurquoiseGlow
    ),
    OsAppLaunchEntry(
        title = "Stundenplan",
        subtitle = "Schultag & KI-Import",
        section = AppSection.STUNDENPLAN,
        icon = Icons.Default.CalendarToday,
        topColor = Color(0xFF38BDF8),
        bottomColor = Color(0xFF0284C7),
        glowColor = SkyCyan
    ),
    OsAppLaunchEntry(
        title = "Scanner",
        subtitle = "Kamera, OCR & Vault",
        section = AppSection.SCANNER,
        icon = Icons.Default.DocumentScanner,
        topColor = Color(0xFF10B981),
        bottomColor = Color(0xFF047857),
        glowColor = TurquoiseGlow
    ),
    OsAppLaunchEntry(
        title = "Lernkarten",
        subtitle = "Präsentationen & Decks",
        section = AppSection.PRESENTATIONS,
        icon = Icons.Default.Style,
        topColor = Color(0xFFA855F7),
        bottomColor = Color(0xFF7E22CE),
        glowColor = PinkAccent
    ),
    OsAppLaunchEntry(
        title = "Schulmodus",
        subtitle = "Kiosk-Sperre & System",
        section = AppSection.SCHULMODUS,
        icon = Icons.Default.Lock,
        topColor = Color(0xFFEC4899),
        bottomColor = Color(0xFFBE185D),
        glowColor = PinkAccent
    ),
    OsAppLaunchEntry(
        title = "Geräte & Sync",
        subtitle = "Uhr-APK, LAN & Cloud",
        section = AppSection.GERAETE_SYNC,
        icon = Icons.Default.Devices,
        topColor = Color(0xFF6366F1),
        bottomColor = Color(0xFF4338CA),
        glowColor = CobaltContainer
    ),
    OsAppLaunchEntry(
        title = "Einstellungen",
        subtitle = "Design, PIN & Datenschutz",
        section = AppSection.EINSTELLUNGEN,
        icon = Icons.Default.Settings,
        topColor = Color(0xFF475569),
        bottomColor = Color(0xFF1E293B),
        glowColor = SlateBevelShadow
    )
)

@Composable
fun SkoolzzGlassBottomDock(
    currentSection: AppSection,
    nowMillis: Long,
    onNavigate: (AppSection) -> Unit,
    onOpenAllApps: () -> Unit = {},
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

    val dockShape = RoundedCornerShape(26.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .then(if (!ext.isDark) Modifier.skoolzzUnderglow(glowColor = CobaltContainer, alpha = 0.28f) else Modifier)
                .shadow(
                    elevation = if (ext.isDark) 8.dp else 18.dp,
                    shape = dockShape,
                    ambientColor = CobaltContainer,
                    spotColor = CobaltPrimary
                ),
            shape = dockShape,
            color = if (ext.isDark) ext.glassSurface.copy(alpha = 0.88f) else Color(0xD8FFFFFF),
            border = BorderStroke(
                width = if (ext.isDark) 1.4.dp else 2.dp,
                color = if (ext.isDark) ext.neonBorder.copy(alpha = 0.55f) else Color.White
            ),
            shadowElevation = 0.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SkoolzzOsAppIcon(
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    topColor = Color(0xFF2563EB),
                    bottomColor = Color(0xFF1D4ED8),
                    glowColor = CobaltContainer,
                    contentDescription = "Fachbuch",
                    size = 46.dp,
                    cornerRadius = 15.dp,
                    iconSize = 22.dp,
                    selected = currentSection == AppSection.FACHBUCH,
                    modifier = Modifier
                        .clip(RoundedCornerShape(15.dp))
                        .clickable { onNavigate(AppSection.FACHBUCH) }
                )
                SkoolzzOsAppIcon(
                    icon = Icons.Default.FolderSpecial,
                    topColor = Color(0xFFF59E0B),
                    bottomColor = Color(0xFFD97706),
                    glowColor = WarningAmber,
                    contentDescription = "CE-Ordner",
                    size = 46.dp,
                    cornerRadius = 15.dp,
                    iconSize = 22.dp,
                    selected = currentSection == AppSection.CE_LERNORDNER,
                    modifier = Modifier
                        .clip(RoundedCornerShape(15.dp))
                        .clickable { onNavigate(AppSection.CE_LERNORDNER) }
                )
                SkoolzzOsAppIcon(
                    icon = Icons.Default.EditNote,
                    topColor = Color(0xFF14B8A6),
                    bottomColor = Color(0xFF0F766E),
                    glowColor = TurquoiseGlow,
                    contentDescription = "Collegeblock",
                    size = 46.dp,
                    cornerRadius = 15.dp,
                    iconSize = 22.dp,
                    selected = currentSection == AppSection.DOCS_BLOCK,
                    modifier = Modifier
                        .clip(RoundedCornerShape(15.dp))
                        .clickable { onNavigate(AppSection.DOCS_BLOCK) }
                )
                // Live Calendar OS App Icon ("Mo 8")
                val calSelected = currentSection == AppSection.STUNDENPLAN
                val tileShape = RoundedCornerShape(15.dp)
                Surface(
                    shape = tileShape,
                    color = Color.Transparent,
                    border = BorderStroke(
                        width = if (calSelected) 2.2.dp else 1.5.dp,
                        color = if (calSelected) CobaltPrimary else Color.White
                    ),
                    modifier = Modifier
                        .size(46.dp)
                        .shadow(
                            elevation = if (calSelected) 12.dp else 8.dp,
                            shape = tileShape,
                            ambientColor = SkyCyan,
                            spotColor = SkyCyan
                        )
                        .clip(tileShape)
                        .clickable { onNavigate(AppSection.STUNDENPLAN) }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.White),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Brush.horizontalGradient(listOf(Color(0xFF38BDF8), Color(0xFF0284C7))))
                                .padding(vertical = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = dayShort,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = dayNumber,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFF0F172A),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                SkoolzzOsAppIcon(
                    icon = Icons.Default.DocumentScanner,
                    topColor = Color(0xFF10B981),
                    bottomColor = Color(0xFF047857),
                    glowColor = TurquoiseGlow,
                    contentDescription = "Scanner",
                    size = 46.dp,
                    cornerRadius = 15.dp,
                    iconSize = 22.dp,
                    selected = currentSection == AppSection.SCANNER,
                    modifier = Modifier
                        .clip(RoundedCornerShape(15.dp))
                        .clickable { onNavigate(AppSection.SCANNER) }
                )
                Box(
                    modifier = Modifier
                        .width(1.5.dp)
                        .height(30.dp)
                        .background(LightOutlineVariant.copy(alpha = 0.65f))
                )
                // Rightmost App Launcher Grid Button (like Lenovo tablet dock right-most icon)
                SkoolzzOsAppIcon(
                    icon = Icons.Default.Apps,
                    topColor = Color(0xFF334155),
                    bottomColor = Color(0xFF0F172A),
                    glowColor = CobaltContainer,
                    contentDescription = "Alle Apps öffnen",
                    size = 46.dp,
                    cornerRadius = 15.dp,
                    iconSize = 23.dp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(15.dp))
                        .clickable(onClick = onOpenAllApps)
                        .testTag("dock_all_apps_button")
                )
            }
        }
    }
}

@Composable
fun AllAppsLauncherOverlay(
    isOpen: Boolean,
    onSelectSection: (AppSection) -> Unit,
    onClose: () -> Unit
) {
    val ext = LocalSkoolzzColors.current
    AnimatedVisibility(
        visible = isOpen,
        enter = fadeIn() + scaleIn(initialScale = 0.94f),
        exit = fadeOut() + scaleOut(targetScale = 0.96f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(if (ext.isDark) Color(0xCC0B111E) else Color(0xB8DCE7F7))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClose
                ),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .widthIn(max = 760.dp)
                    .padding(16.dp)
                    .shadow(
                        elevation = 24.dp,
                        shape = RoundedCornerShape(28.dp),
                        ambientColor = CobaltContainer,
                        spotColor = CobaltPrimary
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    ),
                shape = RoundedCornerShape(28.dp),
                color = if (ext.isDark) ext.glassSurface.copy(alpha = 0.95f) else Color(0xF5FFFFFF),
                border = BorderStroke(2.dp, if (ext.isDark) ext.neonBorder.copy(alpha = 0.65f) else Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "\$koolZZ OS • ALLE APPS",
                                style = MaterialTheme.typography.labelSmall,
                                color = CobaltPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Eigenständige Werkzeuge & Apps",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "App-Übersicht schließen")
                        }
                    }

                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 104.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.height(340.dp)
                    ) {
                        items(SkoolzzOsAppsList) { app ->
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable {
                                        onSelectSection(app.section)
                                        onClose()
                                    }
                                    .padding(vertical = 6.dp, horizontal = 4.dp)
                                    .testTag("os_launcher_app_${app.title}"),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SkoolzzOsAppIcon(
                                    icon = app.icon,
                                    topColor = app.topColor,
                                    bottomColor = app.bottomColor,
                                    glowColor = app.glowColor,
                                    contentDescription = app.title,
                                    size = 64.dp,
                                    cornerRadius = 18.dp,
                                    iconSize = 30.dp,
                                    badgeText = app.badge
                                )
                                Text(
                                    text = app.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = app.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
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
                .shadow(
                    elevation = 18.dp,
                    shape = RoundedCornerShape(22.dp),
                    ambientColor = CobaltContainer,
                    spotColor = CobaltPrimary
                )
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
                1.8.dp,
                if (ext.isDark) MaterialTheme.colorScheme.primary.copy(alpha = 0.7f) else Color(0xFFE5DCBF)
            ),
            shadowElevation = 0.dp
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiAttachmentBar(
    attachments: List<AiAttachmentItem>,
    onAddAttachment: (AiAttachmentItem) -> Unit,
    onRemoveAttachment: (String) -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Foto oder Datei anhängen (KI liest direkt aus)"
) {
    val context = LocalContext.current
    val ext = LocalSkoolzzColors.current
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val name = AiAttachmentHelper.queryDisplayName(context, uri)
            val mime = AiAttachmentHelper.queryMimeType(context, uri, name)
            onAddAttachment(AiAttachmentItem(displayName = name, mimeType = mime, uri = uri))
        }
    }

    val documentPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val name = AiAttachmentHelper.queryDisplayName(context, uri)
            val mime = AiAttachmentHelper.queryMimeType(context, uri, name)
            onAddAttachment(AiAttachmentItem(displayName = name, mimeType = mime, uri = uri))
        }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            val bmp = AiAttachmentHelper.decodeScaledBitmapFromUri(context, uri)
            if (bmp != null) {
                onAddAttachment(
                    AiAttachmentItem(
                        displayName = "Kamera-Foto",
                        mimeType = "image/jpeg",
                        bitmap = bmp
                    )
                )
            }
        }
        pendingCameraUri = null
    }

    fun launchCameraCapture() {
        val dir = File(context.cacheDir, "ai_attachments").apply { mkdirs() }
        val file = File(dir, "capture_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        pendingCameraUri = uri
        takePictureLauncher.launch(uri)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchCameraCapture()
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 5.dp,
                shape = RoundedCornerShape(14.dp),
                ambientColor = TurquoiseGlow.copy(alpha = 0.25f),
                spotColor = SlateBevelShadow
            )
            .testTag("ai_attachment_bar"),
        shape = RoundedCornerShape(14.dp),
        color = if (ext.isDark) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f) else Color(0xF6F8FBFF),
        border = BorderStroke(
            1.4.dp,
            if (ext.isDark) TurquoiseGlow.copy(alpha = 0.45f) else LightOutlineVariant.copy(alpha = 0.85f)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = TurquoiseNeon,
                fontWeight = FontWeight.Bold
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Skoolzz3DSecondaryButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                    modifier = Modifier.testTag("attach_photo_button")
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = CobaltPrimary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Foto", fontWeight = FontWeight.SemiBold)
                }

                Skoolzz3DSecondaryButton(
                    onClick = {
                        val hasPerm = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasPerm) {
                            launchCameraCapture()
                        } else {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                    modifier = Modifier.testTag("attach_camera_button")
                ) {
                    Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = TurquoiseNeon, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Kamera", fontWeight = FontWeight.SemiBold)
                }

                Skoolzz3DSecondaryButton(
                    onClick = {
                        documentPickerLauncher.launch(
                            arrayOf(
                                "application/pdf",
                                "image/*",
                                "text/*",
                                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                                "*/*"
                            )
                        )
                    },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                    modifier = Modifier.testTag("attach_file_button")
                ) {
                    Icon(Icons.Default.AttachFile, contentDescription = null, tint = AmberTertiary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Datei / PDF", fontWeight = FontWeight.SemiBold)
                }
            }

            if (attachments.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    attachments.forEach { item ->
                        Surface(
                            shape = CircleShape,
                            color = if (ext.isDark) Color(0xFF0F766E) else TurquoiseContainer,
                            border = BorderStroke(1.3.dp, Color.White),
                            shadowElevation = 4.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 10.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = item.displayName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (ext.isDark) Color(0xFFCCFBF1) else TurquoiseDim,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.widthIn(max = 170.dp)
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.72f),
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .clickable { onRemoveAttachment(item.id) }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Anhang ${item.displayName} entfernen",
                                            tint = CobaltDeep,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
