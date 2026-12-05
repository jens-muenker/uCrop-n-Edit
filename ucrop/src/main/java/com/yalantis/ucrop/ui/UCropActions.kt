package com.yalantis.ucrop.ui

import androidx.compose.ui.geometry.Offset
import com.yalantis.ucrop.geometry.FRect
import com.yalantis.ucrop.state.AspectItem
import com.yalantis.ucrop.state.ControlTab

/**
 * All events the UI reports upwards (state down, events up).
 *
 * @property onViewportChanged size of the crop area in pixels (width, height)
 * @property onInteractionStart a gesture or control interaction starts
 * @property onTransform multi-finger gesture (centroid, pan, zoom, rotation in degrees)
 * @property onInteractionEnd a gesture ends
 * @property onDoubleTap double tap at a position
 * @property onTabSelected tab selected
 * @property onAspectSelected aspect ratio selected (index)
 * @property onWheelScroll wheel moved (tab, movement)
 * @property onWheelEnd wheel released
 * @property onRotateBy rotate by an angle in degrees
 * @property onResetRotation reset the rotation
 * @property onCropRectDragging frame is being dragged
 * @property onCropRectCommitted frame has been released
 * @property onCrop cropping confirmed
 * @property onCancel cancel selected
 */
internal class UCropActions(
    val onViewportChanged: (Int, Int) -> Unit = { _, _ -> },
    val onInteractionStart: () -> Unit = {},
    val onTransform: (Offset, Offset, Float, Float) -> Unit = { _, _, _, _ -> },
    val onInteractionEnd: () -> Unit = {},
    val onDoubleTap: (Offset) -> Unit = {},
    val onTabSelected: (ControlTab) -> Unit = {},
    val onAspectSelected: (Int) -> Unit = {},
    val onWheelScroll: (ControlTab, Float) -> Unit = { _, _ -> },
    val onWheelEnd: () -> Unit = {},
    val onRotateBy: (Float) -> Unit = {},
    val onResetRotation: () -> Unit = {},
    val onCropRectDragging: (FRect) -> Unit = {},
    val onCropRectCommitted: (FRect) -> Unit = {},
    val onCrop: () -> Unit = {},
    val onCancel: () -> Unit = {},
)

/**
 * Display value of an aspect ratio.
 *
 * @param item the aspect ratio
 */
internal fun aspectLabel(item: AspectItem): String = item.label
