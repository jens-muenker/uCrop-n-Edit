package com.yalantis.ucrop.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/**
 * Horizontal wheel: swiping moves the tick scale and reports the movement.
 *
 * Swiping left reports a positive value (like the former `HorizontalProgressWheelView`). For TalkBack
 * there are two actions that move the wheel by a fixed step.
 *
 * @param description description for screen readers
 * @param middleLineColor color of the center line
 * @param lineColor color of the ticks
 * @param onScrollStart swiping starts
 * @param onScroll swiping with the movement in pixels
 * @param onScrollEnd swiping ends
 * @param modifier modifier of the element
 */
@Composable
internal fun ProgressWheel(
    description: String,
    middleLineColor: Color,
    lineColor: Color,
    onScrollStart: () -> Unit,
    onScroll: (Float) -> Unit,
    onScrollEnd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var total by remember { mutableFloatStateOf(0f) }
    val step = ACCESSIBILITY_STEP
    Canvas(
        modifier
            .fillMaxWidth()
            .height(WHEEL_HEIGHT)
            .semantics {
                contentDescription = description
                customActions =
                    listOf(
                        CustomAccessibilityAction("+") {
                            onScrollStart()
                            total += step
                            onScroll(step)
                            onScrollEnd()
                            true
                        },
                        CustomAccessibilityAction("-") {
                            onScrollStart()
                            total -= step
                            onScroll(-step)
                            onScrollEnd()
                            true
                        },
                    )
            }.pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { onScrollStart() },
                    onDragEnd = { onScrollEnd() },
                    onDragCancel = { onScrollEnd() },
                ) { change, dragAmount ->
                    change.consume()
                    total -= dragAmount
                    onScroll(-dragAmount)
                }
            },
    ) {
        val lineWidth = LINE_WIDTH.toPx()
        val lineHeight = LINE_HEIGHT.toPx()
        val spacing = lineWidth + LINE_MARGIN.toPx()
        val lines = (size.width / spacing).toInt()
        val shift = total % spacing
        val centerY = size.height / 2f
        for (i in 0 until lines) {
            val alpha =
                when {
                    i < lines / 4 -> i / (lines / 4).toFloat()
                    i > lines * 3 / 4 -> (lines - i) / (lines / 4).toFloat()
                    else -> 1f
                }
            val x = -shift + i * spacing
            drawLine(lineColor.copy(alpha = alpha), Offset(x, centerY - lineHeight / 4f), Offset(x, centerY + lineHeight / 4f), lineWidth)
        }
        drawLine(middleLineColor, Offset(size.width / 2f, centerY - lineHeight / 2f), Offset(size.width / 2f, centerY + lineHeight / 2f), MIDDLE_WIDTH.toPx(), StrokeCap.Round)
    }
}

private val WHEEL_HEIGHT = 40.dp
private val LINE_WIDTH = 2.dp
private val LINE_HEIGHT = 20.dp
private val LINE_MARGIN = 10.dp
private val MIDDLE_WIDTH = 4.dp
private const val ACCESSIBILITY_STEP = 60f

@Preview
@Composable
private fun ProgressWheelPreview() {
    ProgressWheel("Rotate", Color(0xFFFF6300), Color(0xFF20242F), {}, {}, {})
}
