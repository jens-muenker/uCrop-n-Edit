package com.yalantis.ucrop.task

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.core.graphics.scale
import com.yalantis.ucrop.options.GifSettings
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

/**
 * Frame of the animated preview.
 *
 * @property bitmap picture of the size of the loaded image
 * @property delayMillis time the frame stays visible
 */
internal class PreviewFrame(
    val bitmap: Bitmap,
    val delayMillis: Long,
)

/**
 * Loads the frames of an animation; an interface so that tests can use a fake.
 */
internal fun interface AnimationSource {
    /**
     * Loads the frames.
     *
     * @param image the loaded still image
     * @param settings limits and adjustments
     * @return the frames, empty if there is no animation to show
     */
    suspend fun load(
        image: LoadedImage,
        settings: GifSettings,
    ): List<PreviewFrame>
}

/**
 * Decodes the preview frames of animated GIFs.
 *
 * The preview is optional: if the frames do not fit into the memory budget or cannot be read, the still
 * image stays. Saving reports real problems of the file.
 *
 * @property context context for the ContentResolver
 * @property ioDispatcher dispatcher for I/O, replaceable in tests
 */
internal class GifPreviewLoader(
    private val context: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : AnimationSource {
    override suspend fun load(
        image: LoadedImage,
        settings: GifSettings,
    ): List<PreviewFrame> =
        withContext(ioDispatcher) {
            try {
                decode(image, settings)
            } catch (error: IOException) {
                Log.w(TAG, "No animated preview", error)
                emptyList()
            } catch (error: OutOfMemoryError) {
                Log.w(TAG, "No animated preview", error)
                emptyList()
            }
        }

    private suspend fun decode(
        image: LoadedImage,
        settings: GifSettings,
    ): List<PreviewFrame> {
        val animation = AnimatedGif.openIfAnimated(context, image.inputUri, settings) ?: return emptyList()
        val width = image.bitmap.width
        val height = image.bitmap.height
        val frames = mutableListOf<PreviewFrame>()
        var bytes = 0L
        var fits = true
        animation.forEachFrame { source, delay ->
            bytes += width.toLong() * height * BYTES_PER_PIXEL
            fits = bytes <= settings.previewMaxBytes
            if (fits) {
                val scaled = source.scale(width, height)
                if (scaled !== source) source.recycle()
                frames += PreviewFrame(scaled, millis(delay))
            }
            fits
        }
        return if (fits) frames else emptyList()
    }

    /** Very short delays are shown as 100 ms, as browsers do. */
    private fun millis(centiseconds: Int): Long = (if (centiseconds < MIN_DELAY) DEFAULT_DELAY else centiseconds) * MILLIS_PER_CENTISECOND

    private companion object {
        const val TAG = "GifPreviewLoader"
        const val BYTES_PER_PIXEL = 4
        const val MIN_DELAY = 2
        const val DEFAULT_DELAY = 10
        const val MILLIS_PER_CENTISECOND = 10L
    }
}
