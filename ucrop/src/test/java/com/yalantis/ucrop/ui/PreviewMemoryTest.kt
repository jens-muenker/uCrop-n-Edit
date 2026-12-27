package com.yalantis.ucrop.ui

import android.content.ComponentCallbacks2
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Tests for [trimMemoryCallbacks]: which reports of the system free the preview. */
@RunWith(RobolectricTestRunner::class)
class PreviewMemoryTest {
    @Test
    @Suppress("DEPRECATION")
    fun `releases once the UI is hidden`() {
        var released = 0
        val callbacks = trimMemoryCallbacks { released++ }
        callbacks.onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL)
        callbacks.onLowMemory()
        assertEquals(0, released)
        callbacks.onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN)
        callbacks.onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_BACKGROUND)
        assertEquals(2, released)
    }
}
