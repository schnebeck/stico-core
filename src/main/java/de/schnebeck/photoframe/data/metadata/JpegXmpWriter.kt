// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.data.metadata

import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.IOException

/** Adds a caption to a JPEG file as an XMP packet, where the frame and other programs look for it. */
object JpegXmpWriter {
    private const val START_OF_IMAGE = 0xFFD8
    private const val APP1 = 0xFFE1
    private const val LENGTH_BYTES = 2
    private const val MAX_SEGMENT_BYTES = 0xFFFF
    private val header = "http://ns.adobe.com/xap/1.0/\u0000".toByteArray(Charsets.US_ASCII)

    fun write(source: File, caption: String, target: File) {
        val content = header + packet(caption).toByteArray(Charsets.UTF_8)
        if (content.size + LENGTH_BYTES > MAX_SEGMENT_BYTES) {
            throw IOException("The caption is too long")
        }
        DataInputStream(source.inputStream().buffered()).use { input ->
            DataOutputStream(target.outputStream().buffered()).use { output ->
                if (input.readUnsignedShort() != START_OF_IMAGE) {
                    throw IOException("Not a JPEG file")
                }
                output.writeShort(START_OF_IMAGE)
                copyExif(input, output) { segment(output, content) }
                input.copyTo(output)
            }
        }
    }

    /** EXIF data have to be the first segment, so the packet comes behind them. */
    private fun copyExif(input: DataInputStream, output: DataOutputStream, writePacket: () -> Unit) {
        val marker = input.readUnsignedShort()
        if (marker != APP1) {
            writePacket()
            output.writeShort(marker)
            return
        }
        val length = input.readUnsignedShort()
        val exif = ByteArray((length - LENGTH_BYTES).coerceAtLeast(0))
        input.readFully(exif)
        output.writeShort(marker)
        output.writeShort(length)
        output.write(exif)
        writePacket()
    }

    private fun segment(output: DataOutputStream, content: ByteArray) {
        output.writeShort(APP1)
        output.writeShort(content.size + LENGTH_BYTES)
        output.write(content)
    }

    private fun packet(caption: String): String = """
        <x:xmpmeta xmlns:x="adobe:ns:meta/">
          <rdf:RDF xmlns:rdf="http://www.w3.org/1999/02/22-rdf-syntax-ns#">
            <rdf:Description rdf:about="" xmlns:dc="http://purl.org/dc/elements/1.1/">
              <dc:description>
                <rdf:Alt><rdf:li xml:lang="x-default">${escape(caption)}</rdf:li></rdf:Alt>
              </dc:description>
            </rdf:Description>
          </rdf:RDF>
        </x:xmpmeta>
    """.trimIndent()

    private fun escape(text: String): String = text
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
}
