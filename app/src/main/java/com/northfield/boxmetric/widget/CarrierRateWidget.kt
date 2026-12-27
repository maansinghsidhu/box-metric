package com.northfield.boxmetric.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.northfield.boxmetric.MainActivity
import com.northfield.boxmetric.R
import com.northfield.boxmetric.data.local.PreferencesStore
import com.northfield.boxmetric.ui.theme.BrandSafetyOrange
import com.northfield.boxmetric.ui.theme.DarkOnSurface
import com.northfield.boxmetric.ui.theme.DarkOnSurfaceVariant
import com.northfield.boxmetric.ui.theme.DarkSecondary
import com.northfield.boxmetric.ui.theme.DarkSurface
import com.northfield.boxmetric.ui.theme.DarkSurfaceContainer

class CarrierRateWidget : GlanceAppWidget() {
    override suspend fun provideGlance(
        context: Context,
        id: GlanceId,
    ) {
        val prefs = PreferencesStore(context).getOnce()
        val measureIntent = Intent(context, MainActivity::class.java).apply {
            action = MainActivity.ACTION_MEASURE_PARCEL
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        provideContent {
            GlanceTheme {
                CarrierRateWidgetContent(
                    appTitle = context.getString(R.string.app_name),
                    parcelLabel = prefs.widgetParcelLabel,
                    carrierSummary = prefs.widgetCarrierSummary,
                    tapHint = context.getString(R.string.widget_tap_measure),
                    launchIntent = measureIntent,
                )
            }
        }
    }

    companion object {
        suspend fun refreshAll(context: Context) {
            runCatching {
                val manager = GlanceAppWidgetManager(context)
                val widget = CarrierRateWidget()
                val ids = manager.getGlanceIds(CarrierRateWidget::class.java)
                ids.forEach { glanceId ->
                    widget.update(context, glanceId)
                }
            }
        }
    }
}

@Composable
private fun CarrierRateWidgetContent(
    appTitle: String,
    parcelLabel: String,
    carrierSummary: String,
    tapHint: String,
    launchIntent: Intent,
) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(DarkSurface))
            .cornerRadius(16.dp)
            .clickable(actionStartActivity(launchIntent))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = appTitle.uppercase(),
                style = TextStyle(
                    color = ColorProvider(BrandSafetyOrange),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
        }
        Spacer(modifier = GlanceModifier.height(6.dp))
        Text(
            text = parcelLabel,
            style = TextStyle(
                color = ColorProvider(DarkOnSurface),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
        )
        Spacer(modifier = GlanceModifier.height(4.dp))
        Text(
            text = carrierSummary,
            style = TextStyle(
                color = ColorProvider(DarkSecondary),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
            ),
            maxLines = 1,
        )
        Spacer(modifier = GlanceModifier.height(8.dp))
        Column(
            modifier = GlanceModifier
                .fillMaxWidth()
                .background(ColorProvider(DarkSurfaceContainer))
                .cornerRadius(8.dp)
                .padding(horizontal = 10.dp, vertical = 6.dp),
        ) {
            Text(
                text = tapHint,
                style = TextStyle(
                    color = ColorProvider(DarkOnSurfaceVariant),
                    fontSize = 11.sp,
                ),
                maxLines = 1,
            )
        }
    }
}

class CarrierRateWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CarrierRateWidget()
}
