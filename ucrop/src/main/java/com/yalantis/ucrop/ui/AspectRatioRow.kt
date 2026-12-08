package com.yalantis.ucrop.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yalantis.ucrop.state.AspectItem

/**
 * Row of the selectable aspect ratios; the selected one is colored and has a dot below it.
 *
 * @param items selectable aspect ratios
 * @param selected index of the selected entry
 * @param activeColor color of the selected entry
 * @param inactiveColor color of the other entries
 * @param onSelect selection of an entry (index)
 * @param modifier modifier of the element
 */
@Composable
internal fun AspectRatioRow(
    items: List<AspectItem>,
    selected: Int,
    activeColor: Color,
    inactiveColor: Color,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
        items.forEachIndexed { index, item ->
            val isSelected = index == selected
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .semantics(mergeDescendants = true) {
                        role = Role.Button
                        this.selected = isSelected
                    }.clickable { onSelect(index) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(item.label, color = if (isSelected) activeColor else inactiveColor)
                Box(Modifier.size(8.dp).background(if (isSelected) activeColor else Color.Transparent, CircleShape))
            }
        }
    }
}

@Preview
@Composable
private fun AspectRatioRowPreview() {
    Box(Modifier.fillMaxWidth().height(64.dp)) {
        AspectRatioRow(listOf(AspectItem(null, 1f, 1f), AspectItem(null, 3f, 4f), AspectItem("ORIGINAL", 0f, 0f)), 2, Color(0xFFFF6300), Color.Black, {})
    }
}
