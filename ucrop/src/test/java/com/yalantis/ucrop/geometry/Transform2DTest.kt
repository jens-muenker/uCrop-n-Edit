package com.yalantis.ucrop.geometry

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

/** Tests for [Transform2D]: operations behave like `Matrix.post*`, scale and angle are read correctly. */
class Transform2DTest {
    private val delta = 1e-4f

    @Test
    fun `identity changes nothing`() {
        assertArrayEquals(floatArrayOf(3f, 4f), Transform2D.IDENTITY.map(3f, 4f), 0f)
        assertEquals(1f, Transform2D.IDENTITY.scale, 0f)
        assertEquals(0f, Transform2D.IDENTITY.angle, 0f)
    }

    @Test
    fun `postTranslate moves after the previous mapping`() {
        val t = Transform2D.IDENTITY.postScale(2f, 0f, 0f).postTranslate(10f, 5f)
        assertArrayEquals(floatArrayOf(12f, 7f), t.map(1f, 1f), delta)
    }

    @Test
    fun `postScale keeps the fixed point`() {
        val t = Transform2D.IDENTITY.postScale(3f, 10f, 20f)
        assertArrayEquals(floatArrayOf(10f, 20f), t.map(10f, 20f), delta)
        assertArrayEquals(floatArrayOf(13f, 20f), t.map(11f, 20f), delta)
        assertEquals(3f, t.scale, delta)
    }

    @Test
    fun `postRotate rotates around the fixed point and returns the angle`() {
        val t = Transform2D.IDENTITY.postRotate(90f, 10f, 10f)
        assertArrayEquals(floatArrayOf(10f, 10f), t.map(10f, 10f), delta)
        assertArrayEquals(floatArrayOf(10f, 20f), t.map(20f, 10f), delta)
        assertEquals(90f, t.angle, delta)
        assertEquals(1f, t.scale, delta)
    }

    @Test
    fun `angle and scale stay readable after combined operations`() {
        val t = Transform2D.IDENTITY.postScale(2f, 0f, 0f).postRotate(30f, 5f, 5f).postTranslate(7f, 9f)
        assertEquals(2f, t.scale, delta)
        assertEquals(30f, t.angle, delta)
    }

    @Test
    fun `mapPoints maps several points`() {
        val t = Transform2D.IDENTITY.postTranslate(1f, 2f)
        assertArrayEquals(floatArrayOf(1f, 2f, 2f, 3f), t.mapPoints(floatArrayOf(0f, 0f, 1f, 1f)), delta)
    }

    @Test
    fun `mapRect returns the bounding rectangle`() {
        val mapped = Transform2D.rotation(90f).mapRect(FRect(0f, 0f, 4f, 2f))
        assertEquals(-2f, mapped.left, delta)
        assertEquals(0f, mapped.top, delta)
        assertEquals(0f, mapped.right, delta)
        assertEquals(4f, mapped.bottom, delta)
    }

    @Test
    fun `lerp interpolates linearly`() {
        val start = Transform2D.IDENTITY
        val target = Transform2D.IDENTITY.postScale(3f, 0f, 0f).postTranslate(10f, 0f)
        val half = start.lerp(target, 0.5f)
        assertEquals(2f, half.scale, delta)
        assertEquals(5f, half.tx, delta)
        assertEquals(target, start.lerp(target, 1f))
        assertEquals(start, start.lerp(target, 0f))
    }
}
