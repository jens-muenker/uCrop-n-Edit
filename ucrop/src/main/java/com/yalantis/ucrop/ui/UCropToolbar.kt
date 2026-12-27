package com.yalantis.ucrop.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yalantis.ucrop.R
import com.yalantis.ucrop.options.TitleAlignment
import com.yalantis.ucrop.options.UCropOptions

/**
 * Top bar with cancel, title and confirm. While loading and cropping it shows a progress indicator
 * instead of "confirm".
 *
 * @param options settings (title, icons)
 * @param busy `true` while loading or cropping
 * @param onCancel cancel selected
 * @param onCrop confirm selected
 * @param modifier modifier of the element
 */
@Composable
internal fun UCropToolbar(
    options: UCropOptions,
    busy: Boolean,
    onCancel: () -> Unit,
    onCrop: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = rememberPalette(options)
    val widget = palette.onToolbar
    val title = options.toolbarTitle ?: stringResource(R.string.ucrop_label_edit_photo)
    val insets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
    Box(modifier.fillMaxWidth().background(palette.toolbar).windowInsetsPadding(insets)) {
        Row(
            Modifier.fillMaxWidth().height(56.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                Modifier.size(48.dp).semantics { role = Role.Button }.clickable(onClick = onCancel),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(options.cancelDrawableRes.takeIf { it != 0 } ?: R.drawable.ucrop_ic_cross), stringResource(android.R.string.cancel), tint = widget)
            }
            Text(
                title,
                Modifier.weight(1f).padding(horizontal = 8.dp),
                color = widget,
                fontSize = options.toolbarTitleSizeSp.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign =
                    when (options.toolbarTitleAlignment) {
                        TitleAlignment.Start -> TextAlign.Start
                        TitleAlignment.Center -> TextAlign.Center
                        TitleAlignment.End -> TextAlign.End
                    },
            )
            Box(
                Modifier.size(48.dp).semantics { role = Role.Button }.clickable(enabled = !busy, onClick = onCrop),
                contentAlignment = Alignment.Center,
            ) {
                if (busy) {
                    CircularProgressIndicator(Modifier.size(24.dp), color = widget, strokeWidth = 2.dp)
                } else {
                    Icon(painterResource(options.cropDrawableRes.takeIf { it != 0 } ?: R.drawable.ucrop_ic_done), stringResource(R.string.ucrop_menu_crop), tint = widget)
                }
            }
        }
    }
}

@Preview
@Composable
private fun UCropToolbarPreview() {
    UCropToolbar(UCropOptions(null, null), busy = false, onCancel = {}, onCrop = {})
}
