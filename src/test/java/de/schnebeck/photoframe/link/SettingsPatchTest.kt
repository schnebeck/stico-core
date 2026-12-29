// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.link

import de.schnebeck.photoframe.domain.model.FrameSettings
import de.schnebeck.photoframe.domain.model.SlideshowSettings
import de.schnebeck.photoframe.domain.model.TransitionStyle
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class SettingsPatchTest {
    private val base = FrameSettings()

    private fun FrameSettings.slideshow(change: SlideshowSettings.() -> SlideshowSettings) =
        copy(slideshow = slideshow.change())

    @Test
    fun `only changed fields travel and others survive`() {
        val patch = SettingsPatch.between(base, base.slideshow { copy(displaySeconds = 60) })
        assertEquals("""{"slideshow":{"displaySeconds":60}}""", patch.toString())
        val meanwhile = base.slideshow { copy(transition = TransitionStyle.DIP_TO_BLACK) }
        val result = SettingsPatch.apply(patch, meanwhile)
        assertEquals(meanwhile.slideshow { copy(displaySeconds = 60) }, result)
        assertTrue(SettingsPatch.between(base, base).isEmpty())
    }

    @Test
    fun `a folder can be chosen and given up`() {
        val chosen = base.slideshow { copy(activeFolder = "/Photos") }
        assertEquals(chosen, SettingsPatch.apply(SettingsPatch.between(base, chosen), base))
        assertEquals(base, SettingsPatch.apply(SettingsPatch.between(chosen, base), chosen))
    }

    @Test
    fun `later changes win when patches are joined`() {
        val first = SettingsPatch.between(base, base.slideshow { copy(displaySeconds = 60, shuffle = false) })
        val second = SettingsPatch.between(base, base.slideshow { copy(displaySeconds = 90) })
        val result = SettingsPatch.apply(SettingsPatch.merge(first, second), base)
        assertEquals(base.slideshow { copy(displaySeconds = 90, shuffle = false) }, result)
    }

    @Test
    fun `values out of range and rights of the device are not taken over`() {
        val patch = SettingsPatch.between(
            base,
            base.slideshow { copy(displaySeconds = 100_000) }.copy(keepInFront = false, autostart = false),
        )
        val result = SettingsPatch.apply(patch, base)
        assertEquals(base.slideshow { copy(displaySeconds = 300) }, result)
        assertNull(SettingsPatch.apply(JsonObject(mapOf("slideshow" to JsonPrimitive("x"))), base))
    }

    @Test
    fun `commands keep their kind in the file`() {
        val command: FrameCommand = FrameCommand.UseFolder("/Photos/Summer", isUsed = true, withSubfolders = true)
        val text = LinkJson.encode(FrameCommand.serializer(), command)
        assertEquals("""{"type":"use-folder","path":"/Photos/Summer","isUsed":true,"withSubfolders":true}""", text)
        assertEquals(command, LinkJson.decode(FrameCommand.serializer(), text))
        assertNull(LinkJson.decode(FrameCommand.serializer(), """{"type":"format-disk"}"""))
        assertNull(LinkJson.decode(FrameCommand.serializer(), "no document"))
    }

    @Test
    fun `a command without a word about subfolders leaves them as they are`() {
        val text = """{"type":"use-folder","path":"/Photos","isUsed":true}"""
        assertEquals(FrameCommand.UseFolder("/Photos", isUsed = true), LinkJson.decode(FrameCommand.serializer(), text))
    }
}
