package com.northfield.boxmetric.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.northfield.boxmetric.domain.model.UnitSystem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.boxMetricDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "boxmetric_prefs",
)

data class UserPreferences(
    val unitSystem: UnitSystem = UnitSystem.IMPERIAL_IN_LB,
    val dynamicColorEnabled: Boolean = false,
    val debugProPreviewEnabled: Boolean = false,
    val widgetParcelLabel: String = "12 × 9 × 6 in",
    val widgetCarrierSummary: String = "USPS 4 lb · $10.75",
    val lastSyncedAtLabel: String = "Not synced",
)

class PreferencesStore(
    private val context: Context,
) {
    private object Keys {
        val UNIT_SYSTEM = stringPreferencesKey("unit_system")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val DEBUG_PRO_PREVIEW = booleanPreferencesKey("debug_pro_preview")
        val WIDGET_LABEL = stringPreferencesKey("widget_label")
        val WIDGET_SUMMARY = stringPreferencesKey("widget_summary")
        val LAST_SYNCED = stringPreferencesKey("last_synced")
    }

    val preferencesFlow: Flow<UserPreferences> = context.boxMetricDataStore.data.map { prefs ->
        UserPreferences(
            unitSystem = prefs[Keys.UNIT_SYSTEM]
                ?.let { runCatching { UnitSystem.valueOf(it) }.getOrNull() }
                ?: UnitSystem.IMPERIAL_IN_LB,
            dynamicColorEnabled = prefs[Keys.DYNAMIC_COLOR] ?: false,
            debugProPreviewEnabled = prefs[Keys.DEBUG_PRO_PREVIEW] ?: false,
            widgetParcelLabel = prefs[Keys.WIDGET_LABEL] ?: "12 × 9 × 6 in",
            widgetCarrierSummary = prefs[Keys.WIDGET_SUMMARY] ?: "USPS 4 lb · $10.75",
            lastSyncedAtLabel = prefs[Keys.LAST_SYNCED] ?: "Not synced",
        )
    }

    suspend fun getOnce(): UserPreferences = withContext(Dispatchers.IO) {
        preferencesFlow.first()
    }

    suspend fun setUnitSystem(system: UnitSystem) {
        withContext(Dispatchers.IO) {
            context.boxMetricDataStore.edit { prefs ->
                prefs[Keys.UNIT_SYSTEM] = system.name
            }
        }
    }

    suspend fun setDynamicColorEnabled(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.boxMetricDataStore.edit { prefs ->
                prefs[Keys.DYNAMIC_COLOR] = enabled
            }
        }
    }

    suspend fun setDebugProPreviewEnabled(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.boxMetricDataStore.edit { prefs ->
                prefs[Keys.DEBUG_PRO_PREVIEW] = enabled
            }
        }
    }

    suspend fun updateWidgetSnapshot(
        parcelLabel: String,
        carrierSummary: String,
    ) {
        withContext(Dispatchers.IO) {
            context.boxMetricDataStore.edit { prefs ->
                prefs[Keys.WIDGET_LABEL] = parcelLabel
                prefs[Keys.WIDGET_SUMMARY] = carrierSummary
            }
        }
    }

    suspend fun setLastSyncedLabel(label: String) {
        withContext(Dispatchers.IO) {
            context.boxMetricDataStore.edit { prefs ->
                prefs[Keys.LAST_SYNCED] = label
            }
        }
    }
}
