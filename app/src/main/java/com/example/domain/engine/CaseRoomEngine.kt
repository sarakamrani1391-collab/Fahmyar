package com.example.domain.engine

import com.example.domain.model.CaseRoomItem
import com.example.domain.model.CaseRoomStatus
import com.example.domain.model.CrimeSceneCase
import com.example.domain.model.CrimeSceneEvaluationResult

/**
 * مدیریت وضعیت‌های اتاق پرونده‌ها:
 * جدید -> در حال بررسی -> نیازمند تمرین -> در انتظار ارزیابی مجدد -> حل‌شده
 */
class CaseRoomEngine {

  fun updateCaseOnAttempt(
    existing: CaseRoomItem?,
    crimeCase: CrimeSceneCase,
    eval: CrimeSceneEvaluationResult,
    evidenceNote: String,
    nowMs: Long,
  ): CaseRoomItem {
    val prevHistory = existing?.evidenceHistory.orEmpty()
    val updatedHistory = (prevHistory + evidenceNote).takeLast(12)

    if (eval.isOverallCorrect) {
      val prevStatus = existing?.status ?: CaseRoomStatus.NEW
      val nextReevalCount = (existing?.reevaluationSuccessCount ?: 0) + 1
      val nextStatus =
        when {
          prevStatus == CaseRoomStatus.NEW || prevStatus == CaseRoomStatus.INVESTIGATING ->
            CaseRoomStatus.SOLVED
          prevStatus == CaseRoomStatus.NEEDS_PRACTICE ->
            CaseRoomStatus.AWAITING_REEVALUATION
          prevStatus == CaseRoomStatus.AWAITING_REEVALUATION && nextReevalCount >= 1 ->
            CaseRoomStatus.SOLVED
          else -> CaseRoomStatus.SOLVED
        }

      return CaseRoomItem(
        caseId = crimeCase.id,
        title = crimeCase.title,
        chapterId = crimeCase.chapterId,
        topicId = crimeCase.topicId,
        status = nextStatus,
        primaryMisconceptionId = existing?.primaryMisconceptionId ?: crimeCase.primaryMisconceptionId,
        evidenceHistory = updatedHistory,
        errorCount = existing?.errorCount ?: 0,
        reevaluationSuccessCount = nextReevalCount,
        updatedAt = nowMs,
      )
    } else {
      val nextErrorCount = (existing?.errorCount ?: 0) + 1
      val nextStatus =
        when {
          existing == null -> CaseRoomStatus.NEW
          nextErrorCount >= 2 -> CaseRoomStatus.NEEDS_PRACTICE
          else -> CaseRoomStatus.INVESTIGATING
        }

      return CaseRoomItem(
        caseId = crimeCase.id,
        title = crimeCase.title,
        chapterId = crimeCase.chapterId,
        topicId = crimeCase.topicId,
        status = nextStatus,
        primaryMisconceptionId = crimeCase.primaryMisconceptionId,
        evidenceHistory = updatedHistory,
        errorCount = nextErrorCount,
        reevaluationSuccessCount = 0,
        updatedAt = nowMs,
      )
    }
  }
}
