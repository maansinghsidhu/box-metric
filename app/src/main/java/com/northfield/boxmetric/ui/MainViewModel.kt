package com.northfield.boxmetric.ui

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.northfield.boxmetric.data.ai.GeminiPackerService
import com.northfield.boxmetric.data.billing.BillingUiState
import com.northfield.boxmetric.data.billing.PlayBillingManager
import com.northfield.boxmetric.data.billing.ProPlanType
import com.northfield.boxmetric.data.export.PackingSlipPdfWriter
import com.northfield.boxmetric.data.local.BoxMetricDatabase
import com.northfield.boxmetric.data.local.BoxPresetEntity
import com.northfield.boxmetric.data.local.CustomCarrierEntity
import com.northfield.boxmetric.data.local.ParcelMeasurementEntity
import com.northfield.boxmetric.data.local.PreferencesStore
import com.northfield.boxmetric.data.local.UserPreferences
import com.northfield.boxmetric.data.remote.CloudAccountState
import com.northfield.boxmetric.data.remote.CloudSyncRepository
import com.northfield.boxmetric.domain.calc.CarrierDimWeightEngine
import com.northfield.boxmetric.domain.export.ParcelBackupBundle
import com.northfield.boxmetric.domain.export.ParcelExportCodec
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
import java.io.File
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
    val heightMm: Double = 152.4, // 6.0 in
    val actualWeightGrams: Double = 1360.78, // 3.0 lb
    val trimMm: Double = 38.1, // 1.5 in cutdown preview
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

class MainViewModel(
    application: Application,
) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val database = BoxMetricDatabase.getInstance(appContext)
    private val prefsStore = PreferencesStore(appContext)
    private val billingManager = PlayBillingManager(appContext)
    private val aiPackerService = GeminiPackerService(appContext)
    private val cloudSync = CloudSyncRepository(appContext)

    private val draftState = MutableStateFlow(DraftInputs())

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
        val viewportAspectRatio: Double = 0.75,
    )

    private data class PersistedSnapshot(
        val prefs: UserPreferences,
        val measurements: List<ParcelMeasurementRecord>,
        val presets: List<BoxPresetRecord>,
        val customCarriers: List<CarrierDivisorProfile>,
        val billing: BillingUiState,
    )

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

    val uiState: StateFlow<WorkbenchUiState> = combine(
        draftState,
        persistedFlow,
    ) { draft, persisted ->
        val calibration = PlanarHomographySolver.solveAndMeasure(
            cardCorners = draft.cardCorners,
            parcelCorners = draft.parcelCorners,
            viewportAspectRatio = draft.viewportAspectRatio,
        )
        val lengthMm = if (calibration.isValid) calibration.parcelLengthMm else 304.8
        val widthMm = if (calibration.isValid) calibration.parcelWidthMm else 228.6
        val activeDims = ParcelDimensionsMm(
            lengthMm = lengthMm,
            widthMm = widthMm,
            heightMm = draft.heightMm,
            actualWeightGrams = draft.actualWeightGrams,
        ).sanitized()

        val isPro = persisted.billing.isPlayProActive || persisted.prefs.debugProPreviewEnabled
        val allCarriers = if (isPro) {
            CarrierDimWeightEngine.defaultCarriers + persisted.customCarriers
        } else {
            CarrierDimWeightEngine.defaultCarriers
        }
        val quotes = CarrierDimWeightEngine.evaluateQuotes(activeDims, allCarriers)
        val cutdown = CarrierDimWeightEngine.analyzeCutdown(activeDims, draft.trimMm, allCarriers)

        val selectedParcels = mutableListOf<ParcelDimensionsMm>()
        persisted.measurements.filter { it.id in draft.selectedBatchIds }.forEach {
            selectedParcels += it.toDimensions()
        }
        persisted.presets.filter { it.id in draft.selectedBatchIds }.forEach {
            selectedParcels += ParcelDimensionsMm(it.lengthMm, it.widthMm, it.heightMm, it.tareWeightGrams)
        }
        if (selectedParcels.isEmpty()) {
            selectedParcels += activeDims
            persisted.presets.take(2).forEach {
                selectedParcels += ParcelDimensionsMm(it.lengthMm, it.widthMm, it.heightMm, it.tareWeightGrams)
            }
        }
        val batchSummaries = CarrierDimWeightEngine.compareBatch(selectedParcels, allCarriers)

        WorkbenchUiState(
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
            carrierQuotes = quotes,
            cutdownAnalysis = cutdown,
            measurements = persisted.measurements,
            boxPresets = persisted.presets,
            customCarriers = persisted.customCarriers,
            selectedBatchIds = draft.selectedBatchIds,
            batchSummaries = batchSummaries,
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
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WorkbenchUiState(),
    )

    init {
        billingManager.connectAndRefresh()
        draftState.update { it.copy(cloudAccount = cloudSync.currentAccountState()) }
        seedStarterBoxPresetsIfEmpty()
    }

    private fun seedStarterBoxPresetsIfEmpty() {
        viewModelScope.launch(Dispatchers.IO) {
            val existing = database.boxPresetDao().getAllOnce()
            if (existing.isEmpty()) {
                val starters = listOf(
                    BoxPresetEntity(
                        id = "preset-rsc-10x8x6",
                        skuCode = "RSC-1086",
                        name = "10 × 8 × 6\" Mailer",
                        lengthMm = 254.0,
                        widthMm = 203.2,
                        heightMm = 152.4,
                        tareWeightGrams = 210.0,
                        unitCostUsd = 0.82,
                    ),
                    BoxPresetEntity(
                        id = "preset-rsc-12x9x4",
                        skuCode = "RSC-1294",
                        name = "12 × 9 × 4\" Bookfold",
                        lengthMm = 304.8,
                        widthMm = 228.6,
                        heightMm = 101.6,
                        tareWeightGrams = 240.0,
                        unitCostUsd = 0.96,
                    ),
                    BoxPresetEntity(
                        id = "preset-rsc-16x12x8",
                        skuCode = "RSC-16128",
                        name = "16 × 12 × 8\" Freight",
                        lengthMm = 406.4,
                        widthMm = 304.8,
                        heightMm = 203.2,
                        tareWeightGrams = 430.0,
                        unitCostUsd = 1.65,
                    ),
                )
                database.boxPresetDao().upsertAll(starters)
            }
        }
    }

    fun onResumeLifecycle() {
        billingManager.onResumeRefresh()
        draftState.update { it.copy(cloudAccount = cloudSync.currentAccountState()) }
    }

    fun setWorkbenchMode(mode: WorkbenchMode) {
        draftState.update { it.copy(activeMode = mode) }
    }

    fun updateCardCorner(index: Int, point: NormalizedPoint) {
        draftState.update { current ->
            val mutable = current.cardCorners.toMutableList()
            if (index in mutable.indices) mutable[index] = point
            current.copy(cardCorners = mutable)
        }
    }

    fun updateParcelCorner(index: Int, point: NormalizedPoint) {
        draftState.update { current ->
            val mutable = current.parcelCorners.toMutableList()
            if (index in mutable.indices) mutable[index] = point
            current.copy(parcelCorners = mutable)
        }
    }

    fun loadSampleParcelCalibration() {
        draftState.update {
            it.copy(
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
        }
    }

    fun resetCalibrationReticle() {
        draftState.update {
            it.copy(
                cardCorners = PlanarHomographySolver.defaultCardCorners,
                parcelCorners = PlanarHomographySolver.defaultParcelCorners,
                frozenPhoto = null,
                statusBanner = "Calibration reticle reset",
            )
        }
    }

    fun setFrozenPhoto(bitmap: Bitmap?) {
        draftState.update { it.copy(frozenPhoto = bitmap) }
    }

    fun loadPhotoFromUri(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val bmp = runCatching {
                appContext.contentResolver.openInputStream(uri)?.use { stream ->
                    val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
                    BitmapFactory.decodeStream(stream, null, opts)
                }
            }.getOrNull()
            draftState.update {
                if (bmp != null) {
                    it.copy(frozenPhoto = bmp, statusBanner = "Photo locked in calibration HUD")
                } else {
                    it.copy(statusBanner = "Could not decode selected photo")
                }
            }
        }
    }

    fun setParcelLabel(label: String) {
        draftState.update { it.copy(parcelLabel = label.take(64)) }
    }

    fun setHeightMm(mm: Double) {
        val clamped = mm.coerceIn(ParcelDimensionsMm.MIN_DIM_MM, 1200.0)
        draftState.update { current ->
            val maxTrim = (clamped - ParcelDimensionsMm.MIN_DIM_MM).coerceAtLeast(0.0)
            current.copy(
                heightMm = clamped,
                trimMm = current.trimMm.coerceAtMost(maxTrim),
            )
        }
    }

    fun setActualWeightGrams(grams: Double) {
        draftState.update { it.copy(actualWeightGrams = grams.coerceIn(50.0, 50_000.0)) }
    }

    fun setTrimMm(mm: Double) {
        draftState.update { current ->
            val maxTrim = (current.heightMm - ParcelDimensionsMm.MIN_DIM_MM).coerceAtLeast(0.0)
            current.copy(trimMm = mm.coerceIn(0.0, maxTrim))
        }
    }

    fun setUnfoldProgress(progress: Float) {
        draftState.update { it.copy(unfoldProgress = progress.coerceIn(0f, 1f)) }
    }

    fun lockAndSaveCurrentParcel() {
        val state = uiState.value
        val dims = state.activeDimensions
        val best = state.carrierQuotes.firstOrNull() ?: return
        val cutSavings = state.cutdownAnalysis?.estimatedSavingsUsd ?: 0.0
        val cleanLabel = state.parcelLabel.trim().ifBlank { "Parcel ${state.measurements.size + 1}" }

        val record = ParcelMeasurementRecord(
            id = UUID.randomUUID().toString(),
            label = cleanLabel,
            lengthMm = dims.lengthMm,
            widthMm = dims.widthMm,
            heightMm = dims.heightMm,
            actualWeightGrams = dims.actualWeightGrams,
            bestCarrierName = best.profile.name,
            billableWeightLb = best.billableWeightLb,
            estimatedSavingsUsd = cutSavings,
            calibrationSource = if (state.calibration.isValid) "ID-1 Homography" else "Manual HUD",
            createdAtEpochMs = System.currentTimeMillis(),
        )

        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                database.measurementDao().upsert(ParcelMeasurementEntity.fromDomain(record))
            }
            val widgetDim = if (state.preferences.unitSystem == UnitSystem.IMPERIAL_IN_LB) {
                String.format(Locale.US, "%.1f × %.1f × %.1f in", dims.lengthIn, dims.widthIn, dims.heightIn)
            } else {
                String.format(Locale.US, "%.0f × %.0f × %.0f cm", dims.lengthCm, dims.widthCm, dims.heightCm)
            }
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
                    statusBanner = "Saved '$cleanLabel' (${best.profile.name} ${best.billableWeightLb} lb)",
                )
            }
        }
    }

    fun toggleUnitSystem() {
        val current = uiState.value.preferences.unitSystem
        val next = if (current == UnitSystem.IMPERIAL_IN_LB) {
            UnitSystem.METRIC_CM_KG
        } else {
            UnitSystem.IMPERIAL_IN_LB
        }
        viewModelScope.launch {
            prefsStore.setUnitSystem(next)
        }
    }

    fun setDynamicColorEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsStore.setDynamicColorEnabled(enabled) }
    }

    fun setDebugProPreviewEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsStore.setDebugProPreviewEnabled(enabled)
            draftState.update {
                it.copy(
                    statusBanner = if (enabled) {
                        "Pro Preview enabled for local & E2E verification"
                    } else {
                        "Switched back to Free tier"
                    },
                )
            }
        }
    }

    fun setShowPaywallSheet(show: Boolean) {
        draftState.update { it.copy(showPaywallSheet = show) }
    }

    fun launchProPurchase(activity: Activity, plan: ProPlanType) {
        billingManager.launchPurchase(activity, plan)
    }

    fun restorePurchases() {
        billingManager.restorePurchases()
    }

    fun setAiItemNotes(notes: String) {
        draftState.update { it.copy(aiItemNotes = notes.take(240)) }
    }

    fun setAiFragileFlag(fragile: Boolean) {
        draftState.update { it.copy(aiFragileFlag = fragile) }
    }

    fun runAiPacker() {
        val state = uiState.value
        if (!state.isProActive) {
            draftState.update { it.copy(showPaywallSheet = true) }
            return
        }
        draftState.update { it.copy(aiLoading = true) }
        viewModelScope.launch {
            val rec = aiPackerService.recommendPackaging(
                itemNotes = state.aiItemNotes,
                isFragile = state.aiFragileFlag,
                photoBitmap = state.frozenPhoto,
            )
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

    fun applyAiRecommendationToWorkbench(rec: AiPackRecommendation) {
        val newDims = ParcelDimensionsMm.fromInches(rec.boxLengthIn, rec.boxWidthIn, rec.boxHeightIn, 2.5)
        draftState.update {
            it.copy(
                heightMm = newDims.heightMm,
                actualWeightGrams = newDims.actualWeightGrams,
                parcelLabel = rec.recommendedBoxName.take(40),
                activeMode = WorkbenchMode.RATES_CUTDOWN,
                statusBanner = "Loaded AI box '${rec.recommendedBoxName}' into 3D Workbench",
            )
        }
    }

    fun toggleBatchItem(id: String) {
        draftState.update { current ->
            val next = current.selectedBatchIds.toMutableSet()
            if (!next.add(id)) next.remove(id)
            current.copy(selectedBatchIds = next)
        }
    }

    fun addCustomCarrier(
        name: String,
        divisorImperial: Double,
        ratePerLbUsd: Double,
    ) {
        val state = uiState.value
        if (!state.isProActive) {
            draftState.update { it.copy(showPaywallSheet = true) }
            return
        }
        val cleanName = name.trim().take(48)
        if (cleanName.isBlank()) return
        val safeDiv = divisorImperial.coerceIn(50.0, 400.0)
        val safeRate = ratePerLbUsd.coerceIn(0.25, 25.0)
        val entity = CustomCarrierEntity(
            id = "custom-${UUID.randomUUID()}",
            name = cleanName,
            divisorImperial = safeDiv,
            divisorMetric = safeDiv * 36.0,
            maxLengthPlusGirthIn = 165.0,
            oversizeThresholdIn = 130.0,
            baseRatePerLbUsd = safeRate,
            oversizeSurchargeUsd = 20.0,
        )
        viewModelScope.launch(Dispatchers.IO) {
            database.customCarrierDao().upsert(entity)
            draftState.update { it.copy(statusBanner = "Added custom carrier '$cleanName'") }
        }
    }

    fun deleteCustomCarrier(id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            database.customCarrierDao().deleteById(id)
        }
    }

    fun setLogbookSearchQuery(query: String) {
        draftState.update { it.copy(logbookSearchQuery = query.take(64)) }
    }

    fun requestDeleteMeasurement(id: String?) {
        draftState.update { it.copy(pendingDeleteId = id) }
    }

    fun confirmDeleteMeasurement() {
        val id = draftState.value.pendingDeleteId ?: return
        viewModelScope.launch(Dispatchers.IO) {
            database.measurementDao().deleteById(id)
            draftState.update { it.copy(pendingDeleteId = null, statusBanner = "Measurement deleted") }
        }
    }

    fun shareSingleTextQuote(context: Context) {
        val state = uiState.value
        val text = ParcelExportCodec.formatSingleQuoteText(
            label = state.parcelLabel,
            dimensions = state.activeDimensions,
            quotes = state.carrierQuotes,
            unitSystem = state.preferences.unitSystem,
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "BoxMetric Spec — ${state.parcelLabel}")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, "Share Parcel Spec"))
        }
    }

    fun exportCsvAndShare(context: Context, singleActiveOnly: Boolean) {
        val state = uiState.value
        val rows = if (singleActiveOnly) {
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

        if (rows.isEmpty()) {
            draftState.update { it.copy(statusBanner = "Save a parcel measurement first to export CSV") }
            return
        }

        viewModelScope.launch {
            val csv = ParcelExportCodec.toCsv(rows)
            val file = withContext(Dispatchers.IO) {
                val dir = File(appContext.cacheDir, "exports").apply { mkdirs() }
                File(dir, "boxmetric-parcels-${System.currentTimeMillis()}.csv").apply {
                    writeText(csv, Charsets.UTF_8)
                }
            }
            shareFile(context, file, "text/csv", "Export Parcel CSV")
            draftState.update { it.copy(statusBanner = "CSV exported (${rows.size} rows)") }
        }
    }

    fun exportPdfPackingSlip(context: Context) {
        val state = uiState.value
        if (!state.isProActive) {
            draftState.update { it.copy(showPaywallSheet = true) }
            return
        }
        val cutdown = state.cutdownAnalysis ?: return
        viewModelScope.launch {
            val file = PackingSlipPdfWriter.writePackingSlipPdf(
                context = appContext,
                label = state.parcelLabel,
                dimensions = state.activeDimensions,
                quotes = state.carrierQuotes,
                cutdown = cutdown,
                unitSystem = state.preferences.unitSystem,
            )
            shareFile(context, file, "application/pdf", "Share Packing Slip PDF")
            draftState.update { it.copy(statusBanner = "Branded PDF packing slip generated") }
        }
    }

    fun exportBackupJson(context: Context) {
        val state = uiState.value
        viewModelScope.launch {
            val bundle = ParcelBackupBundle(
                exportedAtEpochMs = System.currentTimeMillis(),
                measurements = state.measurements,
                presets = state.boxPresets,
                customDivisors = state.customCarriers,
            )
            val jsonStr = ParcelExportCodec.encodeBundleJson(bundle)
            val file = withContext(Dispatchers.IO) {
                val dir = File(appContext.cacheDir, "exports").apply { mkdirs() }
                File(dir, "boxmetric-backup.json").apply { writeText(jsonStr, Charsets.UTF_8) }
            }
            shareFile(context, file, "application/json", "Export BoxMetric Backup JSON")
            draftState.update { it.copy(statusBanner = "JSON backup ready") }
        }
    }

    fun importBackupJson(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val raw = runCatching {
                appContext.contentResolver.openInputStream(uri)?.use { stream ->
                    val bytes = stream.readNBytes(ParcelExportCodec.MAX_IMPORT_BYTES + 1)
                    if (bytes.size > ParcelExportCodec.MAX_IMPORT_BYTES) {
                        null
                    } else {
                        bytes.toString(Charsets.UTF_8)
                    }
                }
            }.getOrNull()

            if (raw == null) {
                draftState.update { it.copy(statusBanner = "Import rejected: file unreadable or > 2 MB limit") }
                return@launch
            }

            ParcelExportCodec.decodeBundleJson(raw).onSuccess { bundle ->
                database.measurementDao().upsertAll(bundle.measurements.map(ParcelMeasurementEntity::fromDomain))
                database.boxPresetDao().upsertAll(bundle.presets.map(BoxPresetEntity::fromDomain))
                database.customCarrierDao().upsertAll(bundle.customDivisors.map(CustomCarrierEntity::fromDomain))
                draftState.update {
                    it.copy(
                        statusBanner = "Imported ${bundle.measurements.size} parcels and ${bundle.presets.size} presets",
                    )
                }
            }.onFailure { err ->
                draftState.update { it.copy(statusBanner = "Import failed: ${err.message}") }
            }
        }
    }

    fun signInWithGoogle(activityContext: Context, webClientId: String) {
        viewModelScope.launch {
            cloudSync.signInWithGoogle(activityContext, webClientId)
                .onSuccess { account ->
                    draftState.update {
                        it.copy(cloudAccount = account, statusBanner = account.statusMessage)
                    }
                }
                .onFailure { err ->
                    draftState.update {
                        it.copy(statusBanner = "Google sign-in unavailable: ${err.message ?: "offline"}")
                    }
                }
        }
    }

    fun signOutCloud() {
        cloudSync.signOut()
        draftState.update {
            it.copy(cloudAccount = cloudSync.currentAccountState(), statusBanner = "Signed out of cloud sync")
        }
    }

    fun syncNowToCloud() {
        val state = uiState.value
        if (!state.isProActive) {
            draftState.update { it.copy(showPaywallSheet = true) }
            return
        }
        viewModelScope.launch {
            cloudSync.syncRecordsToCloud(
                measurements = state.measurements,
                presets = state.boxPresets,
                customDivisors = state.customCarriers,
            ).onSuccess { count ->
                val stamp = SimpleDateFormat("HH:mm", Locale.US).format(Date())
                prefsStore.setLastSyncedLabel("Synced $count items at $stamp")
                draftState.update { it.copy(statusBanner = "Synced $count records to Firestore") }
            }.onFailure { err ->
                draftState.update { it.copy(statusBanner = err.message ?: "Cloud sync unavailable") }
            }
        }
    }

    fun dismissBanner() {
        draftState.update { it.copy(statusBanner = null) }
    }

    private fun shareFile(
        context: Context,
        file: File,
        mimeType: String,
        chooserTitle: String,
    ) {
        val uri = FileProvider.getUriForFile(appContext, "${appContext.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, chooserTitle))
        }
    }

    override fun onCleared() {
        super.onCleared()
        billingManager.endConnection()
    }
}
