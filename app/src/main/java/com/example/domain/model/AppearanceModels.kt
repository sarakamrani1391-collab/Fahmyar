package com.example.domain.model

/**
 * شش تم رنگی هماهنگ برنامه «کارآگاه یادگیری»
 */
enum class AppColorTheme(
  val titleFa: String,
  val subtitleFa: String,
) {
  FOREST_GREEN("سبز جنگلی", "آرام و متمرکز با الهام از طبیعت"),
  OCEAN_BLUE("آبی اقیانوسی", "شفاف و علمی با آرامش آبی دریایی"),
  WARM_ORANGE("نارنجی گرم", "پرانرژی و انگیزه‌بخش با گرمای کهربایی"),
  LILAC_PURPLE("بنفش یاسی", "خلاقانه و دل‌نشین با سایه یاسی"),
  CORAL_PINK("صورتی مرجانی", "ملایم و صمیمی با درخشش مرجانی"),
  MINIMAL_GRAY("خاکستری مینیمال", "ساده، مدرن و بدون حواس‌پرتی"),
}

/**
 * پنج سطح اندازه فونت قابل اعمال در تمام صفحات برنامه
 */
enum class FontScaleLevel(
  val labelFa: String,
  val multiplier: Float,
) {
  VERY_SMALL("خیلی کوچک", 0.85f),
  SMALL("کوچک", 0.92f),
  NORMAL("معمولی", 1.00f),
  LARGE("بزرگ", 1.12f),
  VERY_LARGE("خیلی بزرگ", 1.25f),
}

/**
 * بسته کامل تنظیمات ظاهری برای انتقال و مقیاس‌پذیری آسان در آینده
 */
data class AppearanceSettings(
  val themePreference: ThemePreference = ThemePreference.SYSTEM,
  val colorTheme: AppColorTheme = AppColorTheme.FOREST_GREEN,
  val fontScaleLevel: FontScaleLevel = FontScaleLevel.NORMAL,
)
