package com.yalantis.ucrop.gif

import android.graphics.BitmapFactory
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.ByteArrayOutputStream
import kotlin.math.abs
import kotlin.random.Random

/** Tests for [GifEncoder] and [ColorQuantizer]: round trips, transparency, color reduction and the platform decoder. */
@RunWith(RobolectricTestRunner::class)
class GifEncoderTest {
    private fun encode(
        width: Int,
        height: Int,
        vararg frames: IntArray,
        loopCount: Int? = 0,
    ): ByteArray {
        val output = ByteArrayOutputStream()
        val encoder = GifEncoder(output, width, height, loopCount)
        frames.forEach { encoder.addFrame(GifFrame(it, width, height, 7)) }
        encoder.finish()
        return output.toByteArray()
    }

    private fun pixels(bytes: ByteArray): IntArray {
        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        return IntArray(bitmap.width * bitmap.height).also { bitmap.getPixels(it, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height) }
    }

    @Test
    fun `few colors survive a round trip exactly, including transparency`() {
        val first = intArrayOf(-1, 0, 0xFF123456.toInt(), -1)
        val second = intArrayOf(0xFFABCDEF.toInt(), -1, 0, 0)
        val decoder = GifDecoder(encode(2, 2, first, second, loopCount = 3))
        assertArrayEquals(first, decoder.nextFrame()?.pixels)
        val frame = decoder.nextFrame()
        assertArrayEquals(second, frame?.pixels)
        assertEquals(7, frame?.delayCentiseconds)
        assertEquals(3, decoder.loopCount)
        assertNull(decoder.nextFrame())
    }

    @Test
    fun `noise that overflows the code table survives and matches the platform decoder`() {
        val random = Random(7)
        val palette = IntArray(256) { 0xFF000000.toInt() or random.nextInt(0x1000000) }
        val source = IntArray(300 * 300) { palette[random.nextInt(palette.size)] }
        val bytes = encode(300, 300, source, loopCount = null)
        assertArrayEquals(source, GifDecoder(bytes).nextFrame()?.pixels)
        assertArrayEquals(source, pixels(bytes))
    }

    @Test
    fun `every length of a repeating pattern round trips`() {
        for (length in 1..600) {
            val source = IntArray(length) { if (it % 3 == 0) -1 else 0xFF000000.toInt() }
            assertArrayEquals(source, GifDecoder(encode(length, 1, source)).nextFrame()?.pixels)
        }
    }

    @Test
    fun `the decoder agrees with the platform on an interlaced file`() {
        val data = gifFixture("noise.gif")
        assertArrayEquals(pixels(gifFixture("noise.png")), GifDecoder(data).nextFrame()?.pixels)
    }

    @Test
    fun `more than 256 colors are reduced with little error`() {
        val source = IntArray(128 * 128) { 0xFF000000.toInt() or ((it % 128 * 2) shl 16) or ((it / 128 * 2) shl 8) }
        source[0] = 0
        val image = ColorQuantizer.quantize(source, 128)
        assertTrue(image.colors.size <= 255)
        assertEquals(image.colors.size, image.transparentIndex)
        val decoded = checkNotNull(GifDecoder(encode(128, 128, source)).nextFrame()).pixels
        assertEquals(0, decoded[0])
        val worst = (1 until source.size).maxOf { maxOf(abs((source[it] shr 16 and 0xFF) - (decoded[it] shr 16 and 0xFF)), abs((source[it] shr 8 and 0xFF) - (decoded[it] shr 8 and 0xFF))) }
        assertTrue("error $worst", worst <= 24)
    }

    @Test
    fun `the number of colors and the alpha threshold are respected`() {
        val source = IntArray(64) { (it * 4 shl 24) or (it * 4 shl 16) }
        val few = ColorQuantizer.quantize(source, 8, QuantizerSettings(maxColors = 4, alphaThreshold = 100))
        assertEquals(3, few.colors.size)
        assertEquals(3, few.transparentIndex)
        assertNull(ColorQuantizer.quantize(source, 8, QuantizerSettings(alphaThreshold = 0)).transparentIndex)
    }

    @Test
    fun `dithering keeps the average of a gradient closer to the source`() {
        val width = 64
        val source = IntArray(width * width) { 0xFF000000.toInt() or ((it % width * 4) * 0x010101) }
        source[0] = 0

        // Mean error over blocks of 8x8 pixels, which is roughly what the eye sees.
        fun error(dithering: Boolean): Double {
            val image = ColorQuantizer.quantize(source, width, QuantizerSettings(maxColors = 4, dithering = dithering))
            return (1 until 64).sumOf { block ->
                val pixels = (0 until 64).map { (block / 8 * 8 + it / 8) * width + block % 8 * 8 + it % 8 }
                abs(pixels.sumOf { source[it] and 0xFF } - pixels.sumOf { image.colors[image.indices[it].toInt() and 0xFF] and 0xFF }) / 64.0
            }
        }
        assertTrue("${error(true)} vs ${error(false)}", error(true) < error(false) / 2)
    }

    @Test
    fun `invalid sizes are rejected`() {
        assertThrows(IllegalArgumentException::class.java) { GifEncoder(ByteArrayOutputStream(), 0, 1, null) }
        val encoder = GifEncoder(ByteArrayOutputStream(), 1, 1, null)
        assertThrows(IllegalArgumentException::class.java) { encoder.addFrame(GifFrame(IntArray(2), 2, 1, 0)) }
    }
}
