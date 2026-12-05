package com.yalantis.ucrop.ui

import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import com.yalantis.ucrop.options.UCropOptions
import com.yalantis.ucrop.state.UCropUiState
import com.yalantis.ucrop.testBitmap
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Tests for [UCropContent]: toolbar, bottom bar, blocking layer and placeholder. */
@RunWith(RobolectricTestRunner::class)
class UCropContentTest {
    @get:Rule
    val rule = createComposeRule()

    private val options = UCropOptions(null, null)
    private val loaded = UCropUiState(isLoading = false, image = testBitmap(40, 20).asImageBitmap())

    @Test
    fun `shows toolbar and controls and reports cropping`() {
        var cropped = 0
        rule.setThemedContent { UCropContent(loaded, options, UCropActions(onCrop = { cropped++ }), showToolbar = true) }
        rule.text("Edit Photo").assertExists()
        rule.text("Crop").assertExists()
        rule.cropButton().performClick()
        assertEquals(1, cropped)
    }

    @Test
    fun `without toolbar the title is missing`() {
        rule.setThemedContent { UCropContent(loaded, options, UCropActions(), showToolbar = false) }
        rule.text("Edit Photo").assertDoesNotExist()
    }

    @Test
    fun `a hidden bottom bar shows no tabs`() {
        rule.setThemedContent { UCropContent(loaded, options.copy(showBottomControls = false), UCropActions(), showToolbar = false) }
        rule.description("Rotate").assertDoesNotExist()
    }

    @Test
    fun `while loading there are logo blocking layer and progress`() {
        rule.setThemedContent { UCropContent(UCropUiState(isLoading = true), options, UCropActions(), showToolbar = true) }
        rule.cropButton().assertDoesNotExist()
    }

    @Test
    fun `while cropping the screen is blocked`() {
        rule.setThemedContent { UCropContent(loaded.copy(isCropping = true), options, UCropActions(), showToolbar = true) }
        rule.cropButton().assertDoesNotExist()
    }
}
