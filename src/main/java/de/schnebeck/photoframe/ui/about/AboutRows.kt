// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.ui.about

import androidx.annotation.RawRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import de.schnebeck.photoframe.core.R
import de.schnebeck.photoframe.ui.settings.rows.ActionRow
import de.schnebeck.photoframe.ui.settings.rows.InfoRow

/** What an app tells about itself. */
data class AboutApp(
    val name: String,
    val version: String,
    /** Address of the source code. */
    val source: String,
    /** List of the libraries and their licences, which the build collects. */
    @param:RawRes val libraries: Int,
)

/** Version, licence and privacy. A device that may leave the app opens an address with [onLink]. */
@Composable
fun AboutRows(app: AboutApp, onLink: ((String) -> Unit)? = null) {
    var isListOpen by remember { mutableStateOf(false) }
    var isPolicyOpen by remember { mutableStateOf(false) }
    val address = app.source.removePrefix("https://")
    InfoRow(app.name, stringResource(R.string.about_version, app.version))
    InfoRow(stringResource(R.string.about_free), stringResource(R.string.about_free_text))
    ActionRow(
        title = stringResource(R.string.about_privacy),
        hint = stringResource(R.string.about_privacy_hint),
    ) { isPolicyOpen = true }
    if (onLink == null) {
        InfoRow(stringResource(R.string.about_source), address)
    } else {
        ActionRow(stringResource(R.string.about_source), address) { onLink(app.source) }
    }
    ActionRow(
        title = stringResource(R.string.about_licences),
        hint = stringResource(R.string.about_licences_hint),
    ) { isListOpen = true }
    if (isPolicyOpen) {
        PrivacyDialog { isPolicyOpen = false }
    }
    if (isListOpen) {
        LicencesDialog(app.libraries) { isListOpen = false }
    }
}
