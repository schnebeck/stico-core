// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.link

import de.schnebeck.photoframe.data.net.HttpStatusException
import de.schnebeck.photoframe.data.net.MalformedResponseException
import de.schnebeck.photoframe.data.net.copyToBounded
import de.schnebeck.photoframe.data.net.readTextBounded
import de.schnebeck.photoframe.data.net.requireSuccess
import de.schnebeck.photoframe.data.webdav.DavEntry
import de.schnebeck.photoframe.data.webdav.PropfindParser
import java.io.File
import java.net.HttpURLConnection
import java.time.Instant
import java.util.concurrent.TimeUnit
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.runInterruptible
import okhttp3.Credentials
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response

/** A file or a folder directly inside the listed folder. */
data class DavItem(
    val name: String,
    val etag: String?,
    val isFolder: Boolean,
    val modified: Instant?,
    /** Place of an item of the trash bin before it was deleted, without a slash at the beginning. */
    val origin: String? = null,
)

/** Content of a folder, and the time of the server, by which the times of its files are measured. */
class DavListing(val items: List<DavItem>, val serverTime: Instant)

/** A folder that one login can read and write over WebDAV. All paths are relative to [root]. */
class DavFolder(
    private val http: OkHttpClient,
    private val parser: PropfindParser,
    val root: HttpUrl,
    user: String,
    password: String,
) {
    private val login = Credentials.basic(user, password, Charsets.UTF_8)

    /** Version of a file or folder; that of a folder changes with everything below it. */
    suspend fun etag(path: String): String = propfind(path, DEPTH_SELF, PROPFIND_BODY) { entries, _ ->
        entries.firstOrNull()?.etag ?: throw MalformedResponseException("No etag")
    }

    suspend fun list(path: String): DavListing = list(path, PROPFIND_BODY)

    /** Like [list] for a folder of the trash bin; the items tell where they come from. */
    suspend fun listTrash(path: String): DavListing = list(path, TRASH_BODY)

    private suspend fun list(path: String, body: String) = propfind(path, DEPTH_CHILDREN, body) { entries, response ->
        val depth = urlFor(path).segments().size
        val items = entries.mapNotNull { entry ->
            val segments = root.resolve(entry.href)?.segments().orEmpty()
            if (segments.size == depth + 1) entry.toItem(segments.last()) else null
        }
        DavListing(items, response.headers.getInstant("Date") ?: Instant.now())
    }

    suspend fun readText(path: String, maxBytes: Long): String =
        call(request(path).get()) { it.requireSuccess().body.readTextBounded(maxBytes) }

    suspend fun download(path: String, target: File, maxBytes: Long) =
        call(request(path).get(), FILE_PATIENCE) { it.requireSuccess().body.copyToBounded(target, maxBytes) }

    suspend fun writeText(path: String, text: String) = write(path, text.toRequestBody(JSON_TYPE))

    suspend fun upload(path: String, file: File, type: String) =
        write(path, file.asRequestBody(type.toMediaType()), FILE_PATIENCE)

    /** A folder that already exists is fine. */
    suspend fun createFolder(path: String) =
        call(request(path).method("MKCOL", null)) { it.requireSuccessOr(HttpURLConnection.HTTP_BAD_METHOD) }

    /** Something that is already gone is fine. */
    suspend fun delete(path: String) =
        call(request(path).delete()) { it.requireSuccessOr(HttpURLConnection.HTTP_NOT_FOUND) }

    /** Like [delete], but past the trash bin of the cloud: for files that mean something to the apps only. */
    suspend fun discard(path: String) =
        call(request(path).header("X-NC-Skip-Trashbin", "true").delete()) {
            it.requireSuccessOr(HttpURLConnection.HTTP_NOT_FOUND)
        }

    suspend fun move(from: String, to: String) =
        call(request(from).header("Destination", urlFor(to).toString()).method("MOVE", null)) { it.requireSuccessOr() }

    private suspend fun write(path: String, body: RequestBody, patience: Duration? = null) =
        call(request(path).put(body), patience) { it.requireSuccessOr() }

    private suspend fun <T> propfind(
        path: String,
        depth: String,
        body: String,
        read: (List<DavEntry>, Response) -> T,
    ): T {
        val request = request(path).header("Depth", depth).method("PROPFIND", body.toRequestBody(XML_TYPE))
        return call(request) { response ->
            read(parser.parse(response.requireSuccess().body.readTextBounded(MAX_LISTING_BYTES)), response)
        }
    }

    /**
     * The cloud locks a file while somebody reads or writes it. As soon as a file appears, the other
     * device may ask for it, so a lock is not a refusal: it is gone after a moment. The whole call may
     * last as long as the client allows, or [patience].
     */
    private suspend fun <T> call(request: Request.Builder, patience: Duration? = null, read: (Response) -> T): T {
        repeat(LOCK_PATIENCE) {
            try {
                return callOnce(request, patience, read)
            } catch (e: HttpStatusException) {
                if (e.code != HTTP_LOCKED) {
                    throw e
                }
            }
            delay(LOCK_PAUSE)
        }
        return callOnce(request, patience, read)
    }

    private suspend fun <T> callOnce(request: Request.Builder, patience: Duration?, read: (Response) -> T): T =
        runInterruptible(Dispatchers.IO) {
            val call = http.newCall(request.build())
            patience?.let { call.timeout().timeout(it.inWholeSeconds, TimeUnit.SECONDS) }
            call.execute().use(read)
        }

    private fun request(path: String): Request.Builder = Request.Builder()
        .url(urlFor(path))
        .header("Authorization", login)
        // Without it, the server refuses writing over a public link
        .header("X-Requested-With", "XMLHttpRequest")

    private fun urlFor(path: String): HttpUrl {
        val builder = root.newBuilder()
        path.split('/').filter { it.isNotEmpty() }.forEach { segment ->
            if (segment == "." || segment == "..") {
                throw MalformedResponseException("The path leaves the folder")
            }
            builder.addPathSegment(segment)
        }
        return builder.build()
    }

    private fun HttpUrl.segments(): List<String> = pathSegments.filter { it.isNotEmpty() }

    private fun DavEntry.toItem(name: String) = DavItem(name, etag, isCollection, lastModified, origin)

    private fun Response.requireSuccessOr(vararg accepted: Int) {
        if (!isSuccessful && code !in accepted) {
            throw HttpStatusException(code)
        }
    }

    companion object {
        private const val HTTP_LOCKED = 423

        /** Attempts before the last one, whose answer counts whatever it is. */
        private const val LOCK_PATIENCE = 5
        private val LOCK_PAUSE = 600.milliseconds

        /** A video over a slow line. A line that is silent is given up much earlier. */
        private val FILE_PATIENCE = 20.minutes
        private const val DEPTH_SELF = "0"
        private const val DEPTH_CHILDREN = "1"
        private const val MAX_LISTING_BYTES = 16L * 1024L * 1024L
        private const val ACCOUNT_FILES = "remote.php/dav/files"
        private const val PUBLIC_FILES = "public.php/dav/files"
        private const val TRASH_BIN = "remote.php/dav/trashbin"
        private val JSON_TYPE = "application/json; charset=utf-8".toMediaType()
        private val XML_TYPE = "application/xml; charset=utf-8".toMediaType()
        private val PROPFIND_BODY = """
            <?xml version="1.0" encoding="UTF-8"?>
            <d:propfind xmlns:d="DAV:">
              <d:prop>
                <d:getetag/>
                <d:getlastmodified/>
                <d:resourcetype/>
              </d:prop>
            </d:propfind>
        """.trimIndent()
        private val TRASH_BODY = PROPFIND_BODY
            .replace("<d:prop>", "<d:prop><nc:trashbin-original-location xmlns:nc=\"http://nextcloud.org/ns\"/>")

        /** Files of an account. */
        fun ofAccount(server: String, user: String): HttpUrl =
            server.toHttpUrl().newBuilder().addPathSegments(ACCOUNT_FILES).addPathSegment(user).build()

        /** Trash bin of an account. */
        fun ofTrash(server: String, user: String): HttpUrl =
            server.toHttpUrl().newBuilder().addPathSegments(TRASH_BIN).addPathSegment(user).build()

        /** Folder behind a public link; its token is also the user name. */
        fun ofLink(invitation: Invitation): HttpUrl = invitation.server.toHttpUrl().newBuilder()
            .addPathSegments(PUBLIC_FILES).addPathSegment(invitation.token).build()
    }
}
