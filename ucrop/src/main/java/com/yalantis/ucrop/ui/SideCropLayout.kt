package com.yalantis.ucrop.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.tappableElement
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yalantis.ucrop.options.UCropOptions
import com.yalantis.ucrop.state.ControlTab
import com.yalantis.ucrop.state.UCropUiState
import com.yalantis.ucrop.state.visibleTabs

/**
 * Layout for landscape and large tablets: tabs, image and controls next to each other, so that the image
 * gets the full height.
 *
 * Each part only keeps clear of the window edges it touches. Without a toolbar the host covers the top edge.
 *
 * @param state visible state
 * @param options settings
 * @param actions receiver of the events
 * @param showToolbar `false` if the host provides the toolbar itself (fragment)
 * @param panelWidth width of the control panel without insets
 * @param modifier modifier of the element
 */
@Composable
internal fun SideCropLayout(
    state: UCropUiState,
    options: UCropOptions,
    actions: UCropActions,
    showToolbar: Boolean,
    panelWidth: Dp,
    modifier: Modifier = Modifier,
) {
    val palette = rememberPalette(options)
    val endInset = WindowInsets.safeDrawing.asPaddingValues().calculateEndPadding(LocalLayoutDirection.current)
    val topInset = WindowInsets.safeDrawing.only(WindowInsetsSides.Top)
    Row(modifier.fillMaxSize().then(if (showToolbar) Modifier.windowInsetsPadding(topInset) else Modifier)) {
        ControlRail(visibleTabs(options), state.tab, palette.active, palette.tabInactive, palette.tabBar, actions.onTabSelected)
        CropArea(
            state,
            options,
            actions,
            Modifier.weight(1f).fillMaxHeight().windowInsetsPadding(WindowInsets.tappableElement.only(WindowInsetsSides.Bottom)),
        )
        SideControlPanel(
            state,
            options,
            actions,
            showToolbar,
            Modifier.consumeWindowInsets(WindowInsets.safeDrawing.only(WindowInsetsSides.Start)).fillMaxHeight().width(panelWidth + endInset),
        )
    }
}

@Preview(widthDp = 923, heightDp = 411)
@Preview(widthDp = 640, heightDp = 360)
@Composable
private fun SideCropLayoutPreview() {
    SideCropLayout(UCropUiState(isLoading = false, tab = ControlTab.Rotate), UCropOptions(null, null), UCropActions(), showToolbar = true, panelWidth = 280.dp)
}
