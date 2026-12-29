// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class TransitionStyle {
    CROSSFADE,
    DIP_TO_BLACK,
    SUBTLE_SLIDE,
}

/** What becomes of the videos in the folders. They always begin without sound. */
@Serializable
enum class VideoMode {
    /** Videos are neither shown nor kept on the device. */
    OFF,

    /** The beginning of each video. */
    BEGINNING,

    /** Each video up to its end. */
    WHOLE,
}

/** Division of the display. */
@Serializable
enum class FrameLayout {
    /** Page of a photo calendar with the information beside or below the photo. */
    CALENDAR,

    /** The photo takes the whole display, the information lies over it. */
    PHOTO,
}

@Serializable
enum class CalendarPaper {
    LIGHT,
    DARK,
}

@Serializable
enum class CalendarForm {
    /** A line for each week. */
    MONTH_SHEET,

    /** All days of the month in one line below the photo. */
    DAY_LINE,
}

@Serializable
enum class BackgroundStyle {
    SOLID,
    ADAPTIVE_BLUR,
}

@Serializable
data class SlideshowSettings(
    val displaySeconds: Int = DEFAULT_DISPLAY_SECONDS,
    val transition: TransitionStyle = TransitionStyle.CROSSFADE,
    val transitionMillis: Int = DEFAULT_TRANSITION_MILLIS,
    val kenBurns: Boolean = true,
    val pairPortraits: Boolean = false,
    val shuffle: Boolean = true,
    /** Folder the slideshow is limited to, or the photos with a heart; null shows all folders. */
    val activeFolder: String? = null,
    /** How often a photo with a heart appears, compared with the others. */
    val favoriteWeight: Int = DEFAULT_FAVORITE_WEIGHT,
    val videos: VideoMode = VideoMode.BEGINNING,
) {
    companion object {
        const val DEFAULT_DISPLAY_SECONDS = 30
        const val DEFAULT_TRANSITION_MILLIS = 1_500
        const val MIN_TRANSITION_MILLIS = 1_000
        const val MAX_TRANSITION_MILLIS = 3_000

        /** Display times offered in the settings, 10 seconds to 5 minutes. */
        val DISPLAY_SECONDS_CHOICES = listOf(10, 15, 20, 30, 45, 60, 90, 120, 180, 300)

        const val DEFAULT_FAVORITE_WEIGHT = 3
        val FAVORITE_WEIGHT_CHOICES = listOf(1, 2, 3, 5, 8)

        /** Length of the beginning in [VideoMode.BEGINNING]. */
        const val VIDEO_BEGINNING_SECONDS = 15
    }
}

@Serializable
data class AppearanceSettings(
    val layout: FrameLayout = FrameLayout.CALENDAR,
    val paper: CalendarPaper = CalendarPaper.LIGHT,
    val calendarForm: CalendarForm = CalendarForm.MONTH_SHEET,
    val background: BackgroundStyle = BackgroundStyle.SOLID,
    /** Border colour as 0xRRGGBB. */
    val borderColor: Int = DEFAULT_BORDER_COLOR,
    val autoEnhance: Boolean = false,
) {
    companion object {
        const val DEFAULT_BORDER_COLOR = 0x000000
    }
}

@Serializable
data class StandbySettings(
    val scheduleEnabled: Boolean = false,
    /** Minutes since midnight. */
    val onMinute: Int = DEFAULT_ON_MINUTE,
    val offMinute: Int = DEFAULT_OFF_MINUTE,
    val nightClock: Boolean = false,
    /** Whether the display may go off completely instead of only turning black. */
    val displayOff: Boolean = false,
) {
    companion object {
        const val DEFAULT_ON_MINUTE = 7 * 60
        const val DEFAULT_OFF_MINUTE = 22 * 60 + 30
    }
}

/** Two thresholds form the hysteresis: below [darkLux] it gets dark, above [brightLux] bright. */
@Serializable
data class LightSettings(
    val enabled: Boolean = false,
    val darkLux: Int = DEFAULT_DARK_LUX,
    val brightLux: Int = DEFAULT_BRIGHT_LUX,
    val darkDelaySeconds: Int = DEFAULT_DARK_DELAY_SECONDS,
    val brightDelaySeconds: Int = DEFAULT_BRIGHT_DELAY_SECONDS,
) {
    companion object {
        const val DEFAULT_DARK_LUX = 5
        const val DEFAULT_BRIGHT_LUX = 15
        const val DEFAULT_DARK_DELAY_SECONDS = 60
        const val DEFAULT_BRIGHT_DELAY_SECONDS = 5
    }
}

@Serializable
data class FrameSettings(
    val slideshow: SlideshowSettings = SlideshowSettings(),
    val interludes: InterludeSettings = InterludeSettings(),
    val appearance: AppearanceSettings = AppearanceSettings(),
    val overlays: OverlaySettings = OverlaySettings(),
    val standby: StandbySettings = StandbySettings(),
    val light: LightSettings = LightSettings(),
    val syncIntervalMinutes: Int = DEFAULT_SYNC_MINUTES,
    val autostart: Boolean = true,
    /** Whether the frame returns to the front when something else covers it. */
    val keepInFront: Boolean = true,
) {
    companion object {
        const val DEFAULT_SYNC_MINUTES = 30

        /** WorkManager runs periodic work at most every 15 minutes. */
        val SYNC_MINUTES_CHOICES = listOf(15, 30, 60, 180, 360)
    }
}
