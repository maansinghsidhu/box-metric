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
import androidx.compose.foundation.shape.RoundedCornerShape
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
            viewModel.dismissBanner()
        }
    }

    if (state.showPaywallSheet) {
        ModalBottomSheet(onDismissRequest = { viewModel.setShowPaywallSheet(false) }) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                ProSubscriptionCard(
                    state = state,
                    onToggleProPreview = viewModel::setDebugProPreviewEnabled,
                    onLaunchPlan = { act: Activity, plan: ProPlanType ->
                        viewModel.launchProPurchase(act, plan)
                    },
                    onRestorePurchases = viewModel::restorePurchases,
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
                onToggleUnit = viewModel::toggleUnitSystem,
                onOpenPaywall = { viewModel.setShowPaywallSheet(true) },
            )
        },
        bottomBar = {
            WorkbenchModeRail(
                activeMode = state.activeMode,
                onSelectMode = viewModel::setWorkbenchMode,
            )
        },
    ) { innerPadding ->
        WorkbenchModeContent(
            state = state,
            viewModel = viewModel,
            context = context,
            innerPadding = innerPadding,
        )
    }
}

@Composable
private fun WorkbenchModeContent(
    state: WorkbenchUiState,
    viewModel: MainViewModel,
    context: Context,
    innerPadding: PaddingValues,
) {
    val contentMod = Modifier
        .fillMaxSize()
        .padding(innerPadding)

    when (state.activeMode) {
        WorkbenchMode.CALIBRATE -> CalibrateHudScreen(
            state = state,
            onCardCornerMoved = viewModel::updateCardCorner,
            onParcelCornerMoved = viewModel::updateParcelCorner,
            onLoadSample = viewModel::loadSampleParcelCalibration,
            onResetReticle = viewModel::resetCalibrationReticle,
            onFreezePhoto = viewModel::setFrozenPhoto,
            onPickPhotoUri = viewModel::loadPhotoFromUri,
            onLabelChanged = viewModel::setParcelLabel,
            onHeightChangedMm = viewModel::setHeightMm,
            onWeightChangedGrams = viewModel::setActualWeightGrams,
            onLockAndSave = viewModel::lockAndSaveCurrentParcel,
            modifier = contentMod,
        )

        WorkbenchMode.RATES_CUTDOWN -> RatesAndCutdownScreen(
            state = state,
            onTrimChangedMm = viewModel::setTrimMm,
            onUnfoldChanged = viewModel::setUnfoldProgress,
            onShareText = { viewModel.shareSingleTextQuote(context) },
            onExportCsv = { viewModel.exportCsvAndShare(context, singleActiveOnly = true) },
            onExportPdf = { viewModel.exportPdfPackingSlip(context) },
            modifier = contentMod,
        )

        WorkbenchMode.BATCH_AI -> BatchAndAiScreen(
            state = state,
            onAiNotesChanged = viewModel::setAiItemNotes,
            onAiFragileChanged = viewModel::setAiFragileFlag,
            onRunAiPacker = viewModel::runAiPacker,
            onApplyAiBox = viewModel::applyAiRecommendationToWorkbench,
            onToggleBatchItem = viewModel::toggleBatchItem,
            onAddCustomCarrier = viewModel::addCustomCarrier,
            onDeleteCustomCarrier = viewModel::deleteCustomCarrier,
            onOpenPaywall = { viewModel.setShowPaywallSheet(true) },
            modifier = contentMod,
        )

        WorkbenchMode.LOGBOOK -> LogbookAndSettingsScreen(
            state = state,
            onSearchChanged = viewModel::setLogbookSearchQuery,
            onRequestDelete = viewModel::requestDeleteMeasurement,
            onConfirmDelete = viewModel::confirmDeleteMeasurement,
            onExportAllCsv = { viewModel.exportCsvAndShare(context, singleActiveOnly = false) },
            onExportBackupJson = { viewModel.exportBackupJson(context) },
            onImportBackupUri = viewModel::importBackupJson,
            onToggleUnitSystem = viewModel::toggleUnitSystem,
            onToggleDynamicColor = viewModel::setDynamicColorEnabled,
            onToggleProPreview = viewModel::setDebugProPreviewEnabled,
            onLaunchPlan = viewModel::launchProPurchase,
            onRestorePurchases = viewModel::restorePurchases,
            onSignInGoogle = {
                val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
                val webClientId = if (resId != 0) context.getString(resId) else ""
                viewModel.signInWithGoogle(context, webClientId)
            },
            onSignOutGoogle = viewModel::signOutCloud,
            onSyncNow = viewModel::syncNowToCloud,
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
            Column {
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge)
                Text(
                    text = stringResource(R.string.subtitle_hud_workbench),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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
            label = { Text(stringResource(R.string.nav_calibrate)) },
            modifier = Modifier.testTag("nav_calibrate"),
        )
        NavigationBarItem(
            selected = activeMode == WorkbenchMode.RATES_CUTDOWN,
            onClick = { onSelectMode(WorkbenchMode.RATES_CUTDOWN) },
            icon = { Icon(Icons.Default.ViewInAr, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_cutdown)) },
            modifier = Modifier.testTag("nav_cutdown"),
        )
        NavigationBarItem(
            selected = activeMode == WorkbenchMode.BATCH_AI,
            onClick = { onSelectMode(WorkbenchMode.BATCH_AI) },
            icon = { Icon(Icons.Default.Calculate, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_batch_ai)) },
            modifier = Modifier.testTag("nav_batch_ai"),
        )
        NavigationBarItem(
            selected = activeMode == WorkbenchMode.LOGBOOK,
            onClick = { onSelectMode(WorkbenchMode.LOGBOOK) },
            icon = { Icon(Icons.Default.History, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_logbook)) },
            modifier = Modifier.testTag("nav_logbook"),
        )
    }
}
