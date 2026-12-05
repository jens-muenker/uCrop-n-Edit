package com.yalantis.ucrop.filter

import kotlin.math.max
import kotlin.math.min

/**
 * Calculates 4x5 color matrices (row by row, 20 values) for brightness, contrast and saturation.
 *
 * The formulas come from the former `ColorFilterGenerator`. The calculation works on plain float
 * arrays so that it is testable without Android classes. The results fit
 * `android.graphics.ColorMatrix` and Compose's `ColorMatrix`.
 */
internal object ColorMatrixMath {
    /** Table for the contrast curve (index 0 to 100). */
    private val DELTA_INDEX =
        doubleArrayOf(
            0.0, 0.01, 0.02, 0.04, 0.05, 0.06, 0.07, 0.08, 0.1, 0.11,
            0.12, 0.14, 0.15, 0.16, 0.17, 0.18, 0.20, 0.21, 0.22, 0.24,
            0.25, 0.27, 0.28, 0.30, 0.32, 0.34, 0.36, 0.38, 0.40, 0.42,
            0.44, 0.46, 0.48, 0.5, 0.53, 0.56, 0.59, 0.62, 0.65, 0.68,
            0.71, 0.74, 0.77, 0.80, 0.83, 0.86, 0.89, 0.92, 0.95, 0.98,
            1.0, 1.06, 1.12, 1.18, 1.24, 1.30, 1.36, 1.42, 1.48, 1.54,
            1.60, 1.66, 1.72, 1.78, 1.84, 1.90, 1.96, 2.0, 2.12, 2.25,
            2.37, 2.50, 2.62, 2.75, 2.87, 3.0, 3.2, 3.4, 3.6, 3.8,
            4.0, 4.3, 4.7, 4.9, 5.0, 5.5, 6.0, 6.5, 6.8, 7.0,
            7.3, 7.5, 7.8, 8.0, 8.4, 8.7, 9.0, 9.4, 9.6, 9.8,
            10.0,
        )

    /** Identity matrix, changes nothing. */
    val IDENTITY: FloatArray =
        floatArrayOf(
            1f, 0f, 0f, 0f, 0f,
            0f, 1f, 0f, 0f, 0f,
            0f, 0f, 1f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f,
        )

    /**
     * Matrix for a brightness change.
     *
     * @param value brightness, limited to ±100
     */
    fun brightness(value: Float): FloatArray {
        val v = limit(value, 100f)
        return floatArrayOf(
            1f, 0f, 0f, 0f, v,
            0f, 1f, 0f, 0f, v,
            0f, 0f, 1f, 0f, v,
            0f, 0f, 0f, 1f, 0f,
        )
    }

    /**
     * Matrix for a contrast change.
     *
     * @param value contrast, limited to ±50
     */
    fun contrast(value: Float): FloatArray {
        val v = limit(value, 50f)
        val x: Float =
            if (v < 0) {
                127 + v / 100 * 127
            } else {
                val index = v.toInt()
                val fraction = v % 2
                val delta =
                    if (fraction == 0f) {
                        DELTA_INDEX[index].toFloat()
                    } else {
                        // Linear interpolation for finer granularity between the table values.
                        DELTA_INDEX[index].toFloat() * (1 - fraction) + DELTA_INDEX[index + 1].toFloat() * fraction
                    }
                delta * 127 + 127
            }
        val scale = x / 127
        val offset = 0.5f * (127 - x)
        return floatArrayOf(
            scale, 0f, 0f, 0f, offset,
            0f, scale, 0f, 0f, offset,
            0f, 0f, scale, 0f, offset,
            0f, 0f, 0f, 1f, 0f,
        )
    }

    /**
     * Matrix for a saturation change.
     *
     * @param value saturation, limited to ±100
     */
    fun saturation(value: Float): FloatArray {
        val v = limit(value, 100f)
        val x = 1 + if (v > 0) 3 * v / 100 else v / 100
        val lumR = 0.3086f
        val lumG = 0.6094f
        val lumB = 0.0820f
        return floatArrayOf(
            lumR * (1 - x) + x, lumG * (1 - x), lumB * (1 - x), 0f, 0f,
            lumR * (1 - x), lumG * (1 - x) + x, lumB * (1 - x), 0f, 0f,
            lumR * (1 - x), lumG * (1 - x), lumB * (1 - x) + x, 0f, 0f,
            0f, 0f, 0f, 1f, 0f,
        )
    }

    /**
     * Concatenates two matrices: first [first], then [second] (like `ColorMatrix.postConcat`).
     *
     * @param first matrix applied first
     * @param second matrix applied afterwards
     * @return the combined matrix
     */
    fun postConcat(
        first: FloatArray,
        second: FloatArray,
    ): FloatArray {
        val result = FloatArray(20)
        for (row in 0 until 4) {
            for (col in 0 until 5) {
                var sum = 0f
                for (k in 0 until 4) {
                    sum += second[row * 5 + k] * first[k * 5 + col]
                }
                if (col == 4) sum += second[row * 5 + 4]
                result[row * 5 + col] = sum
            }
        }
        return result
    }

    /**
     * Combines brightness, contrast and saturation in the order of the former implementation.
     *
     * @param brightness brightness
     * @param contrast contrast
     * @param saturation saturation
     * @return 4x5 matrix with 20 values
     */
    fun combined(
        brightness: Float,
        contrast: Float,
        saturation: Float,
    ): FloatArray {
        var result = IDENTITY
        if (brightness != 0f) result = postConcat(result, brightness(brightness))
        if (contrast != 0f) result = postConcat(result, contrast(contrast))
        if (saturation != 0f) result = postConcat(result, saturation(saturation))
        return result
    }

    private fun limit(
        value: Float,
        limit: Float,
    ): Float = min(limit, max(-limit, value))
}
