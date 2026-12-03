package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.domain.model.AppColorTheme

@Immutable
data class AppSemanticColors(
  val success: Color,
  val onSuccess: Color,
  val successContainer: Color,
  val onSuccessContainer: Color,
  val warning: Color,
  val onWarning: Color,
  val warningContainer: Color,
  val onWarningContainer: Color,
  val info: Color,
  val onInfo: Color,
  val infoContainer: Color,
  val onInfoContainer: Color,
  val chartGridLine: Color,
)

@Immutable
data class ThemePaletteSpec(
  val theme: AppColorTheme,
  val lightScheme: ColorScheme,
  val darkScheme: ColorScheme,
  val lightSemantic: AppSemanticColors,
  val darkSemantic: AppSemanticColors,
) {
  fun colorScheme(isDark: Boolean): ColorScheme = if (isDark) darkScheme else lightScheme
  fun semanticColors(isDark: Boolean): AppSemanticColors = if (isDark) darkSemantic else lightSemantic
}

private val DefaultLightSemantic =
  AppSemanticColors(
    success = Color(0xFF1F7A3E),
    onSuccess = Color.White,
    successContainer = Color(0xFFD6F5DF),
    onSuccessContainer = Color(0xFF063315),
    warning = Color(0xFFB56A07),
    onWarning = Color.White,
    warningContainer = Color(0xFFFFEBC8),
    onWarningContainer = Color(0xFF3A1E00),
    info = Color(0xFF1D668A),
    onInfo = Color.White,
    infoContainer = Color(0xFFD5EEFA),
    onInfoContainer = Color(0xFF042B3E),
    chartGridLine = Color(0xFFD6E0D6),
  )

private val DefaultDarkSemantic =
  AppSemanticColors(
    success = Color(0xFF7BE39B),
    onSuccess = Color(0xFF073918),
    successContainer = Color(0xFF134D25),
    onSuccessContainer = Color(0xFFC2F7D2),
    warning = Color(0xFFFFC166),
    onWarning = Color(0xFF3D2200),
    warningContainer = Color(0xFF563400),
    onWarningContainer = Color(0xFFFFE0B2),
    info = Color(0xFF7BD0F7),
    onInfo = Color(0xFF043045),
    infoContainer = Color(0xFF114761),
    onInfoContainer = Color(0xFFC8EAFA),
    chartGridLine = Color(0xFF3A463B),
  )

// ۱. تم سبز جنگلی (پیش‌فرض برنامه)
private val ForestGreenPalette =
  ThemePaletteSpec(
    theme = AppColorTheme.FOREST_GREEN,
    lightScheme =
      lightColorScheme(
        primary = Color(0xFF2D603D),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFD4EEDB),
        onPrimaryContainer = Color(0xFF0D2B17),
        secondary = Color(0xFF527358),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFE3EFE5),
        onSecondaryContainer = Color(0xFF152919),
        tertiary = Color(0xFFB07C1B),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFFAECCD),
        onTertiaryContainer = Color(0xFF332000),
        background = Color(0xFFF6FAF6),
        onBackground = Color(0xFF141E16),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF141E16),
        surfaceVariant = Color(0xFFEDF3ED),
        onSurfaceVariant = Color(0xFF49594C),
        outline = Color(0xFFC9D7CB),
        error = Color(0xFFC63636),
        onError = Color.White,
        errorContainer = Color(0xFFFDE2E2),
        onErrorContainer = Color(0xFF470808),
      ),
    darkScheme =
      darkColorScheme(
        primary = Color(0xFF8FD8A5),
        onPrimary = Color(0xFF0C3219),
        primaryContainer = Color(0xFF1F4B2D),
        onPrimaryContainer = Color(0xFFC9F2D4),
        secondary = Color(0xFFA7CCB0),
        onSecondary = Color(0xFF172E1E),
        secondaryContainer = Color(0xFF283D2E),
        onSecondaryContainer = Color(0xFFD5EBD9),
        tertiary = Color(0xFFE9BF67),
        onTertiary = Color(0xFF3B2600),
        tertiaryContainer = Color(0xFF543903),
        onTertiaryContainer = Color(0xFFFAECCD),
        background = Color(0xFF0E1510),
        onBackground = Color(0xFFE8F0E9),
        surface = Color(0xFF162019),
        onSurface = Color(0xFFE8F0E9),
        surfaceVariant = Color(0xFF212E24),
        onSurfaceVariant = Color(0xFFADC0B1),
        outline = Color(0xFF394B3D),
        error = Color(0xFFFF8F8F),
        onError = Color(0xFF4B0909),
        errorContainer = Color(0xFF661818),
        onErrorContainer = Color(0xFFFFDCDC),
      ),
    lightSemantic = DefaultLightSemantic.copy(chartGridLine = Color(0xFFCFDCD1)),
    darkSemantic = DefaultDarkSemantic.copy(chartGridLine = Color(0xFF314235)),
  )

// ۲. تم آبی اقیانوسی
private val OceanBluePalette =
  ThemePaletteSpec(
    theme = AppColorTheme.OCEAN_BLUE,
    lightScheme =
      lightColorScheme(
        primary = Color(0xFF0C6188),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFCFEBFB),
        onPrimaryContainer = Color(0xFF05273A),
        secondary = Color(0xFF3B6E84),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFE0EEF5),
        onSecondaryContainer = Color(0xFF112936),
        tertiary = Color(0xFFBA6824),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFFFE5CF),
        onTertiaryContainer = Color(0xFF3A1900),
        background = Color(0xFFF4F9FC),
        onBackground = Color(0xFF101D24),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF101D24),
        surfaceVariant = Color(0xFFE9F2F7),
        onSurfaceVariant = Color(0xFF475B66),
        outline = Color(0xFFC5D7E2),
        error = Color(0xFFC63636),
        onError = Color.White,
        errorContainer = Color(0xFFFDE2E2),
        onErrorContainer = Color(0xFF470808),
      ),
    darkScheme =
      darkColorScheme(
        primary = Color(0xFF7BCBF0),
        onPrimary = Color(0xFF062F44),
        primaryContainer = Color(0xFF134863),
        onPrimaryContainer = Color(0xFFC9EAFA),
        secondary = Color(0xFF9AC5D8),
        onSecondary = Color(0xFF102A36),
        secondaryContainer = Color(0xFF213C4A),
        onSecondaryContainer = Color(0xFFD4EAF4),
        tertiary = Color(0xFFF4B37A),
        onTertiary = Color(0xFF3E1C00),
        tertiaryContainer = Color(0xFF5C3008),
        onTertiaryContainer = Color(0xFFFFE5CF),
        background = Color(0xFF0C151A),
        onBackground = Color(0xFFE5EFF5),
        surface = Color(0xFF132027),
        onSurface = Color(0xFFE5EFF5),
        surfaceVariant = Color(0xFF1D2E38),
        onSurfaceVariant = Color(0xFFA7BECB),
        outline = Color(0xFF354A57),
        error = Color(0xFFFF8F8F),
        onError = Color(0xFF4B0909),
        errorContainer = Color(0xFF661818),
        onErrorContainer = Color(0xFFFFDCDC),
      ),
    lightSemantic = DefaultLightSemantic.copy(chartGridLine = Color(0xFFCBDBE4)),
    darkSemantic = DefaultDarkSemantic.copy(chartGridLine = Color(0xFF2F434F)),
  )

// ۳. تم نارنجی گرم
private val WarmOrangePalette =
  ThemePaletteSpec(
    theme = AppColorTheme.WARM_ORANGE,
    lightScheme =
      lightColorScheme(
        primary = Color(0xFFC24E17),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFDFD0),
        onPrimaryContainer = Color(0xFF3B1200),
        secondary = Color(0xFF885942),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFF8E8DF),
        onSecondaryContainer = Color(0xFF331B0E),
        tertiary = Color(0xFF2F6F60),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFD2EFE7),
        onTertiaryContainer = Color(0xFF062C23),
        background = Color(0xFFFDF8F5),
        onBackground = Color(0xFF231711),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF231711),
        surfaceVariant = Color(0xFFF7ECE5),
        onSurfaceVariant = Color(0xFF634F45),
        outline = Color(0xFFE4CFC3),
        error = Color(0xFFC43131),
        onError = Color.White,
        errorContainer = Color(0xFFFDE2E2),
        onErrorContainer = Color(0xFF470808),
      ),
    darkScheme =
      darkColorScheme(
        primary = Color(0xFFFFB491),
        onPrimary = Color(0xFF491800),
        primaryContainer = Color(0xFF6D2A09),
        onPrimaryContainer = Color(0xFFFFDFD0),
        secondary = Color(0xFFE2B8A2),
        onSecondary = Color(0xFF381E11),
        secondaryContainer = Color(0xFF4B2F21),
        onSecondaryContainer = Color(0xFFF7E4DA),
        tertiary = Color(0xFF8FD2C1),
        onTertiary = Color(0xFF073228),
        tertiaryContainer = Color(0xFF194B3F),
        onTertiaryContainer = Color(0xFFCDECE4),
        background = Color(0xFF18110D),
        onBackground = Color(0xFFF5EAE4),
        surface = Color(0xFF221914),
        onSurface = Color(0xFFF5EAE4),
        surfaceVariant = Color(0xFF30231C),
        onSurfaceVariant = Color(0xFFCEB9AE),
        outline = Color(0xFF513F35),
        error = Color(0xFFFF8F8F),
        onError = Color(0xFF4B0909),
        errorContainer = Color(0xFF661818),
        onErrorContainer = Color(0xFFFFDCDC),
      ),
    lightSemantic = DefaultLightSemantic.copy(chartGridLine = Color(0xFFE5D5CC)),
    darkSemantic = DefaultDarkSemantic.copy(chartGridLine = Color(0xFF493930)),
  )

// ۴. تم بنفش یاسی
private val LilacPurplePalette =
  ThemePaletteSpec(
    theme = AppColorTheme.LILAC_PURPLE,
    lightScheme =
      lightColorScheme(
        primary = Color(0xFF6646A6),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFE9DEFF),
        onPrimaryContainer = Color(0xFF210B4D),
        secondary = Color(0xFF6F5B88),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFEFE8F8),
        onSecondaryContainer = Color(0xFF271B37),
        tertiary = Color(0xFF22756F),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFD0F0ED),
        onTertiaryContainer = Color(0xFF042C29),
        background = Color(0xFFFAF8FD),
        onBackground = Color(0xFF1B1624),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF1B1624),
        surfaceVariant = Color(0xFFF1ECF8),
        onSurfaceVariant = Color(0xFF564C64),
        outline = Color(0xFFD8CEE6),
        error = Color(0xFFC63646),
        onError = Color.White,
        errorContainer = Color(0xFFFDE2E5),
        onErrorContainer = Color(0xFF470810),
      ),
    darkScheme =
      darkColorScheme(
        primary = Color(0xFFCDBBFF),
        onPrimary = Color(0xFF2D1262),
        primaryContainer = Color(0xFF472A80),
        onPrimaryContainer = Color(0xFFE9DEFF),
        secondary = Color(0xFFCBB8E2),
        onSecondary = Color(0xFF2B1E3D),
        secondaryContainer = Color(0xFF3E3052),
        onSecondaryContainer = Color(0xFFEDE4FA),
        tertiary = Color(0xFF8BD6D0),
        onTertiary = Color(0xFF04322E),
        tertiaryContainer = Color(0xFF144B47),
        onTertiaryContainer = Color(0xFFC8EEEC),
        background = Color(0xFF13101B),
        onBackground = Color(0xFFEDE8F5),
        surface = Color(0xFF1C1726),
        onSurface = Color(0xFFEDE8F5),
        surfaceVariant = Color(0xFF282236),
        onSurfaceVariant = Color(0xFFBFB4CF),
        outline = Color(0xFF463D59),
        error = Color(0xFFFF8FA0),
        onError = Color(0xFF4B0912),
        errorContainer = Color(0xFF661822),
        onErrorContainer = Color(0xFFFFDCE0),
      ),
    lightSemantic = DefaultLightSemantic.copy(chartGridLine = Color(0xFFD9D1E5)),
    darkSemantic = DefaultDarkSemantic.copy(chartGridLine = Color(0xFF3E364F)),
  )

// ۵. تم صورتی مرجانی
private val CoralPinkPalette =
  ThemePaletteSpec(
    theme = AppColorTheme.CORAL_PINK,
    lightScheme =
      lightColorScheme(
        primary = Color(0xFFB93A5C),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFD9E2),
        onPrimaryContainer = Color(0xFF3E0618),
        secondary = Color(0xFF875260),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFF8E6EB),
        onSecondaryContainer = Color(0xFF33141D),
        tertiary = Color(0xFF2E6E78),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFD1EFF4),
        onTertiaryContainer = Color(0xFF042A30),
        background = Color(0xFFFDF7F9),
        onBackground = Color(0xFF231519),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF231519),
        surfaceVariant = Color(0xFFF7EBEF),
        onSurfaceVariant = Color(0xFF634B52),
        outline = Color(0xFFE5CDD4),
        error = Color(0xFFB82828),
        onError = Color.White,
        errorContainer = Color(0xFFFDE0E0),
        onErrorContainer = Color(0xFF470808),
      ),
    darkScheme =
      darkColorScheme(
        primary = Color(0xFFFFAEC1),
        onPrimary = Color(0xFF4D091D),
        primaryContainer = Color(0xFF731C35),
        onPrimaryContainer = Color(0xFFFFD9E2),
        secondary = Color(0xFFE3B3C0),
        onSecondary = Color(0xFF3A1822),
        secondaryContainer = Color(0xFF4E2A35),
        onSecondaryContainer = Color(0xFFF7E2E8),
        tertiary = Color(0xFF93D1DB),
        onTertiary = Color(0xFF063037),
        tertiaryContainer = Color(0xFF194B53),
        onTertiaryContainer = Color(0xFFCDECF1),
        background = Color(0xFF191013),
        onBackground = Color(0xFFF5E9EC),
        surface = Color(0xFF23181C),
        onSurface = Color(0xFFF5E9EC),
        surfaceVariant = Color(0xFF312227),
        onSurfaceVariant = Color(0xFFCDB5BC),
        outline = Color(0xFF533B42),
        error = Color(0xFFFF8F8F),
        onError = Color(0xFF4B0909),
        errorContainer = Color(0xFF661818),
        onErrorContainer = Color(0xFFFFDCDC),
      ),
    lightSemantic = DefaultLightSemantic.copy(chartGridLine = Color(0xFFE5CFD6)),
    darkSemantic = DefaultDarkSemantic.copy(chartGridLine = Color(0xFF4B373E)),
  )

// ۶. تم خاکستری مینیمال
private val MinimalGrayPalette =
  ThemePaletteSpec(
    theme = AppColorTheme.MINIMAL_GRAY,
    lightScheme =
      lightColorScheme(
        primary = Color(0xFF39424A),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFDFE5EA),
        onPrimaryContainer = Color(0xFF11161B),
        secondary = Color(0xFF5C666F),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFEAEFF2),
        onSecondaryContainer = Color(0xFF1B2025),
        tertiary = Color(0xFF8C6B35),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFF5E9D3),
        onTertiaryContainer = Color(0xFF2D2006),
        background = Color(0xFFF6F7F9),
        onBackground = Color(0xFF15181C),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF15181C),
        surfaceVariant = Color(0xFFECEFF2),
        onSurfaceVariant = Color(0xFF525A62),
        outline = Color(0xFFCFD6DC),
        error = Color(0xFFC63636),
        onError = Color.White,
        errorContainer = Color(0xFFFDE2E2),
        onErrorContainer = Color(0xFF470808),
      ),
    darkScheme =
      darkColorScheme(
        primary = Color(0xFFC5CFD8),
        onPrimary = Color(0xFF171E24),
        primaryContainer = Color(0xFF2E3740),
        onPrimaryContainer = Color(0xFFE3E9EE),
        secondary = Color(0xFFB3BCC4),
        onSecondary = Color(0xFF1D2329),
        secondaryContainer = Color(0xFF2F363D),
        onSecondaryContainer = Color(0xFFE0E6EB),
        tertiary = Color(0xFFE0C08B),
        onTertiary = Color(0xFF342407),
        tertiaryContainer = Color(0xFF4D3812),
        onTertiaryContainer = Color(0xFFF5E9D3),
        background = Color(0xFF101214),
        onBackground = Color(0xFFE8ECEF),
        surface = Color(0xFF181B1F),
        onSurface = Color(0xFFE8ECEF),
        surfaceVariant = Color(0xFF23282E),
        onSurfaceVariant = Color(0xFFB2BAC2),
        outline = Color(0xFF3D444C),
        error = Color(0xFFFF8F8F),
        onError = Color(0xFF4B0909),
        errorContainer = Color(0xFF661818),
        onErrorContainer = Color(0xFFFFDCDC),
      ),
    lightSemantic = DefaultLightSemantic.copy(chartGridLine = Color(0xFFD2D8DD)),
    darkSemantic = DefaultDarkSemantic.copy(chartGridLine = Color(0xFF363D44)),
  )

fun themePaletteFor(colorTheme: AppColorTheme): ThemePaletteSpec =
  when (colorTheme) {
    AppColorTheme.FOREST_GREEN -> ForestGreenPalette
    AppColorTheme.OCEAN_BLUE -> OceanBluePalette
    AppColorTheme.WARM_ORANGE -> WarmOrangePalette
    AppColorTheme.LILAC_PURPLE -> LilacPurplePalette
    AppColorTheme.CORAL_PINK -> CoralPinkPalette
    AppColorTheme.MINIMAL_GRAY -> MinimalGrayPalette
  }
