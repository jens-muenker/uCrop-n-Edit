package com.yalantis.ucrop.gif

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.IOException

/** Tests for [GifDecoder]: frames, delays, disposal methods, extensions and damaged files. */
class GifDecoderTest {
    private val colors = intArrayOf(0x000000, 0xFF0000, 0x00FF00, 0x0000FF)
    private val red = 0xFFFF0000.toInt()
    private val green = 0xFF00FF00.toInt()
    private val blue = 0xFF0000FF.toInt()

    private fun frames(data: ByteArray): List<GifFrame> {
        val decoder = GifDecoder(data)
        return generateSequence { decoder.nextFrame() }.toList()
    }

    /** Expected picture of the fixture animation: a square of 10x10 pixels at [x] on white. */
    private fun square(
        x: Int,
        color: Int,
    ) = IntArray(40 * 20) { if (it % 40 in x until x + 10 && it / 40 in 5..14) color else -1 }

    @Test
    fun `composes the partial frames of an optimized animation`() {
        val decoder = GifDecoder(gifFixture("moving.gif"))
        val frames = generateSequence { decoder.nextFrame() }.toList()
        assertEquals(40 to 20, decoder.width to decoder.height)
        assertEquals(0, decoder.loopCount)
        assertEquals(listOf(10, 20, 30), frames.map { it.delayCentiseconds })
        assertArrayEquals(square(0, red), frames[0].pixels)
        assertArrayEquals(square(10, green), frames[1].pixels)
        assertArrayEquals(square(20, blue), frames[2].pixels)
        assertNull(decoder.nextFrame())
    }

    @Test
    fun `disposal to background clears the area of the frame`() {
        val data = GifBuilder(2, 1, colors).frame(0, 0, 2, 1, 1, 2).frame(1, 0, 1, 1, 2, 0).bytes()
        assertArrayEquals(intArrayOf(0, green), frames(data)[1].pixels)
    }

    @Test
    fun `disposal to previous restores the earlier picture`() {
        val data = GifBuilder(2, 1, colors).frame(0, 0, 2, 1, 1, 1).frame(0, 0, 1, 1, 2, 3).frame(1, 0, 1, 1, 3, 1).bytes()
        val frames = frames(data)
        assertArrayEquals(intArrayOf(green, red), frames[1].pixels)
        assertArrayEquals(intArrayOf(red, blue), frames[2].pixels)
    }

    @Test
    fun `parts outside the canvas are cut off`() {
        val data = GifBuilder(2, 2, colors).frame(1, 1, 2, 2, 1, 2).frame(3, 0, 1, 1, 2, 2).bytes()
        val frames = frames(data)
        assertArrayEquals(intArrayOf(0, 0, 0, red), frames[0].pixels)
        assertArrayEquals(intArrayOf(0, 0, 0, 0), frames[1].pixels)
    }

    @Test
    fun `unknown extensions and short control blocks are skipped`() {
        val data =
            GifBuilder(1, 1, colors)
                .raw(0x21, 0xFE, 2, 65, 66, 0)
                .raw(0x21, 0xF9, 1, 0, 0)
                .raw(0x21, 0xFF, 1, 65, 0)
                .frame(0, 0, 1, 1, 1, 0)
                .raw(0x3B)
                .bytes()
        val decoder = GifDecoder(data)
        assertArrayEquals(intArrayOf(red), decoder.nextFrame()?.pixels)
        assertNull(decoder.nextFrame())
        assertNull(decoder.loopCount)
    }

    @Test
    fun `damaged files are rejected`() {
        assertFalse(GifDecoder.isGif(byteArrayOf(1, 2)))
        assertThrows(IOException::class.java) { GifDecoder("not a gif".toByteArray()) }
        assertThrows(IOException::class.java) { GifDecoder(GifBuilder(0, 1, colors).bytes()) }
        assertThrows(IOException::class.java) { GifDecoder(GifBuilder(100, 100, colors).bytes(), maxPixels = 100) }
        assertThrows(IOException::class.java) { frames(GifBuilder(1, 1, colors).raw(0x99).bytes()) }
        assertThrows(IOException::class.java) { frames(GifBuilder(1, 1, colors).raw(0x2C, 0, 0).bytes()) }
        assertThrows(IOException::class.java) { frames(GifBuilder(1, 1, colors).raw(0x21, 0xFE, 9, 1).bytes()) }
        assertThrows(IOException::class.java) { frames(GifBuilder(1, 1, colors).raw(0x2C, 0, 0, 0, 0, 100, 0, 100, 0, 0).bytes()) }
    }

    @Test
    fun `a frame without any color table is rejected`() {
        val data = "GIF89a".toByteArray() + byteArrayOf(1, 0, 1, 0, 0, 0, 0, 0x2C, 0, 0, 0, 0, 1, 0, 1, 0, 0, 2, 0)
        assertThrows(IOException::class.java) { frames(data) }
    }

    @Test
    fun `invalid LZW data is rejected and truncated data is padded`() {
        assertThrows(IOException::class.java) { LzwDecoder.decode(byteArrayOf(0), 12, 1) }
        // Clear code 4 followed by code 7, which is not defined yet.
        assertThrows(IOException::class.java) { LzwDecoder.decode(byteArrayOf(0b111100), 2, 4) }
        assertArrayEquals(ByteArray(4), LzwDecoder.decode(ByteArray(0), 2, 4))
        // Clear code, end code.
        assertArrayEquals(ByteArray(2), LzwDecoder.decode(byteArrayOf(0b101100), 2, 2))
    }
}
