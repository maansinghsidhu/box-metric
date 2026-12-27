package com.northfield.boxmetric.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.northfield.boxmetric.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class BoxMetricRobolectricUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun coldStartDisplaysCalibratorAndSavesParcelIntoCutdownWorkbench() {
        composeRule.onNodeWithTag("canvas_homography_calibrator").assertIsDisplayed()
        composeRule.onNodeWithTag("txt_live_dimensions").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("btn_load_sample").performScrollTo().performClick()
        composeRule.onNodeWithTag("btn_lock_parcel").performScrollTo().performClick()

        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("canvas_3d_box_unfold").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("txt_volume_girth").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("canvas_3d_box_unfold").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("txt_cutdown_savings_usd").assertExists()
    }

    @Test
    fun unitToggleSwitchesImperialAndMetric() {
        composeRule.onNodeWithTag("btn_header_unit_toggle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("txt_live_dimensions")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextContains("cm", substring = true)
    }

    @Test
    fun proPreviewUnlocksAiPackerOfflineHeuristic() {
        composeRule.onNodeWithTag("nav_logbook").performClick()
        composeRule.onNodeWithTag("switch_pro_preview").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("nav_batch_ai").performClick()
        composeRule.onNodeWithTag("btn_run_ai_packer").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("card_ai_result").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("card_ai_result").performScrollTo().assertIsDisplayed()
    }
}
