package com.northfield.boxmetric.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.boxmetric.BuildConfig
import com.northfield.boxmetric.R
import com.northfield.boxmetric.data.billing.ProPlanType
import com.northfield.boxmetric.domain.model.ParcelMeasurementRecord
import com.northfield.boxmetric.domain.model.UnitSystem
import com.northfield.boxmetric.ui.WorkbenchUiState
import java.util.Locale

@Composable
fun LogbookAndSettingsScreen(
    state: WorkbenchUiState,
    onSearchChanged: (String) -> Unit,
    onRequestDelete: (String?) -> Unit,
    onConfirmDelete: () -> Unit,
    onExportAllCsv: () -> Unit,
    onExportBackupJson: () -> Unit,
    onImportBackupUri: (Uri) -> Unit,
    onToggleUnitSystem: () -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onToggleProPreview: (Boolean) -> Unit,
    onLaunchPlan: (Activity, ProPlanType) -> Unit,
    onRestorePurchases: () -> Unit,
    onSignInGoogle: () -> Unit,
    onSignOutGoogle: () -> Unit,
    onSyncNow: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) onImportBackupUri(uri)
    }

    if (state.pendingDeleteId != null) {
        AlertDialog(
            onDismissRequest = { onRequestDelete(null) },
            title = { Text(stringResource(R.string.dialog_delete_title)) },
            text = { Text(stringResource(R.string.dialog_delete_body)) },
            confirmButton = {
                TextButton(onClick = onConfirmDelete) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { onRequestDelete(null) }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        LogbookHistoryCard(
            state = state,
            onSearchChanged = onSearchChanged,
            onRequestDelete = onRequestDelete,
            onExportAllCsv = onExportAllCsv,
            onExportBackupJson = onExportBackupJson,
            onImportJson = { importLauncher.launch(arrayOf("application/json", "text/plain")) },
        )

        ProSubscriptionCard(
            state = state,
            onToggleProPreview = onToggleProPreview,
            onLaunchPlan = onLaunchPlan,
            onRestorePurchases = onRestorePurchases,
        )

        SettingsAndSyncCard(
            state = state,
            onToggleUnitSystem = onToggleUnitSystem,
            onToggleDynamicColor = onToggleDynamicColor,
            onSignInGoogle = onSignInGoogle,
            onSignOutGoogle = onSignOutGoogle,
            onSyncNow = onSyncNow,
        )
    }
}

@Composable
private fun LogbookHistoryCard(
    state: WorkbenchUiState,
    onSearchChanged: (String) -> Unit,
    onRequestDelete: (String?) -> Unit,
    onExportAllCsv: () -> Unit,
    onExportBackupJson: () -> Unit,
    onImportJson: () -> Unit,
) {
    val query = state.logbookSearchQuery.trim().lowercase()
    val filtered = if (query.isEmpty()) {
        state.measurements
    } else {
        state.measurements.filter {
            it.label.lowercase().contains(query) || it.bestCarrierName.lowercase().contains(query)
        }
    }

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
            Text(stringResource(R.string.title_parcel_logbook), style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = state.logbookSearchQuery,
                onValueChange = onSearchChanged,
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                label = { Text(stringResource(R.string.label_search_parcels)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_logbook_search"),
            )
            LogbookExportButtons(onExportAllCsv, onExportBackupJson, onImportJson)
            if (filtered.isEmpty()) {
                Text(
                    text = stringResource(R.string.empty_logbook_message),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            } else {
                filtered.take(20).forEach { rec ->
                    MeasurementRow(
                        rec = rec,
                        isMetric = state.preferences.unitSystem == UnitSystem.METRIC_CM_KG,
                        onDeleteClick = { onRequestDelete(rec.id) },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LogbookExportButtons(
    onExportAllCsv: () -> Unit,
    onExportBackupJson: () -> Unit,
    onImportJson: () -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedButton(
            onClick = onExportAllCsv,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("btn_export_all_csv"),
        ) {
            Icon(Icons.Default.TableChart, contentDescription = null)
            Spacer(Modifier.width(4.dp))
            Text(stringResource(R.string.action_export_csv))
        }
        OutlinedButton(
            onClick = onExportBackupJson,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("btn_export_json"),
        ) {
            Icon(Icons.Default.Upload, contentDescription = null)
            Spacer(Modifier.width(4.dp))
            Text(stringResource(R.string.action_backup_json))
        }
        OutlinedButton(
            onClick = onImportJson,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("btn_import_json"),
        ) {
            Icon(Icons.Default.Download, contentDescription = null)
            Spacer(Modifier.width(4.dp))
            Text(stringResource(R.string.action_import_json))
        }
    }
}

@Composable
private fun MeasurementRow(
    rec: ParcelMeasurementRecord,
    isMetric: Boolean,
    onDeleteClick: () -> Unit,
) {
    val dims = rec.toDimensions()
    val dimSummary = if (isMetric) {
        String.format(Locale.US, "%.1f×%.1f×%.1f cm", dims.lengthCm, dims.widthCm, dims.heightCm)
    } else {
        String.format(Locale.US, "%.1f×%.1f×%.1f in", dims.lengthIn, dims.widthIn, dims.heightIn)
    }
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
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
                Text(rec.label, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "$dimSummary · ${rec.bestCarrierName} (${rec.billableWeightLb} lb)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onDeleteClick) {
                Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.action_delete))
            }
        }
    }
}

@Composable
fun ProSubscriptionCard(
    state: WorkbenchUiState,
    onToggleProPreview: (Boolean) -> Unit,
    onLaunchPlan: (Activity, ProPlanType) -> Unit,
    onRestorePurchases: () -> Unit,
) {
    val activity = LocalContext.current.findActivity()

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
            Text(
                text = stringResource(R.string.title_boxmetric_pro),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.desc_boxmetric_pro),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (state.billing.hasPendingPurchase) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(R.string.label_pending_purchase),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(8.dp),
                    )
                }
            }

            PlanRowButton(
                title = stringResource(R.string.plan_yearly_best_value),
                price = state.billing.formattedPrices[ProPlanType.YEARLY.productId] ?: "$34.99 / yr",
                highlighted = true,
                tag = "btn_plan_yearly",
                onClick = { activity?.let { onLaunchPlan(it, ProPlanType.YEARLY) } },
            )
            PlanRowButton(
                title = stringResource(R.string.plan_monthly),
                price = state.billing.formattedPrices[ProPlanType.MONTHLY.productId] ?: "$4.99 / mo",
                highlighted = false,
                tag = "btn_plan_monthly",
                onClick = { activity?.let { onLaunchPlan(it, ProPlanType.MONTHLY) } },
            )
            PlanRowButton(
                title = stringResource(R.string.plan_lifetime),
                price = state.billing.formattedPrices[ProPlanType.LIFETIME.productId] ?: "$59.99",
                highlighted = false,
                tag = "btn_plan_lifetime",
                onClick = { activity?.let { onLaunchPlan(it, ProPlanType.LIFETIME) } },
            )

            ProFooterControls(
                state = state,
                onToggleProPreview = onToggleProPreview,
                onRestorePurchases = onRestorePurchases,
            )
        }
    }
}

@Composable
private fun ProFooterControls(
    state: WorkbenchUiState,
    onToggleProPreview: (Boolean) -> Unit,
    onRestorePurchases: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextButton(
            onClick = onRestorePurchases,
            modifier = Modifier.testTag("btn_restore_purchases"),
        ) {
            Text(stringResource(R.string.action_restore_purchases))
        }
        state.billing.statusMessage?.let { msg ->
            Text(
                text = msg,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
        }
    }
    if (BuildConfig.DEBUG) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.label_debug_pro_preview), style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = stringResource(R.string.desc_debug_pro_preview),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = state.preferences.debugProPreviewEnabled,
                onCheckedChange = onToggleProPreview,
                modifier = Modifier.testTag("switch_pro_preview"),
            )
        }
    }
}

@Composable
private fun PlanRowButton(
    title: String,
    price: String,
    highlighted: Boolean,
    tag: String,
    onClick: () -> Unit,
) {
    if (highlighted) {
        Button(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag(tag),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(title, modifier = Modifier.weight(1f))
                Text(price)
            }
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag(tag),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(title, modifier = Modifier.weight(1f))
                Text(price)
            }
        }
    }
}

@Composable
private fun SettingsAndSyncCard(
    state: WorkbenchUiState,
    onToggleUnitSystem: () -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onSignInGoogle: () -> Unit,
    onSignOutGoogle: () -> Unit,
    onSyncNow: () -> Unit,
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
            Text(stringResource(R.string.title_workbench_settings), style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(stringResource(R.string.label_metric_units), style = MaterialTheme.typography.bodyMedium)
                Switch(
                    checked = state.preferences.unitSystem == UnitSystem.METRIC_CM_KG,
                    onCheckedChange = { onToggleUnitSystem() },
                    modifier = Modifier.testTag("switch_unit_system"),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(stringResource(R.string.label_dynamic_color), style = MaterialTheme.typography.bodyMedium)
                Switch(
                    checked = state.preferences.dynamicColorEnabled,
                    onCheckedChange = onToggleDynamicColor,
                    modifier = Modifier.testTag("switch_dynamic_color"),
                )
            }
            Text(
                text = "${state.cloudAccount.statusMessage} · ${state.preferences.lastSyncedAtLabel}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            CloudSyncActionsRow(
                isSignedIn = state.cloudAccount.userUid != null,
                onSignInGoogle = onSignInGoogle,
                onSignOutGoogle = onSignOutGoogle,
                onSyncNow = onSyncNow,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CloudSyncActionsRow(
    isSignedIn: Boolean,
    onSignInGoogle: () -> Unit,
    onSignOutGoogle: () -> Unit,
    onSyncNow: () -> Unit,
) {
    val context = LocalContext.current
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (!isSignedIn) {
            OutlinedButton(
                onClick = onSignInGoogle,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_google_signin"),
            ) {
                Text(stringResource(R.string.action_google_signin))
            }
        } else {
            OutlinedButton(onClick = onSignOutGoogle, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.action_sign_out))
            }
        }
        OutlinedButton(
            onClick = onSyncNow,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("btn_cloud_sync_now"),
        ) {
            Icon(Icons.Default.CloudSync, contentDescription = null)
            Spacer(Modifier.width(4.dp))
            Text(stringResource(R.string.action_sync_now))
        }
        TextButton(
            onClick = {
                runCatching {
                    context.startActivity(
                        Intent(Intent.ACTION_VIEW, Uri.parse(BuildConfig.PRIVACY_POLICY_URL)),
                    )
                }
            },
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            Icon(Icons.Default.PrivacyTip, contentDescription = null)
            Spacer(Modifier.width(4.dp))
            Text(stringResource(R.string.action_privacy_policy))
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
