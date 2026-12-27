// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.ui.theme

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

/** Colours of the frame: a dark room with the warm tone of a wooden frame as the accent. */
object FrameColors {
    val Brass = Color(0xFFE6B566)
    val OnBrass = Color(0xFF2B1D00)
    val BrassDim = Color(0xFF4A3A1C)
    val OnBrassDim = Color(0xFFF6DFB4)
    val Moss = Color(0xFF9DC3B2)
    val Night = Color(0xFF0E1214)
    val Panel = Color(0xFF171D21)
    val PanelHigh = Color(0xFF222A2F)
    val Paper = Color(0xFFECE7DE)
    val CalendarPaper = Color(0xFFF7F2E8)
    val PaperDim = Color(0xFFB4B2AB)
    val Outline = Color(0xFF5A6368)
    val Alert = Color(0xFFFFB4A4)
    val AlertPanel = Color(0xFF4B1F17)
    val Scrim = Color(0xF0000000)
    val PlateScrim = Color(0x59000000)
    val TextShadow = Color(0xCC000000)

    /** Text marker, where its two passes overlap, and the ink of the texts on it. */
    val Marker = Color(0xFFFFE95E)
    val MarkerOverlap = Color(0xFFFCDD45)
    val OnMarker = Color(0xFF2B2622)
    val OnMarkerRed = Color(0xFF7E130D)
}

private val frameColorScheme = darkColorScheme(
    primary = FrameColors.Brass,
    onPrimary = FrameColors.OnBrass,
    primaryContainer = FrameColors.BrassDim,
    onPrimaryContainer = FrameColors.OnBrassDim,
    secondary = FrameColors.Moss,
    onSecondary = FrameColors.Night,
    secondaryContainer = FrameColors.BrassDim,
    onSecondaryContainer = FrameColors.OnBrassDim,
    tertiary = FrameColors.Moss,
    onTertiary = FrameColors.Night,
    background = FrameColors.Night,
    onBackground = FrameColors.Paper,
    surface = FrameColors.Night,
    onSurface = FrameColors.Paper,
    surfaceVariant = FrameColors.PanelHigh,
    onSurfaceVariant = FrameColors.PaperDim,
    surfaceContainerLowest = FrameColors.Night,
    surfaceContainerLow = FrameColors.Panel,
    surfaceContainer = FrameColors.Panel,
    surfaceContainerHigh = FrameColors.PanelHigh,
    surfaceContainerHighest = FrameColors.PanelHigh,
    outline = FrameColors.Outline,
    outlineVariant = FrameColors.PanelHigh,
    error = FrameColors.Alert,
    errorContainer = FrameColors.AlertPanel,
    onErrorContainer = FrameColors.Alert,
)

@Composable
fun PhotoFrameTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = frameColorScheme) {
        // Screens draw their own ground instead of using a Surface, which would set this colour
        CompositionLocalProvider(LocalContentColor provides frameColorScheme.onBackground, content = content)
    }
}
