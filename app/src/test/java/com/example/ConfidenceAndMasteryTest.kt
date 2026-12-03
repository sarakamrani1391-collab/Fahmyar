package com.example

import com.example.domain.engine.ConfidenceMatrixEngine
import com.example.domain.engine.MasteryAndSm2Engine
import com.example.domain.model.AttemptRecord
import com.example.domain.model.ConfidenceLevel
import com.example.domain.model.ConfidenceOutcomeCell
import com.example.domain.model.TopicMasteryStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ConfidenceAndMasteryTest {

  private val confidenceEngine = ConfidenceMatrixEngine()
  private val masteryEngine = MasteryAndSm2Engine()

  @Test
  fun `confidence matrix maps all 6 combinations accurately`() {
    assertEquals(
      ConfidenceOutcomeCell.CERTAIN_CORRECT,
      confidenceEngine.classify(ConfidenceLevel.CERTAIN, isCorrect = true),
    )
    assertEquals(
      ConfidenceOutcomeCell.CERTAIN_WRONG,
      confidenceEngine.classify(ConfidenceLevel.CERTAIN, isCorrect = false),
    )
    assertEquals(
      ConfidenceOutcomeCell.HESITANT_CORRECT,
      confidenceEngine.classify(ConfidenceLevel.HESITANT, isCorrect = true),
    )
    assertEquals(
      ConfidenceOutcomeCell.HESITANT_WRONG,
      confidenceEngine.classify(ConfidenceLevel.HESITANT, isCorrect = false),
    )
    assertEquals(
      ConfidenceOutcomeCell.GUESSING_CORRECT,
      confidenceEngine.classify(ConfidenceLevel.GUESSING, isCorrect = true),
    )
    assertEquals(
      ConfidenceOutcomeCell.GUESSING_WRONG,
      confidenceEngine.classify(ConfidenceLevel.GUESSING, isCorrect = false),
    )
  }

  @Test
  fun `single session or guessing attempts never reach MASTERED`() {
    val now = 1_700_000_000_000L

    // ۴ پاسخ درست در یک جلسه واحد -> نباید تسلط پایدار بگیرد
    val sameSessionAttempts =
      (1..4).map { idx ->
        sampleAttempt(
          caseId = "c$idx",
          confidence = ConfidenceLevel.CERTAIN,
          isCorrect = true,
          sessionKey = "2026-12-01",
          timestamp = now + idx * 1000L,
        )
      }
    val singleSessionMastery =
      masteryEngine.evaluateTopicMastery(
        topicId = "math9_ch4_t1",
        chapterId = "math9_ch4",
        attemptsInTopic = sameSessionAttempts,
        sm2ReviewsInTopic = emptyList(),
        nowMs = now + 5000L,
      )
    assertNotEquals(TopicMasteryStatus.MASTERED, singleSessionMastery.status)
    assertEquals(TopicMasteryStatus.LEARNING, singleSessionMastery.status)

    // پاسخ‌های حدسی در چند جلسه هم تسلط محسوب نمی‌شوند
    val guessingAcrossSessions =
      listOf("2026-12-01", "2026-12-02", "2026-12-03", "2026-12-04").mapIndexed { idx, day ->
        sampleAttempt(
          caseId = "g$idx",
          confidence = ConfidenceLevel.GUESSING,
          isCorrect = true,
          sessionKey = day,
          timestamp = now + idx * 86_400_000L,
        )
      }
    val guessingMastery =
      masteryEngine.evaluateTopicMastery(
        topicId = "math9_ch4_t1",
        chapterId = "math9_ch4",
        attemptsInTopic = guessingAcrossSessions,
        sm2ReviewsInTopic = emptyList(),
        nowMs = now + 4 * 86_400_000L,
      )
    assertEquals(0, guessingMastery.validNonGuessingAttempts)
    assertNotEquals(TopicMasteryStatus.MASTERED, guessingMastery.status)
  }

  @Test
  fun `multi-session non-guessing high accuracy achieves MASTERED`() {
    val now = 1_700_000_000_000L
    val multiSession =
      listOf(
        sampleAttempt("c1", ConfidenceLevel.CERTAIN, true, "2026-12-01", now),
        sampleAttempt("c2", ConfidenceLevel.CERTAIN, true, "2026-12-01", now + 1000),
        sampleAttempt("c3", ConfidenceLevel.CERTAIN, true, "2026-12-02", now + 86_400_000L),
        sampleAttempt("c4", ConfidenceLevel.HESITANT, true, "2026-12-02", now + 86_405_000L),
      )

    val mastery =
      masteryEngine.evaluateTopicMastery(
        topicId = "math9_ch5_t1",
        chapterId = "math9_ch5",
        attemptsInTopic = multiSession,
        sm2ReviewsInTopic = emptyList(),
        nowMs = now + 90_000_000L,
      )
    assertEquals(2, mastery.distinctSessionsCount)
    assertEquals(4, mastery.validNonGuessingAttempts)
    assertEquals(TopicMasteryStatus.MASTERED, mastery.status)
  }

  @Test
  fun `sm2 algorithm schedules expanding intervals and resets on low quality`() {
    val t0 = 1_700_000_000_000L
    val r1 = masteryEngine.updateSm2(null, "case_ch4_01", "math9_ch4_t1", "math9_ch4", quality = 5, nowMs = t0)
    assertEquals(1, r1.repetitions)
    assertEquals(1, r1.intervalDays)

    val r2 = masteryEngine.updateSm2(r1, "case_ch4_01", "math9_ch4_t1", "math9_ch4", quality = 5, nowMs = t0 + MasteryAndSm2Engine.DAY_MS)
    assertEquals(2, r2.repetitions)
    assertEquals(3, r2.intervalDays)

    val r3 = masteryEngine.updateSm2(r2, "case_ch4_01", "math9_ch4_t1", "math9_ch4", quality = 5, nowMs = t0 + 4 * MasteryAndSm2Engine.DAY_MS)
    assertEquals(3, r3.repetitions)
    assertTrue(r3.intervalDays >= 4)

    val reset = masteryEngine.updateSm2(r3, "case_ch4_01", "math9_ch4_t1", "math9_ch4", quality = 0, nowMs = t0 + 10 * MasteryAndSm2Engine.DAY_MS)
    assertEquals(0, reset.repetitions)
    assertEquals(1, reset.intervalDays)
  }

  private fun sampleAttempt(
    caseId: String,
    confidence: ConfidenceLevel,
    isCorrect: Boolean,
    sessionKey: String,
    timestamp: Long,
  ) =
    AttemptRecord(
      caseId = caseId,
      topicId = "math9_ch4_t1",
      chapterId = "math9_ch4",
      subjectId = "math_9",
      selectedLineNumbers = listOf(2),
      selectedMisconceptionId = "mis_pow_mul_exp",
      selectedWhyOptionId = "w1",
      isLineCorrect = isCorrect,
      isMisconceptionCorrect = isCorrect,
      isWhyCorrect = isCorrect,
      isSolutionBuildCorrect = isCorrect,
      isOverallCorrect = isCorrect,
      confidence = confidence,
      outcomeCell = confidenceEngine.classify(confidence, isCorrect),
      timeSpentMs = 5_000L,
      sessionKey = sessionKey,
      timestamp = timestamp,
    )
}
