package com.yalantis.ucrop.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.yalantis.ucrop.options.UCropOptions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/** Tests for [UCropPalette]: theme defaults, explicit overrides and derived content colors. */
class UCropPaletteTest {
    private val options = UCropOptions(null, null)

    @Test
    fun `light and dark themes have different defaults`() {
        val light = UCropPalette.resolve(options, dark = false)
        val dark = UCropPalette.resolve(options, dark = true)
        assertNotEquals(light.toolbar, dark.toolbar)
        assertNotEquals(light.panel, dark.panel)
        assertNotEquals(light.onPanel, dark.onPanel)
    }

    @Test
    fun `explicit colors win in both themes`() {
        val custom = options.copy(toolbarColor = Color.Red.toArgb(), activeControlsColor = Color.Green.toArgb())
        assertEquals(Color.Red, UCropPalette.resolve(custom, dark = false).toolbar)
        assertEquals(Color.Red, UCropPalette.resolve(custom, dark = true).toolbar)
        assertEquals(Color.Green, UCropPalette.resolve(custom, dark = true).active)
    }

    @Test
    fun `content on a custom light surface stays dark even in the dark theme`() {
        val custom = options.copy(wrapperControlsColor = Color.White.toArgb(), toolbarColor = Color.White.toArgb())
        val palette = UCropPalette.resolve(custom, dark = true)
        assertEquals(Color(0xFF20242F), palette.onPanel)
        assertEquals(Color(0xFF20242F), palette.onToolbar)
    }

    @Test
    fun `content on a custom dark surface is light even in the light theme`() {
        val custom = options.copy(wrapperControlsColor = Color.Black.toArgb())
        assertEquals(Color(0xFFE6E8EE), UCropPalette.resolve(custom, dark = false).onPanel)
    }

    @Test
    fun `explicit toolbar widget color is kept`() {
        val custom = options.copy(toolbarWidgetColor = Color.Magenta.toArgb())
        assertEquals(Color.Magenta, UCropPalette.resolve(custom, dark = true).onToolbar)
    }

    @Test
    fun `tab bar color and icon color can be set`() {
        val custom = options.copy(tabBarColor = Color.Blue.toArgb(), tabIconColor = Color.Yellow.toArgb())
        val palette = UCropPalette.resolve(custom, dark = false)
        assertEquals(Color.Blue, palette.tabBar)
        assertEquals(Color.Yellow, palette.tabInactive)
    }

    @Test
    fun `unselected icons follow a custom light tab bar`() {
        val custom = options.copy(tabBarColor = Color.White.toArgb())
        assertEquals(Color(0xFF5B6475), UCropPalette.resolve(custom, dark = true).tabInactive)
    }

    @Test
    fun `unselected icons keep the theme default without a custom tab bar`() {
        assertEquals(Color(0xFF9AA3B5), UCropPalette.resolve(options, dark = true).tabInactive)
    }
}
