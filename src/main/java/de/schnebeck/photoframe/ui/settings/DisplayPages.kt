// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import de.schnebeck.photoframe.core.R
import de.schnebeck.photoframe.domain.model.AppearanceSettings
import de.schnebeck.photoframe.domain.model.BackgroundStyle
import de.schnebeck.photoframe.domain.model.FrameLayout
import de.schnebeck.photoframe.domain.model.FrameSettings
import de.schnebeck.photoframe.domain.model.OverlayKind
import de.schnebeck.photoframe.domain.model.OverlaySettings
import de.schnebeck.photoframe.domain.model.PhotoDateMode
import de.schnebeck.photoframe.domain.model.SlideshowSettings
import de.schnebeck.photoframe.domain.model.TransitionStyle
import de.schnebeck.photoframe.domain.model.VideoMode
import de.schnebeck.photoframe.ui.settings.rows.ChoiceRow
import de.schnebeck.photoframe.ui.settings.rows.ColorRow
import de.schnebeck.photoframe.ui.settings.rows.OverlayRow
import de.schnebeck.photoframe.ui.settings.rows.SliderRow
import de.schnebeck.photoframe.ui.settings.rows.SwitchRow

private const val SECONDS_PER_MINUTE = 60
private const val MINUTES_PER_HOUR = 60
private const val MILLIS_PER_SECOND = 1_000f
private const val TRANSITION_STEP_MILLIS = 250
private val transitionChoices =
    (SlideshowSettings.MIN_TRANSITION_MILLIS..SlideshowSettings.MAX_TRANSITION_MILLIS step TRANSITION_STEP_MILLIS)
        .toList()

typealias SettingsUpdate = ((FrameSettings) -> FrameSettings) -> Unit

/**
 * Timing, transitions and order of the slideshow, the videos, and the pages between the photos. Videos and
 * pages have updates of their own, because the frame has to load what they show.
 */
@Composable
fun SlideshowPage(
    settings: FrameSettings,
    update: SettingsUpdate,
    updateInterludes: SettingsUpdate = update,
    updateVideos: SettingsUpdate = update,
) {
    val slideshow = settings.slideshow
    fun change(block: (SlideshowSettings) -> SlideshowSettings) =
        update { it.copy(slideshow = block(it.slideshow)) }

    SliderRow(
        title = stringResource(R.string.slideshow_display_time),
        values = SlideshowSettings.DISPLAY_SECONDS_CHOICES,
        selected = slideshow.displaySeconds,
        label = { secondsText(it) },
    ) { seconds -> change { it.copy(displaySeconds = seconds) } }
    ChoiceRow(
        title = stringResource(R.string.slideshow_transition),
        options = listOf(
            TransitionStyle.CROSSFADE to stringResource(R.string.transition_crossfade),
            TransitionStyle.DIP_TO_BLACK to stringResource(R.string.transition_dip_to_black),
            TransitionStyle.SUBTLE_SLIDE to stringResource(R.string.transition_subtle_slide),
        ),
        selected = slideshow.transition,
    ) { style -> change { it.copy(transition = style) } }
    SliderRow(
        title = stringResource(R.string.slideshow_transition_time),
        values = transitionChoices,
        selected = slideshow.transitionMillis,
        label = { stringResource(R.string.duration_seconds_decimal, it / MILLIS_PER_SECOND) },
    ) { millis -> change { it.copy(transitionMillis = millis) } }
    VideoRow(slideshow.videos) { mode -> updateVideos { it.copy(slideshow = it.slideshow.copy(videos = mode)) } }
    SwitchRow(
        title = stringResource(R.string.slideshow_ken_burns),
        hint = stringResource(R.string.slideshow_ken_burns_hint),
        isChecked = slideshow.kenBurns,
    ) { isOn -> change { it.copy(kenBurns = isOn) } }
    SwitchRow(
        title = stringResource(R.string.slideshow_pairs),
        hint = stringResource(R.string.slideshow_pairs_hint),
        isChecked = slideshow.pairPortraits,
    ) { isOn -> change { it.copy(pairPortraits = isOn) } }
    SwitchRow(
        title = stringResource(R.string.slideshow_shuffle),
        hint = stringResource(R.string.slideshow_shuffle_hint),
        isChecked = slideshow.shuffle,
    ) { isOn -> change { it.copy(shuffle = isOn) } }
    InterludeSection(settings.interludes) { changed -> updateInterludes { it.copy(interludes = changed) } }
}

@Composable
private fun VideoRow(selected: VideoMode, onChange: (VideoMode) -> Unit) = ChoiceRow(
    title = stringResource(R.string.slideshow_videos),
    options = listOf(
        VideoMode.OFF to stringResource(R.string.videos_off),
        VideoMode.BEGINNING to stringResource(R.string.videos_beginning, SlideshowSettings.VIDEO_BEGINNING_SECONDS),
        VideoMode.WHOLE to stringResource(R.string.videos_whole),
    ),
    selected = selected,
    hint = stringResource(R.string.slideshow_videos_hint),
    onChange = onChange,
)

/** Division of the display, ground behind the photos and colour correction. */
@Composable
fun AppearancePage(settings: FrameSettings, update: SettingsUpdate) {
    val appearance = settings.appearance
    fun change(block: (AppearanceSettings) -> AppearanceSettings) =
        update { it.copy(appearance = block(it.appearance)) }

    CalendarSection(appearance, ::change)
    ChoiceRow(
        title = stringResource(R.string.appearance_background),
        options = listOf(
            BackgroundStyle.SOLID to stringResource(R.string.background_solid),
            BackgroundStyle.ADAPTIVE_BLUR to stringResource(R.string.background_blur),
        ),
        selected = appearance.background,
        hint = stringResource(R.string.appearance_background_hint),
    ) { style -> change { it.copy(background = style) } }
    if (appearance.background == BackgroundStyle.SOLID) {
        ColorRow(stringResource(R.string.appearance_border), appearance.borderColor) { color ->
            change { it.copy(borderColor = color) }
        }
    }
    SwitchRow(
        title = stringResource(R.string.appearance_enhance),
        hint = stringResource(R.string.appearance_enhance_hint),
        isChecked = appearance.autoEnhance,
    ) { isOn -> change { it.copy(autoEnhance = isOn) } }
}

/** Switch of each overlay, and its place if it lies on the photo. */
@Composable
fun OverlaysPage(settings: FrameSettings, update: SettingsUpdate) {
    val overlays = settings.overlays
    fun change(block: (OverlaySettings) -> OverlaySettings) = update { it.copy(overlays = block(it.overlays)) }

    OverlayKind.entries.forEach { kind ->
        val (title, hint) = overlayTexts(kind)
        OverlayRow(
            title = stringResource(title),
            hint = stringResource(hint),
            placement = overlays.placement(kind),
            hasPosition = settings.appearance.layout == FrameLayout.PHOTO || kind == OverlayKind.CAPTION,
        ) { placement ->
            change { it.with(kind, placement) }
        }
    }
    ChoiceRow(
        title = stringResource(R.string.overlay_photo_date),
        options = listOf(
            PhotoDateMode.OFF to stringResource(R.string.photo_date_off),
            PhotoDateMode.WITHOUT_CAPTION to stringResource(R.string.photo_date_without_caption),
            PhotoDateMode.ALWAYS to stringResource(R.string.photo_date_always),
        ),
        selected = overlays.photoDate,
        hint = stringResource(R.string.overlay_photo_date_hint),
    ) { mode -> change { it.copy(photoDate = mode) } }
}

/** Title and explanation of an overlay. */
fun overlayTexts(kind: OverlayKind): Pair<Int, Int> = when (kind) {
    OverlayKind.CLOCK -> R.string.overlay_clock to R.string.overlay_clock_hint
    OverlayKind.CALENDAR -> R.string.overlay_calendar to R.string.overlay_calendar_hint
    OverlayKind.WEATHER -> R.string.overlay_weather to R.string.overlay_weather_hint
    OverlayKind.BIRTHDAYS -> R.string.overlay_birthdays to R.string.overlay_birthdays_hint
    OverlayKind.COUNTER -> R.string.overlay_counter to R.string.overlay_counter_hint
    OverlayKind.CAPTION -> R.string.overlay_caption to R.string.overlay_caption_hint
}

@Composable
fun secondsText(seconds: Int): String = if (seconds >= SECONDS_PER_MINUTE && seconds % SECONDS_PER_MINUTE == 0) {
    stringResource(R.string.duration_minutes, seconds / SECONDS_PER_MINUTE)
} else {
    stringResource(R.string.duration_seconds, seconds)
}

@Composable
fun intervalText(minutes: Int): String = if (minutes < MINUTES_PER_HOUR) {
    stringResource(R.string.duration_minutes, minutes)
} else {
    stringResource(R.string.duration_hours, minutes / MINUTES_PER_HOUR)
}
