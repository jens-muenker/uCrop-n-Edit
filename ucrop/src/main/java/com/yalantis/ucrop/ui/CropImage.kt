package com.yalantis.ucrop.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.onSizeChanged
import com.yalantis.ucrop.state.UCropUiState

/**
 * Draws the image with its current transformation and color filters and receives the gestures.
 *
 * The transformation is only read in the draw phase so that a gesture frame causes no recomposition.
 *
 * @param state visible state
 * @param actions receiver of the events
 * @param modifier modifier of the element
 */
@Composable
internal fun CropImage(
    state: UCropUiState,
    actions: UCropActions,
    modifier: Modifier = Modifier,
) {
    val filters = state.filters
    val colorFilter =
        remember(filters.brightness, filters.contrast, filters.saturation) {
            if (filters.hasColorAdjustment) ColorFilter.colorMatrix(ColorMatrix(filters.toColorMatrix())) else null
        }
    Canvas(
        modifier =
            modifier
                .fillMaxSize()
                .clipToBounds()
                .onSizeChanged { actions.onViewportChanged(it.width, it.height) }
                .cropGestures(actions),
    ) {
        val image = state.image ?: return@Canvas
        withTransform({ transform(state.transform.toComposeMatrix()) }) {
            drawImage(image, colorFilter = colorFilter, filterQuality = FilterQuality.Medium)
        }
    }
}
