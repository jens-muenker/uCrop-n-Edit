package com.yalantis.ucrop.ui

import com.yalantis.ucrop.geometry.Transform2D
import com.yalantis.ucrop.state.AspectItem
import org.junit.Assert.assertEquals
import org.junit.Test

/** Tests for the conversion into Compose matrices and the display of aspect ratios. */
class MatricesTest {
    @Test
    fun `the Compose matrix has scale rotation and translation in the right places`() {
        val t = Transform2D(a = 2f, b = 3f, c = 4f, d = 5f, tx = 6f, ty = 7f)
        val values = t.toComposeMatrix().values
        assertEquals(2f, values[0], 0f)
        assertEquals(3f, values[1], 0f)
        assertEquals(4f, values[4], 0f)
        assertEquals(5f, values[5], 0f)
        assertEquals(6f, values[12], 0f)
        assertEquals(7f, values[13], 0f)
        assertEquals(1f, values[10], 0f)
        assertEquals(1f, values[15], 0f)
    }

    @Test
    fun `aspectLabel uses the label`() {
        assertEquals("1:1", aspectLabel(AspectItem(null, 1f, 1f)))
    }
}
