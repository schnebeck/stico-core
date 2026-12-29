// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.data.metadata

import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.FileOutputStream

/**
 * XMP packet of a video in the MP4 or QuickTime format. Such a file is a row of boxes, each with its
 * length and a type of four letters in front. The packet has a box of its own, marked by a fixed id.
 */
object Mp4Xmp {
    private const val TYPE_BYTES = 4
    private const val SHORT_HEADER_BYTES = 8L
    private const val LONG_HEADER_BYTES = 16L
    private const val LENGTH_FOLLOWS = 1L
    private const val REST_OF_FILE = 0L
    private const val INT_MASK = 0xFFFFFFFFL

    /** More boxes than any camera writes; a damaged file must not keep the reader busy. */
    private const val MAX_BOXES = 10_000

    private val id = intArrayOf(
        0xBE, 0x7A, 0xCF, 0xCB, 0x97, 0xA9, 0x42, 0xE8, 0x9C, 0x71, 0x99, 0x94, 0x91, 0xE3, 0xAF, 0xAC,
    ).map { it.toByte() }.toByteArray()

    /** Every file of these formats begins with a box of the type ftyp. */
    internal fun matches(signature: ByteArray): Boolean =
        String(signature, TYPE_BYTES, TYPE_BYTES, Charsets.US_ASCII) == "ftyp"

    internal fun read(input: DataInputStream, maxBytes: Int): String? {
        repeat(MAX_BOXES) {
            val shortLength = input.readInt().toLong() and INT_MASK
            val type = ByteArray(TYPE_BYTES).also(input::readFully)
            val isLong = shortLength == LENGTH_FOLLOWS
            val length = if (isLong) input.readLong() else shortLength
            val left = length - if (isLong) LONG_HEADER_BYTES else SHORT_HEADER_BYTES
            if (length == REST_OF_FILE || left < 0) {
                return null
            }
            if (String(type, Charsets.US_ASCII) == "uuid" && left in id.size.toLong()..maxBytes) {
                val content = ByteArray(left.toInt()).also(input::readFully)
                if (content.copyOf(id.size).contentEquals(id)) {
                    return String(content, id.size, content.size - id.size, Charsets.UTF_8)
                }
            } else {
                input.skipFully(left)
            }
        }
        return null
    }

    /** Adds the box behind the last one of [video]. */
    fun append(video: File, caption: String) {
        val packet = XmpPacket.of(caption).toByteArray(Charsets.UTF_8)
        DataOutputStream(FileOutputStream(video, true).buffered()).use { output ->
            output.writeInt(SHORT_HEADER_BYTES.toInt() + id.size + packet.size)
            output.write("uuid".toByteArray(Charsets.US_ASCII))
            output.write(id)
            output.write(packet)
        }
    }
}
