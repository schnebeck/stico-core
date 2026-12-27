// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.data.metadata

import java.io.DataInputStream

/** Walks through the segments of a JPEG file up to the image data. */
internal object JpegXmpReader {
    private const val MARKER_PREFIX = 0xFF
    private const val START_OF_IMAGE = 0xD8
    private const val END_OF_IMAGE = 0xD9
    private const val START_OF_SCAN = 0xDA
    private const val APP1 = 0xE1
    private const val LENGTH_FIELD_BYTES = 2
    private val header = "http://ns.adobe.com/xap/1.0/\u0000".toByteArray(Charsets.US_ASCII)

    fun matches(signature: ByteArray): Boolean =
        signature[0] == MARKER_PREFIX.toByte() && signature[1] == START_OF_IMAGE.toByte()

    fun read(input: DataInputStream): String? {
        input.skipFully(LENGTH_FIELD_BYTES.toLong())
        while (true) {
            val marker = nextMarker(input)
            if (marker == START_OF_SCAN || marker == END_OF_IMAGE) {
                return null
            }
            val length = input.readUnsignedShort() - LENGTH_FIELD_BYTES
            if (length < 0) {
                return null
            }
            if (marker != APP1) {
                input.skipFully(length.toLong())
                continue
            }
            val segment = ByteArray(length)
            input.readFully(segment)
            if (segment.startsWith(header)) {
                return String(segment, header.size, length - header.size, Charsets.UTF_8)
            }
        }
    }

    /** Reads the next marker; any number of fill bytes may precede its code. */
    private fun nextMarker(input: DataInputStream): Int {
        while (input.readUnsignedByte() != MARKER_PREFIX) {
            // Bytes between segments carry no information
        }
        var code = input.readUnsignedByte()
        while (code == MARKER_PREFIX) {
            code = input.readUnsignedByte()
        }
        return code
    }

    private fun ByteArray.startsWith(prefix: ByteArray): Boolean =
        size >= prefix.size && prefix.indices.all { this[it] == prefix[it] }
}
