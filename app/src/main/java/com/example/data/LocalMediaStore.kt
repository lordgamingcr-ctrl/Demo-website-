package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import android.media.ExifInterface
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Offline, zero-permission media store for custom room and gallery photos selected
 * via the Android Photo Picker. Copies compressed JPEGs into app-internal storage
 * under filesDir/custom_images/ and references them with the "local_img:" prefix.
 */
object LocalMediaStore {
    const val LOCAL_IMAGE_PREFIX = "local_img:"
    private const val DIR_NAME = "custom_images"
    private const val MAX_DIMENSION_PX = 1280
    private const val JPEG_QUALITY = 84
    private val SAFE_FILE_NAME_REGEX = Regex("^[A-Za-z0-9._-]+$")

    fun isLocalImageRef(imageRef: String): Boolean {
        return imageRef.trim().startsWith(LOCAL_IMAGE_PREFIX)
    }

    fun formatDisplayLabel(imageRef: String): String {
        val trimmed = imageRef.trim()
        return if (isLocalImageRef(trimmed)) {
            "Custom Photo"
        } else {
            trimmed.removePrefix("img_").replace('_', ' ')
        }
    }

    fun resolveFile(context: Context, imageRef: String): File? {
        val trimmed = imageRef.trim()
        if (!trimmed.startsWith(LOCAL_IMAGE_PREFIX)) return null
        val fileName = trimmed.removePrefix(LOCAL_IMAGE_PREFIX).trim()
        if (fileName.isBlank() || fileName.contains("..") || !SAFE_FILE_NAME_REGEX.matches(fileName)) {
            return null
        }
        val dir = File(context.filesDir, DIR_NAME)
        val file = File(dir, fileName)
        return if (file.exists() && file.isFile && file.canonicalPath.startsWith(dir.canonicalPath)) {
            file
        } else {
            null
        }
    }

    /**
     * Imports a photo selected via Android Photo Picker into app-internal storage.
     * Downscales images larger than 1280px and respects EXIF orientation.
     * Returns a "local_img:<fileName>" reference key on success, or null on failure.
     */
    fun importPhotoFromUri(context: Context, uri: Uri): String? {
        return try {
            val resolver = context.contentResolver

            // 1. Read bounds only to compute safe sample size
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

            var sampleSize = 1
            val longestSide = max(bounds.outWidth, bounds.outHeight)
            while (longestSide / (sampleSize * 2) >= MAX_DIMENSION_PX) {
                sampleSize *= 2
            }

            // 2. Decode downsampled bitmap
            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val rawBitmap = resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return null

            // 3. Apply EXIF orientation if present
            val rotatedBitmap = applyExifRotationIfNeeded(context, uri, rawBitmap)

            // 4. Scale down cleanly if still larger than MAX_DIMENSION_PX
            val finalBitmap = scaleDownIfNeeded(rotatedBitmap)

            // 5. Save to internal storage atomically via temp file
            val dir = File(context.filesDir, DIR_NAME).apply { mkdirs() }
            val fileName = "custom_${UUID.randomUUID().toString().replace("-", "").take(16)}.jpg"
            val tempFile = File(dir, "$fileName.tmp")
            val destFile = File(dir, fileName)

            FileOutputStream(tempFile).use { out ->
                finalBitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
                out.flush()
            }

            if (finalBitmap !== rotatedBitmap) finalBitmap.recycle()
            if (rotatedBitmap !== rawBitmap) rotatedBitmap.recycle()
            rawBitmap.recycle()

            if (!tempFile.renameTo(destFile)) {
                tempFile.copyTo(destFile, overwrite = true)
                tempFile.delete()
            }

            "$LOCAL_IMAGE_PREFIX$fileName"
        } catch (_: Exception) {
            null
        }
    }

    private fun applyExifRotationIfNeeded(context: Context, uri: Uri, bitmap: Bitmap): Bitmap {
        return try {
            val orientation = context.contentResolver.openInputStream(uri)?.use { stream ->
                val exif = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    ExifInterface(stream)
                } else {
                    return bitmap
                }
                exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            } ?: ExifInterface.ORIENTATION_NORMAL

            val degrees = when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
            if (degrees == 0f) return bitmap

            val matrix = Matrix().apply { postRotate(degrees) }
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        } catch (_: Exception) {
            bitmap
        }
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap): Bitmap {
        val longest = max(bitmap.width, bitmap.height)
        if (longest <= MAX_DIMENSION_PX) return bitmap
        val ratio = MAX_DIMENSION_PX.toFloat() / longest.toFloat()
        val newW = (bitmap.width * ratio).roundToInt().coerceAtLeast(1)
        val newH = (bitmap.height * ratio).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, newW, newH, true)
    }
}
