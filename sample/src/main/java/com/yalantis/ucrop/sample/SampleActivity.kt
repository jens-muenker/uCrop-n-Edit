package com.yalantis.ucrop.sample

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.FragmentContainerView
import com.yalantis.ucrop.GifOversizeBehavior
import com.yalantis.ucrop.UCrop
import com.yalantis.ucrop.UCropFragment
import com.yalantis.ucrop.UCropFragmentCallback
import java.io.File
import java.util.Locale
import java.util.Random

/**
 * Sample activity: picks an image and starts uCrop as an activity or, in the `fragment` flavor, as a fragment.
 */
class SampleActivity :
    FragmentActivity(),
    UCropFragmentCallback {
    private var settings by mutableStateOf(SampleSettings())
    private var fragment by mutableStateOf<UCropFragment?>(null)
    private var fragmentBusy by mutableStateOf(false)

    private val cropLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            when (result.resultCode) {
                Activity.RESULT_OK -> result.data?.let(::handleCropResult)
                UCrop.RESULT_ERROR -> result.data?.let(::handleCropError)
            }
        }

    private val pickLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val uri = result.data?.data
                if (uri != null) startCrop(uri) else toast(R.string.toast_cannot_retrieve_selected_image)
            } else if (result.resultCode == UCrop.RESULT_ERROR) {
                result.data?.let(::handleCropError)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // After recreation or process death the FragmentManager has already restored an open crop fragment.
        fragment = supportFragmentManager.findFragmentById(R.id.crop_fragment_container) as? UCropFragment
        setContent {
            MaterialTheme {
                val current = fragment
                Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                    if (current == null) {
                        SampleScreen(settings, { settings = it }, ::pickFromGallery, ::cropRandomImage)
                    } else {
                        Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            TextButton(::removeFragment) { Text(getString(R.string.label_cancel)) }
                            Text(getString(com.yalantis.ucrop.R.string.ucrop_label_edit_photo), Modifier.weight(1f))
                            if (fragmentBusy) {
                                CircularProgressIndicator(Modifier.padding(12.dp))
                            } else {
                                TextButton({ current.cropAndSaveImage() }) { Text(getString(com.yalantis.ucrop.R.string.ucrop_menu_crop)) }
                            }
                        }
                        AndroidView(
                            factory = { context ->
                                FragmentContainerView(context).apply {
                                    id = R.id.crop_fragment_container
                                    post { showFragment(current) }
                                }
                            },
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }

    /**
     * Puts the crop fragment into its container. A restored fragment created its view before Compose had built the
     * container, so it is detached and attached again, which creates a new view inside the container.
     */
    private fun showFragment(target: UCropFragment) {
        if (target.isAdded) {
            supportFragmentManager.beginTransaction().detach(target).commitNowAllowingStateLoss()
            supportFragmentManager.beginTransaction().attach(target).commitAllowingStateLoss()
        } else {
            supportFragmentManager
                .beginTransaction()
                .replace(R.id.crop_fragment_container, target, UCropFragment.TAG)
                .commitAllowingStateLoss()
        }
    }

    private fun pickFromGallery() {
        val intent =
            Intent(Intent.ACTION_GET_CONTENT)
                .setType("image/*")
                .addCategory(Intent.CATEGORY_OPENABLE)
                .putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("image/jpeg", "image/png", "image/webp", GIF_MIME_TYPE))
        pickLauncher.launch(Intent.createChooser(intent, getString(R.string.label_select_picture)))
    }

    private fun cropRandomImage() {
        val random = Random()
        val uri =
            String
                .format(
                    Locale.getDefault(),
                    "https://unsplash.it/%d/%d/?random",
                    MIN_SIZE_PIXELS + random.nextInt(MAX_SIZE_PIXELS - MIN_SIZE_PIXELS),
                    MIN_SIZE_PIXELS + random.nextInt(MAX_SIZE_PIXELS - MIN_SIZE_PIXELS),
                ).toUri()
        startCrop(uri)
    }

    private fun startCrop(uri: Uri) {
        // With the animation kept, a GIF stays a GIF, so the destination is named accordingly.
        val extension =
            when {
                settings.keepGifAnimation && contentResolver.getType(uri) == GIF_MIME_TYPE -> ".gif"
                settings.format == android.graphics.Bitmap.CompressFormat.PNG -> ".png"
                else -> ".jpg"
            }
        val destination = Uri.fromFile(File(cacheDir, SAMPLE_CROPPED_IMAGE_NAME + extension))
        val uCrop = advancedConfig(basisConfig(UCrop.of(uri, destination)))
        if (BuildConfig.RequestMode == REQUEST_SELECT_PICTURE_FOR_FRAGMENT) {
            fragment = uCrop.getFragment(uCrop.getIntent(this).extras!!)
        } else {
            uCrop.start(this, cropLauncher)
        }
    }

    /** Aspect ratio and maximum size: the most common settings. */
    private fun basisConfig(uCrop: UCrop): UCrop {
        var result = uCrop
        when (settings.ratioMode) {
            RatioMode.Original -> result = result.useSourceImageAspectRatio()
            RatioMode.Square -> result = result.withAspectRatio(1f, 1f)
            RatioMode.Dynamic -> Unit
            RatioMode.Custom -> {
                val x = settings.ratioX.trim().toFloatOrNull()
                val y = settings.ratioY.trim().toFloatOrNull()
                if (x != null && y != null && x > 0 && y > 0) result = result.withAspectRatio(x, y)
            }
        }
        if (settings.resizeToMaxSize) {
            val width = settings.maxWidth.trim().toIntOrNull()
            val height = settings.maxHeight.trim().toIntOrNull()
            if (width != null && height != null && width > UCrop.MIN_SIZE && height > UCrop.MIN_SIZE) result = result.withMaxResultSize(width, height)
        }
        return result
    }

    /** Further settings via [UCrop.Options]. */
    private fun advancedConfig(uCrop: UCrop): UCrop {
        val options = UCrop.Options()
        options.setCompressionFormat(settings.format)
        options.setCompressionQuality(settings.quality)
        options.setHideBottomControls(settings.hideBottomControls)
        options.setFreeStyleCropEnabled(settings.freestyle)
        configureGif(options)
        options.setRotationEnabled(settings.rotation)
        options.setRotationWheelEnabled(settings.rotationWheel)
        options.setRotationQuarterTurnButtonEnabled(settings.quarterTurnButton)
        options.setRotationResetButtonEnabled(settings.rotationReset)
        options.setRotationGestureEnabled(settings.rotationGesture)
        options.setScaleEnabled(settings.scale)
        options.setScaleGestureEnabled(settings.scaleGesture)
        options.setDoubleTapZoomEnabled(settings.doubleTapZoom)
        options.setBrightnessEnabled(settings.brightness)
        options.setContrastEnabled(settings.contrast)
        options.setSaturationEnabled(settings.saturation)
        options.setSharpnessEnabled(settings.sharpness)
        settings.titleSize.trim().toFloatOrNull()?.let(options::setToolbarTitleTextSize)
        options.setToolbarTitleTextGravity(settings.titleGravity.gravity)
        return uCrop.withOptions(options)
    }

    /** Settings for animated GIFs; empty fields keep the defaults of the library. */
    private fun configureGif(options: UCrop.Options) {
        options.setKeepGifAnimation(settings.keepGifAnimation)
        options.setGifPreviewAnimated(settings.gifPreview)
        options.setGifDithering(settings.gifDithering)
        options.setGifOversizeBehavior(if (settings.gifSaveFirstFrame) GifOversizeBehavior.SAVE_FIRST_FRAME else GifOversizeBehavior.FAIL)
        settings.gifSpeed.trim().toFloatOrNull()?.let(options::setGifSpeed)
        settings.gifFrameStep.trim().toIntOrNull()?.let(options::setGifFrameStep)
        settings.gifMaxColors.trim().toIntOrNull()?.let(options::setGifMaxColors)
        settings.gifAlphaThreshold.trim().toIntOrNull()?.let(options::setGifAlphaThreshold)
        settings.gifLoopCount.trim().toIntOrNull()?.let(options::setGifLoopCount)
        settings.gifMaxFileMb.trim().toIntOrNull()?.let { options.setGifMaxFileSize(it * BYTES_PER_MB) }
        settings.gifMaxMegapixels.trim().toIntOrNull()?.let { options.setGifMaxCanvasPixels(it * PIXELS_PER_MEGAPIXEL) }
        settings.gifPreviewMb.trim().toIntOrNull()?.let { options.setGifPreviewMaxMemory(it * BYTES_PER_MB) }
    }

    private fun handleCropResult(result: Intent) {
        val uri = UCrop.getOutput(result)
        if (uri != null) ResultActivity.startWithUri(this, uri) else toast(R.string.toast_cannot_retrieve_cropped_image)
    }

    private fun handleCropError(result: Intent) {
        val error = UCrop.getError(result)
        if (error != null) {
            Log.e(TAG, "handleCropError: ", error)
            Toast.makeText(this, error.message, Toast.LENGTH_LONG).show()
        } else {
            toast(R.string.toast_unexpected_error)
        }
    }

    private fun toast(message: Int) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

    override fun loadingProgress(showLoader: Boolean) {
        fragmentBusy = showLoader
    }

    override fun onCropFinish(result: UCropFragment.UCropResult?) {
        when (result?.mResultCode) {
            RESULT_OK -> handleCropResult(result.mResultData)
            UCrop.RESULT_ERROR -> handleCropError(result.mResultData)
        }
        removeFragment()
    }

    private fun removeFragment() {
        fragment?.let { supportFragmentManager.beginTransaction().remove(it).commitAllowingStateLoss() }
        fragment = null
        fragmentBusy = false
    }

    companion object {
        private const val TAG = "SampleActivity"
        private const val REQUEST_SELECT_PICTURE_FOR_FRAGMENT = 2
        private const val SAMPLE_CROPPED_IMAGE_NAME = "SampleCropImage"

        /** MIME type of GIF images. */
        private const val GIF_MIME_TYPE = "image/gif"
        private const val BYTES_PER_MB = 1024 * 1024
        private const val PIXELS_PER_MEGAPIXEL = 1_000_000
        private const val MIN_SIZE_PIXELS = 800
        private const val MAX_SIZE_PIXELS = 2400
    }
}
