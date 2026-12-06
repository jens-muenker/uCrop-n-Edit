package com.yalantis.ucrop.task

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.yalantis.ucrop.gif.GifDecoder
import com.yalantis.ucrop.gif.GifEncoder
import com.yalantis.ucrop.gif.GifFrame
import kotlinx.coroutines.ensureActive
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import kotlin.coroutines.coroutineContext

/**
 * An animated GIF that is edited frame by frame.
 *
 * @property decoder positioned behind the frames in [buffered]
 * @property buffered frames that were already decoded to find out whether the file is animated
 */
internal class AnimatedGif private constructor(
    private val decoder: GifDecoder,
    private val buffered: ArrayDeque<GifFrame>,
) {
    /**
     * Applies a transformation to every frame and encodes the result. Delays and loop count are kept.
     *
     * @param transform turns a frame into the edited bitmap; takes ownership of its argument. All results
     * must have the same size.
     * @return the new file
     * @throws IOException if a frame is damaged
     */
    suspend fun transform(transform: (Bitmap) -> Bitmap): ByteArray {
        val result = ByteArrayOutputStream()
        var encoder: GifEncoder? = null
        while (true) {
            coroutineContext.ensureActive()
            val frame = buffered.removeFirstOrNull() ?: decoder.nextFrame() ?: break
            val source = Bitmap.createBitmap(frame.pixels, frame.width, frame.height, Bitmap.Config.ARGB_8888)
            val edited = transform(source)
            val pixels = IntArray(edited.width * edited.height)
            edited.getPixels(pixels, 0, edited.width, 0, 0, edited.width, edited.height)
            val target = encoder ?: GifEncoder(result, edited.width, edited.height, decoder.loopCount).also { encoder = it }
            target.addFrame(GifFrame(pixels, edited.width, edited.height, frame.delayCentiseconds))
            edited.recycle()
        }
        checkNotNull(encoder) { "GIF without frames" }.finish()
        return result.toByteArray()
    }

    companion object {
        /** Largest file that is edited as an animation; it is held in memory completely. */
        const val MAX_FILE_BYTES: Int = 32 * 1024 * 1024

        private const val SIGNATURE_LENGTH = 6
        private const val CHUNK_BYTES = 16 * 1024

        /**
         * Opens a file if it is an animated GIF.
         *
         * @param context context for the ContentResolver
         * @param uri local file
         * @return the animation, or `null` for other formats and GIFs with a single frame
         * @throws IOException if the file cannot be read, is damaged or is larger than [MAX_FILE_BYTES]
         */
        fun openIfAnimated(
            context: Context,
            uri: Uri,
        ): AnimatedGif? {
            val stream = context.contentResolver.openInputStream(uri) ?: throw IOException("InputStream for given input Uri is null")
            val data = stream.use { read(it) } ?: return null
            val decoder = GifDecoder(data)
            val first = decoder.nextFrame() ?: return null
            val second = decoder.nextFrame() ?: return null
            return AnimatedGif(decoder, ArrayDeque(listOf(first, second)))
        }

        /** Reads the whole file, or returns `null` after the signature if it is not a GIF. */
        private fun read(stream: InputStream): ByteArray? {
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
                if (result.size() > MAX_FILE_BYTES) throw IOException("Animated GIF is larger than $MAX_FILE_BYTES bytes")
            }
            return if (checked) result.toByteArray() else null
        }
    }
}
