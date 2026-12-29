// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.ui.about

import android.content.res.AssetManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import de.schnebeck.photoframe.core.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val BULLET = "\u2022"
private val PagePadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 24.dp)
private val PartSpacing = 10.dp
private val HeadingSpace = 12.dp

/** The privacy policy, which comes with the app and therefore needs no connection. */
@Composable
fun PrivacyDialog(onClose: () -> Unit) {
    val assets = LocalContext.current.assets
    val file = stringResource(R.string.about_privacy_file)
    val parts by produceState(emptyList<PolicyPart>(), file) {
        value = withContext(Dispatchers.IO) { PolicyText.parse(assets.readText(file)) }
    }
    PageDialog(stringResource(R.string.about_privacy), onClose) {
        LazyColumn(contentPadding = PagePadding, verticalArrangement = Arrangement.spacedBy(PartSpacing)) {
            items(parts) { PartView(it) }
        }
    }
}

private fun AssetManager.readText(name: String): String = open(name).use { it.reader().readText() }

@Composable
private fun PartView(part: PolicyPart) {
    val type = MaterialTheme.typography
    when (part) {
        is PolicyPart.Title -> Line(part.text, type.titleLarge)
        is PolicyPart.Heading -> Line(part.text, type.titleMedium, Modifier.padding(top = HeadingSpace))
        is PolicyPart.Paragraph -> Line(part.text)
        is PolicyPart.Point -> Row(horizontalArrangement = Arrangement.spacedBy(PartSpacing)) {
            Line(BULLET)
            Line(part.text)
        }
        is PolicyPart.Entry -> Column {
            Line(part.name, type.titleSmall)
            part.details.forEach { (head, text) -> Line("$head: $text") }
        }
    }
}

@Composable
private fun Line(text: String, style: TextStyle = MaterialTheme.typography.bodyLarge, modifier: Modifier = Modifier) {
    Text(remember(text) { PolicyStyle.format(text) }, modifier, style = style)
}
