// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import de.schnebeck.photoframe.core.R
import de.schnebeck.photoframe.domain.model.FrameSettings
import de.schnebeck.photoframe.domain.model.LightSettings
import de.schnebeck.photoframe.domain.model.StandbySettings
import de.schnebeck.photoframe.ui.settings.rows.GroupTitle
import de.schnebeck.photoframe.ui.settings.rows.InfoRow
import de.schnebeck.photoframe.ui.settings.rows.SliderRow
import de.schnebeck.photoframe.ui.settings.rows.SwitchRow
import de.schnebeck.photoframe.ui.settings.rows.TimeRow
import kotlin.math.roundToInt

private val darkLuxChoices = listOf(1, 2, 3, 5, 8, 10, 15, 20, 30, 50)
private val brightLuxChoices = listOf(3, 5, 8, 10, 15, 20, 30, 50, 80, 120, 200)
private val darkDelayChoices = listOf(10, 30, 60, 120, 300, 600)
private val brightDelayChoices = listOf(1, 2, 5, 10, 20, 30)

/**
 * Schedule, light sensor and look of the standby state. [canSwitchOff] tells whether the device can
 * open the frame by itself in the morning, [lux] is the brightness in the room, if known. What the
 * device needs for a night with the display off is shown by [nightNeeds].
 */
@Composable
fun StandbyPage(
    settings: FrameSettings,
    update: SettingsUpdate,
    hasLightSensor: Boolean,
    canSwitchOff: Boolean,
    lux: Float? = null,
    nightNeeds: @Composable () -> Unit = {},
) {
    val standby = settings.standby
    fun change(block: (StandbySettings) -> StandbySettings) =
        update { it.copy(standby = block(it.standby)) }

    SwitchRow(
        title = stringResource(R.string.standby_schedule),
        hint = stringResource(R.string.standby_schedule_hint),
        isChecked = standby.scheduleEnabled,
    ) { isOn -> change { it.copy(scheduleEnabled = isOn) } }
    if (standby.scheduleEnabled) {
        TimeRow(stringResource(R.string.standby_on_time), standby.onMinute) { minute ->
            change { it.copy(onMinute = minute) }
        }
        TimeRow(stringResource(R.string.standby_off_time), standby.offMinute) { minute ->
            change { it.copy(offMinute = minute) }
        }
    }
    SwitchRow(
        title = stringResource(R.string.standby_night_clock),
        hint = stringResource(R.string.standby_night_clock_hint),
        isChecked = standby.nightClock,
    ) { isOn -> change { it.copy(nightClock = isOn) } }
    if (standby.scheduleEnabled) {
        val obstacle = when {
            !canSwitchOff -> R.string.standby_display_off_permission
            standby.nightClock -> R.string.standby_display_off_clock
            settings.light.enabled && hasLightSensor -> R.string.standby_display_off_light
            else -> null
        }
        SwitchRow(
            title = stringResource(R.string.standby_display_off),
            hint = stringResource(obstacle ?: R.string.standby_display_off_hint),
            isChecked = standby.displayOff && obstacle == null,
            isEnabled = obstacle == null,
        ) { isOn -> change { it.copy(displayOff = isOn) } }
        if (standby.displayOff && obstacle == null) {
            nightNeeds()
        }
    }

    GroupTitle(stringResource(R.string.light_title))
    SwitchRow(
        title = stringResource(R.string.light_enabled),
        hint = stringResource(if (hasLightSensor) R.string.light_enabled_hint else R.string.light_unavailable),
        isChecked = settings.light.enabled && hasLightSensor,
        isEnabled = hasLightSensor,
    ) { isOn -> update { it.copy(light = it.light.copy(enabled = isOn)) } }
    if (settings.light.enabled && hasLightSensor) {
        LightRows(settings.light, lux, update)
    }
}

/** The bright threshold always stays above the dark one, otherwise there is no hysteresis. */
@Composable
private fun LightRows(light: LightSettings, lux: Float?, update: SettingsUpdate) {
    fun change(block: (LightSettings) -> LightSettings) = update { it.copy(light = block(it.light)) }

    lux?.let { InfoRow(stringResource(R.string.light_now), stringResource(R.string.unit_lux, it.roundToInt())) }
    SliderRow(
        title = stringResource(R.string.light_dark_threshold),
        values = darkLuxChoices,
        selected = light.darkLux,
        label = { stringResource(R.string.light_below, it) },
    ) { value ->
        change { current ->
            val bright = brightLuxChoices.first { it >= current.brightLux && it > value }
            current.copy(darkLux = value, brightLux = bright)
        }
    }
    SliderRow(
        title = stringResource(R.string.light_dark_delay),
        values = darkDelayChoices,
        selected = light.darkDelaySeconds,
        label = { secondsText(it) },
    ) { value -> change { it.copy(darkDelaySeconds = value) } }
    SliderRow(
        title = stringResource(R.string.light_bright_threshold),
        values = brightLuxChoices.filter { it > light.darkLux },
        selected = light.brightLux,
        label = { stringResource(R.string.light_above, it) },
    ) { value -> change { it.copy(brightLux = value) } }
    SliderRow(
        title = stringResource(R.string.light_bright_delay),
        values = brightDelayChoices,
        selected = light.brightDelaySeconds,
        label = { secondsText(it) },
    ) { value -> change { it.copy(brightDelaySeconds = value) } }
}
