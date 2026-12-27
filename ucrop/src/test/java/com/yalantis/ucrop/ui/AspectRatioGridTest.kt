package com.yalantis.ucrop.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import com.yalantis.ucrop.state.AspectItem
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Tests for [AspectRatioGrid]: selected entry and index of a tapped entry. */
@RunWith(RobolectricTestRunner::class)
class AspectRatioGridTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `marks the selected entry and reports the tapped index`() {
        var tapped = -1
        val items = listOf(AspectItem(null, 1f, 1f), AspectItem(null, 3f, 4f), AspectItem("ORIGINAL", 0f, 0f))
        rule.setThemedContent { AspectRatioGrid(items, 1, Color.Red, Color.Gray, { tapped = it }) }
        rule.text("3:4").assertIsSelected()
        rule.text("ORIGINAL").assertIsNotSelected()
        rule.text("ORIGINAL").performClick()
        assertEquals(2, tapped)
    }
}
