package com.yalantis.ucrop.util

import org.junit.Assert.assertEquals
import org.junit.Test

/** Tests for [CubicEasing]: start, end and middle of the curves. */
class CubicEasingTest {
    @Test
    fun `easeOut starts at start and ends at start plus end`() {
        assertEquals(10f, CubicEasing.easeOut(0f, 10f, 5f, 100f), 1e-4f)
        assertEquals(15f, CubicEasing.easeOut(100f, 10f, 5f, 100f), 1e-4f)
    }

    @Test
    fun `easeIn starts slowly`() {
        assertEquals(0f, CubicEasing.easeIn(0f, 0f, 10f, 100f), 1e-4f)
        assertEquals(10f, CubicEasing.easeIn(100f, 0f, 10f, 100f), 1e-4f)
        assertEquals(1.25f, CubicEasing.easeIn(50f, 0f, 10f, 100f), 1e-4f)
    }

    @Test
    fun `easeInOut is at half in the middle`() {
        assertEquals(0f, CubicEasing.easeInOut(0f, 0f, 10f, 100f), 1e-4f)
        assertEquals(5f, CubicEasing.easeInOut(50f, 0f, 10f, 100f), 1e-4f)
        assertEquals(10f, CubicEasing.easeInOut(100f, 0f, 10f, 100f), 1e-4f)
        assertEquals(0.625f, CubicEasing.easeInOut(25f, 0f, 10f, 100f), 1e-4f)
        assertEquals(9.375f, CubicEasing.easeInOut(75f, 0f, 10f, 100f), 1e-4f)
    }
}
