package com.yalantis.ucrop.ui

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Tests for [rememberColorScheme]. */
@RunWith(RobolectricTestRunner::class)
class ColorSchemeTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun `the color scheme stays the same instance across recompositions`() {
        var step by mutableIntStateOf(0)
        val schemes = mutableListOf<ColorScheme>()
        compose.setContent {
            val scheme = rememberColorScheme()
            schemes += scheme
            Text("$step")
        }
        compose.runOnIdle { step++ }
        compose.runOnIdle {
            assertEquals(2, schemes.size)
            assertSame(schemes[0], schemes[1])
        }
    }
}
