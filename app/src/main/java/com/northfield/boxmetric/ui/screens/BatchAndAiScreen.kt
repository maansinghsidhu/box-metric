package com.northfield.boxmetric.ui.screens

import androidx.compose.foundation.border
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.boxmetric.R
import com.northfield.boxmetric.domain.model.AiPackRecommendation
import com.northfield.boxmetric.domain.model.CarrierDivisorProfile
import com.northfield.boxmetric.ui.WorkbenchUiState
import com.northfield.boxmetric.ui.theme.BoxMetricMonoMetricStyle
import java.util.Locale

@Composable
fun BatchAndAiScreen(
    state: WorkbenchUiState,
    onAiNotesChanged: (String) -> Unit,
    onAiFragileChanged: (Boolean) -> Unit,
    onRunAiPacker: () -> Unit,
    onApplyAiBox: (AiPackRecommendation) -> Unit,
    onToggleBatchItem: (String) -> Unit,
    onAddCustomCarrier: (name: String, divisor: Double, ratePerLb: Double) -> Unit,
    onDeleteCustomCarrier: (String) -> Unit,
    onOpenPaywall: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AiPackerCard(
            state = state,
            onAiNotesChanged = onAiNotesChanged,
            onAiFragileChanged = onAiFragileChanged,
            onRunAiPacker = onRunAiPacker,
            onApplyAiBox = onApplyAiBox,
            onOpenPaywall = onOpenPaywall,
        )
        BatchMatrixCard(state = state, onToggleBatchItem = onToggleBatchItem)
        CustomCarrierProfilesCard(
            state = state,
            onAddCustomCarrier = onAddCustomCarrier,
            onDeleteCustomCarrier = onDeleteCustomCarrier,
            onOpenPaywall = onOpenPaywall,
        )
    }
}

@Composable
private fun AiPackerCard(
    state: WorkbenchUiState,
    onAiNotesChanged: (String) -> Unit,
    onAiFragileChanged: (Boolean) -> Unit,
    onRunAiPacker: () -> Unit,
    onApplyAiBox: (AiPackRecommendation) -> Unit,
    onOpenPaywall: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp)),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AiPackerHeader(isProActive = state.isProActive)
            OutlinedTextField(
                value = state.aiItemNotes,
                onValueChange = onAiNotesChanged,
                label = { Text(stringResource(R.string.label_ai_items_input)) },
                maxLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_ai_items"),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.label_fragile_void_fill),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = state.aiFragileFlag,
                    onCheckedChange = onAiFragileChanged,
                    modifier = Modifier.testTag("switch_ai_fragile"),
                )
            }
            Button(
                onClick = if (state.isProActive) onRunAiPacker else onOpenPaywall,
                enabled = !state.aiLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_run_ai_packer"),
            ) {
                if (state.aiLoading) {
                    CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.width(18.dp))
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    if (state.isProActive) {
                        stringResource(R.string.action_analyze_gemini)
                    } else {
                        stringResource(R.string.action_unlock_ai_packer)
                    },
                )
            }
            state.aiRecommendation?.let { rec ->
                AiRecommendationResultBox(rec = rec, onApplyAiBox = onApplyAiBox)
            }
        }
    }
}

@Composable
private fun AiPackerHeader(isProActive: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.title_ai_table_packer), style = MaterialTheme.typography.titleMedium)
        }
        Surface(
            color = if (isProActive) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.primaryContainer
            },
            shape = RoundedCornerShape(6.dp),
        ) {
            Text(
                text = if (isProActive) "PRO ACTIVE" else "PRO",
                style = MaterialTheme.typography.labelSmall,
                color = if (isProActive) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onPrimaryContainer
                },
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
        }
    }
}

@Composable
private fun AiRecommendationResultBox(
    rec: AiPackRecommendation,
    onApplyAiBox: (AiPackRecommendation) -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_ai_result"),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = rec.recommendedBoxName,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Text(
                text = String.format(
                    Locale.US,
                    "Margin %d mm · %s · %s (%d lb dim)",
                    rec.voidFillMarginMm,
                    rec.protectionGrade,
                    rec.bestCarrier,
                    rec.estimatedDimWeightLb,
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Text(
                text = rec.reasoning,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            OutlinedButton(
                onClick = { onApplyAiBox(rec) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_apply_ai_box"),
            ) {
                Icon(Icons.Default.Inventory2, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.action_load_in_workbench))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BatchMatrixCard(
    state: WorkbenchUiState,
    onToggleBatchItem: (String) -> Unit,
) {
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
            Text(stringResource(R.string.title_batch_matrix), style = MaterialTheme.typography.titleMedium)
            Text(
                text = stringResource(R.string.desc_batch_matrix),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                state.boxPresets.forEach { preset ->
                    FilterChip(
                        selected = preset.id in state.selectedBatchIds,
                        onClick = { onToggleBatchItem(preset.id) },
                        label = { Text(preset.skuCode) },
                    )
                }
                state.measurements.take(4).forEach { m ->
                    FilterChip(
                        selected = m.id in state.selectedBatchIds,
                        onClick = { onToggleBatchItem(m.id) },
                        label = { Text(m.label) },
                    )
                }
            }
            state.batchSummaries.forEachIndexed { idx, summary ->
                Surface(
                    color = if (idx == 0) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(summary.carrierName, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${summary.totalBillableLb} lb · ${summary.oversizedParcelCount} oversized",
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                        Text(
                            text = String.format(Locale.US, "$%.2f", summary.totalEstimatedCostUsd),
                            style = BoxMetricMonoMetricStyle,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomCarrierProfilesCard(
    state: WorkbenchUiState,
    onAddCustomCarrier: (name: String, divisor: Double, ratePerLb: Double) -> Unit,
    onDeleteCustomCarrier: (String) -> Unit,
    onOpenPaywall: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var divisorText by rememberSaveable { mutableStateOf("194") }
    var rateText by rememberSaveable { mutableStateOf("1.25") }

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
            Text(stringResource(R.string.title_custom_carriers), style = MaterialTheme.typography.titleMedium)
            CustomCarrierInputRow(
                name = name,
                divisorText = divisorText,
                rateText = rateText,
                onNameChange = { name = it },
                onDivisorChange = { divisorText = it },
                onRateChange = { rateText = it },
            )
            OutlinedButton(
                onClick = {
                    if (!state.isProActive) {
                        onOpenPaywall()
                    } else {
                        onAddCustomCarrier(
                            name,
                            divisorText.toDoubleOrNull() ?: 194.0,
                            rateText.toDoubleOrNull() ?: 1.25,
                        )
                        name = ""
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_add_custom_carrier"),
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(
                    if (state.isProActive) {
                        stringResource(R.string.action_add_carrier)
                    } else {
                        stringResource(R.string.action_add_carrier_pro)
                    },
                )
            }
            state.customCarriers.forEach { carrier ->
                CustomCarrierRow(carrier = carrier, onDelete = { onDeleteCustomCarrier(carrier.id) })
            }
        }
    }
}

@Composable
private fun CustomCarrierInputRow(
    name: String,
    divisorText: String,
    rateText: String,
    onNameChange: (String) -> Unit,
    onDivisorChange: (String) -> Unit,
    onRateChange: (String) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text(stringResource(R.string.label_carrier_name)) },
            singleLine = true,
            modifier = Modifier
                .weight(1.4f)
                .testTag("input_custom_carrier_name"),
        )
        OutlinedTextField(
            value = divisorText,
            onValueChange = onDivisorChange,
            label = { Text(stringResource(R.string.label_divisor)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.weight(0.8f),
        )
        OutlinedTextField(
            value = rateText,
            onValueChange = onRateChange,
            label = { Text("$/lb") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.weight(0.8f),
        )
    }
}

@Composable
private fun CustomCarrierRow(
    carrier: CarrierDivisorProfile,
    onDelete: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = String.format(
                Locale.US,
                "%s · Div %.0f · $%.2f/lb",
                carrier.name,
                carrier.divisorImperial,
                carrier.baseRatePerLbUsd,
            ),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = onDelete) {
            Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.action_delete))
        }
    }
}
