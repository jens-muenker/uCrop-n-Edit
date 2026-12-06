package com.yalantis.ucrop.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import com.yalantis.ucrop.filter.FilterState
import com.yalantis.ucrop.options.UCropOptions
import com.yalantis.ucrop.state.AspectItem
import com.yalantis.ucrop.state.ControlTab
import com.yalantis.ucrop.state.UCropUiState
import com.yalantis.ucrop.state.visibleTabs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.Locale

/** Tests for [ControlPanel]: content per tab, value display and visible tabs. */
@RunWith(RobolectricTestRunner::class)
class ControlPanelTest {
    @get:Rule
    val rule = createComposeRule()

    private val options = UCropOptions(null, null)
    private val state =
        UCropUiState(
            isLoading = false,
            angle = 12.34f,
            scale = 1.5f,
            filters = FilterState(brightness = 5.9f, contrast = -3f, saturation = 7f, sharpness = 0.25f),
            aspectItems = listOf(AspectItem(null, 1f, 1f), AspectItem("ORIGINAL", 0f, 0f)),
            selectedAspect = 1,
        )

    @Test
    fun `value display per tab`() {
        Locale.setDefault(Locale.US)
        assertEquals("", valueText(ControlTab.AspectRatio, state))
        assertEquals("12.3°", valueText(ControlTab.Rotate, state))
        assertEquals("0.0°", valueText(ControlTab.Rotate, state.copy(angle = -0.01f)))
        assertEquals("150%", valueText(ControlTab.Scale, state))
        assertEquals("5", valueText(ControlTab.Brightness, state))
        assertEquals("-3", valueText(ControlTab.Contrast, state))
        assertEquals("7", valueText(ControlTab.Saturation, state))
        assertEquals("2", valueText(ControlTab.Sharpness, state))
    }

    @Test
    fun `visible tabs follow the settings`() {
        assertEquals(ControlTab.entries, visibleTabs(options))
        val reduced = options.copy(fixedAspectRatio = 1f, brightnessEnabled = false, contrastEnabled = false, saturationEnabled = false, sharpnessEnabled = false)
        assertEquals(listOf(ControlTab.Rotate, ControlTab.Scale), visibleTabs(reduced))
    }

    @Test
    fun `disabling rotation removes the rotate tab`() {
        assertTrue(ControlTab.Rotate !in visibleTabs(options.copy(rotationEnabled = false)))
    }

    @Test
    fun `zoom tab and an empty rotate tab disappear`() {
        assertTrue(ControlTab.Scale !in visibleTabs(options.copy(scaleEnabled = false)))
        val noControls = options.copy(rotationWheelEnabled = false, quarterTurnButtonEnabled = false, rotationResetButtonEnabled = false)
        assertTrue(ControlTab.Rotate !in visibleTabs(noControls))
        assertTrue(ControlTab.Rotate in visibleTabs(noControls.copy(rotationResetButtonEnabled = true)))
    }

    @Test
    fun `parts of the rotate tab can be switched off`() {
        val only = options.copy(rotationWheelEnabled = false, rotationResetButtonEnabled = false)
        rule.setThemedContent { ControlPanel(state.copy(tab = ControlTab.Rotate), only, UCropActions()) }
        // The 90 degree button and the tab remain.
        assertEquals(2, rule.allWithDescription("Rotate").fetchSemanticsNodes().size)
    }

    @Test
    fun `without any tab there are no controls`() {
        val none =
            options.copy(
                fixedAspectRatio = 1f, rotationEnabled = false, scaleEnabled = false, brightnessEnabled = false,
                contrastEnabled = false, saturationEnabled = false, sharpnessEnabled = false,
            )
        rule.setThemedContent { ControlPanel(state.copy(tab = ControlTab.Scale), none, UCropActions()) }
        assertTrue(rule.allWithDescription("Scale").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun `the aspect ratio tab shows the list and reports selection`() {
        var selected = -1
        rule.setThemedContent { ControlPanel(state.copy(tab = ControlTab.AspectRatio), options, UCropActions(onAspectSelected = { selected = it })) }
        rule.text("1:1").performClick()
        assertEquals(0, selected)
    }

    @Test
    fun `the rotate tab has reset and 90 degree buttons`() {
        var rotated = 0f
        var reset = 0
        rule.setThemedContent {
            ControlPanel(state.copy(tab = ControlTab.Rotate), options, UCropActions(onRotateBy = { rotated = it }, onResetRotation = { reset++ }))
        }
        rule.text("12.3°".let { String.format(Locale.getDefault(), "%.1f°", 12.34f) }).assertExists()
        rule.allWithDescription("Rotate")[0].performClick()
        assertEquals(1, reset)
        rule.allWithDescription("Rotate")[2].performClick()
        assertEquals(90f, rotated, 0f)
    }

    @Test
    fun `wheel tabs report movement with the tab`() {
        var tab: ControlTab? = null
        var delta = 0f
        var ended = 0
        var started = 0
        rule.setThemedContent {
            ControlPanel(
                state.copy(tab = ControlTab.Contrast),
                options,
                UCropActions(onInteractionStart = { started++ }, onWheelScroll = { t, d -> tab = t; delta = d }, onWheelEnd = { ended++ }),
            )
        }
        val wheel = rule.allWithDescription("Contrast").onFirst()
        wheel.invokeCustomAction("+")
        assertEquals(ControlTab.Contrast, tab)
        assertTrue(delta > 0f)
        assertEquals(1, started)
        assertEquals(1, ended)
    }

    @Test
    fun `the tab bar reports the choice`() {
        var selected: ControlTab? = null
        rule.setThemedContent { ControlPanel(state.copy(tab = ControlTab.Scale), options, UCropActions(onTabSelected = { selected = it })) }
        rule.allWithDescription("Sharpness")[0].performSemanticsAction(SemanticsActions.OnClick)
        assertEquals(ControlTab.Sharpness, selected)
    }
}
