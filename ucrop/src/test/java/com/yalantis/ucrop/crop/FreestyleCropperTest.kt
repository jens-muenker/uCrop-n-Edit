package com.yalantis.ucrop.crop

import com.yalantis.ucrop.geometry.FRect
import org.junit.Assert.assertEquals
import org.junit.Test

/** Tests for [FreestyleCropper]: hits on corners and area, and dragging with a minimum size. */
class FreestyleCropperTest {
    private val cropper = FreestyleCropper(touchThreshold = 30f, minSize = 100f)
    private val rect = FRect(100f, 100f, 300f, 300f)
    private val bounds = FRect(0f, 0f, 400f, 400f)

    @Test
    fun `hitTest finds the nearest corner`() {
        assertEquals(0, cropper.hitTest(rect, 105f, 105f))
        assertEquals(1, cropper.hitTest(rect, 295f, 105f))
        assertEquals(2, cropper.hitTest(rect, 295f, 295f))
        assertEquals(3, cropper.hitTest(rect, 105f, 295f))
    }

    @Test
    fun `hitTest inside means move and outside nothing`() {
        assertEquals(FreestyleCropper.HANDLE_MOVE, cropper.hitTest(rect, 200f, 200f))
        assertEquals(FreestyleCropper.HANDLE_NONE, cropper.hitTest(rect, 10f, 10f))
    }

    @Test
    fun `dragging a corner changes two edges`() {
        assertEquals(FRect(120f, 130f, 300f, 300f), cropper.drag(rect, 0, 120f, 130f, 0f, 0f, bounds))
        assertEquals(FRect(100f, 80f, 320f, 300f), cropper.drag(rect, 1, 320f, 80f, 0f, 0f, bounds))
        assertEquals(FRect(100f, 100f, 350f, 350f), cropper.drag(rect, 2, 350f, 350f, 0f, 0f, bounds))
        assertEquals(FRect(50f, 100f, 300f, 350f), cropper.drag(rect, 3, 50f, 350f, 0f, 0f, bounds))
    }

    @Test
    fun `the minimum size is kept per axis`() {
        assertEquals(rect, cropper.drag(rect, 2, 150f, 150f, 0f, 0f, bounds))
        assertEquals(FRect(100f, 100f, 300f, 350f), cropper.drag(rect, 2, 150f, 350f, 0f, 0f, bounds))
    }

    @Test
    fun `moving stays inside the area`() {
        assertEquals(FRect(120f, 110f, 320f, 310f), cropper.drag(rect, FreestyleCropper.HANDLE_MOVE, 120f, 110f, 100f, 100f, bounds))
        assertEquals(rect, cropper.drag(rect, FreestyleCropper.HANDLE_MOVE, 300f, 300f, 100f, 100f, bounds))
    }

    @Test
    fun `an unknown handle changes nothing`() {
        assertEquals(rect, cropper.drag(rect, FreestyleCropper.HANDLE_NONE, 10f, 10f, 0f, 0f, bounds))
    }

    @Test
    fun `clamp limits to the range`() {
        assertEquals(0f, cropper.clamp(-5f, 0f, 10f), 0f)
        assertEquals(10f, cropper.clamp(15f, 0f, 10f), 0f)
        assertEquals(5f, cropper.clamp(5f, 0f, 10f), 0f)
    }
}
