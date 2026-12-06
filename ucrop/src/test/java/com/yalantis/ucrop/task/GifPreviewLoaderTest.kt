package com.yalantis.ucrop.task

import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.yalantis.ucrop.gif.gifFixture
import com.yalantis.ucrop.model.ExifInfo
import com.yalantis.ucrop.options.GifSettings
import com.yalantis.ucrop.testBitmap
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Tests for [GifPreviewLoader]: scaling, timing, frame step, memory budget and files without animation. */
@RunWith(RobolectricTestRunner::class)
class GifPreviewLoaderTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val loader = GifPreviewLoader(context)

    /** A still image of 20x10 pixels whose source file has the given content. */
    private fun image(data: ByteArray): LoadedImage {
        val uri = Uri.fromFile(folder.newFile().apply { writeBytes(data) })
        return LoadedImage(testBitmap(20, 10), ExifInfo(0, 0, 1), uri, uri)
    }

    @Test
    fun `loads the frames in the size of the image`() =
        runTest {
            val frames = loader.load(image(gifFixture("moving.gif")), GifSettings())
            assertEquals(listOf(100L, 200L, 300L), frames.map { it.delayMillis })
            assertTrue(frames.all { it.bitmap.width == 20 && it.bitmap.height == 10 })
        }

    @Test
    fun `frame step and speed shape the preview`() =
        runTest {
            val frames = loader.load(image(gifFixture("moving.gif")), GifSettings(frameStep = 3, speed = 10f))
            // The only frame left takes the time of all three: 600 ms, played 10 times as fast.
            assertEquals(listOf(60L), frames.map { it.delayMillis })
            // Delays too short to be shown are replaced.
            assertEquals(listOf(100L), loader.load(image(gifFixture("moving.gif")), GifSettings(frameStep = 3, speed = 100f)).map { it.delayMillis })
        }

    @Test
    fun `without room for all frames there is no preview`() =
        runTest {
            assertTrue(loader.load(image(gifFixture("moving.gif")), GifSettings(previewMaxBytes = 1000)).isEmpty())
        }

    @Test
    fun `still images, damaged and oversized files have no preview`() =
        runTest {
            assertTrue(loader.load(image(gifFixture("noise.gif")), GifSettings()).isEmpty())
            assertTrue(loader.load(image(byteArrayOf(1, 2, 3, 4, 5, 6, 7)), GifSettings()).isEmpty())
            assertTrue(loader.load(image("GIF89a".toByteArray()), GifSettings()).isEmpty())
            assertTrue(loader.load(image(gifFixture("moving.gif")), GifSettings(maxFileBytes = 100)).isEmpty())
        }
}
