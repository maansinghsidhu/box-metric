package com.northfield.boxmetric.ui

import android.app.Activity
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CameraEnhance
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.boxmetric.R
import com.northfield.boxmetric.data.billing.ProPlanType
import com.northfield.boxmetric.domain.model.UnitSystem
import com.northfield.boxmetric.ui.screens.BatchAndAiScreen
import com.northfield.boxmetric.ui.screens.CalibrateHudScreen
import com.northfield.boxmetric.ui.screens.LogbookAndSettingsScreen
import com.northfield.boxmetric.ui.screens.ProSubscriptionCard
import com.northfield.boxmetric.ui.screens.RatesAndCutdownScreen

@OptIn(ExperimentalComposeUiApi::class, ExperimentalMaterial3Api::class)
@Composable
fun BoxMetricWorkbenchApp(
    state: WorkbenchUiState,
    viewModel: MainViewModel,
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.statusBanner) {
        val msg = state.statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.onAction(WorkbenchAction.DismissBanner)
        }
    }

    if (state.showPaywallSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { viewModel.onAction(WorkbenchAction.SetPaywallVisible(false)) },
            sheetState = sheetState,
            modifier = Modifier.semantics { testTagsAsResourceId = true },
        ) {
            Column(
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                ProSubscriptionCard(
                    state = state,
                    onToggleProPreview = { viewModel.onAction(WorkbenchAction.SetProPreview(it)) },
                    onLaunchPlan = { act: Activity, plan: ProPlanType ->
                        viewModel.onAction(WorkbenchAction.LaunchPlan(act, plan))
                    },
                    onRestorePurchases = { viewModel.onAction(WorkbenchAction.RestorePurchases) },
                )
            }
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .semantics { testTagsAsResourceId = true },
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            WorkbenchTelemetryHeader(
                unitSystem = state.preferences.unitSystem,
                isProActive = state.isProActive,
                onToggleUnit = { viewModel.onAction(WorkbenchAction.ToggleUnitSystem) },
                onOpenPaywall = { viewModel.onAction(WorkbenchAction.SetPaywallVisible(true)) },
            )
        },
        bottomBar = {
            WorkbenchModeRail(
                activeMode = state.activeMode,
                onSelectMode = { viewModel.onAction(WorkbenchAction.SetMode(it)) },
            )
        },
    ) { innerPadding ->
        WorkbenchModeContent(
            state = state,
            onAction = viewModel::onAction,
            context = context,
            innerPadding = innerPadding,
        )
    }
}

@Composable
private fun WorkbenchModeContent(
    state: WorkbenchUiState,
    onAction: (WorkbenchAction) -> Unit,
    context: Context,
    innerPadding: PaddingValues,
) {
    val contentMod = Modifier
        .fillMaxSize()
        .padding(innerPadding)

    when (state.activeMode) {
        WorkbenchMode.CALIBRATE -> CalibrateHudScreen(
            state = state,
            onCardCornerMoved = { idx, pt -> onAction(WorkbenchAction.MoveCardCorner(idx, pt)) },
            onParcelCornerMoved = { idx, pt -> onAction(WorkbenchAction.MoveParcelCorner(idx, pt)) },
            onLoadSample = { onAction(WorkbenchAction.LoadSampleCalibration) },
            onResetReticle = { onAction(WorkbenchAction.ResetReticle) },
            onFreezePhoto = { onAction(WorkbenchAction.SetFrozenPhoto(it)) },
            onPickPhotoUri = { onAction(WorkbenchAction.LoadPhotoUri(it)) },
            onLabelChanged = { onAction(WorkbenchAction.SetParcelLabel(it)) },
            onHeightChangedMm = { onAction(WorkbenchAction.SetHeightMm(it)) },
            onWeightChangedGrams = { onAction(WorkbenchAction.SetActualWeightGrams(it)) },
            onLockAndSave = { onAction(WorkbenchAction.LockAndSaveParcel) },
            modifier = contentMod,
        )

        WorkbenchMode.RATES_CUTDOWN -> RatesAndCutdownScreen(
            state = state,
            onTrimChangedMm = { onAction(WorkbenchAction.SetTrimMm(it)) },
            onUnfoldChanged = { onAction(WorkbenchAction.SetUnfoldProgress(it)) },
            onShareText = { onAction(WorkbenchAction.ShareTextSpec(context)) },
            onExportCsv = { onAction(WorkbenchAction.ExportCsv(context, singleActiveOnly = true)) },
            onExportPdf = { onAction(WorkbenchAction.ExportPdf(context)) },
            modifier = contentMod,
        )

        WorkbenchMode.BATCH_AI -> BatchAndAiScreen(
            state = state,
            onAiNotesChanged = { onAction(WorkbenchAction.SetAiNotes(it)) },
            onAiFragileChanged = { onAction(WorkbenchAction.SetAiFragile(it)) },
            onRunAiPacker = { onAction(WorkbenchAction.RunAiPacker) },
            onApplyAiBox = { onAction(WorkbenchAction.ApplyAiBox(it)) },
            onToggleBatchItem = { onAction(WorkbenchAction.ToggleBatchItem(it)) },
            onAddCustomCarrier = { n, d, r -> onAction(WorkbenchAction.AddCustomCarrier(n, d, r)) },
            onDeleteCustomCarrier = { onAction(WorkbenchAction.DeleteCustomCarrier(it)) },
            onOpenPaywall = { onAction(WorkbenchAction.SetPaywallVisible(true)) },
            modifier = contentMod,
        )

        WorkbenchMode.LOGBOOK -> LogbookAndSettingsScreen(
            state = state,
            onSearchChanged = { onAction(WorkbenchAction.SetLogbookSearch(it)) },
            onRequestDelete = { onAction(WorkbenchAction.RequestDeleteMeasurement(it)) },
            onConfirmDelete = { onAction(WorkbenchAction.ConfirmDeleteMeasurement) },
            onExportAllCsv = { onAction(WorkbenchAction.ExportCsv(context, singleActiveOnly = false)) },
            onExportBackupJson = { onAction(WorkbenchAction.ExportJsonBackup(context)) },
            onImportBackupUri = { onAction(WorkbenchAction.ImportJsonBackup(it)) },
            onToggleUnitSystem = { onAction(WorkbenchAction.ToggleUnitSystem) },
            onToggleDynamicColor = { onAction(WorkbenchAction.SetDynamicColor(it)) },
            onToggleProPreview = { onAction(WorkbenchAction.SetProPreview(it)) },
            onLaunchPlan = { act, plan -> onAction(WorkbenchAction.LaunchPlan(act, plan)) },
            onRestorePurchases = { onAction(WorkbenchAction.RestorePurchases) },
            onSignInGoogle = {
                val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
                val webClientId = if (resId != 0) context.getString(resId) else ""
                onAction(WorkbenchAction.SignInGoogle(context, webClientId))
            },
            onSignOutGoogle = { onAction(WorkbenchAction.SignOutCloud) },
            onSyncNow = { onAction(WorkbenchAction.SyncNowToCloud) },
            modifier = contentMod,
        )
    }
}

@Composable
private fun WorkbenchTelemetryHeader(
    unitSystem: UnitSystem,
    isProActive: Boolean,
    onToggleUnit: () -> Unit,
    onOpenPaywall: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.subtitle_hud_workbench),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilledTonalButton(
                    onClick = onToggleUnit,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_header_unit_toggle"),
                ) {
                    Text(if (unitSystem == UnitSystem.IMPERIAL_IN_LB) "IN / LB" else "CM / KG")
                }
                Surface(
                    onClick = onOpenPaywall,
                    color = if (isProActive) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_header_pro_badge"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (isProActive) "PRO" else "GO PRO",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isProActive) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            },
                        )
                        Spacer(Modifier.width(2.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkbenchModeRail(
    activeMode: WorkbenchMode,
    onSelectMode: (WorkbenchMode) -> Unit,
) {
    NavigationBar {
        NavigationBarItem(
            selected = activeMode == WorkbenchMode.CALIBRATE,
            onClick = { onSelectMode(WorkbenchMode.CALIBRATE) },
            icon = { Icon(Icons.Default.CameraEnhance, contentDescription = null) },
            label = {
                Text(stringResource(R.string.nav_calibrate), maxLines = 1, overflow = TextOverflow.Ellipsis)
            },
            modifier = Modifier.testTag("nav_calibrate"),
        )
        NavigationBarItem(
            selected = activeMode == WorkbenchMode.RATES_CUTDOWN,
            onClick = { onSelectMode(WorkbenchMode.RATES_CUTDOWN) },
            icon = { Icon(Icons.Default.ViewInAr, contentDescription = null) },
            label = {
                Text(stringResource(R.string.nav_cutdown), maxLines = 1, overflow = TextOverflow.Ellipsis)
            },
            modifier = Modifier.testTag("nav_cutdown"),
        )
        NavigationBarItem(
            selected = activeMode == WorkbenchMode.BATCH_AI,
            onClick = { onSelectMode(WorkbenchMode.BATCH_AI) },
            icon = { Icon(Icons.Default.Calculate, contentDescription = null) },
            label = {
                Text(stringResource(R.string.nav_batch_ai), maxLines = 1, overflow = TextOverflow.Ellipsis)
            },
            modifier = Modifier.testTag("nav_batch_ai"),
        )
        NavigationBarItem(
            selected = activeMode == WorkbenchMode.LOGBOOK,
            onClick = { onSelectMode(WorkbenchMode.LOGBOOK) },
            icon = { Icon(Icons.Default.History, contentDescription = null) },
            label = {
                Text(stringResource(R.string.nav_logbook), maxLines = 1, overflow = TextOverflow.Ellipsis)
            },
            modifier = Modifier.testTag("nav_logbook"),
        )
    }
}
