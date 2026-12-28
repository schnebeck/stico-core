// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.domain.model

import kotlinx.serialization.Serializable

/** Information that can be shown with the photo. */
enum class OverlayKind {
    CLOCK,
    CALENDAR,
    WEATHER,
    BIRTHDAYS,

    /** Number of the photo in its round. */
    COUNTER,
    CAPTION,
}

@Serializable
enum class OverlayPosition {
    TOP_START,
    TOP_CENTER,
    TOP_END,
    CENTER_START,
    CENTER,
    CENTER_END,
    BOTTOM_START,
    BOTTOM_CENTER,
    BOTTOM_END,
}

/** When the month a photo was taken in is shown with the caption. */
@Serializable
enum class PhotoDateMode {
    OFF,
    WITHOUT_CAPTION,
    ALWAYS,
}

@Serializable
data class OverlayPlacement(
    val enabled: Boolean,
    val position: OverlayPosition,
)

@Serializable
data class OverlaySettings(
    val clock: OverlayPlacement = OverlayPlacement(true, OverlayPosition.TOP_START),
    val calendar: OverlayPlacement = OverlayPlacement(true, OverlayPosition.TOP_START),
    val weather: OverlayPlacement = OverlayPlacement(true, OverlayPosition.TOP_END),
    val birthdays: OverlayPlacement = OverlayPlacement(true, OverlayPosition.BOTTOM_START),
    val counter: OverlayPlacement = OverlayPlacement(false, OverlayPosition.BOTTOM_END),
    val caption: OverlayPlacement = OverlayPlacement(true, OverlayPosition.BOTTOM_CENTER),
    val photoDate: PhotoDateMode = PhotoDateMode.WITHOUT_CAPTION,
) {
    fun placement(kind: OverlayKind): OverlayPlacement = when (kind) {
        OverlayKind.CLOCK -> clock
        OverlayKind.CALENDAR -> calendar
        OverlayKind.WEATHER -> weather
        OverlayKind.BIRTHDAYS -> birthdays
        OverlayKind.COUNTER -> counter
        OverlayKind.CAPTION -> caption
    }

    /** The caption alone, for a layout in which everything else has its place beside the photo. */
    fun captionOnly(): OverlaySettings = copy(
        clock = clock.copy(enabled = false),
        calendar = calendar.copy(enabled = false),
        weather = weather.copy(enabled = false),
        birthdays = birthdays.copy(enabled = false),
        counter = counter.copy(enabled = false),
    )

    fun with(kind: OverlayKind, placement: OverlayPlacement): OverlaySettings = when (kind) {
        OverlayKind.CLOCK -> copy(clock = placement)
        OverlayKind.CALENDAR -> copy(calendar = placement)
        OverlayKind.WEATHER -> copy(weather = placement)
        OverlayKind.BIRTHDAYS -> copy(birthdays = placement)
        OverlayKind.COUNTER -> copy(counter = placement)
        OverlayKind.CAPTION -> copy(caption = placement)
    }
}
