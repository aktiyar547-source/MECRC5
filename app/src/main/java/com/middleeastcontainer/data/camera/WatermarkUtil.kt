package com.middleeastcontainer.data.camera

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.media.ExifInterface
import com.middleeastcontainer.core.common.Clock
import com.middleeastcontainer.core.common.DateFormats
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

/**
 * Reproduces the legacy capture post-processing: EXIF-orient the photo, then burn a
 * red timestamp (yyyy-MM-dd HH:mm:ss) into the bottom-right corner, and save as JPEG.
 * Downsampling mirrors the legacy inSampleSize used on the single-side path.
 */
class WatermarkUtil @Inject constructor(private val clock: Clock) {

    /** Processes [source] in place (overwrites) and returns the same file. */
    fun applyTimestampWatermark(source: File, sampleSize: Int = 4): File {
        val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        var bitmap = BitmapFactory.decodeFile(source.path, opts) ?: return source
        bitmap = orientToExif(bitmap, source.path)

        val mutable = bitmap.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(mutable)
        val paint = Paint().apply {
            color = Color.RED
            textSize = 15f
            isAntiAlias = true
        }
        val stamp = DateFormats.timestamp(clock.now())
        canvas.drawText(stamp, (mutable.width - 150).toFloat(), (mutable.height - 20).toFloat(), paint)

        // Stored as JPEG: a fraction of PNG's size on the device, and the same
        format that is uploaded, so no re-encoding between formats is needed.
        FileOutputStream(source).use {
            mutable.compress(Bitmap.CompressFormat.JPEG, STORAGE_JPEG_QUALITY, it)
        }
        return source
    }

    private companion object {
        /** High quality for the on-device record; upload re-encodes smaller. */
        const val STORAGE_JPEG_QUALITY = 90
    }

    private fun orientToExif(bitmap: Bitmap, path: String): Bitmap {
        val rotate = when (ExifInterface(path).getAttributeInt(
            ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL
        )) {
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
        if (rotate == 0f) return bitmap
        val m = Matrix().apply { preRotate(rotate) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, m, false)
    }
}
