// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.ui.about

import androidx.annotation.RawRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mikepenz.aboutlibraries.Libs
import com.mikepenz.aboutlibraries.entity.Library
import com.mikepenz.aboutlibraries.util.withJson
import de.schnebeck.photoframe.core.R
import de.schnebeck.photoframe.ui.settings.rows.ActionRow
import de.schnebeck.photoframe.ui.settings.rows.GroupTitle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Entry of the apps themselves in the folder "aboutlibraries". */
private const val OWN_ENTRY = "de.schnebeck.photoframe:stico"
private val PagePadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 24.dp)
private val ParagraphSpacing = 10.dp

/** The libraries of the app; a tap shows the licence of one. */
@Composable
fun LicencesDialog(@RawRes list: Int, onClose: () -> Unit) {
    val context = LocalContext.current
    val libraries by produceState(emptyList<Library>(), list) {
        value = withContext(Dispatchers.IO) {
            Libs.Builder().withJson(context, list).build().libraries
                .sortedWith(compareBy({ it.uniqueId != OWN_ENTRY }, { it.name.lowercase() }))
        }
    }
    var shown by remember { mutableStateOf<Library?>(null) }
    val library = shown
    PageDialog(
        title = library?.name ?: stringResource(R.string.about_licences),
        onClose = { if (library == null) onClose() else shown = null },
    ) {
        if (library == null) {
            LibraryList(libraries) { shown = it }
        } else {
            LicenceTexts(library)
        }
    }
}

@Composable
private fun LibraryList(libraries: List<Library>, onShow: (Library) -> Unit) {
    LazyColumn(contentPadding = PagePadding) {
        items(libraries, key = { it.uniqueId }) { library ->
            val licences = library.licenses.joinToString { it.spdxId ?: it.name }
            ActionRow(library.name, listOfNotNull(library.artifactVersion, licences).joinToString(", ")) {
                onShow(library)
            }
        }
    }
}

@Composable
private fun LicenceTexts(library: Library) {
    val parts = remember(library) {
        library.licenses.map { it.name to LicenceText.paragraphs(it.licenseContent ?: it.url.orEmpty()) }
    }
    LazyColumn(contentPadding = PagePadding, verticalArrangement = Arrangement.spacedBy(ParagraphSpacing)) {
        parts.forEach { (name, paragraphs) ->
            item { GroupTitle(name) }
            items(paragraphs) { Text(it, style = MaterialTheme.typography.bodyMedium) }
        }
    }
}
