package com.northfield.boxmetric.data.export

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.FileProvider
import com.northfield.boxmetric.domain.export.ParcelBackupBundle
import com.northfield.boxmetric.domain.export.ParcelExportCodec
import com.northfield.boxmetric.domain.model.ParcelMeasurementRecord
import com.northfield.boxmetric.ui.WorkbenchUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream

class ParcelIoCoordinator(
    private val appContext: Context,
) {
    suspend fun decodeBitmapFromUri(uri: Uri): Bitmap? = withContext(Dispatchers.IO) {
        runCatching {
            appContext.contentResolver.openInputStream(uri)?.use { stream ->
                val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
                BitmapFactory.decodeStream(stream, null, opts)
            }
        }.getOrNull()
    }

    suspend fun readBoundedBackupJson(uri: Uri): Result<ParcelBackupBundle> = withContext(Dispatchers.IO) {
        val raw = runCatching {
            appContext.contentResolver.openInputStream(uri)?.use { stream ->
                readBoundedUtf8(stream, ParcelExportCodec.MAX_IMPORT_BYTES)
            }
        }.getOrNull()

        if (raw == null) {
            Result.failure(IllegalArgumentException("Import rejected: file unreadable or > 2 MB limit"))
        } else {
            ParcelExportCodec.decodeBundleJson(raw)
        }
    }

    fun shareTextSpec(context: Context, state: WorkbenchUiState) {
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
        runCatching { context.startActivity(Intent.createChooser(intent, "Share Parcel Spec")) }
    }

    suspend fun exportCsv(context: Context, rows: List<ParcelMeasurementRecord>) {
        val csv = ParcelExportCodec.toCsv(rows)
        val file = withContext(Dispatchers.IO) {
            val dir = File(appContext.cacheDir, "exports").apply { mkdirs() }
            File(dir, "boxmetric-parcels-${System.currentTimeMillis()}.csv").apply {
                writeText(csv, Charsets.UTF_8)
            }
        }
        shareFile(context, file, "text/csv", "Export Parcel CSV")
    }

    suspend fun exportPdfSlip(context: Context, state: WorkbenchUiState) {
        val cutdown = state.cutdownAnalysis ?: return
        val file = PackingSlipPdfWriter.writePackingSlipPdf(
            appContext,
            PackingSlipRequest(
                label = state.parcelLabel,
                dimensions = state.activeDimensions,
                quotes = state.carrierQuotes,
                cutdown = cutdown,
                unitSystem = state.preferences.unitSystem,
            ),
        )
        shareFile(context, file, "application/pdf", "Share Packing Slip PDF")
    }

    suspend fun exportBackupJson(context: Context, state: WorkbenchUiState) {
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
    }

    fun buildCsvRowsForExport(
        state: WorkbenchUiState,
        singleActiveOnly: Boolean,
    ): List<ParcelMeasurementRecord> = if (singleActiveOnly) {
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

    private fun shareFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(appContext, "${appContext.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching { context.startActivity(Intent.createChooser(intent, chooserTitle)) }
    }

    private fun readBoundedUtf8(stream: InputStream, maxBytes: Int): String? {
        val out = ByteArrayOutputStream()
        val buf = ByteArray(8192)
        var total = 0
        var exceeded = false
        while (true) {
            val count = stream.read(buf)
            if (count <= 0) break
            total += count
            if (total > maxBytes) {
                exceeded = true
                break
            }
            out.write(buf, 0, count)
        }
        return if (exceeded) null else out.toByteArray().toString(Charsets.UTF_8)
    }
}
