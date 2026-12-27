package com.yalantis.ucrop.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import com.yalantis.ucrop.options.UCropOptions
import com.yalantis.ucrop.state.AspectItem
import com.yalantis.ucrop.state.ControlTab
import com.yalantis.ucrop.state.UCropUiState
import com.yalantis.ucrop.testBitmap
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Tests for the side layout ([SideCropLayout], [SideControlPanel]) as chosen by [UCropContent] in landscape. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w923dp-h411dp-land-mdpi")
class SideCropLayoutTest {
    @get:Rule
    val rule = createComposeRule()

    private val options = UCropOptions(null, null)
    private var state by mutableStateOf(
        UCropUiState(
            isLoading = false,
            image = testBitmap(40, 20).asImageBitmap(),
            aspectItems = listOf(AspectItem(null, 1f, 1f), AspectItem("ORIGINAL", 0f, 0f)),
            selectedAspect = 1,
        ),
    )
    private var viewport = 0 to 0
    private var statusBar: Color? = null

    private fun show(
        options: UCropOptions = this.options,
        showToolbar: Boolean = true,
        actions: UCropActions = UCropActions(onViewportChanged = { width, height -> viewport = width to height }),
    ) = rule.setThemedContent { UCropContent(state, options, actions, showToolbar, onStatusBarColorChange = { statusBar = it }) }

    @Test
    fun `the image gets the full height and the width next to rail and panel`() {
        show()
        rule.runOnIdle {
            assertEquals(411 - 32, viewport.second)
            assertTrue("width ${viewport.first}", viewport.first in 500..(923 - 80 - 280 - 32))
        }
    }

    @Test
    @Config(qualifiers = "w640dp-h360dp-land-mdpi")
    fun `on a small phone the image keeps most of the height`() {
        show()
        rule.runOnIdle {
            assertEquals(360 - 32, viewport.second)
            assertTrue("width ${viewport.first}", viewport.first >= 280)
        }
    }

    @Test
    fun `toolbar and controls report their events`() {
        var cropped = 0
        var cancelled = 0
        var aspect = -1
        var tab: ControlTab? = null
        show(actions = UCropActions(onCrop = { cropped++ }, onCancel = { cancelled++ }, onAspectSelected = { aspect = it }, onTabSelected = { tab = it }))
        rule.cropButton().performClick()
        rule.description("Cancel").performClick()
        rule.text("1:1").performClick()
        rule.description("Contrast").performClick()
        assertEquals(1, cropped)
        assertEquals(1, cancelled)
        assertEquals(0, aspect)
        assertEquals(ControlTab.Contrast, tab)
    }

    @Test
    fun `the rotate tab has wheel and both buttons`() {
        var rotated = 0f
        var reset = 0
        state = state.copy(tab = ControlTab.Rotate)
        show(actions = UCropActions(onRotateBy = { rotated = it }, onResetRotation = { reset++ }))
        // Tab, wheel, reset and 90 degrees.
        val nodes = rule.allWithDescription("Rotate")
        assertEquals(4, nodes.fetchSemanticsNodes().size)
        nodes[2].performClick()
        nodes[3].performClick()
        assertEquals(1, reset)
        assertEquals(90f, rotated, 0f)
    }

    @Test
    fun `parts of the rotate tab can be switched off`() {
        state = state.copy(tab = ControlTab.Rotate)
        show(options.copy(rotationWheelEnabled = false, rotationResetButtonEnabled = false))
        assertEquals(2, rule.allWithDescription("Rotate").fetchSemanticsNodes().size)
        rule.text(valueText(ControlTab.Rotate, state)).assertExists()
    }

    @Test
    fun `wheel tabs report movement with the tab`() {
        var moved: ControlTab? = null
        state = state.copy(tab = ControlTab.Contrast)
        show(actions = UCropActions(onWheelScroll = { tab, _ -> moved = tab }))
        rule.allWithDescription("Contrast")[1].invokeCustomAction("+")
        assertEquals(ControlTab.Contrast, moved)
    }

    @Test
    fun `without toolbar the controls remain`() {
        show(showToolbar = false)
        rule.text("Edit Photo").assertDoesNotExist()
        rule.text("1:1").assertExists()
    }

    @Test
    fun `hidden controls keep the toolbar on top and show no rail`() {
        show(options.copy(showBottomControls = false))
        rule.text("Edit Photo").assertExists()
        rule.description("Rotate").assertDoesNotExist()
        rule.runOnIdle { assertEquals(923 - 32, viewport.first) }
    }

    @Test
    fun `the status bar lies on the image background`() {
        show()
        rule.runOnIdle { assertEquals(UCropPalette.resolve(options, false).root, statusBar) }
    }

    @Test
    @Config(qualifiers = "w411dp-h923dp-port-mdpi")
    fun `in portrait the status bar lies on the toolbar`() {
        show()
        rule.runOnIdle {
            assertEquals(UCropPalette.resolve(options, false).toolbar, statusBar)
            assertEquals(411 - 32, viewport.first)
        }
    }
}
