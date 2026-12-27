// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.ui.common

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import de.schnebeck.photoframe.core.R
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlinx.coroutines.delay

private const val COLUMN_LETTERS = 2
private const val MILLIS_PER_MINUTE = 60_000L

/** Upper limit of the wait, so that a corrected system clock shows up soon. */
private const val MAX_WAIT_MILLIS = 10_000L

/** Current local time, renewed at the start of each minute. */
@Composable
fun rememberCurrentMinute(): LocalDateTime {
    var now by remember { mutableStateOf(currentMinute()) }
    LaunchedEffect(Unit) {
        while (true) {
            val untilNextMinute = MILLIS_PER_MINUTE - System.currentTimeMillis() % MILLIS_PER_MINUTE
            delay(minOf(untilNextMinute, MAX_WAIT_MILLIS))
            now = currentMinute()
        }
    }
    return now
}

private fun currentMinute(): LocalDateTime = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES)

/** Date and time patterns in the order the language of the device uses. */
class ClockFormats(private val locale: Locale, val is24Hour: Boolean) {
    val time: DateTimeFormatter = formatter(locale, if (is24Hour) "Hm" else "hm")
    val day: DateTimeFormatter = formatter(locale, "EEEdMMM")
    private val date: DateTimeFormatter = formatter(locale, "EEEddMMyyyy")
    val month: DateTimeFormatter = formatter(locale, "LLLLyyyy")
    val dayAndMonth: DateTimeFormatter = formatter(locale, "dMMMM")
    val weekday: DateTimeFormatter = formatter(locale, "EEEE")
    val fullDate: DateTimeFormatter = formatter(locale, "EEEEdMMMMyyyy")

    /** Date with the day of the week in its shortest form, without a full stop. */
    fun dateText(day: LocalDateTime): String {
        val abbreviation = day.dayOfWeek.getDisplayName(TextStyle.SHORT, locale)
        return date.format(day).replaceFirst(abbreviation, shortName(day.dayOfWeek, locale))
    }

    private fun formatter(locale: Locale, skeleton: String): DateTimeFormatter =
        DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, skeleton), locale)
}

/** Some languages end the abbreviation with a full stop, which only takes up space. */
fun shortName(day: DayOfWeek, locale: Locale): String =
    day.getDisplayName(TextStyle.SHORT, locale).removeSuffix(".")

/** Name for the narrow column of a calendar, in which more than two letters do not fit. */
fun columnName(day: DayOfWeek, locale: Locale): String = shortName(day, locale).take(COLUMN_LETTERS)

@Composable
fun rememberClockFormats(): ClockFormats {
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    return remember(locale) { ClockFormats(locale, DateFormat.is24HourFormat(context)) }
}

/** Time as people say it, in German with the word "Uhr" behind it. */
@Composable
fun timeText(now: LocalDateTime): String {
    val formats = rememberClockFormats()
    val time = formats.time.format(now)
    return if (formats.is24Hour) stringResource(R.string.overlay_time, time) else time
}
