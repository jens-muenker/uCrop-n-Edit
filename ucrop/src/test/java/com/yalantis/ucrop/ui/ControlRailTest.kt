package com.yalantis.ucrop.ui

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yalantis.ucrop.state.ControlTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Tests for [ControlRail]: labels depending on the height, selection and scrolling. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w1280dp-h800dp-land")
class ControlRailTest {
    @get:Rule
    val rule = createComposeRule()

    private var selected by mutableStateOf(ControlTab.AspectRatio)

    private fun show(height: Dp) =
        rule.setThemedContent {
            ControlRail(ControlTab.entries, selected, Color.Red, Color.Gray, Color.Black, { selected = it }, Modifier.height(height))
        }

    @Test
    fun `a high rail shows labels`() {
        show(700.dp)
        rule.text("Rotate").assertIsDisplayed()
        rule.text("Sharpness").assertIsDisplayed()
    }

    @Test
    fun `a low rail shows only icons with a touch target of 48 dp`() {
        show(360.dp)
        rule.text("Rotate").assertDoesNotExist()
        rule.description("Rotate").assertHeightIsAtLeast(48.dp)
        rule.description("Crop").assertIsDisplayed()
        rule.description("Sharpness").assertIsDisplayed()
    }

    @Test
    fun `tapping a tab selects it`() {
        show(360.dp)
        rule.description("Brightness").performClick()
        rule.runOnIdle { assertEquals(ControlTab.Brightness, selected) }
        rule.description("Brightness").assertIsSelected()
    }

    @Test
    fun `a rail that is too low scrolls to the selected tab`() {
        selected = ControlTab.Sharpness
        show(200.dp)
        rule.waitForIdle()
        rule.description("Sharpness").assertIsDisplayed()
    }

    @Test
    fun `scrolling to the selected tab leaves room for its indicator`() {
        selected = ControlTab.Sharpness
        show(200.dp)
        rule.waitForIdle()
        // 4 dp padding of the rail and 4 dp for the indicator, which is taller than the item.
        val bottom = rule.description("Sharpness").getUnclippedBoundsInRoot().bottom
        assertTrue("bottom is $bottom", bottom <= 192.dp)
    }
}
