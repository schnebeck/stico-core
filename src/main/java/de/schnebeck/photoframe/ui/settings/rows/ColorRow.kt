// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.ui.settings.rows

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import de.schnebeck.photoframe.core.R
import java.util.Locale

private const val OPAQUE = 0xFF000000
private const val HEX_DIGITS = 6
private const val HEX_RADIX = 16
private val SwatchSize = 44.dp
private val SwatchBorder = 1.dp
private val SelectedSwatchBorder = 3.dp

/** Black, greys, white and muted tones that do not compete with a photo. */
val BorderColors = listOf(
    0x000000, 0x1C1C1C, 0x3A3A3A, 0x7A7A7A, 0xF4F1EA, 0xFFFFFF,
    0x2B1D14, 0x4A2C2A, 0x23302A, 0x1D2B3A, 0x3B2F4A, 0xC8B79C,
)

/** Border colour from a palette or as a hexadecimal value. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ColorRow(title: String, color: Int, onChange: (Int) -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = SettingsRowPadding),
        verticalArrangement = Arrangement.spacedBy(SettingsColumnSpacing),
    ) {
        RowLabel(title, hint = null)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(SettingsColumnSpacing),
            verticalArrangement = Arrangement.spacedBy(SettingsColumnSpacing),
        ) {
            BorderColors.forEach { Swatch(it, isSelected = it == color) { onChange(it) } }
        }
    }
    val invalid = stringResource(R.string.color_hex_invalid)
    TextRow(
        title = stringResource(R.string.color_hex),
        value = formatHex(color),
        hint = stringResource(R.string.color_hex_example),
    ) { text ->
        val parsed = parseHex(text)
        parsed?.let(onChange)
        invalid.takeIf { parsed == null }
    }
}

@Composable
private fun Swatch(color: Int, isSelected: Boolean, onClick: () -> Unit) {
    val name = formatHex(color)
    val scheme = MaterialTheme.colorScheme
    Box(
        Modifier
            .size(SwatchSize)
            .clip(CircleShape)
            .background(Color(OPAQUE or color.toLong()))
            .border(
                width = if (isSelected) SelectedSwatchBorder else SwatchBorder,
                color = if (isSelected) scheme.primary else scheme.outline,
                shape = CircleShape,
            )
            .selectable(isSelected, role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = name },
    )
}

fun formatHex(color: Int): String = String.format(Locale.ROOT, "#%06X", color)

private fun parseHex(text: String): Int? =
    text.trim().removePrefix("#").takeIf { it.length == HEX_DIGITS }?.toIntOrNull(HEX_RADIX)?.takeIf { it >= 0 }
