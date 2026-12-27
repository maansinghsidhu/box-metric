package com.northfield.boxmetric.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.boxmetric.R
import com.northfield.boxmetric.domain.model.CarrierQuote
import com.northfield.boxmetric.domain.model.CutdownAnalysis
import com.northfield.boxmetric.domain.model.ParcelDimensionsMm
import com.northfield.boxmetric.domain.model.UnitSystem
import com.northfield.boxmetric.ui.WorkbenchUiState
import com.northfield.boxmetric.ui.canvas.IsometricBoxUnfoldCanvas
import com.northfield.boxmetric.ui.theme.BoxMetricMonoMetricStyle
import java.util.Locale

@Composable
fun RatesAndCutdownScreen(
    state: WorkbenchUiState,
    onTrimChangedMm: (Double) -> Unit,
    onUnfoldChanged: (Float) -> Unit,
    onShareText: () -> Unit,
    onExportCsv: () -> Unit,
    onExportPdf: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        IsometricCutdownCard(
            dims = state.activeDimensions,
            trimMm = state.trimMm,
            unfoldProgress = state.unfoldProgress,
            isMetric = state.preferences.unitSystem == UnitSystem.METRIC_CM_KG,
            cutdown = state.cutdownAnalysis,
            onTrimChangedMm = onTrimChangedMm,
            onUnfoldChanged = onUnfoldChanged,
        )
        CarrierMatrixCard(quotes = state.carrierQuotes)
        SingleParcelExportRow(
            isProActive = state.isProActive,
            onShareText = onShareText,
            onExportCsv = onExportCsv,
            onExportPdf = onExportPdf,
        )
    }
}

@Composable
private fun IsometricCutdownCard(
    dims: ParcelDimensionsMm,
    trimMm: Double,
    unfoldProgress: Float,
    isMetric: Boolean,
    cutdown: CutdownAnalysis?,
    onTrimChangedMm: (Double) -> Unit,
    onUnfoldChanged: (Float) -> Unit,
) {
    val isDark = isSystemInDarkTheme()
    val maxTrimMm = (dims.heightMm - 15.0).coerceAtLeast(10.0).toFloat()

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp)),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.title_3d_box_cutdown),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = if (isMetric) {
                        String.format(Locale.US, "%.2f L · L+G %.1f cm", dims.liters, dims.lengthPlusGirthCm)
                    } else {
                        String.format(Locale.US, "%.0f in³ · L+G %.1f in", dims.cubicInches, dims.lengthPlusGirthIn)
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.testTag("txt_volume_girth"),
                )
            }
            IsometricBoxUnfoldCanvas(
                dimensions = dims,
                trimMm = trimMm,
                unfoldProgress = unfoldProgress,
                isDarkSurface = isDark,
                modifier = Modifier.testTag("canvas_3d_box_unfold"),
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(R.string.label_unfold_dieline), style = MaterialTheme.typography.bodyMedium)
                Text("${(unfoldProgress * 100).toInt()}%", style = MaterialTheme.typography.labelMedium)
            }
            Slider(
                value = unfoldProgress,
                onValueChange = onUnfoldChanged,
                valueRange = 0f..1f,
                modifier = Modifier.testTag("slider_unfold"),
            )
            CutdownTrimSliderSection(
                trimMm = trimMm,
                maxTrimMm = maxTrimMm,
                isMetric = isMetric,
                onTrimChangedMm = onTrimChangedMm,
            )
            cutdown?.let { CutdownSavingsBanner(it) }
        }
    }
}

@Composable
private fun CutdownTrimSliderSection(
    trimMm: Double,
    maxTrimMm: Float,
    isMetric: Boolean,
    onTrimChangedMm: (Double) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Default.ContentCut, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.label_height_trim_cutdown),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        Text(
            text = if (isMetric) {
                String.format(Locale.US, "-%.1f cm", trimMm / 10.0)
            } else {
                String.format(Locale.US, "-%.2f in", trimMm / 25.4)
            },
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.testTag("txt_trim_amount"),
        )
    }
    Slider(
        value = trimMm.toFloat().coerceIn(0f, maxTrimMm),
        onValueChange = { onTrimChangedMm(it.toDouble()) },
        valueRange = 0f..maxTrimMm,
        colors = SliderDefaults.colors(
            thumbColor = MaterialTheme.colorScheme.primary,
            activeTrackColor = MaterialTheme.colorScheme.primary,
        ),
        modifier = Modifier.testTag("slider_cutdown_trim"),
    )
}

@Composable
private fun CutdownSavingsBanner(cutdown: CutdownAnalysis) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.label_cutdown_savings),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Text(
                    text = String.format(
                        Locale.US,
                        "Volume -%.1f%% · Save %d billable lb",
                        cutdown.volumeReductionPct,
                        cutdown.savedBillableLb,
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
            Text(
                text = String.format(Locale.US, "$%.2f", cutdown.estimatedSavingsUsd),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.testTag("txt_cutdown_savings_usd"),
            )
        }
    }
}

@Composable
private fun CarrierMatrixCard(quotes: List<CarrierQuote>) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp)),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(stringResource(R.string.title_carrier_dim_matrix), style = MaterialTheme.typography.titleMedium)
            quotes.forEachIndexed { index, quote ->
                val isBest = index == 0
                val titleColor = if (isBest) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
                Surface(
                    color = if (isBest) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(quote.profile.name, style = MaterialTheme.typography.titleMedium, color = titleColor)
                            Text(
                                text = String.format(
                                    Locale.US,
                                    "Div %.0f · Dim %.1f lb · L+G %.1f in%s",
                                    quote.profile.divisorImperial,
                                    quote.dimWeightLb,
                                    quote.lengthPlusGirthIn,
                                    if (quote.isOversized) " · OVERSIZE" else "",
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = titleColor.copy(alpha = 0.85f),
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = String.format(Locale.US, "$%.2f", quote.estimatedCostUsd),
                                style = BoxMetricMonoMetricStyle,
                                color = if (isBest) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                            )
                            Text("${quote.billableWeightLb} lb billable", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SingleParcelExportRow(
    isProActive: Boolean,
    onShareText: () -> Unit,
    onExportCsv: () -> Unit,
    onExportPdf: () -> Unit,
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilledTonalButton(
            onClick = onShareText,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("btn_share_text"),
        ) {
            Icon(Icons.Default.Share, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.action_share_spec))
        }
        OutlinedButton(
            onClick = onExportCsv,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("btn_export_csv_single"),
        ) {
            Icon(Icons.Default.TableChart, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.action_export_csv))
        }
        Button(
            onClick = onExportPdf,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("btn_export_pdf"),
        ) {
            Icon(Icons.Default.Description, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text(
                if (isProActive) {
                    stringResource(R.string.action_export_pdf)
                } else {
                    stringResource(R.string.action_export_pdf_pro)
                },
            )
        }
    }
}
