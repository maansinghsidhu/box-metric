package com.northfield.boxmetric.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ImageCapture
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.northfield.boxmetric.R
import com.northfield.boxmetric.domain.model.CarrierQuote
import com.northfield.boxmetric.domain.model.NormalizedPoint
import com.northfield.boxmetric.domain.model.ParcelDimensionsMm
import com.northfield.boxmetric.domain.model.UnitSystem
import com.northfield.boxmetric.ui.WorkbenchUiState
import com.northfield.boxmetric.ui.camera.CameraHudViewfinder
import com.northfield.boxmetric.ui.camera.captureFrameBitmap
import com.northfield.boxmetric.ui.canvas.HomographyCalibratorCanvas
import com.northfield.boxmetric.ui.theme.BoxMetricMonoMetricStyle
import com.northfield.boxmetric.ui.theme.BrandCaliperTeal
import com.northfield.boxmetric.ui.theme.BrandSafetyOrange
import java.util.Locale

@Composable
fun CalibrateHudScreen(
    state: WorkbenchUiState,
    onCardCornerMoved: (Int, NormalizedPoint) -> Unit,
    onParcelCornerMoved: (Int, NormalizedPoint) -> Unit,
    onLoadSample: () -> Unit,
    onResetReticle: () -> Unit,
    onFreezePhoto: (Bitmap?) -> Unit,
    onPickPhotoUri: (Uri) -> Unit,
    onLabelChanged: (String) -> Unit,
    onHeightChangedMm: (Double) -> Unit,
    onWeightChangedGrams: (Double) -> Unit,
    onLockAndSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dims = state.activeDimensions
    val isMetric = state.preferences.unitSystem == UnitSystem.METRIC_CM_KG
    val lText = formatDim(dims.lengthIn, dims.lengthCm, isMetric)
    val wText = formatDim(dims.widthIn, dims.widthCm, isMetric)
    val hText = formatDim(dims.heightIn, dims.heightCm, isMetric)
    val wtText = if (isMetric) {
        String.format(Locale.US, "%.2f kg", dims.actualWeightKg)
    } else {
        String.format(Locale.US, "%.1f lb", dims.actualWeightLb)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        CalibrateViewportBox(
            state = state,
            lText = lText,
            wText = wText,
            onCardCornerMoved = onCardCornerMoved,
            onParcelCornerMoved = onParcelCornerMoved,
            onResetReticle = onResetReticle,
            onFreezePhoto = onFreezePhoto,
            onPickPhotoUri = onPickPhotoUri,
        )
        CalibrateTelemetryCard(
            state = state,
            dimsText = "$lText × $wText × $hText",
            hText = hText,
            wtText = wtText,
            onLabelChanged = onLabelChanged,
            onHeightChangedMm = onHeightChangedMm,
            onWeightChangedGrams = onWeightChangedGrams,
            onLoadSample = onLoadSample,
            onLockAndSave = onLockAndSave,
        )
    }
}

@Composable
private fun CalibrateViewportBox(
    state: WorkbenchUiState,
    lText: String,
    wText: String,
    onCardCornerMoved: (Int, NormalizedPoint) -> Unit,
    onParcelCornerMoved: (Int, NormalizedPoint) -> Unit,
    onResetReticle: () -> Unit,
    onFreezePhoto: (Bitmap?) -> Unit,
    onPickPhotoUri: (Uri) -> Unit,
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    var cameraUnavailable by remember { mutableStateOf(false) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    val cameraPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted -> hasCameraPermission = granted }
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri -> if (uri != null) onPickPhotoUri(uri) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp)
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
    ) {
        CameraHudViewfinder(
            hasCameraPermission = hasCameraPermission && !cameraUnavailable,
            frozenPhoto = state.frozenPhoto,
            onImageCaptureReady = { imageCapture = it },
            onCameraUnavailable = { cameraUnavailable = true },
            modifier = Modifier.fillMaxSize(),
        )
        HomographyCalibratorCanvas(
            cardCorners = state.cardCorners,
            parcelCorners = state.parcelCorners,
            parcelLengthLabel = lText,
            parcelWidthLabel = wText,
            isGeometryValid = state.calibration.isValid,
            showEngineeringGrid = !hasCameraPermission || cameraUnavailable || state.frozenPhoto == null,
            onCardCornerMoved = onCardCornerMoved,
            onParcelCornerMoved = onParcelCornerMoved,
            modifier = Modifier
                .fillMaxSize()
                .testTag("canvas_homography_calibrator"),
        )
        CalibrationStatusPill(
            isValid = state.calibration.isValid,
            statusReason = state.calibration.statusReason,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp),
        )
        ViewportToolbarOverlay(
            hasCameraPermission = hasCameraPermission,
            isFrozen = state.frozenPhoto != null,
            imageCapture = imageCapture,
            onRequestCamera = { cameraPermLauncher.launch(Manifest.permission.CAMERA) },
            onLive = { onFreezePhoto(null) },
            onSnap = { cap -> captureFrameBitmap(context, cap, onFreezePhoto) { cameraUnavailable = true } },
            onPickPhoto = {
                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onResetReticle = onResetReticle,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(8.dp),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ViewportToolbarOverlay(
    hasCameraPermission: Boolean,
    isFrozen: Boolean,
    imageCapture: ImageCapture?,
    onRequestCamera: () -> Unit,
    onLive: () -> Unit,
    onSnap: (ImageCapture) -> Unit,
    onPickPhoto: () -> Unit,
    onResetReticle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        CameraControlButtons(hasCameraPermission, isFrozen, imageCapture, onRequestCamera, onLive, onSnap)
        FilledTonalButton(
            onClick = onPickPhoto,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("btn_pick_photo"),
        ) {
            Icon(Icons.Default.PhotoLibrary, contentDescription = stringResource(R.string.action_photo))
        }
        FilledTonalButton(
            onClick = onResetReticle,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("btn_reset_reticle"),
        ) {
            Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.action_reset))
        }
    }
}

@Composable
private fun CalibrationStatusPill(
    isValid: Boolean,
    statusReason: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .width(8.dp)
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (isValid) BrandCaliperTeal else BrandSafetyOrange),
            )
            Text(
                text = statusReason,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("txt_calibration_status"),
            )
        }
    }
}

@Composable
private fun CameraControlButtons(
    hasCameraPermission: Boolean,
    isFrozen: Boolean,
    imageCapture: ImageCapture?,
    onRequestPerm: () -> Unit,
    onLive: () -> Unit,
    onSnap: (ImageCapture) -> Unit,
) {
    if (!hasCameraPermission) {
        FilledTonalButton(
            onClick = onRequestPerm,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("btn_grant_camera"),
        ) {
            Icon(Icons.Default.CameraAlt, contentDescription = null)
            Spacer(Modifier.width(4.dp))
            Text(stringResource(R.string.action_camera))
        }
    } else if (isFrozen) {
        FilledTonalButton(
            onClick = onLive,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("btn_live_feed"),
        ) {
            Icon(Icons.Default.CameraAlt, contentDescription = null)
            Spacer(Modifier.width(4.dp))
            Text(stringResource(R.string.action_live))
        }
    } else if (imageCapture != null) {
        FilledTonalButton(
            onClick = { onSnap(imageCapture) },
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("btn_snap_frame"),
        ) {
            Icon(Icons.Default.CameraAlt, contentDescription = null)
            Spacer(Modifier.width(4.dp))
            Text(stringResource(R.string.action_snap))
        }
    }
}

@Composable
private fun CalibrateTelemetryCard(
    state: WorkbenchUiState,
    dimsText: String,
    hText: String,
    wtText: String,
    onLabelChanged: (String) -> Unit,
    onHeightChangedMm: (Double) -> Unit,
    onWeightChangedGrams: (Double) -> Unit,
    onLoadSample: () -> Unit,
    onLockAndSave: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp)),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CalibrateReadoutHeader(dimsText = dimsText, bestQuote = state.carrierQuotes.firstOrNull())
            DepthSliderRow(
                label = stringResource(R.string.label_parcel_height),
                valueText = hText,
                value = state.heightMm.toFloat(),
                range = 25f..600f,
                tag = "slider_parcel_height",
                onChanged = { onHeightChangedMm(it.toDouble()) },
            )
            DepthSliderRow(
                label = stringResource(R.string.label_actual_weight),
                valueText = wtText,
                value = (state.actualWeightGrams / ParcelDimensionsMm.GRAMS_PER_LB).toFloat(),
                range = 0.5f..35f,
                tag = "slider_actual_weight",
                onChanged = { onWeightChangedGrams(it.toDouble() * ParcelDimensionsMm.GRAMS_PER_LB) },
            )
            OutlinedTextField(
                value = state.parcelLabel,
                onValueChange = onLabelChanged,
                singleLine = true,
                label = { Text(stringResource(R.string.label_parcel_reference)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_parcel_label"),
            )
            CalibrateActionButtons(onLoadSample = onLoadSample, onLockAndSave = onLockAndSave)
        }
    }
}

@Composable
private fun CalibrateReadoutHeader(dimsText: String, bestQuote: CarrierQuote?) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.label_measured_footprint),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = dimsText,
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.testTag("txt_live_dimensions"),
            )
        }
        bestQuote?.let { best ->
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = best.profile.name,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                )
                Text(
                    text = String.format(
                        Locale.US,
                        "%d lb · $%.2f",
                        best.billableWeightLb,
                        best.estimatedCostUsd,
                    ),
                    style = BoxMetricMonoMetricStyle,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("txt_best_carrier_badge"),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CalibrateActionButtons(onLoadSample: () -> Unit, onLockAndSave: () -> Unit) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedButton(
            onClick = onLoadSample,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("btn_load_sample"),
        ) {
            Icon(Icons.Default.Science, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.action_sample_parcel))
        }
        Button(
            onClick = onLockAndSave,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("btn_lock_parcel"),
        ) {
            Icon(Icons.Default.CheckCircle, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.action_lock_save_parcel))
        }
    }
}

@Composable
private fun DepthSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    tag: String,
    onChanged: (Float) -> Unit,
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Slider(
            value = value,
            onValueChange = onChanged,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
            ),
            modifier = Modifier.testTag(tag),
        )
    }
}

private fun formatDim(inches: Double, cm: Double, isMetric: Boolean): String =
    if (isMetric) String.format(Locale.US, "%.1f cm", cm) else String.format(Locale.US, "%.2f in", inches)
