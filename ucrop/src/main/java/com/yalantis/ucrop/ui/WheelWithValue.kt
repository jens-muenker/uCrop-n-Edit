package com.yalantis.ucrop.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.yalantis.ucrop.state.ControlTab
import com.yalantis.ucrop.state.UCropUiState

/** Text size of a wheel value in the bottom panel, where height is scarce. */
internal val COMPACT_VALUE_SIZE = 13.sp

/**
 * Wheel of a tab with its current value above it.
 *
 * @param tab the tab
 * @param state visible state
 * @param active color of the value and the center line
 * @param line color of the ticks
 * @param actions receiver of the events
 * @param modifier modifier of the element
 * @param valueSize text size of the value
 */
@Composable
internal fun WheelWithValue(
    tab: ControlTab,
    state: UCropUiState,
    active: Color,
    line: Color,
    actions: UCropActions,
    modifier: Modifier = Modifier,
    valueSize: TextUnit = COMPACT_VALUE_SIZE,
) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text(valueText(tab, state), color = active, fontSize = valueSize, fontWeight = FontWeight.Bold)
        ProgressWheel(
            description = stringResource(tab.labelRes()),
            middleLineColor = active,
            lineColor = line,
            onScrollStart = actions.onInteractionStart,
            onScroll = { actions.onWheelScroll(tab, it) },
            onScrollEnd = actions.onWheelEnd,
        )
    }
}

@Preview
@Composable
private fun WheelWithValuePreview() {
    WheelWithValue(ControlTab.Scale, UCropUiState(isLoading = false), Color(0xFFFF6300), Color.Gray, UCropActions())
}
