package com.yalantis.ucrop.filter

/**
 * Sharpness filter as a 3x3 convolution on ARGB pixel arrays.
 *
 * Replaces the former RenderScript implementation (`ScriptIntrinsicConvolve3x3`), which new Android
 * versions remove. The kernel is `[0 -s 0; -s 1+4s -s; 0 -s 0]`; edges are handled by repeating the
 * edge pixels. The alpha channel stays unchanged.
 */
internal object SharpnessFilter {
    /**
     * Sharpens an image.
     *
     * @param pixels ARGB pixels (row by row), not modified
     * @param width width in pixels
     * @param height height in pixels
     * @param amount strength, 0 leaves the image unchanged
     * @param checkpoint called before every row; throwing from it aborts the computation, which lets a
     * cancelled caller stop early
     * @return new, sharpened pixel array
     */
    fun apply(
        pixels: IntArray,
        width: Int,
        height: Int,
        amount: Float,
        checkpoint: () -> Unit = {},
    ): IntArray {
        require(pixels.size >= width * height) { "Pixel array is smaller than width times height" }
        if (amount == 0f || width == 0 || height == 0) return pixels.copyOf()
        val out = IntArray(width * height)
        val center = 1f + 4f * amount
        for (y in 0 until height) {
            checkpoint()
            val up = maxOf(y - 1, 0) * width
            val down = minOf(y + 1, height - 1) * width
            val row = y * width
            for (x in 0 until width) {
                val left = maxOf(x - 1, 0)
                val right = minOf(x + 1, width - 1)
                val c = pixels[row + x]
                val l = pixels[row + left]
                val r = pixels[row + right]
                val u = pixels[up + x]
                val d = pixels[down + x]
                out[row + x] =
                    (c and ALPHA_MASK) or
                    (channel(c, l, r, u, d, 16, center, amount) shl 16) or
                    (channel(c, l, r, u, d, 8, center, amount) shl 8) or
                    channel(c, l, r, u, d, 0, center, amount)
            }
        }
        return out
    }

    private fun channel(
        c: Int,
        l: Int,
        r: Int,
        u: Int,
        d: Int,
        shift: Int,
        center: Float,
        amount: Float,
    ): Int {
        val sum =
            ((c shr shift) and 0xFF) * center -
                (((l shr shift) and 0xFF) + ((r shr shift) and 0xFF) + ((u shr shift) and 0xFF) + ((d shr shift) and 0xFF)) * amount
        return Math.round(sum).coerceIn(0, 255)
    }

    private const val ALPHA_MASK = 0xFF000000.toInt()
}

/** Signature of [SharpnessFilter.apply], so that tests can replace the computation. */
internal fun interface Sharpener {
    /** See [SharpnessFilter.apply]. */
    fun apply(
        pixels: IntArray,
        width: Int,
        height: Int,
        amount: Float,
        checkpoint: () -> Unit,
    ): IntArray
}
