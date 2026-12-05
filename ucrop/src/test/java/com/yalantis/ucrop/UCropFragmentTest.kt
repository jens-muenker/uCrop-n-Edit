package com.yalantis.ucrop

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowLooper
import java.io.File
import java.io.FileOutputStream

/** Host activity for fragment tests: receives loading state and result. */
class FragmentHostActivity :
    FragmentActivity(),
    UCropFragmentCallback {
    val busyStates = mutableListOf<Boolean>()
    var result: UCropFragment.UCropResult? = null

    override fun loadingProgress(showLoader: Boolean) {
        busyStates += showLoader
    }

    override fun onCropFinish(result: UCropFragment.UCropResult?) {
        this.result = result
    }
}

/** Host activity without callback: the fragment has to refuse attaching. */
class PlainHostActivity : FragmentActivity()

/** Tests for [UCropFragment]: cropping via the host, mandatory callback and constants. */
@RunWith(RobolectricTestRunner::class)
class UCropFragmentTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun image(): Uri {
        val file = folder.newFile("source.jpg")
        FileOutputStream(file).use { testBitmap(200, 100).compress(Bitmap.CompressFormat.JPEG, 90, it) }
        return Uri.fromFile(file)
    }

    private fun <T : FragmentActivity> host(type: Class<T>): T {
        shadowOf(context.packageManager).addActivityIfNotPresent(ComponentName(context, type))
        return Robolectric.buildActivity(type).setup().get()
    }

    private fun waitUntil(condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + TIMEOUT
        while (!condition() && System.currentTimeMillis() < deadline) {
            ShadowLooper.idleMainLooper()
            Thread.sleep(20)
        }
    }

    @Test
    fun `crops via the host and reports loading state and result`() {
        val output = Uri.fromFile(File(folder.root, "result.jpg"))
        val activity = host(FragmentHostActivity::class.java)
        val fragment = UCrop.of(image(), output).withAspectRatio(1f, 1f).fragment
        activity.supportFragmentManager.beginTransaction().add(android.R.id.content, fragment, UCropFragment.TAG).commitNow()

        waitUntil { activity.busyStates.contains(false) }
        assertTrue(activity.busyStates.contains(true))
        fragment.cropAndSaveImage()
        waitUntil { activity.result != null }

        val result = activity.result
        assertNotNull(result)
        assertEquals(Activity.RESULT_OK, result!!.getResultCode())
        assertEquals(output, UCrop.getOutput(result.getResultData()))
        assertTrue(File(output.path!!).length() > 0)
    }

    @Test
    fun `a load error arrives as an error result`() {
        val activity = host(FragmentHostActivity::class.java)
        val fragment = UCropFragment.newInstance(UCrop.of(Uri.parse("file:///does/not/exist.jpg"), Uri.fromFile(File(folder.root, "x.jpg"))).getIntent(context).extras)
        activity.supportFragmentManager.beginTransaction().add(android.R.id.content, fragment, UCropFragment.TAG).commitNow()
        waitUntil { activity.result != null }
        assertEquals(UCrop.RESULT_ERROR, activity.result!!.getResultCode())
    }

    @Test
    fun `attaching is refused if the host has no callback`() {
        val activity = host(PlainHostActivity::class.java)
        val fragment = UCropFragment.newInstance(Bundle())
        assertThrows(IllegalArgumentException::class.java) {
            activity.supportFragmentManager.beginTransaction().add(fragment, "x").commitNow()
        }
    }

    @Test
    fun `constants`() {
        assertEquals("UCropFragment", UCropFragment.TAG)
        assertEquals(3, UCropFragment.ALL)
        assertEquals(1, UCropFragment.SCALE)
        assertEquals(2, UCropFragment.ROTATE)
        assertEquals(0, UCropFragment.NONE)
        assertEquals(90, UCropFragment.DEFAULT_COMPRESS_QUALITY)
        assertEquals(Bitmap.CompressFormat.JPEG, UCropFragment.DEFAULT_COMPRESS_FORMAT)
        assertEquals(90, UCropActivity.DEFAULT_COMPRESS_QUALITY)
        assertEquals(Bitmap.CompressFormat.JPEG, UCropActivity.DEFAULT_COMPRESS_FORMAT)
    }

    @Test
    fun `UCropResult returns code and data`() {
        val intent = android.content.Intent()
        val result = UCropFragment.UCropResult(7, intent)
        assertEquals(7, result.getResultCode())
        assertEquals(intent, result.getResultData())
    }

    private companion object {
        const val TIMEOUT = 10_000L
    }
}
