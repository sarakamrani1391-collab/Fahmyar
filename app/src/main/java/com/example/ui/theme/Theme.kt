package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp
import com.example.domain.model.AppColorTheme
import com.example.domain.model.FontScaleLevel
import com.example.domain.model.ThemePreference

val LocalAppSemanticColors = staticCompositionLocalOf<AppSemanticColors> {
  themePaletteFor(AppColorTheme.FOREST_GREEN).lightSemantic
}

val LocalAppColorTheme = staticCompositionLocalOf { AppColorTheme.FOREST_GREEN }

val LocalFontScaleLevel = staticCompositionLocalOf { FontScaleLevel.NORMAL }

val LocalIsDarkTheme = staticCompositionLocalOf { false }

object AppTheme {
  val semanticColors: AppSemanticColors
    @Composable
    @ReadOnlyComposable
    get() = LocalAppSemanticColors.current

  val colorTheme: AppColorTheme
    @Composable
    @ReadOnlyComposable
    get() = LocalAppColorTheme.current

  val fontScaleLevel: FontScaleLevel
    @Composable
    @ReadOnlyComposable
    get() = LocalFontScaleLevel.current

  val isDark: Boolean
    @Composable
    @ReadOnlyComposable
    get() = LocalIsDarkTheme.current
}

val AppShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun KaragahYadgiriTheme(
  themePreference: ThemePreference = ThemePreference.SYSTEM,
  colorTheme: AppColorTheme = AppColorTheme.FOREST_GREEN,
  fontScaleLevel: FontScaleLevel = FontScaleLevel.NORMAL,
  content: @Composable () -> Unit,
) {
  val isDark =
    when (themePreference) {
      ThemePreference.SYSTEM -> isSystemInDarkTheme()
      ThemePreference.LIGHT -> false
      ThemePreference.DARK -> true
    }

  val palette = themePaletteFor(colorTheme)
  val colorScheme = palette.colorScheme(isDark)
  val semanticColors = palette.semanticColors(isDark)
  val typography = scaledTypography(fontScaleLevel)

  CompositionLocalProvider(
    LocalAppSemanticColors provides semanticColors,
    LocalAppColorTheme provides colorTheme,
    LocalFontScaleLevel provides fontScaleLevel,
    LocalIsDarkTheme provides isDark,
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = typography,
      shapes = AppShapes,
      content = content,
    )
  }
}
