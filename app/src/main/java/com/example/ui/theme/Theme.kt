package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.domain.model.ThemePreference

private val LightColorScheme =
  lightColorScheme(
    primary = OlivePrimary,
    onPrimary = Color.White,
    primaryContainer = OliveLightContainer,
    onPrimaryContainer = OnOliveLightContainer,
    secondary = SageSecondary,
    onSecondary = Color.White,
    secondaryContainer = SageContainer,
    onSecondaryContainer = OnSageContainer,
    tertiary = ClueGoldTertiary,
    onTertiary = Color.White,
    tertiaryContainer = ClueGoldContainer,
    onTertiaryContainer = OnClueGoldContainer,
    background = WarmWhiteBackground,
    onBackground = TextPrimaryLight,
    surface = CardWhiteSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = SoftSageSurface,
    onSurfaceVariant = TextSecondaryLight,
    outline = SoftOutline,
    error = StatusError,
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = OlivePrimaryDark,
    onPrimary = OnOlivePrimaryDark,
    primaryContainer = OliveContainerDark,
    onPrimaryContainer = OnOliveContainerDark,
    secondary = SageSecondaryDark,
    onSecondary = OnOlivePrimaryDark,
    secondaryContainer = SageContainerDark,
    onSecondaryContainer = OnSageContainerDark,
    tertiary = ClueGoldDark,
    onTertiary = OnClueGoldContainer,
    tertiaryContainer = ClueGoldContainerDark,
    onTertiaryContainer = ClueGoldContainer,
    background = DarkBackground,
    onBackground = TextPrimaryDark,
    surface = DarkSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = TextSecondaryDark,
    outline = DarkOutline,
    error = Color(0xFFFF8989),
  )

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
  content: @Composable () -> Unit,
) {
  val isDark =
    when (themePreference) {
      ThemePreference.SYSTEM -> isSystemInDarkTheme()
      ThemePreference.LIGHT -> false
      ThemePreference.DARK -> true
    }

  val colorScheme = if (isDark) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = AppTypography,
    shapes = AppShapes,
    content = content,
  )
}
