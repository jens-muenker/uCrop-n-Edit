package com.yalantis.ucrop.options

import android.graphics.Bitmap.CompressFormat
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import com.yalantis.ucrop.UCrop
import com.yalantis.ucrop.UCropActivity
import com.yalantis.ucrop.crop.CropEngine
import com.yalantis.ucrop.model.AspectRatio

/**
 * Horizontal alignment of the title in the toolbar.
 */
internal enum class TitleAlignment { Start, Center, End }

/**
 * All settings of the crop screen, read from the options bundle of [UCrop].
 *
 * The bundle keys are those of [UCrop.Options]; missing keys get the default values of the previous
 * implementation. Colors are ARGB values, `null` means "theme default".
 *
 * @property inputUri source of the image
 * @property outputUri destination of the result
 * @property compressFormat file format of the result
 * @property compressQuality quality from 0 to 100
 * @property allowedGestures allowed gestures per tab: scale, rotate, aspect ratio
 * @property maxBitmapSize largest edge length of the loaded image, 0 for automatic
 * @property maxScaleMultiplier factor from the smallest to the largest scale
 * @property wrapAnimationMillis duration of the fitting animation
 * @property freestyleCrop `true` if the frame may be dragged freely
 * @property dimmedColor color of the dimmed area
 * @property circleDimmedLayer `true` for a circular cut-out
 * @property showCropFrame show the frame
 * @property cropFrameColor color of the frame
 * @property cropFrameStrokePx line width of the frame in pixels, `null` for 1 dp
 * @property showCropGrid show the grid
 * @property gridRows rows of the grid
 * @property gridColumns columns of the grid
 * @property gridColor color of the grid
 * @property gridCornerColor color of the corners in freestyle mode
 * @property gridStrokePx line width of the grid in pixels, `null` for 1 dp
 * @property toolbarColor background of the toolbar
 * @property toolbarWidgetColor color of title and icons of the toolbar
 * @property toolbarTitle title, `null` for the default title
 * @property toolbarTitleSizeSp font size of the title in sp
 * @property toolbarTitleAlignment alignment of the title
 * @property cancelDrawableRes icon for cancel, 0 for default
 * @property cropDrawableRes icon for confirm, 0 for default
 * @property activeControlsColor color of the active controls
 * @property logoColor color of the placeholder logo while loading
 * @property rootBackgroundColor background color of the image area
 * @property wrapperControlsColor background color of the bottom control bar
 * @property showBottomControls `false` if the bottom bar is hidden
 * @property fixedAspectRatio fixed aspect ratio (0 for that of the source image), `null` if the user chooses
 * @property aspectRatios selectable aspect ratios, `null` for the default list
 * @property selectedAspectRatioIndex preselected entry of the list
 * @property maxResultWidth maximum width of the result, 0 for unlimited
 * @property maxResultHeight maximum height of the result, 0 for unlimited
 * @property rotationEnabled the user may rotate the image, by wheel, buttons or gesture
 * @property rotationWheelEnabled the rotate tab has a wheel
 * @property quarterTurnButtonEnabled the rotate tab has the 90 degree button
 * @property rotationResetButtonEnabled the rotate tab has the reset button
 * @property rotationGestureAllowed two fingers may rotate the image
 * @property scaleEnabled the user may zoom, by tab, gesture or double tap
 * @property scaleGestureAllowed two fingers may zoom the image
 * @property doubleTapZoomEnabled a double tap zooms in
 * @property brightnessEnabled brightness can be adjusted
 * @property contrastEnabled contrast can be adjusted
 * @property saturationEnabled saturation can be adjusted
 * @property sharpnessEnabled sharpness can be adjusted
 * @property gif handling of animated GIFs
 * @property extraBundle bundle passed through and returned with the result
 */
internal data class UCropOptions(
    val inputUri: Uri?,
    val outputUri: Uri?,
    val compressFormat: CompressFormat = DEFAULT_COMPRESS_FORMAT,
    val compressQuality: Int = DEFAULT_COMPRESS_QUALITY,
    val allowedGestures: List<Int> = listOf(UCropActivity.SCALE, UCropActivity.ROTATE, UCropActivity.ALL),
    val maxBitmapSize: Int = 0,
    val maxScaleMultiplier: Float = CropEngine.DEFAULT_MAX_SCALE_MULTIPLIER,
    val wrapAnimationMillis: Int = DEFAULT_WRAP_ANIMATION_MILLIS,
    val freestyleCrop: Boolean = false,
    val dimmedColor: Int = DEFAULT_DIMMED_COLOR,
    val circleDimmedLayer: Boolean = false,
    val showCropFrame: Boolean = true,
    val cropFrameColor: Int = DEFAULT_FRAME_COLOR,
    val cropFrameStrokePx: Int? = null,
    val showCropGrid: Boolean = true,
    val gridRows: Int = DEFAULT_GRID_LINES,
    val gridColumns: Int = DEFAULT_GRID_LINES,
    val gridColor: Int = DEFAULT_GRID_COLOR,
    val gridCornerColor: Int = DEFAULT_GRID_COLOR,
    val gridStrokePx: Int? = null,
    val toolbarColor: Int = DEFAULT_TOOLBAR_COLOR,
    val toolbarWidgetColor: Int = DEFAULT_TOOLBAR_WIDGET_COLOR,
    val toolbarTitle: String? = null,
    val toolbarTitleSizeSp: Float = DEFAULT_TITLE_SIZE_SP,
    val toolbarTitleAlignment: TitleAlignment = TitleAlignment.Center,
    val cancelDrawableRes: Int = 0,
    val cropDrawableRes: Int = 0,
    val activeControlsColor: Int = DEFAULT_ACTIVE_COLOR,
    val logoColor: Int = DEFAULT_LOGO_COLOR,
    val rootBackgroundColor: Int = DEFAULT_ROOT_BACKGROUND,
    val wrapperControlsColor: Int = DEFAULT_WRAPPER_CONTROLS,
    val showBottomControls: Boolean = true,
    val fixedAspectRatio: Float? = null,
    val aspectRatios: List<AspectRatio>? = null,
    val selectedAspectRatioIndex: Int = 0,
    val maxResultWidth: Int = 0,
    val maxResultHeight: Int = 0,
    val rotationEnabled: Boolean = true,
    val rotationWheelEnabled: Boolean = true,
    val quarterTurnButtonEnabled: Boolean = true,
    val rotationResetButtonEnabled: Boolean = true,
    val rotationGestureAllowed: Boolean = true,
    val scaleEnabled: Boolean = true,
    val scaleGestureAllowed: Boolean = true,
    val doubleTapZoomEnabled: Boolean = true,
    val brightnessEnabled: Boolean = true,
    val contrastEnabled: Boolean = true,
    val saturationEnabled: Boolean = true,
    val sharpnessEnabled: Boolean = true,
    val gif: GifSettings = GifSettings(),
    val extraBundle: Bundle? = null,
) {
    /**
     * Aspect ratio the frame starts with.
     *
     * A fixed ratio takes precedence, then the preselected list entry, then the ratio of the source image.
     */
    val initialAspectRatio: Float
        get() {
            fixedAspectRatio?.let { return it }
            val list = aspectRatios
            if (list != null && selectedAspectRatioIndex in list.indices) {
                return ratioOf(list[selectedAspectRatioIndex].aspectRatioX, list[selectedAspectRatioIndex].aspectRatioY)
            }
            return CropEngine.SOURCE_IMAGE_ASPECT_RATIO
        }

    /** `true` if the user may choose the aspect ratio. */
    val aspectRatioSelectable: Boolean get() = fixedAspectRatio == null

    companion object {
        /** Default compression quality. */
        const val DEFAULT_COMPRESS_QUALITY: Int = 90

        /** Default file format. */
        val DEFAULT_COMPRESS_FORMAT: CompressFormat = CompressFormat.JPEG

        /** Default duration of the fitting animation in milliseconds. */
        const val DEFAULT_WRAP_ANIMATION_MILLIS: Int = 500

        /** Default number of grid lines per direction. */
        const val DEFAULT_GRID_LINES: Int = 2

        /** Default title size in sp. */
        const val DEFAULT_TITLE_SIZE_SP: Float = 20f

        /** Color of the dimmed area. */
        const val DEFAULT_DIMMED_COLOR: Int = 0x8C000000.toInt()

        /** Color of the frame. */
        const val DEFAULT_FRAME_COLOR: Int = 0xFFFFFFFF.toInt()

        /** Color of the grid. */
        const val DEFAULT_GRID_COLOR: Int = 0x80FFFFFF.toInt()

        /** Background of the toolbar. */
        const val DEFAULT_TOOLBAR_COLOR: Int = 0xFFFFFFFF.toInt()

        /** Color of the toolbar elements. */
        const val DEFAULT_TOOLBAR_WIDGET_COLOR: Int = 0xFF000000.toInt()

        /** Color of the active elements. */
        const val DEFAULT_ACTIVE_COLOR: Int = 0xFFFF6300.toInt()

        /** Color of the placeholder logo. */
        const val DEFAULT_LOGO_COLOR: Int = 0x4F212121

        /** Background of the image area. */
        const val DEFAULT_ROOT_BACKGROUND: Int = 0xFF000000.toInt()

        /** Background of the bottom bar. */
        const val DEFAULT_WRAPPER_CONTROLS: Int = 0xFFFFFFFF.toInt()

        /** Number of tabs for which gestures can be configured. */
        const val GESTURE_TAB_COUNT: Int = 3

        /**
         * Reads the settings from a bundle.
         *
         * @param bundle extras of the activity or arguments of the fragment
         */
        fun fromBundle(bundle: Bundle): UCropOptions {
            val gestures = bundle.getIntArray(UCrop.Options.EXTRA_ALLOWED_GESTURES)
            val ratioX = bundle.getFloat(UCrop.EXTRA_ASPECT_RATIO_X, -1f)
            val ratioY = bundle.getFloat(UCrop.EXTRA_ASPECT_RATIO_Y, -1f)
            val fixed = if (ratioX >= 0 && ratioY >= 0) ratioOf(ratioX, ratioY) else null
            val defaults = UCropOptions(null, null)
            return UCropOptions(
                inputUri = bundle.uri(UCrop.EXTRA_INPUT_URI),
                outputUri = bundle.uri(UCrop.EXTRA_OUTPUT_URI),
                compressFormat =
                    bundle
                        .getString(UCrop.Options.EXTRA_COMPRESSION_FORMAT_NAME)
                        ?.takeIf { it.isNotEmpty() }
                        ?.let { CompressFormat.valueOf(it) } ?: DEFAULT_COMPRESS_FORMAT,
                compressQuality = bundle.getInt(UCrop.Options.EXTRA_COMPRESSION_QUALITY, DEFAULT_COMPRESS_QUALITY),
                allowedGestures = if (gestures != null && gestures.size == GESTURE_TAB_COUNT) gestures.toList() else defaults.allowedGestures,
                maxBitmapSize = bundle.getInt(UCrop.Options.EXTRA_MAX_BITMAP_SIZE, 0),
                maxScaleMultiplier = bundle.getFloat(UCrop.Options.EXTRA_MAX_SCALE_MULTIPLIER, CropEngine.DEFAULT_MAX_SCALE_MULTIPLIER),
                wrapAnimationMillis = bundle.getInt(UCrop.Options.EXTRA_IMAGE_TO_CROP_BOUNDS_ANIM_DURATION, DEFAULT_WRAP_ANIMATION_MILLIS),
                freestyleCrop = bundle.getBoolean(UCrop.Options.EXTRA_FREE_STYLE_CROP, false),
                dimmedColor = bundle.getInt(UCrop.Options.EXTRA_DIMMED_LAYER_COLOR, DEFAULT_DIMMED_COLOR),
                circleDimmedLayer = bundle.getBoolean(UCrop.Options.EXTRA_CIRCLE_DIMMED_LAYER, false),
                showCropFrame = bundle.getBoolean(UCrop.Options.EXTRA_SHOW_CROP_FRAME, true),
                cropFrameColor = bundle.getInt(UCrop.Options.EXTRA_CROP_FRAME_COLOR, DEFAULT_FRAME_COLOR),
                cropFrameStrokePx = bundle.optionalInt(UCrop.Options.EXTRA_CROP_FRAME_STROKE_WIDTH),
                showCropGrid = bundle.getBoolean(UCrop.Options.EXTRA_SHOW_CROP_GRID, true),
                gridRows = bundle.getInt(UCrop.Options.EXTRA_CROP_GRID_ROW_COUNT, DEFAULT_GRID_LINES),
                gridColumns = bundle.getInt(UCrop.Options.EXTRA_CROP_GRID_COLUMN_COUNT, DEFAULT_GRID_LINES),
                gridColor = bundle.getInt(UCrop.Options.EXTRA_CROP_GRID_COLOR, DEFAULT_GRID_COLOR),
                gridCornerColor = bundle.getInt(UCrop.Options.EXTRA_CROP_GRID_CORNER_COLOR, DEFAULT_GRID_COLOR),
                gridStrokePx = bundle.optionalInt(UCrop.Options.EXTRA_CROP_GRID_STROKE_WIDTH),
                toolbarColor = bundle.getInt(UCrop.Options.EXTRA_TOOL_BAR_COLOR, DEFAULT_TOOLBAR_COLOR),
                toolbarWidgetColor = bundle.getInt(UCrop.Options.EXTRA_UCROP_WIDGET_COLOR_TOOLBAR, DEFAULT_TOOLBAR_WIDGET_COLOR),
                toolbarTitle = bundle.getString(UCrop.Options.EXTRA_UCROP_TITLE_TEXT_TOOLBAR),
                toolbarTitleSizeSp = bundle.getFloat(UCrop.Options.EXTRA_UCROP_TITLE_SIZE_TOOLBAR, DEFAULT_TITLE_SIZE_SP),
                toolbarTitleAlignment = alignmentOf(bundle.getInt(UCrop.Options.EXTRA_UCROP_TITLE_GRAVITY_TOOLBAR, Gravity.CENTER)),
                cancelDrawableRes = bundle.getInt(UCrop.Options.EXTRA_UCROP_WIDGET_CANCEL_DRAWABLE, 0),
                cropDrawableRes = bundle.getInt(UCrop.Options.EXTRA_UCROP_WIDGET_CROP_DRAWABLE, 0),
                activeControlsColor = bundle.getInt(UCrop.Options.EXTRA_UCROP_COLOR_CONTROLS_WIDGET_ACTIVE, DEFAULT_ACTIVE_COLOR),
                logoColor = bundle.getInt(UCrop.Options.EXTRA_UCROP_LOGO_COLOR, DEFAULT_LOGO_COLOR),
                rootBackgroundColor = bundle.getInt(UCrop.Options.EXTRA_UCROP_ROOT_VIEW_BACKGROUND_COLOR, DEFAULT_ROOT_BACKGROUND),
                wrapperControlsColor = bundle.getInt(UCrop.Options.EXTRA_UCROP_WRAPPER_CONTROLS_COLOR, DEFAULT_WRAPPER_CONTROLS),
                showBottomControls = !bundle.getBoolean(UCrop.Options.EXTRA_HIDE_BOTTOM_CONTROLS, false),
                fixedAspectRatio = fixed,
                aspectRatios = bundle.aspectRatios()?.takeIf { it.isNotEmpty() },
                selectedAspectRatioIndex = bundle.getInt(UCrop.Options.EXTRA_ASPECT_RATIO_SELECTED_BY_DEFAULT, 0),
                maxResultWidth = bundle.getInt(UCrop.EXTRA_MAX_SIZE_X, 0).takeIf { it > 0 && bundle.getInt(UCrop.EXTRA_MAX_SIZE_Y, 0) > 0 } ?: 0,
                maxResultHeight = bundle.getInt(UCrop.EXTRA_MAX_SIZE_Y, 0).takeIf { it > 0 && bundle.getInt(UCrop.EXTRA_MAX_SIZE_X, 0) > 0 } ?: 0,
                rotationEnabled = bundle.getBoolean(UCrop.Options.EXTRA_ROTATION, true),
                rotationWheelEnabled = bundle.getBoolean(UCrop.Options.EXTRA_ROTATION_WHEEL, true),
                quarterTurnButtonEnabled = bundle.getBoolean(UCrop.Options.EXTRA_ROTATION_QUARTER_TURN_BUTTON, true),
                rotationResetButtonEnabled = bundle.getBoolean(UCrop.Options.EXTRA_ROTATION_RESET_BUTTON, true),
                rotationGestureAllowed = bundle.getBoolean(UCrop.Options.EXTRA_ROTATION_GESTURE, true),
                scaleEnabled = bundle.getBoolean(UCrop.Options.EXTRA_SCALE, true),
                scaleGestureAllowed = bundle.getBoolean(UCrop.Options.EXTRA_SCALE_GESTURE, true),
                doubleTapZoomEnabled = bundle.getBoolean(UCrop.Options.EXTRA_DOUBLE_TAP_ZOOM, true),
                brightnessEnabled = bundle.getBoolean(UCrop.Options.EXTRA_BRIGHTNESS, true),
                contrastEnabled = bundle.getBoolean(UCrop.Options.EXTRA_CONTRAST, true),
                saturationEnabled = bundle.getBoolean(UCrop.Options.EXTRA_SATURATION, true),
                sharpnessEnabled = bundle.getBoolean(UCrop.Options.EXTRA_SHARPNESS, true),
                gif = GifSettings.fromBundle(bundle),
                extraBundle = bundle.getBundle(EXTRA_BUNDLE_KEY),
            )
        }

        /**
         * Calculates width / height; invalid values (0 to 0) mean the ratio of the source image.
         *
         * @param x width of the ratio
         * @param y height of the ratio
         */
        fun ratioOf(
            x: Float,
            y: Float,
        ): Float {
            val ratio = x / y
            return if (ratio.isNaN() || ratio.isInfinite()) CropEngine.SOURCE_IMAGE_ASPECT_RATIO else ratio
        }

        private fun alignmentOf(gravity: Int): TitleAlignment =
            when (gravity and Gravity.RELATIVE_HORIZONTAL_GRAVITY_MASK) {
                Gravity.CENTER_HORIZONTAL -> TitleAlignment.Center
                Gravity.START, Gravity.LEFT -> TitleAlignment.Start
                Gravity.END, Gravity.RIGHT -> TitleAlignment.End
                else -> TitleAlignment.Center
            }

        /** Key of the passed-through bundle (unchanged for backwards compatibility). */
        const val EXTRA_BUNDLE_KEY: String = "EXTRA-BUNDLE"

        private fun Bundle.optionalInt(key: String): Int? = if (containsKey(key)) getInt(key) else null

        private fun Bundle.uri(key: String): Uri? =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                getParcelable(key, Uri::class.java)
            } else {
                @Suppress("DEPRECATION")
                getParcelable(key)
            }

        private fun Bundle.aspectRatios(): List<AspectRatio>? =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                getParcelableArrayList(UCrop.Options.EXTRA_ASPECT_RATIO_OPTIONS, AspectRatio::class.java)
            } else {
                @Suppress("DEPRECATION")
                getParcelableArrayList(UCrop.Options.EXTRA_ASPECT_RATIO_OPTIONS)
            }
    }
}
