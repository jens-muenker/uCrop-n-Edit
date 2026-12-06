package com.yalantis.ucrop.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pinch
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.dp
import com.yalantis.ucrop.filter.FilterState
import com.yalantis.ucrop.state.UCropUiState
import com.yalantis.ucrop.testBitmap
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Tests for [CropImage] and the gestures: size, drag, two finger gesture and double tap. */
@RunWith(RobolectricTestRunner::class)
class CropImageTest {
    @get:Rule
    val rule = createComposeRule()

    private val log = mutableListOf<String>()
    private var transforms = 0
    private var viewport = 0 to 0
    private var lastZoom = 1f
    private var doubleTap: Offset? = null

    private val actions =
        UCropActions(
            onViewportChanged = { w, h -> viewport = w to h },
            onInteractionStart = { log += "start" },
            onTransform = { _, _, zoom, _ -> transforms++; lastZoom = zoom },
            onInteractionEnd = { log += "end" },
            onDoubleTap = { doubleTap = it },
        )

    private fun show(state: UCropUiState) {
        rule.setThemedContent { Box(Modifier.size(200.dp).testTag("image")) { CropImage(state, actions) } }
    }

    private val loaded = UCropUiState(isLoading = false, image = testBitmap(100, 50).asImageBitmap())

    @Test
    fun `reports the size of the area`() {
        show(loaded)
        rule.waitForIdle()
        assertEquals(200 to 200, viewport)
    }

    @Test
    fun `draws with a color filter`() {
        show(loaded.copy(filters = FilterState(brightness = 20f, contrast = 5f, saturation = 10f)))
        rule.onNodeWithTag("image").assertExists()
    }

    @Test
    fun `draws without an image`() {
        show(UCropUiState())
        rule.onNodeWithTag("image").assertExists()
    }

    @Test
    fun `dragging reports start movement and end`() {
        show(loaded)
        rule.onNodeWithTag("image").performTouchInput { swipe(Offset(50f, 50f), Offset(120f, 90f)) }
        assertEquals("start", log.first())
        assertEquals("end", log.last())
        assertTrue(transforms > 0)
    }

    @Test
    fun `a two finger gesture reports zoom`() {
        show(loaded)
        rule.onNodeWithTag("image").performTouchInput {
            pinch(Offset(80f, 100f), Offset(60f, 100f), Offset(120f, 100f), Offset(140f, 100f))
        }
        assertTrue(lastZoom != 1f)
    }

    @Test
    fun `a double tap reports the position`() {
        show(loaded)
        rule.onNodeWithTag("image").performTouchInput { doubleClick(Offset(100f, 80f)) }
        assertEquals(Offset(100f, 80f), doubleTap)
    }
}
