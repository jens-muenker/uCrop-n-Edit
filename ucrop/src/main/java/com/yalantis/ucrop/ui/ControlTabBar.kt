package com.yalantis.ucrop.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.runtime.getValue
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yalantis.ucrop.R
import com.yalantis.ucrop.state.ControlTab

/**
 * Icon of a tab.
 */
internal fun ControlTab.iconRes(): Int =
    when (this) {
        ControlTab.AspectRatio -> R.drawable.ucrop_ic_crop
        ControlTab.Rotate -> R.drawable.ucrop_ic_rotate
        ControlTab.Scale -> R.drawable.ucrop_ic_scale
        ControlTab.Brightness -> R.drawable.ucrop_ic_brightness
        ControlTab.Contrast -> R.drawable.ucrop_ic_contrast
        ControlTab.Saturation -> R.drawable.ucrop_ic_saturation
        ControlTab.Sharpness -> R.drawable.ucrop_ic_sharpness
    }

/**
 * Text resource of a tab label.
 */
internal fun ControlTab.labelRes(): Int =
    when (this) {
        ControlTab.AspectRatio -> R.string.ucrop_crop
        ControlTab.Rotate -> R.string.ucrop_rotate
        ControlTab.Scale -> R.string.ucrop_scale
        ControlTab.Brightness -> R.string.ucrop_brightness
        ControlTab.Contrast -> R.string.ucrop_contrast
        ControlTab.Saturation -> R.string.ucrop_saturation
        ControlTab.Sharpness -> R.string.ucrop_sharpness
    }

/**
 * Bar with the editing tabs in the Material 3 Expressive navigation style: the selected tab gets a
 * pill-shaped indicator and its label, animated with springs.
 *
 * @param tabs visible tabs
 * @param selected selected tab
 * @param activeColor color of the selected tab
 * @param inactiveColor color of the other tabs
 * @param background background color of the bar
 * @param onSelect selection of a tab
 * @param modifier modifier of the element
 */
@Composable
internal fun ControlTabBar(
    tabs: List<ControlTab>,
    selected: ControlTab,
    activeColor: Color,
    inactiveColor: Color,
    background: Color,
    onSelect: (ControlTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .fillMaxWidth()
            .background(background)
            .navigationBarsPadding()
            .height(TAB_BAR_HEIGHT)
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        tabs.forEach { tab ->
            val isSelected = tab == selected
            val label = stringResource(tab.labelRes())
            val indicator by animateColorAsState(
                if (isSelected) activeColor.copy(alpha = INDICATOR_ALPHA) else Color.Transparent,
                spring(stiffness = Spring.StiffnessMediumLow),
                label = "tabIndicator",
            )
            Column(
                Modifier
                    .widthIn(min = 72.dp)
                    .padding(horizontal = TAB_HORIZONTAL_PADDING)
                    .heightIn(min = 48.dp)
                    .semantics(mergeDescendants = true) {
                        role = Role.Tab
                        this.selected = isSelected
                    }.clickable(interactionSource = null, indication = null) { onSelect(tab) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(
                    Modifier
                        .size(width = INDICATOR_WIDTH, height = INDICATOR_HEIGHT)
                        .background(indicator, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(painterResource(tab.iconRes()), contentDescription = label, tint = if (isSelected) activeColor else inactiveColor)
                }
                AnimatedVisibility(
                    visible = isSelected,
                    enter = fadeIn(spring()) + expandVertically(spring(stiffness = Spring.StiffnessMediumLow)),
                    exit = fadeOut(spring()) + shrinkVertically(spring(stiffness = Spring.StiffnessMediumLow)),
                ) {
                    Text(
                        label,
                        color = activeColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = LABEL_GAP),
                    )
                }
            }
        }
    }
}

/** Tall enough that the selected icon and its label keep a clear margin to the bar edges. */
private val TAB_BAR_HEIGHT = 96.dp
private val INDICATOR_WIDTH = 64.dp
private val INDICATOR_HEIGHT = 32.dp
private val TAB_HORIZONTAL_PADDING = 4.dp
private val LABEL_GAP = 4.dp
private const val INDICATOR_ALPHA = 0.16f

@Preview
@Composable
private fun ControlTabBarPreview() {
    ControlTabBar(ControlTab.entries, ControlTab.Rotate, Color(0xFFFF6300), Color(0xFFB3BECE), Color(0xFF20242F), {})
}
