package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MainActivityRobolectricTest {

  @get:Rule val composeRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun `main activity loads grade 9 math home and navigates across all 4 tabs`() {
    composeRule.waitUntil(timeoutMillis = 20_000) {
      composeRule.onAllNodesWithTag("home_ready_card").fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.onNodeWithTag("home_ready_card").assertIsDisplayed()

    composeRule
      .onNodeWithTag("home_list")
      .performScrollToNode(hasTestTag("home_chapter_math9_ch1"))
    composeRule.onNodeWithTag("home_chapter_math9_ch1").assertIsDisplayed()

    composeRule
      .onNodeWithTag("home_list")
      .performScrollToNode(hasTestTag("home_chapter_math9_ch4"))
    composeRule.onNodeWithTag("home_chapter_math9_ch4").assertIsDisplayed()

    composeRule
      .onNodeWithTag("home_list")
      .performScrollToNode(hasTestTag("home_chapter_math9_ch8"))
    composeRule.onNodeWithTag("home_chapter_math9_ch8").assertIsDisplayed()

    composeRule.onNodeWithTag("nav_teach").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("teach_item_teach_ch1_01").assertIsDisplayed()

    composeRule.onNodeWithTag("nav_case_room").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("caseroom_filter_all").assertIsDisplayed()

    composeRule.onNodeWithTag("nav_profile").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("profile_export_pdf_button").assertIsDisplayed()
  }
}
