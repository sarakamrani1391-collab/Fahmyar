package com.example.domain.engine

import com.example.domain.model.AttemptRecord
import com.example.domain.model.ConfidenceOutcomeCell
import com.example.domain.model.CrimeSceneDifficulty
import com.example.domain.model.LearningBadge
import com.example.domain.model.TopicMasteryState
import com.example.domain.model.TopicMasteryStatus

/**
 * موتور امتیازدهی و نشان‌ها:
 * فقط برای رفتارهای واقعی یادگیری (کشف خطا، قانع کردن کارآگاه، تسلط پایدار، دقت اطمینان)
 * و هرگز برای زمان سپری‌شده در برنامه.
 */
class GamificationEngine {

  fun xpForCrimeScene(
    difficulty: CrimeSceneDifficulty,
    isOverallCorrect: Boolean,
    outcomeCell: ConfidenceOutcomeCell,
  ): Int {
    if (!isOverallCorrect) {
      // پاداش بسیار جزئی فقط برای ثبت تحلیل خطا، نه حدس زدن
      return 0
    }
    return when (outcomeCell) {
      ConfidenceOutcomeCell.CERTAIN_CORRECT -> difficulty.xpReward + 10
      ConfidenceOutcomeCell.HESITANT_CORRECT -> difficulty.xpReward
      ConfidenceOutcomeCell.GUESSING_CORRECT -> 0 // حدس شانسی امتیاز تسلط ندارد
      else -> 0
    }
  }

  fun xpForConvincingDetective(): Int = 35

  fun computeLevelAndTitle(totalXp: Int): Pair<Int, String> {
    return when {
      totalXp >= 1000 -> 5 to "استاد شکار خطا"
      totalXp >= 550 -> 4 to "کارآگاه ارشد ریاضی"
      totalXp >= 280 -> 3 to "تحلیل‌گر سرنخ‌ها"
      totalXp >= 100 -> 2 to "بازرس نهم"
      else -> 1 to "کارآموز کارآگاه"
    }
  }

  fun evaluateBadges(
    attempts: List<AttemptRecord>,
    solvedCaseCount: Int,
    convincedCount: Int,
    masteries: List<TopicMasteryState>,
  ): List<LearningBadge> {
    val certainCorrectCount = attempts.count { it.outcomeCell == ConfidenceOutcomeCell.CERTAIN_CORRECT }
    val masteredTopicsCount = masteries.count { it.status == TopicMasteryStatus.MASTERED }

    return listOf(
      LearningBadge(
        id = "badge_first_clue",
        title = "شکارچی سرنخ",
        description = "حل کامل و دقیق ۳ پرونده در «صحنه‌ی جرم»",
        xpReward = 40,
        isUnlocked = solvedCaseCount >= 3,
        progressCurrent = solvedCaseCount.coerceAtMost(3),
        progressTarget = 3,
      ),
      LearningBadge(
        id = "badge_convincer",
        title = "استاد استدلال",
        description = "قانع کردن کارآگاه در ۳ چالش با مثال نقض معتبر",
        xpReward = 60,
        isUnlocked = convincedCount >= 3,
        progressCurrent = convincedCount.coerceAtMost(3),
        progressTarget = 3,
      ),
      LearningBadge(
        id = "badge_calibrated",
        title = "اطمینانِ آگاهانه",
        description = "ثبت ۱۰ پاسخ درست همراه با اطمینان «مطمئنم»",
        xpReward = 80,
        isUnlocked = certainCorrectCount >= 10,
        progressCurrent = certainCorrectCount.coerceAtMost(10),
        progressTarget = 10,
      ),
      LearningBadge(
        id = "badge_steady_mastery",
        title = "تسلط چندجلسه‌ای",
        description = "رسیدن به تسلط پایدار در ۲ مبحث در چند نشست متفاوت",
        xpReward = 120,
        isUnlocked = masteredTopicsCount >= 2,
        progressCurrent = masteredTopicsCount.coerceAtMost(2),
        progressTarget = 2,
      ),
    )
  }
}
