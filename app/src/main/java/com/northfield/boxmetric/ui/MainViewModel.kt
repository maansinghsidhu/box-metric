package com.northfield.boxmetric.ui

import android.app.Activity
import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.northfield.boxmetric.data.ai.GeminiPackerService
import com.northfield.boxmetric.data.billing.BillingUiState
import com.northfield.boxmetric.data.billing.PlayBillingManager
import com.northfield.boxmetric.data.billing.ProPlanType
import com.northfield.boxmetric.data.export.ParcelIoCoordinator
import com.northfield.boxmetric.data.local.BoxMetricDatabase
import com.northfield.boxmetric.data.local.BoxPresetEntity
import com.northfield.boxmetric.data.local.CustomCarrierEntity
import com.northfield.boxmetric.data.local.ParcelMeasurementEntity
import com.northfield.boxmetric.data.local.PreferencesStore
import com.northfield.boxmetric.data.local.UserPreferences
import com.northfield.boxmetric.data.remote.CloudAccountState
import com.northfield.boxmetric.data.remote.CloudSyncRepository
import com.northfield.boxmetric.domain.calc.CarrierDimWeightEngine
import com.northfield.boxmetric.domain.math.PlanarHomographySolver
import com.northfield.boxmetric.domain.model.AiPackRecommendation
import com.northfield.boxmetric.domain.model.BatchParcelSummary
import com.northfield.boxmetric.domain.model.BoxPresetRecord
import com.northfield.boxmetric.domain.model.CarrierDivisorProfile
import com.northfield.boxmetric.domain.model.CarrierQuote
import com.northfield.boxmetric.domain.model.CutdownAnalysis
import com.northfield.boxmetric.domain.model.HomographyCalibrationResult
import com.northfield.boxmetric.domain.model.NormalizedPoint
import com.northfield.boxmetric.domain.model.ParcelDimensionsMm
import com.northfield.boxmetric.domain.model.ParcelMeasurementRecord
import com.northfield.boxmetric.domain.model.UnitSystem
import com.northfield.boxmetric.widget.CarrierRateWidget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class WorkbenchMode {
    CALIBRATE,
    RATES_CUTDOWN,
    BATCH_AI,
    LOGBOOK,
}

sealed interface WorkbenchAction {
    data class SetMode(val mode: WorkbenchMode) : WorkbenchAction
    data class MoveCardCorner(val index: Int, val point: NormalizedPoint) : WorkbenchAction
    data class MoveParcelCorner(val index: Int, val point: NormalizedPoint) : WorkbenchAction
    data object LoadSampleCalibration : WorkbenchAction
    data object ResetReticle : WorkbenchAction
    data class SetFrozenPhoto(val bitmap: Bitmap?) : WorkbenchAction
    data class LoadPhotoUri(val uri: Uri) : WorkbenchAction
    data class SetParcelLabel(val label: String) : WorkbenchAction
    data class SetHeightMm(val mm: Double) : WorkbenchAction
    data class SetActualWeightGrams(val grams: Double) : WorkbenchAction
    data class SetTrimMm(val mm: Double) : WorkbenchAction
    data class SetUnfoldProgress(val progress: Float) : WorkbenchAction
    data object LockAndSaveParcel : WorkbenchAction
    data object ToggleUnitSystem : WorkbenchAction
    data class SetDynamicColor(val enabled: Boolean) : WorkbenchAction
    data class SetProPreview(val enabled: Boolean) : WorkbenchAction
    data class SetPaywallVisible(val visible: Boolean) : WorkbenchAction
    data class LaunchPlan(val activity: Activity, val plan: ProPlanType) : WorkbenchAction
    data object RestorePurchases : WorkbenchAction
    data class SetAiNotes(val notes: String) : WorkbenchAction
    data class SetAiFragile(val fragile: Boolean) : WorkbenchAction
    data object RunAiPacker : WorkbenchAction
    data class ApplyAiBox(val recommendation: AiPackRecommendation) : WorkbenchAction
    data class ToggleBatchItem(val id: String) : WorkbenchAction
    data class AddCustomCarrier(val name: String, val divisor: Double, val ratePerLb: Double) : WorkbenchAction
    data class DeleteCustomCarrier(val id: String) : WorkbenchAction
    data class SetLogbookSearch(val query: String) : WorkbenchAction
    data class RequestDeleteMeasurement(val id: String?) : WorkbenchAction
    data object ConfirmDeleteMeasurement : WorkbenchAction
    data class ShareTextSpec(val context: Context) : WorkbenchAction
    data class ExportCsv(val context: Context, val singleActiveOnly: Boolean) : WorkbenchAction
    data class ExportPdf(val context: Context) : WorkbenchAction
    data class ExportJsonBackup(val context: Context) : WorkbenchAction
    data class ImportJsonBackup(val uri: Uri) : WorkbenchAction
    data class SignInGoogle(val activityContext: Context, val webClientId: String) : WorkbenchAction
    data object SignOutCloud : WorkbenchAction
    data object SyncNowToCloud : WorkbenchAction
    data object DismissBanner : WorkbenchAction
}

data class WorkbenchUiState(
    val activeMode: WorkbenchMode = WorkbenchMode.CALIBRATE,
    val preferences: UserPreferences = UserPreferences(),
    val cardCorners: List<NormalizedPoint> = PlanarHomographySolver.defaultCardCorners,
    val parcelCorners: List<NormalizedPoint> = PlanarHomographySolver.defaultParcelCorners,
    val calibration: HomographyCalibrationResult = PlanarHomographySolver.solveAndMeasure(
        PlanarHomographySolver.defaultCardCorners,
        PlanarHomographySolver.defaultParcelCorners,
    ),
    val parcelLabel: String = "Parcel #101",
    val heightMm: Double = 152.4,
    val actualWeightGrams: Double = 1360.78,
    val trimMm: Double = 38.1,
    val unfoldProgress: Float = 0f,
    val activeDimensions: ParcelDimensionsMm = ParcelDimensionsMm.fromInches(12.0, 9.0, 6.0, 3.0),
    val carrierQuotes: List<CarrierQuote> = emptyList(),
    val cutdownAnalysis: CutdownAnalysis? = null,
    val measurements: List<ParcelMeasurementRecord> = emptyList(),
    val boxPresets: List<BoxPresetRecord> = emptyList(),
    val customCarriers: List<CarrierDivisorProfile> = emptyList(),
    val selectedBatchIds: Set<String> = emptySet(),
    val batchSummaries: List<BatchParcelSummary> = emptyList(),
    val frozenPhoto: Bitmap? = null,
    val aiItemNotes: String = "2 ceramic mugs and kraft paper roll",
    val aiFragileFlag: Boolean = true,
    val aiLoading: Boolean = false,
    val aiRecommendation: AiPackRecommendation? = null,
    val billing: BillingUiState = BillingUiState(),
    val isProActive: Boolean = false,
    val cloudAccount: CloudAccountState = CloudAccountState(),
    val logbookSearchQuery: String = "",
    val showPaywallSheet: Boolean = false,
    val pendingDeleteId: String? = null,
    val statusBanner: String? = null,
)

private data class DraftInputs(
    val activeMode: WorkbenchMode = WorkbenchMode.CALIBRATE,
    val cardCorners: List<NormalizedPoint> = PlanarHomographySolver.defaultCardCorners,
    val parcelCorners: List<NormalizedPoint> = PlanarHomographySolver.defaultParcelCorners,
    val parcelLabel: String = "Parcel #101",
    val heightMm: Double = 152.4,
    val actualWeightGrams: Double = 1360.78,
    val trimMm: Double = 38.1,
    val unfoldProgress: Float = 0f,
    val selectedBatchIds: Set<String> = emptySet(),
    val frozenPhoto: Bitmap? = null,
    val aiItemNotes: String = "2 ceramic mugs and kraft paper roll",
    val aiFragileFlag: Boolean = true,
    val aiLoading: Boolean = false,
    val aiRecommendation: AiPackRecommendation? = null,
    val cloudAccount: CloudAccountState = CloudAccountState(),
    val logbookSearchQuery: String = "",
    val showPaywallSheet: Boolean = false,
    val pendingDeleteId: String? = null,
    val statusBanner: String? = null,
)

private data class PersistedSnapshot(
    val prefs: UserPreferences,
    val measurements: List<ParcelMeasurementRecord>,
    val presets: List<BoxPresetRecord>,
    val customCarriers: List<CarrierDivisorProfile>,
    val billing: BillingUiState,
)

class MainViewModel(
    application: Application,
) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val database = BoxMetricDatabase.getInstance(appContext)
    private val prefsStore = PreferencesStore(appContext)
    private val billingManager = PlayBillingManager(appContext)
    private val aiPackerService = GeminiPackerService(appContext)
    private val cloudSync = CloudSyncRepository(appContext)
    private val ioCoordinator = ParcelIoCoordinator(appContext)
    private val draftState = MutableStateFlow(DraftInputs())

    private val persistedFlow = combine(
        prefsStore.preferencesFlow,
        database.measurementDao().observeAll(),
        database.boxPresetDao().observeAll(),
        database.customCarrierDao().observeAll(),
        billingManager.state,
    ) { prefs, measurements, presets, customCarriers, billing ->
        PersistedSnapshot(
            prefs = prefs,
            measurements = measurements.map { it.toDomain() },
            presets = presets.map { it.toDomain() },
            customCarriers = customCarriers.map { it.toDomain() },
            billing = billing,
        )
    }

    val uiState: StateFlow<WorkbenchUiState> = combine(draftState, persistedFlow) { draft, persisted ->
        assembleWorkbenchUiState(draft, persisted)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WorkbenchUiState(),
    )

    init {
        billingManager.connectAndRefresh()
        draftState.update { it.copy(cloudAccount = cloudSync.currentAccountState()) }
        viewModelScope.launch(Dispatchers.IO) { seedInitialPresets(database) }
    }

    fun onResumeLifecycle() {
        billingManager.onResumeRefresh()
        draftState.update { it.copy(cloudAccount = cloudSync.currentAccountState()) }
    }

    fun onAction(action: WorkbenchAction) {
        val pureUpdate = applyCalibrationDraft(draftState.value, action)
            ?: applyWorkbenchMetaDraft(draftState.value, action)
        if (pureUpdate != null) {
            draftState.value = pureUpdate
            return
        }
        when (action) {
            WorkbenchAction.LockAndSaveParcel -> saveCurrentParcel()
            WorkbenchAction.RunAiPacker -> runAiPacker()
            is WorkbenchAction.ImportJsonBackup -> importBackup(action.uri)
            WorkbenchAction.SyncNowToCloud -> syncToCloud()
            is WorkbenchAction.ExportCsv,
            is WorkbenchAction.ExportPdf,
            is WorkbenchAction.ExportJsonBackup,
            is WorkbenchAction.ShareTextSpec,
            -> handleExportAction(action)
            else -> handleSettingsOrAccountAction(action)
        }
    }

    private fun handleExportAction(action: WorkbenchAction) {
        val state = uiState.value
        when (action) {
            is WorkbenchAction.ShareTextSpec -> ioCoordinator.shareTextSpec(action.context, state)
            is WorkbenchAction.ExportCsv -> {
                val rows = buildCsvRows(state, action.singleActiveOnly)
                if (rows.isEmpty()) {
                    draftState.update { it.copy(statusBanner = "Save a parcel first to export CSV") }
                } else {
                    viewModelScope.launch {
                        ioCoordinator.exportCsv(action.context, rows)
                        draftState.update { it.copy(statusBanner = "CSV exported (${rows.size} rows)") }
                    }
                }
            }
            is WorkbenchAction.ExportPdf -> {
                if (!state.isProActive) {
                    draftState.update { it.copy(showPaywallSheet = true) }
                } else {
                    viewModelScope.launch {
                        ioCoordinator.exportPdfSlip(action.context, state)
                        draftState.update { it.copy(statusBanner = "Branded PDF packing slip generated") }
                    }
                }
            }
            is WorkbenchAction.ExportJsonBackup -> viewModelScope.launch {
                ioCoordinator.exportBackupJson(action.context, state)
                draftState.update { it.copy(statusBanner = "JSON backup ready") }
            }
            else -> Unit
        }
    }

    private fun handleSettingsOrAccountAction(action: WorkbenchAction) {
        when (action) {
            is WorkbenchAction.LoadPhotoUri -> viewModelScope.launch {
                val bmp = ioCoordinator.decodeBitmapFromUri(action.uri)
                draftState.update {
                    it.copy(
                        frozenPhoto = bmp ?: it.frozenPhoto,
                        statusBanner = if (bmp != null) "Photo locked in HUD" else "Could not decode photo",
                    )
                }
            }
            WorkbenchAction.ToggleUnitSystem -> viewModelScope.launch {
                val next = if (uiState.value.preferences.unitSystem == UnitSystem.IMPERIAL_IN_LB) {
                    UnitSystem.METRIC_CM_KG
                } else {
                    UnitSystem.IMPERIAL_IN_LB
                }
                prefsStore.setUnitSystem(next)
            }
            is WorkbenchAction.SetDynamicColor -> viewModelScope.launch {
                prefsStore.setDynamicColorEnabled(action.enabled)
            }
            is WorkbenchAction.SetProPreview -> viewModelScope.launch {
                prefsStore.setDebugProPreviewEnabled(action.enabled)
                draftState.update {
                    it.copy(statusBanner = if (action.enabled) "Pro Preview enabled" else "Free tier active")
                }
            }
            is WorkbenchAction.LaunchPlan -> billingManager.launchPurchase(action.activity, action.plan)
            WorkbenchAction.RestorePurchases -> billingManager.restorePurchases()
            is WorkbenchAction.AddCustomCarrier -> insertCustomCarrier(action)
            is WorkbenchAction.DeleteCustomCarrier -> viewModelScope.launch(Dispatchers.IO) {
                database.customCarrierDao().deleteById(action.id)
            }
            WorkbenchAction.ConfirmDeleteMeasurement -> viewModelScope.launch(Dispatchers.IO) {
                val id = draftState.value.pendingDeleteId ?: return@launch
                database.measurementDao().deleteById(id)
                draftState.update { it.copy(pendingDeleteId = null, statusBanner = "Measurement deleted") }
            }
            is WorkbenchAction.SignInGoogle -> viewModelScope.launch {
                cloudSync.signInWithGoogle(action.activityContext, action.webClientId)
                    .onSuccess { acc ->
                        draftState.update { it.copy(cloudAccount = acc, statusBanner = acc.statusMessage) }
                    }
                    .onFailure { err ->
                        draftState.update {
                            it.copy(statusBanner = "Sign-in unavailable: ${err.message ?: "offline"}")
                        }
                    }
            }
            WorkbenchAction.SignOutCloud -> {
                cloudSync.signOut()
                draftState.update {
                    it.copy(cloudAccount = cloudSync.currentAccountState(), statusBanner = "Signed out")
                }
            }
            else -> Unit
        }
    }

    private fun insertCustomCarrier(action: WorkbenchAction.AddCustomCarrier) {
        if (!uiState.value.isProActive) {
            draftState.update { it.copy(showPaywallSheet = true) }
            return
        }
        val entity = buildCustomCarrierEntity(action) ?: return
        viewModelScope.launch(Dispatchers.IO) {
            database.customCarrierDao().upsert(entity)
            draftState.update { it.copy(statusBanner = "Added custom carrier '${entity.name}'") }
        }
    }

    private fun saveCurrentParcel() {
        val state = uiState.value
        val record = buildMeasurementRecord(state) ?: return
        val dims = state.activeDimensions
        val best = state.carrierQuotes.firstOrNull() ?: return
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                database.measurementDao().upsert(ParcelMeasurementEntity.fromDomain(record))
            }
            val widgetDim = formatWidgetDimensions(dims, state.preferences.unitSystem)
            val widgetRate = String.format(
                Locale.US,
                "%s · %d lb ($%.2f)",
                best.profile.name.substringBefore(' '),
                best.billableWeightLb,
                best.estimatedCostUsd,
            )
            prefsStore.updateWidgetSnapshot(widgetDim, widgetRate)
            CarrierRateWidget.refreshAll(appContext)
            draftState.update {
                it.copy(
                    activeMode = WorkbenchMode.RATES_CUTDOWN,
                    statusBanner = "Saved '${record.label}' (${best.profile.name} ${best.billableWeightLb} lb)",
                )
            }
        }
    }

    private fun runAiPacker() {
        val state = uiState.value
        if (!state.isProActive) {
            draftState.update { it.copy(showPaywallSheet = true) }
            return
        }
        draftState.update { it.copy(aiLoading = true) }
        viewModelScope.launch {
            val rec = aiPackerService.recommendPackaging(state.aiItemNotes, state.aiFragileFlag, state.frozenPhoto)
            draftState.update {
                it.copy(
                    aiLoading = false,
                    aiRecommendation = rec,
                    statusBanner = if (rec.isOfflineHeuristic) {
                        "Offline Heuristic Preview ready"
                    } else {
                        "Gemini 2.5 Flash pack plan ready"
                    },
                )
            }
        }
    }

    private fun importBackup(uri: Uri) {
        viewModelScope.launch {
            ioCoordinator.readBoundedBackupJson(uri).onSuccess { bundle ->
                withContext(Dispatchers.IO) {
                    database.measurementDao().upsertAll(bundle.measurements.map(ParcelMeasurementEntity::fromDomain))
                    database.boxPresetDao().upsertAll(bundle.presets.map(BoxPresetEntity::fromDomain))
                    database.customCarrierDao().upsertAll(bundle.customDivisors.map(CustomCarrierEntity::fromDomain))
                }
                draftState.update {
                    it.copy(
                        statusBanner = "Imported ${bundle.measurements.size} parcels & ${bundle.presets.size} presets",
                    )
                }
            }.onFailure { err ->
                draftState.update { it.copy(statusBanner = "Import failed: ${err.message}") }
            }
        }
    }

    private fun syncToCloud() {
        val state = uiState.value
        if (!state.isProActive) {
            draftState.update { it.copy(showPaywallSheet = true) }
            return
        }
        viewModelScope.launch {
            cloudSync.syncRecordsToCloud(state.measurements, state.boxPresets, state.customCarriers)
                .onSuccess { count ->
                    val stamp = SimpleDateFormat("HH:mm", Locale.US).format(Date())
                    prefsStore.setLastSyncedLabel("Synced $count items at $stamp")
                    draftState.update { it.copy(statusBanner = "Synced $count records to Firestore") }
                }
                .onFailure { err ->
                    draftState.update { it.copy(statusBanner = err.message ?: "Cloud sync unavailable") }
                }
        }
    }

    override fun onCleared() {
        super.onCleared()
        billingManager.endConnection()
    }
}

private fun applyCalibrationDraft(cur: DraftInputs, action: WorkbenchAction): DraftInputs? =
    when (action) {
        is WorkbenchAction.SetMode -> cur.copy(activeMode = action.mode)
        is WorkbenchAction.MoveCardCorner -> {
            val list = cur.cardCorners.toMutableList()
            if (action.index in list.indices) list[action.index] = action.point
            cur.copy(cardCorners = list)
        }
        is WorkbenchAction.MoveParcelCorner -> {
            val list = cur.parcelCorners.toMutableList()
            if (action.index in list.indices) list[action.index] = action.point
            cur.copy(parcelCorners = list)
        }
        WorkbenchAction.LoadSampleCalibration -> cur.copy(
            cardCorners = listOf(
                NormalizedPoint(0.14f, 0.65f),
                NormalizedPoint(0.32f, 0.65f),
                NormalizedPoint(0.32f, 0.76f),
                NormalizedPoint(0.14f, 0.76f),
            ),
            parcelCorners = listOf(
                NormalizedPoint(0.38f, 0.22f),
                NormalizedPoint(0.88f, 0.22f),
                NormalizedPoint(0.88f, 0.66f),
                NormalizedPoint(0.38f, 0.66f),
            ),
            heightMm = 177.8,
            actualWeightGrams = 1814.37,
            trimMm = 50.8,
            parcelLabel = "Sample Carton #204",
            statusBanner = "Sample parcel loaded onto 85.6×54.0 mm ID-1 reticle",
        )
        WorkbenchAction.ResetReticle -> cur.copy(
            cardCorners = PlanarHomographySolver.defaultCardCorners,
            parcelCorners = PlanarHomographySolver.defaultParcelCorners,
            frozenPhoto = null,
            statusBanner = "Calibration reticle reset",
        )
        is WorkbenchAction.SetFrozenPhoto -> cur.copy(frozenPhoto = action.bitmap)
        is WorkbenchAction.SetParcelLabel -> cur.copy(parcelLabel = action.label.take(64))
        is WorkbenchAction.SetHeightMm -> {
            val clamped = action.mm.coerceIn(ParcelDimensionsMm.MIN_DIM_MM, 1200.0)
            val maxTrim = (clamped - ParcelDimensionsMm.MIN_DIM_MM).coerceAtLeast(0.0)
            cur.copy(heightMm = clamped, trimMm = cur.trimMm.coerceAtMost(maxTrim))
        }
        is WorkbenchAction.SetActualWeightGrams ->
            cur.copy(actualWeightGrams = action.grams.coerceIn(50.0, 50_000.0))
        else -> null
    }

private fun applyWorkbenchMetaDraft(cur: DraftInputs, action: WorkbenchAction): DraftInputs? =
    when (action) {
        is WorkbenchAction.SetTrimMm -> {
            val maxTrim = (cur.heightMm - ParcelDimensionsMm.MIN_DIM_MM).coerceAtLeast(0.0)
            cur.copy(trimMm = action.mm.coerceIn(0.0, maxTrim))
        }
        is WorkbenchAction.SetUnfoldProgress -> cur.copy(unfoldProgress = action.progress.coerceIn(0f, 1f))
        is WorkbenchAction.SetPaywallVisible -> cur.copy(showPaywallSheet = action.visible)
        is WorkbenchAction.SetAiNotes -> cur.copy(aiItemNotes = action.notes.take(240))
        is WorkbenchAction.SetAiFragile -> cur.copy(aiFragileFlag = action.fragile)
        is WorkbenchAction.ApplyAiBox -> {
            val rec = action.recommendation
            val dims = ParcelDimensionsMm.fromInches(rec.boxLengthIn, rec.boxWidthIn, rec.boxHeightIn, 2.5)
            cur.copy(
                heightMm = dims.heightMm,
                actualWeightGrams = dims.actualWeightGrams,
                parcelLabel = rec.recommendedBoxName.take(40),
                activeMode = WorkbenchMode.RATES_CUTDOWN,
                statusBanner = "Loaded AI box '${rec.recommendedBoxName}'",
            )
        }
        is WorkbenchAction.ToggleBatchItem -> {
            val next = cur.selectedBatchIds.toMutableSet()
            if (!next.add(action.id)) next.remove(action.id)
            cur.copy(selectedBatchIds = next)
        }
        is WorkbenchAction.SetLogbookSearch -> cur.copy(logbookSearchQuery = action.query.take(64))
        is WorkbenchAction.RequestDeleteMeasurement -> cur.copy(pendingDeleteId = action.id)
        WorkbenchAction.DismissBanner -> cur.copy(statusBanner = null)
        else -> null
    }

private fun buildCustomCarrierEntity(action: WorkbenchAction.AddCustomCarrier): CustomCarrierEntity? {
    val cleanName = action.name.trim().take(48)
    if (cleanName.isBlank()) return null
    val safeDiv = action.divisor.coerceIn(50.0, 400.0)
    return CustomCarrierEntity(
        id = "custom-${UUID.randomUUID()}",
        name = cleanName,
        divisorImperial = safeDiv,
        divisorMetric = safeDiv * 36.0,
        maxLengthPlusGirthIn = 165.0,
        oversizeThresholdIn = 130.0,
        baseRatePerLbUsd = action.ratePerLb.coerceIn(0.25, 25.0),
        oversizeSurchargeUsd = 20.0,
    )
}

private fun buildMeasurementRecord(state: WorkbenchUiState): ParcelMeasurementRecord? {
    val best = state.carrierQuotes.firstOrNull() ?: return null
    val dims = state.activeDimensions
    val cleanLabel = state.parcelLabel.trim().ifBlank { "Parcel ${state.measurements.size + 1}" }
    return ParcelMeasurementRecord(
        id = UUID.randomUUID().toString(),
        label = cleanLabel,
        lengthMm = dims.lengthMm,
        widthMm = dims.widthMm,
        heightMm = dims.heightMm,
        actualWeightGrams = dims.actualWeightGrams,
        bestCarrierName = best.profile.name,
        billableWeightLb = best.billableWeightLb,
        estimatedSavingsUsd = state.cutdownAnalysis?.estimatedSavingsUsd ?: 0.0,
        calibrationSource = if (state.calibration.isValid) "ID-1 Homography" else "Manual HUD",
        createdAtEpochMs = System.currentTimeMillis(),
    )
}

private fun buildCsvRows(state: WorkbenchUiState, singleActiveOnly: Boolean): List<ParcelMeasurementRecord> =
    if (singleActiveOnly) {
        val best = state.carrierQuotes.firstOrNull()
        listOf(
            ParcelMeasurementRecord(
                id = "active",
                label = state.parcelLabel,
                lengthMm = state.activeDimensions.lengthMm,
                widthMm = state.activeDimensions.widthMm,
                heightMm = state.activeDimensions.heightMm,
                actualWeightGrams = state.activeDimensions.actualWeightGrams,
                bestCarrierName = best?.profile?.name ?: "USPS",
                billableWeightLb = best?.billableWeightLb ?: 1,
                estimatedSavingsUsd = state.cutdownAnalysis?.estimatedSavingsUsd ?: 0.0,
                calibrationSource = "Live HUD",
                createdAtEpochMs = System.currentTimeMillis(),
            ),
        )
    } else {
        state.measurements
    }

private fun formatWidgetDimensions(dims: ParcelDimensionsMm, unitSystem: UnitSystem): String =
    if (unitSystem == UnitSystem.IMPERIAL_IN_LB) {
        String.format(Locale.US, "%.1f × %.1f × %.1f in", dims.lengthIn, dims.widthIn, dims.heightIn)
    } else {
        String.format(Locale.US, "%.0f × %.0f × %.0f cm", dims.lengthCm, dims.widthCm, dims.heightCm)
    }

private fun assembleWorkbenchUiState(draft: DraftInputs, persisted: PersistedSnapshot): WorkbenchUiState {
    val calibration = PlanarHomographySolver.solveAndMeasure(
        cardCorners = draft.cardCorners,
        parcelCorners = draft.parcelCorners,
        viewportAspectRatio = 0.75,
    )
    val activeDims = ParcelDimensionsMm(
        lengthMm = if (calibration.isValid) calibration.parcelLengthMm else 304.8,
        widthMm = if (calibration.isValid) calibration.parcelWidthMm else 228.6,
        heightMm = draft.heightMm,
        actualWeightGrams = draft.actualWeightGrams,
    ).sanitized()
    val isPro = persisted.billing.isPlayProActive || persisted.prefs.debugProPreviewEnabled
    val allCarriers = if (isPro) {
        CarrierDimWeightEngine.defaultCarriers + persisted.customCarriers
    } else {
        CarrierDimWeightEngine.defaultCarriers
    }
    val selectedParcels = buildList {
        persisted.measurements.filter { it.id in draft.selectedBatchIds }.forEach { add(it.toDimensions()) }
        persisted.presets.filter { it.id in draft.selectedBatchIds }.forEach {
            add(ParcelDimensionsMm(it.lengthMm, it.widthMm, it.heightMm, it.tareWeightGrams))
        }
        if (isEmpty()) {
            add(activeDims)
            persisted.presets.take(2).forEach {
                add(ParcelDimensionsMm(it.lengthMm, it.widthMm, it.heightMm, it.tareWeightGrams))
            }
        }
    }

    return WorkbenchUiState(
        activeMode = draft.activeMode,
        preferences = persisted.prefs,
        cardCorners = draft.cardCorners,
        parcelCorners = draft.parcelCorners,
        calibration = calibration,
        parcelLabel = draft.parcelLabel,
        heightMm = draft.heightMm,
        actualWeightGrams = draft.actualWeightGrams,
        trimMm = draft.trimMm,
        unfoldProgress = draft.unfoldProgress,
        activeDimensions = activeDims,
        carrierQuotes = CarrierDimWeightEngine.evaluateQuotes(activeDims, allCarriers),
        cutdownAnalysis = CarrierDimWeightEngine.analyzeCutdown(activeDims, draft.trimMm, allCarriers),
        measurements = persisted.measurements,
        boxPresets = persisted.presets,
        customCarriers = persisted.customCarriers,
        selectedBatchIds = draft.selectedBatchIds,
        batchSummaries = CarrierDimWeightEngine.compareBatch(selectedParcels, allCarriers),
        frozenPhoto = draft.frozenPhoto,
        aiItemNotes = draft.aiItemNotes,
        aiFragileFlag = draft.aiFragileFlag,
        aiLoading = draft.aiLoading,
        aiRecommendation = draft.aiRecommendation,
        billing = persisted.billing,
        isProActive = isPro,
        cloudAccount = draft.cloudAccount,
        logbookSearchQuery = draft.logbookSearchQuery,
        showPaywallSheet = draft.showPaywallSheet,
        pendingDeleteId = draft.pendingDeleteId,
        statusBanner = draft.statusBanner,
    )
}

private suspend fun seedInitialPresets(database: BoxMetricDatabase) {
    if (database.boxPresetDao().getAllOnce().isEmpty()) {
        database.boxPresetDao().upsertAll(
            listOf(
                BoxPresetEntity(
                    "preset-rsc-10x8x6",
                    "RSC-1086",
                    "10 × 8 × 6\" Mailer",
                    254.0,
                    203.2,
                    152.4,
                    210.0,
                    0.82,
                ),
                BoxPresetEntity(
                    "preset-rsc-12x9x4",
                    "RSC-1294",
                    "12 × 9 × 4\" Bookfold",
                    304.8,
                    228.6,
                    101.6,
                    240.0,
                    0.96,
                ),
                BoxPresetEntity(
                    "preset-rsc-16x12x8",
                    "RSC-16128",
                    "16 × 12 × 8\" Freight",
                    406.4,
                    304.8,
                    203.2,
                    430.0,
                    1.65,
                ),
            ),
        )
    }
}
