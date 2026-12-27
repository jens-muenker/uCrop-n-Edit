package com.yalantis.ucrop.ui

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

/** Tests for [ControlsPlacement]: limits for the side layout and the panel width. */
class ControlsPlacementTest {
    @Test
    fun `phones in portrait and small tablets keep the controls at the bottom`() {
        assertEquals(ControlsPlacement.Bottom, ControlsPlacement.of(411.dp, 923.dp))
        assertEquals(ControlsPlacement.Bottom, ControlsPlacement.of(360.dp, 640.dp))
        assertEquals(ControlsPlacement.Bottom, ControlsPlacement.of(600.dp, 960.dp))
        assertEquals(ControlsPlacement.Bottom, ControlsPlacement.of(800.dp, 1280.dp))
    }

    @Test
    fun `phones in landscape and large tablets move the controls to the side`() {
        assertEquals(ControlsPlacement.Side, ControlsPlacement.of(923.dp, 411.dp))
        assertEquals(ControlsPlacement.Side, ControlsPlacement.of(640.dp, 360.dp))
        assertEquals(ControlsPlacement.Side, ControlsPlacement.of(960.dp, 600.dp))
        assertEquals(ControlsPlacement.Side, ControlsPlacement.of(1280.dp, 800.dp))
    }

    @Test
    fun `low areas without enough width keep the controls at the bottom`() {
        assertEquals(ControlsPlacement.Bottom, ControlsPlacement.of(479.dp, 300.dp))
        assertEquals(ControlsPlacement.Side, ControlsPlacement.of(480.dp, 479.dp))
        assertEquals(ControlsPlacement.Bottom, ControlsPlacement.of(480.dp, 480.dp))
    }

    @Test
    fun `the panel grows with the width`() {
        assertEquals(240.dp, ControlsPlacement.panelWidth(640.dp))
        assertEquals(280.dp, ControlsPlacement.panelWidth(923.dp))
        assertEquals(320.dp, ControlsPlacement.panelWidth(1280.dp))
    }
}
