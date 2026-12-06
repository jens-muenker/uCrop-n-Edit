package com.yalantis.ucrop.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import com.yalantis.ucrop.R
import com.yalantis.ucrop.state.ControlTab
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Tests for [ControlTabBar]: icons, label of the selected tab and selection. */
@RunWith(RobolectricTestRunner::class)
class ControlTabBarTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `only the selected tab shows its label and tapping selects`() {
        var selected: ControlTab? = null
        rule.setThemedContent { ControlTabBar(ControlTab.entries, ControlTab.Rotate, Color.Red, Color.Gray, Color.Black, { selected = it }) }
        rule.text("Rotate").assertExists()
        rule.text("Brightness").assertDoesNotExist()
        rule.description("Brightness").performClick()
        assertEquals(ControlTab.Brightness, selected)
    }

    @Test
    fun `every tab has an icon and a label`() {
        ControlTab.entries.forEach { tab ->
            assertEquals(true, tab.iconRes() != 0)
            assertEquals(true, tab.labelRes() != 0)
        }
        assertEquals(R.string.ucrop_crop, ControlTab.AspectRatio.labelRes())
    }
}
