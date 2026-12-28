package com.yalantis.ucrop.geometry

import kotlin.math.max
import kotlin.math.min

/**
 * Immutable rectangle with float coordinates.
 *
 * Replaces `android.graphics.RectF` in the logic layer so that geometry can be tested as a plain JVM
 * test without Robolectric. The semantics of [contains] follow `RectF` so that the cropping behavior
 * does not differ from the view implementation.
 *
 * @property left left edge
 * @property top top edge
 * @property right right edge
 * @property bottom bottom edge
 */
internal data class FRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
) {
    /** Width, negative for unsorted edges. */
    val width: Float get() = right - left

    /** Height, negative for unsorted edges. */
    val height: Float get() = bottom - top

    /** X coordinate of the center. */
    val centerX: Float get() = (left + right) / 2f

    /** Y coordinate of the center. */
    val centerY: Float get() = (top + bottom) / 2f

    /** `true` if the rectangle has no area. */
    val isEmpty: Boolean get() = left >= right || top >= bottom

    /**
     * Checks whether [other] lies completely inside this rectangle (like `RectF.contains(RectF)`).
     *
     * @param other the rectangle to check
     * @return `true` if this rectangle is not empty and encloses [other]
     */
    fun contains(other: FRect): Boolean =
        left < right && top < bottom &&
            left <= other.left && top <= other.top &&
            right >= other.right && bottom >= other.bottom

    /**
     * Checks whether a point lies inside the rectangle (right and bottom edge excluded, like `RectF.contains`).
     *
     * @param x X coordinate
     * @param y Y coordinate
     */
    fun contains(
        x: Float,
        y: Float,
    ): Boolean = left < right && top < bottom && x >= left && x < right && y >= top && y < bottom

    /**
     * Moves the rectangle.
     *
     * @param dx shift in X
     * @param dy shift in Y
     */
    fun offset(
        dx: Float,
        dy: Float,
    ): FRect = FRect(left + dx, top + dy, right + dx, bottom + dy)

    /**
     * Shrinks (positive) or grows (negative) the rectangle on all edges.
     *
     * @param dx inset left and right
     * @param dy inset top and bottom
     */
    fun inset(
        dx: Float,
        dy: Float,
    ): FRect = FRect(left + dx, top + dy, right - dx, bottom - dy)

    /**
     * Returns the four corner points clockwise from the top left: `[x0, y0, x1, y1, x2, y2, x3, y3]`.
     */
    fun corners(): FloatArray = floatArrayOf(left, top, right, top, right, bottom, left, bottom)

    /** Returns the center as `[x, y]`. */
    fun center(): FloatArray = floatArrayOf(centerX, centerY)

    companion object {
        /** Empty rectangle at the origin. */
        val EMPTY: FRect = FRect(0f, 0f, 0f, 0f)

        /**
         * Builds the smallest rectangle around a list of points, coordinates rounded to one decimal place.
         *
         * Rounding removes calculation noise after rotations so that [contains] comparisons stay stable.
         *
         * @param points point list as `[x0, y0, x1, y1, ...]`
         * @return bounding rectangle, [EMPTY] for an empty list
         */
        fun boundsOf(points: FloatArray): FRect {
            val exact = exactBoundsOf(points)
            return FRect(roundToTenth(exact.left), roundToTenth(exact.top), roundToTenth(exact.right), roundToTenth(exact.bottom))
        }

        /**
         * Builds the smallest rectangle around a list of points without rounding.
         *
         * Needed where the size is converted back into image pixels: there a tenth of a screen pixel can
         * already be a whole source pixel.
         *
         * @param points point list as `[x0, y0, x1, y1, ...]`
         * @return bounding rectangle, [EMPTY] for an empty list
         */
        fun exactBoundsOf(points: FloatArray): FRect {
            if (points.size < 2) return EMPTY
            var l = Float.POSITIVE_INFINITY
            var t = Float.POSITIVE_INFINITY
            var r = Float.NEGATIVE_INFINITY
            var b = Float.NEGATIVE_INFINITY
            var i = 1
            while (i < points.size) {
                val x = points[i - 1]
                val y = points[i]
                l = min(l, x)
                t = min(t, y)
                r = max(r, x)
                b = max(b, y)
                i += 2
            }
            return FRect(l, t, r, b)
        }

        /**
         * Rounds a coordinate to one decimal place.
         *
         * @param value the coordinate
         * @return the rounded coordinate
         */
        private fun roundToTenth(value: Float): Float = Math.round(value * 10) / 10f
    }
}
