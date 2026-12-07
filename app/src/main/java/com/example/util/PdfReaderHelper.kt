package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import com.aistudio.skoolzzhs.shared.security.SkoolzzVaultCrypto
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.coroutines.resume

data class ImportedPdfResult(
    val localPath: String,
    val displayName: String,
    val pageCount: Int,
    val fileSizeBytes: Long
)

object PdfReaderHelper {

    fun importPdfFromUri(context: Context, uri: Uri, subDir: String = "pdfs"): ImportedPdfResult? {
        return runCatching {
            val dir = File(context.filesDir, subDir).apply { mkdirs() }
            val name = queryDisplayName(context, uri) ?: "Schul_PDF_${System.currentTimeMillis()}.pdf"
            val safeName = name.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val dest = File(dir, "${System.currentTimeMillis()}_$safeName")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(dest).use { output ->
                    input.copyTo(output)
                }
            } ?: return null

            val pages = countPdfPages(dest)
            ImportedPdfResult(
                localPath = dest.absolutePath,
                displayName = name,
                pageCount = pages.coerceAtLeast(1),
                fileSizeBytes = dest.length()
            )
        }.getOrNull()
    }

    fun countPdfPages(file: File): Int {
        if (!file.exists()) return 0
        return runCatching {
            ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    renderer.pageCount
                }
            }
        }.getOrDefault(0)
    }

    fun renderPdfPage(filePath: String, zeroBasedPageIndex: Int, maxWidth: Int = 1080): Bitmap? {
        val file = File(filePath)
        if (!file.exists()) return null
        return runCatching {
            ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    if (renderer.pageCount <= 0) return null
                    val safeIdx = zeroBasedPageIndex.coerceIn(0, renderer.pageCount - 1)
                    renderer.openPage(safeIdx).use { page ->
                        val ratio = page.height.toFloat() / page.width.coerceAtLeast(1).toFloat()
                        val w = maxWidth.coerceAtMost(1400)
                        val h = (w * ratio).toInt().coerceAtLeast(100)
                        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                        val canvas = Canvas(bmp)
                        canvas.drawColor(Color.WHITE)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        bmp
                    }
                }
            }
        }.getOrNull()
    }

    /**
     * Extrahiert per Offline-ML-Kit-OCR Volltext aus den ersten PDF-Seiten zur lokalen Suchindexierung.
     */
    suspend fun extractPdfOcrText(filePath: String, maxPages: Int = 5): String = withContext(Dispatchers.IO) {
        val file = File(filePath)
        if (!file.exists()) return@withContext ""
        val total = countPdfPages(file).coerceAtMost(maxPages)
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        val builder = StringBuilder()
        for (i in 0 until total) {
            val bmp = renderPdfPage(filePath, i, maxWidth = 1000) ?: continue
            val pageText = suspendCancellableCoroutine<String> { cont ->
                val img = InputImage.fromBitmap(bmp, 0)
                recognizer.process(img)
                    .addOnSuccessListener { result ->
                        if (cont.isActive) cont.resume(result.text.trim())
                    }
                    .addOnFailureListener {
                        if (cont.isActive) cont.resume("")
                    }
            }
            if (pageText.isNotBlank()) {
                builder.append("S. ${i + 1}: ").append(pageText).append("\n\n")
            }
        }
        builder.toString().trim()
    }

    fun loadEncryptedScanBitmap(encPath: String): Bitmap? {
        val file = File(encPath)
        if (!file.exists()) return null
        return runCatching {
            val decrypted = if (encPath.endsWith(".enc", ignoreCase = true)) {
                SkoolzzVaultCrypto.decryptBytes(file.readBytes())
            } else {
                file.readBytes()
            }
            BitmapFactory.decodeByteArray(decrypted, 0, decrypted.size)
        }.getOrNull()
    }

    private fun queryDisplayName(context: Context, uri: Uri): String? {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) return cursor.getString(idx)
            }
        }
        return uri.lastPathSegment
    }
}
