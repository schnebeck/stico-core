// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.data.webdav

import de.schnebeck.photoframe.data.net.HttpStatusException
import de.schnebeck.photoframe.domain.model.FrameCredentials
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.Credentials
import okhttp3.OkHttpClient
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.kxml2.io.KXmlParser

class WebDavClientTest {
    private val server = MockWebServer()
    private val client = WebDavClient(OkHttpClient(), PropfindParser { KXmlParser() })
    private lateinit var credentials: FrameCredentials

    @BeforeEach
    fun start() {
        server.start()
        credentials = FrameCredentials(server.url("/cloud").toString(), "frame", "secret")
    }

    @AfterEach
    fun stop() = server.close()

    private fun response(name: String, type: String, properties: String = "") = """
        <d:response><d:href>/cloud/remote.php/dav/files/frame/$name</d:href><d:propstat><d:prop>
        <d:getetag>"e-$name"</d:getetag><d:getcontenttype>$type</d:getcontenttype>$properties
        </d:prop><d:status>HTTP/1.1 200 OK</d:status></d:propstat></d:response>"""

    private fun enqueue(content: String) {
        val body = """<d:multistatus xmlns:d="DAV:">$content</d:multistatus>"""
        server.enqueue(MockResponse(code = 207, body = body))
    }

    @Test
    fun `asks for the folder etag with depth 0`() = runBlocking {
        enqueue(response("My%20Folder", "", "<d:resourcetype><d:collection/></d:resourcetype>"))
        assertEquals("e-My%20Folder", client.folderEtag(credentials, "/My Folder"))
        val request = server.takeRequest()
        assertEquals("PROPFIND", request.method)
        assertEquals("0", request.headers["Depth"])
        assertEquals("/cloud/remote.php/dav/files/frame/My%20Folder", request.url.encodedPath)
        assertEquals(Credentials.basic("frame", "secret"), request.headers["Authorization"])
        val body = request.body!!.utf8()
        assertTrue("<oc:etag/>" in body && "<d:getetag/>" in body)
    }

    @Test
    fun `lists photos and videos`() = runBlocking {
        enqueue(
            response("A", "", "<d:resourcetype><d:collection/></d:resourcetype>") +
                response("A/1%2B1.jpg", "image/jpeg") +
                response("A/2.png", "image/png") +
                response("A/3.webp", "image/webp") +
                response("A/4.gif", "image/gif") +
                response("A/5.mov", "video/quicktime", "<d:getcontentlength>5000000000</d:getcontentlength>") +
                response("A/6.avi", "video/x-msvideo") +
                response("A/quotes.txt", "text/plain"),
        )
        val pictures = client.pictures(credentials, "/A")
        assertEquals(listOf("/A/1+1.jpg", "/A/2.png", "/A/3.webp", "/A/5.mov"), pictures.map { it.path })
        val video = pictures.single { it.isVideo }
        assertEquals("/A/5.mov" to 5_000_000_000, video.path to video.size)
        assertEquals("1", server.takeRequest().headers["Depth"])
    }

    @Test
    fun `searches a folder and everything below it`() = runBlocking {
        enqueue(
            response("A/2024/1.jpg", "image/jpeg") +
                response("A/.trash/2.jpg", "image/jpeg") +
                response("A/2024/3.gif", "image/gif") +
                response("A/4.mp4", "video/mp4"),
        )
        val pictures = client.picturesBelow(credentials, "/A & B", limit = 700) { "/." !in it }
        assertEquals(listOf("/A/2024/1.jpg", "/A/4.mp4"), pictures.map { it.path })
        val request = server.takeRequest()
        assertEquals("SEARCH", request.method)
        assertEquals("/cloud/remote.php/dav/", request.url.encodedPath)
        val body = request.body!!.utf8()
        assertTrue("<d:href>/files/frame/A &amp; B</d:href>" in body)
        assertTrue("<d:nresults>500</d:nresults><s:firstresult>0</s:firstresult>" in body)
    }

    @Test
    fun `a search goes on page by page until it has enough`() = runBlocking {
        fun page(number: Int) = List(WebDavClient.SEARCH_PAGE) { response("$number-$it.jpg", "image/jpeg") }
        repeat(3) { enqueue(page(it).joinToString("")) }
        val pictures = client.picturesBelow(credentials, "/", limit = 700)
        assertEquals(700, pictures.size)
        assertEquals("/1-199.jpg", pictures.last().path)
        assertEquals(2, server.requestCount)
        server.takeRequest()
        val body = server.takeRequest().body!!.utf8()
        assertTrue("<s:firstresult>500</s:firstresult>" in body)
        assertTrue("<d:href>/files/frame</d:href>" in body)
    }

    @Test
    fun `lists the folders at the top of the account`() = runBlocking {
        val folder = "<d:resourcetype><d:collection/></d:resourcetype>"
        enqueue(
            response("", "", folder) +
                response("Family/", "", folder) +
                response("Summer%20%26%20Sea/", "", folder) +
                response(".hidden/", "", folder) +
                response("notes.txt", "text/plain"),
        )
        assertEquals(listOf("/Family", "/Summer & Sea"), client.folders(credentials))
        val request = server.takeRequest()
        assertEquals("1", request.headers["Depth"])
        assertEquals("/cloud/remote.php/dav/files/frame/", request.url.encodedPath.trimEnd('/') + "/")
    }

    @Test
    fun `reports the status of a refused request`() {
        server.enqueue(MockResponse(code = 401))
        val error = assertThrows(HttpStatusException::class.java) {
            runBlocking { client.folderEtag(credentials, "/A") }
        }
        assertEquals(401, error.code)
    }

    @Test
    fun `paths outside the files endpoint are ignored`() {
        val locator = DavLocator(credentials)
        assertNull(locator.pathOf("/other/place.jpg"))
        assertEquals("/A/b c.jpg", locator.pathOf(locator.urlFor("/A/b c.jpg").toString()))
    }

    @Test
    fun `finds the birthday calendars of the account`() = runBlocking {
        val home = "/cloud/remote.php/dav/calendars/frame/"
        val names = listOf("", "personal/", "contact_birthdays/", "contact_birthdays_shared_by_anna/", "inbox/")
        enqueue(
            names.joinToString("") { name ->
                """<d:response><d:href>$home$name</d:href><d:propstat><d:prop><d:resourcetype><d:collection/>
                </d:resourcetype></d:prop><d:status>HTTP/1.1 200 OK</d:status></d:propstat></d:response>"""
            },
        )
        val expected = listOf("contact_birthdays/", "contact_birthdays_shared_by_anna/")
            .map { server.url("$home$it?export").toString() }
        assertEquals(expected, client.birthdayCalendars(credentials))
        val request = server.takeRequest()
        assertEquals(home, request.url.encodedPath)
        assertEquals("1", request.headers["Depth"])
    }
}
