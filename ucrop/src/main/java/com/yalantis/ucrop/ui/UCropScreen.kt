package com.yalantis.ucrop.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yalantis.ucrop.options.UCropOptions
import com.yalantis.ucrop.state.UCropOutcome
import com.yalantis.ucrop.state.UCropViewModel

/**
 * Crop screen: connects the [UCropViewModel] with [UCropContent].
 *
 * @param viewModel the state holder
 * @param options settings
 * @param showToolbar `false` if the host provides the toolbar itself (fragment)
 * @param onOutcome called once as soon as result or error are known
 * @param onCancel cancel selected
 * @param modifier modifier of the element
 * @param onStatusBarColorChange reports the color behind the status bar so that its icons stay readable
 */
@Composable
internal fun UCropScreen(
    viewModel: UCropViewModel,
    options: UCropOptions,
    showToolbar: Boolean,
    onOutcome: (UCropOutcome) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    onStatusBarColorChange: (Color) -> Unit = {},
) {
    val state = viewModel.state.collectAsStateWithLifecycle().value
    val actions =
        remember(viewModel, onCancel) {
            UCropActions(
                onViewportChanged = viewModel::onViewportChanged,
                onInteractionStart = viewModel::onInteractionStart,
                onTransform = viewModel::onTransform,
                onInteractionEnd = viewModel::onInteractionEnd,
                onDoubleTap = viewModel::onDoubleTap,
                onTabSelected = viewModel::selectTab,
                onAspectSelected = viewModel::selectAspectRatio,
                onWheelScroll = viewModel::onWheelScroll,
                onWheelEnd = viewModel::onWheelEnd,
                onRotateBy = viewModel::rotateBy,
                onResetRotation = viewModel::resetRotation,
                onCropRectDragging = viewModel::onCropRectDragging,
                onCropRectCommitted = viewModel::onCropRectCommitted,
                onCrop = viewModel::crop,
                onCancel = onCancel,
            )
        }
    LaunchedEffect(state.outcome) { state.outcome?.let(onOutcome) }
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()) {
        UCropContent(state, options, actions, showToolbar, modifier, onStatusBarColorChange)
    }
}
