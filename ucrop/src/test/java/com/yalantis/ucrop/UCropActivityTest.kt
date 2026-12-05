package com.yalantis.ucrop

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.io.FileOutputStream

/** Tests for [UCropActivity]: start via the builder, cropping, cancel and errors. */
@RunWith(RobolectricTestRunner::class)
class UCropActivityTest {
    @get:Rule
    val composeRule = createEmptyComposeRule()

    @get:Rule
    val folder = TemporaryFolder()

    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun intent(
        input: Uri?,
        output: Uri?,
        extras: (UCrop.Options) -> Unit = {},
    ): Intent {
        val options = UCrop.Options().also(extras)
        val builder = UCrop.of(input ?: Uri.EMPTY, output ?: Uri.EMPTY).withOptions(options)
        return builder.getIntent(context).also { if (input == null) it.removeExtra(UCrop.EXTRA_INPUT_URI) }
    }

    private fun image(): Uri {
        val file = folder.newFile("source.jpg")
        FileOutputStream(file).use { testBitmap(200, 100).compress(Bitmap.CompressFormat.JPEG, 90, it) }
        return Uri.fromFile(file)
    }

    private val cropButton =
        hasContentDescription("Crop") and hasClickAction() and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)

    @Test
    fun `crops and delivers the result`() {
        val output = Uri.fromFile(File(folder.root, "result.jpg"))
        ActivityScenario.launchActivityForResult<UCropActivity>(intent(image(), output) { it.withAspectRatio(1f, 1f) }).use { scenario ->
            composeRule.waitUntil(TIMEOUT) { composeRule.onAllNodes(cropButton).fetchSemanticsNodes().isNotEmpty() }
            composeRule.onNode(cropButton).performClick()
            awaitFinished(scenario)
            assertEquals(Activity.RESULT_OK, scenario.result.resultCode)
            assertEquals(output, UCrop.getOutput(scenario.result.resultData))
            assertTrue(File(output.path!!).length() > 0)
        }
    }

    @Test
    fun `missing input returns the error code`() {
        ActivityScenario.launchActivityForResult<UCropActivity>(intent(null, null)).use { scenario ->
            awaitFinished(scenario)
            assertEquals(UCrop.RESULT_ERROR, scenario.result.resultCode)
            assertNotNull(UCrop.getError(scenario.result.resultData))
        }
    }

    @Test
    fun `cancel finishes without a result`() {
        ActivityScenario.launchActivityForResult<UCropActivity>(intent(image(), Uri.fromFile(File(folder.root, "x.jpg")))).use { scenario ->
            composeRule.waitUntil(TIMEOUT) { composeRule.onAllNodes(hasContentDescription("Cancel")).fetchSemanticsNodes().isNotEmpty() }
            composeRule.onNode(hasContentDescription("Cancel")).performClick()
            awaitFinished(scenario)
            assertEquals(Activity.RESULT_CANCELED, scenario.result.resultCode)
        }
    }

    /** Waits until the activity has finished. */
    private fun awaitFinished(scenario: ActivityScenario<UCropActivity>) {
        composeRule.waitUntil(TIMEOUT) {
            var finishing = false
            scenario.onActivity { finishing = it.isFinishing }
            finishing
        }
    }

    private companion object {
        const val TIMEOUT = 10_000L
    }
}
