package com.yalantis.ucrop.task

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import androidx.core.graphics.createBitmap
import androidx.core.graphics.scale
import com.yalantis.ucrop.crop.CropMath
import com.yalantis.ucrop.filter.FilterState
import com.yalantis.ucrop.filter.SharpnessFilter
import com.yalantis.ucrop.model.CropParameters
import com.yalantis.ucrop.model.ImageState
import com.yalantis.ucrop.util.BitmapLoadUtils
import com.yalantis.ucrop.util.FileUtils
import com.yalantis.ucrop.util.ExifUtils
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.IOException

/**
 * Cuts out the part of the image enclosed by the frame and saves it.
 *
 * Steps: downscale if a maximum size is set, rotate, cut out, apply filters, save. JPEG results get the
 * EXIF data of the source. If there is nothing to do, the source file is copied unchanged. The passed
 * display bitmap is not recycled because the UI keeps using it.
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

            var working = viewBitmap
            val resizeFactor =
                CropMath.maxSizeResizeFactor(state.cropRect, scaleInSource, parameters.maxResultImageSizeX, parameters.maxResultImageSizeY)
            if (resizeFactor != 1f) {
                working = replace(working, viewBitmap, working.scale((working.width * resizeFactor).toInt(), (working.height * resizeFactor).toInt(), false))
            }
            if (state.currentAngle != 0f) {
                val rotation = Matrix().apply { setRotate(state.currentAngle, working.width / 2f, working.height / 2f) }
                working = replace(working, viewBitmap, Bitmap.createBitmap(working, 0, 0, working.width, working.height, rotation, true))
            }

            val area = CropMath.cropArea(working.width, working.height, state.cropRect, state.currentImageRect)
            val hasMaxSize = parameters.maxResultImageSizeX > 0 && parameters.maxResultImageSizeY > 0
            val shouldCrop =
                CropMath.shouldCrop(area.width, area.height, state.cropRect, state.currentImageRect, state.currentAngle, hasMaxSize, parameters.filters.isActive)

            if (!shouldCrop) {
                FileUtils.copyFile(context, parameters.inputUri, parameters.outputUri)
                return@withContext CropResult(parameters.outputUri, area.offsetX, area.offsetY, area.width, area.height)
            }

            var cropped = Bitmap.createBitmap(working, area.offsetX, area.offsetY, area.width, area.height)
            if (working !== viewBitmap) working.recycle()
            if (parameters.filters.isActive) cropped = applyFilters(cropped, parameters.filters)
            save(cropped, parameters)
            if (parameters.compressFormat == Bitmap.CompressFormat.JPEG) copyExif(parameters, area.width, area.height)
            CropResult(parameters.outputUri, area.offsetX, area.offsetY, area.width, area.height)
        }

    /**
     * Applies sharpness and color filter to a cut-out (sharpness first, as in the preview).
     *
     * @param source the cut-out, gets recycled
     * @param filters the filter values
     * @return a new bitmap with the filters applied
     */
    private fun applyFilters(
        source: Bitmap,
        filters: FilterState,
    ): Bitmap {
        var current = source
        if (filters.sharpness != 0f) {
            val pixels = IntArray(current.width * current.height)
            current.getPixels(pixels, 0, current.width, 0, 0, current.width, current.height)
            val sharpened = SharpnessFilter.apply(pixels, current.width, current.height, filters.sharpness)
            val target = createBitmap(current.width, current.height, Bitmap.Config.ARGB_8888)
            target.setPixels(sharpened, 0, current.width, 0, 0, current.width, current.height)
            current.recycle()
            current = target
        }
        if (filters.hasColorAdjustment) {
            val target = createBitmap(current.width, current.height, Bitmap.Config.ARGB_8888)
            val paint = Paint().apply { colorFilter = ColorMatrixColorFilter(ColorMatrix(filters.toColorMatrix())) }
            Canvas(target).drawBitmap(current, 0f, 0f, paint)
            current.recycle()
            current = target
        }
        return current
    }

    private fun save(
        bitmap: Bitmap,
        parameters: CropParameters,
    ) {
        try {
            val encoded = ByteArrayOutputStream().also { bitmap.compress(parameters.compressFormat, parameters.compressQuality, it) }
            val stream = context.contentResolver.openOutputStream(parameters.outputUri, "wt") ?: throw IOException("OutputStream for given output Uri is null")
            stream.use { it.write(encoded.toByteArray()) }
        } finally {
            bitmap.recycle()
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
}
