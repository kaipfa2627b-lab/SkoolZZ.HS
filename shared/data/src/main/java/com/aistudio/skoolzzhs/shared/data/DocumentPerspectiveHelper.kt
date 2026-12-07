package com.aistudio.skoolzzhs.shared.data

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class NormalizedPoint(
    val x: Float,
    val y: Float
)

data class DocumentQuadResult(
    val topLeft: NormalizedPoint,
    val topRight: NormalizedPoint,
    val bottomRight: NormalizedPoint,
    val bottomLeft: NormalizedPoint,
    val confidencePercent: Int,
    val wasAdjusted: Boolean
)

data class PerspectiveWarpOutcome(
    val straightenedBitmap: Bitmap,
    val quad: DocumentQuadResult
)

/**
 * Reine Kotlin/Android-Dokumentkanten-Erkennung und 4-Punkt-Perspektiv-Entzerrung
 * über `android.graphics.Matrix.setPolyToPoly` (ohne natives OpenCV-SDK).
 */
object DocumentPerspectiveHelper {

    fun detectQuadFromLumaGrid(
        luma: IntArray,
        gridW: Int,
        gridH: Int
    ): DocumentQuadResult {
        if (gridW < 4 || gridH < 4 || luma.size < gridW * gridH) {
            return fullFrameQuad(adjusted = false, confidence = 40)
        }

        // Rand-Hintergrundhelligkeit (äußerer 1-Pixel-Saum) vs. Innenbereich (mittleres Drittel)
        val borderSamples = mutableListOf<Int>()
        for (x in 0 until gridW) {
            borderSamples += luma[x]
            borderSamples += luma[(gridH - 1) * gridW + x]
        }
        for (y in 1 until gridH - 1) {
            borderSamples += luma[y * gridW]
            borderSamples += luma[y * gridW + (gridW - 1)]
        }
        val borderAvg = borderSamples.average()

        val innerSamples = mutableListOf<Int>()
        for (y in gridH / 3 until (gridH * 2) / 3) {
            for (x in gridW / 3 until (gridW * 2) / 3) {
                innerSamples += luma[y * gridW + x]
            }
        }
        val innerAvg = if (innerSamples.isNotEmpty()) innerSamples.average() else borderAvg
        val contrastDiff = abs(innerAvg - borderAvg)

        // Wenn kein ausreichender Kontrast zwischen Blatt und Tisch herrscht, nur sanften Randbeschnitt nutzen
        if (contrastDiff < 18.0) {
            return DocumentQuadResult(
                topLeft = NormalizedPoint(0.02f, 0.02f),
                topRight = NormalizedPoint(0.98f, 0.02f),
                bottomRight = NormalizedPoint(0.98f, 0.98f),
                bottomLeft = NormalizedPoint(0.02f, 0.98f),
                confidencePercent = 55,
                wasAdjusted = true
            )
        }

        val threshold = (borderAvg + innerAvg) / 2.0
        val paperIsBrighter = innerAvg > borderAvg

        var minSum = Int.MAX_VALUE
        var maxSum = Int.MIN_VALUE
        var minDiff = Int.MAX_VALUE
        var maxDiff = Int.MIN_VALUE

        var tl = 0 to 0
        var tr = (gridW - 1) to 0
        var br = (gridW - 1) to (gridH - 1)
        var bl = 0 to (gridH - 1)
        var fgCount = 0

        for (y in 0 until gridH) {
            for (x in 0 until gridW) {
                val v = luma[y * gridW + x].toDouble()
                val isPaper = if (paperIsBrighter) v >= threshold else v <= threshold
                if (isPaper) {
                    fgCount++
                    val sum = x + y
                    val diff = x - y
                    if (sum < minSum) {
                        minSum = sum
                        tl = x to y
                    }
                    if (sum > maxSum) {
                        maxSum = sum
                        br = x to y
                    }
                    if (diff > maxDiff) {
                        maxDiff = diff
                        tr = x to y
                    }
                    if (diff < minDiff) {
                        minDiff = diff
                        bl = x to y
                    }
                }
            }
        }

        val totalCells = (gridW * gridH).toFloat()
        val coverage = fgCount / totalCells
        if (coverage < 0.14f) {
            return fullFrameQuad(adjusted = false, confidence = 35)
        }

        fun toNorm(pt: Pair<Int, Int>): NormalizedPoint = NormalizedPoint(
            x = (pt.first.toFloat() / (gridW - 1).coerceAtLeast(1)).coerceIn(0f, 1f),
            y = (pt.second.toFloat() / (gridH - 1).coerceAtLeast(1)).coerceIn(0f, 1f)
        )

        val pTl = toNorm(tl)
        val pTr = toNorm(tr)
        val pBr = toNorm(br)
        val pBl = toNorm(bl)

        val area = abs(
            (pTl.x * pTr.y - pTr.x * pTl.y) +
                (pTr.x * pBr.y - pBr.x * pTr.y) +
                (pBr.x * pBl.y - pBl.x * pBr.y) +
                (pBl.x * pTl.y - pTl.x * pBl.y)
        ) / 2f

        if (area < 0.16f) {
            return fullFrameQuad(adjusted = false, confidence = 35)
        }

        val confidence = (50 + (contrastDiff / 2.2)).roundToInt().coerceIn(55, 98)
        return DocumentQuadResult(
            topLeft = pTl,
            topRight = pTr,
            bottomRight = pBr,
            bottomLeft = pBl,
            confidencePercent = confidence,
            wasAdjusted = true
        )
    }

    fun straightenDocumentBitmap(source: Bitmap): PerspectiveWarpOutcome {
        val gridW = 64
        val gridH = 64
        val scaled = Bitmap.createScaledBitmap(source, gridW, gridH, true)
        val pixels = IntArray(gridW * gridH)
        scaled.getPixels(pixels, 0, gridW, 0, 0, gridW, gridH)
        if (scaled != source) scaled.recycle()

        val luma = IntArray(pixels.size) { idx ->
            val p = pixels[idx]
            (((p shr 16) and 0xFF) * 3 + ((p shr 8) and 0xFF) * 6 + (p and 0xFF)) / 10
        }

        val quad = detectQuadFromLumaGrid(luma, gridW, gridH)
        if (!quad.wasAdjusted) {
            return PerspectiveWarpOutcome(source, quad)
        }

        val w = source.width.toFloat()
        val h = source.height.toFloat()

        val sx0 = quad.topLeft.x * w
        val sy0 = quad.topLeft.y * h
        val sx1 = quad.topRight.x * w
        val sy1 = quad.topRight.y * h
        val sx2 = quad.bottomRight.x * w
        val sy2 = quad.bottomRight.y * h
        val sx3 = quad.bottomLeft.x * w
        val sy3 = quad.bottomLeft.y * h

        val topWidth = hypot(sx1 - sx0, sy1 - sy0)
        val bottomWidth = hypot(sx2 - sx3, sy2 - sy3)
        val leftHeight = hypot(sx3 - sx0, sy3 - sy0)
        val rightHeight = hypot(sx2 - sx1, sy2 - sy1)

        val outW = max(topWidth, bottomWidth).roundToInt().coerceIn(240, source.width.coerceAtLeast(240))
        val outH = max(leftHeight, rightHeight).roundToInt().coerceIn(240, source.height.coerceAtLeast(240))

        val srcPoints = floatArrayOf(sx0, sy0, sx1, sy1, sx2, sy2, sx3, sy3)
        val dstPoints = floatArrayOf(
            0f, 0f,
            outW.toFloat(), 0f,
            outW.toFloat(), outH.toFloat(),
            0f, outH.toFloat()
        )

        val matrix = Matrix()
        val ok = matrix.setPolyToPoly(srcPoints, 0, dstPoints, 0, 4)
        if (!ok) {
            val minX = min(min(sx0, sx1), min(sx2, sx3)).roundToInt().coerceIn(0, source.width - 1)
            val maxX = max(max(sx0, sx1), max(sx2, sx3)).roundToInt().coerceIn(minX + 1, source.width)
            val minY = min(min(sy0, sy1), min(sy2, sy3)).roundToInt().coerceIn(0, source.height - 1)
            val maxY = max(max(sy0, sy1), max(sy2, sy3)).roundToInt().coerceIn(minY + 1, source.height)
            val cropW = (maxX - minX).coerceAtLeast(1)
            val cropH = (maxY - minY).coerceAtLeast(1)
            return if (cropW >= 24 && cropH >= 24) {
                PerspectiveWarpOutcome(Bitmap.createBitmap(source, minX, minY, cropW, cropH), quad)
            } else {
                PerspectiveWarpOutcome(source, quad.copy(wasAdjusted = false))
            }
        }

        val output = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG or Paint.DITHER_FLAG)
        canvas.drawBitmap(source, matrix, paint)
        return PerspectiveWarpOutcome(output, quad)
    }

    private fun fullFrameQuad(adjusted: Boolean, confidence: Int) = DocumentQuadResult(
        topLeft = NormalizedPoint(0f, 0f),
        topRight = NormalizedPoint(1f, 0f),
        bottomRight = NormalizedPoint(1f, 1f),
        bottomLeft = NormalizedPoint(0f, 1f),
        confidencePercent = confidence,
        wasAdjusted = adjusted
    )
}
