// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import de.schnebeck.photoframe.core.R
import de.schnebeck.photoframe.domain.model.Interlude
import de.schnebeck.photoframe.domain.model.InterludeSettings
import de.schnebeck.photoframe.ui.settings.rows.GroupTitle
import de.schnebeck.photoframe.ui.settings.rows.SliderRow
import de.schnebeck.photoframe.ui.settings.rows.SwitchRow

/** How often overview, weather, news and quote appear between the photos, and how long a page stays. */
@Composable
fun InterludeSection(interludes: InterludeSettings, onChange: (InterludeSettings) -> Unit) {
    GroupTitle(stringResource(R.string.interlude_title))
    IntervalRow(R.string.page_overview, Interlude.OVERVIEW, interludes, onChange)
    IntervalRow(R.string.overlay_weather, Interlude.WEATHER, interludes, onChange)
    SwitchRow(
        title = stringResource(R.string.interlude_news),
        hint = stringResource(R.string.interlude_news_hint),
        isChecked = interludes.hasNews,
    ) { isOn -> onChange(interludes.copy(hasNews = isOn)) }
    if (interludes.hasNews) {
        IntervalRow(R.string.news_title, Interlude.NEWS, interludes, onChange)
        SliderRow(
            title = stringResource(R.string.interlude_news_time),
            values = InterludeSettings.NEWS_SECONDS_CHOICES,
            selected = interludes.newsSeconds,
            label = { stringResource(R.string.duration_seconds, it) },
            hint = stringResource(R.string.interlude_news_time_hint),
        ) { seconds -> onChange(interludes.copy(newsSeconds = seconds)) }
    }
    SwitchRow(
        title = stringResource(R.string.interlude_quote),
        hint = stringResource(R.string.interlude_quote_hint),
        isChecked = interludes.hasQuote,
    ) { isOn -> onChange(interludes.copy(hasQuote = isOn)) }
    if (interludes.hasQuote) {
        IntervalRow(R.string.quotes_title, Interlude.QUOTE, interludes, onChange)
    }
    SliderRow(
        title = stringResource(R.string.interlude_time),
        values = InterludeSettings.PAGE_SECONDS_CHOICES,
        selected = interludes.pageSeconds,
        label = { stringResource(R.string.duration_seconds, it) },
        hint = stringResource(R.string.interlude_time_hint),
    ) { seconds -> onChange(interludes.copy(pageSeconds = seconds)) }
}

@Composable
private fun IntervalRow(
    title: Int,
    kind: Interlude,
    interludes: InterludeSettings,
    onChange: (InterludeSettings) -> Unit,
) = SliderRow(
    title = stringResource(title),
    values = InterludeSettings.INTERVAL_MINUTES_CHOICES,
    selected = interludes.minutes(kind),
    label = { minutes ->
        if (minutes == InterludeSettings.ON_REQUEST) {
            stringResource(R.string.interlude_on_request)
        } else {
            stringResource(R.string.interlude_every, intervalText(minutes))
        }
    },
) { minutes -> onChange(interludes.with(kind, minutes)) }
