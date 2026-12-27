package com.northfield.boxmetric

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.boxmetric.ui.BoxMetricWorkbenchApp
import com.northfield.boxmetric.ui.MainViewModel
import com.northfield.boxmetric.ui.WorkbenchMode
import com.northfield.boxmetric.ui.theme.BoxMetricTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleLaunchAction(intent)

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            BoxMetricTheme(dynamicColor = uiState.preferences.dynamicColorEnabled) {
                BoxMetricWorkbenchApp(
                    state = uiState,
                    viewModel = viewModel,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleLaunchAction(intent)
    }

    override fun onResume() {
        super.onResume()
        viewModel.onResumeLifecycle()
    }

    private fun handleLaunchAction(intent: Intent?) {
        when (intent?.action) {
            ACTION_MEASURE_PARCEL -> viewModel.onAction(
                com.northfield.boxmetric.ui.WorkbenchAction.SetMode(WorkbenchMode.CALIBRATE),
            )
            ACTION_CUTDOWN_SIM -> viewModel.onAction(
                com.northfield.boxmetric.ui.WorkbenchAction.SetMode(WorkbenchMode.RATES_CUTDOWN),
            )
            ACTION_AI_PACKER -> viewModel.onAction(
                com.northfield.boxmetric.ui.WorkbenchAction.SetMode(WorkbenchMode.BATCH_AI),
            )
        }
    }

    companion object {
        const val ACTION_MEASURE_PARCEL = "com.northfield.boxmetric.ACTION_MEASURE_PARCEL"
        const val ACTION_CUTDOWN_SIM = "com.northfield.boxmetric.ACTION_CUTDOWN_SIM"
        const val ACTION_AI_PACKER = "com.northfield.boxmetric.ACTION_AI_PACKER"
    }
}
