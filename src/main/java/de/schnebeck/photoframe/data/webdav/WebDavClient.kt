// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.data.webdav

import de.schnebeck.photoframe.data.net.MalformedResponseException
import de.schnebeck.photoframe.data.net.copyToBounded
import de.schnebeck.photoframe.data.net.readTextBounded
import de.schnebeck.photoframe.data.net.requireSuccess
import de.schnebeck.photoframe.domain.model.FrameCredentials
import java.io.File
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runInterruptible
import okhttp3.Credentials
import okhttp3.HttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

/** Read-only access to the files and calendars of one Nextcloud account. */
class WebDavClient(
    private val http: OkHttpClient,
    private val parser: PropfindParser,
) {
    /** Version identifier of a folder; it changes with every change below the folder. */
    suspend fun folderEtag(credentials: FrameCredentials, folder: String): String {
        val entries = propfind(credentials, DavLocator(credentials).urlFor(folder), DEPTH_SELF)
        return entries.firstOrNull { it.isCollection }?.etag
            ?: throw MalformedResponseException("No etag for the folder")
    }

    /** Paths of the folders at the top of the account; hidden ones begin with a dot and are left out. */
    suspend fun folders(credentials: FrameCredentials): List<String> {
        val locator = DavLocator(credentials)
        return propfind(credentials, locator.urlFor(""), DEPTH_CHILDREN)
            .filter { it.isCollection }
            .mapNotNull { locator.pathOf(it.href) }
            .filter { it.length > 1 && !it.startsWith("/.") }
    }

    /** Photos and videos directly inside [folder]. */
    suspend fun pictures(credentials: FrameCredentials, folder: String): List<RemotePicture> {
        val locator = DavLocator(credentials)
        return propfind(credentials, locator.urlFor(folder), DEPTH_CHILDREN).mapNotNull { entry ->
            val path = locator.pathOf(entry.href)
            val etag = entry.etag
            val isVideo = entry.contentType in videoTypes
            val isPicture = isVideo || entry.contentType in imageTypes
            if (entry.isCollection || path == null || etag == null || !isPicture) {
                null
            } else {
                RemotePicture(path, etag, entry.lastModified, isVideo, entry.size)
            }
        }
    }

    /** Export addresses of the birthday calendars in the account, including shared ones. */
    suspend fun birthdayCalendars(credentials: FrameCredentials): List<String> {
        val home = DavLocator(credentials).calendarHome
        return propfind(credentials, home, DEPTH_CHILDREN)
            .mapNotNull { home.resolve(it.href) }
            .filter { url -> url.pathSegments.any { it.startsWith(BIRTHDAY_CALENDAR) } }
            .map { it.newBuilder().query("export").build().toString() }
    }

    suspend fun download(
        credentials: FrameCredentials,
        path: String,
        target: File,
        maxBytes: Long = MAX_IMAGE_BYTES,
    ) {
        val request = authorized(credentials, DavLocator(credentials).urlFor(path)).get().build()
        runInterruptible(Dispatchers.IO) {
            val call = http.newCall(request)
            // A large video may take its time; a server that falls silent is noticed much earlier
            call.timeout().timeout(DOWNLOAD_MINUTES, TimeUnit.MINUTES)
            call.execute().use { response ->
                response.requireSuccess().body.copyToBounded(target, maxBytes)
            }
        }
    }

    private suspend fun propfind(credentials: FrameCredentials, url: HttpUrl, depth: String): List<DavEntry> {
        val request = authorized(credentials, url)
            .header("Depth", depth)
            .method("PROPFIND", PROPFIND_BODY.toRequestBody(XML_TYPE))
            .build()
        return runInterruptible(Dispatchers.IO) {
            http.newCall(request).execute().use { response ->
                parser.parse(response.requireSuccess().body.readTextBounded(MAX_LISTING_BYTES))
            }
        }
    }

    private fun authorized(credentials: FrameCredentials, url: HttpUrl): Request.Builder {
        val login = Credentials.basic(credentials.user, credentials.appPassword, Charsets.UTF_8)
        return Request.Builder().url(url).header("Authorization", login)
    }

    private companion object {
        /** A calendar shared by another account has the name of its owner behind this one. */
        const val BIRTHDAY_CALENDAR = "contact_birthdays"
        const val DEPTH_SELF = "0"
        const val DEPTH_CHILDREN = "1"
        const val MAX_LISTING_BYTES = 32L * 1024L * 1024L
        const val DOWNLOAD_MINUTES = 20L
        const val MAX_IMAGE_BYTES = 100L * 1024L * 1024L
        val XML_TYPE = "application/xml; charset=utf-8".toMediaType()
        val imageTypes = setOf("image/jpeg", "image/png", "image/webp")

        /** Kinds of files Android can open; whether it knows the format inside only shows afterwards. */
        val videoTypes = setOf(
            "video/mp4", "video/quicktime", "video/webm", "video/x-matroska", "video/3gpp", "video/x-m4v",
        )

        /** Asks for both etag properties; the parser takes the one the server knows. */
        val PROPFIND_BODY = """
            <?xml version="1.0" encoding="UTF-8"?>
            <d:propfind xmlns:d="DAV:" xmlns:oc="http://owncloud.org/ns">
              <d:prop>
                <oc:etag/>
                <d:getetag/>
                <d:getcontenttype/>
                <d:getcontentlength/>
                <d:getlastmodified/>
                <d:resourcetype/>
              </d:prop>
            </d:propfind>
        """.trimIndent()
    }
}
