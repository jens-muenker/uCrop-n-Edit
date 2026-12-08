package com.yalantis.ucrop.model

import android.os.Parcel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Tests for the data classes [AspectRatio] and [ExifInfo]. */
@RunWith(RobolectricTestRunner::class)
class ModelTest {
    @Test
    fun `AspectRatio survives a Parcel`() {
        val original = AspectRatio("Title", 16f, 9f)
        val parcel = Parcel.obtain()
        original.writeToParcel(parcel, 0)
        parcel.setDataPosition(0)
        val copy = AspectRatio.createFromParcel(parcel)
        parcel.recycle()
        assertEquals("Title", copy.aspectRatioTitle)
        assertEquals(16f, copy.aspectRatioX, 0f)
        assertEquals(9f, copy.aspectRatioY, 0f)
        assertEquals(0, original.describeContents())
    }

    @Test
    fun `AspectRatio without title and array`() {
        val parcel = Parcel.obtain()
        AspectRatio(null, 1f, 1f).writeToParcel(parcel, 0)
        parcel.setDataPosition(0)
        assertNull(AspectRatio.createFromParcel(parcel).aspectRatioTitle)
        parcel.recycle()
        assertEquals(3, AspectRatio.newArray(3).size)
    }

    @Test
    fun `ExifInfo compares all fields`() {
        val a = ExifInfo(6, 90, 1)
        assertEquals(a, ExifInfo(6, 90, 1))
        assertEquals(a.hashCode(), ExifInfo(6, 90, 1).hashCode())
        assertNotEquals(a, ExifInfo(1, 90, 1))
        assertNotEquals(a, ExifInfo(6, 0, 1))
        assertNotEquals(a, ExifInfo(6, 90, -1))
        assertNotEquals(a, "x")
        assertTrue(a == a)
    }
}
