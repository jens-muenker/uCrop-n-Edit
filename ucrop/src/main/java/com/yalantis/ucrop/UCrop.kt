package com.yalantis.ucrop

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap.CompressFormat
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Parcelable
import androidx.activity.result.ActivityResultLauncher
import androidx.annotation.ColorInt
import androidx.annotation.DrawableRes
import androidx.annotation.FloatRange
import androidx.annotation.IntRange
import com.yalantis.ucrop.model.AspectRatio
import java.util.Arrays
import java.util.Locale

/**
 * Created by Oleksii Shliama (https://github.com/shliama).
 *
 *
 * Builder class to ease Intent setup.
 */
public class UCrop private constructor(
    source: Uri,
    destination: Uri,
) {
    private val mCropIntent: Intent = Intent()
    private var mCropOptionsBundle: Bundle

    init {
        mCropOptionsBundle = Bundle()
        mCropOptionsBundle.putParcelable(EXTRA_INPUT_URI, source)
        mCropOptionsBundle.putParcelable(EXTRA_OUTPUT_URI, destination)
    }

    /**
     * Set an aspect ratio for crop bounds.
     * User won't see the menu with other ratios options.
     *
     * @param x aspect ratio X
     * @param y aspect ratio Y
     */
    public fun withAspectRatio(
        x: Float,
        y: Float,
    ): UCrop {
        mCropOptionsBundle.putFloat(EXTRA_ASPECT_RATIO_X, x)
        mCropOptionsBundle.putFloat(EXTRA_ASPECT_RATIO_Y, y)
        return this
    }

    /**
     * Set an aspect ratio for crop bounds that is evaluated from source image width and height.
     * User won't see the menu with other ratios options.
     */
    public fun useSourceImageAspectRatio(): UCrop {
        mCropOptionsBundle.putFloat(EXTRA_ASPECT_RATIO_X, 0f)
        mCropOptionsBundle.putFloat(EXTRA_ASPECT_RATIO_Y, 0f)
        return this
    }

    /**
     * Set maximum size for result cropped image. Maximum size cannot be less then {@value MIN_SIZE}
     *
     * @param width  max cropped image width
     * @param height max cropped image height
     */
    public fun withMaxResultSize(
        @IntRange(from = MIN_SIZE.toLong()) width: Int,
        @IntRange(from = MIN_SIZE.toLong()) height: Int,
    ): UCrop {
        var width = width
        var height = height
        if (width < MIN_SIZE) {
            width = MIN_SIZE
        }
        if (height < MIN_SIZE) {
            height = MIN_SIZE
        }
        mCropOptionsBundle.putInt(EXTRA_MAX_SIZE_X, width)
        mCropOptionsBundle.putInt(EXTRA_MAX_SIZE_Y, height)
        return this
    }

    public fun withOptions(options: Options): UCrop {
        mCropOptionsBundle.putAll(options.optionBundle)
        return this
    }

    /**
     * Launch the crop Intent from a ActivityResultLauncher
     *
     * @param activityResult ActivityResult to receive result
     */
    public fun start(
        context: Context,
        activityResult: ActivityResultLauncher<Intent>,
    ) {
        activityResult.launch(getIntent(context))
    }

    /**
     * Launch the crop Intent from a ActivityResultLauncher
     *
     * @param activityResult ActivityResult to receive result
     * @param extra          Extra Bundle to pass to the Activity
     */
    public fun startWithExtra(
        context: Context,
        activityResult: ActivityResultLauncher<Intent>,
        extra: Bundle,
    ) {
        activityResult.launch(getIntent(context, extra))
    }

    /**
     * Get Intent to start [UCropActivity]
     *
     * @return Intent for [UCropActivity]
     */
    public fun getIntent(context: Context): Intent {
        mCropIntent.setClass(context, UCropActivity::class.java)
        mCropIntent.putExtras(mCropOptionsBundle)
        return mCropIntent
    }

    /**
     * Get Intent to start [UCropActivity] with extra bundle
     *
     * @return Intent for [UCropActivity]
     */
    public fun getIntent(
        context: Context,
        extra: Bundle,
    ): Intent {
        mCropIntent.setClass(context, UCropActivity::class.java)
        mCropIntent.putExtras(mCropOptionsBundle)
        mCropIntent.putExtra("EXTRA-BUNDLE", extra)
        return mCropIntent
    }

    /**
     * Get Fragment [UCropFragment]
     *
     * @return Fragment of [UCropFragment]
     */
    public val fragment: UCropFragment
        get() = UCropFragment.newInstance(mCropOptionsBundle)

    public fun getFragment(bundle: Bundle): UCropFragment {
        mCropOptionsBundle = bundle
        return fragment
    }

    /**
     * Class that helps to setup advanced configs that are not commonly used.
     * Use it with method [.withOptions]
     */
    public class Options {
        public val optionBundle: Bundle = Bundle()

        /**
         * Set one of [android.graphics.Bitmap.CompressFormat] that will be used to save resulting Bitmap.
         */
        public fun setCompressionFormat(format: CompressFormat) {
            optionBundle.putString(EXTRA_COMPRESSION_FORMAT_NAME, format.name)
        }

        /**
         * Set compression quality [0-100] that will be used to save resulting Bitmap.
         */
        public fun setCompressionQuality(
            @IntRange(from = 0) compressQuality: Int,
        ) {
            optionBundle.putInt(EXTRA_COMPRESSION_QUALITY, compressQuality)
        }

        /**
         * Choose what set of gestures will be enabled on each tab - if any.
         */
        public fun setAllowedGestures(
            @UCropActivity.GestureTypes tabScale: Int,
            @UCropActivity.GestureTypes tabRotate: Int,
            @UCropActivity.GestureTypes tabAspectRatio: Int,
        ) {
            optionBundle.putIntArray(
                EXTRA_ALLOWED_GESTURES,
                intArrayOf(tabScale, tabRotate, tabAspectRatio),
            )
        }

        /**
         * This method sets multiplier that is used to calculate max image scale from min image scale.
         *
         * @param maxScaleMultiplier - (minScale * maxScaleMultiplier) = maxScale
         */
        public fun setMaxScaleMultiplier(
            @FloatRange(
                from = 1.0,
                fromInclusive = false,
            ) maxScaleMultiplier: Float,
        ) {
            optionBundle.putFloat(EXTRA_MAX_SCALE_MULTIPLIER, maxScaleMultiplier)
        }

        /**
         * This method sets animation duration for image to wrap the crop bounds
         *
         * @param durationMillis - duration in milliseconds
         */
        public fun setImageToCropBoundsAnimDuration(
            @IntRange(from = MIN_SIZE.toLong()) durationMillis: Int,
        ) {
            optionBundle.putInt(EXTRA_IMAGE_TO_CROP_BOUNDS_ANIM_DURATION, durationMillis)
        }

        /**
         * Setter for max size for both width and height of bitmap that will be decoded from an input Uri and used in the view.
         *
         * @param maxBitmapSize - size in pixels
         */
        public fun setMaxBitmapSize(
            @IntRange(from = MIN_SIZE.toLong()) maxBitmapSize: Int,
        ) {
            optionBundle.putInt(EXTRA_MAX_BITMAP_SIZE, maxBitmapSize)
        }

        /**
         * @param color - desired color of dimmed area around the crop bounds
         */
        public fun setDimmedLayerColor(
            @ColorInt color: Int,
        ) {
            optionBundle.putInt(EXTRA_DIMMED_LAYER_COLOR, color)
        }

        /**
         * @param isCircle - set it to true if you want dimmed layer to have an circle inside
         */
        public fun setCircleDimmedLayer(isCircle: Boolean) {
            optionBundle.putBoolean(EXTRA_CIRCLE_DIMMED_LAYER, isCircle)
        }

        /**
         * @param show - set to true if you want to see a crop frame rectangle on top of an image
         */
        public fun setShowCropFrame(show: Boolean) {
            optionBundle.putBoolean(EXTRA_SHOW_CROP_FRAME, show)
        }

        /**
         * @param color - desired color of crop frame
         */
        public fun setCropFrameColor(
            @ColorInt color: Int,
        ) {
            optionBundle.putInt(EXTRA_CROP_FRAME_COLOR, color)
        }

        /**
         * @param width - desired width of crop frame line in pixels
         */
        public fun setCropFrameStrokeWidth(
            @IntRange(from = 0) width: Int,
        ) {
            optionBundle.putInt(EXTRA_CROP_FRAME_STROKE_WIDTH, width)
        }

        /**
         * @param show - set to true if you want to see a crop grid/guidelines on top of an image
         */
        public fun setShowCropGrid(show: Boolean) {
            optionBundle.putBoolean(EXTRA_SHOW_CROP_GRID, show)
        }

        /**
         * @param count - crop grid rows count.
         */
        public fun setCropGridRowCount(
            @IntRange(from = 0) count: Int,
        ) {
            optionBundle.putInt(EXTRA_CROP_GRID_ROW_COUNT, count)
        }

        /**
         * @param count - crop grid columns count.
         */
        public fun setCropGridColumnCount(
            @IntRange(from = 0) count: Int,
        ) {
            optionBundle.putInt(EXTRA_CROP_GRID_COLUMN_COUNT, count)
        }

        /**
         * @param color - desired color of crop grid/guidelines
         */
        public fun setCropGridColor(
            @ColorInt color: Int,
        ) {
            optionBundle.putInt(EXTRA_CROP_GRID_COLOR, color)
        }

        /**
         * @param color - desired color of crop grid/guidelines corner
         */
        public fun setCropGridCornerColor(
            @ColorInt color: Int,
        ) {
            optionBundle.putInt(EXTRA_CROP_GRID_CORNER_COLOR, color)
        }

        /**
         * @param width - desired width of crop grid lines in pixels
         */
        public fun setCropGridStrokeWidth(
            @IntRange(from = 0) width: Int,
        ) {
            optionBundle.putInt(EXTRA_CROP_GRID_STROKE_WIDTH, width)
        }

        /**
         * @param gravity - desired text for Toolbar title alignment mode
         * @see android.view.Gravity
         */
        public fun setToolbarTitleTextGravity(gravity: Int) {
            optionBundle.putInt(EXTRA_UCROP_TITLE_GRAVITY_TOOLBAR, gravity)
        }

        /**
         * @param textSize - desired text for Toolbar title text size
         */
        public fun setToolbarTitleTextSize(textSize: Float) {
            optionBundle.putFloat(EXTRA_UCROP_TITLE_SIZE_TOOLBAR, textSize)
        }

        /**
         * @param color - desired resolved color of the toolbar
         */
        public fun setToolbarColor(
            @ColorInt color: Int,
        ) {
            optionBundle.putInt(EXTRA_TOOL_BAR_COLOR, color)
        }

        /**
         * @param color - desired resolved color of the statusbar
         */
        public fun setStatusBarColor(
            @ColorInt color: Int,
        ) {
            optionBundle.putInt(EXTRA_STATUS_BAR_COLOR, color)
        }

        /**
         * @param color - desired resolved color of the active and selected widget and progress wheel middle line (default is white)
         */
        public fun setActiveControlsWidgetColor(
            @ColorInt color: Int,
        ) {
            optionBundle.putInt(EXTRA_UCROP_COLOR_CONTROLS_WIDGET_ACTIVE, color)
        }

        /**
         * @param color - desired resolved color of Toolbar text and buttons (default is darker orange)
         */
        public fun setToolbarWidgetColor(
            @ColorInt color: Int,
        ) {
            optionBundle.putInt(EXTRA_UCROP_WIDGET_COLOR_TOOLBAR, color)
        }

        /**
         * @param text - desired text for Toolbar title
         */
        public fun setToolbarTitle(text: String?) {
            optionBundle.putString(EXTRA_UCROP_TITLE_TEXT_TOOLBAR, text)
        }

        /**
         * @param drawable - desired drawable for the Toolbar left cancel icon
         */
        public fun setToolbarCancelDrawable(
            @DrawableRes drawable: Int,
        ) {
            optionBundle.putInt(EXTRA_UCROP_WIDGET_CANCEL_DRAWABLE, drawable)
        }

        /**
         * @param drawable - desired drawable for the Toolbar right crop icon
         */
        public fun setToolbarCropDrawable(
            @DrawableRes drawable: Int,
        ) {
            optionBundle.putInt(EXTRA_UCROP_WIDGET_CROP_DRAWABLE, drawable)
        }

        /**
         * @param color - desired resolved color of logo fill (default is darker grey)
         */
        public fun setLogoColor(
            @ColorInt color: Int,
        ) {
            optionBundle.putInt(EXTRA_UCROP_LOGO_COLOR, color)
        }

        /**
         * @param hide - set to true to hide the bottom controls (shown by default)
         */
        public fun setHideBottomControls(hide: Boolean) {
            optionBundle.putBoolean(EXTRA_HIDE_BOTTOM_CONTROLS, hide)
        }

        /**
         * @param enabled - set to true to let user resize crop bounds (disabled by default)
         */
        public fun setFreeStyleCropEnabled(enabled: Boolean) {
            optionBundle.putBoolean(EXTRA_FREE_STYLE_CROP, enabled)
        }

        /**
         * Pass an ordered list of desired aspect ratios that should be available for a user.
         *
         * @param selectedByDefault - index of aspect ratio option that is selected by default (starts with 0).
         * @param aspectRatio       - list of aspect ratio options that are available to user
         */
        public fun setAspectRatioOptions(
            selectedByDefault: Int,
            vararg aspectRatio: AspectRatio?,
        ) {
            require(selectedByDefault < aspectRatio.size) {
                String.format(
                    Locale.US,
                    "Index [selectedByDefault = %d] (0-based) cannot be higher or equal than aspect ratio options count [count = %d].",
                    selectedByDefault,
                    aspectRatio.size,
                )
            }
            optionBundle.putInt(EXTRA_ASPECT_RATIO_SELECTED_BY_DEFAULT, selectedByDefault)
            optionBundle.putParcelableArrayList(
                EXTRA_ASPECT_RATIO_OPTIONS,
                ArrayList<Parcelable>(
                    Arrays.asList(*aspectRatio),
                ),
            )
        }

        /**
         * @param color - desired background color that should be applied to the root view
         */
        public fun setRootViewBackgroundColor(
            @ColorInt color: Int,
        ) {
            optionBundle.putInt(EXTRA_UCROP_ROOT_VIEW_BACKGROUND_COLOR, color)
        }

        /**
         * @param color - desired background color of the wrapper controls (default follows the light or dark theme)
         */
        public fun setWrapperControlsColor(
            @ColorInt color: Int,
        ) {
            optionBundle.putInt(EXTRA_UCROP_WRAPPER_CONTROLS_COLOR, color)
        }

        /**
         * @param color - desired background color of the tab bar (default follows the light or dark theme)
         */
        public fun setTabBarColor(
            @ColorInt color: Int,
        ) {
            optionBundle.putInt(EXTRA_UCROP_TAB_BAR_COLOR, color)
        }

        /**
         * @param color - desired color of the icons of the unselected tabs (default follows the tab bar color)
         */
        public fun setTabIconColor(
            @ColorInt color: Int,
        ) {
            optionBundle.putInt(EXTRA_UCROP_TAB_ICON_COLOR, color)
        }

        /**
         * Set an aspect ratio for crop bounds.
         * User won't see the menu with other ratios options.
         *
         * @param x aspect ratio X
         * @param y aspect ratio Y
         */
        public fun withAspectRatio(
            x: Float,
            y: Float,
        ) {
            optionBundle.putFloat(EXTRA_ASPECT_RATIO_X, x)
            optionBundle.putFloat(EXTRA_ASPECT_RATIO_Y, y)
        }

        /**
         * Set an aspect ratio for crop bounds that is evaluated from source image width and height.
         * User won't see the menu with other ratios options.
         */
        public fun useSourceImageAspectRatio() {
            optionBundle.putFloat(EXTRA_ASPECT_RATIO_X, 0f)
            optionBundle.putFloat(EXTRA_ASPECT_RATIO_Y, 0f)
        }

        /**
         * Set maximum size for result cropped image.
         *
         * @param width  max cropped image width
         * @param height max cropped image height
         */
        public fun withMaxResultSize(
            @IntRange(from = MIN_SIZE.toLong()) width: Int,
            @IntRange(from = MIN_SIZE.toLong()) height: Int,
        ) {
            optionBundle.putInt(EXTRA_MAX_SIZE_X, width)
            optionBundle.putInt(EXTRA_MAX_SIZE_Y, height)
        }

        /**
         * @param enabled - set to true to let user change brightness (enabled by default)
         */
        public fun setBrightnessEnabled(enabled: Boolean) {
            optionBundle.putBoolean(EXTRA_BRIGHTNESS, enabled)
        }

        /**
         * @param enabled - set to true to let user change contrast (enabled by default)
         */
        public fun setContrastEnabled(enabled: Boolean) {
            optionBundle.putBoolean(EXTRA_CONTRAST, enabled)
        }

        /**
         * @param enabled - set to true to let user change saturation (enabled by default)
         */
        public fun setSaturationEnabled(enabled: Boolean) {
            optionBundle.putBoolean(EXTRA_SATURATION, enabled)
        }

        /**
         * @param enabled - set to true to let user change sharpness (enabled by default)
         */
        public fun setSharpnessEnabled(enabled: Boolean) {
            optionBundle.putBoolean(EXTRA_SHARPNESS, enabled)
        }

        /**
         * Keeps animated GIFs animated: crop, rotation, maximum size and filters are applied to every frame.
         *
         * The result is then a GIF whatever [setCompressionFormat] and [setCompressionQuality] say, so the
         * destination should be named accordingly. Other sources, including GIFs with a single frame, are
         * saved as configured. All other GIF settings only apply when this is enabled.
         *
         * @param keep `true` to keep the animation (disabled by default)
         */
        public fun setKeepGifAnimation(keep: Boolean) {
            optionBundle.putBoolean(EXTRA_KEEP_GIF_ANIMATION, keep)
        }

        /**
         * Plays the animation in the editor. By default the preview shows the first frame.
         *
         * @param enabled `true` to play the animation
         */
        public fun setGifPreviewAnimated(enabled: Boolean) {
            optionBundle.putBoolean(EXTRA_GIF_PREVIEW_ANIMATED, enabled)
        }

        /**
         * Limits the memory of the animated preview (64 MB by default). Each frame takes 4 bytes per pixel; if
         * they do not fit, the preview shows the first frame.
         *
         * @param bytes the limit, values of 0 or less restore the default
         */
        public fun setGifPreviewMaxMemory(bytes: Int) {
            optionBundle.putInt(EXTRA_GIF_PREVIEW_MAX_MEMORY, bytes)
        }

        /**
         * Largest GIF that is edited as an animation (32 MB by default). The file is held in memory completely.
         *
         * @param bytes the limit, values of 0 or less restore the default
         */
        public fun setGifMaxFileSize(bytes: Int) {
            optionBundle.putInt(EXTRA_GIF_MAX_FILE_SIZE, bytes)
        }

        /**
         * Largest canvas that is edited as an animation (4096 x 4096 by default). The memory of the app
         * limits the canvas as well: on a heap of 192 MB to about 2896 x 2896. Larger files follow
         * [setGifOversizeBehavior].
         *
         * @param pixels width times height, values of 0 or less restore the default
         */
        public fun setGifMaxCanvasPixels(pixels: Int) {
            optionBundle.putInt(EXTRA_GIF_MAX_CANVAS_PIXELS, pixels)
        }

        /**
         * Decides what happens to GIFs above the limits ([GifOversizeBehavior.FAIL] by default).
         *
         * @param behavior fail or save the first frame
         */
        public fun setGifOversizeBehavior(behavior: GifOversizeBehavior) {
            optionBundle.putString(EXTRA_GIF_OVERSIZE_BEHAVIOR, behavior.name)
        }

        /**
         * Smooths gradients when the colors of a frame have to be reduced, at the price of grain and larger files.
         *
         * @param enabled `true` for Floyd-Steinberg dithering (disabled by default)
         */
        public fun setGifDithering(enabled: Boolean) {
            optionBundle.putBoolean(EXTRA_GIF_DITHERING, enabled)
        }

        /**
         * Largest number of colors per frame, fewer colors give smaller files.
         *
         * @param colors from 2 to 256 (the default)
         */
        public fun setGifMaxColors(colors: Int) {
            optionBundle.putInt(EXTRA_GIF_MAX_COLORS, colors)
        }

        /**
         * GIF knows no partial transparency. Pixels with less alpha than this become transparent.
         *
         * @param alpha from 0 (nothing becomes transparent) to 255, 128 by default
         */
        public fun setGifAlphaThreshold(alpha: Int) {
            optionBundle.putInt(EXTRA_GIF_ALPHA_THRESHOLD, alpha)
        }

        /**
         * Changes the playback speed of the result and the preview.
         *
         * @param speed 2 plays twice as fast, 0.5 half as fast; 1 by default
         */
        public fun setGifSpeed(speed: Float) {
            optionBundle.putFloat(EXTRA_GIF_SPEED, speed)
        }

        /**
         * Sets how often the result repeats. Without this call the value of the source is kept.
         *
         * @param count 0 for endless, a positive number of repetitions or [GIF_PLAY_ONCE]
         */
        public fun setGifLoopCount(count: Int) {
            optionBundle.putInt(EXTRA_GIF_LOOP_COUNT, count)
        }

        /**
         * Keeps only every n-th frame to shrink the file. Dropped frames hand their time to the frame before.
         *
         * @param step 1 (the default) keeps all frames
         */
        public fun setGifFrameStep(step: Int) {
            optionBundle.putInt(EXTRA_GIF_FRAME_STEP, step)
        }

        /**
         * Allows hiding every way to rotate the image. Disabling removes the rotate tab and ignores the
         * rotation gesture, regardless of [setAllowedGestures]. The orientation from EXIF is still applied.
         *
         * @param enabled `true` to let the user rotate the image (the default)
         */
        public fun setRotationEnabled(enabled: Boolean) {
            optionBundle.putBoolean(EXTRA_ROTATION, enabled)
        }

        /**
         * Shows the wheel of the rotate tab.
         *
         * @param enabled `true` to allow it (the default)
         */
        public fun setRotationWheelEnabled(enabled: Boolean) {
            optionBundle.putBoolean(EXTRA_ROTATION_WHEEL, enabled)
        }

        /**
         * Shows the button of the rotate tab that turns by 90 degrees.
         *
         * @param enabled `true` to allow it (the default)
         */
        public fun setRotationQuarterTurnButtonEnabled(enabled: Boolean) {
            optionBundle.putBoolean(EXTRA_ROTATION_QUARTER_TURN_BUTTON, enabled)
        }

        /**
         * Shows the button of the rotate tab that resets the rotation.
         *
         * @param enabled `true` to allow it (the default)
         */
        public fun setRotationResetButtonEnabled(enabled: Boolean) {
            optionBundle.putBoolean(EXTRA_ROTATION_RESET_BUTTON, enabled)
        }

        /**
         * Allows rotating with two fingers. When enabled, [setAllowedGestures] decides per tab.
         *
         * @param enabled `true` to allow it (the default)
         */
        public fun setRotationGestureEnabled(enabled: Boolean) {
            optionBundle.putBoolean(EXTRA_ROTATION_GESTURE, enabled)
        }

        /**
         * Allows zooming. Disabling removes the scale tab and ignores pinch and double tap. The image is still
         * scaled automatically so that it fills the frame.
         *
         * @param enabled `true` to allow it (the default)
         */
        public fun setScaleEnabled(enabled: Boolean) {
            optionBundle.putBoolean(EXTRA_SCALE, enabled)
        }

        /**
         * Allows zooming with two fingers. When enabled, [setAllowedGestures] decides per tab.
         *
         * @param enabled `true` to allow it (the default)
         */
        public fun setScaleGestureEnabled(enabled: Boolean) {
            optionBundle.putBoolean(EXTRA_SCALE_GESTURE, enabled)
        }

        /**
         * Allows zooming in with a double tap.
         *
         * @param enabled `true` to allow it (the default)
         */
        public fun setDoubleTapZoomEnabled(enabled: Boolean) {
            optionBundle.putBoolean(EXTRA_DOUBLE_TAP_ZOOM, enabled)
        }

        public companion object {
            public const val EXTRA_COMPRESSION_FORMAT_NAME: String = "$EXTRA_PREFIX.CompressionFormatName"
            public const val EXTRA_COMPRESSION_QUALITY: String = "$EXTRA_PREFIX.CompressionQuality"
            public const val EXTRA_ALLOWED_GESTURES: String = "$EXTRA_PREFIX.AllowedGestures"
            public const val EXTRA_MAX_BITMAP_SIZE: String = "$EXTRA_PREFIX.MaxBitmapSize"
            public const val EXTRA_MAX_SCALE_MULTIPLIER: String = "$EXTRA_PREFIX.MaxScaleMultiplier"
            public const val EXTRA_IMAGE_TO_CROP_BOUNDS_ANIM_DURATION: String =                "$EXTRA_PREFIX.ImageToCropBoundsAnimDuration"
            public const val EXTRA_DIMMED_LAYER_COLOR: String = "$EXTRA_PREFIX.DimmedLayerColor"
            public const val EXTRA_CIRCLE_DIMMED_LAYER: String = "$EXTRA_PREFIX.CircleDimmedLayer"
            public const val EXTRA_SHOW_CROP_FRAME: String = "$EXTRA_PREFIX.ShowCropFrame"
            public const val EXTRA_CROP_FRAME_COLOR: String = "$EXTRA_PREFIX.CropFrameColor"
            public const val EXTRA_CROP_FRAME_STROKE_WIDTH: String = "$EXTRA_PREFIX.CropFrameStrokeWidth"
            public const val EXTRA_SHOW_CROP_GRID: String = "$EXTRA_PREFIX.ShowCropGrid"
            public const val EXTRA_CROP_GRID_ROW_COUNT: String = "$EXTRA_PREFIX.CropGridRowCount"
            public const val EXTRA_CROP_GRID_COLUMN_COUNT: String = "$EXTRA_PREFIX.CropGridColumnCount"
            public const val EXTRA_CROP_GRID_COLOR: String = "$EXTRA_PREFIX.CropGridColor"
            public const val EXTRA_CROP_GRID_CORNER_COLOR: String = "$EXTRA_PREFIX.CropGridCornerColor"
            public const val EXTRA_CROP_GRID_STROKE_WIDTH: String = "$EXTRA_PREFIX.CropGridStrokeWidth"
            public const val EXTRA_TOOL_BAR_COLOR: String = "$EXTRA_PREFIX.ToolbarColor"

            @Deprecated("statusBarColor does not work on Android 15+")
            public const val EXTRA_STATUS_BAR_COLOR: String = "$EXTRA_PREFIX.StatusBarColor"
            public const val EXTRA_UCROP_COLOR_CONTROLS_WIDGET_ACTIVE: String =                "$EXTRA_PREFIX.UcropColorControlsWidgetActive"
            public const val EXTRA_UCROP_WIDGET_COLOR_TOOLBAR: String = "$EXTRA_PREFIX.UcropToolbarWidgetColor"
            public const val EXTRA_UCROP_TITLE_GRAVITY_TOOLBAR: String = "$EXTRA_PREFIX.UcropToolbarTitleGravity"
            public const val EXTRA_UCROP_TITLE_SIZE_TOOLBAR: String = "$EXTRA_PREFIX.UcropToolbarTitleSize"
            public const val EXTRA_UCROP_TITLE_TEXT_TOOLBAR: String = "$EXTRA_PREFIX.UcropToolbarTitleText"
            public const val EXTRA_UCROP_WIDGET_CANCEL_DRAWABLE: String =                "$EXTRA_PREFIX.UcropToolbarCancelDrawable"
            public const val EXTRA_UCROP_WIDGET_CROP_DRAWABLE: String = "$EXTRA_PREFIX.UcropToolbarCropDrawable"
            public const val EXTRA_UCROP_LOGO_COLOR: String = "$EXTRA_PREFIX.UcropLogoColor"
            public const val EXTRA_HIDE_BOTTOM_CONTROLS: String = "$EXTRA_PREFIX.HideBottomControls"
            public const val EXTRA_FREE_STYLE_CROP: String = "$EXTRA_PREFIX.FreeStyleCrop"
            public const val EXTRA_ASPECT_RATIO_SELECTED_BY_DEFAULT: String =                "$EXTRA_PREFIX.AspectRatioSelectedByDefault"
            public const val EXTRA_ASPECT_RATIO_OPTIONS: String = "$EXTRA_PREFIX.AspectRatioOptions"
            public const val EXTRA_UCROP_ROOT_VIEW_BACKGROUND_COLOR: String =                "$EXTRA_PREFIX.UcropRootViewBackgroundColor"
            public const val EXTRA_UCROP_WRAPPER_CONTROLS_COLOR: String =                "$EXTRA_PREFIX.UcropWrapperControlsColor"
            public const val EXTRA_UCROP_TAB_BAR_COLOR: String = "$EXTRA_PREFIX.UcropTabBarColor"
            public const val EXTRA_UCROP_TAB_ICON_COLOR: String = "$EXTRA_PREFIX.UcropTabIconColor"
            public const val EXTRA_BRIGHTNESS: String = "$EXTRA_PREFIX.Brightness"
            public const val EXTRA_CONTRAST: String = "$EXTRA_PREFIX.Contrast"
            public const val EXTRA_SATURATION: String = "$EXTRA_PREFIX.Saturation"
            public const val EXTRA_SHARPNESS: String = "$EXTRA_PREFIX.Sharpness"

            /** Key of [setKeepGifAnimation]. */
            public const val EXTRA_KEEP_GIF_ANIMATION: String = "$EXTRA_PREFIX.KeepGifAnimation"

            /** Key of [setGifPreviewAnimated]. */
            public const val EXTRA_GIF_PREVIEW_ANIMATED: String = "$EXTRA_PREFIX.GifPreviewAnimated"

            /** Key of [setGifPreviewMaxMemory]. */
            public const val EXTRA_GIF_PREVIEW_MAX_MEMORY: String = "$EXTRA_PREFIX.GifPreviewMaxMemory"

            /** Key of [setGifMaxFileSize]. */
            public const val EXTRA_GIF_MAX_FILE_SIZE: String = "$EXTRA_PREFIX.GifMaxFileSize"

            /** Key of [setGifMaxCanvasPixels]. */
            public const val EXTRA_GIF_MAX_CANVAS_PIXELS: String = "$EXTRA_PREFIX.GifMaxCanvasPixels"

            /** Key of [setGifOversizeBehavior]. */
            public const val EXTRA_GIF_OVERSIZE_BEHAVIOR: String = "$EXTRA_PREFIX.GifOversizeBehavior"

            /** Key of [setGifDithering]. */
            public const val EXTRA_GIF_DITHERING: String = "$EXTRA_PREFIX.GifDithering"

            /** Key of [setGifMaxColors]. */
            public const val EXTRA_GIF_MAX_COLORS: String = "$EXTRA_PREFIX.GifMaxColors"

            /** Key of [setGifAlphaThreshold]. */
            public const val EXTRA_GIF_ALPHA_THRESHOLD: String = "$EXTRA_PREFIX.GifAlphaThreshold"

            /** Key of [setGifSpeed]. */
            public const val EXTRA_GIF_SPEED: String = "$EXTRA_PREFIX.GifSpeed"

            /** Key of [setGifLoopCount]. */
            public const val EXTRA_GIF_LOOP_COUNT: String = "$EXTRA_PREFIX.GifLoopCount"

            /** Key of [setGifFrameStep]. */
            public const val EXTRA_GIF_FRAME_STEP: String = "$EXTRA_PREFIX.GifFrameStep"

            /** Value of [setGifLoopCount] for a result that does not repeat. */
            public const val GIF_PLAY_ONCE: Int = -1

            /** Key of [setRotationEnabled]. */
            public const val EXTRA_ROTATION: String = "$EXTRA_PREFIX.Rotation"

            /** Key of [setRotationWheelEnabled]. */
            public const val EXTRA_ROTATION_WHEEL: String = "$EXTRA_PREFIX.RotationWheel"

            /** Key of [setRotationQuarterTurnButtonEnabled]. */
            public const val EXTRA_ROTATION_QUARTER_TURN_BUTTON: String = "$EXTRA_PREFIX.RotationQuarterTurnButton"

            /** Key of [setRotationResetButtonEnabled]. */
            public const val EXTRA_ROTATION_RESET_BUTTON: String = "$EXTRA_PREFIX.RotationResetButton"

            /** Key of [setRotationGestureEnabled]. */
            public const val EXTRA_ROTATION_GESTURE: String = "$EXTRA_PREFIX.RotationGesture"

            /** Key of [setScaleEnabled]. */
            public const val EXTRA_SCALE: String = "$EXTRA_PREFIX.Scale"

            /** Key of [setScaleGestureEnabled]. */
            public const val EXTRA_SCALE_GESTURE: String = "$EXTRA_PREFIX.ScaleGesture"

            /** Key of [setDoubleTapZoomEnabled]. */
            public const val EXTRA_DOUBLE_TAP_ZOOM: String = "$EXTRA_PREFIX.DoubleTapZoom"
        }
    }

    public companion object {
        public const val REQUEST_CROP: Int = 69
        public const val RESULT_ERROR: Int = 96
        public const val MIN_SIZE: Int = 10
        private const val EXTRA_PREFIX = "com.yalantis.ucrop" // BuildConfig.APPLICATION_ID;
        public const val EXTRA_INPUT_URI: String = "$EXTRA_PREFIX.InputUri"
        public const val EXTRA_OUTPUT_URI: String = "$EXTRA_PREFIX.OutputUri"
        public const val EXTRA_OUTPUT_CROP_ASPECT_RATIO: String = "$EXTRA_PREFIX.CropAspectRatio"
        public const val EXTRA_OUTPUT_IMAGE_WIDTH: String = "$EXTRA_PREFIX.ImageWidth"
        public const val EXTRA_OUTPUT_IMAGE_HEIGHT: String = "$EXTRA_PREFIX.ImageHeight"
        public const val EXTRA_OUTPUT_OFFSET_X: String = "$EXTRA_PREFIX.OffsetX"
        public const val EXTRA_OUTPUT_OFFSET_Y: String = "$EXTRA_PREFIX.OffsetY"
        public const val EXTRA_ERROR: String = "$EXTRA_PREFIX.Error"
        public const val EXTRA_ASPECT_RATIO_X: String = "$EXTRA_PREFIX.AspectRatioX"
        public const val EXTRA_ASPECT_RATIO_Y: String = "$EXTRA_PREFIX.AspectRatioY"
        public const val EXTRA_MAX_SIZE_X: String = "$EXTRA_PREFIX.MaxSizeX"
        public const val EXTRA_MAX_SIZE_Y: String = "$EXTRA_PREFIX.MaxSizeY"

        /**
         * This method creates new Intent builder and sets both source and destination image URIs.
         *
         * @param source      Uri for image to crop
         * @param destination Uri for saving the cropped image
         */
        @JvmStatic
        public fun of(
            source: Uri,
            destination: Uri,
        ): UCrop = UCrop(source, destination)

        /**
         * Retrieve cropped image Uri from the result Intent
         *
         * @param intent crop result intent
         */
        @JvmStatic
        public fun getOutput(intent: Intent): Uri? =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra(EXTRA_OUTPUT_URI, Uri::class.java)
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra(EXTRA_OUTPUT_URI)
            }

        /**
         * Retrieve the width of the cropped image
         *
         * @param intent crop result intent
         */
        public fun getOutputImageWidth(intent: Intent): Int = intent.getIntExtra(EXTRA_OUTPUT_IMAGE_WIDTH, -1)

        /**
         * Retrieve the height of the cropped image
         *
         * @param intent crop result intent
         */
        public fun getOutputImageHeight(intent: Intent): Int = intent.getIntExtra(EXTRA_OUTPUT_IMAGE_HEIGHT, -1)

        /**
         * Retrieve cropped image aspect ratio from the result Intent
         *
         * @param intent crop result intent
         * @return aspect ratio as a floating point value (x:y) - so it will be 1 for 1:1 or 4/3 for 4:3
         */
        public fun getOutputCropAspectRatio(intent: Intent): Float = intent.getFloatExtra(EXTRA_OUTPUT_CROP_ASPECT_RATIO, 0f)

        /**
         * Method retrieves error from the result intent.
         *
         * @param result crop result Intent
         * @return Throwable that could happen while image processing
         */
        @JvmStatic
        public fun getError(result: Intent): Throwable? =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                result.getSerializableExtra(EXTRA_ERROR, Throwable::class.java)
            } else {
                @Suppress("DEPRECATION")
                result.getSerializableExtra(EXTRA_ERROR) as Throwable?
            }
    }
}
