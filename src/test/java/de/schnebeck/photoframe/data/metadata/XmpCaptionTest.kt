// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.data.metadata

import de.schnebeck.photoframe.data.metadata.ImageFixtures.alt
import de.schnebeck.photoframe.data.metadata.ImageFixtures.packet
import java.time.LocalDateTime
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.kxml2.io.KXmlParser

class XmpCaptionTest {
    private val parser = XmpCaptionParser { KXmlParser() }

    private fun captionOf(image: ByteArray): String? =
        XmpExtractor.extract(image.inputStream())?.let(parser::parse)

    @Test
    fun `reads the description of a JPEG file`() {
        val xmp = packet(alt("title", "x-default" to "Title") + alt("description", "x-default" to "Lake in the Harz"))
        assertEquals("Lake in the Harz", captionOf(ImageFixtures.jpeg(xmp)))
    }

    @Test
    fun `reads the description of a PNG file`() {
        val xmp = packet(alt("description", "x-default" to "First day at school"))
        assertEquals("First day at school", captionOf(ImageFixtures.png(xmp)))
        assertEquals("First day at school", captionOf(ImageFixtures.png(xmp, isCompressed = true)))
    }

    @Test
    fun `reads the description of a WebP file`() {
        val xmp = packet(alt("description", "x-default" to "Snow"))
        assertEquals("Snow", captionOf(ImageFixtures.webp(xmp)))
    }

    @Test
    fun `falls back to the title`() {
        val xmp = packet(alt("description", "x-default" to "  ") + alt("title", "x-default" to "Grandma, 80"))
        assertEquals("Grandma, 80", captionOf(ImageFixtures.jpeg(xmp)))
    }

    @Test
    fun `reads non-ASCII text and entities`() {
        val xmp = packet(alt("description", "x-default" to "M\u00FCller &amp; S\u00F6hne \uD83C\uDF82"))
        assertEquals("M\u00FCller & S\u00F6hne \uD83C\uDF82", captionOf(ImageFixtures.jpeg(xmp)))
    }

    @Test
    fun `prefers the default language, then the first one`() {
        val both = packet(alt("description", "de-DE" to "Strand", "x-default" to "Beach"))
        assertEquals("Beach", captionOf(ImageFixtures.jpeg(both)))
        val other = packet(alt("description", "de-DE" to "Strand", "fr" to "Plage"))
        assertEquals("Strand", captionOf(ImageFixtures.jpeg(other)))
    }

    @Test
    fun `reads the attribute form`() {
        assertEquals("Short", captionOf(ImageFixtures.jpeg(packet("", "dc:description=\"Short\""))))
    }

    @Test
    fun `line breaks and invisible characters are cleaned up`() {
        val xmp = packet(alt("description", "x-default" to "One\n  two\u202E three\u200B"))
        assertEquals("One two three", captionOf(ImageFixtures.jpeg(xmp)))
    }

    @Test
    fun `long captions are cut`() {
        val caption = captionOf(ImageFixtures.jpeg(packet(alt("description", "x-default" to "word ".repeat(200)))))!!
        assertTrue(caption.length <= 301 && caption.endsWith("\u2026"))
    }

    @Test
    fun `images without a packet have no caption`() {
        assertNull(captionOf(ImageFixtures.jpeg(null)))
        assertNull(captionOf(ImageFixtures.png(null)))
        assertNull(captionOf(ImageFixtures.png(packet(""), keyword = "Comment")))
        assertNull(captionOf(ImageFixtures.jpeg(packet(alt("creator", "x-default" to "Someone")))))
    }

    @Test
    fun `damaged files do not raise an error`() {
        val image = ImageFixtures.jpeg(packet(alt("description", "x-default" to "Text")))
        for (length in 0..image.size step 7) {
            captionOf(image.copyOf(length))
        }
        assertNull(captionOf(ByteArray(0)))
        assertNull(captionOf(ByteArray(500) { 0xFF.toByte() }))
        assertNull(parser.parse("not xml"))
    }

    @Test
    fun `reads EXIF dates and refuses unset clocks`() {
        assertEquals(LocalDateTime.of(2025, 8, 14, 17, 5, 9), ExifDate.parse("2025:08:14 17:05:09"))
        assertNull(ExifDate.parse("0000:00:00 00:00:00"))
        assertNull(ExifDate.parse("    :  :     :  :  "))
        assertNull(ExifDate.parse(null))
    }
}
