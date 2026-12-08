package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import java.util.zip.ZipInputStream
import kotlin.coroutines.resume

data class AiAttachmentItem(
    val id: String = UUID.randomUUID().toString(),
    val displayName: String,
    val mimeType: String,
    val bitmap: Bitmap? = null,
    val uri: Uri? = null
)

data class ExtractedAttachmentPayload(
    val bitmaps: List<Bitmap>,
    val textContext: String,
    val summaryNames: List<String>
) {
    val hasContent: Boolean get() = bitmaps.isNotEmpty() || textContext.isNotBlank()
}

object AiAttachmentHelper {

    fun queryDisplayName(context: Context, uri: Uri): String {
        val queried = runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else null
            }
        }.getOrNull()
        return queried?.takeIf { it.isNotBlank() }
            ?: uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() }
            ?: "Anhang"
    }

    fun queryMimeType(context: Context, uri: Uri, displayName: String): String {
        val resolved = runCatching { context.contentResolver.getType(uri) }.getOrNull()
        if (!resolved.isNullOrBlank()) return resolved.lowercase()
        val lower = displayName.lowercase()
        return when {
            lower.endsWith(".pdf") -> "application/pdf"
            lower.endsWith(".png") -> "image/png"
            lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".webp") -> "image/jpeg"
            lower.endsWith(".docx") -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            lower.endsWith(".csv") -> "text/csv"
            lower.endsWith(".md") -> "text/markdown"
            lower.endsWith(".json") -> "application/json"
            else -> "text/plain"
        }
    }

    fun decodeScaledBitmapFromUri(context: Context, uri: Uri, maxDim: Int = 1280): Bitmap? {
        return runCatching {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            var sampleSize = 1
            val longest = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
            if (longest > maxDim) {
                while (longest / (sampleSize * 2) >= maxDim) {
                    sampleSize *= 2
                }
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return null
            scaleBitmap(decoded, maxDim)
        }.getOrNull()
    }

    fun scaleBitmap(bitmap: Bitmap, maxDim: Int = 1280): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= maxDim && h <= maxDim) return bitmap
        val ratio = minOf(maxDim.toFloat() / w.coerceAtLeast(1), maxDim.toFloat() / h.coerceAtLeast(1))
        val targetW = (w * ratio).toInt().coerceAtLeast(1)
        val targetH = (h * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }

    private suspend fun ocrBitmapOffline(bitmap: Bitmap): String =
        runCatching {
            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            suspendCancellableCoroutine { cont ->
                val img = InputImage.fromBitmap(bitmap, 0)
                recognizer.process(img)
                    .addOnSuccessListener { res ->
                        if (cont.isActive) cont.resume(res.text.trim())
                    }
                    .addOnFailureListener {
                        if (cont.isActive) cont.resume("")
                    }
            }
        }.getOrDefault("")

    private fun extractDocxPlainText(context: Context, uri: Uri, maxChars: Int): String {
        return runCatching {
            context.contentResolver.openInputStream(uri)?.use { raw ->
                ZipInputStream(raw).use { zip ->
                    var entry = zip.nextEntry
                    while (entry != null) {
                        if (entry.name == "word/document.xml") {
                            val xml = zip.bufferedReader(Charsets.UTF_8).readText()
                            return xml
                                .replace(Regex("</w:p>"), "\n")
                                .replace(Regex("<[^>]+>"), " ")
                                .replace(Regex("[ \\t]+"), " ")
                                .replace(Regex("\\n{3,}"), "\n\n")
                                .trim()
                                .take(maxChars)
                        }
                        entry = zip.nextEntry
                    }
                }
            }
            ""
        }.getOrDefault("")
    }

    private fun extractPlainTextFromUri(context: Context, uri: Uri, maxChars: Int): String {
        return runCatching {
            context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { reader ->
                val buf = CharArray(maxChars)
                val read = reader.read(buf, 0, maxChars)
                if (read <= 0) "" else String(buf, 0, read)
                    .replace(Regex("[\\u0000-\\u0008\\u000B\\u000C\\u000E-\\u001F]"), " ")
                    .trim()
            }.orEmpty()
        }.getOrDefault("")
    }

    suspend fun extractFromAttachments(
        context: Context,
        items: List<AiAttachmentItem>,
        maxImages: Int = 4,
        maxTextChars: Int = 18_000
    ): ExtractedAttachmentPayload = withContext(Dispatchers.IO) {
        if (items.isEmpty()) {
            return@withContext ExtractedAttachmentPayload(emptyList(), "", emptyList())
        }

        val bitmaps = mutableListOf<Bitmap>()
        val textBuilder = StringBuilder()
        val names = mutableListOf<String>()

        for (item in items) {
            names.add(item.displayName)
            val inlineBmp = item.bitmap
            if (inlineBmp != null) {
                val scaled = scaleBitmap(inlineBmp)
                if (bitmaps.size < maxImages) {
                    bitmaps.add(scaled)
                }
                val ocr = ocrBitmapOffline(scaled)
                if (ocr.isNotBlank()) {
                    textBuilder.append("--- Anhang (Foto): ").append(item.displayName).append(" ---\n")
                        .append(ocr).append("\n\n")
                } else {
                    textBuilder.append("--- Anhang (Foto): ").append(item.displayName)
                        .append(" (Bilddaten direkt angehängt) ---\n\n")
                }
                continue
            }

            val uri = item.uri ?: continue
            val mime = item.mimeType.lowercase()
            val lowerName = item.displayName.lowercase()

            when {
                mime.startsWith("image/") -> {
                    val decoded = decodeScaledBitmapFromUri(context, uri)
                    if (decoded != null) {
                        if (bitmaps.size < maxImages) {
                            bitmaps.add(decoded)
                        }
                        val ocr = ocrBitmapOffline(decoded)
                        textBuilder.append("--- Anhang (Bild): ").append(item.displayName).append(" ---\n")
                        if (ocr.isNotBlank()) {
                            textBuilder.append(ocr).append("\n\n")
                        } else {
                            textBuilder.append("(Bildinhalt direkt an Vision-KI übergeben)\n\n")
                        }
                    }
                }

                mime == "application/pdf" || lowerName.endsWith(".pdf") -> {
                    val tempFile = File(context.cacheDir, "ai_pdf_${System.currentTimeMillis()}.pdf")
                    val copied = runCatching {
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            FileOutputStream(tempFile).use { output -> input.copyTo(output) }
                        } != null
                    }.getOrDefault(false)

                    if (copied && tempFile.exists()) {
                        val pageCount = PdfReaderHelper.countPdfPages(tempFile).coerceAtLeast(1)
                        val pagesToRender = minOf(pageCount, (maxImages - bitmaps.size).coerceAtLeast(0), 3)
                        for (idx in 0 until pagesToRender) {
                            PdfReaderHelper.renderPdfPage(tempFile.absolutePath, idx, maxWidth = 1100)?.let { pageBmp ->
                                bitmaps.add(scaleBitmap(pageBmp))
                            }
                        }
                        val pdfOcr = PdfReaderHelper.extractPdfOcrText(tempFile.absolutePath, maxPages = 5)
                        textBuilder.append("--- Anhang (PDF, $pageCount Seiten): ").append(item.displayName).append(" ---\n")
                        if (pdfOcr.isNotBlank()) {
                            textBuilder.append(pdfOcr).append("\n\n")
                        } else {
                            textBuilder.append("(Gerenderte PDF-Seiten direkt an Vision-KI übergeben)\n\n")
                        }
                        tempFile.delete()
                    }
                }

                mime.contains("wordprocessingml") || lowerName.endsWith(".docx") -> {
                    val docText = extractDocxPlainText(context, uri, maxTextChars)
                    if (docText.isNotBlank()) {
                        textBuilder.append("--- Anhang (Dokument): ").append(item.displayName).append(" ---\n")
                            .append(docText).append("\n\n")
                    }
                }

                else -> {
                    val plain = extractPlainTextFromUri(context, uri, maxTextChars)
                    if (plain.isNotBlank()) {
                        textBuilder.append("--- Anhang (Datei): ").append(item.displayName).append(" ---\n")
                            .append(plain).append("\n\n")
                    }
                }
            }
        }

        ExtractedAttachmentPayload(
            bitmaps = bitmaps.take(maxImages),
            textContext = textBuilder.toString().trim().take(maxTextChars),
            summaryNames = names
        )
    }
}
