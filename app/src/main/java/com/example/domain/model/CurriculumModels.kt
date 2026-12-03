package com.example.domain.model

import kotlinx.serialization.Serializable

enum class ThemePreference(val labelFa: String) {
  SYSTEM("مطابق سیستم"),
  LIGHT("حالت روشن"),
  DARK("حالت تاریک"),
}

enum class DetectiveMood(val labelFa: String) {
  THINKING("در حال فکر"),
  CLUE("کشف سرنخ"),
  EXPLAINING("در حال توضیح"),
  SURPRISED("تعجب از پاسخ"),
  CONVINCED("قانع شدم"),
  ENCOURAGING("تشویق و ادامه"),
}

@Serializable
data class SubjectMeta(
  val id: String,
  val title: String,
  val subtitle: String,
  val textbookReference: String,
  val accentColorHex: Long,
)

@Serializable
data class LessonSection(
  val heading: String,
  val body: String,
  val keyFormula: String? = null,
)

@Serializable
data class WorkedExample(
  val id: String,
  val title: String,
  val problem: String,
  val steps: List<String>,
  val finalAnswer: String,
  val commonTrap: String,
)

@Serializable
data class Topic(
  val id: String,
  val chapterId: String,
  val title: String,
  val summary: String,
  val objectives: List<String>,
  val lessonSections: List<LessonSection>,
  val keyPoints: List<String>,
  val workedExamples: List<WorkedExample>,
)

@Serializable
data class Chapter(
  val id: String,
  val subjectId: String,
  val officialNumber: Int,
  val title: String,
  val description: String,
  val targetCaseCount: Int,
  val topics: List<Topic>,
)
