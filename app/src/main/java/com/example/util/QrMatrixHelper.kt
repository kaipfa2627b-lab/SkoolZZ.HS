package com.example.util

/**
 * Delegiert an den gemeinsamen Offline-QR-Encoder in :shared:data.
 */
object QrMatrixHelper {
    fun encodeQrVersion3(payload: String): Array<BooleanArray> =
        com.aistudio.skoolzzhs.shared.data.QrMatrixHelper.encodeQrVersion3(payload)
}
