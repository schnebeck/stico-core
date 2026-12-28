// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.domain.model

import kotlinx.serialization.Serializable

/** Page that appears by itself between two photos, like a picture of its own. */
enum class Interlude {
    OVERVIEW,
    WEATHER,
    NEWS,
    QUOTE,
}

/** How often the pages appear between the photos and how long they stay. */
@Serializable
data class InterludeSettings(
    val overviewMinutes: Int = DEFAULT_OVERVIEW_MINUTES,
    val weatherMinutes: Int = DEFAULT_WEATHER_MINUTES,
    val newsMinutes: Int = DEFAULT_NEWS_MINUTES,
    val quoteMinutes: Int = DEFAULT_QUOTE_MINUTES,
    /** Without it, quote and picture of the day are neither loaded nor offered. */
    val hasQuote: Boolean = true,
    /** Without it, no headlines are loaded or offered. */
    val hasNews: Boolean = true,
    /** Time a page stays without a touch. */
    val pageSeconds: Int = DEFAULT_PAGE_SECONDS,
    /** Time each part of the news stays if it has appeared by itself; a few headlines are read quickly. */
    val newsSeconds: Int = DEFAULT_NEWS_SECONDS,
) {
    fun minutes(kind: Interlude): Int = when (kind) {
        Interlude.OVERVIEW -> overviewMinutes
        Interlude.WEATHER -> weatherMinutes
        Interlude.NEWS -> newsMinutes
        Interlude.QUOTE -> quoteMinutes
    }

    fun with(kind: Interlude, minutes: Int): InterludeSettings = when (kind) {
        Interlude.OVERVIEW -> copy(overviewMinutes = minutes)
        Interlude.WEATHER -> copy(weatherMinutes = minutes)
        Interlude.NEWS -> copy(newsMinutes = minutes)
        Interlude.QUOTE -> copy(quoteMinutes = minutes)
    }

    fun isAutomatic(kind: Interlude): Boolean = minutes(kind) != ON_REQUEST && isOffered(kind)

    /** Pages with texts of others can be switched off. */
    private fun isOffered(kind: Interlude): Boolean = when (kind) {
        Interlude.OVERVIEW, Interlude.WEATHER -> true
        Interlude.NEWS -> hasNews
        Interlude.QUOTE -> hasQuote
    }

    companion object {
        const val DEFAULT_OVERVIEW_MINUTES = 10
        const val DEFAULT_WEATHER_MINUTES = 15
        const val DEFAULT_NEWS_MINUTES = 20
        const val DEFAULT_QUOTE_MINUTES = 60
        const val DEFAULT_PAGE_SECONDS = 45
        const val DEFAULT_NEWS_SECONDS = 15

        /** The page never appears by itself, only after a tap. */
        const val ON_REQUEST = 0
        val INTERVAL_MINUTES_CHOICES = listOf(ON_REQUEST, 5, 10, 15, 20, 30, 60, 120, 240)
        val PAGE_SECONDS_CHOICES = listOf(20, 30, 45, 60, 90, 120)
        val NEWS_SECONDS_CHOICES = listOf(10, 15, 20, 25, 30, 45, 60)
    }
}
