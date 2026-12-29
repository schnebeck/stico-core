// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.link

import de.schnebeck.photoframe.data.net.HttpStatusException
import de.schnebeck.photoframe.data.net.MalformedResponseException
import de.schnebeck.photoframe.data.webdav.PropfindParser
import java.time.Instant
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.kxml2.io.KXmlParser
import org.xmlpull.v1.XmlPullParser

class DavFolderTest {
    private val server = MockWebServer()
    private lateinit var folder: DavFolder

    @BeforeEach
    fun start() {
        server.start()
        val parser = PropfindParser {
            KXmlParser().apply { setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true) }
        }
        folder = DavFolder(OkHttpClient(), parser, server.url("/public.php/dav/files/token"), "token", "secret")
    }

    @AfterEach
    fun stop() = server.close()

    private fun answer(code: Int, body: String = "", vararg headers: Pair<String, String>) {
        val builder = MockResponse.Builder().code(code).body(body)
        headers.forEach { (name, value) -> builder.addHeader(name, value) }
        server.enqueue(builder.build())
    }

    private fun entry(path: String, isFolder: Boolean) = """
        <d:response><d:href>/public.php/dav/files/token/$path</d:href><d:propstat><d:prop>
        <d:getetag>"e-$path"</d:getetag><d:getlastmodified>Sun, 27 Dec 2026 12:00:00 GMT</d:getlastmodified>
        <d:resourcetype>${if (isFolder) "<d:collection/>" else ""}</d:resourcetype>
        </d:prop><d:status>HTTP/1.1 200 OK</d:status></d:propstat></d:response>
    """.trimIndent()

    @Test
    fun `a listing has the children and the time of the server`() = runTest {
        val body = entry("commands/", true) + entry("commands/a%20b.json", false) + entry("commands/deep/", true)
        val time = "Date" to "Sun, 27 Dec 2026 12:01:00 GMT"
        answer(207, """<d:multistatus xmlns:d="DAV:">$body</d:multistatus>""", time)
        val listing = folder.list("commands")
        assertEquals(listOf("a b.json" to false, "deep" to true), listing.items.map { it.name to it.isFolder })
        assertEquals(Instant.parse("2026-12-27T12:01:00Z"), listing.serverTime)
        assertEquals(Instant.parse("2026-12-27T12:00:00Z"), listing.items.first().modified)
        val request = server.takeRequest()
        assertEquals("1", request.headers["Depth"])
        assertTrue(request.headers["Authorization"].orEmpty().startsWith("Basic "))
    }

    @Test
    fun `items of the trash bin tell where they come from`() = runTest {
        val body = """
            <d:response><d:href>/public.php/dav/files/token/trash/a%20b.jpg.d1700000000</d:href><d:propstat><d:prop>
            <nc:trashbin-original-location>Photos/a b.jpg</nc:trashbin-original-location><d:resourcetype/>
            </d:prop><d:status>HTTP/1.1 200 OK</d:status></d:propstat></d:response>
        """.trimIndent()
        answer(207, """<d:multistatus xmlns:d="DAV:" xmlns:nc="http://nextcloud.org/ns">$body</d:multistatus>""")
        val item = folder.listTrash("trash").items.single()
        assertEquals("a b.jpg.d1700000000" to "Photos/a b.jpg", item.name to item.origin)
        assertTrue(server.takeRequest().body?.utf8().orEmpty().contains("trashbin-original-location"))
    }

    @Test
    fun `existing folders and missing files are no errors`() = runTest {
        answer(405)
        folder.createFolder("photos")
        answer(404)
        folder.delete("photos/x.jpg")
        answer(403)
        assertThrows(HttpStatusException::class.java) { runBlocking { folder.delete("photos/y.jpg") } }
    }

    @Test
    fun `a file that is locked for a moment is asked for again`() = runTest {
        answer(423)
        answer(423)
        answer(200, "text")
        assertEquals("text", folder.readText("replies/x.json", 100))
        answer(423)
        answer(201)
        folder.writeText("commands/x.json", "text")
        val requests = List(5) { server.takeRequest() }
        assertEquals(listOf("GET", "GET", "GET", "PUT", "PUT"), requests.map { it.method })
        assertEquals("text", requests.last().body?.utf8())
    }

    @Test
    fun `a file that stays locked is an error in the end`() {
        repeat(6) { answer(423) }
        val problem = assertThrows(HttpStatusException::class.java) {
            runTest { folder.readText("replies/x.json", 100) }
        }
        assertEquals(423, problem.code)
        assertEquals(6, server.requestCount)
    }

    @Test
    fun `other answers count at once`() {
        answer(403)
        assertThrows(HttpStatusException::class.java) { runTest { folder.readText("replies/x.json", 100) } }
        assertEquals(1, server.requestCount)
    }

    @Test
    fun `only discarded files pass the trash bin`() = runTest {
        answer(204)
        folder.delete("photos/x.jpg")
        assertNull(server.takeRequest().headers["X-NC-Skip-Trashbin"])
        answer(204)
        folder.discard("commands/x.json")
        assertEquals("true", server.takeRequest().headers["X-NC-Skip-Trashbin"])
    }

    @Test
    fun `no path leads out of the folder`() = runTest {
        assertThrows(MalformedResponseException::class.java) {
            runBlocking { folder.readText("../other/state.json", 10) }
        }
        assertEquals(0, server.requestCount)
    }

    @Test
    fun `moving names the target inside the folder`() = runTest {
        answer(201)
        folder.move("photos", "kept/Anna B")
        assertTrue(server.takeRequest().headers["Destination"].orEmpty().endsWith("/files/token/kept/Anna%20B"))
    }
}
