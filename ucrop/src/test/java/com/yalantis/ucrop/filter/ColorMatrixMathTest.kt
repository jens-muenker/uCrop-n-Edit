package com.yalantis.ucrop.filter

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tests for [ColorMatrixMath]: known matrix values and concatenation. */
class ColorMatrixMathTest {
    private val delta = 1e-4f

    /** Applies the matrix to an RGB value and returns the result. */
    private fun apply(
        matrix: FloatArray,
        r: Float,
        g: Float,
        b: Float,
    ): FloatArray =
        floatArrayOf(
            matrix[0] * r + matrix[1] * g + matrix[2] * b + matrix[4],
            matrix[5] * r + matrix[6] * g + matrix[7] * b + matrix[9],
            matrix[10] * r + matrix[11] * g + matrix[12] * b + matrix[14],
        )

    @Test
    fun `brightness adds to all channels`() {
        val result = apply(ColorMatrixMath.brightness(20f), 10f, 20f, 30f)
        assertEquals(30f, result[0], delta)
        assertEquals(40f, result[1], delta)
        assertEquals(50f, result[2], delta)
    }

    @Test
    fun `brightness is limited to 100`() {
        assertEquals(100f, ColorMatrixMath.brightness(1000f)[4], delta)
        assertEquals(-100f, ColorMatrixMath.brightness(-1000f)[4], delta)
    }

    @Test
    fun `contrast 0 and negative contrast`() {
        val neutral = ColorMatrixMath.contrast(0f)
        assertEquals(1f, neutral[0], delta)
        assertEquals(0f, neutral[4], delta)
        val lower = ColorMatrixMath.contrast(-50f)
        assertEquals(0.5f, lower[0], delta)
        assertEquals(31.75f, lower[4], delta)
    }

    @Test
    fun `positive contrast uses the table and interpolates`() {
        val even = ColorMatrixMath.contrast(10f)
        assertEquals((0.12 * 127 + 127).toFloat() / 127f, even[0], delta)
        val odd = ColorMatrixMath.contrast(11f)
        assertTrue(odd[0] > ColorMatrixMath.contrast(10f)[0] - 1f)
        assertEquals(1f, ColorMatrixMath.contrast(0f)[0], delta)
    }

    @Test
    fun `saturation 0 is neutral and -100 desaturates completely`() {
        val neutral = ColorMatrixMath.saturation(0f)
        assertEquals(1f, neutral[0], delta)
        assertEquals(0f, neutral[1], delta)
        val gray = apply(ColorMatrixMath.saturation(-100f), 255f, 0f, 0f)
        assertEquals(gray[0], gray[1], delta)
        assertEquals(gray[1], gray[2], delta)
        val vivid = ColorMatrixMath.saturation(100f)
        assertTrue(vivid[0] > 1f)
    }

    @Test
    fun `postConcat applies the first and then the second matrix`() {
        val combined = ColorMatrixMath.postConcat(ColorMatrixMath.brightness(10f), ColorMatrixMath.contrast(-50f))
        val direct = apply(ColorMatrixMath.contrast(-50f), 10f + 10f, 10f + 10f, 10f + 10f)
        val viaCombined = apply(combined, 10f, 10f, 10f)
        assertEquals(direct[0], viaCombined[0], 1e-3f)
    }

    @Test
    fun `combined skips neutral filters`() {
        assertEquals(ColorMatrixMath.IDENTITY.toList(), ColorMatrixMath.combined(0f, 0f, 0f).toList())
        assertEquals(ColorMatrixMath.brightness(5f).toList(), ColorMatrixMath.combined(5f, 0f, 0f).toList())
    }
}
