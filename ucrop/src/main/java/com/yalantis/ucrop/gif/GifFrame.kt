package com.yalantis.ucrop.gif

/**
 * One fully composed frame of an animation.
 *
 * Frames always cover the whole canvas, so that they can be cropped and encoded independently of each
 * other; partial updates and disposal methods of the source are already resolved.
 *
 * @property pixels non-premultiplied ARGB values, row by row
 * @property width width of the canvas
 * @property height height of the canvas
 * @property delayCentiseconds time the frame stays visible, in hundredths of a second
 */
internal class GifFrame(
    val pixels: IntArray,
    val width: Int,
    val height: Int,
    val delayCentiseconds: Int,
)

/** Constants of the GIF89a format that decoder and encoder share. */
internal object GifFormat {
    /** Introduces an extension block. */
    const val EXTENSION: Int = 0x21

    /** Introduces an image descriptor. */
    const val IMAGE: Int = 0x2C

    /** Marks the end of the file. */
    const val TRAILER: Int = 0x3B

    /** Label of the graphic control extension (delay, transparency, disposal). */
    const val GRAPHIC_CONTROL: Int = 0xF9

    /** Label of the application extension that carries the loop count. */
    const val APPLICATION: Int = 0xFF

    /** Identifier of the loop extension introduced by Netscape. */
    const val LOOP_APPLICATION: String = "NETSCAPE2.0"

    /** Longest LZW code in bits. */
    const val MAX_CODE_BITS: Int = 12

    /** Number of LZW codes that fit into [MAX_CODE_BITS]. */
    const val MAX_CODES: Int = 1 shl MAX_CODE_BITS

    /** Largest number of colors of a color table. */
    const val MAX_COLORS: Int = 256

    /** Largest payload of a data sub-block. */
    const val MAX_SUB_BLOCK: Int = 255

    /** Disposal method: clear the area of the frame before drawing the next one. */
    const val DISPOSE_BACKGROUND: Int = 2

    /** Disposal method: restore what was there before the frame. */
    const val DISPOSE_PREVIOUS: Int = 3
}
