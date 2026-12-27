// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.data.metadata

import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.util.zip.CRC32
import java.util.zip.DeflaterOutputStream

/** Builds minimal image containers around an XMP packet. */
object ImageFixtures {
    private const val APP1 = 0xE1
    private const val XMP_HEADER = "http://ns.adobe.com/xap/1.0/\u0000"

    fun packet(inner: String, attributes: String = "") = """
        <?xpacket begin="" id="W5M0MpCehiHzreSzNTczkc9d"?>
        <x:xmpmeta xmlns:x="adobe:ns:meta/">
         <rdf:RDF xmlns:rdf="http://www.w3.org/1999/02/22-rdf-syntax-ns#">
          <rdf:Description rdf:about="" xmlns:dc="http://purl.org/dc/elements/1.1/" $attributes>
           $inner
          </rdf:Description>
         </rdf:RDF>
        </x:xmpmeta>
        <?xpacket end="w"?>
    """.trimIndent()

    fun alt(element: String, vararg texts: Pair<String, String>): String {
        val items = texts.joinToString("") { (language, text) -> "<rdf:li xml:lang=\"$language\">$text</rdf:li>" }
        return "<dc:$element><rdf:Alt>$items</rdf:Alt></dc:$element>"
    }

    /** JPEG with a JFIF and an EXIF segment before the XMP segment. */
    fun jpeg(xmp: String?): ByteArray = build { out ->
        out.writeShort(0xFFD8)
        segment(out, 0xE0, "JFIF\u0000".toByteArray() + ByteArray(9))
        segment(out, APP1, "Exif\u0000\u0000".toByteArray() + ByteArray(32) { 0xFF.toByte() })
        xmp?.let { segment(out, APP1, XMP_HEADER.toByteArray() + it.toByteArray()) }
        segment(out, 0xDA, ByteArray(10))
        out.write(ByteArray(64) { it.toByte() })
        out.writeShort(0xFFD9)
    }

    fun png(xmp: String?, isCompressed: Boolean = false, keyword: String = "XML:com.adobe.xmp"): ByteArray =
        build { out ->
            out.write(byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A))
            chunk(out, "IHDR", ByteArray(13))
            xmp?.let {
                val text = if (isCompressed) deflate(it.toByteArray()) else it.toByteArray()
                val flags = byteArrayOf(if (isCompressed) 1 else 0, 0)
                chunk(out, "iTXt", keyword.toByteArray() + 0 + flags + 0 + 0 + text)
            }
            chunk(out, "IDAT", ByteArray(20))
            chunk(out, "IEND", ByteArray(0))
        }

    fun webp(xmp: String): ByteArray = build { out ->
        out.writeBytes("RIFF")
        out.writeInt(0)
        out.writeBytes("WEBP")
        listOf("VP8X" to ByteArray(10), "EXIF" to ByteArray(7), "XMP " to xmp.toByteArray()).forEach { (name, data) ->
            out.writeBytes(name)
            out.writeInt(Integer.reverseBytes(data.size))
            out.write(data)
            if (data.size % 2 == 1) out.writeByte(0)
        }
    }

    private fun build(block: (DataOutputStream) -> Unit): ByteArray =
        ByteArrayOutputStream().also { block(DataOutputStream(it)) }.toByteArray()

    private fun segment(out: DataOutputStream, marker: Int, data: ByteArray) {
        out.writeByte(0xFF)
        out.writeByte(marker)
        out.writeShort(data.size + 2)
        out.write(data)
    }

    private fun chunk(out: DataOutputStream, type: String, data: ByteArray) {
        out.writeInt(data.size)
        out.writeBytes(type)
        out.write(data)
        val crc = CRC32()
        crc.update(type.toByteArray())
        crc.update(data)
        out.writeInt(crc.value.toInt())
    }

    private fun deflate(data: ByteArray): ByteArray {
        val bytes = ByteArrayOutputStream()
        DeflaterOutputStream(bytes).use { it.write(data) }
        return bytes.toByteArray()
    }
}
