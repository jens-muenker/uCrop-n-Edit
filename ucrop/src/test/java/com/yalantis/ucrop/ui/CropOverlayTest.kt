package com.yalantis.ucrop.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.yalantis.ucrop.geometry.FRect
import com.yalantis.ucrop.options.UCropOptions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Tests for [CropOverlay]: drawing in all variants and dragging the frame in freestyle mode. */
@RunWith(RobolectricTestRunner::class)
class CropOverlayTest {
    @get:Rule
    val rule = createComposeRule()

    private val rect = FRect(50f, 50f, 250f, 250f)
    private val base = UCropOptions(null, null)

    private fun show(
        options: UCropOptions,
        actions: UCropActions = UCropActions(),
        cropRect: FRect = rect,
    ) {
        rule.setThemedContent {
            Box(Modifier.size(400.dp).testTag("overlay")) { CropOverlay(cropRect, options, 16.dp, actions) }
        }
    }

    @Test
    fun `draws the rectangle`() {
        show(base)
        rule.onNodeWithTag("overlay").assertExists()
    }

    @Test
    fun `draws the circular cut-out without grid and frame`() {
        show(base.copy(circleDimmedLayer = true, showCropGrid = false, showCropFrame = false))
        rule.onNodeWithTag("overlay").assertExists()
    }

    @Test
    fun `an empty frame draws nothing`() {
        show(base, cropRect = FRect.EMPTY)
        rule.onNodeWithTag("overlay").assertExists()
    }

    @Test
    fun `freestyle mode draws corner handles`() {
        show(base.copy(freestyleCrop = true, cropFrameStrokePx = 2, gridStrokePx = 2))
        rule.onNodeWithTag("overlay").assertExists()
    }

    @Test
    fun `dragging a corner reports the intermediate and the final frame`() {
        val dragging = mutableListOf<FRect>()
        var committed: FRect? = null
        show(base.copy(freestyleCrop = true), UCropActions(onCropRectDragging = { dragging += it }, onCropRectCommitted = { committed = it }))
        // Because of the 16 dp inset the frame at (50,50) is at (66,66).
        rule.onNodeWithTag("overlay").performTouchInput {
            down(Offset(66f, 66f))
            moveTo(Offset(96f, 106f))
            up()
        }
        assertTrue(dragging.isNotEmpty())
        assertEquals(FRect(80f, 90f, 250f, 250f), committed)
    }

    @Test
    fun `moving the frame`() {
        var committed: FRect? = null
        show(base.copy(freestyleCrop = true), UCropActions(onCropRectCommitted = { committed = it }))
        rule.onNodeWithTag("overlay").performTouchInput {
            down(Offset(166f, 166f))
            moveTo(Offset(186f, 176f))
            up()
        }
        assertEquals(FRect(70f, 60f, 270f, 260f), committed)
    }

    @Test
    fun `a touch outside the frame is ignored`() {
        var committed: FRect? = null
        show(base.copy(freestyleCrop = true), UCropActions(onCropRectCommitted = { committed = it }))
        rule.onNodeWithTag("overlay").performTouchInput {
            down(Offset(380f, 380f))
            moveTo(Offset(390f, 390f))
            up()
        }
        assertEquals(null, committed)
    }

    @Test
    fun `without freestyle mode dragging does nothing`() {
        var committed: FRect? = null
        show(base, UCropActions(onCropRectCommitted = { committed = it }))
        rule.onNodeWithTag("overlay").performTouchInput {
            down(Offset(66f, 66f))
            moveTo(Offset(96f, 106f))
            up()
        }
        assertEquals(null, committed)
    }
}
