package com.middleeastcontainer.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import timber.log.Timber
import java.io.File

/**
 * Permission-aware camera capture. Returns a `launch()` lambda that:
 *  1. ensures CAMERA permission (requesting it if needed),
 *  2. creates a capture target via [newTarget],
 *  3. fires ACTION_IMAGE_CAPTURE, and
 *  4. calls [onCaptured] with the file when a photo is taken.
 *
 * [onUnavailable] fires when the device has no camera app (common on emulators
 * and online device farms) or permission was denied — without this the launch
 * would throw ActivityNotFoundException and crash the screen.
 */
@Composable
fun rememberCameraCapture(
    newTarget: () -> Pair<File, Uri>,
    onCaptured: (File) -> Unit,
    onUnavailable: (String) -> Unit = {},
): () -> Unit {
    val context = LocalContext.current
    val pendingFile = remember { mutableStateOf<File?>(null) }

    val takePicture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok) {
            pendingFile.value?.let(onCaptured)
        } else {
            Timber.d("Capture cancelled or produced no image")
        }
    }

    fun createAndLaunch() {
        try {
            val (file, uri) = newTarget()
            pendingFile.value = file
            takePicture.launch(uri)
        } catch (e: Exception) {
            // No camera app installed (typical on emulators / online device farms).
            Timber.w(e, "Camera unavailable")
            onUnavailable("No camera app is available on this device.")
        }
    }

    val requestPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) createAndLaunch() else onUnavailable("Camera permission is required to take photos.")
    }

    return {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) createAndLaunch() else requestPermission.launch(Manifest.permission.CAMERA)
    }
}
