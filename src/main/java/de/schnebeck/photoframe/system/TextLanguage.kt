// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.system

import android.content.Context
import de.schnebeck.photoframe.core.R
import java.util.Locale

/** Language of the texts for requests to services, for instance "de". */
class TextLanguage(private val context: Context) {
    val code: String
        get() = context.getString(R.string.text_language)

    val isGerman: Boolean
        get() = code == Locale.GERMAN.language
}
