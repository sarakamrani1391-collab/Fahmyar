package com.example.domain.engine

import com.example.domain.model.CaseFile
import com.example.domain.model.CaseStatus
import com.example.domain.model.ErrorAnalysisResult
import com.example.domain.model.MisconceptionType
import com.example.domain.model.PracticeMode
import com.example.domain.model.Question
import com.example.domain.model.Subject
import com.example.domain.model.Topic

/**
 * مدیریت اتاق پرونده‌های کارآگاه (Case File Manager)
 *
 * هر مشکل آموزشی شناسایی‌شده یک پرونده مستقل دارد که مراحل بررسی، تمرین اختصاصی،
 * انتظار ارزیابی مجدد و حل‌شدن را طی می‌کند.
 */
class CaseFileManager {

  fun openOrUpdateCaseFromError(
    existingCase: CaseFile?,
    subject: Subject,
    topic: Topic,
    question: Question,
    analysis: ErrorAnalysisResult,
    nowMs: Long = System.currentTimeMillis(),
  ): CaseFile {
    val caseId = existingCase?.id ?: "case_${topic.id}"
    val nextErrorCount = (existingCase?.errorCount ?: 0) + 1
    val nextStatus =
      when {
        existingCase == null && !analysis.isDefinitive -> CaseStatus.NEW
        analysis.isDefinitive || nextErrorCount >= 2 -> CaseStatus.NEEDS_PRACTICE
        else -> CaseStatus.INVESTIGATING
      }

    val relatedIds =
      ((existingCase?.recommendedQuestionIds.orEmpty()) +
        question.relatedPracticeIds +
        listOfNotNull(analysis.followUpDiagnosticQuestion?.id))
        .distinct()
        .take(8)

    val effectiveMisconception =
      if (
        analysis.detectedType == MisconceptionType.NEEDS_MORE_EVIDENCE &&
          existingCase != null &&
          existingCase.primaryMisconception != MisconceptionType.NEEDS_MORE_EVIDENCE
      ) {
        existingCase.primaryMisconception
      } else {
        analysis.detectedType
      }

    val title = "پرونده ${topic.title}"
    val problemText =
      if (effectiveMisconception == MisconceptionType.NEEDS_MORE_EVIDENCE) {
        "نشانه خطا در «${topic.title}» ثبت شد؛ نیازمند بررسی بیشتر برای تشخیص قطعی."
      } else {
        "${effectiveMisconception.labelFa} در مبحث «${topic.title}» (${subject.title})"
      }

    val evidenceText =
      "تعداد خطاهای ثبت‌شده: $nextErrorCount مورد | آخرین خطا در سؤال «${question.type.labelFa}» (${question.difficulty.labelFa}): ${analysis.whySelectedOptionIsWrong}"

    val recommendation =
      buildString {
        append("۱. مرور نکات کلیدی و مثال مشابه در مبحث «${topic.title}». ")
        append("۲. انجام تمرین اختصاصی (${relatedIds.size.coerceAtLeast(2)} پرسش هدفمند). ")
        if (analysis.suggestedPrerequisiteTopicId != null) {
          append("۳. بازبینی مبحث پیش‌نیاز پیشنهادی برای استحکام پایه.")
        } else {
          append("۳. شرکت در ارزیابی مجدد برای بستن پرونده.")
        }
      }

    return CaseFile(
      id = caseId,
      title = title,
      subjectId = subject.id,
      topicId = topic.id,
      status = nextStatus,
      primaryMisconception = effectiveMisconception,
      identifiedProblem = problemText,
      evidenceSummary = evidenceText,
      detectiveAnalysis = analysis.simplePatternExplanation,
      learningRecommendation = recommendation,
      recommendedQuestionIds = relatedIds,
      prerequisiteTopicId = analysis.suggestedPrerequisiteTopicId ?: existingCase?.prerequisiteTopicId,
      errorCount = nextErrorCount,
      reevaluationSuccessCount = 0,
      createdAt = existingCase?.createdAt ?: nowMs,
      updatedAt = nowMs,
    )
  }

  fun advanceCaseOnPracticeSuccess(
    existingCase: CaseFile,
    mode: PracticeMode,
    nowMs: Long = System.currentTimeMillis(),
  ): CaseFile {
    return when (mode) {
      PracticeMode.TARGETED_PRACTICE, PracticeMode.GUIDED, PracticeMode.DIAGNOSTIC -> {
        val nextStatus =
          if (existingCase.status == CaseStatus.SOLVED) CaseStatus.SOLVED
          else CaseStatus.AWAITING_REEVALUATION
        existingCase.copy(
          status = nextStatus,
          detectiveAnalysis =
            "تمرین اختصاصی با موفقیت پیش می‌رود. اکنون برای تأیید یادگیری، آماده ارزیابی مجدد هستی.",
          updatedAt = nowMs,
        )
      }
      PracticeMode.RE_EVALUATION, PracticeMode.INDEPENDENT -> {
        val newReevalSuccess = existingCase.reevaluationSuccessCount + 1
        // برای بستن قطعی پرونده در ارزیابی مجدد حداقل ۲ پاسخ صحیح مستقل لازم است
        val solved = newReevalSuccess >= 2
        existingCase.copy(
          status = if (solved) CaseStatus.SOLVED else CaseStatus.AWAITING_REEVALUATION,
          reevaluationSuccessCount = newReevalSuccess,
          detectiveAnalysis =
            if (solved) {
              "پرونده با موفقیت حل شد! شواهد مستقل نشان می‌دهد سوءبرداشت قبلی برطرف شده است."
            } else {
              "اولین گام ارزیابی مجدد موفق بود ($newReevalSuccess از ۲). یک پرسش مستقل دیگر پرونده را می‌بندد."
            },
          updatedAt = nowMs,
        )
      }
    }
  }
}
