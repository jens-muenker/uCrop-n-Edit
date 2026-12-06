package com.yalantis.ucrop.task

import android.graphics.Bitmap
import android.net.Uri
import com.yalantis.ucrop.model.ExifInfo

/**
 * Result of loading an image.
 *
 * @property bitmap the (downsampled) image, oriented according to EXIF
 * @property exifInfo orientation data of the source
 * @property inputUri local working copy that is cropped later
 * @property outputUri destination of the result
 */
internal class LoadedImage(
    val bitmap: Bitmap,
    val exifInfo: ExifInfo,
    val inputUri: Uri,
    val outputUri: Uri,
)

/**
 * Loads images; an interface so that tests can use a fake.
 */
internal fun interface ImageSource {
    /**
     * Loads an image.
     *
     * @param input source (`file`, `content`, `http` or `https`)
     * @param output destination of the later result; sources other than `file` are copied there
     * @param maxSize largest edge length in pixels above which the image is downsampled
     * @return the loaded image
     * @throws Exception if the image cannot be loaded or decoded
     */
    suspend fun load(
        input: Uri,
        output: Uri,
        maxSize: Int,
    ): LoadedImage
}
