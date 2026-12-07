package com.example.util

import android.content.Context
import android.graphics.Bitmap
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

data class LocalMlKitScanResult(
    val ocrText: String,
    val qrLinks: List<String>,
    val qualityWarning: String?
)

object LocalOcrQrAnalyzer {

    suspend fun analyzeBitmapOffline(bitmap: Bitmap): LocalMlKitScanResult {
        val inputImage = InputImage.fromBitmap(bitmap, 0)
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        val scanner = BarcodeScanning.getClient()

        val ocrText = suspendCancellableCoroutine { cont ->
            recognizer.process(inputImage)
                .addOnSuccessListener { result ->
                    if (cont.isActive) cont.resume(result.text.trim())
                }
                .addOnFailureListener {
                    if (cont.isActive) cont.resume("")
                }
        }

        val qrLinks = suspendCancellableCoroutine { cont ->
            scanner.process(inputImage)
                .addOnSuccessListener { codes ->
                    val vals = codes.mapNotNull { it.rawValue?.trim() }.filter { it.isNotEmpty() }.distinct()
                    if (cont.isActive) cont.resume(vals)
                }
                .addOnFailureListener {
                    if (cont.isActive) cont.resume(emptyList())
                }
        }

        val warning = evaluateQuality(bitmap)
        return LocalMlKitScanResult(
            ocrText = ocrText,
            qrLinks = qrLinks,
            qualityWarning = warning
        )
    }

    fun evaluateQuality(bmp: Bitmap): String? {
        if (bmp.width < 400 || bmp.height < 400) {
            return "Geringe Auflösung – näher herangehen & erneut scannen"
        }
        // Sample center luminance + simple edge contrast check for blur/darkness
        var sumLum = 0L
        var sumEdge = 0L
        var samples = 0
        val stepX = (bmp.width / 24).coerceAtLeast(1)
        val stepY = (bmp.height / 24).coerceAtLeast(1)
        var y = stepY
        while (y < bmp.height - stepY) {
            var x = stepX
            while (x < bmp.width - stepX) {
                val p = bmp.getPixel(x, y)
                val lum = (((p shr 16) and 0xFF) * 3 + ((p shr 8) and 0xFF) * 6 + (p and 0xFF)) / 10
                val pr = bmp.getPixel(x + stepX, y)
                val lumR = (((pr shr 16) and 0xFF) * 3 + ((pr shr 8) and 0xFF) * 6 + (pr and 0xFF)) / 10
                sumLum += lum
                sumEdge += kotlin.math.abs(lum - lumR)
                samples++
                x += stepX
            }
            y += stepY
        }
        if (samples > 0) {
            val avgLum = sumLum / samples
            val avgEdge = sumEdge / samples
            if (avgLum < 45) return "Bild zu dunkel – bitte besser beleuchten"
            if (avgEdge < 6) return "Unscharf / kontrastarm – ruhig halten & erneut scannen"
        }
        return null
    }
}

@Composable
fun CameraXLiveScannerPreview(
    onCaptured: (Bitmap) -> Unit,
    onError: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }
    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }

    DisposableEffect(lifecycleOwner) {
        val future = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)
        future.addListener({
            runCatching {
                val provider = future.get()
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                provider.unbindAll()
                provider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageCapture
                )
            }.onFailure { err ->
                onError(err.localizedMessage ?: "Kamera konnte nicht gestartet werden.")
            }
        }, executor)

        onDispose {
            runCatching { future.get().unbindAll() }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .clip(RoundedCornerShape(16.dp))
    ) {
        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxWidth().height(220.dp)
        )
        Button(
            onClick = {
                captureSingleBitmap(context, imageCapture, onCaptured, onError)
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
        ) {
            Text("Jetzt scannen")
        }
    }
}

private fun captureSingleBitmap(
    context: Context,
    imageCapture: ImageCapture,
    onCaptured: (Bitmap) -> Unit,
    onError: (String) -> Unit
) {
    imageCapture.takePicture(
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageCapturedCallback() {
            override fun onCaptureSuccess(image: ImageProxy) {
                val bmp = runCatching { image.toBitmap() }.getOrNull()
                image.close()
                if (bmp != null) onCaptured(bmp) else onError("Kamerabild konnte nicht gelesen werden.")
            }

            override fun onError(exception: ImageCaptureException) {
                onError(exception.localizedMessage ?: "Kameraaufnahme fehlgeschlagen.")
            }
        }
    )
}
