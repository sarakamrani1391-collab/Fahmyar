package com.example.domain.model

import kotlinx.serialization.Serializable

/**
 * مدل‌های بخش تمرین درس‌محور و آزمون جامع فصل همراه با پاسخ تشریحی مرحله‌به‌مرحله.
 * کاملاً سازگار با موتور اطمینان ۳×۲، اتاق پرونده‌ها و کاتالوگ سوءبرداشت‌ها.
 */
@Serializable
enum class PracticeKind(val labelFa: String) {
  LESSON_EXERCISE("تمرین درس"),
  CHAPTER_EXAM("آزمون فصل"),
}

@Serializable
enum class PracticeDifficulty(val labelFa: String, val xpReward: Int) {
  BASIC("پایه", 10),
  INTERMEDIATE("متوسط", 18),
  ADVANCED("چالشی", 28),
}

@Serializable
enum class QuestionInputMode {
  SINGLE_CHOICE,
  MULTI_SELECT,
  STEP_ORDERING,
}

@Serializable
data class SolutionStepExplanation(
  val stepNumber: Int,
  val title: String,
  val mathematicalWork: String,
  val explanation: String,
)

@Serializable
data class PracticeOption(
  val id: String,
  val text: String,
  val isCorrect: Boolean,
  val misconceptionHintId: String? = null,
)

@Serializable
data class PracticeQuestion(
  val id: String,
  val subjectId: String = "math_9",
  val chapterId: String,
  val topicId: String,
  val kind: PracticeKind = PracticeKind.LESSON_EXERCISE,
  val difficulty: PracticeDifficulty = PracticeDifficulty.BASIC,
  val inputMode: QuestionInputMode = QuestionInputMode.SINGLE_CHOICE,
  val prompt: String,
  val diagram: MathVisualDiagram? = null,
  val options: List<PracticeOption>,
  val orderedCorrectIds: List<String> = emptyList(),
  val finalAnswerSummary: String,
  val stepByStepSolution: List<SolutionStepExplanation>,
  val commonPitfallNote: String = "",
  val relatedMisconceptionId: String? = null,
  val prerequisiteNodeId: String? = null,
) {
  val correctOptionIds: Set<String>
    get() = options.filter { it.isCorrect }.map { it.id }.toSet()
}

data class PracticeEvaluationResult(
  val questionId: String,
  val isCorrect: Boolean,
  val confidence: ConfidenceLevel,
  val outcomeCell: ConfidenceOutcomeCell,
  val selectedOptionIds: List<String>,
  val correctOptionIds: Set<String>,
  val finalAnswerSummary: String,
  val stepByStepSolution: List<SolutionStepExplanation>,
  val commonPitfallNote: String,
  val triggeredMisconceptionId: String?,
  val detectiveMood: DetectiveMood,
)

data class ChapterExamResult(
  val chapterId: String,
  val chapterTitle: String,
  val totalQuestions: Int,
  val correctCount: Int,
  val scoreOutOfTwenty: Float,
  val weakTopicIds: List<String>,
  val itemResults: List<PracticeEvaluationResult>,
  val completedAt: Long,
)
