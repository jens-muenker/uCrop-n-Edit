package com.yalantis.ucrop.state

import android.graphics.Bitmap
import android.util.Log
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yalantis.ucrop.crop.CropEngine
import com.yalantis.ucrop.filter.Sharpener
import com.yalantis.ucrop.filter.SharpnessFilter
import com.yalantis.ucrop.geometry.FRect
import com.yalantis.ucrop.model.AspectRatio
import com.yalantis.ucrop.model.CropParameters
import com.yalantis.ucrop.options.UCropOptions
import com.yalantis.ucrop.task.AnimationSource
import com.yalantis.ucrop.task.ImageCropper
import com.yalantis.ucrop.task.ImageSource
import com.yalantis.ucrop.task.LoadedImage
import com.yalantis.ucrop.task.PreviewFrame
import com.yalantis.ucrop.util.CubicEasing
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Holds the state of the crop screen and connects the logic ([CropEngine], filters) with the UI.
 *
 * The class knows no Android UI. Image loading and cropping come in via [ImageSource] and
 * [ImageCropper] so that tests can use fakes. Animations run in fixed steps with [delay], which makes
 * them deterministic in tests with virtual time.
 *
 * @property options the settings
 * @property imageSource loads the image
 * @property cropper crops and saves
 * @property maxBitmapSize returns the largest edge length of the loaded image
 * @property defaultAspectRatios list of aspect ratios if the settings contain none
 * @property computeDispatcher dispatcher for the sharpness preview
 * @property sharpener computes the sharpness preview
 * @property animationSource loads the frames of the animated preview
 */
internal class UCropViewModel(
    private val options: UCropOptions,
    private val imageSource: ImageSource,
    private val cropper: ImageCropper,
    private val maxBitmapSize: () -> Int,
    private val defaultAspectRatios: List<AspectRatio>,
    private val computeDispatcher: CoroutineDispatcher = Dispatchers.Default,
    private val sharpener: Sharpener = Sharpener(SharpnessFilter::apply),
    private val animationSource: AnimationSource = AnimationSource { _, _ -> emptyList() },
) : ViewModel() {
    private val aspectItems: List<AspectItem> =
        (options.aspectRatios ?: defaultAspectRatios).map { AspectItem(it.aspectRatioTitle, it.aspectRatioX, it.aspectRatioY) }
    private val initialAspectIndex: Int =
        if (options.aspectRatios != null) options.selectedAspectRatioIndex.coerceIn(0, aspectItems.lastIndex) else DEFAULT_ASPECT_INDEX

    private val _state =
        MutableStateFlow(
            UCropUiState(
                tab = initialTab(options),
                aspectItems = aspectItems,
                selectedAspect = initialAspectIndex.coerceIn(0, aspectItems.lastIndex.coerceAtLeast(0)),
            ),
        )

    /** Observable state for the UI. */
    val state: StateFlow<UCropUiState> = _state.asStateFlow()

    private var engine: CropEngine? = null
    private var loaded: LoadedImage? = null
    private var viewportWidth = 0
    private var viewportHeight = 0
    private var animationJob: Job? = null
    private var sharpenJob: Job? = null
    private val sharpnessAmount = MutableStateFlow(0f)
    private var animationPreviewJob: Job? = null
    private var isPlaying = false
    private var previewsAllowed = true
    private var items: List<AspectItem> = aspectItems

    init {
        _state.update { it.withGestureFlags(it.tab) }
        load()
    }

    /**
     * Reports the size of the crop area in pixels.
     *
     * A running animation is stopped because its target is given in coordinates of the previous size.
     *
     * @param width width
     * @param height height
     */
    fun onViewportChanged(
        width: Int,
        height: Int,
    ) {
        if (width == viewportWidth && height == viewportHeight) return
        viewportWidth = width
        viewportHeight = height
        animationJob?.cancel()
        engine?.let {
            it.layout(width, height)
            publish()
        }
    }

    /** A gesture or control interaction starts: running animations are stopped. */
    fun onInteractionStart() {
        animationJob?.cancel()
    }

    /**
     * Applies a multi-finger gesture.
     *
     * @param centroid center of the fingers
     * @param pan shift since the last event
     * @param zoom scale factor since the last event
     * @param rotationDegrees rotation since the last event in degrees
     */
    fun onTransform(
        centroid: Offset,
        pan: Offset,
        zoom: Float,
        rotationDegrees: Float,
    ) {
        val e = engine ?: return
        if (_state.value.isBusy) return
        val s = _state.value
        if (pan != Offset.Zero) e.postTranslate(pan.x, pan.y)
        if (s.scaleGestureEnabled && zoom != 1f) e.postScale(zoom, centroid.x, centroid.y)
        if (s.rotateGestureEnabled && rotationDegrees != 0f) e.postRotate(rotationDegrees, centroid.x, centroid.y)
        publish()
    }

    /** The fingers were lifted: the image is animated against the frame. */
    fun onInteractionEnd() {
        animateWrap(force = false)
    }

    /**
     * Double tap: zooms by one factor step towards the position.
     *
     * @param position location of the double tap in the crop area
     */
    fun onDoubleTap(position: Offset) {
        val e = engine ?: return
        if (_state.value.isBusy || !(options.scaleEnabled && options.doubleTapZoomEnabled)) return
        val startTransform = e.transform
        val startScale = e.currentScale
        val target = e.doubleTapTargetScale()
        animationJob?.cancel()
        animationJob =
            viewModelScope.launch {
                runAnimation(DOUBLE_TAP_ZOOM_MILLIS.toLong()) { progress ->
                    val eased = CubicEasing.easeInOut(progress * DOUBLE_TAP_ZOOM_MILLIS, 0f, target - startScale, DOUBLE_TAP_ZOOM_MILLIS.toFloat())
                    val scale = startScale + eased
                    if (scale <= e.maxScale) e.setTransform(startTransform.postScale(scale / startScale, position.x, position.y))
                    publish()
                }
                animateWrapNow(false)
            }
    }

    /**
     * Selects a tab and adjusts the allowed gestures.
     *
     * @param tab the tab
     */
    fun selectTab(tab: ControlTab) {
        _state.update { it.copy(tab = tab).withGestureFlags(tab) }
    }

    /**
     * Selects an aspect ratio. Tapping the selected ratio swaps width and height.
     *
     * @param index index in the list of aspect ratios
     */
    fun selectAspectRatio(index: Int) {
        val e = engine ?: return
        if (index !in items.indices || _state.value.isBusy) return
        val current = _state.value
        items = items.toMutableList().also { if (index == current.selectedAspect) it[index] = it[index].toggled() }
        e.setAspectRatio(items[index].ratio)
        _state.update { it.copy(selectedAspect = index, aspectItems = items) }
        publish()
        animateWrap(force = true)
    }

    /**
     * A wheel is moved.
     *
     * @param tab the tab the wheel belongs to
     * @param delta movement of the wheel
     */
    fun onWheelScroll(
        tab: ControlTab,
        delta: Float,
    ) {
        val e = engine ?: return
        if (_state.value.isBusy) return
        when (tab) {
            ControlTab.Rotate -> e.postRotate(delta / ROTATE_SENSITIVITY)
            ControlTab.Scale -> {
                val step = delta * ((e.maxScale - e.minScale) / SCALE_SENSITIVITY)
                if (delta > 0) e.zoomInImage(e.currentScale + step) else e.zoomOutImage(e.currentScale + step)
            }
            ControlTab.Brightness -> _state.update { it.copy(filters = it.filters.withBrightnessDelta(delta / BRIGHTNESS_SENSITIVITY)) }
            ControlTab.Contrast -> _state.update { it.copy(filters = it.filters.withContrastDelta(delta / CONTRAST_SENSITIVITY)) }
            ControlTab.Saturation -> _state.update { it.copy(filters = it.filters.withSaturationDelta(delta / SATURATION_SENSITIVITY)) }
            ControlTab.Sharpness -> {
                _state.update { it.copy(filters = it.filters.withSharpnessDelta(delta / SHARPNESS_SENSITIVITY)) }
                scheduleSharpnessPreview()
            }
            ControlTab.AspectRatio -> Unit
        }
        publish()
    }

    /** A wheel was released. */
    fun onWheelEnd() {
        animateWrap(force = false)
    }

    /**
     * Rotates the image by an angle and then fits it to the frame.
     *
     * @param degrees rotation angle in degrees
     */
    fun rotateBy(degrees: Float) {
        val e = engine ?: return
        if (_state.value.isBusy) return
        e.postRotate(degrees)
        publish()
        animateWrap(force = false)
    }

    /** Resets the rotation to 0°. */
    fun resetRotation() {
        val e = engine ?: return
        rotateBy(-e.currentAngle)
    }

    /**
     * Takes over a freely dragged frame without committing it (display while dragging).
     *
     * @param rect the current frame
     */
    fun onCropRectDragging(rect: FRect) {
        _state.update { it.copy(cropRect = rect) }
    }

    /**
     * Takes over the freely dragged frame permanently; the image adjusts.
     *
     * @param rect the new frame
     */
    fun onCropRectCommitted(rect: FRect) {
        val e = engine ?: return
        e.setCropRect(rect)
        publish()
        animateWrap(force = true)
    }

    /** Crops and saves the result; the result appears in [UCropUiState.outcome]. */
    fun crop() {
        val e = engine ?: return
        val image = loaded ?: return
        val current = _state.value
        if (current.isBusy) return
        animationJob?.cancel()
        animationPreviewJob?.cancel()
        // Saving needs the memory, and it applies the filters itself.
        sharpenJob?.cancel()
        e.computeWrapPlan(force = false)?.let { e.applyWrapPlan(it) }
        publish()
        _state.update { it.copy(isCropping = true) }
        val parameters =
            CropParameters(
                options.maxResultWidth,
                options.maxResultHeight,
                options.compressFormat,
                options.compressQuality,
                image.inputUri,
                image.outputUri,
                image.exifInfo,
                _state.value.filters,
                options.gif,
            )
        val state = e.toImageState()
        val aspect = e.targetAspectRatio
        viewModelScope.launch {
            val outcome =
                try {
                    UCropOutcome.Success(cropper.crop(image.bitmap, state, parameters), aspect)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (error: Throwable) {
                    UCropOutcome.Failure(error)
                }
            _state.update { it.copy(isCropping = false, outcome = outcome) }
        }
    }

    /**
     * The UI is hidden: stops the animated preview and drops its frames, which are by far the largest
     * memory that can be created again.
     */
    fun releasePreviewMemory() {
        previewsAllowed = false
        if (animationPreviewJob?.isActive != true) return
        animationPreviewJob?.cancel()
        isPlaying = false
        loaded?.bitmap?.let { still -> _state.update { it.copy(image = still.asImageBitmap()) } }
    }

    /** The UI is visible again: rebuilds what [releasePreviewMemory] dropped. */
    fun restorePreviewMemory() {
        if (previewsAllowed) return
        previewsAllowed = true
        val image = loaded ?: return
        scheduleSharpnessPreview()
        startAnimatedPreview(image)
    }

    private fun load() {
        val input = options.inputUri
        val output = options.outputUri
        if (input == null || output == null) {
            _state.update { it.copy(isLoading = false, outcome = UCropOutcome.Failure(NullPointerException(MISSING_URI_MESSAGE))) }
            return
        }
        viewModelScope.launch {
            try {
                val image = imageSource.load(input, output, options.maxBitmapSize.takeIf { it > 0 } ?: maxBitmapSize())
                loaded = image
                val e = CropEngine(image.bitmap.width.toFloat(), image.bitmap.height.toFloat(), options.maxScaleMultiplier)
                e.setAspectRatio(options.initialAspectRatio)
                engine = e
                if (viewportWidth > 0) e.layout(viewportWidth, viewportHeight)
                _state.update {
                    it.copy(isLoading = false, image = image.bitmap.asImageBitmap(), imageWidth = image.bitmap.width, imageHeight = image.bitmap.height)
                }
                publish()
                startAnimatedPreview(image)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Throwable) {
                _state.update { it.copy(isLoading = false, outcome = UCropOutcome.Failure(error)) }
            }
        }
    }

    /** Writes the values of the engine into the visible state. */
    private fun publish() {
        val e = engine ?: return
        _state.update {
            it.copy(
                transform = e.transform,
                cropRect = e.cropRect,
                scale = e.currentScale,
                angle = e.currentAngle,
            )
        }
    }

    private fun animateWrap(force: Boolean) {
        animationJob?.cancel()
        animationJob = viewModelScope.launch { animateWrapNow(force) }
    }

    private suspend fun animateWrapNow(force: Boolean) {
        val e = engine ?: return
        val plan = e.computeWrapPlan(force) ?: return
        val start = e.transform
        val target = e.plannedTransform(plan)
        runAnimation(options.wrapAnimationMillis.toLong()) { progress ->
            e.setTransform(start.lerp(target, CubicEasing.easeOut(progress, 0f, 1f, 1f)))
            publish()
        }
        e.setTransform(target)
        publish()
    }

    private suspend fun runAnimation(
        durationMillis: Long,
        step: (Float) -> Unit,
    ) {
        val frames = (durationMillis / FRAME_MILLIS).toInt().coerceAtLeast(1)
        for (i in 1..frames) {
            delay(FRAME_MILLIS)
            step(i / frames.toFloat())
        }
    }

    /** Plays the animation instead of the still image, if the settings ask for it. */
    private fun startAnimatedPreview(image: LoadedImage) {
        val gif = options.gif
        if (!gif.keepAnimation || !gif.previewAnimated || !previewsAllowed) return
        animationPreviewJob =
            viewModelScope.launch {
                val frames = animationSource.load(image, gif)
                if (frames.size > 1) play(frames)
            }
    }

    /** Shows the frames one after the other, and pauses while nobody observes the state. */
    private suspend fun play(frames: List<PreviewFrame>) {
        isPlaying = true
        sharpenJob?.cancel()
        var index = 0
        while (true) {
            _state.subscriptionCount.first { it > 0 }
            val frame = frames[index]
            val shown = sharpened(frame.bitmap, _state.value.filters.sharpness) ?: frame.bitmap
            _state.update { it.copy(image = shown.asImageBitmap()) }
            delay(frame.delayMillis)
            index = (index + 1) % frames.size
        }
    }

    /**
     * Recalculates the sharpness preview. A single worker computes one preview at a time and then picks up
     * the latest value, so moving the wheel quickly never piles up computations and their memory.
     */
    private fun scheduleSharpnessPreview() {
        // A running animation sharpens every frame it shows.
        if (isPlaying) return
        val source = loaded?.bitmap ?: return
        sharpnessAmount.value = _state.value.filters.sharpness
        if (sharpenJob?.isActive == true) return
        sharpenJob =
            viewModelScope.launch {
                sharpnessAmount.collect { amount ->
                    val result = sharpened(source, amount) ?: return@collect
                    _state.update { it.copy(image = result.asImageBitmap()) }
                }
            }
    }

    /**
     * Returns a sharpened copy, or [source] itself for an amount of 0. Returns `null` if the memory is not
     * sufficient: the preview is optional, so the screen keeps the picture it has.
     */
    private suspend fun sharpened(
        source: Bitmap,
        amount: Float,
    ): Bitmap? {
        if (amount == 0f) return source
        return withContext(computeDispatcher) {
            try {
                val pixels = IntArray(source.width * source.height)
                source.getPixels(pixels, 0, source.width, 0, 0, source.width, source.height)
                val result = sharpener.apply(pixels, source.width, source.height, amount) { ensureActive() }
                Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888).also {
                    it.setPixels(result, 0, source.width, 0, 0, source.width, source.height)
                }
            } catch (error: OutOfMemoryError) {
                Log.w(TAG, "No sharpness preview", error)
                null
            }
        }
    }

    private fun UCropUiState.withGestureFlags(tab: ControlTab): UCropUiState {
        val gesture = options.allowedGestures.getOrElse(tab.gestureTabIndex) { 0 }
        return copy(
            scaleGestureEnabled = options.scaleEnabled && options.scaleGestureAllowed && UCropUiState.allowsScale(gesture),
            rotateGestureEnabled = options.rotationEnabled && options.rotationGestureAllowed && UCropUiState.allowsRotate(gesture),
        )
    }

    /** Constants of the controls. */
    companion object {
        private const val TAG = "UCropViewModel"
        const val DEFAULT_ASPECT_INDEX: Int = 2
        const val MISSING_URI_MESSAGE: String = "Both input and output Uri must be specified"
        const val FRAME_MILLIS: Long = 16
        const val DOUBLE_TAP_ZOOM_MILLIS: Int = 200
        const val SCALE_SENSITIVITY: Float = 15000f
        const val ROTATE_SENSITIVITY: Float = 42f
        const val BRIGHTNESS_SENSITIVITY: Float = 3f
        const val CONTRAST_SENSITIVITY: Float = 4f
        const val SATURATION_SENSITIVITY: Float = 3f
        const val SHARPNESS_SENSITIVITY: Float = 400f
    }
}
