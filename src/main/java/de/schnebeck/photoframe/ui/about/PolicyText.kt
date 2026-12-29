// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.ui.about

/** One part of a text, from top to bottom. The strings still contain the marks for bold and links. */
sealed interface PolicyPart {
    data class Title(val text: String) : PolicyPart
    data class Heading(val text: String) : PolicyPart
    data class Paragraph(val text: String) : PolicyPart
    data class Point(val text: String) : PolicyPart

    /** A row of a table; each cell but the first comes with the head of its column. */
    data class Entry(val name: String, val details: List<Pair<String, String>>) : PolicyPart
}

/** Reads the few forms of Markdown that the privacy policy uses. */
object PolicyText {
    private const val POINT = "- "
    private const val CELL = "|"
    private val headings = listOf<Pair<String, (String) -> PolicyPart>>(
        "# " to PolicyPart::Title,
        "## " to PolicyPart::Heading,
    )
    private val tableRule = Regex("[|: -]+")

    /** The link to the other language in the first line is of use only on the web and is left out. */
    fun parse(text: String): List<PolicyPart> = text.replace("\r", "")
        .substringAfter("\n")
        .split(Regex("\n{2,}"))
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .flatMap(::partsOf)

    private fun partsOf(block: String): List<PolicyPart> {
        val heading = headings.firstOrNull { (mark, _) -> block.startsWith(mark) }
        return when {
            heading != null -> listOf(heading.second(block.removePrefix(heading.first)))
            block.startsWith(POINT) -> block.removePrefix(POINT).split("\n$POINT").map { PolicyPart.Point(joined(it)) }
            block.startsWith(CELL) -> entriesOf(block.lines())
            else -> listOf(PolicyPart.Paragraph(joined(block)))
        }
    }

    private fun entriesOf(lines: List<String>): List<PolicyPart> {
        val rows = lines.filterNot(tableRule::matches).map(::cellsOf)
        val heads = rows.first().drop(1)
        return rows.drop(1).map { cells -> PolicyPart.Entry(cells.first(), heads.zip(cells.drop(1))) }
    }

    private fun cellsOf(line: String): List<String> = line.trim().trim('|').split(CELL).map { it.trim() }

    private fun joined(block: String): String = block.lines().joinToString(" ") { it.trim() }
}
