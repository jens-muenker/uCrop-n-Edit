package com.yalantis.ucrop

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import com.yalantis.ucrop.model.CropParameters
import com.yalantis.ucrop.model.ExifInfo
import com.yalantis.ucrop.model.ImageState
import com.yalantis.ucrop.task.CropResult
import com.yalantis.ucrop.task.ImageCropper
import com.yalantis.ucrop.task.ImageSource
import com.yalantis.ucrop.task.LoadedImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/**
 * Sets `Dispatchers.Main` to a test dispatcher for the duration of a test so that `viewModelScope` runs
 * with virtual time in tests.
 *
 * @property dispatcher the test dispatcher
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    val dispatcher: TestDispatcher = StandardTestDispatcher(),
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(dispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}

/** Creates a single color test image with a bright square in the middle. */
internal fun testBitmap(
    width: Int,
    height: Int,
): Bitmap {
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    canvas.drawColor(Color.DKGRAY)
    canvas.drawRect(width / 4f, height / 4f, width * 3 / 4f, height * 3 / 4f, Paint().apply { color = Color.WHITE })
    return bitmap
}

/** Fake for loading: returns a test image or throws an error. */
internal class FakeImageSource(
    private val width: Int = 400,
    private val height: Int = 200,
    private val failure: Throwable? = null,
) : ImageSource {
    var loadCount = 0
        private set

    override suspend fun load(
        input: Uri,
        output: Uri,
        maxSize: Int,
    ): LoadedImage {
        loadCount++
        failure?.let { throw it }
        return LoadedImage(testBitmap(width, height), ExifInfo(0, 0, 1), input, output)
    }
}

/** Fake for cropping: remembers the calls or throws an error. */
internal class FakeImageCropper(
    private val failure: Throwable? = null,
) : ImageCropper {
    var lastState: ImageState? = null
        private set
    var lastParameters: CropParameters? = null
        private set

    override suspend fun crop(
        viewBitmap: Bitmap,
        state: ImageState,
        parameters: CropParameters,
    ): CropResult {
        lastState = state
        lastParameters = parameters
        failure?.let { throw it }
        return CropResult(parameters.outputUri, 1, 2, 30, 40)
    }
}
