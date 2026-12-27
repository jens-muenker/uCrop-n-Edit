package com.yalantis.ucrop.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yalantis.ucrop.R
import com.yalantis.ucrop.options.UCropOptions
import com.yalantis.ucrop.state.ControlTab
import com.yalantis.ucrop.state.UCropUiState

/**
 * Panel at the end of the side layout: toolbar (optional) above the controls of the selected tab.
 *
 * The controls scroll so that they stay reachable on low phones and with a large font.
 *
 * @param state visible state
 * @param options settings
 * @param actions receiver of the events
 * @param showToolbar `false` if the host provides the toolbar itself (fragment)
 * @param modifier modifier of the element
 */
@Composable
internal fun SideControlPanel(
    state: UCropUiState,
    options: UCropOptions,
    actions: UCropActions,
    showToolbar: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = rememberPalette(options)
    Column(modifier.clip(PANEL_SHAPE).background(palette.panel)) {
        if (showToolbar) {
            UCropToolbar(options, state.isBusy, actions.onCancel, actions.onCrop)
            HorizontalDivider(color = palette.onPanel.copy(alpha = DIVIDER_ALPHA))
        }
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.End + WindowInsetsSides.Bottom))
                .padding(CONTENT_PADDING),
            verticalArrangement = Arrangement.spacedBy(CONTENT_GAP),
        ) {
            SideControls(state, options, palette, actions)
        }
    }
}

/** Name and controls of the selected tab; the rail shows only icons on phones. */
@Composable
private fun ColumnScope.SideControls(
    state: UCropUiState,
    options: UCropOptions,
    palette: UCropPalette,
    actions: UCropActions,
) {
    val valueSize = MaterialTheme.typography.headlineMedium.fontSize
    Text(stringResource(state.tab.labelRes()), color = palette.onPanel, style = MaterialTheme.typography.titleMedium)
    when (state.tab) {
        ControlTab.AspectRatio ->
            AspectRatioGrid(state.aspectItems, state.selectedAspect, palette.active, palette.onPanel, actions.onAspectSelected)
        ControlTab.Rotate -> {
            if (options.rotationWheelEnabled) {
                WheelWithValue(ControlTab.Rotate, state, palette.active, palette.onPanel, actions, valueSize = valueSize)
            } else {
                Text(
                    valueText(ControlTab.Rotate, state),
                    Modifier.align(Alignment.CenterHorizontally),
                    color = palette.active,
                    fontSize = valueSize,
                    fontWeight = FontWeight.Bold,
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(BUTTON_GAP)) {
                if (options.rotationResetButtonEnabled) {
                    RotateButton(R.drawable.ucrop_ic_reset, palette.onPanel, actions.onResetRotation, Modifier.weight(1f))
                }
                if (options.quarterTurnButtonEnabled) {
                    RotateButton(R.drawable.ucrop_ic_angle, palette.onPanel, { actions.onRotateBy(QUARTER_TURN) }, Modifier.weight(1f))
                }
            }
        }
        else -> WheelWithValue(state.tab, state, palette.active, palette.onPanel, actions, valueSize = valueSize)
    }
}

/** Reset or 90 degree button; shares the row with the other one if both are enabled. */
@Composable
private fun RotateButton(
    iconRes: Int,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    FilledTonalIconButton(
        onClick = onClick,
        modifier = modifier.height(BUTTON_HEIGHT),
        colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = color.copy(alpha = BUTTON_ALPHA), contentColor = color),
    ) {
        Icon(painterResource(iconRes), stringResource(R.string.ucrop_rotate))
    }
}

/** Large corners towards the image, as on the bottom panel. */
private val PANEL_SHAPE = RoundedCornerShape(topStart = 28.dp, bottomStart = 28.dp)
private val CONTENT_PADDING = 16.dp
private val CONTENT_GAP = 12.dp
private val BUTTON_GAP = 8.dp
private val BUTTON_HEIGHT = 48.dp
private const val BUTTON_ALPHA = 0.08f
private const val DIVIDER_ALPHA = 0.12f
private const val QUARTER_TURN = 90f

@Preview(widthDp = 280, heightDp = 360)
@Composable
private fun SideControlPanelPreview() {
    SideControlPanel(
        UCropUiState(isLoading = false, tab = ControlTab.Rotate),
        UCropOptions(null, null),
        UCropActions(),
        showToolbar = true,
        modifier = Modifier.width(280.dp),
    )
}
