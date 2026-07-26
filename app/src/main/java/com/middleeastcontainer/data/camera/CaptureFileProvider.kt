package com.middleeastcontainer.data.camera

import android.content.Context
import androidx.core.content.FileProvider
import com.middleeastcontainer.core.common.Constants
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/** Creates a capture target file and a shareable content Uri for the camera intent. */
@Singleton
class CaptureFileProvider @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val captureDir: File
        get() = File(context.getExternalFilesDir(null), "captures").apply { mkdirs() }

    fun newCaptureFile(): File = File(captureDir, "capture_${System.currentTimeMillis()}.jpg")

    fun uriFor(file: File) =
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

    @Suppress("unused") val root: String = Constants.IMAGE_ROOT_DIR
}
