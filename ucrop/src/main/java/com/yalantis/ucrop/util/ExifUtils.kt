package com.yalantis.ucrop.util

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.exifinterface.media.ExifInterface
import java.io.IOException

/**
 * Reads and copies EXIF data of images.
 */
internal object ExifUtils {
    private const val TAG = "ExifUtils"

    /** EXIF fields carried over from the original into the cropped image. */
    private val COPIED_ATTRIBUTES =
        arrayOf(
            ExifInterface.TAG_F_NUMBER,
            ExifInterface.TAG_DATETIME,
            ExifInterface.TAG_DATETIME_DIGITIZED,
            ExifInterface.TAG_EXPOSURE_TIME,
            ExifInterface.TAG_FLASH,
            ExifInterface.TAG_FOCAL_LENGTH,
            ExifInterface.TAG_GPS_ALTITUDE,
            ExifInterface.TAG_GPS_ALTITUDE_REF,
            ExifInterface.TAG_GPS_DATESTAMP,
            ExifInterface.TAG_GPS_LATITUDE,
            ExifInterface.TAG_GPS_LATITUDE_REF,
            ExifInterface.TAG_GPS_LONGITUDE,
            ExifInterface.TAG_GPS_LONGITUDE_REF,
            ExifInterface.TAG_GPS_PROCESSING_METHOD,
            ExifInterface.TAG_GPS_TIMESTAMP,
            ExifInterface.TAG_PHOTOGRAPHIC_SENSITIVITY,
            ExifInterface.TAG_MAKE,
            ExifInterface.TAG_MODEL,
            ExifInterface.TAG_SUBSEC_TIME,
            ExifInterface.TAG_SUBSEC_TIME_DIGITIZED,
            ExifInterface.TAG_SUBSEC_TIME_ORIGINAL,
            ExifInterface.TAG_WHITE_BALANCE,
        )

    /**
     * Reads the EXIF orientation of an image.
     *
     * @param context context for the ContentResolver
     * @param uri location of the image
     * @return value of [ExifInterface.TAG_ORIENTATION], [ExifInterface.ORIENTATION_UNDEFINED] if unreadable
     */
    fun readOrientation(
        context: Context,
        uri: Uri,
    ): Int =
        try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                ExifInterface(stream).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_UNDEFINED)
            } ?: ExifInterface.ORIENTATION_UNDEFINED
        } catch (e: IOException) {
            Log.e(TAG, "readOrientation: $uri", e)
            ExifInterface.ORIENTATION_UNDEFINED
        }

    /**
     * Carries EXIF fields from the original into the result and sets width, height and orientation anew.
     *
     * The orientation is set to 0 because the result is already saved rotated. Write errors are only
     * logged: a result without EXIF is better than none.
     *
     * @param context context for the ContentResolver
     * @param input original
     * @param output result, must be a writable JPEG
     * @param width width of the result
     * @param height height of the result
     */
    fun copyExif(
        context: Context,
        input: Uri,
        output: Uri,
        width: Int,
        height: Int,
    ) {
        try {
            val original = context.contentResolver.openInputStream(input)?.use { ExifInterface(it) } ?: return
            writeTarget(context, output) { target ->
                for (attribute in COPIED_ATTRIBUTES) {
                    original.getAttribute(attribute)?.takeIf { it.isNotEmpty() }?.let { target.setAttribute(attribute, it) }
                }
                target.setAttribute(ExifInterface.TAG_IMAGE_WIDTH, width.toString())
                target.setAttribute(ExifInterface.TAG_IMAGE_LENGTH, height.toString())
                target.setAttribute(ExifInterface.TAG_ORIENTATION, "0")
                target.saveAttributes()
            }
        } catch (e: IOException) {
            Log.d(TAG, "copyExif failed: ${e.message}", e)
        }
    }

    /**
     * Opens the target for writing EXIF data: files via their path, `content` Uris via a seekable
     * descriptor in mode "rw" (only this way can ExifInterface validate and write the JPEG).
     */
    private fun writeTarget(
        context: Context,
        output: Uri,
        block: (ExifInterface) -> Unit,
    ) {
        if (output.scheme == "file") {
            block(ExifInterface(requireNotNull(output.path) { "Output Uri has no path" }))
        } else {
            context.contentResolver.openFileDescriptor(output, "rw")?.use { block(ExifInterface(it.fileDescriptor)) }
        }
    }
}
