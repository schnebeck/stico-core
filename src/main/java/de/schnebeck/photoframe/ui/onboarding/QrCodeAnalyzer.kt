// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.ui.onboarding

import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.LuminanceSource
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.ReaderException
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader

/** Looks for a QR code in the brightness plane of each camera frame. */
class QrCodeAnalyzer(private val onCode: (String) -> Unit) : ImageAnalysis.Analyzer {
    private val reader = QRCodeReader()
    private val hints = mapOf(DecodeHintType.TRY_HARDER to true)
    private var luminance = ByteArray(0)

    override fun analyze(image: ImageProxy) {
        image.use { frame ->
            val source = frame.toLuminanceSource()
            val text = decode(source) ?: decode(source.invert())
            text?.let(onCode)
        }
    }

    private fun decode(source: LuminanceSource): String? = try {
        reader.decode(BinaryBitmap(HybridBinarizer(source)), hints).text
    } catch (_: ReaderException) {
        null
    } finally {
        reader.reset()
    }

    private fun ImageProxy.toLuminanceSource(): LuminanceSource {
        val plane = planes[0]
        val buffer = plane.buffer
        val size = plane.rowStride * height
        if (luminance.size != size) {
            luminance = ByteArray(size)
        }
        // The last row may end before its padding
        buffer.get(luminance, 0, minOf(buffer.remaining(), size))
        return PlanarYUVLuminanceSource(luminance, plane.rowStride, height, 0, 0, width, height, false)
    }
}
