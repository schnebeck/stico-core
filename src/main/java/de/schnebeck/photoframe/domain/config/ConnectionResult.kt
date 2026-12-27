// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.domain.config

/** Outcome of the connection test against the Nextcloud. */
sealed interface ConnectionResult {
    data object Ok : ConnectionResult

    data class Failed(val error: ConnectionError, val detail: String? = null) : ConnectionResult
}

enum class ConnectionError {
    UNAUTHORIZED,
    FOLDER_NOT_FOUND,
    UNREACHABLE,
    CERTIFICATE,
    SERVER,
}
