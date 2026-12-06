package com.yalantis.ucrop.gif

import java.io.OutputStream

/**
 * Writes an animated GIF frame by frame.
 *
 * Every frame covers the whole canvas and gets its own color table, so colors of one frame never limit
 * those of another.
 *
 * @property output destination, not closed by the encoder
 * @property width width of all frames
 * @property height height of all frames
 * @param loopCount number of repetitions (0 for endless), `null` to play once
 * @property colors reduction of the colors of each frame
 */
internal class GifEncoder(
    private val output: OutputStream,
    private val width: Int,
    private val height: Int,
    loopCount: Int?,
    private val colors: QuantizerSettings = QuantizerSettings(),
) {
    init {
        require(width in 1..MAX_EDGE && height in 1..MAX_EDGE) { "Invalid GIF size ${width}x$height" }
        output.write("GIF89a".toByteArray(Charsets.US_ASCII))
        writeShort(width)
        writeShort(height)
        output.write(byteArrayOf(0, 0, 0)) // no global color table, no background color, square pixels
        if (loopCount != null) {
            output.write(GifFormat.EXTENSION)
            output.write(GifFormat.APPLICATION)
            output.write(GifFormat.LOOP_APPLICATION.length)
            output.write(GifFormat.LOOP_APPLICATION.toByteArray(Charsets.US_ASCII))
            output.write(byteArrayOf(3, 1))
            writeShort(loopCount)
            output.write(0)
        }
    }

    /**
     * Appends a frame.
     *
     * @param frame a frame of the size of the canvas
     */
    fun addFrame(frame: GifFrame) {
        require(frame.width == width && frame.height == height) { "Frame size differs from the canvas" }
        val image = ColorQuantizer.quantize(frame.pixels, width, colors)
        // Code sizes below 2 are not allowed, so the table has at least four entries.
        var bits = 2
        while ((1 shl bits) < image.colors.size + if (image.transparentIndex != null) 1 else 0) bits++

        output.write(GifFormat.EXTENSION)
        output.write(GifFormat.GRAPHIC_CONTROL)
        output.write(4)
        // The canvas is cleared after each frame, otherwise earlier frames would show through transparent pixels.
        output.write((GifFormat.DISPOSE_BACKGROUND shl 2) or if (image.transparentIndex != null) 1 else 0)
        writeShort(frame.delayCentiseconds)
        output.write(image.transparentIndex ?: 0)
        output.write(0)

        output.write(GifFormat.IMAGE)
        writeShort(0)
        writeShort(0)
        writeShort(width)
        writeShort(height)
        output.write(LOCAL_COLOR_TABLE or (bits - 1))
        for (i in 0 until (1 shl bits)) {
            val color = image.colors.getOrElse(i) { 0 }
            output.write(color shr 16)
            output.write(color shr 8)
            output.write(color)
        }
        LzwEncoder.encode(image.indices, bits, output)
    }

    /** Writes the end of the file. */
    fun finish() {
        output.write(GifFormat.TRAILER)
        output.flush()
    }

    /** Writes two bytes in the little endian order of the format. */
    private fun writeShort(value: Int) {
        output.write(value)
        output.write(value shr 8)
    }

    private companion object {
        /** Flag of the image descriptor for a local color table. */
        const val LOCAL_COLOR_TABLE = 0x80

        /** Largest edge length the format can store. */
        const val MAX_EDGE = 0xFFFF
    }
}
