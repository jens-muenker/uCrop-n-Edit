package com.yalantis.ucrop.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import androidx.test.core.app.ApplicationProvider
import com.yalantis.ucrop.testBitmap
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.Closeable
import java.io.File
import java.io.IOException
import java.io.FileOutputStream

/** Tests for [BitmapLoadUtils]: EXIF conversion, downsample factor, dimensions and bitmap transformation. */
@RunWith(RobolectricTestRunner::class)
class BitmapLoadUtilsTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `exifToDegrees maps the orientations`() {
        assertEquals(90, BitmapLoadUtils.exifToDegrees(ExifInterface.ORIENTATION_ROTATE_90))
        assertEquals(90, BitmapLoadUtils.exifToDegrees(ExifInterface.ORIENTATION_TRANSPOSE))
        assertEquals(180, BitmapLoadUtils.exifToDegrees(ExifInterface.ORIENTATION_ROTATE_180))
        assertEquals(180, BitmapLoadUtils.exifToDegrees(ExifInterface.ORIENTATION_FLIP_VERTICAL))
        assertEquals(270, BitmapLoadUtils.exifToDegrees(ExifInterface.ORIENTATION_ROTATE_270))
        assertEquals(270, BitmapLoadUtils.exifToDegrees(ExifInterface.ORIENTATION_TRANSVERSE))
        assertEquals(0, BitmapLoadUtils.exifToDegrees(ExifInterface.ORIENTATION_NORMAL))
    }

    @Test
    fun `exifToTranslation mirrors for flip and transpose`() {
        assertEquals(-1, BitmapLoadUtils.exifToTranslation(ExifInterface.ORIENTATION_FLIP_HORIZONTAL))
        assertEquals(-1, BitmapLoadUtils.exifToTranslation(ExifInterface.ORIENTATION_FLIP_VERTICAL))
        assertEquals(-1, BitmapLoadUtils.exifToTranslation(ExifInterface.ORIENTATION_TRANSPOSE))
        assertEquals(-1, BitmapLoadUtils.exifToTranslation(ExifInterface.ORIENTATION_TRANSVERSE))
        assertEquals(1, BitmapLoadUtils.exifToTranslation(ExifInterface.ORIENTATION_ROTATE_90))
    }

    @Test
    fun `calculateInSampleSize halves until the image fits`() {
        val options = BitmapFactory.Options().apply { outWidth = 4000; outHeight = 3000 }
        assertEquals(1, BitmapLoadUtils.calculateInSampleSize(options, 5000, 5000))
        assertEquals(2, BitmapLoadUtils.calculateInSampleSize(options, 2000, 2000))
        assertEquals(8, BitmapLoadUtils.calculateInSampleSize(options, 500, 500))
    }

    @Test
    fun `decodeDimensions reads the dimensions from the file`() {
        val file = writePng(testBitmap(60, 40))
        val options = BitmapFactory.Options()
        BitmapLoadUtils.decodeDimensions(context, Uri.fromFile(file), options)
        assertEquals(60, options.outWidth)
        assertEquals(40, options.outHeight)
    }

    @Test
    fun `decodeDimensions survives a missing file`() {
        val options = BitmapFactory.Options()
        BitmapLoadUtils.decodeDimensions(context, Uri.fromFile(File(folder.root, "missing.png")), options)
        assertTrue(options.inJustDecodeBounds)
    }

    @Test
    fun `transformBitmap rotates the image`() {
        val bitmap = testBitmap(60, 40)
        val rotated = BitmapLoadUtils.transformBitmap(bitmap, Matrix().apply { postRotate(90f) })
        assertEquals(40, rotated.width)
        assertEquals(60, rotated.height)
        assertTrue(bitmap.isRecycled)
    }

    @Test
    fun `transformBitmap with identity returns the original`() {
        val bitmap = testBitmap(10, 10)
        assertEquals(bitmap, BitmapLoadUtils.transformBitmap(bitmap, Matrix()))
    }

    @Test
    fun `calculateMaxBitmapSize returns a positive value`() {
        assertTrue(BitmapLoadUtils.calculateMaxBitmapSize(context) > 0)
    }

    @Test
    fun `hasContentScheme detects content Uris`() {
        assertTrue(BitmapLoadUtils.hasContentScheme(Uri.parse("content://media/1")))
        assertTrue(!BitmapLoadUtils.hasContentScheme(Uri.parse("file:///a.png")))
    }

    @Test
    fun `close ignores errors and null`() {
        BitmapLoadUtils.close(null)
        BitmapLoadUtils.close(Closeable { throw IOException("closed") })
    }

    private fun writePng(bitmap: Bitmap): File =
        folder.newFile("image.png").also { file -> FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) } }
}
