// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.ui.about

import java.io.File
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class PolicyTextTest {
    @Test
    fun `every form becomes a part of its own`() {
        val text = """
            [Other](en.md)

            # Title

            First line
            and second.

            ## Heading

            - one
              more
            - two

            | Service | Purpose | Learns |
            | --- | --- | --- |
            | [A](https://a.example/) | weather | place |
        """.trimIndent()
        val expected = listOf(
            PolicyPart.Title("Title"),
            PolicyPart.Paragraph("First line and second."),
            PolicyPart.Heading("Heading"),
            PolicyPart.Point("one more"),
            PolicyPart.Point("two"),
            PolicyPart.Entry("[A](https://a.example/)", listOf("Purpose" to "weather", "Learns" to "place")),
        )
        assertEquals(expected, PolicyText.parse(text))
    }

    @Test
    fun `the published policies leave no marks behind`() {
        for (name in listOf("de.md", "en.md")) {
            val parts = PolicyText.parse(File("docs/privacy/$name").readText())
            assertTrue(parts.count { it is PolicyPart.Entry } > 5, name)
            for (line in parts.flatMap(::linesOf)) {
                assertFalse(PolicyStyle.format(line).text.contains(Regex("[*`|\\[\\]#]")), line)
            }
        }
    }

    private fun linesOf(part: PolicyPart): List<String> = when (part) {
        is PolicyPart.Title -> listOf(part.text)
        is PolicyPart.Heading -> listOf(part.text)
        is PolicyPart.Paragraph -> listOf(part.text)
        is PolicyPart.Point -> listOf(part.text)
        is PolicyPart.Entry -> listOf(part.name) + part.details.map { it.second }
    }
}
