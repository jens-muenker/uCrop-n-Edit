package com.yalantis.ucrop.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yalantis.ucrop.crop.FreestyleCropper
import com.yalantis.ucrop.crop.GridLines
import com.yalantis.ucrop.geometry.FRect
import com.yalantis.ucrop.options.UCropOptions
import kotlin.math.min

/**
 * Draws dimmed area, frame, grid and (in freestyle mode) the corner handles above the image and handles
 * dragging the frame.
 *
 * The overlay covers the whole image area; the crop frame is offset inside it by [inset] because the
 * image itself is shown with this margin.
 *
 * @param cropRect frame in coordinates of the image area
 * @param options settings (colors, lines, freestyle mode)
 * @param inset distance between overlay edge and image area
 * @param actions receiver of the events
 * @param modifier modifier of the element
 */
@Composable
internal fun CropOverlay(
    cropRect: FRect,
    options: UCropOptions,
    inset: Dp,
    actions: UCropActions,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val insetPx = with(density) { inset.toPx() }
    val frameStroke = options.cropFrameStrokePx?.toFloat() ?: with(density) { 1.dp.toPx() }
    val gridStroke = options.gridStrokePx?.toFloat() ?: with(density) { 1.dp.toPx() }
    val cornerLength = with(density) { CORNER_LENGTH.toPx() }
    val grid = remember(cropRect, options.gridRows, options.gridColumns) { GridLines.compute(cropRect, options.gridRows, options.gridColumns) }
    val cropper = remember(density) { FreestyleCropper(with(density) { TOUCH_THRESHOLD.toPx() }, with(density) { MIN_SIZE.toPx() }) }
    val currentRect by rememberUpdatedState(cropRect)

    val gestureModifier =
        if (options.freestyleCrop) {
            Modifier.pointerInput(actions, cropper, insetPx) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = true, pass = PointerEventPass.Initial)
                    val bounds = FRect(0f, 0f, size.width - 2 * insetPx, size.height - 2 * insetPx)
                    var rect = currentRect
                    val handle = cropper.hitTest(rect, down.position.x - insetPx, down.position.y - insetPx)
                    if (handle == FreestyleCropper.HANDLE_NONE) return@awaitEachGesture
                    down.consume()
                    var previousX = down.position.x - insetPx
                    var previousY = down.position.y - insetPx
                    do {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val change = event.changes.firstOrNull() ?: break
                        val x = cropper.clamp(change.position.x - insetPx, 0f, bounds.width)
                        val y = cropper.clamp(change.position.y - insetPx, 0f, bounds.height)
                        rect = cropper.drag(rect, handle, x, y, previousX, previousY, bounds)
                        previousX = x
                        previousY = y
                        actions.onCropRectDragging(rect)
                        event.changes.forEach { it.consume() }
                    } while (event.changes.any { it.pressed })
                    actions.onCropRectCommitted(rect)
                }
            }
        } else {
            Modifier
        }

    Canvas(modifier.fillMaxSize().then(gestureModifier)) {
        if (cropRect.isEmpty) return@Canvas
        val rect = Rect(cropRect.left + insetPx, cropRect.top + insetPx, cropRect.right + insetPx, cropRect.bottom + insetPx)
        drawDimmedLayer(rect, options)
        if (options.showCropGrid) drawGrid(grid, insetPx, Color(options.gridColor), gridStroke)
        if (options.showCropFrame) drawRect(Color(options.cropFrameColor), rect.topLeft, rect.size, style = Stroke(frameStroke))
        if (options.freestyleCrop) drawCorners(rect, cornerLength, Color(options.gridCornerColor), frameStroke * 3)
    }
}

private fun DrawScope.drawDimmedLayer(
    rect: Rect,
    options: UCropOptions,
) {
    val dim = Color(options.dimmedColor)
    if (options.circleDimmedLayer) {
        val radius = min(rect.width, rect.height) / 2f
        val circle = Path().apply { addOval(Rect(rect.center, radius)); fillType = PathFillType.NonZero }
        clipPath(circle, ClipOp.Difference) { drawRect(dim) }
        // A one pixel stroke compensates for anti-aliasing.
        drawCircle(dim, radius, rect.center, style = Stroke(1f))
    } else {
        clipRect(rect.left, rect.top, rect.right, rect.bottom, ClipOp.Difference) { drawRect(dim) }
    }
}

private fun DrawScope.drawGrid(
    points: FloatArray,
    inset: Float,
    color: Color,
    stroke: Float,
) {
    var i = 0
    while (i + 3 < points.size) {
        drawLine(color, Offset(points[i] + inset, points[i + 1] + inset), Offset(points[i + 2] + inset, points[i + 3] + inset), stroke)
        i += 4
    }
}

private fun DrawScope.drawCorners(
    rect: Rect,
    length: Float,
    color: Color,
    stroke: Float,
) {
    clipRect(rect.left + length, rect.top - length, rect.right - length, rect.bottom + length, ClipOp.Difference) {
        clipRect(rect.left - length, rect.top + length, rect.right + length, rect.bottom - length, ClipOp.Difference) {
            drawRect(color, rect.topLeft, Size(rect.width, rect.height), style = Stroke(stroke))
        }
    }
}

private val TOUCH_THRESHOLD = 30.dp
private val MIN_SIZE = 100.dp
private val CORNER_LENGTH = 10.dp
