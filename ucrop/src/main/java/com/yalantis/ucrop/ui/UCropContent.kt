package com.yalantis.ucrop.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yalantis.ucrop.R
import com.yalantis.ucrop.options.UCropOptions
import com.yalantis.ucrop.state.UCropUiState

/**
 * Content of the crop screen without logic: toolbar (optional), image area and bottom controls.
 *
 * While loading or cropping, an invisible layer intercepts all touches (like the former blocking
 * view).
 *
 * @param state visible state
 * @param options settings
 * @param actions receiver of the events
 * @param showToolbar `false` if the host provides the toolbar itself (fragment)
 * @param modifier modifier of the element
 */
@Composable
internal fun UCropContent(
    state: UCropUiState,
    options: UCropOptions,
    actions: UCropActions,
    showToolbar: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize().background(Color(options.rootBackgroundColor))) {
        if (showToolbar) UCropToolbar(options, state.isBusy, actions.onCancel, actions.onCrop)
        Box(Modifier.weight(1f).fillMaxSize()) {
            if (state.image == null) {
                Icon(
                    painterResource(R.drawable.ucrop_vector_ic_crop),
                    contentDescription = null,
                    modifier = Modifier.size(200.dp).align(Alignment.Center),
                    tint = Color(options.logoColor),
                )
            }
            Box(Modifier.fillMaxSize().padding(IMAGE_PADDING)) {
                CropImage(state, actions)
            }
            CropOverlay(state.cropRect, options, IMAGE_PADDING, actions)
            if (state.isBusy) {
                Box(Modifier.fillMaxSize().pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent().changes.forEach { it.consume() } } })
                CircularProgressIndicator(Modifier.align(Alignment.Center), color = Color(options.activeControlsColor))
            }
        }
        if (options.showBottomControls) {
            ControlPanel(state, options, actions, Modifier.windowInsetsPadding(WindowInsets.navigationBars))
        }
    }
}

private val IMAGE_PADDING = 16.dp

@Preview
@Composable
private fun UCropContentPreview() {
    UCropContent(UCropUiState(isLoading = false), UCropOptions(null, null), UCropActions(), showToolbar = true)
}
