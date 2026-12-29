// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.data.metadata

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.kxml2.io.KXmlParser
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.io.File
import java.time.LocalDateTime
import java.time.ZoneId

class VideoMetadataTest {
    @TempDir
    lateinit var directory: File

    private val captions = XmpCaptionParser { KXmlParser() }

    private fun box(type: String, content: ByteArray, isLong: Boolean = false): ByteArray {
        val bytes = ByteArrayOutputStream()
        DataOutputStream(bytes).use { output ->
            output.writeInt(if (isLong) 1 else content.size + 8)
            output.writeBytes(type)
            if (isLong) {
                output.writeLong(content.size + 16L)
            }
            output.write(content)
        }
        return bytes.toByteArray()
    }

    private fun video(vararg boxes: ByteArray): File = File(directory, "video.mp4").apply {
        writeBytes(box("ftyp", "isom0000".toByteArray()) + boxes.fold(ByteArray(0), ByteArray::plus))
    }

    private fun captionOf(file: File): String? = XmpExtractor.extract(file)?.let(captions::parse)

    @Test
    fun `a caption survives the way through the file`() {
        val file = video(box("moov", ByteArray(40)), box("mdat", ByteArray(3_000), isLong = true))
        assertNull(captionOf(file))
        val before = file.readBytes()
        Mp4Xmp.append(file, "Erste Schritte <3 & mehr")
        assertEquals("Erste Schritte <3 & mehr", captionOf(file))
        assertTrue(file.readBytes().copyOf(before.size).contentEquals(before))
    }

    @Test
    fun `boxes of other programs are passed over`() {
        val file = video(box("uuid", ByteArray(64) { 7 }), box("mdat", ByteArray(100)))
        Mp4Xmp.append(file, "Am See")
        assertEquals("Am See", captionOf(file))
    }

    @Test
    fun `a damaged file has no caption`() {
        assertNull(captionOf(video(byteArrayOf(0, 0, 0, 3), "mdat".toByteArray())))
        assertNull(captionOf(video(byteArrayOf(0, 0, 0, 0), "mdat".toByteArray(), ByteArray(50))))
        assertNull(captionOf(video(byteArrayOf(0, 1))))
        assertNull(captionOf(video(byteArrayOf(0x7F, -1, -1, -1), "mdat".toByteArray(), ByteArray(50))))
    }

    @Test
    fun `the date is that of the place of the frame`() {
        val berlin = ZoneId.of("Europe/Berlin")
        assertEquals(LocalDateTime.of(2024, 8, 2, 12, 15), VideoDate.local("20240802T101500.000Z", berlin))
        assertEquals(LocalDateTime.of(2024, 1, 2, 11, 15, 9), VideoDate.local("20240102T101509Z", berlin))
        assertNull(VideoDate.local("19040101T000000.000Z", berlin))
        assertNull(VideoDate.local("2024", berlin))
        assertNull(VideoDate.local(null, berlin))
    }
}
