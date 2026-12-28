package com.yalantis.ucrop.task

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.net.Uri
import android.util.Log
import androidx.core.graphics.createBitmap
import androidx.core.graphics.scale
import com.yalantis.ucrop.GifOversizeBehavior
import com.yalantis.ucrop.crop.CropArea
import com.yalantis.ucrop.crop.CropMath
import com.yalantis.ucrop.filter.FilterState
import com.yalantis.ucrop.filter.SharpnessFilter
import com.yalantis.ucrop.gif.GifTooLargeException
import com.yalantis.ucrop.model.CropParameters
import com.yalantis.ucrop.model.ImageState
import com.yalantis.ucrop.util.BitmapLoadUtils
import com.yalantis.ucrop.util.FileUtils
import com.yalantis.ucrop.util.ExifUtils
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.io.OutputStream

/**
 * Cuts out the part of the image enclosed by the frame and saves it.
 *
 * Steps: downscale if a maximum size is set, rotate, cut out, apply filters, save. JPEG results get the
 * EXIF data of the source. If there is nothing to do, the source file is copied unchanged. Animated GIFs
 * go through the same steps frame by frame if the caller asked to keep the animation. The passed display
 * bitmap is not recycled because the UI keeps using it.
 *
 * @property context context for the ContentResolver
 * @property ioDispatcher dispatcher for I/O, replaceable in tests
 */
internal class BitmapCropper(
    private val context: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ImageCropper {
    override suspend fun crop(
        viewBitmap: Bitmap,
        state: ImageState,
        parameters: CropParameters,
    ): CropResult =
        withContext(ioDispatcher) {
            require(!viewBitmap.isRecycled) { "ViewBitmap is recycled" }
            require(!state.currentImageRect.isEmpty) { "CurrentImageRect is empty" }

            val bounds = BitmapFactory.Options()
            BitmapLoadUtils.decodeDimensions(context, parameters.inputUri, bounds)
            val sourceToView =
                CropMath.sourceToViewScale(bounds.outWidth, bounds.outHeight, parameters.exifInfo.exifDegrees, viewBitmap.width, viewBitmap.height)
            val scaleInSource = state.currentScale / sourceToView

            val resizeFactor =
                CropMath.maxSizeResizeFactor(state.cropRect, scaleInSource, parameters.maxResultImageSizeX, parameters.maxResultImageSizeY)
            val oriented = orient(viewBitmap, viewBitmap, resizeFactor, state.currentAngle)
            val area = CropMath.cropArea(oriented.width, oriented.height, state.cropRect, state.currentImageRect)
            val hasMaxSize = parameters.maxResultImageSizeX > 0 && parameters.maxResultImageSizeY > 0
            val shouldCrop =
                CropMath.shouldCrop(area.width, area.height, state.cropRect, state.currentImageRect, state.currentAngle, hasMaxSize, parameters.filters.isActive)

            val gif = parameters.gif
            val animation = if (gif.keepAnimation && (shouldCrop || gif.altersAnimation)) openAnimation(parameters) else null
            if (animation == null && !shouldCrop) {
                if (oriented !== viewBitmap) oriented.recycle()
                FileUtils.copyFile(context, parameters.inputUri, parameters.outputUri)
                return@withContext CropResult(parameters.outputUri, area.offsetX, area.offsetY, area.width, area.height)
            }

            if (animation != null) {
                if (oriented !== viewBitmap) oriented.recycle()
                writeThroughTempFile(parameters.outputUri) { target ->
                    animation.transform(target) { frame ->
                        // Frames are brought to the size of the display bitmap, which may be downsampled.
                        val shown = replace(frame, viewBitmap, frame.scale(viewBitmap.width, viewBitmap.height))
                        cut(orient(shown, viewBitmap, resizeFactor, state.currentAngle), viewBitmap, area, parameters.filters)
                    }
                }
            } else {
                save(cut(oriented, viewBitmap, area, parameters.filters), viewBitmap, parameters)
                if (parameters.compressFormat == Bitmap.CompressFormat.JPEG) copyExif(parameters, area.width, area.height)
            }
            CropResult(parameters.outputUri, area.offsetX, area.offsetY, area.width, area.height)
        }

    /** Opens the source as an animation; oversized files become still images if the settings ask for that. */
    private fun openAnimation(parameters: CropParameters): AnimatedGif? =
        try {
            AnimatedGif.openIfAnimated(context, parameters.inputUri, parameters.gif)
        } catch (error: GifTooLargeException) {
            if (parameters.gif.oversizeBehavior == GifOversizeBehavior.FAIL) throw error
            Log.w(TAG, "Saving only the first frame", error)
            null
        }

    /**
     * Downscales and rotates a bitmap.
     *
     * @param source the bitmap, recycled if it is replaced and not [keep]
     * @param keep the display bitmap that must survive
     * @param resizeFactor factor for the maximum result size, 1 for none
     * @param angle rotation in degrees
     * @return the result, possibly [source] itself
     */
    private fun orient(
        source: Bitmap,
        keep: Bitmap,
        resizeFactor: Float,
        angle: Float,
    ): Bitmap {
        var working = source
        if (resizeFactor != 1f) {
            working = replace(working, keep, working.scale((working.width * resizeFactor).toInt(), (working.height * resizeFactor).toInt(), false))
        }
        if (angle != 0f) {
            val rotation = Matrix().apply { setRotate(angle, working.width / 2f, working.height / 2f) }
            working = replace(working, keep, Bitmap.createBitmap(working, 0, 0, working.width, working.height, rotation, true))
        }
        return working
    }

    /**
     * Cuts out the area and applies the filters.
     *
     * @param source the oriented bitmap, recycled if it is replaced and not [keep]
     * @param keep the display bitmap that must survive
     * @param area the part to cut out
     * @param filters the filter values
     * @return the result, which is [keep] itself if nothing had to change
     */
    private fun cut(
        source: Bitmap,
        keep: Bitmap,
        area: CropArea,
        filters: FilterState,
    ): Bitmap {
        val cropped = replace(source, keep, Bitmap.createBitmap(source, area.offsetX, area.offsetY, area.width, area.height))
        return if (filters.isActive) applyFilters(cropped, keep, filters) else cropped
    }

    /**
     * Applies sharpness and color filter to a cut-out (sharpness first, as in the preview).
     *
     * @param source the cut-out, recycled if it is replaced and not [keep]
     * @param keep the display bitmap that must survive
     * @param filters the filter values
     * @return a bitmap with the filters applied
     */
    private fun applyFilters(
        source: Bitmap,
        keep: Bitmap,
        filters: FilterState,
    ): Bitmap {
        var current = source
        if (filters.sharpness != 0f) {
            val pixels = IntArray(current.width * current.height)
            current.getPixels(pixels, 0, current.width, 0, 0, current.width, current.height)
            val sharpened = SharpnessFilter.apply(pixels, current.width, current.height, filters.sharpness)
            val target = createBitmap(current.width, current.height, Bitmap.Config.ARGB_8888)
            target.setPixels(sharpened, 0, current.width, 0, 0, current.width, current.height)
            current = replace(current, keep, target)
        }
        if (filters.hasColorAdjustment) {
            val target = createBitmap(current.width, current.height, Bitmap.Config.ARGB_8888)
            val paint = Paint().apply { colorFilter = ColorMatrixColorFilter(ColorMatrix(filters.toColorMatrix())) }
            Canvas(target).drawBitmap(current, 0f, 0f, paint)
            current = replace(current, keep, target)
        }
        return current
    }

    /** Encodes a bitmap in the configured format and releases it unless it is the display bitmap. */
    private fun save(
        bitmap: Bitmap,
        keep: Bitmap,
        parameters: CropParameters,
    ) {
        try {
            writeThroughTempFile(parameters.outputUri) { target ->
                if (!bitmap.compress(parameters.compressFormat, parameters.compressQuality, target)) {
                    throw IOException("Bitmap could not be encoded")
                }
            }
        } finally {
            if (bitmap !== keep) bitmap.recycle()
        }
    }

    /**
     * Encodes into a temporary file and then replaces the content of the destination. The destination may be
     * the source file and stays intact if encoding fails, and the result never has to fit into the memory.
     */
    private inline fun writeThroughTempFile(
        output: Uri,
        encode: (OutputStream) -> Unit,
    ) {
        val temp = File.createTempFile(TEMP_PREFIX, null, context.cacheDir)
        try {
            temp.outputStream().buffered().use { encode(it) }
            val stream = context.contentResolver.openOutputStream(output, "wt") ?: throw IOException("OutputStream for given output Uri is null")
            stream.use { target -> temp.inputStream().use { it.copyTo(target) } }
        } finally {
            temp.delete()
        }
    }

    private fun copyExif(
        parameters: CropParameters,
        width: Int,
        height: Int,
    ) = ExifUtils.copyExif(context, parameters.inputUri, parameters.outputUri, width, height)

    /** Recycles [old] unless it is the display bitmap [keep], and returns [new]. */
    private fun replace(
        old: Bitmap,
        keep: Bitmap,
        new: Bitmap,
    ): Bitmap {
        if (old !== new && old !== keep) old.recycle()
        return new
    }

    private companion object {
        const val TAG = "BitmapCropper"
        const val TEMP_PREFIX = "ucrop_"
    }
}
