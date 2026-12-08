package com.yalantis.ucrop

import android.app.Activity
import android.net.Uri
import android.os.Bundle
import com.yalantis.ucrop.state.UCropOutcome
import com.yalantis.ucrop.task.CropResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Tests for [UCropResultIntents]: the result intent has the format callers of uCrop expect. */
@RunWith(RobolectricTestRunner::class)
class UCropResultIntentsTest {
    private val uri = Uri.parse("file:///out.jpg")

    @Test
    fun `success contains Uri size offset and ratio`() {
        val (code, intent) = UCropResultIntents.from(UCropOutcome.Success(CropResult(uri, 3, 4, 50, 60), 1.5f), null)
        assertEquals(Activity.RESULT_OK, code)
        assertEquals(uri, UCrop.getOutput(intent))
        assertEquals(50, UCrop.getOutputImageWidth(intent))
        assertEquals(60, UCrop.getOutputImageHeight(intent))
        assertEquals(1.5f, UCrop.getOutputCropAspectRatio(intent), 0f)
        assertEquals(3, intent.getIntExtra(UCrop.EXTRA_OUTPUT_OFFSET_X, -1))
        assertEquals(4, intent.getIntExtra(UCrop.EXTRA_OUTPUT_OFFSET_Y, -1))
        assertFalse(intent.hasExtra("EXTRA-BUNDLE"))
    }

    @Test
    fun `the passed-through bundle comes back in the result`() {
        val extra = Bundle().apply { putString("k", "v") }
        val (_, intent) = UCropResultIntents.from(UCropOutcome.Success(CropResult(uri, 0, 0, 1, 1), 1f), extra)
        assertEquals("v", intent.getBundleExtra("EXTRA-BUNDLE")?.getString("k"))
    }

    @Test
    fun `an error returns the error code and the cause`() {
        val error = IllegalStateException("broken")
        val (code, intent) = UCropResultIntents.from(UCropOutcome.Failure(error), null)
        assertEquals(UCrop.RESULT_ERROR, code)
        assertEquals("broken", UCrop.getError(intent)?.message)
    }
}
