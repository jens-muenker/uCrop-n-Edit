package com.yalantis.ucrop.state

import androidx.compose.ui.graphics.ImageBitmap
import com.yalantis.ucrop.UCropActivity
import com.yalantis.ucrop.filter.FilterState
import com.yalantis.ucrop.geometry.FRect
import com.yalantis.ucrop.geometry.Transform2D
import com.yalantis.ucrop.options.UCropOptions
import com.yalantis.ucrop.task.CropResult

/**
 * Tabs of the bottom control bar.
 *
 * @property gestureTabIndex index in [UCropOptions.allowedGestures] that determines which gestures the tab allows
 */
internal enum class ControlTab(
    val gestureTabIndex: Int,
) {
    AspectRatio(2),
    Rotate(1),
    Scale(0),
    Brightness(0),
    Contrast(0),
    Saturation(0),
    Sharpness(0),
}

/**
 * Returns the tabs that have something to offer with the given settings.
 *
 * @param options settings
 */
internal fun visibleTabs(options: UCropOptions): List<ControlTab> =
    buildList {
        if (options.aspectRatioSelectable) add(ControlTab.AspectRatio)
        val rotateControls = options.rotationWheelEnabled || options.quarterTurnButtonEnabled || options.rotationResetButtonEnabled
        if (options.rotationEnabled && rotateControls) add(ControlTab.Rotate)
        if (options.scaleEnabled) add(ControlTab.Scale)
        if (options.brightnessEnabled) add(ControlTab.Brightness)
        if (options.contrastEnabled) add(ControlTab.Contrast)
        if (options.saturationEnabled) add(ControlTab.Saturation)
        if (options.sharpnessEnabled) add(ControlTab.Sharpness)
    }

/**
 * Tab the screen starts with: the aspect ratios if they can be chosen, otherwise zooming. Without a
 * bottom bar the scale tab only decides the allowed gestures, so it stays even if it is switched off.
 *
 * @param options settings
 */
internal fun initialTab(options: UCropOptions): ControlTab {
    if (!options.showBottomControls) return ControlTab.Scale
    val preferred = if (options.aspectRatioSelectable) ControlTab.AspectRatio else ControlTab.Scale
    val tabs = visibleTabs(options)
    return if (preferred in tabs) preferred else tabs.firstOrNull() ?: ControlTab.Scale
}

/**
 * Selectable aspect ratio.
 *
 * @property title label, `null` to display it as `X:Y`
 * @property x width of the ratio
 * @property y height of the ratio
 */
internal data class AspectItem(
    val title: String?,
    val x: Float,
    val y: Float,
) {
    /** Width / height, 0 for the ratio of the source image. */
    val ratio: Float get() = UCropOptions.ratioOf(x, y)

    /** `true` if the source ratio is meant. */
    val isSource: Boolean get() = ratio == 0f

    /** Text for display. */
    val label: String get() = title?.takeIf { it.isNotEmpty() } ?: "${x.toInt()}:${y.toInt()}"

    /** Returns the ratio with swapped sides (landscape to portrait). */
    fun toggled(): AspectItem = if (isSource) this else copy(x = y, y = x)
}

/**
 * Final result of the screen.
 */
internal sealed interface UCropOutcome {
    /**
     * Cropped successfully.
     *
     * @property result location and size of the file
     * @property aspectRatio aspect ratio of the cut-out
     */
    data class Success(
        val result: CropResult,
        val aspectRatio: Float,
    ) : UCropOutcome

    /**
     * Failed.
     *
     * @property error the cause
     */
    data class Failure(
        val error: Throwable,
    ) : UCropOutcome
}

/**
 * Visible state of the crop screen.
 *
 * @property isLoading `true` while the image is loading
 * @property isCropping `true` while the result is being created
 * @property image the displayed image
 * @property imageWidth width of the image in pixels
 * @property imageHeight height of the image in pixels
 * @property transform mapping from the image into the crop area
 * @property cropRect frame in the crop area (the dragged frame while dragging)
 * @property scale current scale
 * @property angle current rotation angle in degrees
 * @property filters values of the image filters
 * @property tab selected tab
 * @property aspectItems selectable aspect ratios
 * @property selectedAspect index of the selected aspect ratio
 * @property scaleGestureEnabled `true` if two-finger zoom is allowed in the selected tab
 * @property rotateGestureEnabled `true` if two-finger rotation is allowed in the selected tab
 * @property outcome result as soon as it is known
 */
internal data class UCropUiState(
    val isLoading: Boolean = true,
    val isCropping: Boolean = false,
    val image: ImageBitmap? = null,
    val imageWidth: Int = 0,
    val imageHeight: Int = 0,
    val transform: Transform2D = Transform2D.IDENTITY,
    val cropRect: FRect = FRect.EMPTY,
    val scale: Float = 1f,
    val angle: Float = 0f,
    val filters: FilterState = FilterState(),
    val tab: ControlTab = ControlTab.AspectRatio,
    val aspectItems: List<AspectItem> = emptyList(),
    val selectedAspect: Int = 0,
    val scaleGestureEnabled: Boolean = false,
    val rotateGestureEnabled: Boolean = false,
    val outcome: UCropOutcome? = null,
) {
    /** `true` while input is blocked. */
    val isBusy: Boolean get() = isLoading || isCropping

    companion object {
        /** Gesture constant: zooming is allowed for [UCropActivity.SCALE] and [UCropActivity.ALL]. */
        fun allowsScale(gesture: Int): Boolean = gesture == UCropActivity.ALL || gesture == UCropActivity.SCALE

        /** Gesture constant: rotating is allowed for [UCropActivity.ROTATE] and [UCropActivity.ALL]. */
        fun allowsRotate(gesture: Int): Boolean = gesture == UCropActivity.ALL || gesture == UCropActivity.ROTATE
    }
}
