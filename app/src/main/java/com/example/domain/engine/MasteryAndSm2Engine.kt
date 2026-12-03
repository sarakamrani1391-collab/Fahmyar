package com.example.domain.engine

import com.example.domain.model.AttemptRecord
import com.example.domain.model.ConfidenceLevel
import com.example.domain.model.ConfidenceOutcomeCell
import com.example.domain.model.Sm2ReviewState
import com.example.domain.model.TopicMasteryState
import com.example.domain.model.TopicMasteryStatus
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * موتور تسلط چندجلسه‌ای و الگوریتم مرور فاصله‌دار SM-2 (نسخه ساده)
 * - تسلط مبحث فقط با پاسخ‌های غیرحدسی در حداقل ۲ جلسه مجزا ثبت می‌شود.
 * - مرور پرونده‌های حل‌شده با فرمول SM-2 زمان‌بندی می‌شود.
 */
class MasteryAndSm2Engine {

  companion object {
    const val MIN_DISTINCT_SESSIONS = 2
    const val MIN_VALID_ATTEMPTS = 4
    const val MASTERY_SCORE_THRESHOLD = 0.78f
    const val DAY_MS = 24L * 60 * 60 * 1000
  }

  fun evaluateTopicMastery(
    topicId: String,
    chapterId: String,
    attemptsInTopic: List<AttemptRecord>,
    sm2ReviewsInTopic: List<Sm2ReviewState>,
    nowMs: Long,
  ): TopicMasteryState {
    if (attemptsInTopic.isEmpty()) {
      return TopicMasteryState(
        topicId = topicId,
        chapterId = chapterId,
        distinctSessionsCount = 0,
        validNonGuessingAttempts = 0,
        weightedScore = 0f,
        status = TopicMasteryStatus.NOT_STARTED,
        lastPracticedAt = 0L,
      )
    }

    val nonGuessing =
      attemptsInTopic.filter { it.confidence != ConfidenceLevel.GUESSING }
    val distinctSessions = nonGuessing.map { it.sessionKey }.distinct().size
    val recent = nonGuessing.takeLast(8)
    val weightedScore =
      if (recent.isEmpty()) 0f
      else recent.map { it.outcomeCell.masteryWeight }.average().toFloat().coerceIn(0f, 1f)

    val lastPracticedAt = attemptsInTopic.maxOf { it.timestamp }
    val hasDueReview =
      sm2ReviewsInTopic.any { it.nextReviewDueAt in 1L..nowMs }

    val status =
      when {
        hasDueReview -> TopicMasteryStatus.NEEDS_REVIEW
        distinctSessions >= MIN_DISTINCT_SESSIONS &&
          nonGuessing.size >= MIN_VALID_ATTEMPTS &&
          weightedScore >= MASTERY_SCORE_THRESHOLD -> TopicMasteryStatus.MASTERED
        nonGuessing.size >= 2 && weightedScore < 0.55f -> TopicMasteryStatus.NEEDS_PRACTICE
        else -> TopicMasteryStatus.LEARNING
      }

    return TopicMasteryState(
      topicId = topicId,
      chapterId = chapterId,
      distinctSessionsCount = distinctSessions,
      validNonGuessingAttempts = nonGuessing.size,
      weightedScore = weightedScore,
      status = status,
      lastPracticedAt = lastPracticedAt,
    )
  }

  /**
   * نسخه ساده الگوریتم SM-2:
   * quality (0..5):
   * - 5: درست + مطمئنم
   * - 4: درست + مردد
   * - 2: درست + حدسی یا خطای نزدیک
   * - 1: نادرست + مردد/حدسی
   * - 0: نادرست + مطمئنم (تله باور غلط)
   */
  fun qualityFromOutcome(cell: ConfidenceOutcomeCell): Int =
    when (cell) {
      ConfidenceOutcomeCell.CERTAIN_CORRECT -> 5
      ConfidenceOutcomeCell.HESITANT_CORRECT -> 4
      ConfidenceOutcomeCell.GUESSING_CORRECT -> 2
      ConfidenceOutcomeCell.HESITANT_WRONG -> 1
      ConfidenceOutcomeCell.GUESSING_WRONG -> 1
      ConfidenceOutcomeCell.CERTAIN_WRONG -> 0
    }

  fun updateSm2(
    current: Sm2ReviewState?,
    caseId: String,
    topicId: String,
    chapterId: String,
    quality: Int,
    nowMs: Long,
  ): Sm2ReviewState {
    val q = quality.coerceIn(0, 5)
    val prevEf = current?.easinessFactor ?: 2.5f
    val prevReps = current?.repetitions ?: 0
    val prevInterval = current?.intervalDays ?: 1

    val newEf =
      max(
        1.3f,
        prevEf + (0.1f - (5 - q) * (0.08f + (5 - q) * 0.02f)),
      )

    val (newReps, newInterval) =
      if (q < 3) {
        0 to 1
      } else {
        val nextReps = prevReps + 1
        val interval =
          when (nextReps) {
            1 -> 1
            2 -> 3
            else -> (prevInterval * newEf).roundToInt().coerceAtLeast(4)
          }
        nextReps to interval
      }

    return Sm2ReviewState(
      caseId = caseId,
      topicId = topicId,
      chapterId = chapterId,
      easinessFactor = newEf,
      intervalDays = newInterval,
      repetitions = newReps,
      lastReviewedAt = nowMs,
      nextReviewDueAt = nowMs + newInterval * DAY_MS,
    )
  }
}
