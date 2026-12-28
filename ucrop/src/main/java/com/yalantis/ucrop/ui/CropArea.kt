package com.yalantis.ucrop.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yalantis.ucrop.R
import com.yalantis.ucrop.options.UCropOptions
import com.yalantis.ucrop.state.UCropUiState

/**
 * Image with the crop frame, the same in every layout.
 *
 * While loading or cropping, an invisible layer intercepts all touches (like the former blocking
 * view).
 *
 * @param state visible state
 * @param options settings
 * @param actions receiver of the events
 * @param modifier modifier of the element
 */
@Composable
internal fun CropArea(
    state: UCropUiState,
    options: UCropOptions,
    actions: UCropActions,
    modifier: Modifier = Modifier,
) {
    val palette = rememberPalette(options)
    Box(modifier) {
        if (state.image == null) {
            Icon(
                painterResource(R.drawable.ucrop_vector_ic_crop),
                contentDescription = null,
                modifier = Modifier.size(200.dp).align(Alignment.Center),
                tint = palette.logo,
            )
        }
        Box(Modifier.fillMaxSize().padding(IMAGE_PADDING)) {
            CropImage(state, actions)
        }
        CropOverlay(state.cropRect, options, IMAGE_PADDING, actions)
        if (state.isBusy) {
            Box(Modifier.fillMaxSize().pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent().changes.forEach { it.consume() } } })
            CircularProgressIndicator(Modifier.align(Alignment.Center), color = palette.active)
        }
    }
}

private val IMAGE_PADDING = 16.dp

@Preview
@Composable
private fun CropAreaPreview() {
    CropArea(UCropUiState(isLoading = false), UCropOptions(null, null), UCropActions(), Modifier.size(300.dp))
}
