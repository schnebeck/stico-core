// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.ui.onboarding

import android.content.Context
import android.util.Log
import android.util.Size
import androidx.camera.core.CameraInfoUnavailableException
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.InitializationException
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.util.concurrent.Executors
import kotlinx.coroutines.awaitCancellation

private const val TAG = "QrScanner"
private const val ANALYSIS_WIDTH = 1_280
private const val ANALYSIS_HEIGHT = 960

/** Camera preview that reports every QR code it recognises, or that there is no usable camera. */
@Composable
fun QrScanner(onCode: (String) -> Unit, onUnavailable: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnCode by rememberUpdatedState(onCode)
    val currentOnUnavailable by rememberUpdatedState(onUnavailable)
    val previewView = remember {
        PreviewView(context).apply {
            // A texture view respects the rounded corners of the surrounding layout
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }
    LaunchedEffect(lifecycleOwner) {
        val provider = openCamera(context)
        val selector = provider?.let(::findCamera)
        if (provider == null || selector == null) {
            currentOnUnavailable()
        } else {
            runCamera(context, provider, selector, lifecycleOwner, previewView) { currentOnCode(it) }
        }
    }
    AndroidView(factory = { previewView }, modifier = modifier)
}

/**
 * A setup code has many small modules, so the analysis takes the largest size up to the limit.
 * Beside a preview, the camera only offers sizes up to that of the display. The order by area
 * therefore reaches 1280 x 720 on small displays before it falls back to 640 x 480.
 *
 * Preview and analysis share this choice. With the same size they also have the same field of view,
 * so that a code that is complete in the preview is complete for the analysis.
 */
private val cameraResolution = ResolutionSelector.Builder()
    .setResolutionStrategy(
        ResolutionStrategy(
            Size(ANALYSIS_WIDTH, ANALYSIS_HEIGHT),
            ResolutionStrategy.FALLBACK_RULE_CLOSEST_LOWER_THEN_HIGHER,
        ),
    )
    .setResolutionFilter { sizes, _ ->
        val (fitting, larger) = sizes.partition { it.area <= ANALYSIS_WIDTH * ANALYSIS_HEIGHT }
        fitting.sortedByDescending { it.area } + larger.sortedBy { it.area }
    }
    .build()

private val Size.area: Int
    get() = width * height

/** Null if the camera service of the device does not start. */
private suspend fun openCamera(context: Context): ProcessCameraProvider? = try {
    ProcessCameraProvider.awaitInstance(context)
} catch (e: InitializationException) {
    Log.w(TAG, "The camera does not start", e)
    null
}

private fun findCamera(provider: ProcessCameraProvider): CameraSelector? = try {
    listOf(CameraSelector.DEFAULT_BACK_CAMERA, CameraSelector.DEFAULT_FRONT_CAMERA)
        .firstOrNull { provider.hasCamera(it) }
} catch (e: CameraInfoUnavailableException) {
    Log.w(TAG, "No information about the cameras", e)
    null
}

/** Binds preview and analysis to the camera until the calling coroutine is cancelled. */
private suspend fun runCamera(
    context: Context,
    provider: ProcessCameraProvider,
    selector: CameraSelector,
    lifecycleOwner: LifecycleOwner,
    previewView: PreviewView,
    onCode: (String) -> Unit,
) {
    val analysisExecutor = Executors.newSingleThreadExecutor()
    val mainExecutor = ContextCompat.getMainExecutor(context)
    val preview = Preview.Builder()
        .setResolutionSelector(cameraResolution)
        .build()
    preview.surfaceProvider = previewView.surfaceProvider
    val analysis = ImageAnalysis.Builder()
        .setResolutionSelector(cameraResolution)
        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
        .build()
    analysis.setAnalyzer(analysisExecutor, QrCodeAnalyzer { code -> mainExecutor.execute { onCode(code) } })
    try {
        provider.bindToLifecycle(lifecycleOwner, selector, preview, analysis)
        awaitCancellation()
    } finally {
        analysis.clearAnalyzer()
        provider.unbindAll()
        analysisExecutor.shutdown()
    }
}
