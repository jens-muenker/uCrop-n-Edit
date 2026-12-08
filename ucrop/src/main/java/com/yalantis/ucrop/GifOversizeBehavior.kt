package com.yalantis.ucrop

/**
 * What happens to a GIF that is larger than the limits for editing an animation, see
 * [UCrop.Options.setGifMaxFileSize] and [UCrop.Options.setGifMaxCanvasPixels].
 */
public enum class GifOversizeBehavior {
    /** Cropping fails with an error, so that no animation is lost unnoticed. */
    FAIL,

    /** Only the first frame is saved, in the configured compression format. */
    SAVE_FIRST_FRAME,
}
