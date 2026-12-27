package com.yalantis.ucrop.sample

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Shows the cropped image and can copy it into the download folder.
 */
class ResultActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val uri = intent.data
        setContent {
            MaterialTheme {
                if (uri == null) {
                    Text(stringResource(R.string.toast_unexpected_error), Modifier.windowInsetsPadding(WindowInsets.safeDrawing).padding(16.dp))
                } else {
                    ResultScreen(uri, ::finish) { save(uri) }
                }
            }
        }
    }

    private fun save(uri: Uri) {
        if (uri.scheme != "file") {
            Toast.makeText(this, R.string.toast_unexpected_error, Toast.LENGTH_SHORT).show()
            return
        }
        try {
            copyToDownloads(File(requireNotNull(uri.path)))
            Toast.makeText(this, R.string.notification_image_saved, Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Log.e(TAG, uri.toString(), e)
            Toast.makeText(this, e.message, Toast.LENGTH_SHORT).show()
        }
    }

    private fun copyToDownloads(source: File) {
        val name = "${System.currentTimeMillis()}_${source.name}"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values =
                ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, name)
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
            val target = checkNotNull(contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)) { "Cannot create download entry" }
            contentResolver.openOutputStream(target)?.use { out -> source.inputStream().use { it.copyTo(out) } }
        } else {
            val directory = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            source.copyTo(File(directory, name), overwrite = true)
        }
    }

    companion object {
        private const val TAG = "ResultActivity"

        /**
         * Opens the result view.
         *
         * @param context context for starting
         * @param uri file of the cropped image
         */
        @JvmStatic
        fun startWithUri(
            context: Context,
            uri: Uri,
        ) {
            context.startActivity(Intent(context, ResultActivity::class.java).apply { data = uri })
        }
    }
}

@Composable
private fun ResultScreen(
    uri: Uri,
    onBack: () -> Unit,
    onSave: () -> Unit,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val preview by produceState<Preview?>(null, uri) { value = withContext(Dispatchers.IO) { uri.path?.let(::loadPreview) } }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted -> if (granted) onSave() }
    val needsPermission =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
    Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
        Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onBack) { Text(stringResource(R.string.label_cancel)) }
            Text(
                preview?.let { stringResource(R.string.format_crop_result_d_d, it.width, it.height) } ?: stringResource(R.string.description_cropped_image),
                Modifier.weight(1f),
            )
            TextButton({ if (needsPermission) permission.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE) else onSave() }) {
                Text(stringResource(R.string.menu_download))
            }
        }
        preview?.let {
            Image(it.bitmap.asImageBitmap(), stringResource(R.string.description_cropped_image), Modifier.weight(1f).fillMaxWidth(), contentScale = ContentScale.Fit)
        }
    }
}

/** Edge length that is enough to fill a screen. */
private const val PREVIEW_EDGE = 2048

/** Downsampled picture of the result together with the size of the file. */
private class Preview(
    val bitmap: Bitmap,
    val width: Int,
    val height: Int,
)

private fun loadPreview(path: String): Preview? {
    val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(path, options)
    val width = options.outWidth
    val height = options.outHeight
    options.inJustDecodeBounds = false
    options.inSampleSize = 1
    while (maxOf(width, height) / options.inSampleSize > PREVIEW_EDGE) options.inSampleSize *= 2
    return BitmapFactory.decodeFile(path, options)?.let { Preview(it, width, height) }
}
