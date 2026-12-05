package com.yalantis.ucrop.filter

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tests for [FilterState]: wheel limits and activity. */
class FilterStateTest {
    @Test
    fun `the neutral state is inactive`() {
        val state = FilterState()
        assertFalse(state.isActive)
        assertFalse(state.hasColorAdjustment)
    }

    @Test
    fun `every deviation makes the filter active`() {
        assertTrue(FilterState().withBrightnessDelta(1f).isActive)
        assertTrue(FilterState().withContrastDelta(1f).hasColorAdjustment)
        assertTrue(FilterState().withSaturationDelta(1f).hasColorAdjustment)
        val sharp = FilterState().withSharpnessDelta(0.1f)
        assertTrue(sharp.isActive)
        assertFalse(sharp.hasColorAdjustment)
    }

    @Test
    fun `values are limited to their bounds`() {
        assertEquals(100f, FilterState().withBrightnessDelta(500f).brightness, 0f)
        assertEquals(-100f, FilterState().withBrightnessDelta(-500f).brightness, 0f)
        assertEquals(50f, FilterState().withContrastDelta(500f).contrast, 0f)
        assertEquals(-100f, FilterState().withSaturationDelta(-500f).saturation, 0f)
        assertEquals(5f, FilterState().withSharpnessDelta(50f).sharpness, 0f)
        assertEquals(0f, FilterState().withSharpnessDelta(-5f).sharpness, 0f)
    }

    @Test
    fun `changes add up`() {
        val state = FilterState().withBrightnessDelta(10f).withBrightnessDelta(5f)
        assertEquals(15f, state.brightness, 0f)
    }

    @Test
    fun `toColorMatrix without filters is the identity matrix`() {
        assertEquals(ColorMatrixMath.IDENTITY.toList(), FilterState().toColorMatrix().toList())
    }
}
