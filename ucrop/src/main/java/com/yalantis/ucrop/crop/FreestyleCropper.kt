package com.yalantis.ucrop.crop

import com.yalantis.ucrop.geometry.FRect
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/**
 * Logic for dragging the crop frame freely (dragging corners or moving the frame).
 *
 * Ported from the former `OverlayView`. Free of Android classes so that it runs as a JVM test.
 *
 * @property touchThreshold largest distance to a corner in pixels at which it counts as hit
 * @property minSize smallest allowed width and height of the frame in pixels
 */
internal class FreestyleCropper(
    private val touchThreshold: Float,
    private val minSize: Float,
) {
    /**
     * Determines which part of the frame a touch point hits.
     *
     * @param rect current frame
     * @param x X of the touch
     * @param y Y of the touch
     * @return 0 to 3 for the corners (top left, top right, bottom right, bottom left), [HANDLE_MOVE]
     *   inside the frame, otherwise [HANDLE_NONE]
     */
    fun hitTest(
        rect: FRect,
        x: Float,
        y: Float,
    ): Int {
        val corners = rect.corners()
        var closest = HANDLE_NONE
        var closestDistance = touchThreshold
        for (i in 0 until 4) {
            val distance = hypot(x - corners[i * 2], y - corners[i * 2 + 1])
            if (distance < closestDistance) {
                closestDistance = distance
                closest = i
            }
        }
        return if (closest == HANDLE_NONE && rect.contains(x, y)) HANDLE_MOVE else closest
    }

    /**
     * Calculates the new frame when a handle is dragged to a new position.
     *
     * @param rect current frame
     * @param handle dragged handle from [hitTest]
     * @param x new X position, already limited to [bounds]
     * @param y new Y position, already limited to [bounds]
     * @param previousX X of the previous touch (for moving)
     * @param previousY Y of the previous touch (for moving)
     * @param bounds area the frame has to stay in
     * @return the new frame, or the old one for an invalid change
     */
    fun drag(
        rect: FRect,
        handle: Int,
        x: Float,
        y: Float,
        previousX: Float,
        previousY: Float,
        bounds: FRect,
    ): FRect {
        val candidate =
            when (handle) {
                0 -> FRect(x, y, rect.right, rect.bottom)
                1 -> FRect(rect.left, y, x, rect.bottom)
                2 -> FRect(rect.left, rect.top, x, y)
                3 -> FRect(x, rect.top, rect.right, y)
                HANDLE_MOVE -> {
                    val moved = rect.offset(x - previousX, y - previousY)
                    return if (bounds.contains(moved)) moved else rect
                }
                else -> return rect
            }
        val changeHeight = candidate.height >= minSize
        val changeWidth = candidate.width >= minSize
        return FRect(
            if (changeWidth) candidate.left else rect.left,
            if (changeHeight) candidate.top else rect.top,
            if (changeWidth) candidate.right else rect.right,
            if (changeHeight) candidate.bottom else rect.bottom,
        )
    }

    /**
     * Limits a position to a range.
     *
     * @param value value
     * @param lower lower limit
     * @param upper upper limit
     */
    fun clamp(
        value: Float,
        lower: Float,
        upper: Float,
    ): Float = min(max(value, lower), upper)

    companion object {
        /** No handle hit. */
        const val HANDLE_NONE: Int = -1

        /** The frame itself is moved. */
        const val HANDLE_MOVE: Int = 4
    }
}
