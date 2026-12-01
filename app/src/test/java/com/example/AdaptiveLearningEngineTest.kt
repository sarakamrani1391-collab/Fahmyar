package com.example

import com.example.domain.engine.AdaptiveLearningEngine
import com.example.domain.model.Attempt
import com.example.domain.model.DifficultyLevel
import com.example.domain.model.Lesson
import com.example.domain.model.MasteryStatus
import com.example.domain.model.MisconceptionType
import com.example.domain.model.PracticeMode
import com.example.domain.model.Question
import com.example.domain.model.QuestionOption
import com.example.domain.model.QuestionType
import com.example.domain.model.Solution
import com.example.domain.model.Topic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class AdaptiveLearningEngineTest {

  private val engine = AdaptiveLearningEngine()

  private fun attempt(
    id: Int,
    correct: Boolean,
    mode: PracticeMode = PracticeMode.INDEPENDENT,
    ts: Long = id * 1000L,
  ) = Attempt(
    questionId = "q$id",
    topicId = "t1",
    subjectId = "math",
    selectedOptionId = if (correct) "a" else "b",
    isCorrect = correct,
    mode = mode,
    detectedMisconceptionType = if (correct) null else MisconceptionType.CONCEPTUAL,
    misconceptionTag = if (correct) null else "tag_x",
    timeSpentMs = 5000L,
    timestamp = ts,
  )

  @Test
  fun `single correct independent answer does not grant mastery`() {
    val mastery = engine.evaluateMastery("t1", "math", listOf(attempt(1, true)), nowMs = 2000L)
    assertNotEquals(MasteryStatus.MASTERED, mastery.status)
    assertEquals(MasteryStatus.LEARNING, mastery.status)
  }

  @Test
  fun `four accurate independent attempts grant mastery and scale difficulty to advanced`() {
    val attempts = (1..4).map { attempt(it, true, ts = 10_000L + it) }
    val mastery = engine.evaluateMastery("t1", "math", attempts, nowMs = 20_000L)

    assertEquals(MasteryStatus.MASTERED, mastery.status)
    assertEquals(DifficultyLevel.ADVANCED, mastery.currentDifficulty)
    assertEquals(4, mastery.independentCorrectCount)
  }

  @Test
  fun `overdue review transitions mastered topic to needs review`() {
    val baseTime = 1_000_000L
    val attempts = (1..4).map { attempt(it, true, ts = baseTime) }
    val fourDaysLater = baseTime + 4L * 24 * 60 * 60 * 1000

    val mastery = engine.evaluateMastery("t1", "math", attempts, nowMs = fourDaysLater)
    assertEquals(MasteryStatus.NEEDS_REVIEW, mastery.status)
  }

  @Test
  fun `targeted practice prioritizes matching misconception tags`() {
    val qGeneric = Question(
      id = "q_generic",
      subjectId = "math",
      chapterId = "c1",
      topicId = "t1",
      difficulty = DifficultyLevel.HARD,
      type = QuestionType.COMPUTATION,
      prompt = "سؤال عمومی",
      options = listOf(QuestionOption("a", "1"), QuestionOption("b", "2")),
      correctOptionId = "a",
      explanation = "",
      stepByStepSolution = Solution(listOf("1"), "1", "r"),
      misconceptionTags = listOf("other"),
    )
    val qTargeted = qGeneric.copy(
      id = "q_target",
      difficulty = DifficultyLevel.MEDIUM,
      options = listOf(
        QuestionOption("a", "1"),
        QuestionOption("b", "2", MisconceptionType.CONCEPTUAL, "خطا"),
      ),
      misconceptionTags = listOf("subset_rule"),
    )
    val topic = Topic(
      id = "t1",
      chapterId = "c1",
      subjectId = "math",
      title = "مجموعه",
      summary = "",
      lesson = Lesson("l1", "t1", emptyList(), emptyList(), emptyList(), emptyList(), listOf(qGeneric, qTargeted), emptyList()),
    )

    val selected =
      engine.selectTargetedPracticeQuestions(
        topic = topic,
        targetMisconception = MisconceptionType.CONCEPTUAL,
        preferredTags = setOf("subset_rule"),
        limit = 1,
      )
    assertEquals(1, selected.size)
    assertEquals("q_target", selected.first().id)
  }
}
