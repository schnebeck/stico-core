// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.ui.settings.rows

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import de.schnebeck.photoframe.core.R

/** Text setting with a save button. [onSave] returns the reason if it refuses the text. */
@Composable
fun TextRow(
    title: String,
    value: String,
    hint: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isSingleLine: Boolean = true,
    onSave: (String) -> String?,
) {
    var text by remember(value) { mutableStateOf(value) }
    var problem by remember(value) { mutableStateOf<String?>(null) }
    val focus = LocalFocusManager.current
    val save = {
        problem = onSave(text)
        if (problem == null) {
            focus.clearFocus()
        }
    }
    Row(
        Modifier.fillMaxWidth().padding(vertical = SettingsRowPadding),
        horizontalArrangement = Arrangement.spacedBy(SettingsColumnSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedTextField(
            value = text,
            onValueChange = {
                text = it
                problem = null
            },
            modifier = Modifier.weight(1f),
            label = { Text(title) },
            supportingText = { Text(problem ?: hint) },
            isError = problem != null,
            singleLine = isSingleLine,
            keyboardOptions = KeyboardOptions(
                autoCorrectEnabled = false,
                keyboardType = keyboardType,
                imeAction = if (isSingleLine) ImeAction.Done else ImeAction.Default,
            ),
            keyboardActions = KeyboardActions(onDone = { save() }),
        )
        TextButton(onClick = save, enabled = text != value) { Text(stringResource(R.string.action_save)) }
    }
}
