// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import de.schnebeck.photoframe.core.R
import java.util.Locale

private const val ENGLISH = "en"
private const val WORLD = "001"

/** English with the day in front of the month, as most of the world writes it. */
private val worldEnglish: Locale = Locale.Builder().setLanguage(ENGLISH).setRegion(WORLD).build()

/**
 * Locale for names and dates between texts in [language]. The texts are in English on every device
 * without German, and a date in a third language would not fit them. If one of the [chosen] locales
 * of the device has the language, its region decides about the order of day and month.
 */
fun textLocale(language: String, chosen: List<Locale>): Locale =
    chosen.firstOrNull { it.language == language }
        ?: if (language == ENGLISH) worldEnglish else Locale.Builder().setLanguage(language).build()

@Composable
fun rememberTextLocale(): Locale {
    val language = stringResource(R.string.text_language)
    val chosen = LocalConfiguration.current.locales
    return remember(language, chosen) { textLocale(language, List(chosen.size()) { chosen[it] }) }
}
