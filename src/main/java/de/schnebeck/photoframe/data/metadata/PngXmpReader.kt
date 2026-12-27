// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.data.metadata

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.util.zip.InflaterInputStream
import java.util.zip.ZipException

/** Looks for the iTXt chunk that holds the XMP packet of a PNG file. */
internal object PngXmpReader {
    private const val KEYWORD = "XML:com.adobe.xmp"
    private const val TYPE_BYTES = 4
    private const val CRC_BYTES = 4L
    private const val COMPRESSION_FIELD_BYTES = 2
    private const val INFLATE_BUFFER_BYTES = 8_192

    fun read(input: DataInputStream, signatureBytes: Int, maxBytes: Int): String? {
        input.skipFully(signatureBytes.toLong())
        while (true) {
            val length = input.readInt()
            val type = ByteArray(TYPE_BYTES)
            input.readFully(type)
            val name = String(type, Charsets.US_ASCII)
            if (length < 0 || name == "IEND") {
                return null
            }
            if (name == "iTXt" && length <= maxBytes) {
                val chunk = ByteArray(length)
                input.readFully(chunk)
                packetOf(chunk, maxBytes)?.let { return it }
                input.skipFully(CRC_BYTES)
            } else {
                input.skipFully(length + CRC_BYTES)
            }
        }
    }

    /** Fields: keyword, 0, compression flag, compression method, language, 0, translation, 0, text. */
    private fun packetOf(chunk: ByteArray, maxBytes: Int): String? {
        val keywordEnd = chunk.indexOfZero(0) ?: return null
        val languageStart = keywordEnd + 1 + COMPRESSION_FIELD_BYTES
        if (String(chunk, 0, keywordEnd, Charsets.ISO_8859_1) != KEYWORD || languageStart > chunk.size) {
            return null
        }
        val isCompressed = chunk[keywordEnd + 1].toInt() != 0
        val languageEnd = chunk.indexOfZero(languageStart) ?: return null
        val textStart = (chunk.indexOfZero(languageEnd + 1) ?: return null) + 1
        val text = chunk.copyOfRange(textStart, chunk.size)
        val packet = if (isCompressed) inflate(text, maxBytes) else text
        return packet?.toString(Charsets.UTF_8)
    }

    /** Unpacks at most [maxBytes], so that a small chunk cannot fill the memory. */
    private fun inflate(data: ByteArray, maxBytes: Int): ByteArray? {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(INFLATE_BUFFER_BYTES)
        try {
            InflaterInputStream(ByteArrayInputStream(data)).use { input ->
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) {
                        return output.toByteArray()
                    }
                    if (output.size() + count > maxBytes) {
                        return null
                    }
                    output.write(buffer, 0, count)
                }
            }
        } catch (_: ZipException) {
            return null
        }
    }

    private fun ByteArray.indexOfZero(from: Int): Int? =
        (from until size).firstOrNull { this[it].toInt() == 0 }
}
