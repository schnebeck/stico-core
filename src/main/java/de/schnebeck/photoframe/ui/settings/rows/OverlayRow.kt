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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import de.schnebeck.photoframe.core.R
import de.schnebeck.photoframe.domain.model.OverlayPlacement
import de.schnebeck.photoframe.domain.model.OverlayPosition

private const val GRID_COLUMNS = 3
private const val DISABLED_ALPHA = 0.35f
private val CellWidth = 38.dp
private val CellHeight = 25.dp
private val CellGap = 3.dp
private val CellShape = RoundedCornerShape(4.dp)
private val GridShape = RoundedCornerShape(8.dp)
private val GridBorder = 1.dp

/** Switch of an overlay with a small display on which its place is chosen. */
@Composable
fun OverlayRow(
    title: String,
    hint: String,
    placement: OverlayPlacement,
    hasPosition: Boolean,
    onChange: (OverlayPlacement) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = SettingsRowPadding),
        horizontalArrangement = Arrangement.spacedBy(SettingsRowPadding * 2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RowLabel(title, hint, Modifier.weight(1f))
        if (hasPosition) {
            PositionGrid(placement, title) { onChange(placement.copy(position = it)) }
        }
        Switch(
            checked = placement.enabled,
            onCheckedChange = { onChange(placement.copy(enabled = it)) },
            modifier = Modifier.semantics { contentDescription = title },
        )
    }
}

@Composable
private fun PositionGrid(placement: OverlayPlacement, title: String, onSelect: (OverlayPosition) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier
            .alpha(if (placement.enabled) 1f else DISABLED_ALPHA)
            .border(GridBorder, colors.outline, GridShape)
            .padding(CellGap),
        verticalArrangement = Arrangement.spacedBy(CellGap),
    ) {
        OverlayPosition.entries.chunked(GRID_COLUMNS).forEachIndexed { row, positions ->
            Row(horizontalArrangement = Arrangement.spacedBy(CellGap)) {
                positions.forEachIndexed { column, position ->
                    val isSelected = position == placement.position
                    val name = stringResource(R.string.overlay_position, title, row + 1, column + 1)
                    Box(
                        Modifier
                            .size(CellWidth, CellHeight)
                            .background(if (isSelected) colors.primary else colors.surfaceContainerHigh, CellShape)
                            .selectable(isSelected, placement.enabled, Role.RadioButton) { onSelect(position) }
                            .semantics { contentDescription = name },
                    )
                }
            }
        }
    }
}
