package com.example

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.domain.model.AppColorTheme
import com.example.domain.model.FontScaleLevel
import com.example.domain.model.ThemePreference
import com.example.ui.theme.AppTheme
import com.example.ui.theme.KaragahYadgiriTheme
import com.example.ui.theme.themePaletteFor
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ThemeComposeRobolectricTest {

  @get:Rule val composeRule = createComposeRule()

  @Test
  fun `karagah theme dynamically recomposes across all 6 themes 3 modes and 5 font scales`() {
    var activeTheme by mutableStateOf(AppColorTheme.FOREST_GREEN)
    var activeMode by mutableStateOf(ThemePreference.LIGHT)
    var activeFontScale by mutableStateOf(FontScaleLevel.NORMAL)

    var actualPrimary = 0UL
    var actualDark = false
    var actualBodySize = 0f

    composeRule.setContent {
      KaragahYadgiriTheme(
        themePreference = activeMode,
        colorTheme = activeTheme,
        fontScaleLevel = activeFontScale,
      ) {
        actualPrimary = MaterialTheme.colorScheme.primary.value
        actualDark = AppTheme.isDark
        actualBodySize = MaterialTheme.typography.bodyMedium.fontSize.value
      }
    }

    AppColorTheme.entries.forEach { theme ->
      listOf(ThemePreference.LIGHT, ThemePreference.DARK).forEach { mode ->
        FontScaleLevel.entries.forEach { fontScale ->
          activeTheme = theme
          activeMode = mode
          activeFontScale = fontScale
          composeRule.waitForIdle()

          val expectedDark = mode == ThemePreference.DARK
          val expectedPalette = themePaletteFor(theme).colorScheme(expectedDark)
          assertEquals(expectedPalette.primary.value, actualPrimary)
          assertEquals(expectedDark, actualDark)
          assertEquals(13.5f * fontScale.multiplier, actualBodySize, 0.01f)
        }
      }
    }

    // Verify SYSTEM mode resolves cleanly without crashing
    activeMode = ThemePreference.SYSTEM
    composeRule.waitForIdle()
  }
}
