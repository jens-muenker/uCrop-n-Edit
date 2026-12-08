package com.yalantis.ucrop.util

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import androidx.test.core.app.ApplicationProvider
import com.yalantis.ucrop.testBitmap
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.io.FileOutputStream

/** Tests for [ExifUtils]: reading the orientation and copying EXIF fields into the result. */
@RunWith(RobolectricTestRunner::class)
class ExifUtilsTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun jpeg(name: String): File =
        folder.newFile(name).also { file -> FileOutputStream(file).use { testBitmap(80, 60).compress(Bitmap.CompressFormat.JPEG, 90, it) } }

    @Test
    fun `readOrientation reads the set orientation`() {
        val file = jpeg("a.jpg")
        ExifInterface(file.absolutePath).apply { setAttribute(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_ROTATE_90.toString()); saveAttributes() }
        assertEquals(ExifInterface.ORIENTATION_ROTATE_90, ExifUtils.readOrientation(context, Uri.fromFile(file)))
    }

    @Test
    fun `readOrientation without value or file is undefined`() {
        assertEquals(ExifInterface.ORIENTATION_UNDEFINED, ExifUtils.readOrientation(context, Uri.fromFile(jpeg("b.jpg"))))
        assertEquals(ExifInterface.ORIENTATION_UNDEFINED, ExifUtils.readOrientation(context, Uri.fromFile(File(folder.root, "missing.jpg"))))
    }

    @Test
    fun `copyExif carries over fields and sets orientation`() {
        val input = jpeg("in.jpg")
        ExifInterface(input.absolutePath).apply {
            setAttribute(ExifInterface.TAG_MAKE, "Maker")
            setAttribute(ExifInterface.TAG_MODEL, "Model")
            setAttribute(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_ROTATE_90.toString())
            saveAttributes()
        }
        val output = jpeg("out.jpg")
        ExifUtils.copyExif(context, Uri.fromFile(input), Uri.fromFile(output), 30, 20)
        val result = ExifInterface(output.absolutePath)
        assertEquals("Maker", result.getAttribute(ExifInterface.TAG_MAKE))
        assertEquals("Model", result.getAttribute(ExifInterface.TAG_MODEL))
        assertEquals(ExifInterface.ORIENTATION_UNDEFINED, result.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_UNDEFINED))
    }

    @Test
    fun `copyExif with a missing file does not throw`() {
        ExifUtils.copyExif(context, Uri.fromFile(File(folder.root, "x.jpg")), Uri.fromFile(File(folder.root, "y.jpg")), 1, 1)
    }
}
