package com.yalantis.ucrop.geometry

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Immutable 2D affine transformation (scale, rotation, translation).
 *
 * Mapping of a point: `x' = a·x + c·y + tx`, `y' = b·x + d·y + ty`. The operations
 * [postTranslate], [postScale] and [postRotate] apply **after** the previous transformation, as with
 * `android.graphics.Matrix`. The class exists so that gesture and crop logic can be tested without
 * Android classes.
 *
 * @property a scale X or cosine part
 * @property b skew Y or sine part
 * @property c skew X or negative sine part
 * @property d scale Y or cosine part
 * @property tx translation in X
 * @property ty translation in Y
 */
internal data class Transform2D(
    val a: Float = 1f,
    val b: Float = 0f,
    val c: Float = 0f,
    val d: Float = 1f,
    val tx: Float = 0f,
    val ty: Float = 0f,
) {
    /** Uniform scale factor (1.0 corresponds to the original image). */
    val scale: Float get() = hypot(a, b)

    /** Rotation angle in degrees, positive clockwise as with `Matrix`. */
    val angle: Float get() = (-(atan2(c, a) * (180.0 / Math.PI))).toFloat()

    /**
     * Moves the result.
     *
     * @param dx shift in X
     * @param dy shift in Y
     */
    fun postTranslate(
        dx: Float,
        dy: Float,
    ): Transform2D = copy(tx = tx + dx, ty = ty + dy)

    /**
     * Scales uniformly around a fixed point.
     *
     * @param factor scale factor
     * @param px X of the fixed point
     * @param py Y of the fixed point
     */
    fun postScale(
        factor: Float,
        px: Float,
        py: Float,
    ): Transform2D =
        Transform2D(
            a = factor * a,
            b = factor * b,
            c = factor * c,
            d = factor * d,
            tx = factor * tx + px * (1 - factor),
            ty = factor * ty + py * (1 - factor),
        )

    /**
     * Rotates around a fixed point.
     *
     * @param degrees rotation angle in degrees (positive clockwise)
     * @param px X of the pivot
     * @param py Y of the pivot
     */
    fun postRotate(
        degrees: Float,
        px: Float,
        py: Float,
    ): Transform2D {
        val rad = Math.toRadians(degrees.toDouble())
        val cs = cos(rad).toFloat()
        val sn = sin(rad).toFloat()
        return Transform2D(
            a = cs * a - sn * b,
            b = sn * a + cs * b,
            c = cs * c - sn * d,
            d = sn * c + cs * d,
            tx = cs * tx - sn * ty + px - (cs * px - sn * py),
            ty = sn * tx + cs * ty + py - (sn * px + cs * py),
        )
    }

    /**
     * Maps a point.
     *
     * @param x X coordinate
     * @param y Y coordinate
     * @return result as `[x', y']`
     */
    fun map(
        x: Float,
        y: Float,
    ): FloatArray = floatArrayOf(a * x + c * y + tx, b * x + d * y + ty)

    /**
     * Maps a list of points.
     *
     * @param points points as `[x0, y0, x1, y1, ...]`
     * @return new list with the mapped points
     */
    fun mapPoints(points: FloatArray): FloatArray {
        val out = FloatArray(points.size)
        var i = 0
        while (i + 1 < points.size) {
            out[i] = a * points[i] + c * points[i + 1] + tx
            out[i + 1] = b * points[i] + d * points[i + 1] + ty
            i += 2
        }
        return out
    }

    /**
     * Maps a rectangle and returns the bounding rectangle (like `Matrix.mapRect`).
     *
     * @param rect the rectangle
     */
    fun mapRect(rect: FRect): FRect {
        val p = mapPoints(rect.corners())
        return FRect(
            minOf(p[0], p[2], p[4], p[6]),
            minOf(p[1], p[3], p[5], p[7]),
            maxOf(p[0], p[2], p[4], p[6]),
            maxOf(p[1], p[3], p[5], p[7]),
        )
    }

    /**
     * Interpolates linearly between this and a target transformation.
     *
     * With an equal rotation angle (the crop animation only changes translation and scale) every
     * intermediate step remains a valid similarity transform.
     *
     * @param target target at `t = 1`
     * @param t progress between 0 and 1
     */
    fun lerp(
        target: Transform2D,
        t: Float,
    ): Transform2D =
        Transform2D(
            a + (target.a - a) * t,
            b + (target.b - b) * t,
            c + (target.c - c) * t,
            d + (target.d - d) * t,
            tx + (target.tx - tx) * t,
            ty + (target.ty - ty) * t,
        )

    companion object {
        /** Identity. */
        val IDENTITY: Transform2D = Transform2D()

        /**
         * Pure rotation around the origin.
         *
         * @param degrees rotation angle in degrees
         */
        fun rotation(degrees: Float): Transform2D = IDENTITY.postRotate(degrees, 0f, 0f)
    }
}
