package com.yalantis.ucrop.geometry

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tests for [FRect]: dimensions, containment, moving and bounding points. */
class FRectTest {
    private val rect = FRect(10f, 20f, 110f, 70f)

    @Test
    fun `width height and center are correct`() {
        assertEquals(100f, rect.width, 0f)
        assertEquals(50f, rect.height, 0f)
        assertEquals(60f, rect.centerX, 0f)
        assertEquals(45f, rect.centerY, 0f)
        assertArrayEquals(floatArrayOf(60f, 45f), rect.center(), 0f)
    }

    @Test
    fun `an empty rectangle is detected`() {
        assertTrue(FRect.EMPTY.isEmpty)
        assertTrue(FRect(5f, 5f, 5f, 10f).isEmpty)
        assertFalse(rect.isEmpty)
    }

    @Test
    fun `contains rectangle also encloses an equally sized one`() {
        assertTrue(rect.contains(rect))
        assertTrue(rect.contains(FRect(20f, 30f, 100f, 60f)))
        assertFalse(rect.contains(FRect(0f, 30f, 100f, 60f)))
        assertFalse(FRect.EMPTY.contains(FRect.EMPTY))
    }

    @Test
    fun `contains point excludes the right and bottom edge`() {
        assertTrue(rect.contains(10f, 20f))
        assertFalse(rect.contains(110f, 30f))
        assertFalse(rect.contains(50f, 70f))
        assertFalse(FRect.EMPTY.contains(0f, 0f))
    }

    @Test
    fun `offset and inset change the edges`() {
        assertEquals(FRect(15f, 15f, 115f, 65f), rect.offset(5f, -5f))
        assertEquals(FRect(20f, 30f, 100f, 60f), rect.inset(10f, 10f))
        assertEquals(FRect(0f, 10f, 120f, 80f), rect.inset(-10f, -10f))
    }

    @Test
    fun `corners returns the corners clockwise`() {
        assertArrayEquals(floatArrayOf(10f, 20f, 110f, 20f, 110f, 70f, 10f, 70f), rect.corners(), 0f)
    }

    @Test
    fun `boundsOf encloses points and rounds to one decimal`() {
        val bounds = FRect.boundsOf(floatArrayOf(1.04f, 2f, 5f, 0.96f, 3f, 8.26f))
        assertEquals(FRect(1f, 1f, 5f, 8.3f), bounds)
    }

    @Test
    fun `exactBoundsOf encloses points without rounding`() {
        val bounds = FRect.exactBoundsOf(floatArrayOf(1.04f, 2f, 5f, 0.96f, 3f, 8.26f))
        assertEquals(FRect(1.04f, 0.96f, 5f, 8.26f), bounds)
    }

    @Test
    fun `boundsOf without points is empty`() {
        assertEquals(FRect.EMPTY, FRect.boundsOf(floatArrayOf()))
    }
}
