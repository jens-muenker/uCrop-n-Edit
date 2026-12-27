package com.yalantis.ucrop.task

import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.yalantis.ucrop.gif.GifTooLargeException
import com.yalantis.ucrop.gif.gifFixture
import com.yalantis.ucrop.options.GifSettings
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** Tests for [AnimatedGif]: the canvas limit that follows the memory of the app. */
@RunWith(RobolectricTestRunner::class)
class AnimatedGifTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun animation(): Uri = Uri.fromFile(folder.newFile().also { it.writeBytes(gifFixture("moving.gif")) })

    @Test
    fun `a canvas that does not fit into the heap is too large`() {
        assertThrows(GifTooLargeException::class.java) {
            AnimatedGif.openIfAnimated(context, animation(), GifSettings(), maxHeapBytes = 1024)
        }
    }

    @Test
    fun `a canvas that fits into the heap is opened`() {
        assertNotNull(AnimatedGif.openIfAnimated(context, animation(), GifSettings()))
    }
}
