// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.ui.about

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle

/** Turns the marks inside a line into styles. Of a link, only its words remain. */
object PolicyStyle {
    private val marks = Regex("""\*\*(.+?)\*\*|\*(.+?)\*|`(.+?)`|\[(.+?)]\(.+?\)""")
    private val styles = listOf(
        SpanStyle(fontWeight = FontWeight.Bold),
        SpanStyle(fontStyle = FontStyle.Italic),
        SpanStyle(fontFamily = FontFamily.Monospace),
        SpanStyle(),
    )

    fun format(line: String): AnnotatedString = buildAnnotatedString {
        var end = 0
        for (match in marks.findAll(line)) {
            append(line.substring(end, match.range.first))
            val kind = match.groupValues.drop(1).indexOfFirst { it.isNotEmpty() }
            withStyle(styles[kind]) { append(match.groupValues[kind + 1]) }
            end = match.range.last + 1
        }
        append(line.substring(end))
    }
}
