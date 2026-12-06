package com.yalantis.ucrop.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.yalantis.ucrop.options.UCropOptions

/**
 * Colors of the editing UI, resolved from the options and the current light or dark theme.
 *
 * Colors set explicitly through [UCropOptions] win in both themes. Text and icon colors that were not
 * set are derived from the luminance of the surface they sit on, so a custom surface color never ends
 * up with unreadable content.
 *
 * @property toolbar background of the toolbar
 * @property onToolbar title and icons of the toolbar
 * @property root background of the image area
 * @property logo placeholder logo while loading
 * @property panel background of the area above the tab bar
 * @property onPanel wheel lines and inactive aspect ratios on the panel
 * @property tabBar background of the tab bar
 * @property tabInactive icons of the unselected tabs; derived from the tab bar color unless set
 * @property active selected elements, wheel middle line and progress indicator
 */
internal data class UCropPalette(
    val toolbar: Color,
    val onToolbar: Color,
    val root: Color,
    val logo: Color,
    val panel: Color,
    val onPanel: Color,
    val tabBar: Color,
    val tabInactive: Color,
    val active: Color,
) {
    companion object {
        private val LightText = Color(0xFF20242F)
        private val DarkText = Color(0xFFE6E8EE)
        private val LightActive = Color(0xFFFF6300)
        private val DarkActive = Color(0xFFFF8A3D)
        private val MutedOnLight = Color(0xFF5B6475)
        private val MutedOnDark = Color(0xFFB3BECE)
        private const val LIGHT_SURFACE_LUMINANCE = 0.5f

        private val light =
            UCropPalette(
                toolbar = Color.White,
                onToolbar = Color.Black,
                root = Color.Black,
                logo = Color(0x4F212121),
                panel = Color.White,
                onPanel = LightText,
                tabBar = LightText,
                tabInactive = MutedOnDark,
                active = LightActive,
            )

        private val dark =
            UCropPalette(
                toolbar = Color(0xFF1B1D24),
                onToolbar = DarkText,
                root = Color.Black,
                logo = Color(0x4FFFFFFF),
                panel = Color(0xFF2A2E3A),
                onPanel = DarkText,
                tabBar = Color(0xFF14161C),
                tabInactive = Color(0xFF9AA3B5),
                active = DarkActive,
            )

        /**
         * Resolves the palette.
         *
         * @param options settings; explicitly set colors replace the theme defaults
         * @param dark `true` for the dark theme
         */
        fun resolve(
            options: UCropOptions,
            dark: Boolean,
        ): UCropPalette {
            val base = if (dark) this.dark else light
            val toolbar = options.toolbarColor?.let(::Color) ?: base.toolbar
            val panel = options.wrapperControlsColor?.let(::Color) ?: base.panel
            val tabBar = options.tabBarColor?.let(::Color) ?: base.tabBar
            return base.copy(
                toolbar = toolbar,
                onToolbar = options.toolbarWidgetColor?.let(::Color) ?: contentOn(toolbar, base.onToolbar),
                root = options.rootBackgroundColor?.let(::Color) ?: base.root,
                logo = options.logoColor?.let(::Color) ?: base.logo,
                panel = panel,
                onPanel = contentOn(panel, base.onPanel),
                tabBar = tabBar,
                tabInactive = options.tabIconColor?.let(::Color) ?: inactiveOn(options, tabBar, base),
                active = options.activeControlsColor?.let(::Color) ?: base.active,
            )
        }

        /** Muted icon color for a custom tab bar color; the theme default is kept when the bar is not customized. */
        private fun inactiveOn(
            options: UCropOptions,
            tabBar: Color,
            base: UCropPalette,
        ): Color =
            when {
                options.tabBarColor == null -> base.tabInactive
                tabBar.luminance() >= LIGHT_SURFACE_LUMINANCE -> MutedOnLight
                else -> MutedOnDark
            }

        /** Keeps [default] while it contrasts with [surface]; otherwise picks black or light text. */
        private fun contentOn(
            surface: Color,
            default: Color,
        ): Color {
            val surfaceIsLight = surface.luminance() >= LIGHT_SURFACE_LUMINANCE
            val defaultIsLight = default.luminance() >= LIGHT_SURFACE_LUMINANCE
            return if (surfaceIsLight != defaultIsLight) default else if (surfaceIsLight) LightText else DarkText
        }
    }
}

/**
 * Palette for the current system theme.
 *
 * @param options settings; explicitly set colors replace the theme defaults
 */
@Composable
internal fun rememberPalette(options: UCropOptions): UCropPalette {
    val dark = isSystemInDarkTheme()
    return remember(options, dark) { UCropPalette.resolve(options, dark) }
}
