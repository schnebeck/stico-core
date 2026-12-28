// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.domain.config

import de.schnebeck.photoframe.domain.model.FrameSettings
import de.schnebeck.photoframe.domain.model.InterludeSettings
import de.schnebeck.photoframe.domain.model.LightSettings
import de.schnebeck.photoframe.domain.model.SlideshowSettings
import de.schnebeck.photoframe.domain.model.StandbySettings
import kotlin.math.abs

/** Brings settings from outside into the ranges the settings pages offer. */
object SettingsLimits {
    private const val LAST_MINUTE_OF_DAY = 24 * 60 - 1
    private const val COLOR_MASK = 0xFFFFFF
    private const val MAX_LUX = 1_000
    private const val MAX_DELAY_SECONDS = 3_600

    fun apply(settings: FrameSettings): FrameSettings = settings.copy(
        slideshow = apply(settings.slideshow),
        interludes = apply(settings.interludes),
        appearance = settings.appearance.copy(borderColor = settings.appearance.borderColor and COLOR_MASK),
        standby = apply(settings.standby),
        light = apply(settings.light),
        syncIntervalMinutes = closest(settings.syncIntervalMinutes, FrameSettings.SYNC_MINUTES_CHOICES),
    )

    private fun apply(slideshow: SlideshowSettings) = slideshow.copy(
        displaySeconds = closest(slideshow.displaySeconds, SlideshowSettings.DISPLAY_SECONDS_CHOICES),
        transitionMillis = slideshow.transitionMillis
            .coerceIn(SlideshowSettings.MIN_TRANSITION_MILLIS, SlideshowSettings.MAX_TRANSITION_MILLIS),
        favoriteWeight = closest(slideshow.favoriteWeight, SlideshowSettings.FAVORITE_WEIGHT_CHOICES),
    )

    private fun apply(interludes: InterludeSettings) = interludes.copy(
        overviewMinutes = closest(interludes.overviewMinutes, InterludeSettings.INTERVAL_MINUTES_CHOICES),
        weatherMinutes = closest(interludes.weatherMinutes, InterludeSettings.INTERVAL_MINUTES_CHOICES),
        newsMinutes = closest(interludes.newsMinutes, InterludeSettings.INTERVAL_MINUTES_CHOICES),
        quoteMinutes = closest(interludes.quoteMinutes, InterludeSettings.INTERVAL_MINUTES_CHOICES),
        pageSeconds = closest(interludes.pageSeconds, InterludeSettings.PAGE_SECONDS_CHOICES),
        newsSeconds = closest(interludes.newsSeconds, InterludeSettings.NEWS_SECONDS_CHOICES),
    )

    private fun apply(standby: StandbySettings) = standby.copy(
        onMinute = standby.onMinute.coerceIn(0, LAST_MINUTE_OF_DAY),
        offMinute = standby.offMinute.coerceIn(0, LAST_MINUTE_OF_DAY),
    )

    /** The bright threshold stays above the dark one, otherwise the display would flicker. */
    private fun apply(light: LightSettings): LightSettings {
        val dark = light.darkLux.coerceIn(0, MAX_LUX)
        return light.copy(
            darkLux = dark,
            brightLux = light.brightLux.coerceIn(dark + 1, MAX_LUX + 1),
            darkDelaySeconds = light.darkDelaySeconds.coerceIn(0, MAX_DELAY_SECONDS),
            brightDelaySeconds = light.brightDelaySeconds.coerceIn(0, MAX_DELAY_SECONDS),
        )
    }

    private fun closest(value: Int, choices: List<Int>): Int =
        choices.minBy { abs(it.toLong() - value) }
}
