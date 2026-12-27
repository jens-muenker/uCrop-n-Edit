package com.yalantis.ucrop.filter

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertThrows
import org.junit.Test

/** Tests for [SharpnessFilter]: convolution with known pixels, edge handling and alpha channel. */
class SharpnessFilterTest {
    private fun gray(value: Int): Int = (0xFF shl 24) or (value shl 16) or (value shl 8) or value

    @Test
    fun `strength 0 returns a copy`() {
        val pixels = intArrayOf(gray(10), gray(20), gray(30), gray(40))
        val result = SharpnessFilter.apply(pixels, 2, 2, 0f)
        assertArrayEquals(pixels, result)
        assertNotSame(pixels, result)
    }

    @Test
    fun `a uniform area stays unchanged`() {
        val pixels = IntArray(9) { gray(100) }
        assertArrayEquals(pixels, SharpnessFilter.apply(pixels, 3, 3, 1f))
    }

    @Test
    fun `a bright dot in dark surroundings is amplified`() {
        val pixels = IntArray(9) { gray(100) }
        pixels[4] = gray(150)
        val result = SharpnessFilter.apply(pixels, 3, 3, 0.5f)
        // Center: 150 * (1 + 2) - 4 * 100 * 0.5 = 250
        assertEquals(gray(250), result[4])
        // Neighbor above: 100 * 3 - (100 + 100 + 100 + 150) * 0.5 = 75
        assertEquals(gray(75), result[1])
    }

    @Test
    fun `values are limited to 0 to 255`() {
        val pixels = IntArray(9) { gray(0) }
        pixels[4] = gray(255)
        val result = SharpnessFilter.apply(pixels, 3, 3, 5f)
        assertEquals(gray(255), result[4])
        assertEquals(gray(0), result[1])
    }

    @Test
    fun `the alpha channel is preserved`() {
        val pixels = intArrayOf(0x80102030.toInt(), 0x80102030.toInt(), 0x80102030.toInt(), 0x80102030.toInt())
        val result = SharpnessFilter.apply(pixels, 2, 2, 1f)
        result.forEach { assertEquals(0x80, (it ushr 24) and 0xFF) }
    }

    @Test
    fun `the checkpoint runs before every row and can abort the computation`() {
        var rows = 0
        SharpnessFilter.apply(IntArray(6) { gray(100) }, 2, 3, 1f) { rows++ }
        assertEquals(3, rows)
        var started = 0
        assertThrows(IllegalStateException::class.java) {
            SharpnessFilter.apply(IntArray(6), 2, 3, 1f) {
                started++
                error("cancelled")
            }
        }
        assertEquals(1, started)
    }

    @Test
    fun `empty area and too small array`() {
        assertEquals(0, SharpnessFilter.apply(IntArray(0), 0, 0, 1f).size)
        assertThrows(IllegalArgumentException::class.java) { SharpnessFilter.apply(IntArray(3), 2, 2, 1f) }
    }
}
