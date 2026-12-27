// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.link

import okio.ByteString.Companion.encodeUtf8
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class InvitationTest {
    private val invitation = Invitation(
        server = "https://cloud.example.com/nextcloud",
        token = "aB3dE5fG7hJ9kLm",
        password = LinkLayout.newPassword(),
        frame = "Living room \u2600",
    )

    @Test
    fun `the code is found inside a message`() {
        val message = "Hello!\nHere is the code: ${invitation.encode()}\nSee you soon."
        assertEquals(invitation, Invitation.find(message))
    }

    @Test
    fun `broken and unsafe codes are refused`() {
        val code = invitation.encode()
        assertNull(Invitation.find("no code at all"))
        assertNull(Invitation.find(code.dropLast(9)))
        assertNull(Invitation.find("PF1." + "[1]".encodeUtf8().base64Url()))
        assertNull(Invitation.find(invitation.copy(server = "http://cloud.example.com").encode()))
        assertNull(Invitation.find(invitation.copy(token = "../../other").encode()))
        assertNull(Invitation.find(invitation.copy(password = "").encode()))
    }

    @Test
    fun `the access data do not appear in logs`() {
        assertFalse(invitation.token in invitation.toString())
        assertFalse(invitation.password in invitation.toString())
    }

    @Test
    fun `ids differ and nothing else passes as an id`() {
        assertTrue(LinkLayout.isId(LinkLayout.newId()))
        assertFalse(LinkLayout.newId() == LinkLayout.newId())
        assertFalse(LinkLayout.isId(".."))
        assertFalse(LinkLayout.isId("0123456789abcdef/x"))
    }
}
