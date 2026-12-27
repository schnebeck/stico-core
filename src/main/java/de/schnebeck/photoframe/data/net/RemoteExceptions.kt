// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.data.net

import de.schnebeck.photoframe.domain.config.ConnectionError
import java.io.IOException
import java.net.HttpURLConnection
import javax.net.ssl.SSLException
import okhttp3.Response

/** An answer other than success. */
class HttpStatusException(val code: Int) : IOException("HTTP $code")

/** An answer whose content does not have the expected form. */
class MalformedResponseException(message: String) : IOException(message)

fun Response.requireSuccess(): Response {
    if (!isSuccessful) {
        throw HttpStatusException(code)
    }
    return this
}

/** Sorts a failed request into the groups the user can act on. */
fun IOException.toConnectionError(): ConnectionError = when (this) {
    is HttpStatusException -> when (code) {
        HttpURLConnection.HTTP_UNAUTHORIZED, HttpURLConnection.HTTP_FORBIDDEN -> ConnectionError.UNAUTHORIZED
        HttpURLConnection.HTTP_NOT_FOUND -> ConnectionError.FOLDER_NOT_FOUND
        else -> ConnectionError.SERVER
    }
    is MalformedResponseException, is PayloadTooLargeException -> ConnectionError.SERVER
    is SSLException -> ConnectionError.CERTIFICATE
    else -> ConnectionError.UNREACHABLE
}
