package com.yalantis.ucrop.ui

import android.content.ComponentCallbacks2
import android.content.res.Configuration
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleStartEffect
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
    ReleasePreviewsInBackground(viewModel)
    MaterialTheme(colorScheme = rememberColorScheme()) {
        UCropContent(state, options, actions, showToolbar, modifier, onStatusBarColorChange)
    }
}

/**
 * Light or dark colors of the system. The instance is remembered because a new color scheme recomposes
 * everything that reads a color, which would be the whole screen with every gesture frame.
 */
@Composable
internal fun rememberColorScheme(): ColorScheme {
    val dark = isSystemInDarkTheme()
    return remember(dark) { if (dark) darkColorScheme() else lightColorScheme() }
}

/** Frees the preview frames when the app goes into the background and rebuilds them on return. */
@Composable
private fun ReleasePreviewsInBackground(viewModel: UCropViewModel) {
    val context = LocalContext.current.applicationContext
    DisposableEffect(context, viewModel) {
        val callbacks = trimMemoryCallbacks(viewModel::releasePreviewMemory)
        context.registerComponentCallbacks(callbacks)
        onDispose { context.unregisterComponentCallbacks(callbacks) }
    }
    LifecycleStartEffect(viewModel) {
        viewModel.restorePreviewMemory()
        onStopOrDispose {}
    }
}

/**
 * Calls [release] once the UI is hidden or the system asks for memory in the background. Rotating the
 * device does not report this, so the frames survive configuration changes.
 *
 * @param release frees memory that can be created again
 */
internal fun trimMemoryCallbacks(release: () -> Unit): ComponentCallbacks2 =
    object : ComponentCallbacks2 {
        override fun onTrimMemory(level: Int) {
            if (level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN) release()
        }

        override fun onConfigurationChanged(newConfig: Configuration) = Unit

        @Deprecated("Deprecated in Java")
        override fun onLowMemory() = Unit
    }
