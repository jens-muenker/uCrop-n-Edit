package com.yalantis.ucrop.ui

import android.net.Uri
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import com.yalantis.ucrop.FakeImageCropper
import com.yalantis.ucrop.FakeImageSource
import com.yalantis.ucrop.model.AspectRatio
import com.yalantis.ucrop.options.UCropOptions
import com.yalantis.ucrop.state.UCropOutcome
import com.yalantis.ucrop.state.UCropViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Tests for [UCropScreen]: connection of ViewModel and UI up to the result. */
@RunWith(RobolectricTestRunner::class)
class UCropScreenTest {
    @get:Rule
    val rule = createComposeRule()

    private val options = UCropOptions(Uri.parse("file:///in.jpg"), Uri.parse("file:///out.jpg"))

    private fun viewModel(
        source: FakeImageSource = FakeImageSource(),
        cropper: FakeImageCropper = FakeImageCropper(),
    ) = UCropViewModel(options, source, cropper, { 1024 }, listOf(AspectRatio(null, 1f, 1f), AspectRatio("ORIGINAL", 0f, 0f)))

    @Test
    fun `loads the image and delivers the result after cropping`() {
        var outcome: UCropOutcome? = null
        rule.setThemedContent { UCropScreen(viewModel(), options, true, { outcome = it }, {}) }
        rule.waitUntil(TIMEOUT) { rule.onAllNodes(androidx.compose.ui.test.hasContentDescription("Crop") and androidx.compose.ui.test.hasClickAction() and androidx.compose.ui.test.SemanticsMatcher.expectValue(androidx.compose.ui.semantics.SemanticsProperties.Role, androidx.compose.ui.semantics.Role.Button)).fetchSemanticsNodes().isNotEmpty() }
        rule.cropButton().performClick()
        rule.waitUntil(TIMEOUT) { outcome != null }
        assertTrue(outcome is UCropOutcome.Success)
    }

    @Test
    fun `a load error is reported as result`() {
        var outcome: UCropOutcome? = null
        rule.setThemedContent { UCropScreen(viewModel(FakeImageSource(failure = IllegalStateException("broken"))), options, false, { outcome = it }, {}) }
        rule.waitUntil(TIMEOUT) { outcome != null }
        assertEquals("broken", (outcome as UCropOutcome.Failure).error.message)
    }

    @Test
    fun `cancel is passed on`() {
        var cancelled = 0
        rule.setThemedContent { UCropScreen(viewModel(), options, true, {}, { cancelled++ }) }
        rule.description("Cancel").performClick()
        assertEquals(1, cancelled)
    }

    private companion object {
        const val TIMEOUT = 5_000L
    }
}
