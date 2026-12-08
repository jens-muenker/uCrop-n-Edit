package com.yalantis.ucrop.sample

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

/**
 * Settings page of the sample app.
 *
 * @param settings current settings
 * @param onSettingsChange reports changed settings
 * @param onPickAndCrop pick an image from the gallery and crop it
 * @param onCropRandom crop a random image from the internet
 * @param modifier modifier of the element
 */
@Composable
fun SampleScreen(
    settings: SampleSettings,
    onSettingsChange: (SampleSettings) -> Unit,
    onPickAndCrop: () -> Unit,
    onCropRandom: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onPickAndCrop, Modifier.weight(1f)) { Text(stringResource(R.string.button_pick_amp_crop)) }
            Button(onCropRandom, Modifier.weight(1f)) { Text(stringResource(R.string.button_crop_random_image)) }
        }

        Section(stringResource(R.string.label_aspect_ratio)) {
            RatioMode.entries.forEach { mode ->
                Choice(mode.name, settings.ratioMode == mode) { onSettingsChange(settings.copy(ratioMode = mode)) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(settings.ratioX, { onSettingsChange(settings.copy(ratioX = it, ratioMode = RatioMode.Custom)) }, Modifier.weight(1f), label = { Text("X") }, singleLine = true)
                OutlinedTextField(settings.ratioY, { onSettingsChange(settings.copy(ratioY = it, ratioMode = RatioMode.Custom)) }, Modifier.weight(1f), label = { Text("Y") }, singleLine = true)
            }
        }

        Section(stringResource(R.string.label_max_cropped_image_size)) {
            Check(stringResource(R.string.label_resize_image_to_max_size), settings.resizeToMaxSize) { onSettingsChange(settings.copy(resizeToMaxSize = it)) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(settings.maxWidth, { onSettingsChange(settings.copy(maxWidth = it)) }, Modifier.weight(1f), label = { Text(stringResource(R.string.label_width)) }, singleLine = true)
                OutlinedTextField(settings.maxHeight, { onSettingsChange(settings.copy(maxHeight = it)) }, Modifier.weight(1f), label = { Text(stringResource(R.string.label_height)) }, singleLine = true)
            }
        }

        Section(stringResource(R.string.label_compression_settings)) {
            Choice("JPEG", settings.format == Bitmap.CompressFormat.JPEG) { onSettingsChange(settings.copy(format = Bitmap.CompressFormat.JPEG)) }
            Choice("PNG", settings.format == Bitmap.CompressFormat.PNG) { onSettingsChange(settings.copy(format = Bitmap.CompressFormat.PNG)) }
            Text(stringResource(R.string.format_quality_d, settings.quality))
            Slider(
                value = settings.quality.toFloat(),
                onValueChange = { onSettingsChange(settings.copy(quality = it.toInt())) },
                valueRange = 0f..100f,
                enabled = settings.format == Bitmap.CompressFormat.JPEG,
            )
        }

        Section(stringResource(R.string.label_gif)) {
            GifSettingsFields(settings, onSettingsChange)
        }

        Section(stringResource(R.string.label_ui)) {
            Check(stringResource(R.string.label_hide_bottom_ui_controls), settings.hideBottomControls) { onSettingsChange(settings.copy(hideBottomControls = it)) }
            Check(stringResource(R.string.label_freestyle_crop), settings.freestyle) { onSettingsChange(settings.copy(freestyle = it)) }
            Check(stringResource(R.string.label_rotation), settings.rotation) { onSettingsChange(settings.copy(rotation = it)) }
            Check(stringResource(R.string.label_rotation_wheel), settings.rotationWheel) { onSettingsChange(settings.copy(rotationWheel = it)) }
            Check(stringResource(R.string.label_quarter_turn_button), settings.quarterTurnButton) { onSettingsChange(settings.copy(quarterTurnButton = it)) }
            Check(stringResource(R.string.label_rotation_reset), settings.rotationReset) { onSettingsChange(settings.copy(rotationReset = it)) }
            Check(stringResource(R.string.label_rotation_gesture), settings.rotationGesture) { onSettingsChange(settings.copy(rotationGesture = it)) }
            Check(stringResource(R.string.label_scale), settings.scale) { onSettingsChange(settings.copy(scale = it)) }
            Check(stringResource(R.string.label_scale_gesture), settings.scaleGesture) { onSettingsChange(settings.copy(scaleGesture = it)) }
            Check(stringResource(R.string.label_double_tap_zoom), settings.doubleTapZoom) { onSettingsChange(settings.copy(doubleTapZoom = it)) }
            Check(stringResource(R.string.label_brightness), settings.brightness) { onSettingsChange(settings.copy(brightness = it)) }
            Check(stringResource(R.string.label_contrast), settings.contrast) { onSettingsChange(settings.copy(contrast = it)) }
            Check(stringResource(R.string.label_saturation), settings.saturation) { onSettingsChange(settings.copy(saturation = it)) }
            Check(stringResource(R.string.label_sharpness), settings.sharpness) { onSettingsChange(settings.copy(sharpness = it)) }
            OutlinedTextField(settings.titleSize, { onSettingsChange(settings.copy(titleSize = it)) }, label = { Text(stringResource(R.string.label_size)) }, singleLine = true)
            Text(stringResource(R.string.label_ui_titlebar_text_gravity))
            TitleGravity.entries.forEach { gravity ->
                Choice(gravity.name, settings.titleGravity == gravity) { onSettingsChange(settings.copy(titleGravity = gravity)) }
            }
        }
    }
}

/** Settings for animated GIFs. */
@Composable
private fun GifSettingsFields(
    settings: SampleSettings,
    onSettingsChange: (SampleSettings) -> Unit,
) {
    Check(stringResource(R.string.label_keep_gif_animation), settings.keepGifAnimation) { onSettingsChange(settings.copy(keepGifAnimation = it)) }
    Check(stringResource(R.string.label_gif_preview), settings.gifPreview) { onSettingsChange(settings.copy(gifPreview = it)) }
    Check(stringResource(R.string.label_gif_dithering), settings.gifDithering) { onSettingsChange(settings.copy(gifDithering = it)) }
    Check(stringResource(R.string.label_gif_save_first_frame), settings.gifSaveFirstFrame) { onSettingsChange(settings.copy(gifSaveFirstFrame = it)) }
    NumberField(R.string.label_gif_speed, settings.gifSpeed) { onSettingsChange(settings.copy(gifSpeed = it)) }
    NumberField(R.string.label_gif_frame_step, settings.gifFrameStep) { onSettingsChange(settings.copy(gifFrameStep = it)) }
    NumberField(R.string.label_gif_max_colors, settings.gifMaxColors) { onSettingsChange(settings.copy(gifMaxColors = it)) }
    NumberField(R.string.label_gif_alpha_threshold, settings.gifAlphaThreshold) { onSettingsChange(settings.copy(gifAlphaThreshold = it)) }
    NumberField(R.string.label_gif_loop_count, settings.gifLoopCount) { onSettingsChange(settings.copy(gifLoopCount = it)) }
    NumberField(R.string.label_gif_max_file_mb, settings.gifMaxFileMb) { onSettingsChange(settings.copy(gifMaxFileMb = it)) }
    NumberField(R.string.label_gif_max_megapixels, settings.gifMaxMegapixels) { onSettingsChange(settings.copy(gifMaxMegapixels = it)) }
    NumberField(R.string.label_gif_preview_mb, settings.gifPreviewMb) { onSettingsChange(settings.copy(gifPreviewMb = it)) }
}

/** Text field for an optional number. */
@Composable
private fun NumberField(
    label: Int,
    value: String,
    onChange: (String) -> Unit,
) {
    OutlinedTextField(value, onChange, Modifier.fillMaxWidth(), label = { Text(stringResource(label)) }, singleLine = true)
}

@Composable
private fun Section(
    title: String,
    content: @Composable () -> Unit,
) {
    Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
    content()
}

@Composable
private fun Choice(
    label: String,
    selected: Boolean,
    onSelect: () -> Unit,
) {
    Row(Modifier.fillMaxWidth().selectable(selected, onClick = onSelect, role = Role.RadioButton), verticalAlignment = Alignment.CenterVertically) {
        RadioButton(selected, onClick = null)
        Text(label, Modifier.padding(start = 8.dp))
    }
}

@Composable
private fun Check(
    label: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
) {
    Row(Modifier.fillMaxWidth().selectable(checked, onClick = { onChange(!checked) }, role = Role.Checkbox), verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked, onCheckedChange = null)
        Text(label, Modifier.padding(start = 8.dp))
    }
}
