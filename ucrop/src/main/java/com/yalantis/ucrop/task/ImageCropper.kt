package com.yalantis.ucrop.task

import android.graphics.Bitmap
import android.net.Uri
import com.yalantis.ucrop.model.CropParameters
import com.yalantis.ucrop.model.ImageState

/**
 * Result of cropping.
 *
 * @property uri location of the saved file
 * @property offsetX left edge of the cut-out in the image
 * @property offsetY top edge of the cut-out in the image
 * @property width width of the result in pixels
 * @property height height of the result in pixels
 */
internal class CropResult(
    val uri: Uri,
    val offsetX: Int,
    val offsetY: Int,
    val width: Int,
    val height: Int,
)

/**
 * Crops an image and saves it; an interface so that tests can use a fake.
 */
internal fun interface ImageCropper {
    /**
     * Crops.
     *
     * @param viewBitmap the displayed image
     * @param state frame, scale and rotation
     * @param parameters destination, format and filters
     * @return the result
     * @throws Exception if cropping or saving fails
     */
    suspend fun crop(
        viewBitmap: Bitmap,
        state: ImageState,
        parameters: CropParameters,
    ): CropResult
}
