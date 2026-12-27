// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.link

import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json

/** Reads and writes the documents in the shared folders. */
object LinkJson {
    /** Unknown fields and choices of a newer version do not spoil the rest. */
    val format = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        encodeDefaults = true
    }

    fun <T> encode(serializer: KSerializer<T>, value: T): String = format.encodeToString(serializer, value)

    /** Null if [text] is not such a document. */
    fun <T> decode(serializer: KSerializer<T>, text: String): T? = try {
        format.decodeFromString(serializer, text)
    } catch (_: IllegalArgumentException) {
        null
    }
}
