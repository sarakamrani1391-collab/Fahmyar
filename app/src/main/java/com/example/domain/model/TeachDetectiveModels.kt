package com.example.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class TeachEvaluationRule {
  BINOMIAL_SUM_COUNTEREXAMPLE,        // (a + b)^2 != a^2 + b^2
  BINOMIAL_DIFF_COUNTEREXAMPLE,       // (a - b)^2 != a^2 - b^2
  POWER_PRODUCT_EXPONENT_ADD,         // a^m * a^n != a^(m*n)
  NEGATIVE_BASE_EVEN_POWER,           // (-x)^2 != -x^2
  SQRT_OF_SUM_COUNTEREXAMPLE,         // sqrt(a + b) != sqrt(a) + sqrt(b)
  NEGATIVE_EXPONENT_NOT_NEGATIVE_SIGN,// a^(-n) != -a^n
  POWER_OF_ZERO_ONE,                  // (a+b)^0 = 1 not 0 (for a+b != 0)
  DISTRIBUTIVE_MINUS_OVER_PAREN,      // -(x - y) != -x - y
  INEQUALITY_FLIP_NEGATIVE_DIV,       // -ax < b -> x > -b/a (not x < -b/a)
  SLOPE_RISE_OVER_RUN,                // m = (y2-y1)/(x2-x1), not (x2-x1)/(y2-y1)
  LINE_INTERCEPT_X_ZERO,              // y = mx + b -> at x=0, y=b (not x=b)
  SYSTEM_SUBSTITUTION_BOTH_VARS,      // checking candidate (x, y) satisfies BOTH equations, not just one
}

@Serializable
data class ReasoningBlankStep(
  val prompt: String,
  val options: List<String>,
  val correctOption: String,
)

@Serializable
data class TeachDetectiveCase(
  val id: String,
  val subjectId: String = "math_9",
  val chapterId: String,
  val topicId: String,
  val title: String,
  val relatedMisconceptionId: String,
  val detectiveWrongBelief: String,
  val evaluationRule: TeachEvaluationRule,
  val firstVarLabel: String,
  val secondVarLabel: String,
  val candidateFirstValues: List<Int>,
  val candidateSecondValues: List<Int>,
  val reasoningBlanks: List<ReasoningBlankStep>,
  val convincedMessage: String,
)

data class TeachEvaluationResult(
  val isCounterExampleValid: Boolean,
  val counterExampleFeedback: String,
  val lhsDisplay: String,
  val rhsDisplay: String,
  val isReasoningComplete: Boolean,
  val reasoningFeedback: String,
  val isConvinced: Boolean,
  val detectiveFollowUpPrompt: String?,
  val detectiveMood: DetectiveMood,
)
