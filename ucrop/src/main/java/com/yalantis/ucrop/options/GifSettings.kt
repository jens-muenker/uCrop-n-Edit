package com.yalantis.ucrop.options

import android.os.Bundle
import com.yalantis.ucrop.GifOversizeBehavior
import com.yalantis.ucrop.UCrop
import com.yalantis.ucrop.gif.GifDecoder
import com.yalantis.ucrop.gif.GifFormat
import com.yalantis.ucrop.gif.QuantizerSettings

/**
 * Everything that concerns animated GIFs.
 *
 * @property keepAnimation animated GIFs are saved as animated GIF
 * @property previewAnimated the editor plays the animation
 * @property previewMaxBytes memory the frames of the preview may take
 * @property maxFileBytes largest file that is edited as an animation
 * @property maxCanvasPixels largest canvas that is edited as an animation
 * @property oversizeBehavior reaction to files above the limits
 * @property colors reduction of the colors of each frame
 * @property speed playback speed, 2 plays twice as fast
 * @property loopCount repetitions (0 for endless, [PLAY_ONCE]), `null` to keep that of the source
 * @property frameStep only every n-th frame is kept
 */
internal data class GifSettings(
    val keepAnimation: Boolean = false,
    val previewAnimated: Boolean = false,
    val previewMaxBytes: Int = DEFAULT_PREVIEW_BYTES,
    val maxFileBytes: Int = DEFAULT_FILE_BYTES,
    val maxCanvasPixels: Int = GifDecoder.DEFAULT_MAX_PIXELS,
    val oversizeBehavior: GifOversizeBehavior = GifOversizeBehavior.FAIL,
    val colors: QuantizerSettings = QuantizerSettings(),
    val speed: Float = 1f,
    val loopCount: Int? = null,
    val frameStep: Int = 1,
) {
    /** `true` if the settings change an animation even when nothing is cut off, so it must not be copied. */
    val altersAnimation: Boolean
        get() = speed != 1f || loopCount != null || frameStep > 1 || colors.maxColors < GifFormat.MAX_COLORS

    companion object {
        /** Value of [loopCount] for an animation that does not repeat. */
        const val PLAY_ONCE: Int = -1

        /** Default of [maxFileBytes]. */
        const val DEFAULT_FILE_BYTES: Int = 32 * 1024 * 1024

        /** Default of [previewMaxBytes]. */
        const val DEFAULT_PREVIEW_BYTES: Int = 64 * 1024 * 1024

        private const val MIN_SPEED = 0.01f
        private const val MAX_SPEED = 100f
        private const val MAX_LOOP_COUNT = 0xFFFF

        /**
         * Reads the settings from a bundle; values out of range are brought into range.
         *
         * @param bundle extras of the activity or arguments of the fragment
         */
        fun fromBundle(bundle: Bundle): GifSettings {
            val options = UCrop.Options
            val speed = bundle.getFloat(options.EXTRA_GIF_SPEED, 1f)
            return GifSettings(
                keepAnimation = bundle.getBoolean(options.EXTRA_KEEP_GIF_ANIMATION, false),
                previewAnimated = bundle.getBoolean(options.EXTRA_GIF_PREVIEW_ANIMATED, false),
                previewMaxBytes = bundle.positive(options.EXTRA_GIF_PREVIEW_MAX_MEMORY, DEFAULT_PREVIEW_BYTES),
                maxFileBytes = bundle.positive(options.EXTRA_GIF_MAX_FILE_SIZE, DEFAULT_FILE_BYTES),
                maxCanvasPixels = bundle.positive(options.EXTRA_GIF_MAX_CANVAS_PIXELS, GifDecoder.DEFAULT_MAX_PIXELS),
                oversizeBehavior =
                    bundle.getString(options.EXTRA_GIF_OVERSIZE_BEHAVIOR)?.let { GifOversizeBehavior.valueOf(it) } ?: GifOversizeBehavior.FAIL,
                colors =
                    QuantizerSettings(
                        maxColors = bundle.getInt(options.EXTRA_GIF_MAX_COLORS, GifFormat.MAX_COLORS).coerceIn(2, GifFormat.MAX_COLORS),
                        alphaThreshold = bundle.getInt(options.EXTRA_GIF_ALPHA_THRESHOLD, QuantizerSettings.DEFAULT_ALPHA_THRESHOLD).coerceIn(0, 255),
                        dithering = bundle.getBoolean(options.EXTRA_GIF_DITHERING, false),
                    ),
                speed = if (speed > 0f && speed.isFinite()) speed.coerceIn(MIN_SPEED, MAX_SPEED) else 1f,
                loopCount =
                    if (bundle.containsKey(options.EXTRA_GIF_LOOP_COUNT)) {
                        bundle.getInt(options.EXTRA_GIF_LOOP_COUNT).coerceIn(PLAY_ONCE, MAX_LOOP_COUNT)
                    } else {
                        null
                    },
                frameStep = bundle.getInt(options.EXTRA_GIF_FRAME_STEP, 1).coerceAtLeast(1),
            )
        }

        private fun Bundle.positive(
            key: String,
            fallback: Int,
        ): Int = getInt(key, fallback).takeIf { it > 0 } ?: fallback
    }
}
