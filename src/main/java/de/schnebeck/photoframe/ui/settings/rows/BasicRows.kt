// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.ui.settings.rows

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

val SettingsRowPadding = 10.dp
val SettingsColumnSpacing = 8.dp
private val MinimumRowHeight = 56.dp
private const val DISABLED_ALPHA = 0.45f

/** Title of a group inside a settings page. */
@Composable
fun GroupTitle(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(top = SettingsRowPadding * 2, bottom = SettingsRowPadding / 2),
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.titleSmall,
    )
}

/** Name of a setting with an optional line of explanation. */
@Composable
fun RowLabel(title: String, hint: String?, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        if (hint != null) {
            Text(
                text = hint,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
fun SwitchRow(
    title: String,
    isChecked: Boolean,
    hint: String? = null,
    isEnabled: Boolean = true,
    onChange: (Boolean) -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = MinimumRowHeight)
            .toggleable(isChecked, isEnabled, Role.Switch, onValueChange = onChange)
            .alpha(if (isEnabled) 1f else DISABLED_ALPHA)
            .padding(vertical = SettingsRowPadding),
        horizontalArrangement = Arrangement.spacedBy(SettingsRowPadding * 2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RowLabel(title, hint, Modifier.weight(1f))
        Switch(checked = isChecked, onCheckedChange = null, enabled = isEnabled)
    }
}

/** Row that opens or starts something; [value] stands at its end. */
@Composable
fun ActionRow(title: String, hint: String? = null, value: String? = null, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = MinimumRowHeight)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = SettingsRowPadding),
        horizontalArrangement = Arrangement.spacedBy(SettingsRowPadding * 2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RowLabel(title, hint, Modifier.weight(1f))
        if (value != null) {
            Text(value, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
fun InfoRow(title: String, text: String) {
    RowLabel(title, text, Modifier.fillMaxWidth().padding(vertical = SettingsRowPadding))
}
