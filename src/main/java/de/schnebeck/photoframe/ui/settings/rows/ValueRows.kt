// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.ui.settings.rows

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlin.math.roundToInt

/** Slider over a list of values; the choice is stored when the finger lifts. */
@Composable
fun <T> SliderRow(
    title: String,
    values: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    hint: String? = null,
    onChange: (T) -> Unit,
) {
    val selectedIndex = values.indexOf(selected).coerceAtLeast(0)
    var position by remember(selectedIndex) { mutableFloatStateOf(selectedIndex.toFloat()) }
    val current = values[position.roundToInt().coerceIn(values.indices)]
    Column(Modifier.fillMaxWidth().padding(vertical = SettingsRowPadding)) {
        Row(horizontalArrangement = Arrangement.spacedBy(SettingsRowPadding * 2)) {
            RowLabel(title, hint, Modifier.weight(1f))
            Text(
                text = label(current),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleMedium,
            )
        }
        Slider(
            value = position,
            onValueChange = { position = it },
            modifier = Modifier.semantics { contentDescription = title },
            onValueChangeFinished = { onChange(values[position.roundToInt()]) },
            valueRange = 0f..values.lastIndex.toFloat(),
            steps = (values.size - 2).coerceAtLeast(0),
        )
    }
}

/** Choice of one out of a few named options. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> ChoiceRow(
    title: String,
    options: List<Pair<T, String>>,
    selected: T,
    hint: String? = null,
    onChange: (T) -> Unit,
) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = SettingsRowPadding),
        verticalArrangement = Arrangement.spacedBy(SettingsColumnSpacing),
    ) {
        RowLabel(title, hint)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(SettingsColumnSpacing)) {
            options.forEach { (option, name) ->
                FilterChip(
                    selected = option == selected,
                    onClick = { onChange(option) },
                    label = { Text(name) },
                )
            }
        }
    }
}
