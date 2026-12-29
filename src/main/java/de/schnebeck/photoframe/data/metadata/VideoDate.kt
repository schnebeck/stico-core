// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.data.metadata

import java.time.DateTimeException
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

/** Date in a video, which Android reports in universal time, for example `20240802T101500.000Z`. */
object VideoDate {
    /** Cameras with an unset clock write the first day of 1904 or of 1970. */
    private const val FIRST_PLAUSIBLE_YEAR = 1990
    private const val SECONDS_LENGTH = 15
    private val format = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss")

    fun instant(value: String?): Instant? = try {
        value?.let { LocalDateTime.parse(it.trim().take(SECONDS_LENGTH), format) }
            ?.takeIf { it.year >= FIRST_PLAUSIBLE_YEAR }
            ?.toInstant(ZoneOffset.UTC)
    } catch (_: DateTimeException) {
        null
    }

    /** Date and time on the clock of whoever looks at the video. */
    fun local(value: String?, zone: ZoneId = ZoneId.systemDefault()): LocalDateTime? =
        instant(value)?.atZone(zone)?.toLocalDateTime()
}
