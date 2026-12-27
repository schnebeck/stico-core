// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.link

import de.schnebeck.photoframe.domain.info.TextSanitizer

/** Limits of the notes, the same ones on the frame and on the phones. */
object NoteText {
    const val MAX_LENGTH = 300
    const val MAX_LINES = 10

    /** Unread notes of one client. More would hide each other instead of being read. */
    const val MAX_UNREAD = 10

    /** Empty if nothing readable is left. */
    fun clean(text: String): String = TextSanitizer.multiLine(text, MAX_LENGTH, MAX_LINES)
}
