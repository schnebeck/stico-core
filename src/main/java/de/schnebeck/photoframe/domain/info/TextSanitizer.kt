// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.domain.info

import java.text.Normalizer

/** Turns text from files and servers into harmless text of limited length. */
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
        return cut(visible, maxLength)
    }

    /**
     * Like [singleLine], but keeps the lines of [text] and one empty line between them. Everything
     * after [maxLines] lines goes on in the last one.
     */
    fun multiLine(text: String, maxLength: Int, maxLines: Int): String {
        val lines = text.lineSequence()
            .map { singleLine(it, maxLength) }
            .fold(emptyList<String>()) { done, line ->
                if (line.isEmpty() && done.lastOrNull().isNullOrEmpty()) done else done + line
            }
            .dropLastWhile(String::isEmpty)
        val rest = lines.drop(maxLines - 1).filter(String::isNotEmpty).joinToString(" ")
        val kept = lines.take(maxLines - 1) + listOf(rest).filter(String::isNotEmpty)
        return cut(kept.joinToString("\n"), maxLength)
    }

    private fun cut(text: String, maxLength: Int): String {
        if (text.length <= maxLength) {
            return text
        }
        val end = if (text[maxLength - 1].isHighSurrogate()) maxLength - 1 else maxLength
        return text.take(end).trimEnd() + ELLIPSIS
    }

    private fun isInvisible(char: Char): Boolean = when (char.category) {
        CharCategory.CONTROL, CharCategory.PRIVATE_USE, CharCategory.UNASSIGNED -> true
        CharCategory.FORMAT -> char != ZERO_WIDTH_JOINER && char != ZERO_WIDTH_NON_JOINER
        else -> false
    }
}
