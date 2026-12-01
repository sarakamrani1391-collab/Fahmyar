package com.example.domain.engine

import com.example.domain.model.Achievement
import com.example.domain.model.Attempt
import com.example.domain.model.CaseFile
import com.example.domain.model.CaseStatus
import com.example.domain.model.DailyMission
import com.example.domain.model.DifficultyLevel
import com.example.domain.model.LearningMastery
import com.example.domain.model.MasteryStatus
import com.example.domain.model.PracticeMode

/**
 * موتور امتیازدهی و انگیزهبخشی مبتنی بر یادگیری واقعی
 *
 * امتیازها بر اساس عملکرد واقعی، اصلاح اشتباهات، پیشرفت در پرونده‌ها و تسلط محاسبه می‌شوند.
 */
class GamificationEngine {

  fun computeXpForAttempt(
    isCorrect: Boolean,
    difficulty: DifficultyLevel,
    mode: PracticeMode,
    wasPreviouslyWrongOnTopic: Boolean,
  ): Int {
    if (!isCorrect) {
      // پاداش کوچک تحلیل سرنخ فقط برای بررسی خطا و ادامه یادگیری، نه حدس زدن
      return if (mode == PracticeMode.DIAGNOSTIC) 4 else 2
    }
    val base = difficulty.xpMultiplier
    val modeBonus =
      when (mode) {
        PracticeMode.RE_EVALUATION -> 15
        PracticeMode.INDEPENDENT -> 10
        PracticeMode.TARGETED_PRACTICE -> 8
        PracticeMode.DIAGNOSTIC -> 6
        PracticeMode.GUIDED -> 4
      }
    val correctionBonus = if (wasPreviouslyWrongOnTopic) 8 else 0
    return base + modeBonus + correctionBonus
  }

  fun computeLevelAndTitle(totalXp: Int): Pair<Int, String> {
    return when {
      totalXp >= 1500 -> 5 to "استاد پرونده‌ها"
      totalXp >= 850 -> 4 to "بازرس ارشد یادگیری"
      totalXp >= 400 -> 3 to "ذهن تحلیلگر"
      totalXp >= 150 -> 2 to "شکارچی سرنخ‌ها"
      else -> 1 to "کارآگاه تازه‌کار"
    }
  }

  fun evaluateAchievements(
    attempts: List<Attempt>,
    cases: List<CaseFile>,
    masteries: List<LearningMastery>,
    streakDays: Int,
    existingUnlockedTimes: Map<String, Long>,
    nowMs: Long = System.currentTimeMillis(),
  ): List<Achievement> {
    val totalCorrect = attempts.count { it.isCorrect }
    val solvedCases = cases.count { it.status == CaseStatus.SOLVED }
    val masteredTopics = masteries.count { it.status == MasteryStatus.MASTERED }
    val diagnosticCompleted = attempts.count { it.mode == PracticeMode.DIAGNOSTIC }
    val hardCorrect = attempts.count { it.isCorrect && it.mode == PracticeMode.INDEPENDENT }

    data class Spec(
      val id: String,
      val title: String,
      val desc: String,
      val icon: String,
      val xp: Int,
      val current: Int,
      val target: Int,
    )

    val specs = listOf(
      Spec(
        id = "badge_rookie_detective",
        title = "کارآگاه تازه‌کار",
        desc = "شروع اولین پرونده و پاسخ صحیح به ۵ پرسش واقعی",
        icon = "badge_rookie",
        xp = 30,
        current = totalCorrect.coerceAtMost(5),
        target = 5,
      ),
      Spec(
        id = "badge_mistake_hunter",
        title = "شکارچی اشتباهات",
        desc = "تکمیل ۳ بررسی تشخیصی و کشف الگوی خطای واقعی",
        icon = "badge_hunter",
        xp = 60,
        current = diagnosticCompleted.coerceAtMost(3),
        target = 3,
      ),
      Spec(
        id = "badge_analytical_mind",
        title = "ذهن تحلیلگر",
        desc = "پاسخ صحیح به ۲۰ پرسش مستقل در آزمون‌های مباحث",
        icon = "badge_analyst",
        xp = 100,
        current = hardCorrect.coerceAtMost(20),
        target = 20,
      ),
      Spec(
        id = "badge_case_master",
        title = "استاد پرونده‌ها",
        desc = "حل کامل و ارزیابی مجدد موفق ۳ پرونده یادگیری",
        icon = "badge_master",
        xp = 150,
        current = solvedCases.coerceAtMost(3),
        target = 3,
      ),
      Spec(
        id = "badge_learning_hero",
        title = "قهرمان یادگیری",
        desc = "رسیدن به تسلط کامل در ۳ مبحث پایه نهم",
        icon = "badge_hero",
        xp = 200,
        current = masteredTopics.coerceAtMost(3),
        target = 3,
      ),
      Spec(
        id = "badge_streak_keeper",
        title = "استمرار پژوهشی",
        desc = "مطالعه و تمرین منظم در ۳ روز پیاپی",
        icon = "badge_streak",
        xp = 80,
        current = streakDays.coerceAtMost(3),
        target = 3,
      ),
    )

    return specs.map { spec ->
      val unlocked = spec.current >= spec.target
      val unlockedAt =
        if (unlocked) existingUnlockedTimes[spec.id] ?: nowMs else null
      Achievement(
        id = spec.id,
        title = spec.title,
        description = spec.desc,
        iconKey = spec.icon,
        xpReward = spec.xp,
        isUnlocked = unlocked,
        unlockedAt = unlockedAt,
        progressCurrent = spec.current,
        progressTarget = spec.target,
      )
    }
  }

  fun buildDailyMissions(
    todayAttempts: List<Attempt>,
    cases: List<CaseFile>,
  ): List<DailyMission> {
    val todayIndependentCorrect =
      todayAttempts.count {
        it.isCorrect &&
          (it.mode == PracticeMode.INDEPENDENT || it.mode == PracticeMode.RE_EVALUATION)
      }
    val todayTargeted =
      todayAttempts.count {
        it.mode == PracticeMode.TARGETED_PRACTICE || it.mode == PracticeMode.DIAGNOSTIC
      }
    val activeOrSolvedToday = cases.count { it.status == CaseStatus.SOLVED }

    return listOf(
      DailyMission(
        id = "mission_ind_5",
        title = "آزمون مستقل امروز",
        description = "پاسخ صحیح به ۵ سؤال در آزمون مستقل مباحث",
        currentProgress = todayIndependentCorrect.coerceAtMost(5),
        targetProgress = 5,
        xpReward = 40,
      ),
      DailyMission(
        id = "mission_clue_3",
        title = "بررسی سرنخ‌های خطا",
        description = "حل ۳ پرسش تشخیصی یا تمرین اختصاصی کارآگاه",
        currentProgress = todayTargeted.coerceAtMost(3),
        targetProgress = 3,
        xpReward = 35,
      ),
      DailyMission(
        id = "mission_solve_case",
        title = "بستن پرونده یادگیری",
        description = "تکمیل ارزیابی مجدد و حل ۱ پرونده فعال",
        currentProgress = activeOrSolvedToday.coerceAtMost(1),
        targetProgress = 1,
        xpReward = 60,
      ),
    )
  }
}
