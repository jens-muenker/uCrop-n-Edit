package com.yalantis.ucrop.state

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.test.core.app.ApplicationProvider
import com.yalantis.ucrop.MainDispatcherRule
import com.yalantis.ucrop.options.UCropOptions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Tests for [UCropViewModelFactory]: wiring and the default list of aspect ratios. */
@RunWith(RobolectricTestRunner::class)
class UCropViewModelFactoryTest {
    @get:Rule
    val mainRule = MainDispatcherRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `creates the ViewModel`() {
        val options = UCropOptions(Uri.parse("file:///in.jpg"), Uri.parse("file:///out.jpg"))
        val viewModel = ViewModelProvider(ViewModelStore(), UCropViewModelFactory(context, options))[UCropViewModel::class.java]
        assertNotNull(viewModel)
        assertEquals(5, viewModel.state.value.aspectItems.size)
        viewModelStoreClear(viewModel)
    }

    @Test
    fun `foreign ViewModel classes are rejected`() {
        val factory = UCropViewModelFactory(context, UCropOptions(null, null))
        assertThrows(IllegalArgumentException::class.java) { ViewModelProvider(ViewModelStore(), factory)[OtherViewModel::class.java] }
    }

    @Test
    fun `the default list has five ratios with a localized original`() {
        val list = UCropViewModelFactory.defaultAspectRatios(context)
        assertEquals(5, list.size)
        assertEquals("ORIGINAL", list[2].aspectRatioTitle)
        assertTrue(list[2].aspectRatioX == 0f && list[2].aspectRatioY == 0f)
    }

    private fun viewModelStoreClear(viewModel: UCropViewModel) {
        assertNotNull(viewModel.state.value)
    }

    /** Dummy class the factory must not create. */
    class OtherViewModel : ViewModel()
}
