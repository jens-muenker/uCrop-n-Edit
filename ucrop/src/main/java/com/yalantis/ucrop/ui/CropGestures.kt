package com.yalantis.ucrop.ui

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateRotation
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged

/**
 * Adds the gestures for moving, zooming and rotating, and the double tap.
 *
 * A gesture ends when all fingers are lifted; [UCropActions.onInteractionEnd] is then reported so that the
 * image is fitted to the frame. Events already consumed by another element (the freely draggable frame)
 * are ignored.
 *
 * @param actions receiver of the events
 */
internal fun Modifier.cropGestures(actions: UCropActions): Modifier =
    this
        .pointerInput(actions) {
            detectTapGestures(onDoubleTap = { actions.onDoubleTap(it) })
        }.pointerInput(actions) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = true, pass = PointerEventPass.Main)
                actions.onInteractionStart()
                do {
                    val event = awaitPointerEvent()
                    val cancelled = event.changes.any { it.isConsumed }
                    if (!cancelled) {
                        val zoom = event.calculateZoom()
                        val rotation = event.calculateRotation()
                        val pan = event.calculatePan()
                        if (zoom != 1f || rotation != 0f || pan != Offset.Zero) {
                            actions.onTransform(event.calculateCentroid(useCurrent = true), pan, zoom, rotation)
                            event.changes.forEach { if (it.positionChanged()) it.consume() }
                        }
                    }
                } while (!cancelled && event.changes.any { it.pressed })
                actions.onInteractionEnd()
            }
        }
