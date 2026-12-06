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
 * this local copy. `inSampleSize` depends on the requested size and is doubled when memory runs out.
 * An existing EXIF orientation is applied.
 *
 * @property context context for the ContentResolver
 * @property ioDispatcher dispatcher for I/O, replaceable in tests
 */
internal class BitmapLoader(
    private val context: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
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

            var decoded: Bitmap? = null
            var success = false
            while (!success) {
                coroutineContext.ensureActive()
                try {
                    context.contentResolver.openInputStream(workingUri).use { stream ->
                        decoded = BitmapFactory.decodeStream(stream, null, options)
                    }
                    if (options.outWidth == -1 || options.outHeight == -1) {
                        throw IllegalArgumentException("Bounds for bitmap could not be retrieved from the Uri: [$workingUri]")
                    }
                    if (exceedsMemoryBudget(decoded)) {
                        options.inSampleSize *= 2
                        continue
                    }
                    success = true
                } catch (error: OutOfMemoryError) {
                    Log.e(TAG, "decodeBitmap: BitmapFactory.decodeStream: ", error)
                    options.inSampleSize *= 2
                } catch (e: IOException) {
                    throw IllegalArgumentException("Bitmap could not be decoded from the Uri: [$workingUri]", e)
                }
            }
            val bitmap = decoded ?: throw IllegalArgumentException("Bitmap could not be decoded from the Uri: [$workingUri]")

            val exifOrientation = ExifUtils.readOrientation(context, workingUri)
            val exifDegrees = BitmapLoadUtils.exifToDegrees(exifOrientation)
            val exifTranslation = BitmapLoadUtils.exifToTranslation(exifOrientation)
            val matrix =
                Matrix().apply {
                    if (exifDegrees != 0) preRotate(exifDegrees.toFloat())
                    if (exifTranslation != 1) postScale(exifTranslation.toFloat(), 1f)
                }
            val oriented = if (matrix.isIdentity) bitmap else BitmapLoadUtils.transformBitmap(bitmap, matrix)
            LoadedImage(oriented, ExifInfo(exifOrientation, exifDegrees, exifTranslation), workingUri, output)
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

    private fun exceedsMemoryBudget(bitmap: Bitmap?): Boolean = (bitmap?.byteCount ?: 0) > MAX_BITMAP_BYTES

    companion object {
        private const val TAG = "BitmapLoader"
        private const val MAX_BITMAP_BYTES = 100 * 1024 * 1024
    }
}
