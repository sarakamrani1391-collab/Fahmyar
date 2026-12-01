package com.example.domain.engine

import com.example.domain.model.Attempt
import com.example.domain.model.DifficultyLevel
import com.example.domain.model.LearningMastery
import com.example.domain.model.MasteryStatus
import com.example.domain.model.MisconceptionType
import com.example.domain.model.PracticeMode
import com.example.domain.model.Question
import com.example.domain.model.Topic
import kotlin.math.max
import kotlin.math.min

/**
 * موتور یادگیری تطبیقی محلی (Adaptive Learning Engine)
 *
 * - سطح دشواری سؤال‌ها را بر اساس عملکرد مستقل تنظیم می‌کند.
 * - برای ثبت تسلط بر مبحث، چندین پاسخ مستقل و شواهد کافی لازم می‌داند (نه یک پاسخ درست!).
 * - مرور مجدد (Spaced Review) را در صورت گذشت زمان زمان‌بندی می‌کند.
 * - تمرین‌های اختصاصی متناسب با الگوهای خطای دانش‌آموز انتخاب می‌کند.
 */
class AdaptiveLearningEngine {

  companion object {
    const val MIN_INDEPENDENT_FOR_MASTERY = 4
    const val MASTERY_THRESHOLD = 0.78f
    const val REVIEW_INTERVAL_MS = 3L * 24 * 60 * 60 * 1000 // ۳ روز
  }

  fun evaluateMastery(
    topicId: String,
    subjectId: String,
    attemptsInTopic: List<Attempt>,
    nowMs: Long = System.currentTimeMillis(),
  ): LearningMastery {
    if (attemptsInTopic.isEmpty()) {
      return LearningMastery(
        topicId = topicId,
        subjectId = subjectId,
        masteryScore = 0f,
        independentCorrectCount = 0,
        independentAttemptCount = 0,
        streakCount = 0,
        currentDifficulty = DifficultyLevel.EASY,
        status = MasteryStatus.NOT_STARTED,
        lastPracticedAt = 0L,
        nextReviewDueAt = 0L,
      )
    }

    val independentAttempts =
      attemptsInTopic.filter {
        it.mode == PracticeMode.INDEPENDENT || it.mode == PracticeMode.RE_EVALUATION
      }

    val relevant = if (independentAttempts.isNotEmpty()) independentAttempts else attemptsInTopic
    val recentWindow = relevant.takeLast(8)
    val recentAccuracy = recentWindow.count { it.isCorrect }.toFloat() / recentWindow.size.toFloat()

    val indCorrect = independentAttempts.count { it.isCorrect }
    val indTotal = independentAttempts.size

    var currentStreak = 0
    for (attempt in relevant.asReversed()) {
      if (attempt.isCorrect) currentStreak++ else break
    }

    val lastPracticedAt = attemptsInTopic.maxOf { it.timestamp }
    val nextReviewDueAt = lastPracticedAt + REVIEW_INTERVAL_MS

    // تعیین سطح دشواری پیشنهادی بعدی
    val recommendedDifficulty =
      when {
        currentStreak >= 4 && recentAccuracy >= 0.85f -> DifficultyLevel.ADVANCED
        currentStreak >= 3 && recentAccuracy >= 0.75f -> DifficultyLevel.HARD
        currentStreak >= 2 || recentAccuracy >= 0.60f -> DifficultyLevel.MEDIUM
        else -> DifficultyLevel.EASY
      }

    // قانون: تسلط با یک پاسخ صحیح ثبت نمی‌شود؛ حداقل ۴ پاسخ مستقل و دقت >= ۷۸٪ لازم است
    val evidenceFactor = min(1f, indTotal.toFloat() / MIN_INDEPENDENT_FOR_MASTERY.toFloat())
    val masteryScore =
      if (independentAttempts.isEmpty()) {
        min(0.45f, recentAccuracy * 0.45f)
      } else {
        (recentAccuracy * 0.75f + evidenceFactor * 0.25f).coerceIn(0f, 1f)
      }

    val isReviewOverdue =
      indTotal >= MIN_INDEPENDENT_FOR_MASTERY &&
        masteryScore >= MASTERY_THRESHOLD &&
        nowMs > nextReviewDueAt

    val status =
      when {
        isReviewOverdue -> MasteryStatus.NEEDS_REVIEW
        indTotal >= MIN_INDEPENDENT_FOR_MASTERY &&
          masteryScore >= MASTERY_THRESHOLD &&
          recentAccuracy >= 0.75f -> MasteryStatus.MASTERED
        recentAccuracy < 0.55f && relevant.size >= 2 -> MasteryStatus.NEEDS_PRACTICE
        else -> MasteryStatus.LEARNING
      }

    return LearningMastery(
      topicId = topicId,
      subjectId = subjectId,
      masteryScore = masteryScore,
      independentCorrectCount = indCorrect,
      independentAttemptCount = indTotal,
      streakCount = currentStreak,
      currentDifficulty = recommendedDifficulty,
      status = status,
      lastPracticedAt = lastPracticedAt,
      nextReviewDueAt = nextReviewDueAt,
    )
  }

  fun selectAdaptiveQuizQuestions(
    topic: Topic,
    mastery: LearningMastery?,
    history: List<Attempt>,
    count: Int = 5,
  ): List<Question> {
    val pool = topic.lesson?.independentQuestions.orEmpty().ifEmpty {
      topic.lesson?.allQuestions.orEmpty()
    }
    if (pool.isEmpty()) return emptyList()

    val targetDifficulty = mastery?.currentDifficulty ?: DifficultyLevel.EASY
    val weakTags =
      history
        .filter { !it.isCorrect && it.misconceptionTag != null }
        .mapNotNull { it.misconceptionTag }
        .groupingBy { it }
        .eachCount()

    val recentQuestionIds = history.takeLast(6).map { it.questionId }.toSet()

    return pool
      .sortedWith(
        compareByDescending<Question> { q ->
          var score = 0
          if (q.id !in recentQuestionIds) score += 20
          if (q.difficulty == targetDifficulty) score += 15
          else if (kotlin.math.abs(q.difficulty.levelOrder - targetDifficulty.levelOrder) == 1) score += 8
          val tagHits = q.misconceptionTags.sumOf { weakTags[it] ?: 0 }
          score += tagHits * 10
          score
        }.thenBy { it.difficulty.levelOrder }
      )
      .take(max(1, min(count, pool.size)))
  }

  fun selectTargetedPracticeQuestions(
    topic: Topic,
    targetMisconception: MisconceptionType?,
    preferredTags: Set<String>,
    excludeQuestionIds: Set<String> = emptySet(),
    limit: Int = 5,
  ): List<Question> {
    val all = topic.lesson?.allQuestions.orEmpty()
    if (all.isEmpty()) return emptyList()

    val prioritized =
      all
        .filter { it.id !in excludeQuestionIds }
        .ifEmpty { all }
        .sortedByDescending { q ->
          var score = 0
          if (q.misconceptionTags.any { it in preferredTags }) score += 30
          if (
            targetMisconception != null &&
              q.options.any { it.misconceptionTypeIfSelected == targetMisconception }
          ) {
            score += 25
          }
          if (q.difficulty == DifficultyLevel.EASY || q.difficulty == DifficultyLevel.MEDIUM) {
            score += 5
          }
          score
        }

    return prioritized.take(min(limit, prioritized.size))
  }

  fun shouldRecommendPrerequisite(
    topic: Topic,
    attemptsInTopic: List<Attempt>,
  ): String? {
    if (topic.prerequisiteTopicIds.isEmpty()) return null
    val recentWrong = attemptsInTopic.takeLast(4).filter { !it.isCorrect }
    val hasPrereqSignal =
      recentWrong.any {
        it.detectedMisconceptionType == MisconceptionType.PREREQUISITE_GAP ||
          it.detectedMisconceptionType == MisconceptionType.CONCEPTUAL
      }
    return if (recentWrong.size >= 2 && hasPrereqSignal) {
      topic.prerequisiteTopicIds.first()
    } else {
      null
    }
  }
}
