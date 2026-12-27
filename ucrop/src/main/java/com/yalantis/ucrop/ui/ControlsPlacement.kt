package com.yalantis.ucrop.ui

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Position of the editing controls relative to the image.
 *
 * Width alone does not decide: a phone in landscape is as wide as a small tablet but so low that stacked
 * controls leave hardly any room for the image.
 */
internal enum class ControlsPlacement {
    /** Toolbar above and controls below the image: phones in portrait and small tablets. */
    Bottom,

    /** Tabs in a rail at the start, toolbar and controls in a panel at the end: landscape and large tablets. */
    Side,

    ;

    companion object {
        /** Below this height (Material 3 height class "compact") stacked controls take too much room. */
        private val COMPACT_HEIGHT = 480.dp

        /** Rail and panel need this width to leave a usable image area. */
        private val MIN_SIDE_WIDTH = 480.dp

        /** From this width (Material 3 width class "expanded") there is room for the panel at any height. */
        private val EXPANDED_WIDTH = 840.dp

        private val MEDIUM_PANEL_FROM = 720.dp
        private val LARGE_PANEL_FROM = 1000.dp

        /**
         * Chooses the placement for an area.
         *
         * @param width available width
         * @param height available height
         */
        fun of(
            width: Dp,
            height: Dp,
        ): ControlsPlacement =
            if (width >= EXPANDED_WIDTH || (width >= MIN_SIDE_WIDTH && height < COMPACT_HEIGHT)) Side else Bottom

        /**
         * Width of the side panel without insets; it grows with the available width.
         *
         * @param width available width
         */
        fun panelWidth(width: Dp): Dp =
            when {
                width < MEDIUM_PANEL_FROM -> 240.dp
                width < LARGE_PANEL_FROM -> 280.dp
                else -> 320.dp
            }
    }
}
