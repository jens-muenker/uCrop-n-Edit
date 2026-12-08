package com.yalantis.ucrop

import android.app.Activity
import android.content.Intent
import com.yalantis.ucrop.options.UCropOptions
import com.yalantis.ucrop.state.UCropOutcome

/**
 * Builds the result intent from the screen's result in the format callers of [UCrop] expect.
 */
internal object UCropResultIntents {
    /**
     * Converts a result.
     *
     * @param outcome success or failure
     * @param extraBundle bundle passed through from callers, returned on success
     * @return result code and intent
     */
    fun from(
        outcome: UCropOutcome,
        extraBundle: android.os.Bundle?,
    ): Pair<Int, Intent> =
        when (outcome) {
            is UCropOutcome.Success -> {
                val intent =
                    Intent()
                        .putExtra(UCrop.EXTRA_OUTPUT_URI, outcome.result.uri)
                        .putExtra(UCrop.EXTRA_OUTPUT_CROP_ASPECT_RATIO, outcome.aspectRatio)
                        .putExtra(UCrop.EXTRA_OUTPUT_IMAGE_WIDTH, outcome.result.width)
                        .putExtra(UCrop.EXTRA_OUTPUT_IMAGE_HEIGHT, outcome.result.height)
                        .putExtra(UCrop.EXTRA_OUTPUT_OFFSET_X, outcome.result.offsetX)
                        .putExtra(UCrop.EXTRA_OUTPUT_OFFSET_Y, outcome.result.offsetY)
                if (extraBundle != null) intent.putExtra(UCropOptions.EXTRA_BUNDLE_KEY, extraBundle)
                Activity.RESULT_OK to intent
            }
            is UCropOutcome.Failure -> UCrop.RESULT_ERROR to Intent().putExtra(UCrop.EXTRA_ERROR, outcome.error)
        }
}
