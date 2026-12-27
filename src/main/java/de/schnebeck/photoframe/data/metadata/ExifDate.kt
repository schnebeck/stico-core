// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.data.metadata

import androidx.exifinterface.media.ExifInterface
import java.time.DateTimeException
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/** Reads the date of the exposure. */
object ExifDate {
    /** Cameras with an unset clock write years before digital photography. */
    private const val FIRST_PLAUSIBLE_YEAR = 1900
    private val format = DateTimeFormatter.ofPattern("yyyy:MM:dd HH:mm:ss")

    fun read(exif: ExifInterface): LocalDateTime? =
        parse(exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL))
            ?: parse(exif.getAttribute(ExifInterface.TAG_DATETIME_DIGITIZED))

    fun parse(value: String?): LocalDateTime? = try {
        value?.let { LocalDateTime.parse(it.trim(), format) }?.takeIf { it.year >= FIRST_PLAUSIBLE_YEAR }
    } catch (_: DateTimeException) {
        null
    }
}
