package com.yalantis.ucrop.task

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.yalantis.ucrop.filter.FilterState
import com.yalantis.ucrop.geometry.FRect
import com.yalantis.ucrop.model.CropParameters
import com.yalantis.ucrop.model.ExifInfo
import com.yalantis.ucrop.model.ImageState
import com.yalantis.ucrop.testBitmap
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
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
    ) = CropParameters(maxX, maxY, format, 90, input, output, ExifInfo(0, 0, 1), filters)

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

    @Test
    fun `a recycled bitmap and an empty image rectangle are errors`() =
        runTest {
            val (bitmap, input) = source()
            val recycled = testBitmap(10, 10).also { it.recycle() }
            assertThrows(IllegalArgumentException::class.java) { kotlinx.coroutines.runBlocking { cropper.crop(recycled, state(FRect(0f, 0f, 1f, 1f)), parameters(input, output())) } }
            assertThrows(IllegalArgumentException::class.java) { kotlinx.coroutines.runBlocking { cropper.crop(bitmap, state(FRect(0f, 0f, 1f, 1f), FRect.EMPTY), parameters(input, output())) } }
        }
}
