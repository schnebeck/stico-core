// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.ui.about

/** Prepares the text of a licence, whose lines are wrapped for a printer, for any width. */
object LicenceText {
    private val emptyLines = Regex("\\n\\s*\\n")
    private val spaces = Regex("\\s+")

    /** One entry for each paragraph, so that a list only has to lay out the visible ones. */
    fun paragraphs(text: String): List<String> = text.replace("\r", "")
        .split(emptyLines)
        .map { it.replace(spaces, " ").trim() }
        .filter { it.isNotEmpty() }
}
