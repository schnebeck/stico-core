// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.link

import kotlinx.serialization.SerializationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okio.ByteString.Companion.decodeBase64
import okio.ByteString.Companion.encodeUtf8

/** What a client may do. The frame decides about it and checks every command against it. */
@Serializable
enum class ClientRole {
    /** Sends photos and shows these photos and the pages of the frame. */
    PARTICIPANT,

    /** Additionally sees all photos, changes settings and invites others. */
    MANAGER,
}

/**
 * Access of one client to its own folder in the Nextcloud, by a public link with a password. It
 * does not contain the account of the frame.
 */
@Serializable
data class Invitation(
    val server: String,
    val token: String,
    val password: String,
    /** Name of the frame, only for display. */
    val frame: String,
) {
    /** One word that survives a messenger and a QR code. */
    fun encode(): String = PREFIX + json.encodeToString(serializer(), this).encodeUtf8().base64Url().trimEnd('=')

    /** Leaves the access data out, so that they cannot end up in a log. */
    override fun toString(): String = "Invitation(server=$server, frame=$frame)"

    companion object {
        private const val PREFIX = "PF1."
        private const val MAX_CODE_LENGTH = 2_000
        private const val MAX_NAME_LENGTH = 60
        private val code = Regex("""PF1\.([A-Za-z0-9_-]{1,$MAX_CODE_LENGTH})""")
        private val secret = Regex("[A-Za-z0-9!]{8,64}")
        private val json = Json { ignoreUnknownKeys = true }

        /** Finds the invitation in [text], which can be a whole message; null if there is no valid one. */
        fun find(text: String): Invitation? {
            val packed = code.find(text)?.groupValues?.get(1) ?: return null
            val document = packed.decodeBase64()?.utf8() ?: return null
            val found = try {
                json.decodeFromString(serializer(), document)
            } catch (_: SerializationException) {
                return null
            }
            return found.copy(frame = found.frame.take(MAX_NAME_LENGTH)).takeIf { it.isValid() }
        }

        private fun Invitation.isValid(): Boolean =
            server.toHttpUrlOrNull()?.isHttps == true && secret.matches(token) && secret.matches(password)
    }
}
