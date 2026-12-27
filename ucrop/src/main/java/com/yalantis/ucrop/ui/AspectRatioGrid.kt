package com.yalantis.ucrop.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yalantis.ucrop.state.AspectItem

/**
 * Selectable aspect ratios in two columns for the narrow side panel; the selected one turns into a pill.
 *
 * @param items selectable aspect ratios
 * @param selected index of the selected entry
 * @param activeColor color of the selected entry
 * @param inactiveColor color of the other entries
 * @param onSelect selection of an entry (index)
 * @param modifier modifier of the element
 */
@Composable
internal fun AspectRatioGrid(
    items: List<AspectItem>,
    selected: Int,
    activeColor: Color,
    inactiveColor: Color,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(GAP)) {
        items.withIndex().chunked(COLUMNS).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(GAP)) {
                row.forEach { (index, item) ->
                    AspectRatioButton(item.label, index == selected, activeColor, inactiveColor, { onSelect(index) }, Modifier.weight(1f))
                }
                repeat(COLUMNS - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** Single entry; the corner radius changes with a spring when the selection changes. */
@Composable
private fun AspectRatioButton(
    label: String,
    isSelected: Boolean,
    activeColor: Color,
    inactiveColor: Color,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    val corner by animateDpAsState(
        if (isSelected) SELECTED_CORNER else CORNER,
        spring(stiffness = Spring.StiffnessMediumLow),
        label = "aspectRatioCorner",
    )
    Surface(
        selected = isSelected,
        onClick = onClick,
        modifier = modifier.semantics { role = Role.Button },
        // The spring overshoots, a negative radius would be invalid.
        shape = RoundedCornerShape(corner.coerceAtLeast(0.dp)),
        color = if (isSelected) activeColor.copy(alpha = SELECTED_ALPHA) else inactiveColor.copy(alpha = CONTAINER_ALPHA),
        contentColor = if (isSelected) activeColor else inactiveColor,
    ) {
        Box(Modifier.heightIn(min = BUTTON_HEIGHT).padding(horizontal = 4.dp), contentAlignment = Alignment.Center) {
            Text(label, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium, textAlign = TextAlign.Center)
        }
    }
}

private const val COLUMNS = 2
private const val SELECTED_ALPHA = 0.16f
private const val CONTAINER_ALPHA = 0.08f
private val GAP = 8.dp
private val BUTTON_HEIGHT = 48.dp
private val CORNER = 12.dp
private val SELECTED_CORNER = 24.dp

@Preview(widthDp = 240)
@Composable
private fun AspectRatioGridPreview() {
    AspectRatioGrid(listOf(AspectItem(null, 1f, 1f), AspectItem(null, 3f, 4f), AspectItem("ORIGINAL", 0f, 0f)), 2, Color(0xFFFF6300), Color.Black, {})
}
