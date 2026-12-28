package com.yalantis.ucrop.task

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.yalantis.ucrop.gif.GifDecoder
import com.yalantis.ucrop.gif.GifEncoder
import com.yalantis.ucrop.gif.GifFrame
import com.yalantis.ucrop.gif.GifTooLargeException
import com.yalantis.ucrop.options.GifSettings
import kotlinx.coroutines.ensureActive
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import kotlin.coroutines.coroutineContext
import kotlin.math.roundToInt

/**
 * An animated GIF that is edited frame by frame. It can be walked through once.
 *
 * @property decoder positioned behind the frames in [buffered]
 * @property buffered frames that were already decoded to find out whether the file is animated
 * @property settings speed, frame step, loop count and colors
 */
internal class AnimatedGif private constructor(
    private val decoder: GifDecoder,
    private val buffered: ArrayDeque<GifFrame>,
    private val settings: GifSettings,
) {
    /**
     * Visits the frames that remain after applying the frame step. Dropped frames hand their time to the
     * frame before them, so the duration only changes with the speed.
     *
     * @param action receives the frame as a bitmap it owns, and its delay in hundredths of a second.
     * Returning `false` ends the walk.
     * @throws IOException if a frame is damaged
     */
    suspend fun forEachFrame(action: (Bitmap, Int) -> Boolean) {
        var kept: GifFrame? = null
        var delay = 0
        var index = 0
        while (true) {
            coroutineContext.ensureActive()
            val frame = buffered.removeFirstOrNull() ?: decoder.nextFrame()
            val startsNext = frame == null || index % settings.frameStep == 0
            val previous = kept
            if (startsNext && previous != null) {
                val bitmap = Bitmap.createBitmap(previous.pixels, previous.width, previous.height, Bitmap.Config.ARGB_8888)
                if (!action(bitmap, adjust(delay))) return
                delay = 0
            }
            if (frame == null) return
            if (startsNext) kept = frame
            delay += frame.delayCentiseconds
            index++
        }
    }

    /**
     * Applies a transformation to every frame and encodes the result.
     *
     * @param transform turns a frame into the edited bitmap; takes ownership of its argument. All results
     * must have the same size.
     * @param output receives the new file, not closed
     * @throws IOException if a frame is damaged or the file cannot be written
     */
    suspend fun transform(
        output: OutputStream,
        transform: (Bitmap) -> Bitmap,
    ) {
        var encoder: GifEncoder? = null
        forEachFrame { source, delay ->
            val edited = transform(source)
            val pixels = IntArray(edited.width * edited.height)
            edited.getPixels(pixels, 0, edited.width, 0, 0, edited.width, edited.height)
            val target = encoder ?: GifEncoder(output, edited.width, edited.height, loopCount(), settings.colors).also { encoder = it }
            target.addFrame(GifFrame(pixels, edited.width, edited.height, delay))
            edited.recycle()
            true
        }
        checkNotNull(encoder) { "GIF without frames" }.finish()
    }

    /** Loop count of the result, `null` to play once. */
    private fun loopCount(): Int? =
        when (val configured = settings.loopCount) {
            null -> decoder.loopCount
            GifSettings.PLAY_ONCE -> null
            else -> configured
        }

    /** Applies the speed. A delay of 0 stays, because viewers replace it with a default of their own. */
    private fun adjust(delay: Int): Int = if (delay == 0) 0 else (delay / settings.speed).roundToInt().coerceIn(1, MAX_DELAY)

    companion object {
        private const val SIGNATURE_LENGTH = 6
        private const val CHUNK_BYTES = 16 * 1024
        private const val MAX_DELAY = 0xFFFF

        /**
         * Heap needed per canvas pixel while editing: up to four frames of the decoder (16 bytes) plus the
         * edited frame and its encoding, with a margin for the rest of the app.
         */
        private const val HEAP_BYTES_PER_CANVAS_PIXEL = 24

        /**
         * Opens a file if it is an animated GIF.
         *
         * @param context context for the ContentResolver
         * @param uri local file
         * @param settings limits and adjustments
         * @param maxHeapBytes memory limit of the app, which bounds the canvas in addition to the settings
         * @return the animation, or `null` for other formats and GIFs with a single frame
         * @throws GifTooLargeException if the file or its canvas exceeds the limits
         * @throws IOException if the file cannot be read or is damaged
         */
        fun openIfAnimated(
            context: Context,
            uri: Uri,
            settings: GifSettings,
            maxHeapBytes: Long = Runtime.getRuntime().maxMemory(),
        ): AnimatedGif? {
            val stream = context.contentResolver.openInputStream(uri) ?: throw IOException("InputStream for given input Uri is null")
            val data = stream.use { read(it, settings.maxFileBytes) } ?: return null
            val maxPixels = minOf(settings.maxCanvasPixels.toLong(), maxHeapBytes / HEAP_BYTES_PER_CANVAS_PIXEL).toInt()
            val decoder = GifDecoder(data, maxPixels)
            val first = decoder.nextFrame() ?: return null
            val second = decoder.nextFrame() ?: return null
            return AnimatedGif(decoder, ArrayDeque(listOf(first, second)), settings)
        }

        /** Reads the whole file, or returns `null` after the signature if it is not a GIF. */
        private fun read(
            stream: InputStream,
            maxBytes: Int,
        ): ByteArray? {
            val result = ByteArrayOutputStream()
            val chunk = ByteArray(CHUNK_BYTES)
            var checked = false
            while (true) {
                val count = stream.read(chunk)
                if (count < 0) break
                result.write(chunk, 0, count)
                if (!checked && result.size() >= SIGNATURE_LENGTH) {
                    if (!GifDecoder.isGif(result.toByteArray())) return null
                    checked = true
                }
                if (checked && result.size() > maxBytes) throw GifTooLargeException("Animated GIF is larger than $maxBytes bytes")
            }
            return if (checked) result.toByteArray() else null
        }
    }
}
