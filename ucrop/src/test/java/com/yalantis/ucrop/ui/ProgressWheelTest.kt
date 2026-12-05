package com.yalantis.ucrop.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Tests for [ProgressWheel]: swiping reports start, movement and end; TalkBack actions move the wheel. */
@RunWith(RobolectricTestRunner::class)
class ProgressWheelTest {
    @get:Rule
    val rule = createComposeRule()

    private val events = mutableListOf<String>()
    private var total = 0f

    private fun setWheel() {
        rule.setThemedContent {
            ProgressWheel(
                description = "Wheel",
                middleLineColor = Color.Red,
                lineColor = Color.Black,
                onScrollStart = { events += "start" },
                onScroll = { total += it; events += "scroll" },
                onScrollEnd = { events += "end" },
            )
        }
    }

    @Test
    fun `swiping left reports positive movement`() {
        setWheel()
        rule.description("Wheel").performTouchInput { swipeLeft() }
        assertEquals("start", events.first())
        assertEquals("end", events.last())
        assertTrue(total > 0f)
    }

    @Test
    fun `swiping right reports negative movement`() {
        setWheel()
        rule.description("Wheel").performTouchInput { swipeRight() }
        assertTrue(total < 0f)
    }

    @Test
    fun `TalkBack actions move by a fixed step`() {
        setWheel()
        rule.runOnIdle { }
        assertTrue(rule.description("Wheel").invokeCustomAction("+"))
        assertEquals(listOf("start", "scroll", "end"), events)
        assertEquals(60f, total, 0f)
        rule.description("Wheel").invokeCustomAction("-")
        assertEquals(0f, total, 0f)
    }
}
