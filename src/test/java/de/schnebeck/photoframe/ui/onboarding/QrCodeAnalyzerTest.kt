// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.ui.onboarding

import androidx.camera.core.ImageProxy
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import java.nio.ByteBuffer
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class QrCodeAnalyzerTest {
    private val payload = """{"url":"https://cloud.example.com","user":"frame"}""".padEnd(420, ' ')
    private val results = mutableListOf<String>()
    private val analyzer = QrCodeAnalyzer { results += it }

    /** Camera frame with row padding, as real devices deliver it; the last row has none. */
    private fun frame(isInverted: Boolean = false, hasCode: Boolean = true): ImageProxy {
        val code = QRCodeWriter().encode(payload, BarcodeFormat.QR_CODE, CODE_EDGE, CODE_EDGE)
        val bytes = ByteArray(STRIDE * (HEIGHT - 1) + WIDTH) { 120 }
        for (y in 0 until CODE_EDGE) {
            for (x in 0 until CODE_EDGE) {
                val isDark = hasCode && code[x, y] != isInverted
                bytes[(y + TOP) * STRIDE + x + LEFT] = if (isDark) 30 else 220.toByte()
            }
        }
        val plane = mockk<ImageProxy.PlaneProxy> {
            every { rowStride } returns STRIDE
            every { buffer } returns ByteBuffer.wrap(bytes)
        }
        return mockk(relaxed = true) {
            every { width } returns WIDTH
            every { height } returns HEIGHT
            every { planes } returns arrayOf(plane)
        }
    }

    @Test
    fun `finds a code in the camera frame and releases the frame`() {
        val image = frame()
        analyzer.analyze(image)
        assertEquals(listOf(payload), results)
        verify { image.close() }
    }

    @Test
    fun `finds an inverted code`() {
        analyzer.analyze(frame(isInverted = true))
        assertEquals(listOf(payload), results)
    }

    @Test
    fun `a frame without a code reports nothing`() {
        analyzer.analyze(frame(hasCode = false))
        assertEquals(emptyList<String>(), results)
    }

    private companion object {
        const val WIDTH = 1_280
        const val HEIGHT = 960
        const val STRIDE = 1_344
        const val CODE_EDGE = 500
        const val LEFT = 300
        const val TOP = 200
    }
}
