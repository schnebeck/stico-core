// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.data.metadata

import java.io.File
import java.io.IOException
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.kxml2.io.KXmlParser

class JpegXmpWriterTest {
    @TempDir
    lateinit var directory: File
    private val source by lazy { File(directory, "a.jpg") }
    private val target by lazy { File(directory, "b.jpg") }

    private fun captionOf(file: File) = XmpExtractor.extract(file)?.let(XmpCaptionParser { KXmlParser() }::parse)

    @Test
    fun `the frame finds the caption`() {
        val caption = "Tom & Ida <3 \u2600"
        source.writeBytes(ImageFixtures.jpeg(null))
        JpegXmpWriter.write(source, caption, target)
        assertEquals(caption, captionOf(target))
    }

    @Test
    fun `the picture itself stays as it is`() {
        val exif = byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xE1.toByte(), 0, 4, 1, 2)
        val rest = byteArrayOf(0xFF.toByte(), 0xD9.toByte())
        source.writeBytes(exif + rest)
        JpegXmpWriter.write(source, "x", target)
        val written = target.readBytes()
        assertArrayEquals(exif, written.copyOf(exif.size))
        assertArrayEquals(rest, written.copyOfRange(written.size - rest.size, written.size))
    }

    @Test
    fun `other files and endless captions are refused`() {
        source.writeText("no picture")
        assertThrows(IOException::class.java) { JpegXmpWriter.write(source, "x", target) }
        source.writeBytes(ImageFixtures.jpeg(null))
        assertThrows(IOException::class.java) { JpegXmpWriter.write(source, "x".repeat(70_000), target) }
    }
}
