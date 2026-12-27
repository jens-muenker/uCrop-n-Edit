package com.yalantis.ucrop.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.yalantis.ucrop.options.UCropOptions
import com.yalantis.ucrop.state.UCropUiState
import com.yalantis.ucrop.state.visibleTabs

/**
 * Content of the crop screen without logic: toolbar (optional), image area and controls.
 *
 * The controls are below or beside the image, see [ControlsPlacement]. The size of this element decides,
 * not the window, because the fragment can be embedded in a part of the window.
 *
 * @param state visible state
 * @param options settings
 * @param actions receiver of the events
 * @param showToolbar `false` if the host provides the toolbar itself (fragment)
 * @param modifier modifier of the element
 * @param onStatusBarColorChange reports the color behind the status bar, which depends on the placement
 */
@Composable
internal fun UCropContent(
    state: UCropUiState,
    options: UCropOptions,
    actions: UCropActions,
    showToolbar: Boolean,
    modifier: Modifier = Modifier,
    onStatusBarColorChange: (Color) -> Unit = {},
) {
    val palette = rememberPalette(options)
    val hasControls = options.showBottomControls && visibleTabs(options).isNotEmpty()
    BoxWithConstraints(modifier.fillMaxSize().background(palette.root)) {
        val placement = if (hasControls) ControlsPlacement.of(maxWidth, maxHeight) else ControlsPlacement.Bottom
        val statusBarColor = if (placement == ControlsPlacement.Side) palette.root else palette.toolbar
        LaunchedEffect(statusBarColor) { onStatusBarColorChange(statusBarColor) }
        when (placement) {
            ControlsPlacement.Side -> SideCropLayout(state, options, actions, showToolbar, ControlsPlacement.panelWidth(maxWidth))
            ControlsPlacement.Bottom ->
                Column(Modifier.fillMaxSize()) {
                    if (showToolbar) UCropToolbar(options, state.isBusy, actions.onCancel, actions.onCrop)
                    CropArea(state, options, actions, Modifier.weight(1f).fillMaxWidth())
                    if (hasControls) ControlPanel(state, options, actions)
                }
        }
    }
}

@Preview
@Preview(widthDp = 923, heightDp = 411)
@Composable
private fun UCropContentPreview() {
    UCropContent(UCropUiState(isLoading = false), UCropOptions(null, null), UCropActions(), showToolbar = true)
}
