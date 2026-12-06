package com.yalantis.ucrop.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import com.yalantis.ucrop.R
import com.yalantis.ucrop.options.TitleAlignment
import com.yalantis.ucrop.options.UCropOptions
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Tests for [UCropToolbar]: title, cancel, confirm and the progress indicator. */
@RunWith(RobolectricTestRunner::class)
class UCropToolbarTest {
    @get:Rule
    val rule = createComposeRule()

    private val options = UCropOptions(null, null)

    @Test
    fun `shows the default title and reports cancel and confirm`() {
        var cancelled = 0
        var cropped = 0
        rule.setThemedContent { UCropToolbar(options, busy = false, onCancel = { cancelled++ }, onCrop = { cropped++ }) }
        rule.text("Edit Photo").assertExists()
        rule.description("Cancel").performClick()
        rule.cropButton().performClick()
        assertEquals(1, cancelled)
        assertEquals(1, cropped)
    }

    @Test
    fun `custom title and alignment`() {
        var alignment by mutableStateOf(TitleAlignment.Start)
        rule.setThemedContent { UCropToolbar(options.copy(toolbarTitle = "My title", toolbarTitleAlignment = alignment), false, {}, {}) }
        TitleAlignment.entries.forEach {
            alignment = it
            rule.waitForIdle()
            rule.text("My title").assertExists()
        }
    }

    @Test
    fun `custom icons`() {
        rule.setThemedContent { UCropToolbar(options.copy(cancelDrawableRes = R.drawable.ucrop_ic_cross, cropDrawableRes = R.drawable.ucrop_ic_next), false, {}, {}) }
        rule.cropButton().assertExists()
    }

    @Test
    fun `busy replaces confirm with the progress indicator`() {
        var cropped = 0
        rule.setThemedContent { UCropToolbar(options, busy = true, onCancel = {}, onCrop = { cropped++ }) }
        rule.cropButton().assertDoesNotExist()
        assertEquals(0, cropped)
    }
}
