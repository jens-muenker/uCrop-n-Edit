package com.yalantis.ucrop.model

import android.graphics.Bitmap.CompressFormat
import android.net.Uri
import com.yalantis.ucrop.filter.FilterState
import com.yalantis.ucrop.options.GifSettings

/**
 * Parameters for saving the cropped image.
 *
 * @property maxResultImageSizeX maximum width of the result, 0 for unlimited
 * @property maxResultImageSizeY maximum height of the result, 0 for unlimited
 * @property compressFormat file format of the result
 * @property compressQuality quality from 0 to 100 (no effect for PNG)
 * @property inputUri source of the image (the local working copy after copying)
 * @property outputUri destination of the result
 * @property exifInfo orientation data of the source
 * @property filters brightness, contrast, saturation and sharpness
 * @property gif handling of animated GIFs, which ignore format and quality when they are kept
 */
internal class CropParameters(
    val maxResultImageSizeX: Int,
    val maxResultImageSizeY: Int,
    val compressFormat: CompressFormat,
    val compressQuality: Int,
    val inputUri: Uri,
    val outputUri: Uri,
    val exifInfo: ExifInfo,
    val filters: FilterState,
    val gif: GifSettings = GifSettings(),
)
