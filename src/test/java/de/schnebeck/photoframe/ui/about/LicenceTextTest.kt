// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.ui.about

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class LicenceTextTest {
    @Test
    fun `lines of a paragraph are joined`() {
        val text = "Everyone is permitted\r\n   to copy.\r\n\r\n  \r\n\r\nThere is\n no warranty.\n"
        assertEquals(listOf("Everyone is permitted to copy.", "There is no warranty."), LicenceText.paragraphs(text))
    }

    @Test
    fun `a text without content has no paragraph`() {
        assertEquals(emptyList<String>(), LicenceText.paragraphs(" \n\n "))
    }
}
