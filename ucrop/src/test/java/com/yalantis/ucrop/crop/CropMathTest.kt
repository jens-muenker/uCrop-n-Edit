package com.yalantis.ucrop.crop

import com.yalantis.ucrop.geometry.FRect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tests for [CropMath]: downscale factor, cut-out in image pixels and the decision to crop. */
class CropMathTest {
    @Test
    fun `sourceToViewScale takes the smaller ratio`() {
        assertEquals(4f, CropMath.sourceToViewScale(4000, 2000, 0, 1000, 500), 1e-4f)
        assertEquals(2f, CropMath.sourceToViewScale(4000, 2000, 0, 1000, 1000), 1e-4f)
    }

    @Test
    fun `sourceToViewScale swaps sides at 90 and 270 degrees`() {
        assertEquals(1f, CropMath.sourceToViewScale(4000, 2000, 90, 2000, 4000), 1e-4f)
        assertEquals(1f, CropMath.sourceToViewScale(4000, 2000, 270, 2000, 4000), 1e-4f)
        assertEquals(2f, CropMath.sourceToViewScale(4000, 2000, 180, 2000, 1000), 1e-4f)
    }

    @Test
    fun `maxSizeResizeFactor is 1 without a limit or if everything fits`() {
        val crop = FRect(0f, 0f, 100f, 100f)
        assertEquals(1f, CropMath.maxSizeResizeFactor(crop, 1f, 0, 0), 0f)
        assertEquals(1f, CropMath.maxSizeResizeFactor(crop, 1f, 200, 200), 0f)
    }

    @Test
    fun `maxSizeResizeFactor downscales to the tighter limit`() {
        val crop = FRect(0f, 0f, 400f, 200f)
        assertEquals(0.5f, CropMath.maxSizeResizeFactor(crop, 1f, 200, 200), 1e-4f)
        assertEquals(0.25f, CropMath.maxSizeResizeFactor(crop, 2f, 50, 400), 1e-4f)
    }

    @Test
    fun `cropArea converts screen to image pixels`() {
        val area = CropMath.cropArea(2000, 1000, FRect(100f, 50f, 300f, 150f), FRect(0f, 0f, 400f, 200f))
        assertEquals(CropArea(500, 250, 1000, 500), area)
    }

    @Test
    fun `cropArea limits negative and too large values`() {
        val clamped = CropMath.cropArea(100, 100, FRect(-50f, -50f, 150f, 150f), FRect(0f, 0f, 100f, 100f))
        assertEquals(CropArea(0, 0, 100, 100), clamped)
        val beyond = CropMath.cropArea(100, 100, FRect(200f, 200f, 300f, 300f), FRect(0f, 0f, 100f, 100f))
        assertEquals(CropArea(99, 99, 1, 1), beyond)
    }

    @Test
    fun `cropArea cuts off overhang and keeps a one pixel minimum`() {
        assertEquals(CropArea(80, 80, 20, 20), CropMath.cropArea(100, 100, FRect(80f, 80f, 150f, 150f), FRect(0f, 0f, 100f, 100f)))
        assertEquals(1, CropMath.cropArea(100, 100, FRect(10f, 10f, 10.001f, 10.001f), FRect(0f, 0f, 100f, 100f)).width)
    }

    @Test
    fun `shouldCrop is false if the frame covers the image`() {
        val rect = FRect(0f, 0f, 100f, 100f)
        assertFalse(CropMath.shouldCrop(100, 100, rect, rect, 0f, hasMaxSize = false, hasFilters = false))
    }

    @Test
    fun `shouldCrop is true for deviation rotation maximum size or filters`() {
        val rect = FRect(0f, 0f, 100f, 100f)
        assertTrue(CropMath.shouldCrop(100, 100, rect, FRect(10f, 0f, 100f, 100f), 0f, hasMaxSize = false, hasFilters = false))
        assertTrue(CropMath.shouldCrop(100, 100, rect, rect, 5f, hasMaxSize = false, hasFilters = false))
        assertTrue(CropMath.shouldCrop(100, 100, rect, rect, 0f, hasMaxSize = true, hasFilters = false))
        assertTrue(CropMath.shouldCrop(100, 100, rect, rect, 0f, hasMaxSize = false, hasFilters = true))
    }

    @Test
    fun `shouldCrop tolerates small deviations`() {
        val rect = FRect(0f, 0f, 100f, 100f)
        assertFalse(CropMath.shouldCrop(100, 100, rect, FRect(1f, 1f, 99f, 99f), 0f, hasMaxSize = false, hasFilters = false))
    }

    @Test
    fun `cropArea keeps a square frame square despite rounding differences`() {
        val area = CropMath.cropArea(1332, 2000, FRect(0f, 0f, 1079.9999f, 1080f), FRect(0f, 0f, 1080.0005f, 1621.6f))
        assertEquals(area.width, area.height)
    }
}
