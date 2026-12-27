package com.yalantis.ucrop.state

import android.graphics.Bitmap
import android.net.Uri
import kotlinx.coroutines.test.advanceTimeBy
import androidx.compose.ui.graphics.asAndroidBitmap
import com.yalantis.ucrop.options.GifSettings
import com.yalantis.ucrop.task.PreviewFrame
import com.yalantis.ucrop.testBitmap
import kotlinx.coroutines.launch
import androidx.compose.ui.geometry.Offset
import com.yalantis.ucrop.FakeImageCropper
import com.yalantis.ucrop.FakeImageSource
import com.yalantis.ucrop.MainDispatcherRule
import com.yalantis.ucrop.UCropActivity
import com.yalantis.ucrop.filter.Sharpener
import com.yalantis.ucrop.geometry.FRect
import com.yalantis.ucrop.model.AspectRatio
import com.yalantis.ucrop.options.UCropOptions
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Tests for [UCropViewModel]: loading, gestures, wheels, aspect ratios, frame dragging and cropping. */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class UCropViewModelTest {
    @get:Rule
    val mainRule = MainDispatcherRule()

    private val input = Uri.parse("file:///in.jpg")
    private val output = Uri.parse("file:///out.jpg")
    private val defaults =
        listOf(AspectRatio(null, 1f, 1f), AspectRatio(null, 3f, 4f), AspectRatio("ORIGINAL", 0f, 0f), AspectRatio(null, 3f, 2f))

    private fun options(
        gestures: List<Int> = listOf(UCropActivity.ALL, UCropActivity.ALL, UCropActivity.ALL),
        block: (UCropOptions) -> UCropOptions = { it },
    ) = block(UCropOptions(input, output, allowedGestures = gestures, wrapAnimationMillis = 160))

    private fun viewModel(
        options: UCropOptions = options(),
        source: FakeImageSource = FakeImageSource(),
        cropper: FakeImageCropper = FakeImageCropper(),
    ) = UCropViewModel(options, source, cropper, { 1024 }, defaults, mainRule.dispatcher)

    /** Creates a ViewModel, loads the image and sets up a 400x400 area. */
    private fun loaded(
        options: UCropOptions = options(),
        cropper: FakeImageCropper = FakeImageCropper(),
    ): UCropViewModel {
        val vm = viewModel(options, cropper = cropper)
        mainRule.dispatcher.scheduler.advanceUntilIdle()
        vm.onViewportChanged(400, 400)
        return vm
    }

    private val UCropViewModel.current get() = state.value

    @Test
    fun `loads the image and sets up frame and position`() =
        runTest(mainRule.dispatcher) {
            val vm = viewModel()
            assertTrue(vm.current.isLoading)
            advanceUntilIdle()
            vm.onViewportChanged(400, 400)
            assertFalse(vm.current.isLoading)
            assertNotNull(vm.current.image)
            assertEquals(400, vm.current.imageWidth)
            assertEquals(FRect(0f, 100f, 400f, 300f), vm.current.cropRect)
            assertEquals(1f, vm.current.scale, 1f)
        }

    @Test
    fun `a viewport reported before loading is applied afterwards`() =
        runTest(mainRule.dispatcher) {
            val vm = viewModel()
            vm.onViewportChanged(400, 400)
            advanceUntilIdle()
            assertEquals(FRect(0f, 100f, 400f, 300f), vm.current.cropRect)
        }

    @Test
    fun `a missing Uri reports an error`() =
        runTest(mainRule.dispatcher) {
            val vm = viewModel(options = UCropOptions(null, null))
            assertFalse(vm.current.isLoading)
            val outcome = vm.current.outcome as UCropOutcome.Failure
            assertEquals(UCropViewModel.MISSING_URI_MESSAGE, outcome.error.message)
        }

    @Test
    fun `a load error is reported as result`() =
        runTest(mainRule.dispatcher) {
            val error = IllegalStateException("broken")
            val vm = viewModel(source = FakeImageSource(failure = error))
            advanceUntilIdle()
            assertSame(error, (vm.current.outcome as UCropOutcome.Failure).error)
            assertFalse(vm.current.isLoading)
        }

    @Test
    fun `default list and preselection`() {
        val vm = viewModel()
        assertEquals(4, vm.current.aspectItems.size)
        assertEquals(UCropViewModel.DEFAULT_ASPECT_INDEX, vm.current.selectedAspect)
        assertEquals(ControlTab.AspectRatio, vm.current.tab)
    }

    @Test
    fun `a custom list with preselection determines the aspect ratio`() =
        runTest(mainRule.dispatcher) {
            val custom = options { it.copy(aspectRatios = listOf(AspectRatio("A", 1f, 1f), AspectRatio("B", 2f, 1f)), selectedAspectRatioIndex = 1) }
            val vm = viewModel(custom)
            advanceUntilIdle()
            vm.onViewportChanged(400, 400)
            assertEquals(1, vm.current.selectedAspect)
            assertEquals(FRect(0f, 100f, 400f, 300f), vm.current.cropRect)
        }

    @Test
    fun `a fixed aspect ratio starts in the scale tab`() {
        val vm = viewModel(options { it.copy(fixedAspectRatio = 1f) })
        assertEquals(ControlTab.Scale, vm.current.tab)
    }

    @Test
    fun `without bottom bar the scale tab is selected`() {
        val vm = viewModel(options { it.copy(showBottomControls = false) })
        assertEquals(ControlTab.Scale, vm.current.tab)
    }

    @Test
    fun `changing the tab adjusts the allowed gestures`() {
        val vm = viewModel(options(gestures = listOf(UCropActivity.SCALE, UCropActivity.ROTATE, UCropActivity.NONE)))
        assertFalse(vm.current.scaleGestureEnabled)
        assertFalse(vm.current.rotateGestureEnabled)
        vm.selectTab(ControlTab.Scale)
        assertTrue(vm.current.scaleGestureEnabled)
        assertFalse(vm.current.rotateGestureEnabled)
        vm.selectTab(ControlTab.Rotate)
        assertFalse(vm.current.scaleGestureEnabled)
        assertTrue(vm.current.rotateGestureEnabled)
        vm.selectTab(ControlTab.Brightness)
        assertTrue(vm.current.scaleGestureEnabled)
    }

    @Test
    fun `a multi finger gesture moves zooms and rotates`() {
        val vm = loaded()
        val before = vm.current
        vm.onInteractionStart()
        vm.onTransform(Offset(200f, 200f), Offset(10f, 0f), 1.5f, 5f)
        assertTrue(vm.current.scale > before.scale)
        assertEquals(5f, vm.current.angle, 0.1f)
        assertTrue(vm.current.transform != before.transform)
    }

    /** Two frames shown for 100 ms each. */
    private val previewFrames = listOf(PreviewFrame(testBitmap(4, 4), 100), PreviewFrame(testBitmap(4, 4), 100))

    private fun animatedViewModel(gif: GifSettings) =
        UCropViewModel(options { it.copy(gif = gif) }, FakeImageSource(), FakeImageCropper(), { 1024 }, defaults, mainRule.dispatcher) { _, _ -> previewFrames }

    @Test
    fun `the animated preview plays while observed and stops for cropping`() =
        runTest(mainRule.dispatcher) {
            val vm = animatedViewModel(GifSettings(keepAnimation = true, previewAnimated = true))
            val shown = { vm.state.value.image?.asAndroidBitmap() }
            val observer = launch { vm.state.collect {} }
            advanceTimeBy(50)
            assertSame(previewFrames[0].bitmap, shown())
            advanceTimeBy(100)
            assertSame(previewFrames[1].bitmap, shown())
            advanceTimeBy(100)
            assertSame(previewFrames[0].bitmap, shown())
            observer.cancel()
            advanceUntilIdle()
            val paused = shown()
            advanceTimeBy(500)
            assertSame(paused, shown())
            val again = launch { vm.state.collect {} }
            vm.onViewportChanged(400, 400)
            vm.onWheelScroll(ControlTab.Sharpness, 400f)
            advanceTimeBy(250)
            assertTrue(previewFrames.none { it.bitmap === shown() })
            vm.crop()
            advanceUntilIdle()
            again.cancel()
        }

    @Test
    fun `without the option the preview stays still`() =
        runTest(mainRule.dispatcher) {
            val vm = animatedViewModel(GifSettings(keepAnimation = true))
            val observer = launch { vm.state.collect {} }
            advanceUntilIdle()
            assertTrue(previewFrames.none { it.bitmap === vm.state.value.image?.asAndroidBitmap() })
            observer.cancel()
        }

    @Test
    fun `disabled rotation ignores the rotation gesture but keeps zooming`() {
        val vm = loaded(options { it.copy(rotationEnabled = false) })
        val scale = vm.current.scale
        vm.onTransform(Offset(200f, 200f), Offset.Zero, 1.5f, 5f)
        assertEquals(0f, vm.current.angle, 1e-4f)
        assertTrue(vm.current.scale > scale)
    }

    @Test
    fun `gestures can be switched off individually`() {
        val vm = loaded(options { it.copy(scaleGestureAllowed = false, rotationGestureAllowed = false, doubleTapZoomEnabled = false) })
        val before = vm.current
        vm.onTransform(Offset(200f, 200f), Offset.Zero, 1.5f, 5f)
        vm.onDoubleTap(Offset(200f, 200f))
        mainRule.dispatcher.scheduler.advanceUntilIdle()
        assertEquals(before.scale, vm.current.scale, 1e-4f)
        assertEquals(0f, vm.current.angle, 1e-4f)
    }

    @Test
    fun `without zoom the screen starts in another tab and ignores zooming`() {
        val vm = loaded(options { it.copy(fixedAspectRatio = 1f, scaleEnabled = false) })
        assertEquals(ControlTab.Rotate, vm.current.tab)
        assertFalse(vm.current.scaleGestureEnabled)
        assertEquals(ControlTab.Scale, initialTab(options { it.copy(scaleEnabled = false, showBottomControls = false) }))
    }

    @Test
    fun `locked gestures are ignored`() {
        val vm = loaded(options(gestures = listOf(UCropActivity.NONE, UCropActivity.NONE, UCropActivity.NONE)))
        val scale = vm.current.scale
        vm.onTransform(Offset(200f, 200f), Offset.Zero, 1.5f, 5f)
        assertEquals(scale, vm.current.scale, 1e-4f)
        assertEquals(0f, vm.current.angle, 1e-4f)
    }

    @Test
    fun `gestures without a loaded image do nothing`() {
        val vm = viewModel()
        vm.onTransform(Offset.Zero, Offset(1f, 1f), 2f, 3f)
        vm.onDoubleTap(Offset.Zero)
        vm.selectAspectRatio(0)
        vm.onWheelScroll(ControlTab.Rotate, 5f)
        vm.rotateBy(10f)
        vm.onCropRectCommitted(FRect(0f, 0f, 1f, 1f))
        vm.crop()
        assertNull(vm.current.outcome)
    }

    @Test
    fun `after the gesture an animation fits the image to the frame`() =
        runTest(mainRule.dispatcher) {
            val vm = loaded()
            vm.onTransform(Offset(200f, 200f), Offset(80f, 0f), 1f, 0f)
            vm.onInteractionEnd()
            advanceUntilIdle()
            val rect = vm.current.cropRect
            val image = vm.current.transform.mapRect(FRect(0f, 0f, 400f, 200f))
            assertTrue(image.left <= rect.left + 0.5f)
            assertTrue(image.right >= rect.right - 0.5f)
        }

    @Test
    fun `a new size stops a running animation and adjusts the image`() =
        runTest(mainRule.dispatcher) {
            val vm = loaded()
            vm.onTransform(Offset(200f, 200f), Offset(120f, 0f), 1f, 0f)
            vm.onInteractionEnd()
            advanceTimeBy(40)
            vm.onViewportChanged(900, 300)
            val resized = vm.current
            assertEquals(FRect(150f, 0f, 750f, 300f), resized.cropRect)
            advanceUntilIdle()
            assertEquals(resized.transform, vm.current.transform)
            assertEquals(150f, vm.current.transform.tx, 0.1f)
        }

    @Test
    fun `double tap zooms animated and fits afterwards`() =
        runTest(mainRule.dispatcher) {
            val vm = loaded()
            val scale = vm.current.scale
            vm.onDoubleTap(Offset(300f, 150f))
            advanceUntilIdle()
            assertTrue(vm.current.scale > scale)
        }

    @Test
    fun `selecting a ratio changes the frame and tapping the selected one swaps the sides`() =
        runTest(mainRule.dispatcher) {
            val vm = loaded()
            vm.selectAspectRatio(1)
            advanceUntilIdle()
            assertEquals(1, vm.current.selectedAspect)
            assertEquals(0.75f, vm.current.cropRect.width / vm.current.cropRect.height, 0.01f)
            vm.selectAspectRatio(1)
            advanceUntilIdle()
            assertEquals(4f / 3f, vm.current.cropRect.width / vm.current.cropRect.height, 0.01f)
            assertEquals(4f, vm.current.aspectItems[1].x, 0f)
        }

    @Test
    fun `invalid index and source ratio when swapping`() =
        runTest(mainRule.dispatcher) {
            val vm = loaded()
            vm.selectAspectRatio(99)
            assertEquals(UCropViewModel.DEFAULT_ASPECT_INDEX, vm.current.selectedAspect)
            vm.selectAspectRatio(UCropViewModel.DEFAULT_ASPECT_INDEX)
            advanceUntilIdle()
            assertTrue(vm.current.aspectItems[2].isSource)
        }

    @Test
    fun `rotate scale and filter wheels`() =
        runTest(mainRule.dispatcher) {
            val vm = loaded()
            vm.onWheelScroll(ControlTab.Rotate, 420f)
            assertEquals(10f, vm.current.angle, 0.1f)
            val scale = vm.current.scale
            vm.onWheelScroll(ControlTab.Scale, 10000f)
            assertTrue(vm.current.scale > scale)
            vm.onWheelScroll(ControlTab.Scale, -10000f)
            vm.onWheelScroll(ControlTab.Brightness, 30f)
            assertEquals(10f, vm.current.filters.brightness, 1e-3f)
            vm.onWheelScroll(ControlTab.Contrast, 40f)
            assertEquals(10f, vm.current.filters.contrast, 1e-3f)
            vm.onWheelScroll(ControlTab.Saturation, 30f)
            assertEquals(10f, vm.current.filters.saturation, 1e-3f)
            vm.onWheelScroll(ControlTab.AspectRatio, 5f)
            vm.onWheelEnd()
            advanceUntilIdle()
        }

    @Test
    fun `sharpness computes a new preview`() =
        runTest(mainRule.dispatcher) {
            val vm = loaded()
            val original = vm.current.image
            vm.onWheelScroll(ControlTab.Sharpness, 400f)
            advanceUntilIdle()
            assertEquals(1f, vm.current.filters.sharpness, 1e-3f)
            assertTrue(vm.current.image !== original)
            vm.onWheelScroll(ControlTab.Sharpness, -400f)
            advanceUntilIdle()
            assertEquals(0f, vm.current.filters.sharpness, 1e-3f)
        }

    /** Loaded screen whose sharpness preview records the requested strengths. */
    private fun loadedWithSharpener(
        amounts: MutableList<Float>,
        compute: (UCropViewModel) -> Unit = {},
    ): UCropViewModel {
        lateinit var vm: UCropViewModel
        val sharpener =
            Sharpener { pixels, _, _, amount, checkpoint ->
                amounts += amount
                checkpoint()
                compute(vm)
                pixels.copyOf()
            }
        vm = UCropViewModel(options(), FakeImageSource(), FakeImageCropper(), { 1024 }, defaults, mainRule.dispatcher, sharpener = sharpener)
        mainRule.dispatcher.scheduler.advanceUntilIdle()
        vm.onViewportChanged(400, 400)
        return vm
    }

    @Test
    fun `quick wheel movements lead to one sharpness computation of the latest value`() =
        runTest(mainRule.dispatcher) {
            val amounts = mutableListOf<Float>()
            val vm = loadedWithSharpener(amounts)
            repeat(10) { vm.onWheelScroll(ControlTab.Sharpness, 40f) }
            advanceUntilIdle()
            assertEquals(listOf(vm.current.filters.sharpness), amounts)
        }

    @Test
    fun `a value set during a computation is computed afterwards`() =
        runTest(mainRule.dispatcher) {
            val amounts = mutableListOf<Float>()
            val vm =
                loadedWithSharpener(amounts) { screen ->
                    if (amounts.size == 1) repeat(3) { screen.onWheelScroll(ControlTab.Sharpness, 40f) }
                }
            vm.onWheelScroll(ControlTab.Sharpness, 40f)
            advanceUntilIdle()
            assertEquals(2, amounts.size)
            assertEquals(vm.current.filters.sharpness, amounts.last())
        }

    @Test
    fun `running out of memory in the sharpness preview keeps the picture`() =
        runTest(mainRule.dispatcher) {
            val amounts = mutableListOf<Float>()
            val vm = loadedWithSharpener(amounts) { if (amounts.size == 1) throw OutOfMemoryError("test") }
            val before = vm.current.image
            vm.onWheelScroll(ControlTab.Sharpness, 40f)
            advanceUntilIdle()
            assertSame(before, vm.current.image)
            assertNull(vm.current.outcome)

            vm.onWheelScroll(ControlTab.Sharpness, 40f)
            advanceUntilIdle()
            assertEquals(2, amounts.size)
            assertTrue(before !== vm.current.image)
        }

    @Test
    fun `rotateBy and resetRotation rotate and fit`() =
        runTest(mainRule.dispatcher) {
            val vm = loaded()
            vm.rotateBy(90f)
            advanceUntilIdle()
            assertEquals(90f, vm.current.angle, 0.1f)
            vm.resetRotation()
            advanceUntilIdle()
            assertEquals(0f, vm.current.angle, 0.1f)
        }

    @Test
    fun `dragging the frame shows it and releasing fits the image`() =
        runTest(mainRule.dispatcher) {
            val vm = loaded()
            vm.onCropRectDragging(FRect(50f, 120f, 350f, 280f))
            assertEquals(FRect(50f, 120f, 350f, 280f), vm.current.cropRect)
            vm.onCropRectCommitted(FRect(50f, 120f, 350f, 280f))
            advanceUntilIdle()
            assertEquals(FRect(50f, 120f, 350f, 280f), vm.current.cropRect)
        }

    @Test
    fun `cropping delivers the result and passes filters and state`() =
        runTest(mainRule.dispatcher) {
            val cropper = FakeImageCropper()
            val vm = loaded(options { it.copy(maxResultWidth = 100, maxResultHeight = 50) }, cropper)
            vm.onWheelScroll(ControlTab.Brightness, 30f)
            vm.crop()
            assertTrue(vm.current.isCropping)
            advanceUntilIdle()
            val outcome = vm.current.outcome as UCropOutcome.Success
            assertEquals(30, outcome.result.width)
            assertEquals(2f, outcome.aspectRatio, 1e-4f)
            assertFalse(vm.current.isCropping)
            assertEquals(10f, cropper.lastParameters!!.filters.brightness, 1e-3f)
            assertEquals(100, cropper.lastParameters!!.maxResultImageSizeX)
            assertEquals(Bitmap.CompressFormat.JPEG, cropper.lastParameters!!.compressFormat)
            assertNotNull(cropper.lastState)
        }

    @Test
    fun `cropping reports errors and blocks double calls`() =
        runTest(mainRule.dispatcher) {
            val error = java.io.IOException("disk full")
            val vm = loaded(cropper = FakeImageCropper(failure = error))
            vm.crop()
            vm.crop()
            advanceUntilIdle()
            assertSame(error, (vm.current.outcome as UCropOutcome.Failure).error)
        }

    @Test
    fun `input is blocked while cropping`() =
        runTest(mainRule.dispatcher) {
            val vm = loaded()
            vm.crop()
            val scale = vm.current.scale
            vm.onTransform(Offset(0f, 0f), Offset.Zero, 2f, 0f)
            vm.onDoubleTap(Offset.Zero)
            vm.onWheelScroll(ControlTab.Rotate, 100f)
            vm.rotateBy(30f)
            vm.selectAspectRatio(0)
            assertEquals(scale, vm.current.scale, 1e-4f)
            assertTrue(vm.current.isBusy)
            advanceUntilIdle()
        }

    @Test
    fun `AspectItem label and swap`() {
        assertEquals("1:1", AspectItem(null, 1f, 1f).label)
        assertEquals("ORIGINAL", AspectItem("ORIGINAL", 0f, 0f).label)
        assertEquals("3:4", AspectItem("", 3f, 4f).label)
        assertEquals(AspectItem(null, 4f, 3f), AspectItem(null, 3f, 4f).toggled())
        assertEquals(AspectItem(null, 0f, 0f), AspectItem(null, 0f, 0f).toggled())
        assertEquals(0.75f, AspectItem(null, 3f, 4f).ratio, 1e-4f)
    }

    @Test
    fun `gesture constants`() {
        assertTrue(UCropUiState.allowsScale(UCropActivity.SCALE) && UCropUiState.allowsScale(UCropActivity.ALL))
        assertFalse(UCropUiState.allowsScale(UCropActivity.ROTATE))
        assertTrue(UCropUiState.allowsRotate(UCropActivity.ROTATE) && UCropUiState.allowsRotate(UCropActivity.ALL))
        assertFalse(UCropUiState.allowsRotate(UCropActivity.NONE))
    }

    @Test
    fun `preview frames are released in the background and rebuilt on return`() =
        runTest(mainRule.dispatcher) {
            var loads = 0
            val gif = GifSettings(keepAnimation = true, previewAnimated = true)
            val source = FakeImageSource()
            val vm =
                UCropViewModel(options { it.copy(gif = gif) }, source, FakeImageCropper(), { 1024 }, defaults, mainRule.dispatcher) { _, _ ->
                    loads++
                    previewFrames
                }
            val shown = { vm.state.value.image?.asAndroidBitmap() }
            val observer = launch { vm.state.collect {} }
            advanceTimeBy(50)
            assertSame(previewFrames[0].bitmap, shown())
            vm.releasePreviewMemory()
            advanceTimeBy(500)
            assertTrue(previewFrames.none { it.bitmap === shown() })
            assertNotNull(shown())
            vm.restorePreviewMemory()
            vm.restorePreviewMemory()
            advanceTimeBy(50)
            assertSame(previewFrames[0].bitmap, shown())
            assertEquals(2, loads)
            observer.cancel()
            vm.releasePreviewMemory()
        }

    @Test
    fun `no preview is loaded while the app is in the background`() =
        runTest(mainRule.dispatcher) {
            val vm = animatedViewModel(GifSettings(keepAnimation = true, previewAnimated = true))
            vm.releasePreviewMemory()
            val observer = launch { vm.state.collect {} }
            advanceUntilIdle()
            assertTrue(previewFrames.none { it.bitmap === vm.state.value.image?.asAndroidBitmap() })
            observer.cancel()
        }
}
