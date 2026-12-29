// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.ui.common

import java.util.Locale
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class TextLocaleTest {
    private val austria = Locale.forLanguageTag("de-AT")

    @Test
    fun `a translated language keeps the habits of its region`() {
        assertEquals(austria, textLocale("de", listOf(austria)))
        assertEquals(Locale.UK, textLocale("en", listOf(Locale.UK)))
        assertEquals(Locale.US, textLocale("en", listOf(Locale.US, Locale.GERMANY)))
    }

    @Test
    fun `any other language gets English with the day first`() {
        assertEquals("en-001", textLocale("en", listOf(Locale.FRANCE)).toLanguageTag())
        assertEquals("en-001", textLocale("en", emptyList()).toLanguageTag())
    }

    @Test
    fun `the second choice of the device counts if the texts follow it`() {
        assertEquals(austria, textLocale("de", listOf(Locale.FRANCE, austria)))
        assertEquals(Locale.UK, textLocale("en", listOf(Locale.FRANCE, Locale.UK)))
    }

    @Test
    fun `German texts never come with foreign dates`() {
        assertEquals("de", textLocale("de", listOf(Locale.FRANCE)).toLanguageTag())
    }
}
