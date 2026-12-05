package com.yalantis.ucrop.model

import com.yalantis.ucrop.geometry.FRect

/**
 * State of frame and image at the moment of cropping.
 *
 * @property cropRect crop frame in screen coordinates
 * @property currentImageRect bounding rectangle of the (rotated) image in the same coordinates
 * @property currentScale scale of the image on screen
 * @property currentAngle rotation angle of the image in degrees
 */
internal class ImageState(
    val cropRect: FRect,
    val currentImageRect: FRect,
    val currentScale: Float,
    val currentAngle: Float,
)
