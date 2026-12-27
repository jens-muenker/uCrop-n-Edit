package com.yalantis.ucrop.crop

import com.yalantis.ucrop.geometry.FRect
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Part of the image that is cut out when cropping, in image pixels.
 *
 * @property offsetX left edge
 * @property offsetY top edge
 * @property width width
 * @property height height
 */
internal data class CropArea(
    val offsetX: Int,
    val offsetY: Int,
    val width: Int,
    val height: Int,
)

/**
 * Pure calculation steps of cropping: downscaling, cut-out area and the check whether cropping is needed.
 *
 * Ported from the former `BitmapCropTask`.
 */
internal object CropMath {
    /**
     * Ratio between the source image and the displayed image (the smaller of both values).
     *
     * @param sourceWidth width of the source file
     * @param sourceHeight height of the source file
     * @param exifDegrees rotation according to EXIF; at 90 and 270 width and height are swapped
     * @param viewWidth width of the displayed (downsampled) image
     * @param viewHeight height of the displayed image
     */
    fun sourceToViewScale(
        sourceWidth: Int,
        sourceHeight: Int,
        exifDegrees: Int,
        viewWidth: Int,
        viewHeight: Int,
    ): Float {
        val swap = exifDegrees == 90 || exifDegrees == 270
        val scaleX = (if (swap) sourceHeight else sourceWidth) / viewWidth.toFloat()
        val scaleY = (if (swap) sourceWidth else sourceHeight) / viewHeight.toFloat()
        return min(scaleX, scaleY)
    }

    /**
     * Calculates the factor by which the image has to be downscaled before cropping so that the maximum
     * result size is respected.
     *
     * @param cropRect crop frame on screen
     * @param scaleInSource image scale relative to the source file (screen scale divided by [sourceToViewScale])
     * @param maxWidth maximum width, 0 for unlimited
     * @param maxHeight maximum height, 0 for unlimited
     * @return factor below 1 for downscaling, otherwise 1
     */
    fun maxSizeResizeFactor(
        cropRect: FRect,
        scaleInSource: Float,
        maxWidth: Int,
        maxHeight: Int,
    ): Float {
        if (maxWidth <= 0 || maxHeight <= 0) return 1f
        val cropWidth = cropRect.width / scaleInSource
        val cropHeight = cropRect.height / scaleInSource
        if (cropWidth <= maxWidth && cropHeight <= maxHeight) return 1f
        return min(maxWidth / cropWidth, maxHeight / cropHeight)
    }

    /**
     * Converts the frame from screen to image coordinates and limits it to the image.
     *
     * @param bitmapWidth width of the (rotated and possibly downscaled) image
     * @param bitmapHeight height of that image
     * @param cropRect frame on screen
     * @param currentImageRect bounding rectangle of the image on screen
     * @return the cut-out area, at least 1 by 1 pixel and completely inside the image
     */
    fun cropArea(
        bitmapWidth: Int,
        bitmapHeight: Int,
        cropRect: FRect,
        currentImageRect: FRect,
    ): CropArea {
        val scaleX = bitmapWidth / currentImageRect.width
        val scaleY = bitmapHeight / currentImageRect.height
        var offsetX = ((cropRect.left - currentImageRect.left) * scaleX).toInt()
        var offsetY = ((cropRect.top - currentImageRect.top) * scaleY).toInt()
        // The image is scaled uniformly; a single rounded factor keeps the aspect ratio of the frame.
        val scale = min(scaleX, scaleY)
        var width = (cropRect.width * scale).roundToInt()
        var height = (cropRect.height * scale).roundToInt()

        offsetX = max(0, offsetX)
        offsetY = max(0, offsetY)
        if (offsetX >= bitmapWidth) {
            offsetX = max(0, bitmapWidth - 1)
            width = 1
        } else if (offsetX + width > bitmapWidth) {
            width = bitmapWidth - offsetX
        }
        if (offsetY >= bitmapHeight) {
            offsetY = max(0, bitmapHeight - 1)
            height = 1
        } else if (offsetY + height > bitmapHeight) {
            height = bitmapHeight - offsetY
        }
        return CropArea(offsetX, offsetY, max(1, width), max(1, height))
    }

    /**
     * Decides whether the image really has to be processed or the source file can be copied unchanged.
     *
     * @param areaWidth width of the cut-out area
     * @param areaHeight height of the cut-out area
     * @param cropRect frame on screen
     * @param currentImageRect bounding rectangle of the image on screen
     * @param angle rotation angle in degrees
     * @param hasMaxSize `true` if a maximum size is set
     * @param hasFilters `true` if an image filter is active
     */
    fun shouldCrop(
        areaWidth: Int,
        areaHeight: Int,
        cropRect: FRect,
        currentImageRect: FRect,
        angle: Float,
        hasMaxSize: Boolean,
        hasFilters: Boolean,
    ): Boolean {
        val pixelError = 1 + (max(areaWidth, areaHeight) / 1000f).roundToInt()
        return hasMaxSize ||
            hasFilters ||
            abs(cropRect.left - currentImageRect.left) > pixelError ||
            abs(cropRect.top - currentImageRect.top) > pixelError ||
            abs(cropRect.bottom - currentImageRect.bottom) > pixelError ||
            abs(cropRect.right - currentImageRect.right) > pixelError ||
            angle != 0f
    }
}
