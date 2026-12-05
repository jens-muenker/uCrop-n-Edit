package com.yalantis.ucrop.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
 * Bar with the editing tabs. Only the selected tab shows its label.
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
            .height(72.dp)
            .background(background)
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        tabs.forEach { tab ->
            val isSelected = tab == selected
            val label = stringResource(tab.labelRes())
            Column(
                Modifier
                    .widthIn(min = 72.dp)
                    .heightIn(min = 48.dp)
                    .semantics(mergeDescendants = true) {
                        role = Role.Tab
                        this.selected = isSelected
                    }.clickable { onSelect(tab) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(painterResource(tab.iconRes()), contentDescription = label, tint = if (isSelected) activeColor else inactiveColor)
                if (isSelected) Text(label, color = activeColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Preview
@Composable
private fun ControlTabBarPreview() {
    ControlTabBar(ControlTab.entries, ControlTab.Rotate, Color(0xFFFF6300), Color(0xFFB3BECE), Color(0xFF20242F), {})
}
