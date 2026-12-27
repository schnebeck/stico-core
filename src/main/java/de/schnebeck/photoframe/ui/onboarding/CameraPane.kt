// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.ui.onboarding

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import de.schnebeck.photoframe.core.R

private val PaneShape = RoundedCornerShape(20.dp)
private val PaneBorder = 2.dp
private val PanePadding = 24.dp
private val PaneSpacing = 16.dp

/** Frame around the camera picture; asks for the camera permission first. */
@Composable
fun CameraPane(isScanning: Boolean, onCode: (String) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var isGranted by remember {
        val state = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
        mutableStateOf(state == PackageManager.PERMISSION_GRANTED)
    }
    var isUsable by remember { mutableStateOf(true) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        isGranted = it
    }
    LaunchedEffect(Unit) {
        if (!isGranted) {
            launcher.launch(Manifest.permission.CAMERA)
        }
    }
    val borderColor = if (isScanning) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
    Box(
        modifier
            .clip(PaneShape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .border(PaneBorder, borderColor, PaneShape),
        contentAlignment = Alignment.Center,
    ) {
        when {
            !isGranted -> PermissionRequest { launcher.launch(Manifest.permission.CAMERA) }
            isUsable -> QrScanner(onCode, onUnavailable = { isUsable = false }, Modifier.fillMaxSize())
            else -> Text(
                text = stringResource(R.string.setup_camera_unusable),
                modifier = Modifier.padding(PanePadding),
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun PermissionRequest(onRequest: () -> Unit) {
    Column(
        Modifier.padding(PanePadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(PaneSpacing),
    ) {
        Text(stringResource(R.string.setup_camera_needed), textAlign = TextAlign.Center)
        Button(onClick = onRequest) { Text(stringResource(R.string.setup_camera_allow)) }
    }
}
