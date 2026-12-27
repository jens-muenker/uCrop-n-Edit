package com.yalantis.ucrop.task

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.yalantis.ucrop.GifOversizeBehavior
import com.yalantis.ucrop.filter.FilterState
import com.yalantis.ucrop.geometry.FRect
import com.yalantis.ucrop.gif.GifDecoder
import com.yalantis.ucrop.gif.GifFrame
import com.yalantis.ucrop.gif.GifTooLargeException
import com.yalantis.ucrop.gif.QuantizerSettings
import com.yalantis.ucrop.gif.gifFixture
import com.yalantis.ucrop.model.CropParameters
import com.yalantis.ucrop.model.ExifInfo
import com.yalantis.ucrop.model.ImageState
import com.yalantis.ucrop.options.GifSettings
import com.yalantis.ucrop.testBitmap
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.io.FileOutputStream

/** Tests for [BitmapCropper]: cut-out, rotation, maximum size, filters, formats and copying without changes. */
@RunWith(RobolectricTestRunner::class)
class BitmapCropperTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val cropper = BitmapCropper(context)

    /** Source 400x200 as a file, displayed 1:1 in a 400x200 area. */
    private fun source(): Pair<Bitmap, Uri> {
        val bitmap = testBitmap(400, 200)
        val file = folder.newFile("source.jpg")
        FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 100, it) }
        return bitmap to Uri.fromFile(file)
    }

    private fun parameters(
        input: Uri,
        output: Uri,
        format: Bitmap.CompressFormat = Bitmap.CompressFormat.JPEG,
        filters: FilterState = FilterState(),
        maxX: Int = 0,
        maxY: Int = 0,
        keepGif: Boolean = false,
        gif: GifSettings = GifSettings(keepAnimation = keepGif),
    ) = CropParameters(maxX, maxY, format, 90, input, output, ExifInfo(0, 0, 1), filters, gif)

    private fun state(
        crop: FRect,
        image: FRect = FRect(0f, 0f, 400f, 200f),
        scale: Float = 1f,
        angle: Float = 0f,
    ) = ImageState(crop, image, scale, angle)

    private fun output(name: String = "result.jpg") = Uri.fromFile(File(folder.root, name))

    private fun dimensions(uri: Uri): Pair<Int, Int> {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(uri.path, options)
        return options.outWidth to options.outHeight
    }

    @Test
    fun `cuts out the frame`() =
        runTest {
            val (bitmap, input) = source()
            val out = output()
            val result = cropper.crop(bitmap, state(FRect(100f, 50f, 300f, 150f)), parameters(input, out))
            assertEquals(out, result.uri)
            assertEquals(100, result.offsetX / 1 - 0)
            assertEquals(200, result.width)
            assertEquals(100, result.height)
            assertEquals(200 to 100, dimensions(out))
        }

    @Test
    fun `the display bitmap stays intact`() =
        runTest {
            val (bitmap, input) = source()
            cropper.crop(bitmap, state(FRect(100f, 50f, 300f, 150f)), parameters(input, output()))
            assertTrue(!bitmap.isRecycled)
        }

    @Test
    fun `without changes the source is copied`() =
        runTest {
            val (bitmap, input) = source()
            val out = output()
            val result = cropper.crop(bitmap, state(FRect(0f, 0f, 400f, 200f)), parameters(input, out))
            assertEquals(400, result.width)
            assertEquals(File(input.path!!).length(), File(out.path!!).length())
        }

    @Test
    fun `same source and destination without changes remains`() =
        runTest {
            val (bitmap, input) = source()
            val before = File(input.path!!).length()
            cropper.crop(bitmap, state(FRect(0f, 0f, 400f, 200f)), parameters(input, input))
            assertEquals(before, File(input.path!!).length())
        }

    @Test
    fun `rotation swaps width and height`() =
        runTest {
            val (bitmap, input) = source()
            val out = output()
            // Rotated by 90°: the bounding rectangle is 200 wide and 400 high.
            val result = cropper.crop(bitmap, state(FRect(0f, 0f, 200f, 400f), FRect(0f, 0f, 200f, 400f), angle = 90f), parameters(input, out))
            assertEquals(200, result.width)
            assertEquals(400, result.height)
            assertEquals(200 to 400, dimensions(out))
        }

    @Test
    fun `a maximum size downscales the result`() =
        runTest {
            val (bitmap, input) = source()
            val out = output()
            val result = cropper.crop(bitmap, state(FRect(0f, 0f, 400f, 200f)), parameters(input, out, maxX = 100, maxY = 100))
            assertTrue(result.width <= 100)
            assertTrue(result.height <= 100)
            assertEquals(result.width to result.height, dimensions(out))
        }

    @Test
    fun `filters are applied and the PNG format is respected`() =
        runTest {
            val (bitmap, input) = source()
            val out = output("result.png")
            val filters = FilterState(brightness = 40f, contrast = 10f, saturation = -50f, sharpness = 1f)
            val result = cropper.crop(bitmap, state(FRect(100f, 50f, 300f, 150f)), parameters(input, out, Bitmap.CompressFormat.PNG, filters))
            assertEquals(200, result.width)
            val decoded = BitmapFactory.decodeFile(out.path)
            assertEquals(200, decoded.width)
        }

    @Test
    fun `sharpness only or color only`() =
        runTest {
            val (bitmap, input) = source()
            cropper.crop(bitmap, state(FRect(0f, 0f, 400f, 200f)), parameters(input, output("a.jpg"), filters = FilterState(sharpness = 2f)))
            cropper.crop(bitmap, state(FRect(0f, 0f, 400f, 200f)), parameters(input, output("b.jpg"), filters = FilterState(brightness = 20f)))
            assertTrue(File(folder.root, "a.jpg").length() > 0)
            assertTrue(File(folder.root, "b.jpg").length() > 0)
        }

    /** The 40x20 animation of the fixtures as a file, with its first frame as display bitmap. */
    private fun gifSource(name: String = "moving.gif"): Pair<Bitmap, Uri> {
        val file = folder.newFile(name)
        file.writeBytes(gifFixture(name))
        return BitmapFactory.decodeFile(file.path) to Uri.fromFile(file)
    }

    private val gifImage = FRect(0f, 0f, 40f, 20f)

    private fun frames(uri: Uri): List<GifFrame> {
        val decoder = GifDecoder(File(uri.path!!).readBytes())
        return generateSequence { decoder.nextFrame() }.toList()
    }

    @Test
    fun `an animated GIF keeps its frames and delays when cropped`() =
        runTest {
            val (bitmap, input) = gifSource()
            val out = output("result.gif")
            val result = cropper.crop(bitmap, state(FRect(0f, 0f, 20f, 20f), gifImage), parameters(input, out, keepGif = true))
            val frames = frames(out)
            assertEquals(20 to 20, result.width to result.height)
            assertEquals(listOf(10, 20, 30), frames.map { it.delayCentiseconds })
            // The red square is in the first frame, the green one in the second.
            assertEquals(Color.RED, frames[0].pixels[10 * 20 + 5])
            assertEquals(Color.GREEN, frames[1].pixels[10 * 20 + 15])
            assertEquals(Color.WHITE, frames[2].pixels[10 * 20 + 5])
            assertTrue(!bitmap.isRecycled)
        }

    @Test
    fun `rotation, maximum size and filters apply to every frame`() =
        runTest {
            val (bitmap, input) = gifSource()
            val out = output("rotated.gif")
            val filters = FilterState(brightness = 20f, sharpness = 1f)
            val rotated = FRect(0f, 0f, 20f, 40f)
            val result = cropper.crop(bitmap, state(rotated, rotated, angle = 90f), parameters(input, out, filters = filters, maxX = 10, maxY = 20, keepGif = true))
            val frames = frames(out)
            assertEquals(3, frames.size)
            assertTrue(result.width <= 10 && result.height <= 20)
            assertTrue(frames.all { it.width == result.width && it.height == result.height })
        }

    @Test
    fun `an in place crop of a GIF overwrites the working copy`() =
        runTest {
            val (bitmap, input) = gifSource()
            cropper.crop(bitmap, state(FRect(0f, 0f, 20f, 20f), gifImage), parameters(input, input, keepGif = true))
            assertEquals(20, frames(input).first().width)
        }

    @Test
    fun `without the option a GIF is saved in the configured format`() =
        runTest {
            val (bitmap, input) = gifSource()
            val out = output()
            cropper.crop(bitmap, state(FRect(0f, 0f, 20f, 20f), gifImage), parameters(input, out))
            assertTrue(!GifDecoder.isGif(File(out.path!!).readBytes()))
        }

    @Test
    fun `single frame GIFs and other images ignore the option`() =
        runTest {
            val (still, stillInput) = gifSource("noise.gif")
            val first = output("still.jpg")
            cropper.crop(still, state(FRect(0f, 0f, 64f, 64f), FRect(0f, 0f, 128f, 128f)), parameters(stillInput, first, keepGif = true))
            assertTrue(!GifDecoder.isGif(File(first.path!!).readBytes()))
            val (bitmap, input) = source()
            val second = output("photo.jpg")
            cropper.crop(bitmap, state(FRect(100f, 50f, 300f, 150f)), parameters(input, second, keepGif = true))
            assertEquals(200 to 100, dimensions(second))
        }

    private fun loopCount(uri: Uri): Int? = GifDecoder(File(uri.path!!).readBytes()).also { it.nextFrame() }.loopCount

    @Test
    fun `speed, frame step and loop count apply even without cropping`() =
        runTest {
            val (bitmap, input) = gifSource()
            val out = output("fast.gif")
            val gif = GifSettings(keepAnimation = true, speed = 2f, frameStep = 2, loopCount = 4)
            cropper.crop(bitmap, state(gifImage, gifImage), parameters(input, out, gif = gif))
            // The first frame takes over the time of the dropped second one, then both are halved.
            assertEquals(listOf(15, 15), frames(out).map { it.delayCentiseconds })
            assertEquals(4, loopCount(out))
        }

    @Test
    fun `an animation can be limited to one run and few colors`() =
        runTest {
            val (bitmap, input) = gifSource()
            val out = output("once.gif")
            val gif = GifSettings(keepAnimation = true, loopCount = GifSettings.PLAY_ONCE, colors = QuantizerSettings(maxColors = 2))
            cropper.crop(bitmap, state(gifImage, gifImage), parameters(input, out, gif = gif))
            assertNull(loopCount(out))
            assertTrue(frames(out).all { frame -> frame.pixels.distinct().size <= 2 })
        }

    @Test
    fun `without crop and changes an animation is copied`() =
        runTest {
            val (bitmap, input) = gifSource()
            val out = output("copy.gif")
            cropper.crop(bitmap, state(gifImage, gifImage), parameters(input, out, keepGif = true))
            assertArrayEquals(File(input.path!!).readBytes(), File(out.path!!).readBytes())
        }

    @Test
    fun `files above the limits fail or become still images`() =
        runTest {
            val (bitmap, input) = gifSource()
            val crop = state(FRect(0f, 0f, 20f, 20f), gifImage)
            listOf(GifSettings(keepAnimation = true, maxFileBytes = 100), GifSettings(keepAnimation = true, maxCanvasPixels = 100)).forEachIndexed { index, limited ->
                val failure = runCatching { cropper.crop(bitmap, crop, parameters(input, output("fail$index.gif"), gif = limited)) }
                assertTrue(failure.exceptionOrNull() is GifTooLargeException)
                val still = output("still$index.jpg")
                cropper.crop(bitmap, crop, parameters(input, still, gif = limited.copy(oversizeBehavior = GifOversizeBehavior.SAVE_FIRST_FRAME)))
                assertEquals(20 to 20, dimensions(still))
                assertTrue(!GifDecoder.isGif(File(still.path!!).readBytes()))
            }
        }

    @Test
    fun `filtering the whole image leaves the display bitmap intact`() =
        runTest {
            val (_, input) = source()
            val immutable = BitmapFactory.decodeFile(input.path)
            cropper.crop(immutable, state(FRect(0f, 0f, 400f, 200f)), parameters(input, output(), filters = FilterState(brightness = 20f)))
            assertTrue(!immutable.isRecycled)
        }

    @Test
    fun `a recycled bitmap and an empty image rectangle are errors`() =
        runTest {
            val (bitmap, input) = source()
            val recycled = testBitmap(10, 10).also { it.recycle() }
            assertThrows(IllegalArgumentException::class.java) { kotlinx.coroutines.runBlocking { cropper.crop(recycled, state(FRect(0f, 0f, 1f, 1f)), parameters(input, output())) } }
            assertThrows(IllegalArgumentException::class.java) { kotlinx.coroutines.runBlocking { cropper.crop(bitmap, state(FRect(0f, 0f, 1f, 1f), FRect.EMPTY), parameters(input, output())) } }
        }

    @Test
    fun `saving leaves no temporary file behind`() =
        runTest {
            val (bitmap, input) = source()
            cropper.crop(bitmap, state(FRect(100f, 50f, 300f, 150f)), parameters(input, output()))
            val (frame, gif) = gifSource()
            cropper.crop(frame, state(FRect(0f, 0f, 20f, 20f), gifImage), parameters(gif, output("result.gif"), keepGif = true))
            assertTrue(context.cacheDir.listFiles().orEmpty().none { it.name.startsWith("ucrop_") })
        }
}
