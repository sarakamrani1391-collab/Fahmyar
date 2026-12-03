package com.example.domain.engine

import com.example.domain.model.ConfidenceLevel
import com.example.domain.model.CrimeSceneCase
import com.example.domain.model.CrimeSceneEvaluationResult
import com.example.domain.model.DetectiveMood

/**
 * ارزیاب مکانیزم الف: «صحنه‌ی جرم»
 * دانش‌آموز را در ۴ گام بررسی می‌کند: ۱) یافتن خط/خطوط اشتباه، ۲) نوع سوءبرداشت، ۳) دلیل غلط بودن، ۴) ساخت حل درست.
 */
class CrimeSceneEvaluator(
  private val confidenceEngine: ConfidenceMatrixEngine = ConfidenceMatrixEngine(),
) {

  fun evaluate(
    crimeCase: CrimeSceneCase,
    selectedLineNumbers: Set<Int>,
    selectedMisconceptionId: String,
    selectedWhyOptionId: String,
    selectedSolutionStepOptions: Map<Int, String>,
    confidence: ConfidenceLevel,
    priorWrongCountOnTopic: Int,
  ): CrimeSceneEvaluationResult {
    val expectedLines = crimeCase.errorLineNumbers
    val isLineCorrect = selectedLineNumbers.isNotEmpty() && selectedLineNumbers == expectedLines

    val isMisconceptionCorrect =
      selectedMisconceptionId == crimeCase.primaryMisconceptionId ||
        (crimeCase.secondaryMisconceptionId != null &&
          selectedMisconceptionId == crimeCase.secondaryMisconceptionId)

    val isWhyCorrect =
      crimeCase.whyWrongOptions.firstOrNull { it.id == selectedWhyOptionId }?.isCorrect == true

    val isSolutionBuildCorrect =
      crimeCase.solutionBuilderSteps.indices.all { idx ->
        val chosenId = selectedSolutionStepOptions[idx]
        crimeCase.solutionBuilderSteps[idx].options.firstOrNull { it.id == chosenId }?.isCorrect == true
      }

    val isOverallCorrect =
      isLineCorrect && isMisconceptionCorrect && isWhyCorrect && isSolutionBuildCorrect

    val cell = confidenceEngine.classify(confidence, isOverallCorrect)

    val probabilisticNotice =
      when {
        isOverallCorrect && confidence == ConfidenceLevel.GUESSING ->
          "هر ۴ گام این صحنه جرم درست بود، اما چون با حالت «حدسی» ثبت شده، برای تسلط قطعی نیاز به بررسی در جلسه بعدی داریم."
        isOverallCorrect ->
          "کارآگاه تأیید کرد: خطای حل دقیقاً شکار شد و اصلاح مرحله‌به‌مرحله درست است."
        !isOverallCorrect && priorWrongCountOnTopic == 0 ->
          "در این پرونده خطایی رخ داد، اما یک لغزش تکی برای حکم قطعی کافی نیست (نیاز به بررسی بیشتر برای تشخیص احتمال سوءبرداشت)."
        else ->
          "بر اساس شواهد فعلی در این مبحث، احتمال وجود این سوءبرداشت افزایش یافته است؛ مرور دلیل و ساخت دوباره حل توصیه می‌شود."
      }

    val mood =
      when {
        isOverallCorrect && confidence == ConfidenceLevel.CERTAIN -> DetectiveMood.ENCOURAGING
        isOverallCorrect -> DetectiveMood.CLUE
        confidence == ConfidenceLevel.CERTAIN -> DetectiveMood.SURPRISED
        else -> DetectiveMood.THINKING
      }

    return CrimeSceneEvaluationResult(
      isLineCorrect = isLineCorrect,
      isMisconceptionCorrect = isMisconceptionCorrect,
      isWhyCorrect = isWhyCorrect,
      isSolutionBuildCorrect = isSolutionBuildCorrect,
      isOverallCorrect = isOverallCorrect,
      outcomeCell = cell,
      probabilisticNotice = probabilisticNotice,
      mood = mood,
    )
  }
}
