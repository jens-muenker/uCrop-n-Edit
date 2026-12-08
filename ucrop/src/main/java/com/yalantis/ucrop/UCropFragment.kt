package com.yalantis.ucrop

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap.CompressFormat
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.IntDef
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.yalantis.ucrop.options.UCropOptions
import com.yalantis.ucrop.state.UCropViewModel
import com.yalantis.ucrop.state.UCropViewModelFactory
import com.yalantis.ucrop.ui.UCropScreen
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * Fragment that crops and edits an image. It shows no toolbar; the host triggers cropping with
 * [cropAndSaveImage] and receives the result via [UCropFragmentCallback].
 */
public class UCropFragment : Fragment() {
    /** Allowed gestures of a tab. */
    @IntDef(NONE, SCALE, ROTATE, ALL)
    @Retention(AnnotationRetention.SOURCE)
    public annotation class GestureTypes

    private var callback: UCropFragmentCallback? = null
    private lateinit var options: UCropOptions

    private val viewModel: UCropViewModel by viewModels { UCropViewModelFactory(requireContext(), options) }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        callback =
            when {
                parentFragment is UCropFragmentCallback -> parentFragment as UCropFragmentCallback
                context is UCropFragmentCallback -> context
                else -> throw IllegalArgumentException("$context must implement UCropFragmentCallback")
            }
    }

    /**
     * Sets the receiver for loading state and result.
     *
     * @param callback the receiver
     */
    public fun setCallback(callback: UCropFragmentCallback?) {
        this.callback = callback
    }

    /** Crops and saves the result; the result arrives via [UCropFragmentCallback.onCropFinish]. */
    public fun cropAndSaveImage() {
        viewModel.crop()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        options = UCropOptions.fromBundle(requireArguments())
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.map { it.isBusy }.collect { callback?.loadingProgress(it) }
            }
        }
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                UCropScreen(
                    viewModel = viewModel,
                    options = options,
                    showToolbar = false,
                    onOutcome = { outcome ->
                        val (code, data) = UCropResultIntents.from(outcome, options.extraBundle)
                        callback?.onCropFinish(UCropResult(code, data))
                    },
                    onCancel = {},
                )
            }
        }
    }

    /**
     * Result of cropping, corresponds to result code and intent of an activity.
     *
     * @property mResultCode result code ([Activity.RESULT_OK] or [UCrop.RESULT_ERROR])
     * @property mResultData intent with the result or the error
     */
    public class UCropResult(
        public var mResultCode: Int,
        public var mResultData: Intent,
    ) {
        /** Returns the result code. */
        public fun getResultCode(): Int = mResultCode

        /** Returns the result intent. */
        public fun getResultData(): Intent = mResultData
    }

    public companion object {
        /** Default compression quality. */
        public const val DEFAULT_COMPRESS_QUALITY: Int = UCropOptions.DEFAULT_COMPRESS_QUALITY

        /** Default compression format. */
        public val DEFAULT_COMPRESS_FORMAT: CompressFormat = UCropOptions.DEFAULT_COMPRESS_FORMAT

        /** No gesture allowed. */
        public const val NONE: Int = 0

        /** Only zooming allowed. */
        public const val SCALE: Int = 1

        /** Only rotating allowed. */
        public const val ROTATE: Int = 2

        /** Zooming and rotating allowed. */
        public const val ALL: Int = 3

        /** Tag for finding the fragment. */
        public const val TAG: String = "UCropFragment"

        /**
         * Creates the fragment with the settings from [UCrop].
         *
         * @param uCrop bundle of settings
         */
        public fun newInstance(uCrop: Bundle?): UCropFragment = UCropFragment().apply { arguments = uCrop }
    }
}
