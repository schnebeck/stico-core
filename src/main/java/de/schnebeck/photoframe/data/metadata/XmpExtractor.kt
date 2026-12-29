// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.data.metadata

import java.io.DataInputStream
import java.io.EOFException
import java.io.File
import java.io.IOException
import java.io.InputStream

/** Finds the XMP packet of an image or a video without decoding it. */
object XmpExtractor {
    private const val MAX_PACKET_BYTES = 1024 * 1024
    private const val SIGNATURE_BYTES = 12
    private val pngSignature = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)

    /** XMP packet of [file], or null if there is none or the file is damaged. */
    fun extract(file: File): String? = try {
        file.inputStream().buffered().use(::extract)
    } catch (_: IOException) {
        null
    }

    fun extract(stream: InputStream): String? {
        val input = DataInputStream(stream)
        input.mark(SIGNATURE_BYTES)
        val signature = ByteArray(SIGNATURE_BYTES)
        return try {
            input.readFully(signature)
            input.reset()
            when {
                JpegXmpReader.matches(signature) -> JpegXmpReader.read(input)
                signature.copyOf(pngSignature.size).contentEquals(pngSignature) ->
                    PngXmpReader.read(input, pngSignature.size, MAX_PACKET_BYTES)
                WebpXmpReader.matches(signature) -> WebpXmpReader.read(input, MAX_PACKET_BYTES)
                Mp4Xmp.matches(signature) -> Mp4Xmp.read(input, MAX_PACKET_BYTES)
                else -> null
            }
        } catch (_: EOFException) {
            null
        }
    }
}

/** Skips exactly [count] bytes or fails at the end of the stream. */
internal fun DataInputStream.skipFully(count: Long) {
    var left = count
    while (left > 0) {
        val skipped = skip(left)
        if (skipped > 0) {
            left -= skipped
        } else {
            readByte()
            left--
        }
    }
}
