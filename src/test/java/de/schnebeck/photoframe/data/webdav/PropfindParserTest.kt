// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.data.webdav

import de.schnebeck.photoframe.data.net.MalformedResponseException
import java.time.Instant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.kxml2.io.KXmlParser

class PropfindParserTest {
    private val parser = PropfindParser { KXmlParser() }

    private fun multistatus(content: String) =
        """<?xml version="1.0"?>
        <d:multistatus xmlns:d="DAV:" xmlns:oc="http://owncloud.org/ns" xmlns:nc="http://nextcloud.org/ns">
        $content
        </d:multistatus>"""

    private val folder = """
        <d:response>
          <d:href>/remote.php/dav/files/frame/Family/</d:href>
          <d:propstat>
            <d:prop>
              <d:getetag>&quot;65f1c0ffee123&quot;</d:getetag>
              <d:getlastmodified>Sat, 14 Mar 2026 09:26:53 GMT</d:getlastmodified>
              <d:resourcetype><d:collection/></d:resourcetype>
            </d:prop>
            <d:status>HTTP/1.1 200 OK</d:status>
          </d:propstat>
          <d:propstat>
            <d:prop><oc:etag/><d:getcontenttype/></d:prop>
            <d:status>HTTP/1.1 404 Not Found</d:status>
          </d:propstat>
        </d:response>"""

    private val image = """
        <d:response>
          <d:href>/remote.php/dav/files/frame/Family/Summer%20%26%20Sea+1.jpg</d:href>
          <d:propstat>
            <d:prop>
              <d:getetag>"0a1b2c"</d:getetag>
              <d:getcontenttype>image/jpeg</d:getcontenttype>
              <d:getlastmodified>Fri, 01 Aug 2025 10:00:00 GMT</d:getlastmodified>
              <d:resourcetype/>
            </d:prop>
            <d:status>HTTP/1.1 200 OK</d:status>
          </d:propstat>
        </d:response>"""

    @Test
    fun `reads the etag of a folder and ignores properties that were not found`() {
        val entry = parser.parse(multistatus(folder)).single()
        assertTrue(entry.isCollection)
        assertEquals("65f1c0ffee123", entry.etag)
        assertNull(entry.contentType)
    }

    @Test
    fun `reads the file list`() {
        val entries = parser.parse(multistatus(folder + image))
        assertEquals(2, entries.size)
        val file = entries[1]
        assertFalse(file.isCollection)
        assertEquals("0a1b2c", file.etag)
        assertEquals("image/jpeg", file.contentType)
        assertEquals(Instant.parse("2025-08-01T10:00:00Z"), file.lastModified)
        assertEquals("/remote.php/dav/files/frame/Family/Summer%20%26%20Sea+1.jpg", file.href)
    }

    @Test
    fun `an etag of the ownCloud namespace is preferred`() {
        val xml = multistatus(folder.replace("<d:getetag>", "<oc:etag>own</oc:etag><d:getetag>"))
        assertEquals("own", parser.parse(xml).single().etag)
    }

    @Test
    fun `the weak marker does not belong to the etag`() {
        val xml = multistatus(image.replace("\"0a1b2c\"", "W/\"0a1b2c\""))
        assertEquals("0a1b2c", parser.parse(xml).single().etag)
    }

    @Test
    fun `other prefixes for the same namespaces are understood`() {
        val xml = multistatus(folder + image).replace("d:", "D:").replace("xmlns:d=", "xmlns:D=")
        assertEquals(2, parser.parse(xml).size)
    }

    @Test
    fun `unknown elements are skipped`() {
        val nested = "<nc:extra><d:href>/wrong</d:href></nc:extra><d:resourcetype/>"
        val entry = parser.parse(multistatus(image.replace("<d:resourcetype/>", nested))).single()
        assertTrue(entry.href.endsWith("Sea+1.jpg"))
    }

    @Test
    fun `an unreadable date leaves the entry usable`() {
        val entry = parser.parse(multistatus(image.replace("Fri, 01 Aug 2025 10:00:00 GMT", "yesterday"))).single()
        assertNull(entry.lastModified)
        assertEquals("0a1b2c", entry.etag)
    }

    @Test
    fun `an empty listing has no entries`() {
        assertTrue(parser.parse(multistatus("")).isEmpty())
    }

    @Test
    fun `documents of another kind are refused`() {
        assertThrows(MalformedResponseException::class.java) { parser.parse("<html><body>Login</body></html>") }
        assertThrows(MalformedResponseException::class.java) { parser.parse(multistatus(image).dropLast(40)) }
        assertThrows(MalformedResponseException::class.java) { parser.parse("") }
    }
}
