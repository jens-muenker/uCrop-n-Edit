package com.yalantis.ucrop.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.tappableElement
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yalantis.ucrop.state.ControlTab

/**
 * Editing tabs as a navigation rail for the side layout.
 *
 * Phones in landscape are too low for seven labeled tabs. The labels are therefore only shown if all of
 * them fit; otherwise the icons keep them as their description. If even the icons do not fit, the rail
 * scrolls and keeps the selected tab visible.
 *
 * @param tabs visible tabs
 * @param selected selected tab
 * @param activeColor color of the selected tab
 * @param inactiveColor color of the other tabs
 * @param background background color of the rail
 * @param onSelect selection of a tab
 * @param modifier modifier of the element
 */
@Composable
internal fun ControlRail(
    tabs: List<ControlTab>,
    selected: ControlTab,
    activeColor: Color,
    inactiveColor: Color,
    background: Color,
    onSelect: (ControlTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors =
        NavigationRailItemDefaults.colors(
            selectedIconColor = activeColor,
            selectedTextColor = activeColor,
            indicatorColor = activeColor.copy(alpha = INDICATOR_ALPHA),
            unselectedIconColor = inactiveColor,
            unselectedTextColor = inactiveColor,
        )
    NavigationRail(
        modifier = modifier.fillMaxHeight(),
        containerColor = background,
        // The gesture bar never covers the rail, a button bar does: only the latter reduces the height.
        windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Start).union(WindowInsets.tappableElement.only(WindowInsetsSides.Bottom)),
    ) {
        BoxWithConstraints(Modifier.fillMaxHeight()) {
            val labeledHeight = ICON_ITEM_HEIGHT + LABEL_HEIGHT * LocalDensity.current.fontScale
            val showLabels = maxHeight >= labeledHeight * tabs.size + RAIL_PADDING * 2
            val itemHeight = if (showLabels) labeledHeight else ICON_ITEM_HEIGHT
            // Includes the padding, otherwise the indicator would be cut off at the edge of the scroll area.
            val itemArea = with(LocalDensity.current) { Rect(0f, -RAIL_PADDING.toPx(), 0f, (itemHeight + RAIL_PADDING).toPx()) }
            val scrollState = rememberScrollState()
            Column(
                Modifier.fillMaxHeight().verticalScroll(scrollState).padding(vertical = RAIL_PADDING),
                verticalArrangement = Arrangement.Center,
            ) {
                tabs.forEach { tab ->
                    val isSelected = tab == selected
                    val label = stringResource(tab.labelRes())
                    val requester = remember { BringIntoViewRequester() }
                    // The scroll range is only known after the first layout; an earlier request would have no effect.
                    LaunchedEffect(isSelected, scrollState.maxValue) { if (isSelected) requester.bringIntoView(itemArea) }
                    NavigationRailItem(
                        selected = isSelected,
                        onClick = { onSelect(tab) },
                        icon = { Icon(painterResource(tab.iconRes()), contentDescription = label.takeUnless { showLabels }) },
                        modifier = Modifier.bringIntoViewRequester(requester).height(itemHeight),
                        label = if (showLabels) ({ Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) }) else null,
                        colors = colors,
                    )
                }
            }
        }
    }
}

/** Smallest touch target; seven of them fit on a phone in landscape. */
private val ICON_ITEM_HEIGHT = 48.dp

/** Additional height of an item for its label at the default font size. */
private val LABEL_HEIGHT = 16.dp

/** Keeps the indicator of the first and last tab, which is slightly taller than the item, from being cut off. */
private val RAIL_PADDING = 4.dp
private const val INDICATOR_ALPHA = 0.16f

@Preview(heightDp = 360)
@Preview(heightDp = 800)
@Composable
private fun ControlRailPreview() {
    ControlRail(ControlTab.entries, ControlTab.Rotate, Color(0xFFFF6300), Color(0xFFB3BECE), Color(0xFF20242F), {})
}
