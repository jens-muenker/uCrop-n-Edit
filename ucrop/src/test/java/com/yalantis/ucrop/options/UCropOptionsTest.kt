package com.yalantis.ucrop.options

import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import com.yalantis.ucrop.GifOversizeBehavior
import com.yalantis.ucrop.UCrop
import com.yalantis.ucrop.UCropActivity
import com.yalantis.ucrop.gif.QuantizerSettings
import com.yalantis.ucrop.model.AspectRatio
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Tests for [UCropOptions]: default values, reading from the bundle and the initial aspect ratio. */
@RunWith(RobolectricTestRunner::class)
class UCropOptionsTest {
    @Test
    fun `an empty bundle yields the default values`() {
        val options = UCropOptions.fromBundle(Bundle())
        assertNull(options.inputUri)
        assertNull(options.outputUri)
        assertEquals(Bitmap.CompressFormat.JPEG, options.compressFormat)
        assertEquals(90, options.compressQuality)
        assertEquals(listOf(UCropActivity.SCALE, UCropActivity.ROTATE, UCropActivity.ALL), options.allowedGestures)
        assertTrue(options.showBottomControls)
        assertTrue(options.aspectRatioSelectable)
        assertNull(options.cropFrameStrokePx)
        assertEquals(TitleAlignment.Center, options.toolbarTitleAlignment)
        assertEquals(0, options.maxResultWidth)
        assertTrue(options.brightnessEnabled && options.contrastEnabled && options.saturationEnabled && options.sharpnessEnabled)
        assertEquals(0f, options.initialAspectRatio, 0f)
    }

    @Test
    fun `values from the bundle are adopted`() {
        val bundle =
            Bundle().apply {
                putParcelable(UCrop.EXTRA_INPUT_URI, Uri.parse("file:///a"))
                putParcelable(UCrop.EXTRA_OUTPUT_URI, Uri.parse("file:///b"))
                putString(UCrop.Options.EXTRA_COMPRESSION_FORMAT_NAME, "PNG")
                putInt(UCrop.Options.EXTRA_COMPRESSION_QUALITY, 40)
                putIntArray(UCrop.Options.EXTRA_ALLOWED_GESTURES, intArrayOf(0, 0, 0))
                putInt(UCrop.Options.EXTRA_CROP_FRAME_STROKE_WIDTH, 5)
                putInt(UCrop.Options.EXTRA_CROP_GRID_STROKE_WIDTH, 6)
                putBoolean(UCrop.Options.EXTRA_HIDE_BOTTOM_CONTROLS, true)
                putBoolean(UCrop.Options.EXTRA_FREE_STYLE_CROP, true)
                putInt(UCrop.EXTRA_MAX_SIZE_X, 300)
                putInt(UCrop.EXTRA_MAX_SIZE_Y, 400)
                putBundle(UCropOptions.EXTRA_BUNDLE_KEY, Bundle().apply { putString("a", "b") })
                putString(UCrop.Options.EXTRA_UCROP_TITLE_TEXT_TOOLBAR, "My title")
            }
        val options = UCropOptions.fromBundle(bundle)
        assertEquals(Uri.parse("file:///a"), options.inputUri)
        assertEquals(Uri.parse("file:///b"), options.outputUri)
        assertEquals(Bitmap.CompressFormat.PNG, options.compressFormat)
        assertEquals(40, options.compressQuality)
        assertEquals(listOf(0, 0, 0), options.allowedGestures)
        assertEquals(5, options.cropFrameStrokePx)
        assertEquals(6, options.gridStrokePx)
        assertFalse(options.showBottomControls)
        assertTrue(options.freestyleCrop)
        assertEquals(300, options.maxResultWidth)
        assertEquals(400, options.maxResultHeight)
        assertEquals("b", options.extraBundle?.getString("a"))
        assertEquals("My title", options.toolbarTitle)
    }

    @Test
    fun `keeping the GIF animation is opt in`() {
        assertFalse(UCropOptions.fromBundle(Bundle()).gif.keepAnimation)
        val bundle = Bundle().apply { putBoolean(UCrop.Options.EXTRA_KEEP_GIF_ANIMATION, true) }
        assertTrue(UCropOptions.fromBundle(bundle).gif.keepAnimation)
    }

    @Test
    fun `every GIF setting can be set through the public options`() {
        assertEquals(GifSettings(), UCropOptions.fromBundle(Bundle()).gif)
        val public = UCrop.Options()
        public.setKeepGifAnimation(true)
        public.setGifPreviewAnimated(true)
        public.setGifPreviewMaxMemory(1000)
        public.setGifMaxFileSize(2000)
        public.setGifMaxCanvasPixels(3000)
        public.setGifOversizeBehavior(GifOversizeBehavior.SAVE_FIRST_FRAME)
        public.setGifDithering(true)
        public.setGifMaxColors(16)
        public.setGifAlphaThreshold(10)
        public.setGifSpeed(2f)
        public.setGifLoopCount(UCrop.Options.GIF_PLAY_ONCE)
        public.setGifFrameStep(3)
        val expected =
            GifSettings(true, true, 1000, 2000, 3000, GifOversizeBehavior.SAVE_FIRST_FRAME, QuantizerSettings(16, 10, true), 2f, GifSettings.PLAY_ONCE, 3)
        assertEquals(expected, UCropOptions.fromBundle(public.optionBundle).gif)
    }

    @Test
    fun `GIF settings out of range are brought into range`() {
        val public = UCrop.Options()
        public.setGifPreviewMaxMemory(0)
        public.setGifMaxFileSize(-1)
        public.setGifMaxCanvasPixels(0)
        public.setGifMaxColors(1000)
        public.setGifAlphaThreshold(-5)
        public.setGifSpeed(Float.NaN)
        public.setGifLoopCount(-9)
        public.setGifFrameStep(0)
        val gif = GifSettings.fromBundle(public.optionBundle)
        assertEquals(GifSettings(colors = QuantizerSettings(alphaThreshold = 0), loopCount = GifSettings.PLAY_ONCE), gif)
    }

    @Test
    fun `only settings that change frames force re-encoding`() {
        assertFalse(GifSettings(keepAnimation = true, colors = QuantizerSettings(dithering = true)).altersAnimation)
        assertTrue(GifSettings(speed = 2f).altersAnimation)
        assertTrue(GifSettings(loopCount = 0).altersAnimation)
        assertTrue(GifSettings(frameStep = 2).altersAnimation)
        assertTrue(GifSettings(colors = QuantizerSettings(maxColors = 8)).altersAnimation)
    }

    @Test
    fun `rotation can be disabled through the public options`() {
        assertTrue(UCropOptions.fromBundle(Bundle()).rotationEnabled)
        val bundle = Bundle().apply { putBoolean(UCrop.Options.EXTRA_ROTATION, false) }
        assertFalse(UCropOptions.fromBundle(bundle).rotationEnabled)
    }

    @Test
    fun `every rotation and zoom control can be switched off`() {
        val public = UCrop.Options()
        public.setRotationWheelEnabled(false)
        public.setRotationQuarterTurnButtonEnabled(false)
        public.setRotationResetButtonEnabled(false)
        public.setRotationGestureEnabled(false)
        public.setScaleEnabled(false)
        public.setScaleGestureEnabled(false)
        public.setDoubleTapZoomEnabled(false)
        val options = UCropOptions.fromBundle(public.optionBundle)
        assertFalse(options.rotationWheelEnabled || options.quarterTurnButtonEnabled || options.rotationResetButtonEnabled)
        assertFalse(options.rotationGestureAllowed || options.scaleEnabled || options.scaleGestureAllowed || options.doubleTapZoomEnabled)
    }

    @Test
    fun `maximum size needs width and height`() {
        val options = UCropOptions.fromBundle(Bundle().apply { putInt(UCrop.EXTRA_MAX_SIZE_X, 300) })
        assertEquals(0, options.maxResultWidth)
        assertEquals(0, options.maxResultHeight)
    }

    @Test
    fun `a wrong number of gestures is ignored`() {
        val options = UCropOptions.fromBundle(Bundle().apply { putIntArray(UCrop.Options.EXTRA_ALLOWED_GESTURES, intArrayOf(1, 2)) })
        assertEquals(3, options.allowedGestures.size)
    }

    @Test
    fun `an empty format name falls back to JPEG`() {
        val options = UCropOptions.fromBundle(Bundle().apply { putString(UCrop.Options.EXTRA_COMPRESSION_FORMAT_NAME, "") })
        assertEquals(Bitmap.CompressFormat.JPEG, options.compressFormat)
    }

    @Test
    fun `a fixed aspect ratio locks the choice`() {
        val options = UCropOptions.fromBundle(Bundle().apply { putFloat(UCrop.EXTRA_ASPECT_RATIO_X, 16f); putFloat(UCrop.EXTRA_ASPECT_RATIO_Y, 9f) })
        assertFalse(options.aspectRatioSelectable)
        assertEquals(16f / 9f, options.initialAspectRatio, 1e-4f)
    }

    @Test
    fun `fixed aspect ratio 0 to 0 means source image`() {
        val options = UCropOptions.fromBundle(Bundle().apply { putFloat(UCrop.EXTRA_ASPECT_RATIO_X, 0f); putFloat(UCrop.EXTRA_ASPECT_RATIO_Y, 0f) })
        assertFalse(options.aspectRatioSelectable)
        assertEquals(0f, options.initialAspectRatio, 0f)
    }

    @Test
    fun `the preselected list entry determines the initial aspect ratio`() {
        val bundle =
            Bundle().apply {
                putParcelableArrayList(UCrop.Options.EXTRA_ASPECT_RATIO_OPTIONS, arrayListOf(AspectRatio("A", 1f, 1f), AspectRatio("B", 4f, 2f)))
                putInt(UCrop.Options.EXTRA_ASPECT_RATIO_SELECTED_BY_DEFAULT, 1)
            }
        val options = UCropOptions.fromBundle(bundle)
        assertNotNull(options.aspectRatios)
        assertEquals(2f, options.initialAspectRatio, 0f)
    }

    @Test
    fun `an index outside the list falls back to the source image`() {
        val bundle =
            Bundle().apply {
                putParcelableArrayList(UCrop.Options.EXTRA_ASPECT_RATIO_OPTIONS, arrayListOf(AspectRatio("A", 1f, 1f)))
                putInt(UCrop.Options.EXTRA_ASPECT_RATIO_SELECTED_BY_DEFAULT, 5)
            }
        assertEquals(0f, UCropOptions.fromBundle(bundle).initialAspectRatio, 0f)
    }

    @Test
    fun `title alignment follows the gravity`() {
        fun alignment(gravity: Int) = UCropOptions.fromBundle(Bundle().apply { putInt(UCrop.Options.EXTRA_UCROP_TITLE_GRAVITY_TOOLBAR, gravity) }).toolbarTitleAlignment
        assertEquals(TitleAlignment.Start, alignment(Gravity.START))
        assertEquals(TitleAlignment.Start, alignment(Gravity.LEFT))
        assertEquals(TitleAlignment.End, alignment(Gravity.END))
        assertEquals(TitleAlignment.End, alignment(Gravity.RIGHT))
        assertEquals(TitleAlignment.Center, alignment(Gravity.CENTER))
        assertEquals(TitleAlignment.Center, alignment(Gravity.TOP))
    }

    @Test
    fun `ratioOf handles invalid values`() {
        assertEquals(2f, UCropOptions.ratioOf(4f, 2f), 0f)
        assertEquals(0f, UCropOptions.ratioOf(0f, 0f), 0f)
        assertEquals(0f, UCropOptions.ratioOf(1f, 0f), 0f)
    }

    @Test
    fun `equality compares all fields`() {
        val a = UCropOptions(null, null)
        val b = UCropOptions(null, null)
        assertEquals(a, b)
        assertNotEquals(a, b.copy(allowedGestures = listOf(0, 0, 0)))
        assertNotEquals(a, b.copy(compressQuality = 1))
    }
}
