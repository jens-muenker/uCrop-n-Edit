package com.yalantis.ucrop

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import androidx.test.core.app.ApplicationProvider
import com.yalantis.ucrop.model.AspectRatio
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Tests for the [UCrop] builder and [UCrop.Options]: every setting ends up under the right key. */
@RunWith(RobolectricTestRunner::class)
class UCropBuilderTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val input = Uri.parse("file:///in.jpg")
    private val output = Uri.parse("file:///out.jpg")

    private fun extras(uCrop: UCrop): Bundle = uCrop.getIntent(context).extras!!

    @Test
    fun `of sets source and destination`() {
        val bundle = extras(UCrop.of(input, output))
        assertEquals(input, bundle.getParcelable<Uri>(UCrop.EXTRA_INPUT_URI))
        assertEquals(output, bundle.getParcelable<Uri>(UCrop.EXTRA_OUTPUT_URI))
    }

    @Test
    fun `the intent points to UCropActivity`() {
        assertEquals(UCropActivity::class.java.name, UCrop.of(input, output).getIntent(context).component?.className)
    }

    @Test
    fun `getIntent with extra passes the bundle on`() {
        val extra = Bundle().apply { putString("k", "v") }
        val intent = UCrop.of(input, output).getIntent(context, extra)
        assertEquals("v", intent.getBundleExtra("EXTRA-BUNDLE")?.getString("k"))
    }

    @Test
    fun `aspect ratio and maximum size`() {
        val bundle = extras(UCrop.of(input, output).withAspectRatio(16f, 9f).withMaxResultSize(500, 600))
        assertEquals(16f, bundle.getFloat(UCrop.EXTRA_ASPECT_RATIO_X), 0f)
        assertEquals(9f, bundle.getFloat(UCrop.EXTRA_ASPECT_RATIO_Y), 0f)
        assertEquals(500, bundle.getInt(UCrop.EXTRA_MAX_SIZE_X))
        assertEquals(600, bundle.getInt(UCrop.EXTRA_MAX_SIZE_Y))
    }

    @Test
    fun `a maximum size below the minimum is raised`() {
        val bundle = extras(UCrop.of(input, output).withMaxResultSize(1, 2))
        assertEquals(UCrop.MIN_SIZE, bundle.getInt(UCrop.EXTRA_MAX_SIZE_X))
        assertEquals(UCrop.MIN_SIZE, bundle.getInt(UCrop.EXTRA_MAX_SIZE_Y))
    }

    @Test
    fun `useSourceImageAspectRatio sets 0 to 0`() {
        val bundle = extras(UCrop.of(input, output).useSourceImageAspectRatio())
        assertEquals(0f, bundle.getFloat(UCrop.EXTRA_ASPECT_RATIO_X, -1f), 0f)
        assertEquals(0f, bundle.getFloat(UCrop.EXTRA_ASPECT_RATIO_Y, -1f), 0f)
    }

    @Test
    fun `the fragment receives the settings as arguments`() {
        val fragment = UCrop.of(input, output).withAspectRatio(1f, 1f).fragment
        assertEquals(1f, fragment.arguments!!.getFloat(UCrop.EXTRA_ASPECT_RATIO_X), 0f)
        val other = Bundle().apply { putString("x", "y") }
        assertEquals("y", UCrop.of(input, output).getFragment(other).arguments!!.getString("x"))
    }

    @Test
    fun `all options end up in the bundle`() {
        val options = UCrop.Options()
        options.setCompressionFormat(Bitmap.CompressFormat.PNG)
        options.setCompressionQuality(55)
        options.setAllowedGestures(UCropActivity.NONE, UCropActivity.SCALE, UCropActivity.ROTATE)
        options.setMaxScaleMultiplier(4f)
        options.setImageToCropBoundsAnimDuration(300)
        options.setMaxBitmapSize(640)
        options.setDimmedLayerColor(1)
        options.setCircleDimmedLayer(true)
        options.setShowCropFrame(false)
        options.setCropFrameColor(2)
        options.setCropFrameStrokeWidth(3)
        options.setShowCropGrid(false)
        options.setCropGridRowCount(4)
        options.setCropGridColumnCount(5)
        options.setCropGridColor(6)
        options.setCropGridCornerColor(7)
        options.setCropGridStrokeWidth(8)
        options.setToolbarTitleTextGravity(9)
        options.setToolbarTitleTextSize(10f)
        options.setToolbarColor(11)
        options.setStatusBarColor(12)
        options.setActiveControlsWidgetColor(13)
        options.setToolbarWidgetColor(14)
        options.setToolbarTitle("Title")
        options.setToolbarCancelDrawable(15)
        options.setToolbarCropDrawable(16)
        options.setLogoColor(17)
        options.setHideBottomControls(true)
        options.setFreeStyleCropEnabled(true)
        options.setRootViewBackgroundColor(18)
        options.setWrapperControlsColor(19)
        options.setTabBarColor(20)
        options.setTabIconColor(21)
        options.setBrightnessEnabled(false)
        options.setContrastEnabled(false)
        options.setSaturationEnabled(false)
        options.setSharpnessEnabled(false)
        options.withAspectRatio(3f, 4f)
        options.withMaxResultSize(70, 80)

        val bundle = extras(UCrop.of(input, output).withOptions(options))
        assertEquals("PNG", bundle.getString(UCrop.Options.EXTRA_COMPRESSION_FORMAT_NAME))
        assertEquals(55, bundle.getInt(UCrop.Options.EXTRA_COMPRESSION_QUALITY))
        assertEquals(listOf(0, 1, 2), bundle.getIntArray(UCrop.Options.EXTRA_ALLOWED_GESTURES)!!.toList())
        assertEquals(4f, bundle.getFloat(UCrop.Options.EXTRA_MAX_SCALE_MULTIPLIER), 0f)
        assertEquals(300, bundle.getInt(UCrop.Options.EXTRA_IMAGE_TO_CROP_BOUNDS_ANIM_DURATION))
        assertEquals(640, bundle.getInt(UCrop.Options.EXTRA_MAX_BITMAP_SIZE))
        assertEquals(1, bundle.getInt(UCrop.Options.EXTRA_DIMMED_LAYER_COLOR))
        assertTrue(bundle.getBoolean(UCrop.Options.EXTRA_CIRCLE_DIMMED_LAYER))
        assertFalse(bundle.getBoolean(UCrop.Options.EXTRA_SHOW_CROP_FRAME, true))
        assertEquals(2, bundle.getInt(UCrop.Options.EXTRA_CROP_FRAME_COLOR))
        assertEquals(3, bundle.getInt(UCrop.Options.EXTRA_CROP_FRAME_STROKE_WIDTH))
        assertFalse(bundle.getBoolean(UCrop.Options.EXTRA_SHOW_CROP_GRID, true))
        assertEquals(4, bundle.getInt(UCrop.Options.EXTRA_CROP_GRID_ROW_COUNT))
        assertEquals(5, bundle.getInt(UCrop.Options.EXTRA_CROP_GRID_COLUMN_COUNT))
        assertEquals(6, bundle.getInt(UCrop.Options.EXTRA_CROP_GRID_COLOR))
        assertEquals(7, bundle.getInt(UCrop.Options.EXTRA_CROP_GRID_CORNER_COLOR))
        assertEquals(8, bundle.getInt(UCrop.Options.EXTRA_CROP_GRID_STROKE_WIDTH))
        assertEquals(9, bundle.getInt(UCrop.Options.EXTRA_UCROP_TITLE_GRAVITY_TOOLBAR))
        assertEquals(10f, bundle.getFloat(UCrop.Options.EXTRA_UCROP_TITLE_SIZE_TOOLBAR), 0f)
        assertEquals(11, bundle.getInt(UCrop.Options.EXTRA_TOOL_BAR_COLOR))
        @Suppress("DEPRECATION")
        assertEquals(12, bundle.getInt(UCrop.Options.EXTRA_STATUS_BAR_COLOR))
        assertEquals(13, bundle.getInt(UCrop.Options.EXTRA_UCROP_COLOR_CONTROLS_WIDGET_ACTIVE))
        assertEquals(14, bundle.getInt(UCrop.Options.EXTRA_UCROP_WIDGET_COLOR_TOOLBAR))
        assertEquals("Title", bundle.getString(UCrop.Options.EXTRA_UCROP_TITLE_TEXT_TOOLBAR))
        assertEquals(15, bundle.getInt(UCrop.Options.EXTRA_UCROP_WIDGET_CANCEL_DRAWABLE))
        assertEquals(16, bundle.getInt(UCrop.Options.EXTRA_UCROP_WIDGET_CROP_DRAWABLE))
        assertEquals(17, bundle.getInt(UCrop.Options.EXTRA_UCROP_LOGO_COLOR))
        assertTrue(bundle.getBoolean(UCrop.Options.EXTRA_HIDE_BOTTOM_CONTROLS))
        assertTrue(bundle.getBoolean(UCrop.Options.EXTRA_FREE_STYLE_CROP))
        assertEquals(18, bundle.getInt(UCrop.Options.EXTRA_UCROP_ROOT_VIEW_BACKGROUND_COLOR))
        assertEquals(19, bundle.getInt(UCrop.Options.EXTRA_UCROP_WRAPPER_CONTROLS_COLOR))
        assertEquals(20, bundle.getInt(UCrop.Options.EXTRA_UCROP_TAB_BAR_COLOR))
        assertEquals(21, bundle.getInt(UCrop.Options.EXTRA_UCROP_TAB_ICON_COLOR))
        assertFalse(bundle.getBoolean(UCrop.Options.EXTRA_BRIGHTNESS, true))
        assertFalse(bundle.getBoolean(UCrop.Options.EXTRA_CONTRAST, true))
        assertFalse(bundle.getBoolean(UCrop.Options.EXTRA_SATURATION, true))
        assertFalse(bundle.getBoolean(UCrop.Options.EXTRA_SHARPNESS, true))
        assertEquals(3f, bundle.getFloat(UCrop.EXTRA_ASPECT_RATIO_X), 0f)
        assertEquals(80, bundle.getInt(UCrop.EXTRA_MAX_SIZE_Y))
    }

    @Test
    fun `options useSourceImageAspectRatio`() {
        val options = UCrop.Options().apply { useSourceImageAspectRatio() }
        assertEquals(0f, options.optionBundle.getFloat(UCrop.EXTRA_ASPECT_RATIO_X, -1f), 0f)
    }

    @Test
    fun `the aspect ratio list is stored and validated`() {
        val options = UCrop.Options()
        options.setAspectRatioOptions(1, AspectRatio("A", 1f, 1f), AspectRatio("B", 2f, 1f))
        assertEquals(1, options.optionBundle.getInt(UCrop.Options.EXTRA_ASPECT_RATIO_SELECTED_BY_DEFAULT))
        assertEquals(2, options.optionBundle.getParcelableArrayList<AspectRatio>(UCrop.Options.EXTRA_ASPECT_RATIO_OPTIONS)!!.size)
        assertThrows(IllegalArgumentException::class.java) { options.setAspectRatioOptions(2, AspectRatio("A", 1f, 1f)) }
    }

    @Test
    fun `the result is read from the intent`() {
        val intent =
            Intent()
                .putExtra(UCrop.EXTRA_OUTPUT_URI, output)
                .putExtra(UCrop.EXTRA_OUTPUT_IMAGE_WIDTH, 11)
                .putExtra(UCrop.EXTRA_OUTPUT_IMAGE_HEIGHT, 22)
                .putExtra(UCrop.EXTRA_OUTPUT_CROP_ASPECT_RATIO, 1.5f)
                .putExtra(UCrop.EXTRA_ERROR, IllegalStateException("broken"))
        assertEquals(output, UCrop.getOutput(intent))
        assertEquals(11, UCrop.getOutputImageWidth(intent))
        assertEquals(22, UCrop.getOutputImageHeight(intent))
        assertEquals(1.5f, UCrop.getOutputCropAspectRatio(intent), 0f)
        assertEquals("broken", UCrop.getError(intent)?.message)
    }

    @Test
    fun `an empty result returns default values`() {
        val intent = Intent()
        assertNull(UCrop.getOutput(intent))
        assertEquals(-1, UCrop.getOutputImageWidth(intent))
        assertEquals(-1, UCrop.getOutputImageHeight(intent))
        assertEquals(0f, UCrop.getOutputCropAspectRatio(intent), 0f)
        assertNull(UCrop.getError(intent))
    }
}
