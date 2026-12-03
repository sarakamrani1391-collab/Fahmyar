package com.example.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class TeacherReviewStatus(val labelFa: String) {
  DRAFT("پیشنویس (نیازمند تأیید معلم)"),
  TEACHER_APPROVED("تأییدشده توسط معلم"),
}

@Serializable
data class MisconceptionItem(
  val id: String,
  val subjectId: String,
  val chapterId: String,
  val title: String,
  val description: String,
  val exampleWrong: String,
  val exampleRight: String,
  val possibleRootCause: String,
  val relatedCaseIds: List<String> = emptyList(),
  val prerequisiteTopicId: String? = null,
  val reviewStatus: TeacherReviewStatus = TeacherReviewStatus.DRAFT,
)

data class ProbabilisticMisconceptionSignal(
  val misconceptionId: String,
  val title: String,
  val probability: Float,
  val statusLabel: String,
  val evidenceCount: Int,
  val isDefinitive: Boolean,
  val isTeacherApproved: Boolean,
  val prerequisiteTopicId: String?,
)
