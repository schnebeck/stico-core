// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.data.image

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorSpace
import android.graphics.Matrix
import android.os.Build
import androidx.exifinterface.media.ExifInterface
import java.io.File
import java.io.IOException

/** Turns pictures upright, brings them to a size and stores them as JPEG files. */
class ImageScaler(private val quality: Int = DEFAULT_QUALITY, private val maxEdge: () -> Int) {
    /** Returns null if [source] is not an image the device can decode. The caller recycles the result. */
    fun load(source: File, exif: ExifInterface?): Bitmap? = decode(source)?.let { transform(it, exif) }

    /** Brings a [picture] that is decoded already to the size. The caller recycles the result, not the original. */
    fun fit(picture: Bitmap): Bitmap = transform(picture, null)

    /** Decodes with a power-of-two reduction that stays at or above the wanted size. */
    private fun decode(source: File): Bitmap? {
        val options = BitmapFactory.Options()
        options.inJustDecodeBounds = true
        BitmapFactory.decodeFile(source.path, options)
        val longEdge = maxOf(options.outWidth, options.outHeight)
        if (longEdge <= 0) {
            return null
        }
        var sampleSize = 1
        while (longEdge / (sampleSize * 2) >= maxEdge()) {
            sampleSize *= 2
        }
        options.inJustDecodeBounds = false
        options.inSampleSize = sampleSize
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            options.inPreferredColorSpace = ColorSpace.get(ColorSpace.Named.SRGB)
        }
        return BitmapFactory.decodeFile(source.path, options)
    }

    /** Applies the remaining scale, the EXIF orientation and a black ground below transparency. */
    private fun transform(bitmap: Bitmap, exif: ExifInterface?): Bitmap {
        val scale = minOf(1f, maxEdge().toFloat() / maxOf(bitmap.width, bitmap.height))
        val matrix = Matrix()
        matrix.postScale(scale, scale)
        if (exif?.isFlipped == true) {
            matrix.postScale(-1f, 1f)
        }
        matrix.postRotate(exif?.rotationDegrees?.toFloat() ?: 0f)
        val upright = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        if (upright !== bitmap) {
            bitmap.recycle()
        }
        if (!upright.hasAlpha()) {
            return upright
        }
        val opaque = Bitmap.createBitmap(upright.width, upright.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(opaque)
        canvas.drawColor(Color.BLACK)
        canvas.drawBitmap(upright, 0f, 0f, null)
        upright.recycle()
        return opaque
    }

    /** Writes to a neighbouring file first, so that [target] is either complete or missing. */
    fun write(bitmap: Bitmap, target: File) {
        val partial = File(target.path + PARTIAL_SUFFIX)
        partial.outputStream().use { stream ->
            if (!bitmap.compress(Bitmap.CompressFormat.JPEG, quality, stream)) {
                throw IOException("Picture cannot be encoded")
            }
        }
        if (!partial.renameTo(target)) {
            throw IOException("Picture cannot be stored")
        }
    }

    private companion object {
        const val DEFAULT_QUALITY = 90
        const val PARTIAL_SUFFIX = ".part"
    }
}
