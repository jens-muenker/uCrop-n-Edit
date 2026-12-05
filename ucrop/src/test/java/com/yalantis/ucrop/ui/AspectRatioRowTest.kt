package com.yalantis.ucrop.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import com.yalantis.ucrop.state.AspectItem
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Tests for [AspectRatioRow]: labels, selection and click. */
@RunWith(RobolectricTestRunner::class)
class AspectRatioRowTest {
    @get:Rule
    val rule = createComposeRule()

    private val items = listOf(AspectItem(null, 1f, 1f), AspectItem(null, 3f, 4f), AspectItem("ORIGINAL", 0f, 0f))

    @Test
    fun `shows all entries and reports the tapped one`() {
        var selected = -1
        rule.setThemedContent { AspectRatioRow(items, 2, Color.Red, Color.Black, { selected = it }) }
        rule.text("1:1").assertExists()
        rule.text("3:4").performClick()
        assertEquals(1, selected)
        rule.text("ORIGINAL").performClick()
        assertEquals(2, selected)
    }

    @Test
    fun `the selected entry is marked as selected`() {
        rule.setThemedContent { AspectRatioRow(items, 1, Color.Red, Color.Black, {}) }
        rule.text("3:4").assertExists()
        rule.onNode(androidx.compose.ui.test.hasText("3:4").or(androidx.compose.ui.test.hasAnyDescendant(androidx.compose.ui.test.hasText("3:4"))) and androidx.compose.ui.test.hasClickAction()).assertIsSelected()
    }
}
