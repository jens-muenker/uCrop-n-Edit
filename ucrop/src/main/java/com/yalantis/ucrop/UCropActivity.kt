package com.yalantis.ucrop

import android.content.res.Configuration
import android.graphics.Bitmap.CompressFormat
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.annotation.IntDef
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.ColorUtils
import androidx.core.view.WindowCompat
import com.yalantis.ucrop.options.UCropOptions
import com.yalantis.ucrop.state.UCropViewModel
import com.yalantis.ucrop.state.UCropViewModelFactory
import com.yalantis.ucrop.ui.UCropPalette
import com.yalantis.ucrop.ui.UCropScreen
import androidx.compose.ui.graphics.Color as ComposeColor

/**
 * Activity that crops and edits an image.
 *
 * It is started via [UCrop.of] and delivers its result in the intent (see [UCrop.getOutput]). The UI is
 * built with Jetpack Compose; the activity reads the settings from the extras and returns the result.
 */
public class UCropActivity : ComponentActivity() {
    /** Allowed gestures of a tab. */
    @IntDef(NONE, SCALE, ROTATE, ALL)
    @Retention(AnnotationRetention.SOURCE)
    public annotation class GestureTypes

    private lateinit var options: UCropOptions

    private val viewModel: UCropViewModel by viewModels { UCropViewModelFactory(this, options) }

    override fun onCreate(savedInstanceState: Bundle?) {
        options = UCropOptions.fromBundle(intent.extras ?: Bundle())
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { resources ->
                val night = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
                isDark(UCropPalette.resolve(options, night).toolbar)
            },
            SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        setContent {
            UCropScreen(
                viewModel = viewModel,
                options = options,
                showToolbar = true,
                onOutcome = { outcome ->
                    val (code, data) = UCropResultIntents.from(outcome, options.extraBundle)
                    setResult(code, data)
                    finish()
                },
                onCancel = { finish() },
                onStatusBarColorChange = {
                    WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = !isDark(it)
                },
            )
        }
    }

    private fun isDark(color: ComposeColor): Boolean = ColorUtils.calculateLuminance(color.toArgb()) < DARK_LUMINANCE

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

        private const val DARK_LUMINANCE = 0.5
    }
}
