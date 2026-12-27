// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.domain.info

import java.text.Normalizer

/** Turns text from files and servers into one harmless line of limited length. */
object TextSanitizer {
    private const val ELLIPSIS = '\u2026'
    private const val ZERO_WIDTH_NON_JOINER = '\u200C'
    private const val ZERO_WIDTH_JOINER = '\u200D'
    private val whitespace = Regex("\\s+")

    /**
     * Removes control characters and invisible format characters such as direction overrides,
     * joins lines and cuts the text at [maxLength]. The joiners stay because emoji need them.
     */
    fun singleLine(text: String, maxLength: Int): String {
        val visible = Normalizer.normalize(text, Normalizer.Form.NFC)
            .map { if (it.isWhitespace()) ' ' else it }
            .filterNot(::isInvisible)
            .joinToString("")
            .replace(whitespace, " ")
            .trim()
        if (visible.length <= maxLength) {
            return visible
        }
        val end = if (visible[maxLength - 1].isHighSurrogate()) maxLength - 1 else maxLength
        return visible.take(end).trimEnd() + ELLIPSIS
    }

    private fun isInvisible(char: Char): Boolean = when (char.category) {
        CharCategory.CONTROL, CharCategory.PRIVATE_USE, CharCategory.UNASSIGNED -> true
        CharCategory.FORMAT -> char != ZERO_WIDTH_JOINER && char != ZERO_WIDTH_NON_JOINER
        else -> false
    }
}
