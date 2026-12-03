package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.model.FontScaleLevel

val VazirmatnFontFamily = FontFamily(
  Font(R.font.vazirmatn, FontWeight.Normal),
  Font(R.font.vazirmatn, FontWeight.Medium),
  Font(R.font.vazirmatn, FontWeight.SemiBold),
  Font(R.font.vazirmatn, FontWeight.Bold),
)

private fun scaledStyle(
  fontWeight: FontWeight,
  sizeSp: Float,
  lineHeightSp: Float,
  scale: Float,
): TextStyle =
  TextStyle(
    fontFamily = VazirmatnFontFamily,
    fontWeight = fontWeight,
    fontSize = (sizeSp * scale).sp,
    lineHeight = (lineHeightSp * scale).sp,
  )

fun scaledTypography(fontScaleLevel: FontScaleLevel): Typography {
  val scale = fontScaleLevel.multiplier
  return Typography(
    displayLarge = scaledStyle(FontWeight.Bold, 34f, 44f, scale),
    displayMedium = scaledStyle(FontWeight.Bold, 30f, 40f, scale),
    displaySmall = scaledStyle(FontWeight.Bold, 26f, 36f, scale),
    headlineLarge = scaledStyle(FontWeight.Bold, 24f, 34f, scale),
    headlineMedium = scaledStyle(FontWeight.Bold, 21f, 31f, scale),
    headlineSmall = scaledStyle(FontWeight.Bold, 18.5f, 27.5f, scale),
    titleLarge = scaledStyle(FontWeight.SemiBold, 17.5f, 26f, scale),
    titleMedium = scaledStyle(FontWeight.SemiBold, 15.5f, 23.5f, scale),
    titleSmall = scaledStyle(FontWeight.Medium, 14f, 21f, scale),
    bodyLarge = scaledStyle(FontWeight.Normal, 15f, 25f, scale),
    bodyMedium = scaledStyle(FontWeight.Normal, 13.5f, 22f, scale),
    bodySmall = scaledStyle(FontWeight.Normal, 12f, 19f, scale),
    labelLarge = scaledStyle(FontWeight.SemiBold, 13.5f, 19.5f, scale),
    labelMedium = scaledStyle(FontWeight.Medium, 12f, 16.5f, scale),
    labelSmall = scaledStyle(FontWeight.Medium, 11f, 15f, scale),
  )
}

val AppTypography = scaledTypography(FontScaleLevel.NORMAL)
