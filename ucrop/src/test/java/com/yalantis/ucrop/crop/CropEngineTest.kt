package com.yalantis.ucrop.crop

import com.yalantis.ucrop.geometry.FRect
import com.yalantis.ucrop.geometry.Transform2D
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tests for [CropEngine]: setup, limits, gestures and fitting to the frame. */
class CropEngineTest {
    private val delta = 1e-2f

    /** Image 1000x500 in a 400x400 area: frame 400x200 in the middle. */
    private fun engine(): CropEngine = CropEngine(1000f, 500f).also { it.layout(400, 400) }

    @Test
    fun `layout sets frame and centered start position`() {
        val e = engine()
        assertTrue(e.isLaidOut)
        assertEquals(FRect(0f, 100f, 400f, 300f), e.cropRect)
        assertEquals(0.4f, e.currentScale, delta)
        assertEquals(0f, e.transform.tx, delta)
        assertEquals(100f, e.transform.ty, delta)
        assertTrue(e.isImageWrapCropBounds())
    }

    @Test
    fun `layout ignores invalid sizes`() {
        val e = CropEngine(1000f, 500f)
        e.layout(0, 100)
        assertFalse(e.isLaidOut)
    }

    @Test
    fun `scale limits follow the frame and the multiplier`() {
        val e = engine()
        assertEquals(0.2f, e.minScale, delta)
        assertEquals(2f, e.maxScale, delta)
        e.maxScaleMultiplier = 5f
        e.layout(400, 400)
        assertEquals(1f, e.maxScale, delta)
    }

    @Test
    fun `postScale stays within the limits`() {
        val e = engine()
        e.postScale(100f, 200f, 200f)
        assertEquals(0.4f, e.currentScale, delta)
        e.postScale(2f, 200f, 200f)
        assertEquals(0.8f, e.currentScale, delta)
        e.postScale(0.01f, 200f, 200f)
        assertEquals(0.8f, e.currentScale, delta)
        e.postScale(0f, 0f, 0f)
        assertEquals(0.8f, e.currentScale, delta)
    }

    @Test
    fun `zoomInImage and zoomOutImage use absolute scale`() {
        val e = engine()
        e.zoomInImage(1f)
        assertEquals(1f, e.currentScale, delta)
        e.zoomInImage(5f)
        assertEquals(1f, e.currentScale, delta)
        e.zoomOutImage(0.5f)
        assertEquals(0.5f, e.currentScale, delta)
        e.zoomOutImage(0.01f)
        assertEquals(0.5f, e.currentScale, delta)
    }

    @Test
    fun `postRotate and postTranslate change the transformation`() {
        val e = engine()
        e.postRotate(10f)
        assertEquals(10f, e.currentAngle, delta)
        val before = e.transform
        e.postTranslate(0f, 0f)
        assertEquals(before, e.transform)
        e.postTranslate(5f, 6f)
        assertEquals(before.tx + 5f, e.transform.tx, delta)
        e.postRotate(0f)
        assertEquals(10f, e.currentAngle, delta)
    }

    @Test
    fun `a moved image yields a plan and fits afterwards`() {
        val e = engine()
        e.postTranslate(50f, 0f)
        assertFalse(e.isImageWrapCropBounds())
        val plan = e.computeWrapPlan()
        assertNotNull(plan)
        e.applyWrapPlan(plan!!)
        assertTrue(e.isImageWrapCropBounds())
    }

    @Test
    fun `without deviation there is no plan unless forced`() {
        val e = engine()
        assertNull(e.computeWrapPlan())
        assertNotNull(e.computeWrapPlan(force = true))
    }

    @Test
    fun `a rotated image is scaled so that the frame is covered`() {
        val e = engine()
        e.postRotate(30f)
        assertFalse(e.isImageWrapCropBounds())
        e.computeWrapPlan()?.let { e.applyWrapPlan(it) }
        assertTrue(e.isImageWrapCropBounds())
    }

    @Test
    fun `plannedTransform does not change the state`() {
        val e = engine()
        e.postTranslate(80f, 0f)
        val before = e.transform
        val plan = e.computeWrapPlan()!!
        val planned = e.plannedTransform(plan)
        assertEquals(before, e.transform)
        e.setTransform(planned)
        assertTrue(e.isImageWrapCropBounds())
    }

    @Test
    fun `square aspect ratio changes the frame and forces fitting`() {
        val e = engine()
        val rect = e.setAspectRatio(1f)
        assertEquals(FRect(0f, 0f, 400f, 400f), rect)
        assertEquals(1f, e.targetAspectRatio, 0f)
        e.computeWrapPlan(force = true)?.let { e.applyWrapPlan(it) }
        assertTrue(e.isImageWrapCropBounds())
        assertEquals(0.8f, e.currentScale, delta)
    }

    @Test
    fun `aspect ratio 0 means that of the source image`() {
        val e = engine()
        e.setAspectRatio(1f)
        e.setAspectRatio(CropEngine.SOURCE_IMAGE_ASPECT_RATIO)
        assertEquals(2f, e.targetAspectRatio, 0f)
        e.setAspectRatio(Float.NaN)
        assertEquals(2f, e.targetAspectRatio, 0f)
    }

    @Test
    fun `an aspect ratio set before layout is remembered`() {
        val e = CropEngine(1000f, 500f)
        e.setAspectRatio(1f)
        e.layout(400, 400)
        assertEquals(FRect(0f, 0f, 400f, 400f), e.cropRect)
    }

    @Test
    fun `setCropRect adjusts aspect ratio and limits`() {
        val e = engine()
        e.setCropRect(FRect(50f, 100f, 250f, 300f))
        assertEquals(1f, e.targetAspectRatio, 0f)
        assertEquals(0.2f, e.minScale, delta)
        assertEquals(FRect(50f, 100f, 250f, 300f), e.cropRect)
    }

    @Test
    fun `a repeated layout keeps the editing and fits`() {
        val e = engine()
        e.postRotate(15f)
        e.layout(300, 600)
        assertEquals(15f, e.currentAngle, delta)
        assertTrue(e.isImageWrapCropBounds())
    }

    @Test
    fun `rotating the device keeps the selected part of the image`() {
        val e = engine()
        e.zoomInImage(e.currentScale * 2f)
        e.postTranslate(60f, -30f)
        e.postRotate(10f)
        val before = e.selection()
        e.layout(900, 300)
        assertSelection(before, e)
        assertEquals(FRect(150f, 0f, 750f, 300f), e.cropRect)
        e.layout(400, 400)
        assertSelection(before, e)
    }

    @Test
    fun `an untouched image still fills the frame after rotating the device`() {
        val e = engine()
        e.layout(900, 300)
        assertEquals(0.6f, e.currentScale, delta)
        assertEquals(150f, e.transform.tx, delta)
        assertEquals(0f, e.transform.ty, delta)
        assertTrue(e.isImageWrapCropBounds())
    }

    @Test
    fun `a freely dragged frame keeps its selection and only grows with a new size`() {
        val e = engine()
        e.setCropRect(FRect(100f, 150f, 250f, 250f))
        val before = e.selection()
        e.layout(400, 400)
        assertEquals(FRect(100f, 150f, 250f, 250f), e.cropRect)
        e.layout(900, 300)
        assertEquals(1.5f, e.cropRect.width / e.cropRect.height, delta)
        assertSelection(before, e)
    }

    /** Corners of the frame in coordinates of the image, i.e. the part of the image that would be cropped. */
    private fun CropEngine.selection(): FloatArray {
        val t = transform
        val determinant = t.a * t.d - t.b * t.c
        return cropRect.corners().toList().chunked(2).flatMap { (x, y) ->
            val dx = x - t.tx
            val dy = y - t.ty
            listOf((t.d * dx - t.c * dy) / determinant, (t.a * dy - t.b * dx) / determinant)
        }.toFloatArray()
    }

    /** Compares selections with a tolerance of one image pixel, as the frame is rounded to screen pixels. */
    private fun assertSelection(
        expected: FloatArray,
        engine: CropEngine,
    ) = assertArrayEquals(expected, engine.selection(), 1f)

    @Test
    fun `doubleTapTargetScale grows by factors and ends at the maximum`() {
        val e = engine()
        val target = e.doubleTapTargetScale()
        assertTrue(target > e.currentScale)
        assertTrue(target <= e.maxScale)
        e.zoomInImage(e.maxScale)
        assertEquals(e.maxScale, e.doubleTapTargetScale(), delta)
    }

    @Test
    fun `toImageState summarizes frame image rectangle scale and angle`() {
        val e = engine()
        val state = e.toImageState()
        assertEquals(e.cropRect, state.cropRect)
        assertEquals(0.4f, state.currentScale, delta)
        assertEquals(0f, state.currentAngle, delta)
        assertEquals(FRect(0f, 100f, 400f, 300f), state.currentImageRect)
    }

    @Test
    fun `imageCenter and imageCorners follow the transformation`() {
        val e = engine()
        assertEquals(200f, e.imageCenter[0], delta)
        assertEquals(200f, e.imageCenter[1], delta)
        assertEquals(8, e.imageCorners.size)
        e.setTransform(Transform2D.IDENTITY)
        assertEquals(500f, e.imageCenter[0], delta)
    }

    @Test
    fun `fitRect fits portrait and landscape`() {
        assertEquals(FRect(50f, 0f, 150f, 200f), CropEngine.fitRect(200, 200, 0.5f))
        assertEquals(FRect(0f, 75f, 200f, 125f), CropEngine.fitRect(200, 200, 4f))
    }

    @Test
    fun `cropping the untouched image returns every source pixel`() {
        // In the first two areas the fitted frame ends on a fraction of a pixel (measured on a landscape phone),
        // in the last one the rounded image bounds differ from the real ones.
        listOf(Triple(3000, 4000, 1252 to 859), Triple(4000, 3000, 859 to 1252), Triple(3000, 4000, 300 to 333)).forEach { (width, height, area) ->
            val e = CropEngine(width.toFloat(), height.toFloat())
            e.layout(area.first, area.second)
            val state = e.toImageState()
            assertEquals(CropArea(0, 0, width, height), CropMath.cropArea(width, height, state.cropRect, state.currentImageRect))
        }
    }

    @Test
    fun `a square crop stays square when the frame ends on a fraction of a pixel`() {
        val e = CropEngine(3000f, 4000f)
        e.layout(1252, 859)
        e.setAspectRatio(1f)
        e.computeWrapPlan(force = true)?.let { e.applyWrapPlan(it) }
        val state = e.toImageState()
        val area = CropMath.cropArea(3000, 4000, state.cropRect, state.currentImageRect)
        assertEquals(3000, area.width)
        assertEquals(3000, area.height)
    }

    @Test
    fun `rectSidesFromCorners returns width and height`() {
        val sides = CropEngine.rectSidesFromCorners(FRect(0f, 0f, 30f, 40f).corners())
        assertEquals(30f, sides[0], delta)
        assertEquals(40f, sides[1], delta)
    }
}
