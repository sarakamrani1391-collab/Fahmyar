package com.example.domain.engine

import com.example.domain.model.Attempt
import com.example.domain.model.DetectiveMood
import com.example.domain.model.ErrorAnalysisResult
import com.example.domain.model.MisconceptionType
import com.example.domain.model.Question
import com.example.domain.model.Topic
import com.example.domain.model.WorkedExample

/**
 * موتور هوشمند تشخیص اشتباهات (Misconception Detector)
 *
 * اصل علمی: از روی یک پاسخ اشتباه، با قطعیت درباره نوع سوءبرداشت قضاوت نمی‌کند.
 * سابقه پاسخ‌های قبلی دانش‌آموز در همان مبحث را بررسی می‌کند، میان لغزش محاسباتی/بی‌دقتی
 * و اشتباه مفهومی تفاوت قائل می‌شود و در صورت نبود شواهد کافی وضعیت «نیازمند بررسی بیشتر» اعلام می‌کند.
 */
class MisconceptionDetector {

  fun analyzeResponse(
    question: Question,
    selectedOptionId: String,
    topic: Topic,
    historyInTopic: List<Attempt>,
    timeSpentMs: Long,
  ): ErrorAnalysisResult {
    val selectedOption = question.options.firstOrNull { it.id == selectedOptionId }
    val isCorrect = selectedOptionId == question.correctOptionId

    if (isCorrect) {
      return ErrorAnalysisResult(
        isCorrect = true,
        detectedType = MisconceptionType.NEEDS_MORE_EVIDENCE,
        confidenceLabel = "پاسخ صحیح",
        isDefinitive = true,
        whySelectedOptionIsWrong = "",
        simplePatternExplanation = "آفرین! سرنخ‌های این سؤال را دقیق بررسی کردی و به پاسخ درست رسیدی.",
        stepByStepSolution = question.stepByStepSolution,
        similarExample = null,
        followUpDiagnosticQuestion = null,
        suggestedPrerequisiteTopicId = null,
        mood = DetectiveMood.SUCCESS,
      )
    }

    val taggedType = selectedOption?.misconceptionTypeIfSelected
    val pastWrongAttempts = historyInTopic.filter { !it.isCorrect }
    val matchingPastCount =
      if (taggedType != null) {
        pastWrongAttempts.count {
          it.detectedMisconceptionType == taggedType ||
            (it.misconceptionTag != null && it.misconceptionTag in question.misconceptionTags)
        }
      } else {
        0
      }

    // بررسی سرعت پاسخ‌دهی برای تشخیص لغزش شتاب‌زده یا بی‌دقتی
    val isRushedSlip = timeSpentMs in 1..2500L && pastWrongAttempts.isEmpty()

    // قانون کلیدی: از روی یک پاسخ اشتباه، با قطعیت درباره سوءبرداشت مفهومی قضاوت نکن
    val isDefinitive: Boolean
    val finalType: MisconceptionType
    val confidenceLabel: String

    when {
      isRushedSlip && (taggedType == MisconceptionType.COMPUTATIONAL || taggedType == MisconceptionType.CARELESSNESS) -> {
        finalType = MisconceptionType.CARELESSNESS
        isDefinitive = false
        confidenceLabel = "احتمال بی‌دقتی یا شتاب‌زدگی (نیازمند بررسی بیشتر)"
      }
      taggedType == MisconceptionType.COMPUTATIONAL && matchingPastCount == 0 -> {
        // بین اشتباه محاسباتی ساده و خطای مفهومی تفاوت قائل شو
        finalType = MisconceptionType.COMPUTATIONAL
        isDefinitive = false
        confidenceLabel = "احتمال لغزش محاسباتی — برای اطمینان یک سرنخ دیگر بررسی می‌کنیم"
      }
      taggedType != null && matchingPastCount >= 1 -> {
        finalType = taggedType
        isDefinitive = true
        confidenceLabel = "الگوی تکرارشونده شناسایی شد (${matchingPastCount + 1} مورد هم‌راستا)"
      }
      pastWrongAttempts.size >= 2 -> {
        finalType = taggedType ?: MisconceptionType.CONCEPTUAL
        isDefinitive = true
        confidenceLabel = "بررسی سوابق این مبحث خطای مستمر را نشان می‌دهد"
      }
      else -> {
        finalType = MisconceptionType.NEEDS_MORE_EVIDENCE
        isDefinitive = false
        confidenceLabel = "نیازمند بررسی بیشتر (تنها یک پاسخ اشتباه ثبت شده است)"
      }
    }

    val wrongReason =
      selectedOption?.errorReason
        ?: "گزینه انتخاب‌شده با قاعده یا مراحل حل این سؤال هم‌خوانی ندارد."

    val patternText =
      buildPatternExplanation(
        detectedType = finalType,
        taggedType = taggedType,
        isDefinitive = isDefinitive,
        question = question,
      )

    val followUp = selectDiagnosticFollowUp(question, topic, historyInTopic)
    val similarExample = selectSimilarExample(topic, question)
    val prerequisiteSuggestion =
      if (
        (finalType == MisconceptionType.PREREQUISITE_GAP ||
          (finalType == MisconceptionType.CONCEPTUAL && isDefinitive)) &&
          topic.prerequisiteTopicIds.isNotEmpty()
      ) {
        topic.prerequisiteTopicIds.first()
      } else {
        null
      }

    val mood =
      when {
        isDefinitive -> DetectiveMood.CLUE_DISCOVERED
        finalType == MisconceptionType.CARELESSNESS -> DetectiveMood.SURPRISED
        else -> DetectiveMood.THINKING
      }

    return ErrorAnalysisResult(
      isCorrect = false,
      detectedType = finalType,
      confidenceLabel = confidenceLabel,
      isDefinitive = isDefinitive,
      whySelectedOptionIsWrong = wrongReason,
      simplePatternExplanation = patternText,
      stepByStepSolution = question.stepByStepSolution,
      similarExample = similarExample,
      followUpDiagnosticQuestion = followUp,
      suggestedPrerequisiteTopicId = prerequisiteSuggestion,
      mood = mood,
    )
  }

  private fun buildPatternExplanation(
    detectedType: MisconceptionType,
    taggedType: MisconceptionType?,
    isDefinitive: Boolean,
    question: Question,
  ): String {
    if (!isDefinitive && detectedType == MisconceptionType.NEEDS_MORE_EVIDENCE) {
      val hintHint =
        if (taggedType != null) {
          " نشانه‌های اولیه به «${taggedType.labelFa}» اشاره دارد، اما کارآگاه از یک اشتباه قضاوت قطعی نمی‌کند."
        } else {
          ""
        }
      return "این پاسخ نادرست بود، اما هنوز شواهد کافی برای قضاوت قطعی درباره نوع سوءبرداشت نداریم.$hintHint یک سؤال تشخیصی کوتاه بپرسیم تا مطمئن شویم."
    }

    return when (detectedType) {
      MisconceptionType.CONCEPTUAL ->
        "به نظر می‌رسد در درک مفهوم اصلی پشت این پرسش ابهام وجود دارد. اگر تعریف پایه و چرایی قاعده را مرور کنیم، اشتباه تکرار نمی‌شود."
      MisconceptionType.PREREQUISITE_GAP ->
        "این خطا به یک مفهوم پیش‌نیاز برمی‌گردد که در حل این سؤال استفاده شده است. مرور سریع مبحث پایه مشکل را برطرف می‌کند."
      MisconceptionType.COMPUTATIONAL ->
        "ایده یا روش تو نزدیک به مسیر درست است، اما یک لغزش عددی یا علامتی نتیجه را تغییر داده. پس این را با اشتباه مفهومی یکی نمی‌گیریم!"
      MisconceptionType.CARELESSNESS ->
        "سرعت پاسخ‌دهی یا توجه به یک جزئیات کوچک باعث لغزش شده است. با یک مکث کوتاه روی صورت سؤال، به راحتی درست حل می‌کنی."
      MisconceptionType.MISREAD_PROMPT ->
        "بخش مهمی از صورت سؤال (مثل قید منفی، واحد اندازه‌گیری یا شرط مسئله) درست خوانده نشده است."
      MisconceptionType.WRONG_METHOD ->
        "برای این ساختار سؤال، راهبرد انتخاب‌شده مناسب نبوده است. باید قبل از شروع حل، نشانه روش درست را تشخیص دهیم."
      MisconceptionType.RULE_APPLICATION ->
        "قاعده را می‌شناسی، اما هنگام پیاده‌سازی گام‌به‌گام روی «${question.type.labelFa}» ترتیب یا شرط اجرا جابه‌جا شده است."
      MisconceptionType.VOCABULARY_GAP ->
        "کلیدواژه یا اصطلاح مهمی در متن سؤال درست معنا نشده که روی نتیجه‌گیری اثر گذاشته است."
      MisconceptionType.NEEDS_MORE_EVIDENCE ->
        "برای تشخیص دقیق نوع خطا به یک پرسش تشخیصی دیگر نیاز داریم."
    }
  }

  private fun selectDiagnosticFollowUp(
    currentQuestion: Question,
    topic: Topic,
    history: List<Attempt>,
  ): Question? {
    val all = topic.lesson?.allQuestions.orEmpty()
    val answeredIds = history.map { it.questionId }.toSet() + currentQuestion.id
    // اولویت با سؤال‌های تشخیصی هم‌تگ یا سؤال‌های راهنما
    return all.firstOrNull { q ->
      q.id !in answeredIds &&
        q.isDiagnostic &&
        q.misconceptionTags.any { it in currentQuestion.misconceptionTags }
    } ?: all.firstOrNull { q ->
      q.id !in answeredIds &&
        (q.id in currentQuestion.relatedPracticeIds || q.isDiagnostic)
    } ?: all.firstOrNull { q -> q.id !in answeredIds }
  }

  private fun selectSimilarExample(topic: Topic, question: Question): WorkedExample? {
    val examples = topic.lesson?.workedExamples.orEmpty()
    if (examples.isEmpty()) return null
    return examples.firstOrNull { ex ->
      question.misconceptionTags.any { tag -> ex.commonTrap.contains(tag) || ex.title.contains(tag) }
    } ?: examples.first()
  }
}
