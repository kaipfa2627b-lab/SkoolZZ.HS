package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Paint
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltDeep
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.LightOutlineVariant
import com.example.ui.theme.LocalSkoolzzColors
import com.example.ui.theme.PinkAccent
import com.example.ui.theme.SlateBevelShadow
import com.example.ui.theme.SourceCodeProFamily
import com.example.ui.theme.TurquoiseGlow
import com.example.ui.theme.TurquoiseNeon

data class CollegeblockStroke(
    val points: List<Offset>,
    val colorArgb: Long,
    val widthPx: Float
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnimatedLinedCollegeblock(
    text: String,
    onTextChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    onAiTranscribeInk: ((Bitmap) -> Unit)? = null
) {
    val ext = LocalSkoolzzColors.current
    var isStylusMode by remember { mutableStateOf(false) }
    var currentPage by remember { mutableIntStateOf(0) }
    var pageCount by remember { mutableIntStateOf(1) }
    val pageTexts = remember { mutableStateListOf("") }
    val pageStrokes = remember { mutableStateListOf<List<CollegeblockStroke>>(emptyList()) }
    var activeStrokePoints by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var selectedColorArgb by remember { mutableStateOf(0xFF0058BEL) }
    var penWidthPx by remember { mutableFloatStateOf(5.5f) }
    var sheetSize by remember { mutableStateOf(IntSize(800, 720)) }

    // Keep internal pages in sync when external text (crash recovery / AI insert / reset) changes
    LaunchedEffect(text) {
        val delimiter = "\n\n--- Seite "
        val parts = if (text.contains(delimiter)) {
            text.split(Regex("\\n\\n--- Seite \\d+ ---\\n"))
        } else {
            listOf(text)
        }
        val currentJoined = pageTexts.joinToString("\n\n")
        if (text != currentJoined) {
            pageTexts.clear()
            pageTexts.addAll(parts.ifEmpty { listOf("") })
            while (pageStrokes.size < pageTexts.size) {
                pageStrokes.add(emptyList())
            }
            pageCount = pageTexts.size
            if (currentPage >= pageCount) currentPage = (pageCount - 1).coerceAtLeast(0)
        }
    }

    fun emitCombinedText() {
        val combined = if (pageTexts.size == 1) {
            pageTexts[0]
        } else {
            pageTexts.mapIndexed { idx, p ->
                if (idx == 0) p else "--- Seite ${idx + 1} ---\n$p"
            }.joinToString("\n\n")
        }
        onTextChange(combined)
    }

    fun renderInkPageBitmap(): Bitmap {
        val w = sheetSize.width.coerceIn(480, 1400)
        val h = sheetSize.height.coerceIn(480, 1400)
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bmp)
        canvas.drawColor(android.graphics.Color.WHITE)

        val linePaint = Paint().apply {
            color = android.graphics.Color.argb(55, 59, 130, 246)
            strokeWidth = 2f
        }
        val step = (h / 12f).coerceAtLeast(36f)
        var y = step
        while (y < h) {
            canvas.drawLine(0f, y, w.toFloat(), y, linePaint)
            y += step
        }

        val strokes = pageStrokes.getOrNull(currentPage).orEmpty()
        strokes.forEach { stroke ->
            if (stroke.points.size >= 2) {
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = stroke.colorArgb.toInt()
                    strokeWidth = stroke.widthPx
                    style = Paint.Style.STROKE
                    strokeCap = Paint.Cap.ROUND
                    strokeJoin = Paint.Join.ROUND
                }
                val path = android.graphics.Path()
                path.moveTo(stroke.points.first().x, stroke.points.first().y)
                for (i in 1 until stroke.points.size) {
                    path.lineTo(stroke.points[i].x, stroke.points[i].y)
                }
                canvas.drawPath(path, p)
            }
        }
        return bmp
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Dual Input + Page Controls Bar
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (!isStylusMode) {
                Skoolzz3DPrimaryButton(
                    onClick = { isStylusMode = false },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                    modifier = Modifier.testTag("collegeblock_mode_keyboard")
                ) {
                    Icon(Icons.Default.Keyboard, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Tastatur", color = Color.White, fontWeight = FontWeight.Bold)
                }
                Skoolzz3DSecondaryButton(
                    onClick = { isStylusMode = true },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                    modifier = Modifier.testTag("collegeblock_mode_stylus")
                ) {
                    Icon(Icons.Default.Draw, contentDescription = null, tint = CobaltPrimary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Stift / Handschrift", fontWeight = FontWeight.Bold)
                }
            } else {
                Skoolzz3DSecondaryButton(
                    onClick = { isStylusMode = false },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                    modifier = Modifier.testTag("collegeblock_mode_keyboard")
                ) {
                    Icon(Icons.Default.Keyboard, contentDescription = null, tint = CobaltPrimary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Tastatur", fontWeight = FontWeight.Bold)
                }
                Skoolzz3DPrimaryButton(
                    onClick = { isStylusMode = true },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                    modifier = Modifier.testTag("collegeblock_mode_stylus")
                ) {
                    Icon(Icons.Default.Draw, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Stift aktiv", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            // Page Turn Controls
            Skoolzz3DSecondaryButton(
                enabled = currentPage > 0,
                onClick = { if (currentPage > 0) currentPage -= 1 },
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Vorherige Seite", modifier = Modifier.size(16.dp))
            }

            Surface(
                shape = CircleShape,
                color = if (ext.isDark) MaterialTheme.colorScheme.surfaceVariant else Color.White,
                border = BorderStroke(1.3.dp, LightOutlineVariant.copy(alpha = 0.8f)),
                shadowElevation = 3.dp
            ) {
                Text(
                    text = "Seite ${currentPage + 1} / $pageCount",
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = SourceCodeProFamily,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                )
            }

            Skoolzz3DSecondaryButton(
                enabled = currentPage < pageCount - 1,
                onClick = { if (currentPage < pageCount - 1) currentPage += 1 },
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Nächste Seite", modifier = Modifier.size(16.dp))
            }

            Skoolzz3DSecondaryButton(
                onClick = {
                    pageTexts.add("")
                    pageStrokes.add(emptyList())
                    pageCount = pageTexts.size
                    currentPage = pageCount - 1
                    emitCombinedText()
                },
                contentPadding = PaddingValues(horizontal = 11.dp, vertical = 7.dp),
                modifier = Modifier.testTag("collegeblock_add_page_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = TurquoiseNeon, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Neues Blatt", fontWeight = FontWeight.Bold)
            }
        }

        // Stylus Tool Strip (Pen Color, Thickness, Undo, Clear, AI Handwrite-to-Text)
        if (isStylusMode) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val inkColors = listOf(
                    0xFF0058BEL to "Kobaltblau",
                    0xFF0F172AL to "Schwarz",
                    0xFFDC2626L to "Rot",
                    0xFF008B7EL to "Türkis"
                )
                inkColors.forEach { (argb, label) ->
                    val selected = selectedColorArgb == argb
                    Surface(
                        shape = CircleShape,
                        color = Color(argb),
                        border = BorderStroke(if (selected) 2.6.dp else 1.4.dp, Color.White),
                        modifier = Modifier
                            .size(if (selected) 30.dp else 26.dp)
                            .shadow(if (selected) 6.dp else 2.dp, CircleShape)
                            .clip(CircleShape)
                            .clickable { selectedColorArgb = argb }
                    ) {}
                }

                Skoolzz3DSecondaryButton(
                    onClick = { penWidthPx = if (penWidthPx < 8f) 11f else 5.5f },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(if (penWidthPx < 8f) "Stift: Fein" else "Marker: Dick", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }

                Skoolzz3DSecondaryButton(
                    enabled = pageStrokes.getOrNull(currentPage).orEmpty().isNotEmpty(),
                    onClick = {
                        val list = pageStrokes.getOrNull(currentPage).orEmpty()
                        if (list.isNotEmpty()) {
                            pageStrokes[currentPage] = list.dropLast(1)
                        }
                    },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Strich rückgängig", modifier = Modifier.size(16.dp))
                }

                Skoolzz3DSecondaryButton(
                    enabled = pageStrokes.getOrNull(currentPage).orEmpty().isNotEmpty(),
                    onClick = { pageStrokes[currentPage] = emptyList() },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = "Stift auf Blatt löschen", tint = PinkAccent, modifier = Modifier.size(16.dp))
                }

                if (onAiTranscribeInk != null) {
                    Skoolzz3DSecondaryButton(
                        enabled = pageStrokes.getOrNull(currentPage).orEmpty().isNotEmpty(),
                        onClick = { onAiTranscribeInk(renderInkPageBitmap()) },
                        contentPadding = PaddingValues(horizontal = 11.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("collegeblock_transcribe_ink_button")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = CobaltPrimary, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Handschrift → Text (KI)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Physical 3D Stacked Paper Backing + Animated Page-Flip Lined Sheet
        Box(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
            // 2 stacked paper pages underneath for authentic 3D Collegeblock depth
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
                    .offset(x = 5.dp, y = 7.dp),
                shape = RoundedCornerShape(16.dp),
                color = if (ext.isDark) Color(0xFF151C28) else Color(0xFFEAEFF7),
                border = BorderStroke(1.2.dp, LightOutlineVariant.copy(alpha = 0.65f))
            ) {}
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
                    .offset(x = 2.dp, y = 3.dp),
                shape = RoundedCornerShape(16.dp),
                color = if (ext.isDark) Color(0xFF18202F) else Color(0xFFF3F6FC),
                border = BorderStroke(1.2.dp, LightOutlineVariant.copy(alpha = 0.78f))
            ) {}

            AnimatedContent(
                targetState = currentPage,
                transitionSpec = {
                    val forward = targetState >= initialState
                    val slideIn = slideInHorizontally(tween(340)) { w -> if (forward) w / 2 else -w / 2 }
                    val slideOut = slideOutHorizontally(tween(300)) { w -> if (forward) -w / 2 else w / 2 }
                    (slideIn + fadeIn(tween(260)) + scaleIn(tween(320), initialScale = 0.94f)) togetherWith
                        (slideOut + fadeOut(tween(220)) + scaleOut(tween(260), targetScale = 0.96f))
                },
                label = "collegeblock_page_flip"
            ) { pageIdx ->
                val paperBg = if (ext.isDark) Color(0xFF1D2638) else Color(0xFFFFFDF7)
                val lineColor = if (ext.isDark) Color(0xFF3B82F6).copy(alpha = 0.25f) else Color(0xFF3B82F6).copy(alpha = 0.26f)
                val marginColor = if (ext.isDark) PinkAccent.copy(alpha = 0.45f) else Color(0xFFEF4444).copy(alpha = 0.42f)

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .shadow(
                            elevation = 12.dp,
                            shape = RoundedCornerShape(16.dp),
                            ambientColor = CobaltContainer.copy(alpha = 0.45f),
                            spotColor = SlateBevelShadow
                        ),
                    shape = RoundedCornerShape(16.dp),
                    color = paperBg,
                    border = BorderStroke(1.6.dp, if (ext.isDark) TurquoiseGlow.copy(alpha = 0.5f) else Color.White)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clipToBounds()
                            .onSizeChanged { sheetSize = it }
                    ) {
                        // Ruled Collegeblock Lines, Red Margin, Punched Holes & Left Spiral Rings
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val lineStepPx = 28.dp.toPx()
                            val topOffsetPx = 38.dp.toPx()
                            val marginXPx = 50.dp.toPx()

                            // Top subtle paper tint
                            drawRect(
                                brush = Brush.verticalGradient(
                                    listOf(
                                        Color(0xFFDBEAFE).copy(alpha = if (ext.isDark) 0.08f else 0.30f),
                                        Color.Transparent
                                    )
                                ),
                                size = Size(size.width, topOffsetPx)
                            )

                            // Horizontal ruled lines
                            var y = topOffsetPx
                            while (y < size.height - 8.dp.toPx()) {
                                drawLine(
                                    color = lineColor,
                                    start = Offset(24.dp.toPx(), y),
                                    end = Offset(size.width - 10.dp.toPx(), y),
                                    strokeWidth = 1.2.dp.toPx()
                                )
                                y += lineStepPx
                            }

                            // Red vertical margin line
                            drawLine(
                                color = marginColor,
                                start = Offset(marginXPx, 8.dp.toPx()),
                                end = Offset(marginXPx, size.height - 8.dp.toPx()),
                                strokeWidth = 1.5.dp.toPx()
                            )

                            // Spiral binding holes & metallic loops along the left edge
                            val ringCount = 9
                            val spacing = (size.height - 32.dp.toPx()) / (ringCount - 1).coerceAtLeast(1)
                            for (i in 0 until ringCount) {
                                val cy = 16.dp.toPx() + i * spacing
                                // Binder punch hole
                                drawCircle(
                                    color = if (ext.isDark) Color(0xFF0F172A) else Color(0xFFCBD5E1),
                                    radius = 4.2.dp.toPx(),
                                    center = Offset(18.dp.toPx(), cy)
                                )
                                // 3D metallic spiral ring
                                drawRoundRect(
                                    brush = Brush.horizontalGradient(
                                        listOf(Color(0xFF64748B), Color(0xFFE2E8F0), Color(0xFF475569))
                                    ),
                                    topLeft = Offset(2.dp.toPx(), cy - 2.4.dp.toPx()),
                                    size = Size(17.dp.toPx(), 4.8.dp.toPx()),
                                    cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                                )
                            }
                        }

                        // Typed text aligned to ruled 28.dp lines
                        val safePageText = pageTexts.getOrElse(pageIdx) { "" }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = 58.dp, end = 14.dp, top = 16.dp, bottom = 10.dp)
                        ) {
                            BasicTextField(
                                value = safePageText,
                                onValueChange = { updated ->
                                    if (pageIdx in pageTexts.indices) {
                                        pageTexts[pageIdx] = updated
                                        emitCombinedText()
                                    }
                                },
                                enabled = !isStylusMode,
                                textStyle = TextStyle(
                                    color = if (ext.isDark) Color(0xFFE2E8F0) else Color(0xFF0F172A),
                                    fontSize = 15.sp,
                                    lineHeight = 28.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                cursorBrush = SolidColor(CobaltPrimary),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("collegeblock_input"),
                                decorationBox = { innerTextField ->
                                    if (safePageText.isEmpty() && pageStrokes.getOrNull(pageIdx).orEmpty().isEmpty()) {
                                        Text(
                                            text = if (isStylusMode) {
                                                "Mit Stift oder Finger direkt auf die Linien schreiben..."
                                            } else {
                                                "Hier tippen oder oben auf „Stift / Handschrift“ wechseln..."
                                            },
                                            style = TextStyle(
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                                fontSize = 14.sp,
                                                lineHeight = 28.sp
                                            )
                                        )
                                    }
                                    innerTextField()
                                }
                            )
                        }

                        // Handwriting / Stylus Ink Overlay (renders always, interactive in Stylus mode)
                        val savedStrokes = pageStrokes.getOrNull(pageIdx).orEmpty()
                        val drawModifier = if (isStylusMode) {
                            Modifier
                                .fillMaxSize()
                                .pointerInput(pageIdx, selectedColorArgb, penWidthPx) {
                                    awaitEachGesture {
                                        val down = awaitFirstDown(requireUnconsumed = false)
                                        down.consume()
                                        var points = listOf(down.position)
                                        activeStrokePoints = points
                                        while (true) {
                                            val event = awaitPointerEvent()
                                            val change = event.changes.firstOrNull() ?: break
                                            if (!change.pressed) {
                                                change.consume()
                                                break
                                            }
                                            change.consume()
                                            points = points + change.position
                                            activeStrokePoints = points
                                        }
                                        if (points.size >= 2 && pageIdx in pageStrokes.indices) {
                                            pageStrokes[pageIdx] = pageStrokes[pageIdx] + CollegeblockStroke(
                                                points = points,
                                                colorArgb = selectedColorArgb,
                                                widthPx = penWidthPx
                                            )
                                        }
                                        activeStrokePoints = emptyList()
                                    }
                                }
                                .testTag("collegeblock_stylus_canvas")
                        } else {
                            Modifier.fillMaxSize()
                        }

                        Canvas(modifier = drawModifier) {
                            fun drawInkStroke(points: List<Offset>, color: Color, width: Float) {
                                if (points.size < 2) return
                                val path = Path().apply {
                                    moveTo(points.first().x, points.first().y)
                                    for (i in 1 until points.size) {
                                        val prev = points[i - 1]
                                        val curr = points[i]
                                        quadraticTo(prev.x, prev.y, (prev.x + curr.x) / 2f, (prev.y + curr.y) / 2f)
                                    }
                                }
                                drawPath(
                                    path = path,
                                    color = color,
                                    style = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                            }

                            savedStrokes.forEach { st ->
                                drawInkStroke(st.points, Color(st.colorArgb), st.widthPx)
                            }
                            if (activeStrokePoints.size >= 2) {
                                drawInkStroke(activeStrokePoints, Color(selectedColorArgb), penWidthPx)
                            }
                        }
                    }
                }
            }
        }
    }
}
