package com.example

import com.example.domain.engine.MisconceptionDetector
import com.example.domain.model.Attempt
import com.example.domain.model.DetectiveMood
import com.example.domain.model.DifficultyLevel
import com.example.domain.model.Lesson
import com.example.domain.model.MisconceptionType
import com.example.domain.model.PracticeMode
import com.example.domain.model.Question
import com.example.domain.model.QuestionOption
import com.example.domain.model.QuestionType
import com.example.domain.model.Solution
import com.example.domain.model.Topic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MisconceptionDetectorTest {

  private val detector = MisconceptionDetector()

  private fun sampleQuestion(
    id: String = "q1",
    wrongType: MisconceptionType = MisconceptionType.CONCEPTUAL,
    tags: List<String> = listOf("subset_rule"),
    isDiagnostic: Boolean = false,
  ): Question =
    Question(
      id = id,
      subjectId = "math",
      chapterId = "math_ch1",
      topicId = "math_ch1_t1",
      difficulty = DifficultyLevel.MEDIUM,
      type = QuestionType.CONCEPTUAL,
      prompt = "آیا مجموعه تهی زیرمجموعه هر مجموعه است؟",
      options =
        listOf(
          QuestionOption("a", "بله، همیشه زیرمجموعه هر مجموعه است"),
          QuestionOption("b", "خیر، چون عضوی ندارد", wrongType, "مجموعه تهی عضو ندارد ولی زیرمجموعه همه مجموعه‌هاست."),
        ),
      correctOptionId = "a",
      explanation = "تهی زیرمجموعه هر مجموعه دلخواه است.",
      stepByStepSolution = Solution(listOf("تعریف زیرمجموعه را بررسی می‌کنیم."), "گزینه الف", "∅ ⊆ A"),
      misconceptionTags = tags,
      isDiagnostic = isDiagnostic,
    )

  private fun sampleTopic(q1: Question, diagQ: Question): Topic =
    Topic(
      id = "math_ch1_t1",
      chapterId = "math_ch1",
      subjectId = "math",
      title = "معرفی مجموعه",
      summary = "مفهوم مجموعه و زیرمجموعه",
      prerequisiteTopicIds = listOf("math_prereq"),
      lesson =
        Lesson(
          id = "l1",
          topicId = "math_ch1_t1",
          objectives = listOf("هدف ۱"),
          sections = emptyList(),
          keyPoints = emptyList(),
          workedExamples = emptyList(),
          guidedQuestions = listOf(diagQ),
          independentQuestions = listOf(q1),
        ),
    )

  @Test
  fun `single conceptual error does not judge definitively and requests more evidence`() {
    val q1 = sampleQuestion("q1", MisconceptionType.CONCEPTUAL)
    val diag = sampleQuestion("q_diag", isDiagnostic = true)
    val topic = sampleTopic(q1, diag)

    val result = detector.analyzeResponse(q1, "b", topic, emptyList(), timeSpentMs = 8000L)

    assertFalse(result.isCorrect)
    assertFalse(result.isDefinitive)
    assertEquals(MisconceptionType.NEEDS_MORE_EVIDENCE, result.detectedType)
    assertEquals(DetectiveMood.THINKING, result.mood)
    assertNotNull(result.followUpDiagnosticQuestion)
    assertNull(result.suggestedPrerequisiteTopicId)
  }

  @Test
  fun `single computational slip is distinguished from conceptual error`() {
    val q1 = sampleQuestion("q1", MisconceptionType.COMPUTATIONAL)
    val diag = sampleQuestion("q_diag", isDiagnostic = true)
    val topic = sampleTopic(q1, diag)

    val result = detector.analyzeResponse(q1, "b", topic, emptyList(), timeSpentMs = 9000L)

    assertFalse(result.isDefinitive)
    assertEquals(MisconceptionType.COMPUTATIONAL, result.detectedType)
  }

  @Test
  fun `rushed computational error is classified as carelessness`() {
    val q1 = sampleQuestion("q1", MisconceptionType.COMPUTATIONAL)
    val diag = sampleQuestion("q_diag", isDiagnostic = true)
    val topic = sampleTopic(q1, diag)

    val result = detector.analyzeResponse(q1, "b", topic, emptyList(), timeSpentMs = 1500L)

    assertFalse(result.isDefinitive)
    assertEquals(MisconceptionType.CARELESSNESS, result.detectedType)
    assertEquals(DetectiveMood.SURPRISED, result.mood)
  }

  @Test
  fun `repeated matching error becomes definitive and suggests prerequisite`() {
    val q1 = sampleQuestion("q1", MisconceptionType.CONCEPTUAL)
    val diag = sampleQuestion("q_diag", isDiagnostic = true)
    val topic = sampleTopic(q1, diag)
    val priorAttempt =
      Attempt(
        questionId = "q0",
        topicId = topic.id,
        subjectId = "math",
        selectedOptionId = "b",
        isCorrect = false,
        mode = PracticeMode.INDEPENDENT,
        detectedMisconceptionType = MisconceptionType.CONCEPTUAL,
        misconceptionTag = "subset_rule",
        timeSpentMs = 7000L,
        timestamp = 1000L,
      )

    val result = detector.analyzeResponse(q1, "b", topic, listOf(priorAttempt), timeSpentMs = 7000L)

    assertTrue(result.isDefinitive)
    assertEquals(MisconceptionType.CONCEPTUAL, result.detectedType)
    assertEquals(DetectiveMood.CLUE_DISCOVERED, result.mood)
    assertEquals("math_prereq", result.suggestedPrerequisiteTopicId)
  }
}
