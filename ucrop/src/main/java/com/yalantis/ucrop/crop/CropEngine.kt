package com.yalantis.ucrop.crop

import com.yalantis.ucrop.geometry.FRect
import com.yalantis.ucrop.geometry.Transform2D
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * Plan for putting the image flush against the crop frame again.
 *
 * @property deltaX required shift in X
 * @property deltaY required shift in Y
 * @property targetScale scale after fitting
 * @property willWrapAfterTranslate `true` if the shift alone is enough and no scaling is needed
 */
internal data class WrapPlan(
    val deltaX: Float,
    val deltaY: Float,
    val targetScale: Float,
    val willWrapAfterTranslate: Boolean,
)

/**
 * Pure crop logic: position, scale and rotation of the image relative to the crop frame.
 *
 * Ports the matrix logic of the former views `TransformImageView`, `CropImageView` and
 * `GestureCropImageView`, but without Android classes and without animation. The UI drives animations
 * by interpolating between [transform] and the target of a [WrapPlan]. This makes the whole
 * geometry testable on the JVM.
 *
 * All coordinates are in the coordinate system of the crop area (origin top left).
 *
 * @property imageWidth width of the loaded image in pixels
 * @property imageHeight height of the loaded image in pixels
 * @property maxScaleMultiplier factor for `maxScale = minScale * maxScaleMultiplier`
 */
internal class CropEngine(
    val imageWidth: Float,
    val imageHeight: Float,
    var maxScaleMultiplier: Float = DEFAULT_MAX_SCALE_MULTIPLIER,
) {
    private val initialCorners: FloatArray = FRect(0f, 0f, imageWidth, imageHeight).corners()
    private val initialCenter: FloatArray = floatArrayOf(imageWidth / 2f, imageHeight / 2f)

    /** Current crop frame. */
    var cropRect: FRect = FRect.EMPTY
        private set

    /** Current mapping from the image into the crop area. */
    var transform: Transform2D = Transform2D.IDENTITY
        private set

    /** Current aspect ratio (width / height) of the frame. */
    var targetAspectRatio: Float = imageWidth / imageHeight
        private set

    /** Smallest allowed scale for the current frame. */
    var minScale: Float = 0f
        private set

    /** Largest allowed scale for the current frame. */
    var maxScale: Float = 0f
        private set

    /** `true` once [layout] has run with a valid size. */
    var isLaidOut: Boolean = false
        private set

    private var viewportWidth = 0
    private var viewportHeight = 0

    /** Current scale of the image. */
    val currentScale: Float get() = transform.scale

    /** Current rotation angle of the image in degrees. */
    val currentAngle: Float get() = transform.angle

    /** Corner points of the image in the crop area. */
    val imageCorners: FloatArray get() = transform.mapPoints(initialCorners)

    /** Center of the image in the crop area as `[x, y]`. */
    val imageCenter: FloatArray get() = transform.map(initialCenter[0], initialCenter[1])

    /**
     * Sets the size of the crop area and realigns frame and image.
     *
     * On the first call the image is centered. On later size changes (device rotation) the image is mapped
     * with the same factor and center as the frame, so the selected part of the image stays the same.
     * Without a size change the frame is left alone, which keeps a freely dragged frame.
     *
     * @param width width in pixels
     * @param height height in pixels
     */
    fun layout(
        width: Int,
        height: Int,
    ) {
        if (width <= 0 || height <= 0) return
        val sizeChanged = width != viewportWidth || height != viewportHeight
        viewportWidth = width
        viewportHeight = height
        if (!isLaidOut) {
            cropRect = fitRect(width, height, targetAspectRatio)
            calculateImageScaleBounds()
            setupInitialImagePosition()
            isLaidOut = true
            return
        }
        if (sizeChanged) moveFrameWithImage(fitRect(width, height, targetAspectRatio))
        calculateImageScaleBounds()
        // Covers the frame again if the size changed while the image did not fill it, e.g. during an animation.
        computeWrapPlan()?.let { applyWrapPlan(it) }
    }

    /**
     * Replaces the frame and maps the image so that it keeps its position relative to the frame.
     *
     * @param target new frame with the same aspect ratio as the current one
     */
    private fun moveFrameWithImage(target: FRect) {
        val previous = cropRect
        cropRect = target
        if (previous.isEmpty || target.isEmpty) return
        transform =
            transform
                .postTranslate(target.centerX - previous.centerX, target.centerY - previous.centerY)
                .postScale(target.width / previous.width, target.centerX, target.centerY)
    }

    /**
     * Selects a new aspect ratio and adjusts the frame to it.
     *
     * @param ratio width / height; 0 means the aspect ratio of the source image
     * @return the new frame
     */
    fun setAspectRatio(ratio: Float): FRect {
        targetAspectRatio = resolveRatio(ratio)
        if (viewportWidth > 0) {
            setCropRect(fitRect(viewportWidth, viewportHeight, targetAspectRatio))
        }
        return cropRect
    }

    /**
     * Sets the crop frame, for example after dragging its corners freely.
     *
     * The aspect ratio follows the frame and the scale limits are recalculated. The caller triggers
     * fitting the image via [computeWrapPlan].
     *
     * @param rect new frame
     */
    fun setCropRect(rect: FRect) {
        targetAspectRatio = rect.width / rect.height
        cropRect = rect
        calculateImageScaleBounds()
    }

    /**
     * Moves the image.
     *
     * @param dx shift in X
     * @param dy shift in Y
     */
    fun postTranslate(
        dx: Float,
        dy: Float,
    ) {
        if (dx != 0f || dy != 0f) transform = transform.postTranslate(dx, dy)
    }

    /**
     * Scales the image relative to a point, but only within [minScale] and [maxScale].
     *
     * @param delta scale factor (greater than 1 enlarges)
     * @param px X of the fixed point
     * @param py Y of the fixed point
     */
    fun postScale(
        delta: Float,
        px: Float,
        py: Float,
    ) {
        if (delta == 0f) return
        val scaled = currentScale * delta
        if ((delta > 1 && scaled <= maxScale) || (delta < 1 && scaled >= minScale)) {
            transform = transform.postScale(delta, px, py)
        }
    }

    /**
     * Rotates the image.
     *
     * @param degrees rotation angle in degrees
     * @param px X of the pivot, by default the frame center
     * @param py Y of the pivot, by default the frame center
     */
    fun postRotate(
        degrees: Float,
        px: Float = cropRect.centerX,
        py: Float = cropRect.centerY,
    ) {
        if (degrees != 0f) transform = transform.postRotate(degrees, px, py)
    }

    /**
     * Enlarges the image to an absolute scale if it does not exceed [maxScale].
     *
     * @param scale target scale
     * @param cx X of the fixed point, by default the frame center
     * @param cy Y of the fixed point, by default the frame center
     */
    fun zoomInImage(
        scale: Float,
        cx: Float = cropRect.centerX,
        cy: Float = cropRect.centerY,
    ) {
        if (scale <= maxScale) postScale(scale / currentScale, cx, cy)
    }

    /**
     * Shrinks the image to an absolute scale if it is not below [minScale].
     *
     * @param scale target scale
     * @param cx X of the fixed point, by default the frame center
     * @param cy Y of the fixed point, by default the frame center
     */
    fun zoomOutImage(
        scale: Float,
        cx: Float = cropRect.centerX,
        cy: Float = cropRect.centerY,
    ) {
        if (scale >= minScale) postScale(scale / currentScale, cx, cy)
    }

    /**
     * Replaces the transformation, for example for an animation step or for restoring it.
     *
     * @param value new transformation
     */
    fun setTransform(value: Transform2D) {
        transform = value
    }

    /**
     * Calculates the target scale for a double tap: the range from [minScale] to [maxScale] is covered in
     * equal factor steps.
     *
     * @param steps number of double taps up to the maximum scale
     */
    fun doubleTapTargetScale(steps: Int = DOUBLE_TAP_SCALE_STEPS): Float {
        val target = currentScale * (maxScale / minScale).toDouble().pow(1.0 / steps).toFloat()
        return min(target, maxScale)
    }

    /**
     * Checks whether the image covers the crop frame completely.
     */
    fun isImageWrapCropBounds(): Boolean = isImageWrapCropBounds(imageCorners)

    /**
     * Calculates how the image has to be moved and scaled so that it covers the frame.
     *
     * @param force `true` forces a plan even if the image already covers the frame (after the aspect
     *   ratio changed)
     * @return the plan, or `null` if there is nothing to do
     */
    fun computeWrapPlan(force: Boolean = false): WrapPlan? {
        if (!isLaidOut || !(force || !isImageWrapCropBounds())) return null
        val center = imageCenter
        val scale = currentScale
        var deltaX = cropRect.centerX - center[0]
        var deltaY = cropRect.centerY - center[1]
        var deltaScale = 0f
        val translated = Transform2D.IDENTITY.postTranslate(deltaX, deltaY).mapPoints(imageCorners)
        val willWrap = isImageWrapCropBounds(translated)
        if (willWrap) {
            val indents = calculateImageIndents()
            deltaX = -(indents[0] + indents[2])
            deltaY = -(indents[1] + indents[3])
        } else {
            val rotatedCrop = Transform2D.rotation(currentAngle).mapRect(cropRect)
            val sides = rectSidesFromCorners(imageCorners)
            deltaScale = max(rotatedCrop.width / sides[0], rotatedCrop.height / sides[1])
            deltaScale = deltaScale * scale - scale
        }
        return WrapPlan(deltaX, deltaY, scale + deltaScale, willWrap)
    }

    /**
     * Returns the transformation that applies after executing [plan], without adopting it.
     *
     * @param plan the fitting plan
     */
    fun plannedTransform(plan: WrapPlan): Transform2D {
        var result = transform.postTranslate(plan.deltaX, plan.deltaY)
        if (!plan.willWrapAfterTranslate && plan.targetScale <= maxScale) {
            result = result.postScale(plan.targetScale / result.scale, cropRect.centerX, cropRect.centerY)
        }
        return result
    }

    /**
     * Executes [plan] immediately.
     *
     * @param plan the fitting plan
     */
    fun applyWrapPlan(plan: WrapPlan) {
        transform = plannedTransform(plan)
    }

    /**
     * Summarizes the state for cropping.
     */
    fun toImageState(): com.yalantis.ucrop.model.ImageState =
        com.yalantis.ucrop.model.ImageState(cropRect, FRect.exactBoundsOf(imageCorners), currentScale, currentAngle)

    /**
     * Calculates how far the image reaches into the frame: first un-rotate image and frame, then take the
     * distances between the edges, finally rotate the distances back.
     *
     * @return indents as `[left, top, right, bottom]`
     */
    private fun calculateImageIndents(): FloatArray {
        val unrotate = Transform2D.rotation(-currentAngle)
        val imageRect = FRect.boundsOf(unrotate.mapPoints(imageCorners))
        val cropBounds = FRect.boundsOf(unrotate.mapPoints(cropRect.corners()))
        val deltaLeft = imageRect.left - cropBounds.left
        val deltaTop = imageRect.top - cropBounds.top
        val deltaRight = imageRect.right - cropBounds.right
        val deltaBottom = imageRect.bottom - cropBounds.bottom
        val indents =
            floatArrayOf(
                if (deltaLeft > 0) deltaLeft else 0f,
                if (deltaTop > 0) deltaTop else 0f,
                if (deltaRight < 0) deltaRight else 0f,
                if (deltaBottom < 0) deltaBottom else 0f,
            )
        return Transform2D.rotation(currentAngle).mapPoints(indents)
    }

    private fun isImageWrapCropBounds(corners: FloatArray): Boolean {
        val unrotate = Transform2D.rotation(-currentAngle)
        val imageRect = FRect.boundsOf(unrotate.mapPoints(corners))
        val cropBounds = FRect.boundsOf(unrotate.mapPoints(cropRect.corners()))
        return imageRect.contains(cropBounds)
    }

    private fun calculateImageScaleBounds() {
        val widthScale = min(cropRect.width / imageWidth, cropRect.width / imageHeight)
        val heightScale = min(cropRect.height / imageHeight, cropRect.height / imageWidth)
        minScale = min(widthScale, heightScale)
        maxScale = minScale * maxScaleMultiplier
        val scale = currentScale
        if (maxScale < scale) maxScale = scale
    }

    private fun setupInitialImagePosition() {
        val widthScale = cropRect.width / imageWidth
        val heightScale = cropRect.height / imageHeight
        val initialScale = max(widthScale, heightScale)
        val tw = (cropRect.width - imageWidth * initialScale) / 2f + cropRect.left
        val th = (cropRect.height - imageHeight * initialScale) / 2f + cropRect.top
        transform = Transform2D.IDENTITY.postScale(initialScale, 0f, 0f).postTranslate(tw, th)
    }

    private fun resolveRatio(ratio: Float): Float =
        if (ratio == SOURCE_IMAGE_ASPECT_RATIO || ratio.isNaN()) imageWidth / imageHeight else ratio

    companion object {
        /** Aspect ratio value that stands for the ratio of the source image. */
        const val SOURCE_IMAGE_ASPECT_RATIO: Float = 0f

        /** Default factor for the largest scale. */
        const val DEFAULT_MAX_SCALE_MULTIPLIER: Float = 10.0f

        /** Number of double taps from the smallest to the largest zoom. */
        const val DOUBLE_TAP_SCALE_STEPS: Int = 5

        /**
         * Calculates the largest frame with the given aspect ratio that fits centered into the area.
         *
         * The frame is not rounded to whole screen pixels: the image covering it keeps its exact size, and
         * a shorter frame would cut source pixels off when cropping.
         *
         * @param width width of the area
         * @param height height of the area
         * @param ratio width / height of the frame
         */
        fun fitRect(
            width: Int,
            height: Int,
            ratio: Float,
        ): FRect {
            val fitHeight = width / ratio
            return if (fitHeight > height) {
                val fitWidth = height * ratio
                val left = (width - fitWidth) / 2f
                FRect(left, 0f, left + fitWidth, height.toFloat())
            } else {
                val top = (height - fitHeight) / 2f
                FRect(0f, top, width.toFloat(), top + fitHeight)
            }
        }

        /**
         * Calculates width and height of a rotated rectangle from its corner points.
         *
         * @param corners corner points as `[x0, y0, ..., x3, y3]`
         * @return side lengths as `[width, height]`
         */
        fun rectSidesFromCorners(corners: FloatArray): FloatArray =
            floatArrayOf(
                sqrt(((corners[0] - corners[2]).toDouble().pow(2.0) + (corners[1] - corners[3]).toDouble().pow(2.0))).toFloat(),
                sqrt(((corners[2] - corners[4]).toDouble().pow(2.0) + (corners[3] - corners[5]).toDouble().pow(2.0))).toFloat(),
            )
    }
}
