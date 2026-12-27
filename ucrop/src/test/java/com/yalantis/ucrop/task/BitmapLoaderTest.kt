package com.yalantis.ucrop.task

import com.yalantis.ucrop.util.BitmapLoadUtils
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import androidx.test.core.app.ApplicationProvider
import com.yalantis.ucrop.UCropHttpClientStore
import com.yalantis.ucrop.testBitmap
import kotlinx.coroutines.test.runTest
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

/** Tests for [BitmapLoader]: files, content Uris, internet images, EXIF orientation and error cases. */
@RunWith(RobolectricTestRunner::class)
class BitmapLoaderTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val loader = BitmapLoader(context)
    private var originalClient: OkHttpClient? = null

    @Before
    fun setUp() {
        originalClient = UCropHttpClientStore.INSTANCE.client
    }

    @After
    fun tearDown() {
        UCropHttpClientStore.INSTANCE.client = originalClient
    }

    private fun pngBytes(
        width: Int,
        height: Int,
    ): ByteArray = ByteArrayOutputStream().also { testBitmap(width, height).compress(Bitmap.CompressFormat.PNG, 100, it) }.toByteArray()

    private fun jpegFile(
        width: Int,
        height: Int,
        orientation: Int? = null,
    ): File =
        folder.newFile().also { file ->
            FileOutputStream(file).use { testBitmap(width, height).compress(Bitmap.CompressFormat.JPEG, 90, it) }
            if (orientation != null) ExifInterface(file.absolutePath).apply { setAttribute(ExifInterface.TAG_ORIENTATION, orientation.toString()); saveAttributes() }
        }

    private fun output(): Uri = Uri.fromFile(File(folder.root, "out.png"))

    @Test
    fun `loads a file unchanged`() =
        runTest {
            val file = jpegFile(120, 80)
            val result = loader.load(Uri.fromFile(file), output(), 4096)
            assertEquals(120, result.bitmap.width)
            assertEquals(80, result.bitmap.height)
            assertEquals(Uri.fromFile(file), result.inputUri)
            assertEquals(0, result.exifInfo.exifDegrees)
        }

    @Test
    fun `downsamples large images to the requested size`() =
        runTest {
            val result = loader.load(Uri.fromFile(jpegFile(800, 400)), output(), 200)
            assertTrue(result.bitmap.width <= 200)
            assertTrue(result.bitmap.height <= 200)
        }

    @Test
    fun `applies the EXIF rotation`() =
        runTest {
            val result = loader.load(Uri.fromFile(jpegFile(120, 80, ExifInterface.ORIENTATION_ROTATE_90)), output(), 4096)
            assertEquals(80, result.bitmap.width)
            assertEquals(120, result.bitmap.height)
            assertEquals(90, result.exifInfo.exifDegrees)
        }

    @Test
    fun `copies content Uris into the destination file and reads from it`() =
        runTest {
            val source = Uri.parse("content://test/image")
            shadowOf(context.contentResolver).registerInputStream(source, ByteArrayInputStream(pngBytes(60, 40)))
            val target = output()
            val result = loader.load(source, target, 4096)
            assertEquals(60, result.bitmap.width)
            assertEquals(target, result.inputUri)
            assertTrue(File(target.path!!).length() > 0)
        }

    @Test
    fun `loads internet images into the destination file`() =
        runTest {
            val bytes = pngBytes(50, 30)
            UCropHttpClientStore.INSTANCE.client =
                OkHttpClient.Builder().addInterceptor(fakeServer { respond(it, 200, bytes) }).build()
            val target = output()
            val result = loader.load(Uri.parse("https://example.com/a.png"), target, 4096)
            assertEquals(50, result.bitmap.width)
            assertArrayEquals(bytes, File(target.path!!).readBytes())
        }

    @Test
    fun `HTTP errors are reported`() =
        runTest {
            UCropHttpClientStore.INSTANCE.client =
                OkHttpClient.Builder().addInterceptor(fakeServer { respond(it, 404, ByteArray(0)) }).build()
            val error = assertThrows(IOException::class.java) { kotlinx.coroutines.runBlocking { loader.load(Uri.parse("http://example.com/x.png"), output(), 4096) } }
            assertTrue(error.message!!.contains("404"))
        }

    @Test
    fun `an unknown scheme is rejected`() =
        runTest {
            assertThrows(IllegalArgumentException::class.java) {
                kotlinx.coroutines.runBlocking { loader.load(Uri.parse("ftp://example.com/x.png"), output(), 4096) }
            }
        }

    @Test
    fun `a non-image file is an error`() =
        runTest {
            val garbage = folder.newFile().also { it.writeText("not an image") }
            assertThrows(IllegalArgumentException::class.java) {
                kotlinx.coroutines.runBlocking { loader.load(Uri.fromFile(garbage), output(), 4096) }
            }
        }

    private fun fakeServer(handler: (okhttp3.Request) -> Response): Interceptor = Interceptor { chain -> handler(chain.request()) }

    private fun respond(
        request: okhttp3.Request,
        code: Int,
        body: ByteArray,
    ): Response =
        Response
            .Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message("test")
            .body(body.toResponseBody("image/png".toMediaType()))
            .build()

    @Test
    fun `running out of memory while rotating loads a smaller picture that is still rotated`() =
        runTest {
            var attempts = 0
            val rotating =
                BitmapLoader(context, transform = { bitmap, matrix ->
                    if (attempts++ == 0) throw OutOfMemoryError("test")
                    BitmapLoadUtils.transformBitmap(bitmap, matrix)
                })
            val result = rotating.load(Uri.fromFile(jpegFile(120, 80, ExifInterface.ORIENTATION_ROTATE_90)), output(), 4096)
            assertEquals(40, result.bitmap.width)
            assertEquals(60, result.bitmap.height)
        }

    @Test
    fun `persistently missing memory is reported instead of a wrongly oriented picture`() =
        runTest {
            val failing = BitmapLoader(context, transform = { _, _ -> throw OutOfMemoryError("test") })
            val input = Uri.fromFile(jpegFile(120, 80, ExifInterface.ORIENTATION_ROTATE_90))
            val result = runCatching { failing.load(input, output(), 4096) }
            assertTrue(result.exceptionOrNull() is OutOfMemoryError)
        }
}
