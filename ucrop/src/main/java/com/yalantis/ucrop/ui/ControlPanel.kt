package com.yalantis.ucrop.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yalantis.ucrop.R
import com.yalantis.ucrop.options.UCropOptions
import com.yalantis.ucrop.state.ControlTab
import com.yalantis.ucrop.state.UCropUiState
import com.yalantis.ucrop.state.visibleTabs
import java.util.Locale
import kotlin.math.abs

/** Height of the area above the tab bar; leaves room around the 40 dp wheel and its value. */
private val WHEEL_AREA_HEIGHT = 88.dp

/** Large corner radius of the panel, as used by Material 3 Expressive containers. */
private val PANEL_CORNER = 28.dp

/** Angles with a smaller absolute value are shown as 0° so that no "-0.0°" appears. */
private const val ZERO_ANGLE_EPSILON = 0.05f

/**
 * Value a tab shows above its wheel.
 *
 * @param tab the tab
 * @param state visible state
 * @return text such as `45.0°`, `120%` or `-12`; empty for the aspect ratio
 */
internal fun valueText(
    tab: ControlTab,
    state: UCropUiState,
): String =
    when (tab) {
        ControlTab.AspectRatio -> ""
        ControlTab.Rotate -> String.format(Locale.getDefault(), "%.1f°", if (abs(state.angle) < ZERO_ANGLE_EPSILON) 0f else state.angle)
        ControlTab.Scale -> String.format(Locale.getDefault(), "%d%%", (state.scale * 100).toInt())
        ControlTab.Brightness -> String.format(Locale.getDefault(), "%d", state.filters.brightness.toInt())
        ControlTab.Contrast -> String.format(Locale.getDefault(), "%d", state.filters.contrast.toInt())
        ControlTab.Saturation -> String.format(Locale.getDefault(), "%d", state.filters.saturation.toInt())
        ControlTab.Sharpness -> String.format(Locale.getDefault(), "%d", (state.filters.sharpness * 10).toInt())
    }

/**
 * Bottom controls: content of the selected tab (aspect ratios or wheel) above the tab bar.
 *
 * @param state visible state
 * @param options settings
 * @param actions receiver of the events
 * @param modifier modifier of the element
 */
@Composable
internal fun ControlPanel(
    state: UCropUiState,
    options: UCropOptions,
    actions: UCropActions,
    modifier: Modifier = Modifier,
) {
    val palette = rememberPalette(options)
    val active = palette.active
    val wheelLine = palette.onPanel
    val tab = state.tab
    val tabs = visibleTabs(options)
    if (tabs.isEmpty()) return
    Column(modifier.fillMaxWidth()) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(WHEEL_AREA_HEIGHT)
                .background(palette.panel, RoundedCornerShape(topStart = PANEL_CORNER, topEnd = PANEL_CORNER)),
        ) {
            when (tab) {
                ControlTab.AspectRatio ->
                    AspectRatioRow(state.aspectItems, state.selectedAspect, active, palette.onPanel, actions.onAspectSelected)
                ControlTab.Rotate -> RotateControls(state, options, active, wheelLine, actions)
                else -> WheelWithValue(tab, state, active, wheelLine, actions, Modifier.fillMaxSize())
            }
        }
        ControlTabBar(tabs, tab, active, palette.tabInactive, palette.tabBar, actions.onTabSelected)
    }
}

/** Content of the rotate tab; every element can be switched off on its own. */
@Composable
private fun RotateControls(
    state: UCropUiState,
    options: UCropOptions,
    active: Color,
    line: Color,
    actions: UCropActions,
) {
    Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        if (options.rotationResetButtonEnabled) {
            RoundButton(R.drawable.ucrop_ic_reset, stringResource(R.string.ucrop_rotate), line, actions.onResetRotation)
        }
        if (options.rotationWheelEnabled) {
            WheelWithValue(ControlTab.Rotate, state, active, line, actions, Modifier.weight(1f))
        } else {
            Text(valueText(ControlTab.Rotate, state), Modifier.weight(1f), color = active, fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }
        if (options.quarterTurnButtonEnabled) {
            RoundButton(R.drawable.ucrop_ic_angle, stringResource(R.string.ucrop_rotate), line, { actions.onRotateBy(90f) })
        }
    }
}

@Composable
private fun WheelWithValue(
    tab: ControlTab,
    state: UCropUiState,
    active: Color,
    line: Color,
    actions: UCropActions,
    modifier: Modifier,
) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text(valueText(tab, state), color = active, fontSize = 13.sp, fontWeight = FontWeight.Bold)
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

@Composable
private fun RoundButton(
    iconRes: Int,
    description: String,
    tint: Color,
    onClick: () -> Unit,
) {
    Box(Modifier.size(50.dp).semantics { role = Role.Button }.clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(painterResource(iconRes), description, tint = tint)
    }
}

@Preview
@Composable
private fun ControlPanelPreview() {
    ControlPanel(UCropUiState(isLoading = false, tab = ControlTab.Rotate), UCropOptions(null, null), UCropActions())
}
