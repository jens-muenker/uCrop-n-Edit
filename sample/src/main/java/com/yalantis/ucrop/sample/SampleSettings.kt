package com.yalantis.ucrop.sample

import android.graphics.Bitmap
import android.view.Gravity

/** Choice of the aspect ratio in the sample app. */
enum class RatioMode { Dynamic, Original, Square, Custom }

/** Alignment of the title in the sample app. */
enum class TitleGravity(
    val gravity: Int,
) {
    Start(Gravity.START),
    Center(Gravity.CENTER),
    End(Gravity.END),
}

/**
 * Settings the sample app passes on to uCrop.
 *
 * @property ratioMode kind of aspect ratio
 * @property ratioX width for [RatioMode.Custom]
 * @property ratioY height for [RatioMode.Custom]
 * @property resizeToMaxSize `true` if the result size is limited
 * @property maxWidth maximum width
 * @property maxHeight maximum height
 * @property format file format of the result
 * @property quality quality from 0 to 100
 * @property hideBottomControls hide the bottom bar
 * @property freestyle frame can be dragged freely
 * @property keepGifAnimation animated GIFs stay animated
 * @property gifPreview the editor plays the animation
 * @property gifDithering dithering of reduced colors
 * @property gifSaveFirstFrame oversized GIFs become still images instead of failing
 * @property gifSpeed playback speed as text, empty for default
 * @property gifFrameStep frame step as text, empty for default
 * @property gifMaxColors colors per frame as text, empty for default
 * @property gifAlphaThreshold alpha threshold as text, empty for default
 * @property gifLoopCount loop count as text, empty to keep that of the source
 * @property gifMaxFileMb file limit in MB as text, empty for default
 * @property gifMaxMegapixels canvas limit in megapixels as text, empty for default
 * @property gifPreviewMb memory of the preview in MB as text, empty for default
 * @property rotation the image can be rotated
 * @property rotationWheel rotation wheel is enabled
 * @property quarterTurnButton 90 degree button is enabled
 * @property rotationReset rotation reset button is enabled
 * @property rotationGesture rotation gesture is enabled
 * @property scale zoom is enabled
 * @property scaleGesture zoom gesture is enabled
 * @property doubleTapZoom double tap zoom is enabled
 * @property brightness brightness can be adjusted
 * @property contrast contrast can be adjusted
 * @property saturation saturation can be adjusted
 * @property sharpness sharpness can be adjusted
 * @property titleSize font size of the title as text, empty for default
 * @property titleGravity alignment of the title
 */
data class SampleSettings(
    val ratioMode: RatioMode = RatioMode.Dynamic,
    val ratioX: String = "",
    val ratioY: String = "",
    val resizeToMaxSize: Boolean = false,
    val maxWidth: String = "",
    val maxHeight: String = "",
    val format: Bitmap.CompressFormat = Bitmap.CompressFormat.JPEG,
    val quality: Int = 90,
    val hideBottomControls: Boolean = false,
    val freestyle: Boolean = false,
    val keepGifAnimation: Boolean = true,
    val gifPreview: Boolean = true,
    val gifDithering: Boolean = false,
    val gifSaveFirstFrame: Boolean = false,
    val gifSpeed: String = "",
    val gifFrameStep: String = "",
    val gifMaxColors: String = "",
    val gifAlphaThreshold: String = "",
    val gifLoopCount: String = "",
    val gifMaxFileMb: String = "",
    val gifMaxMegapixels: String = "",
    val gifPreviewMb: String = "",
    val rotation: Boolean = true,
    val rotationWheel: Boolean = true,
    val quarterTurnButton: Boolean = true,
    val rotationReset: Boolean = true,
    val rotationGesture: Boolean = true,
    val scale: Boolean = true,
    val scaleGesture: Boolean = true,
    val doubleTapZoom: Boolean = true,
    val brightness: Boolean = true,
    val contrast: Boolean = true,
    val saturation: Boolean = true,
    val sharpness: Boolean = true,
    val titleSize: String = "",
    val titleGravity: TitleGravity = TitleGravity.Center,
)
