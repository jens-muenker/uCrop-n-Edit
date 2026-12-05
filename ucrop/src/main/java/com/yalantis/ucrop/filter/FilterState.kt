package com.yalantis.ucrop.filter

import kotlin.math.max
import kotlin.math.min

/**
 * Immutable state of the image filters.
 *
 * The value ranges match the former view implementation: brightness and saturation from -100 to
 * 100, contrast from -50 to 50, sharpness from 0 to 5.
 *
 * @property brightness brightness
 * @property contrast contrast
 * @property saturation saturation
 * @property sharpness sharpness
 */
internal data class FilterState(
    val brightness: Float = 0f,
    val contrast: Float = 0f,
    val saturation: Float = 0f,
    val sharpness: Float = 0f,
) {
    /** `true` if at least one filter differs from its neutral value. */
    val isActive: Boolean get() = brightness != 0f || contrast != 0f || saturation != 0f || sharpness != 0f

    /** `true` if a color filter (without sharpness) is active. */
    val hasColorAdjustment: Boolean get() = brightness != 0f || contrast != 0f || saturation != 0f

    /**
     * Changes the brightness.
     *
     * @param delta change, limited to the valid range
     */
    fun withBrightnessDelta(delta: Float): FilterState = copy(brightness = clamp(brightness + delta, MAX_BRIGHTNESS))

    /**
     * Changes the contrast.
     *
     * @param delta change, limited to the valid range
     */
    fun withContrastDelta(delta: Float): FilterState = copy(contrast = clamp(contrast + delta, MAX_CONTRAST))

    /**
     * Changes the saturation.
     *
     * @param delta change, limited to the valid range
     */
    fun withSaturationDelta(delta: Float): FilterState = copy(saturation = clamp(saturation + delta, MAX_SATURATION))

    /**
     * Changes the sharpness.
     *
     * @param delta change, limited to 0 to [MAX_SHARPNESS]
     */
    fun withSharpnessDelta(delta: Float): FilterState = copy(sharpness = min(MAX_SHARPNESS, max(0f, sharpness + delta)))

    /**
     * Creates the combined 4x5 color matrix for brightness, contrast and saturation.
     */
    fun toColorMatrix(): FloatArray = ColorMatrixMath.combined(brightness, contrast, saturation)

    private fun clamp(
        value: Float,
        limit: Float,
    ): Float = min(limit, max(-limit, value))

    companion object {
        /** Limit of the brightness (symmetric). */
        const val MAX_BRIGHTNESS: Float = 100f

        /** Limit of the contrast (symmetric). */
        const val MAX_CONTRAST: Float = 50f

        /** Limit of the saturation (symmetric). */
        const val MAX_SATURATION: Float = 100f

        /** Upper limit of the sharpness. */
        const val MAX_SHARPNESS: Float = 5f
    }
}
