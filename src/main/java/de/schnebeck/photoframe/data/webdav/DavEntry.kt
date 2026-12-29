// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.data.webdav

import java.time.Instant

/** One response element of a PROPFIND answer with its successfully reported properties. */
data class DavEntry(
    val href: String,
    val etag: String?,
    val contentType: String?,
    val lastModified: Instant?,
    val isCollection: Boolean,
    /** Length of a file in bytes. */
    val size: Long? = null,
    /** Earlier place of a file in the trash bin of a Nextcloud. */
    val origin: String? = null,
)

/** A photo or a video in a synchronised folder. */
data class RemotePicture(
    val path: String,
    val etag: String,
    val lastModified: Instant?,
    val isVideo: Boolean = false,
    /** Null if the server does not tell it. */
    val size: Long? = null,
)
