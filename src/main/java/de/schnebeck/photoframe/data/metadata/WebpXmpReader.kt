// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.data.metadata

import java.io.DataInputStream

/** Looks for the XMP chunk in the RIFF container of a WebP file. */
internal object WebpXmpReader {
    private const val HEADER_BYTES = 12L
    private const val FOURCC_BYTES = 4
    private const val FORMAT_OFFSET = 8
    private const val UNSIGNED_INT_MASK = 0xFFFFFFFFL

    fun matches(signature: ByteArray): Boolean =
        String(signature, 0, FOURCC_BYTES, Charsets.US_ASCII) == "RIFF" &&
            String(signature, FORMAT_OFFSET, FOURCC_BYTES, Charsets.US_ASCII) == "WEBP"

    fun read(input: DataInputStream, maxBytes: Int): String? {
        input.skipFully(HEADER_BYTES)
        while (true) {
            val name = ByteArray(FOURCC_BYTES)
            input.readFully(name)
            // Sizes are little-endian, and chunks are padded to an even length
            val size = Integer.reverseBytes(input.readInt()).toLong() and UNSIGNED_INT_MASK
            if (String(name, Charsets.US_ASCII) == "XMP ") {
                if (size > maxBytes) {
                    return null
                }
                val packet = ByteArray(size.toInt())
                input.readFully(packet)
                return packet.toString(Charsets.UTF_8)
            }
            input.skipFully(size + size % 2)
        }
    }
}
