// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.link

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class FrameStateTest {
    private val state = FrameState("Frame", "Anna", ClientRole.PARTICIPANT, looksEveryMinutes = 30)

    private fun read(fields: String): FrameState? = LinkJson.decode(
        FrameState.serializer(),
        """{"frame":"Frame","client":"Anna","role":"PARTICIPANT","looksEveryMinutes":30$fields}""",
    )

    @Test
    fun `the reason for missing reports goes through the shared folder`() {
        val mute = state.copy(reportGap = ReportGap.MUTE)
        val text = LinkJson.encode(FrameState.serializer(), mute)
        assertTrue("\"reportGap\":\"mute\"" in text)
        assertEquals(mute, LinkJson.decode(FrameState.serializer(), text))
    }

    @Test
    fun `apps of different versions understand each other`() {
        assertEquals(state, read(""))
        assertEquals(state, read(""","reportGap":"a reason of a later version""""))
        assertEquals(state, read(""","somethingUnknown":{"a":1}"""))
        assertEquals(state, read(""","display":"a mode of a later version""""))
        assertEquals(state.copy(display = DisplayMode.DARK), read(""","display":"dark""""))
    }

    @Test
    fun `a frame that does not mention hearts and repeated notes offers neither`() {
        assertTrue(state.favorites.isEmpty())
        assertFalse(state.repeatsNotes)
        val offered = state.copy(favorites = listOf("a.jpg"), repeatsNotes = true)
        val text = LinkJson.encode(FrameState.serializer(), offered)
        assertEquals(offered, LinkJson.decode(FrameState.serializer(), text))
        val command = FrameCommand.ShowNote("1")
        assertEquals("""{"type":"show-note","id":"1"}""", LinkJson.encode(FrameCommand.serializer(), command))
    }

    @Test
    fun `an unknown command is recognised as such`() {
        val serializer = FrameCommand.serializer()
        assertEquals(FrameCommand.Greet, LinkJson.decode(serializer, """{"type":"greet"}"""))
        assertEquals("""{"type":"greet"}""", LinkJson.encode(serializer, FrameCommand.Greet))
        // The frame answers this with a failure, which is still a sign of life
        assertNull(LinkJson.decode(serializer, """{"type":"a command of a later version"}"""))
    }
}
