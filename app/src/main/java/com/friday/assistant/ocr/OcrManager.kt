package com.friday.assistant.ocr

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.media.projection.VirtualDisplay
import android.util.DisplayMetrics
import android.view.WindowManager
import java.io.File
import java.io.FileOutputStream

/**
 * OcrManager — captures the current screen via MediaProjection (explicit
 * user consent at call time) into a PNG the Gemini engine can read.
 * Never silently captures. Protected/secure windows are not read.
 */
class OcrManager(private val context: Context) {

    private var projection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null

    private fun mpm() = context.getSystemService(MediaProjectionManager::class.java)

    /** Intent the app should launch to ask the user for capture permission. */
    fun startProjectionPermission() = mpm().createScreenCaptureIntent()

    /** Called when the user granted capture; stores the projection. */
    fun onPermissionGranted(resultCode: Int, data: Intent) {
        projection = mpm().getMediaProjection(resultCode, data)
        com.friday.assistant.core.PermissionManager.saveProjectionPermission(context, data)
    }

    /** Capture the current screen to a PNG file. Returns the path or null. */
    fun capture(): String? {
        val proj = projection ?: return null
        return try {
            val metrics = DisplayMetrics()
            (context.getSystemService(DisplayManager::class.java)).getRealMetrics(metrics)
            val width = metrics.widthPixels
            val height = metrics.heightPixels

            val reader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2)
            virtualDisplay = proj.createVirtualDisplay(
                "friday_capture", width, height, metrics.densityDpi,
                WindowManager.DEFAULT_DISPLAY, reader, null, null
            )

            val image = reader.acquireLatestImage() ?: return null
            val buffer = image.planes[0].buffer
            val rgba = ByteArray(buffer.remaining())
            buffer.get(rgba)
            image.close()
            reader.close()
            virtualDisplay?.release()
            virtualDisplay = null

            // ImageReader returns RGBA; an ARGB_8888 bitmap buffer is stored
            // as [A][R][G][B] per pixel, so reorder the channels.
            val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val out = java.nio.ByteBuffer.wrap(ByteArray(width * height * 4))
            for (i in 0 until width * height) {
                val r = rgba[i * 4]
                val g = rgba[i * 4 + 1]
                val b = rgba[i * 4 + 2]
                val a = rgba[i * 4 + 3]
                out.put((i * 4), a).put((i * 4 + 1), r).put((i * 4 + 2), g).put((i * 4 + 3), b)
            }
            out.position(0)
            bmp.copyPixelsFromBuffer(out)

            val file = File(context.filesDir, "friday_capture_${System.currentTimeMillis()}.png")
            FileOutputStream(file).use { fos ->
                bmp.compress(Bitmap.CompressFormat.PNG, 100, fos)
            }
            file.absolutePath
        } catch (e: Exception) {
            null
        }
    }

    fun release() {
        virtualDisplay?.release()
        projection?.stop()
    }
}
