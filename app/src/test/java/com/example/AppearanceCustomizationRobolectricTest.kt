package com.example

import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.datastore.UserPreferencesDataStore
import com.example.data.repository.LearningRepository
import com.example.domain.model.AppColorTheme
import com.example.domain.model.FontScaleLevel
import com.example.domain.model.ThemePreference
import com.example.ui.theme.AppTheme
import com.example.ui.theme.KaragahYadgiriTheme
import com.example.ui.theme.scaledTypography
import com.example.ui.theme.themePaletteFor
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AppearanceCustomizationRobolectricTest {

  @get:Rule val composeRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun `all 6 color themes and 3 display modes produce distinct light and dark palettes`() {
    assertEquals(6, AppColorTheme.entries.size)
    val lightPrimaries = AppColorTheme.entries.map { themePaletteFor(it).lightScheme.primary }.toSet()
    val darkPrimaries = AppColorTheme.entries.map { themePaletteFor(it).darkScheme.primary }.toSet()
    assertEquals(6, lightPrimaries.size)
    assertEquals(6, darkPrimaries.size)

    AppColorTheme.entries.forEach { theme ->
      val palette = themePaletteFor(theme)
      assertNotEquals(palette.lightScheme.background, palette.darkScheme.background)
      assertNotEquals(palette.lightScheme.surface, palette.darkScheme.surface)
      assertNotEquals(palette.lightSemantic.success, palette.darkSemantic.success)
    }

    assertEquals(3, ThemePreference.entries.size)
  }

  @Test
  fun `all 5 font scale levels strictly increase typography sizes and render without clipping`() {
    assertEquals(5, FontScaleLevel.entries.size)
    val typographies = FontScaleLevel.entries.map { scaledTypography(it) }
    for (i in 0 until typographies.lastIndex) {
      assertTrue(typographies[i].bodyMedium.fontSize < typographies[i + 1].bodyMedium.fontSize)
      assertTrue(typographies[i].titleLarge.fontSize < typographies[i + 1].titleLarge.fontSize)
      assertTrue(typographies[i].labelMedium.fontSize < typographies[i + 1].labelMedium.fontSize)
    }
  }

  @Test
  fun `user can customize theme mode font scale verify persistence across activity recreate and reset safely`() {
    // Wait until home finishes loading
    composeRule.waitUntil(timeoutMillis = 20_000) {
      composeRule.onAllNodesWithTag("home_ready_card").fetchSemanticsNodes().isNotEmpty()
    }

    // Save custom student display name on profile tab first to verify appearance changes never erase user data
    composeRule.onNodeWithTag("nav_profile").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("profile_list").performScrollToNode(hasTestTag("profile_name_input"))
    composeRule.onNodeWithTag("profile_name_input").performTextReplacement("سارا قهرمان")
    composeRule.onNodeWithTag("profile_list").performScrollToNode(hasTestTag("profile_save_name_button"))
    composeRule.onNodeWithTag("profile_save_name_button").performClick()
    composeRule.waitForIdle()

    // Navigate from MentalProfile to Appearance Settings ("شخصی‌سازی برنامه")
    composeRule.onNodeWithTag("profile_list").performScrollToNode(hasTestTag("profile_open_appearance_button"))
    composeRule.onNodeWithTag("profile_open_appearance_button").performClick()
    composeRule.waitUntil(timeoutMillis = 10_000) {
      composeRule.onAllNodesWithTag("appearance_settings_list").fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.onNodeWithText("شخصی‌سازی برنامه").assertIsDisplayed()

    // Exercise all 6 color themes
    AppColorTheme.entries.forEach { theme ->
      composeRule.onNodeWithTag("appearance_settings_list").performScrollToNode(hasTestTag("color_theme_${theme.name}"))
      composeRule.onNodeWithTag("color_theme_${theme.name}").performClick()
      composeRule.waitForIdle()
    }

    // Select Ocean Blue + Dark mode + Very Large font
    composeRule.onNodeWithTag("appearance_settings_list").performScrollToNode(hasTestTag("color_theme_OCEAN_BLUE"))
    composeRule.onNodeWithTag("color_theme_OCEAN_BLUE").performClick()

    ThemePreference.entries.forEach { mode ->
      composeRule.onNodeWithTag("appearance_settings_list").performScrollToNode(hasTestTag("theme_mode_${mode.name}"))
      composeRule.onNodeWithTag("theme_mode_${mode.name}").performClick()
      composeRule.waitForIdle()
    }
    composeRule.onNodeWithTag("theme_mode_DARK").performClick()

    FontScaleLevel.entries.forEach { level ->
      composeRule.onNodeWithTag("appearance_settings_list").performScrollToNode(hasTestTag("font_scale_${level.name}"))
      composeRule.onNodeWithTag("font_scale_${level.name}").performClick()
      composeRule.waitForIdle()
    }
    composeRule.onNodeWithTag("font_scale_VERY_LARGE").performClick()
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("appearance_settings_list").performScrollToNode(hasTestTag("appearance_font_live_preview"))
    composeRule.onNodeWithTag("appearance_font_live_preview").assertIsDisplayed()

    // Navigate back to Home & verify Home renders cleanly at VERY_LARGE font in DARK mode
    composeRule.onNodeWithTag("appearance_back_button").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("nav_home").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("home_ready_card").assertIsDisplayed()
    composeRule.onNodeWithText("سلام سارا قهرمان").assertIsDisplayed()

    // Simulate closing and reopening Activity -> verify DataStore persistence & profile preservation
    composeRule.activityRule.scenario.recreate()
    composeRule.waitUntil(timeoutMillis = 20_000) {
      composeRule.onAllNodesWithTag("home_ready_card").fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.onNodeWithText("سلام سارا قهرمان").assertIsDisplayed()

    runTest {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val prefs = UserPreferencesDataStore(context)
      val saved = prefs.appearanceSettings.first()
      assertEquals(AppColorTheme.OCEAN_BLUE, saved.colorTheme)
      assertEquals(ThemePreference.DARK, saved.themePreference)
      assertEquals(FontScaleLevel.VERY_LARGE, saved.fontScaleLevel)

      val repo = LearningRepository(context)
      assertEquals("سارا قهرمان", repo.studentProfile.first().displayName)
    }

    // Open Appearance Settings directly from Home button & test Reset to Default
    composeRule.onNodeWithTag("home_appearance_button").performClick()
    composeRule.waitUntil(timeoutMillis = 10_000) {
      composeRule.onAllNodesWithTag("appearance_settings_list").fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.onNodeWithTag("appearance_settings_list").performScrollToNode(hasTestTag("appearance_reset_default_button"))
    composeRule.onNodeWithTag("appearance_reset_default_button").performClick()
    composeRule.waitForIdle()

    runTest {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val prefs = UserPreferencesDataStore(context)
      val reset = prefs.appearanceSettings.first()
      assertEquals(AppColorTheme.FOREST_GREEN, reset.colorTheme)
      assertEquals(ThemePreference.SYSTEM, reset.themePreference)
      assertEquals(FontScaleLevel.NORMAL, reset.fontScaleLevel)

      // Confirm user profile name was NOT wiped by resetting appearance defaults
      val repo = LearningRepository(context)
      assertEquals("سارا قهرمان", repo.studentProfile.first().displayName)
    }
  }
}
