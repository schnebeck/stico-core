// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import de.schnebeck.photoframe.core.R
import de.schnebeck.photoframe.domain.model.AppearanceSettings
import de.schnebeck.photoframe.domain.model.CalendarForm
import de.schnebeck.photoframe.domain.model.CalendarPaper
import de.schnebeck.photoframe.domain.model.FrameLayout
import de.schnebeck.photoframe.ui.settings.rows.ChoiceRow

/** Choice between photo calendar and whole display, with the look of the calendar. */
@Composable
fun CalendarSection(
    appearance: AppearanceSettings,
    change: ((AppearanceSettings) -> AppearanceSettings) -> Unit,
) {
    ChoiceRow(
        title = stringResource(R.string.appearance_layout),
        options = listOf(
            FrameLayout.CALENDAR to stringResource(R.string.layout_calendar),
            FrameLayout.PHOTO to stringResource(R.string.layout_photo),
        ),
        selected = appearance.layout,
        hint = stringResource(R.string.appearance_layout_hint),
    ) { layout -> change { it.copy(layout = layout) } }
    if (appearance.layout == FrameLayout.PHOTO) {
        return
    }
    ChoiceRow(
        title = stringResource(R.string.calendar_form),
        options = listOf(
            CalendarForm.MONTH_SHEET to stringResource(R.string.calendar_month_sheet),
            CalendarForm.DAY_LINE to stringResource(R.string.calendar_day_line),
        ),
        selected = appearance.calendarForm,
        hint = stringResource(R.string.calendar_form_hint),
    ) { form -> change { it.copy(calendarForm = form) } }
    ChoiceRow(
        title = stringResource(R.string.calendar_paper),
        options = listOf(
            CalendarPaper.LIGHT to stringResource(R.string.paper_light),
            CalendarPaper.DARK to stringResource(R.string.paper_dark),
        ),
        selected = appearance.paper,
    ) { paper -> change { it.copy(paper = paper) } }
}
