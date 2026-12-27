package com.yalantis.ucrop.task

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.util.Log
import com.yalantis.ucrop.UCropHttpClientStore
import com.yalantis.ucrop.model.ExifInfo
import com.yalantis.ucrop.util.BitmapLoadUtils
import com.yalantis.ucrop.util.ExifUtils
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.Request
import okio.sink
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStream
import kotlin.coroutines.coroutineContext

/**
 * Loads an image as a [Bitmap].
 *
 * Sources with `content` or `http(s)` scheme are first copied into the destination file and then read from
 * this local copy. `inSampleSize` depends on the requested size and is doubled when memory runs out while
 * decoding or while applying an existing EXIF orientation.
 *
 * @property context context for the ContentResolver
 * @property ioDispatcher dispatcher for I/O, replaceable in tests
 * @property transform applies the EXIF orientation, replaceable in tests
 */
internal class BitmapLoader(
    private val context: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val transform: (Bitmap, Matrix) -> Bitmap = BitmapLoadUtils::transformBitmap,
) : ImageSource {
    override suspend fun load(
        input: Uri,
        output: Uri,
        maxSize: Int,
    ): LoadedImage =
        withContext(ioDispatcher) {
            val workingUri = prepareInput(input, output)
            val options =
                BitmapFactory.Options().apply {
                    BitmapLoadUtils.decodeDimensions(context, workingUri, this)
                    inSampleSize = BitmapLoadUtils.calculateInSampleSize(this, maxSize, maxSize)
                    inJustDecodeBounds = false
                }

            val exifOrientation = ExifUtils.readOrientation(context, workingUri)
            val exifDegrees = BitmapLoadUtils.exifToDegrees(exifOrientation)
            val exifTranslation = BitmapLoadUtils.exifToTranslation(exifOrientation)
            val matrix =
                Matrix().apply {
                    if (exifDegrees != 0) preRotate(exifDegrees.toFloat())
                    if (exifTranslation != 1) postScale(exifTranslation.toFloat(), 1f)
                }
            val oriented = decodeUpright(workingUri, options, matrix)
            LoadedImage(oriented, ExifInfo(exifOrientation, exifDegrees, exifTranslation), workingUri, output)
        }

    /** Decodes and orients the picture, halving its size until it fits into the memory. */
    private suspend fun decodeUpright(
        uri: Uri,
        options: BitmapFactory.Options,
        matrix: Matrix,
    ): Bitmap {
        while (true) {
            coroutineContext.ensureActive()
            var decoded: Bitmap? = null
            try {
                decoded = decode(uri, options)
                if (decoded.byteCount <= MAX_BITMAP_BYTES) return transform(decoded, matrix)
                decoded.recycle()
            } catch (error: OutOfMemoryError) {
                decoded?.recycle()
                if (options.inSampleSize >= MAX_SAMPLE_SIZE) throw error
                Log.e(TAG, "Not enough memory, decoding a smaller picture", error)
            }
            options.inSampleSize *= 2
        }
    }

    private fun decode(
        uri: Uri,
        options: BitmapFactory.Options,
    ): Bitmap {
        val decoded =
            try {
                context.contentResolver.openInputStream(uri).use { BitmapFactory.decodeStream(it, null, options) }
            } catch (e: IOException) {
                throw IllegalArgumentException("Bitmap could not be decoded from the Uri: [$uri]", e)
            }
        require(options.outWidth != -1 && options.outHeight != -1) { "Bounds for bitmap could not be retrieved from the Uri: [$uri]" }
        return requireNotNull(decoded) { "Bitmap could not be decoded from the Uri: [$uri]" }
    }

    /**
     * Provides a local file and returns its Uri.
     *
     * @param input the original source
     * @param output the destination, used as the working copy for copied sources
     */
    private fun prepareInput(
        input: Uri,
        output: Uri,
    ): Uri =
        when (input.scheme) {
            "http", "https" -> {
                download(input, output)
                output
            }
            "content" -> {
                copy(input, output)
                output
            }
            "file" -> input
            else -> throw IllegalArgumentException("Invalid Uri scheme ${input.scheme}")
        }

    private fun copy(
        input: Uri,
        output: Uri,
    ) {
        val source = context.contentResolver.openInputStream(input) ?: throw NullPointerException("InputStream for given input Uri is null")
        source.use { stream ->
            openOutput(output).use { sink -> stream.copyTo(sink) }
        }
    }

    private fun download(
        input: Uri,
        output: Uri,
    ) {
        val client = checkNotNull(UCropHttpClientStore.INSTANCE.client) { "HTTP client is not available" }
        val request = Request.Builder().url(input.toString()).build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("Failed to download file from the Uri: [$input] (HTTP ${response.code})")
            val body = response.body.source()
            openOutput(output).use { sink -> body.readAll(sink.sink()) }
        }
    }

    private fun openOutput(output: Uri): OutputStream =
        if (output.scheme == "content") {
            context.contentResolver.openOutputStream(output) ?: throw NullPointerException("OutputStream for given output Uri is null")
        } else {
            FileOutputStream(File(requireNotNull(output.path) { "Output Uri has no path" }))
        }

    companion object {
        private const val TAG = "BitmapLoader"
        private const val MAX_BITMAP_BYTES = 100 * 1024 * 1024
        private const val MAX_SAMPLE_SIZE = 64
    }
}
