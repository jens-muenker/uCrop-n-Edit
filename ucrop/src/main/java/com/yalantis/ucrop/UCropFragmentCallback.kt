package com.yalantis.ucrop

import com.yalantis.ucrop.UCropFragment.UCropResult

public interface UCropFragmentCallback {
    /**
     * Return loader status
     * @param showLoader
     */
    public fun loadingProgress(showLoader: Boolean)

    /**
     * Return cropping result or error
     * @param result
     */
    public fun onCropFinish(result: UCropResult?)
}
