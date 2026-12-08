package com.yalantis.ucrop.state

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.yalantis.ucrop.R
import com.yalantis.ucrop.model.AspectRatio
import com.yalantis.ucrop.options.UCropOptions
import com.yalantis.ucrop.task.BitmapCropper
import com.yalantis.ucrop.task.BitmapLoader
import com.yalantis.ucrop.task.GifPreviewLoader
import com.yalantis.ucrop.util.BitmapLoadUtils
import java.util.Locale

/**
 * Creates the [UCropViewModel] with the real loading and cropping classes.
 *
 * The library uses no DI framework, so this factory wires the dependencies by hand. It only keeps the
 * application context so that no activity context ends up in the ViewModel.
 *
 * @property context any context, the application context is used
 * @property options the settings
 */
internal class UCropViewModelFactory(
    context: Context,
    private val options: UCropOptions,
) : ViewModelProvider.Factory {
    private val appContext: Context = context.applicationContext

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>,
        extras: CreationExtras,
    ): T {
        require(modelClass.isAssignableFrom(UCropViewModel::class.java)) { "Unknown ViewModel class: ${modelClass.name}" }
        return UCropViewModel(
            options = options,
            imageSource = BitmapLoader(appContext),
            cropper = BitmapCropper(appContext),
            maxBitmapSize = { BitmapLoadUtils.calculateMaxBitmapSize(appContext) },
            defaultAspectRatios = defaultAspectRatios(appContext),
            animationSource = GifPreviewLoader(appContext),
        ) as T
    }

    companion object {
        /**
         * Default list of aspect ratios: 1:1, 3:4, original, 3:2, 16:9.
         *
         * @param context context for the localized text "Original"
         */
        fun defaultAspectRatios(context: Context): List<AspectRatio> =
            listOf(
                AspectRatio(null, 1f, 1f),
                AspectRatio(null, 3f, 4f),
                AspectRatio(context.getString(R.string.ucrop_label_original).uppercase(Locale.getDefault()), 0f, 0f),
                AspectRatio(null, 3f, 2f),
                AspectRatio(null, 16f, 9f),
            )
    }
}
