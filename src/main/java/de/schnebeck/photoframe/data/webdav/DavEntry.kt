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
    /** Earlier place of a file in the trash bin of a Nextcloud. */
    val origin: String? = null,
)

/** An image in a synchronised folder. */
data class RemoteImage(
    val path: String,
    val etag: String,
    val lastModified: Instant?,
)
