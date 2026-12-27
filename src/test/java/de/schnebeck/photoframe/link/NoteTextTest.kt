// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.link

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class NoteTextTest {
    @Test
    fun `lines stay and everything invisible goes`() {
        val text = "\n\n Coffee\u202E at \tthree \r\n\n\n\nBring\u0007 cake\n \n"
        assertEquals("Coffee at three\n\nBring cake", NoteText.clean(text))
        assertEquals("", NoteText.clean(" \n\u200B\n"))
    }

    @Test
    fun `length and lines have a limit`() {
        val long = NoteText.clean("x".repeat(NoteText.MAX_LENGTH + 1))
        assertEquals("x".repeat(NoteText.MAX_LENGTH), long.dropLast(1))
        val exact = "y".repeat(NoteText.MAX_LENGTH)
        assertEquals(exact, NoteText.clean(exact))
        val lines = NoteText.clean(List(20) { "$it" }.joinToString("\n")).lines()
        assertEquals(NoteText.MAX_LINES, lines.size)
        assertEquals("9 10 11 12 13 14 15 16 17 18 19", lines.last())
    }

    @Test
    fun `a pair of code units is not torn apart`() {
        val smile = "\uD83D\uDE00"
        val text = NoteText.clean("x".repeat(NoteText.MAX_LENGTH - 1) + smile)
        assertTrue(text.none { it.isSurrogate() })
    }

    @Test
    fun `a note goes through the shared folder unchanged`() {
        val command = FrameCommand.LeaveNote(LinkLayout.newId(), "One\nTwo")
        val text = LinkJson.encode(FrameCommand.serializer(), command)
        assertTrue("\"leave-note\"" in text)
        assertEquals(command, LinkJson.decode(FrameCommand.serializer(), text))
        // It does not lose its meaning with time, and everybody may send one
        assertEquals(null, command.validity)
        assertEquals(false, command.needsManager)
    }
}
