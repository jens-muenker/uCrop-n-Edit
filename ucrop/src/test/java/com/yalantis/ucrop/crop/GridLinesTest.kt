package com.yalantis.ucrop.crop

import com.yalantis.ucrop.geometry.FRect
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

/** Tests for [GridLines]: position and number of the grid lines. */
class GridLinesTest {
    @Test
    fun `two rows and two columns split the frame into thirds`() {
        val points = GridLines.compute(FRect(0f, 0f, 90f, 60f), rows = 2, columns = 2)
        assertEquals(16, points.size)
        assertArrayEquals(floatArrayOf(0f, 20f, 90f, 20f, 0f, 40f, 90f, 40f), points.copyOfRange(0, 8), 1e-4f)
        assertArrayEquals(floatArrayOf(30f, 0f, 30f, 60f, 60f, 0f, 60f, 60f), points.copyOfRange(8, 16), 1e-4f)
    }

    @Test
    fun `without lines the result is empty`() {
        assertEquals(0, GridLines.compute(FRect(0f, 0f, 10f, 10f), 0, 0).size)
    }

    @Test
    fun `the frame offsets the lines`() {
        val points = GridLines.compute(FRect(10f, 20f, 30f, 40f), rows = 1, columns = 0)
        assertArrayEquals(floatArrayOf(10f, 30f, 30f, 30f), points, 1e-4f)
    }
}
