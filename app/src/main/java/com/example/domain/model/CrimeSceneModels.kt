package com.example.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class CrimeSceneDifficulty(val labelFa: String, val tierOrder: Int, val xpReward: Int) {
  SIMPLE_COMPUTATIONAL("خطای ساده محاسباتی", 1, 15),
  SIGN_OR_PRIORITY("خطای علامت یا اولویت", 2, 22),
  CONCEPTUAL_MISCONCEPTION("سوءبرداشت مفهومی", 3, 30),
  DOUBLE_ERROR("حل با دو خطای هم‌زمان", 4, 42),
}

@Serializable
data class SolutionLine(
  val lineNumber: Int,
  val expression: String,
  val isErrorLine: Boolean,
  val hintIfMissed: String = "",
)

@Serializable
data class WhyWrongOption(
  val id: String,
  val text: String,
  val isCorrect: Boolean,
)

@Serializable
data class SolutionStepOption(
  val id: String,
  val text: String,
  val isCorrect: Boolean,
)

@Serializable
data class SolutionBuildStep(
  val slotPrompt: String,
  val options: List<SolutionStepOption>,
)

@Serializable
data class CrimeSceneCase(
  val id: String,
  val subjectId: String = "math_9",
  val chapterId: String,
  val topicId: String,
  val title: String,
  val studentPersona: String,
  val difficultyTier: CrimeSceneDifficulty,
  val problemStatement: String,
  val suspectLines: List<SolutionLine>,
  val primaryMisconceptionId: String,
  val secondaryMisconceptionId: String? = null,
  val distractorMisconceptionIds: List<String>,
  val whyWrongOptions: List<WhyWrongOption>,
  val solutionBuilderSteps: List<SolutionBuildStep>,
  val detectiveClosingNote: String,
) {
  val errorLineNumbers: Set<Int>
    get() = suspectLines.filter { it.isErrorLine }.map { it.lineNumber }.toSet()
}
