package com.example

import com.example.domain.engine.CaseFileManager
import com.example.domain.engine.GamificationEngine
import com.example.domain.model.Attempt
import com.example.domain.model.CaseStatus
import com.example.domain.model.DetectiveMood
import com.example.domain.model.DifficultyLevel
import com.example.domain.model.ErrorAnalysisResult
import com.example.domain.model.MisconceptionType
import com.example.domain.model.PracticeMode
import com.example.domain.model.Question
import com.example.domain.model.QuestionOption
import com.example.domain.model.QuestionType
import com.example.domain.model.Solution
import com.example.domain.model.Subject
import com.example.domain.model.Topic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CaseFileManagerAndGamificationTest {

  private val caseManager = CaseFileManager()
  private val gamification = GamificationEngine()

  private val subject = Subject("math", "ریاضی نهم", "", 0xFF000000, "math", "", emptyList())
  private val topic = Topic("t1", "c1", "math", "مجموعه‌ها", "")
  private val question = Question(
    id = "q1",
    subjectId = "math",
    chapterId = "c1",
    topicId = "t1",
    difficulty = DifficultyLevel.MEDIUM,
    type = QuestionType.CONCEPTUAL,
    prompt = "سؤال نمونه",
    options = listOf(QuestionOption("a", "درست"), QuestionOption("b", "نادرست")),
    correctOptionId = "a",
    explanation = "",
    stepByStepSolution = Solution(listOf("گام ۱"), "درست", "قاعده"),
    relatedPracticeIds = listOf("q2", "q3"),
  )

  @Test
  fun `case file progresses from NEW to NEEDS_PRACTICE to AWAITING_REEVALUATION to SOLVED`() {
    val nonDefinitive = ErrorAnalysisResult(
      isCorrect = false,
      detectedType = MisconceptionType.NEEDS_MORE_EVIDENCE,
      confidenceLabel = "",
      isDefinitive = false,
      whySelectedOptionIsWrong = "دلیل",
      simplePatternExplanation = "توضیح",
      stepByStepSolution = question.stepByStepSolution,
      similarExample = null,
      followUpDiagnosticQuestion = null,
      suggestedPrerequisiteTopicId = null,
      mood = DetectiveMood.THINKING,
    )

    val opened = caseManager.openOrUpdateCaseFromError(null, subject, topic, question, nonDefinitive, 1000L)
    assertEquals(CaseStatus.NEW, opened.status)

    val secondError = caseManager.openOrUpdateCaseFromError(opened, subject, topic, question, nonDefinitive.copy(isDefinitive = true, detectedType = MisconceptionType.CONCEPTUAL), 2000L)
    assertEquals(CaseStatus.NEEDS_PRACTICE, secondError.status)
    assertEquals(2, secondError.errorCount)

    val afterPractice = caseManager.advanceCaseOnPracticeSuccess(secondError, PracticeMode.TARGETED_PRACTICE, 3000L)
    assertEquals(CaseStatus.AWAITING_REEVALUATION, afterPractice.status)

    val afterReeval1 = caseManager.advanceCaseOnPracticeSuccess(afterPractice, PracticeMode.RE_EVALUATION, 4000L)
    assertEquals(CaseStatus.AWAITING_REEVALUATION, afterReeval1.status)
    assertEquals(1, afterReeval1.reevaluationSuccessCount)

    val afterReeval2 = caseManager.advanceCaseOnPracticeSuccess(afterReeval1, PracticeMode.RE_EVALUATION, 5000L)
    assertEquals(CaseStatus.SOLVED, afterReeval2.status)
    assertEquals(2, afterReeval2.reevaluationSuccessCount)
  }

  @Test
  fun `gamification awards higher xp for reevaluation and unlocks rookie badge at 5 correct`() {
    val xpWrong = gamification.computeXpForAttempt(false, DifficultyLevel.MEDIUM, PracticeMode.INDEPENDENT, false)
    val xpReeval = gamification.computeXpForAttempt(true, DifficultyLevel.HARD, PracticeMode.RE_EVALUATION, true)
    assertTrue(xpReeval > xpWrong * 10)

    val attempts = (1..5).map {
      Attempt(
        questionId = "q$it",
        topicId = "t1",
        subjectId = "math",
        selectedOptionId = "a",
        isCorrect = true,
        mode = PracticeMode.INDEPENDENT,
        detectedMisconceptionType = null,
        misconceptionTag = null,
        timeSpentMs = 4000L,
        timestamp = it * 1000L,
      )
    }

    val badges = gamification.evaluateAchievements(attempts, emptyList(), emptyList(), 1, emptyMap(), 9000L)
    val rookie = badges.first { it.id == "badge_rookie_detective" }
    assertTrue(rookie.isUnlocked)
  }
}
