package com.yalantis.ucrop.gif

import java.io.ByteArrayOutputStream

/**
 * Reads a GIF fixture; the files were created with Pillow so that the codec is checked against another
 * implementation.
 *
 * @param name file name below `resources/gif`
 */
internal fun gifFixture(name: String): ByteArray =
    checkNotNull(GifFrame::class.java.classLoader?.getResourceAsStream("gif/$name")) { "Missing fixture $name" }.use { it.readBytes() }

/**
 * Builds GIF files block by block to cover features the encoder never writes.
 *
 * @param width width of the canvas
 * @param height height of the canvas
 * @param colors global color table with four entries as `0xRRGGBB`
 */
internal class GifBuilder(
    width: Int,
    height: Int,
    colors: IntArray,
) {
    private val output = ByteArrayOutputStream()

    init {
        output.write("GIF89a".toByteArray(Charsets.US_ASCII))
        short(width)
        short(height)
        output.write(byteArrayOf(0x81.toByte(), 0, 0))
        colors.forEach {
            output.write(it shr 16)
            output.write(it shr 8)
            output.write(it)
        }
    }

    /**
     * Appends a frame with its graphic control extension.
     *
     * @param left left edge
     * @param top top edge
     * @param width width of the frame
     * @param height height of the frame
     * @param index color index that fills the frame
     * @param disposal disposal method
     */
    fun frame(
        left: Int,
        top: Int,
        width: Int,
        height: Int,
        index: Int,
        disposal: Int,
    ): GifBuilder {
        output.write(byteArrayOf(0x21, 0xF9.toByte(), 4, (disposal shl 2).toByte(), 5, 0, 0, 0))
        output.write(0x2C)
        short(left)
        short(top)
        short(width)
        short(height)
        output.write(0)
        LzwEncoder.encode(ByteArray(width * height) { index.toByte() }, 2, output)
        return this
    }

    /**
     * Appends arbitrary bytes.
     *
     * @param bytes the values
     */
    fun raw(vararg bytes: Int): GifBuilder {
        bytes.forEach { output.write(it) }
        return this
    }

    /** Returns the file without a trailer. */
    fun bytes(): ByteArray = output.toByteArray()

    private fun short(value: Int) {
        output.write(value)
        output.write(value shr 8)
    }
}
