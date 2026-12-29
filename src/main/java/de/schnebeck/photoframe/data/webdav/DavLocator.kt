// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.data.webdav

import de.schnebeck.photoframe.domain.model.FrameCredentials
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl

/** Translates between paths inside the Nextcloud and WebDAV URLs. */
class DavLocator(credentials: FrameCredentials) {
    private val server: HttpUrl = credentials.serverUrl.toHttpUrl()
    private val root: HttpUrl = server.newBuilder()
        .addPathSegments(FILES_ENDPOINT)
        .addPathSegment(credentials.user)
        .build()

    /** Address that answers a search. */
    val searchHome: HttpUrl = server.newBuilder().addPathSegments(SEARCH_ENDPOINT).build()

    /** Folder with all calendars of the account. */
    val calendarHome: HttpUrl = server.newBuilder()
        .addPathSegments(CALENDARS_ENDPOINT)
        .addPathSegment(credentials.user)
        .addPathSegment("")
        .build()

    fun urlFor(path: String): HttpUrl {
        val builder = root.newBuilder()
        path.split('/').filter { it.isNotEmpty() }.forEach(builder::addPathSegment)
        return builder.build()
    }

    /** Decoded path inside the Nextcloud, or null if [href] lies outside the files endpoint. */
    fun pathOf(href: String): String? {
        val url = root.resolve(href) ?: return null
        val segments = url.pathSegments.filter { it.isNotEmpty() }
        val rootSegments = root.pathSegments
        val endpointSegments = rootSegments.dropLast(1)
        if (segments.size < rootSegments.size || segments.take(endpointSegments.size) != endpointSegments) {
            return null
        }
        return "/" + segments.drop(rootSegments.size).joinToString("/")
    }

    private companion object {
        const val SEARCH_ENDPOINT = "remote.php/dav/"
        const val FILES_ENDPOINT = "remote.php/dav/files"
        const val CALENDARS_ENDPOINT = "remote.php/dav/calendars"
    }
}
