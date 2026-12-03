package com.example.domain.engine

import com.example.domain.model.AttemptRecord
import com.example.domain.model.ConfidenceOutcomeCell
import com.example.domain.model.MisconceptionItem
import com.example.domain.model.ProbabilisticMisconceptionSignal
import com.example.domain.model.TeacherReviewStatus

/**
 * موتور تشخیص احتمالی سوءبرداشت‌ها
 * - هرگز از روی یک خطا حکم قطعی نمی‌دهد و وضعیت «نیاز به بررسی بیشتر» برمی‌گرداند.
 * - موارد پیش‌نویس (DRAFT) را فقط در حالت توسعه/بررسی معلم به عنوان قطعی نشان می‌دهد.
 */
class MisconceptionDiagnosticEngine {

  fun analyzeProbabilities(
    attempts: List<AttemptRecord>,
    catalog: List<MisconceptionItem>,
    approvedOverrides: Set<String> = emptySet(),
    includeDraftsInDisplay: Boolean = false,
  ): List<ProbabilisticMisconceptionSignal> {
    if (attempts.isEmpty()) return emptyList()
    val catalogMap = catalog.associateBy { it.id }

    // فقط تلاش‌هایی که خطای واقعی در تشخیص نوع یا مفهوم داشته‌اند را وزن‌دهی می‌کنیم
    val weightedCounts = mutableMapOf<String, Float>()
    val rawCounts = mutableMapOf<String, Int>()

    attempts.filter { !it.isOverallCorrect }.forEach { att ->
      val misId = att.selectedMisconceptionId.ifBlank { return@forEach }
      val weight =
        when (att.outcomeCell) {
          ConfidenceOutcomeCell.CERTAIN_WRONG -> 1.5f
          ConfidenceOutcomeCell.HESITANT_WRONG -> 1.0f
          ConfidenceOutcomeCell.GUESSING_WRONG -> 0.7f
          else -> 0.8f
        }
      weightedCounts[misId] = (weightedCounts[misId] ?: 0f) + weight
      rawCounts[misId] = (rawCounts[misId] ?: 0) + 1
    }

    val totalWeight = weightedCounts.values.sum().coerceAtLeast(1f)

    return weightedCounts.entries
      .mapNotNull { (misId, weight) ->
        val item = catalogMap[misId] ?: return@mapNotNull null
        val isApproved =
          item.reviewStatus == TeacherReviewStatus.TEACHER_APPROVED || misId in approvedOverrides
        if (!isApproved && !includeDraftsInDisplay) {
          // طبق قانون پروژه: به دانش‌آموز فقط موارد تأییدشده معلم به‌عنوان تشخیص رسمی نمایش داده شوند
          return@mapNotNull null
        }
        val count = rawCounts[misId] ?: 0
        val probability = (weight / totalWeight).coerceIn(0f, 1f)
        val isDefinitive = count >= 2

        val label =
          when {
            !isApproved -> "پیشنویس در حال بررسی معلم (احتمال اولیه ${(probability * 100).toInt()}٪)"
            !isDefinitive -> "نیاز به بررسی بیشتر (تنها ۱ مشاهده ثبت شده)"
            probability >= 0.45f -> "احتمال بالای سوءبرداشت (${(probability * 100).toInt()}٪ شواهد)"
            else -> "احتمال متوسط سوءبرداشت (${(probability * 100).toInt()}٪ شواهد)"
          }

        ProbabilisticMisconceptionSignal(
          misconceptionId = misId,
          title = item.title,
          probability = probability,
          statusLabel = label,
          evidenceCount = count,
          isDefinitive = isDefinitive,
          isTeacherApproved = isApproved,
          prerequisiteTopicId = item.prerequisiteTopicId,
        )
      }
      .sortedByDescending { it.probability }
  }
}
