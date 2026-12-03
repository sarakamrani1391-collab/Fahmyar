package com.example.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class TeachEvaluationRule {
  // فصل ۴: توان و ریشه
  POWER_PRODUCT_EXPONENT_ADD,         // a^m * a^n != a^(m*n)
  NEGATIVE_BASE_EVEN_POWER,           // (-x)^2 != -x^2
  SQRT_OF_SUM_COUNTEREXAMPLE,         // sqrt(a + b) != sqrt(a) + sqrt(b)
  NEGATIVE_EXPONENT_NOT_NEGATIVE_SIGN,// a^(-n) != -a^n
  POWER_OF_ZERO_ONE,                  // (a+b)^0 = 1 not 0 (for a+b != 0)

  // فصل ۵: عبارت‌های جبری
  BINOMIAL_SUM_COUNTEREXAMPLE,        // (a + b)^2 != a^2 + b^2
  BINOMIAL_DIFF_COUNTEREXAMPLE,       // (a - b)^2 != a^2 - b^2
  DISTRIBUTIVE_MINUS_OVER_PAREN,      // -(x - y) != -x - y
  INEQUALITY_FLIP_NEGATIVE_DIV,       // -ax < b -> x > -b/a (not x < -b/a)
  COMMON_TERM_BINOMIAL_PRODUCT,       // (x + a)(x + b) != x^2 + ab

  // فصل ۶: خط و معادله‌های خطی
  SLOPE_RISE_OVER_RUN,                // m = (y2-y1)/(x2-x1), not (x2-x1)/(y2-y1)
  LINE_INTERCEPT_X_ZERO,              // y = mx + b -> at x=0, y=b (not x=b)
  SYSTEM_SUBSTITUTION_BOTH_VARS,      // checking candidate (x, y) satisfies BOTH equations

  // فصل ۱: مجموعه‌ها
  SET_UNION_CARDINALITY_OVERCOUNT,    // n(A U B) != n(A) + n(B) when intersection is non-empty
  SET_DIFFERENCE_NOT_COMMUTATIVE,     // A - B != B - A for distinct finite sets

  // فصل ۲: عددهای حقیقی
  ABS_VALUE_SUM_NOT_SUM_ABS,          // |a + b| != |a| + |b| for opposite signs
  SQRT_OF_SQUARE_ABS,                 // sqrt(x^2) = |x| != x for negative x

  // فصل ۳: استدلال و اثبات در هندسه
  TRIANGLE_AAA_NOT_CONGRUENT,         // equal angles (AAA) give similarity, not congruence (scale k != 1)
  TRIANGLE_INEQUALITY_CONDITION,      // three segments (a, b, 10) fail to form a triangle if a + b <= 10

  // فصل ۷: عبارت‌های گویا
  RATIONAL_EXPR_CANCEL_ADDEND,        // (x + b) / x != 1 + b (cannot cancel addends)
  RATIONAL_UNDEFINED_ZERO_DENOMINATOR,// (x + b) / (x - a) is undefined when x == a

  // فصل ۸: حجم و مساحت
  SPHERE_VOLUME_SCALE_WITH_RADIUS,    // scaling radius by k scales sphere volume by k^3, not k
  PYRAMID_VS_PRISM_ONE_THIRD,         // pyramid/cone volume is (1/3)*S*h, not S*h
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
  val diagram: MathVisualDiagram? = null,
  val counterExampleHint: String = "",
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
