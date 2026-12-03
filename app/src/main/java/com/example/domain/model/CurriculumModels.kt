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
  val diagram: MathVisualDiagram? = null,
)

@Serializable
data class WorkedExample(
  val id: String,
  val title: String,
  val problem: String,
  val steps: List<String>,
  val finalAnswer: String,
  val commonTrap: String,
  val diagram: MathVisualDiagram? = null,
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
  val officialLessonNumber: Int = 0,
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
  val officialLessonsCount: Int = 0,
  val hasVisualDiagrams: Boolean = false,
)

data class Grade9ChapterSlot(
  val officialNumber: Int,
  val chapterId: String,
  val officialTitle: String,
)

object Grade9MathSyllabus {
  val officialEightChapters: List<Grade9ChapterSlot> =
    listOf(
      Grade9ChapterSlot(1, "math9_ch1", "فصل ۱: مجموعه‌ها"),
      Grade9ChapterSlot(2, "math9_ch2", "فصل ۲: عددهای حقیقی"),
      Grade9ChapterSlot(3, "math9_ch3", "فصل ۳: استدلال و اثبات در هندسه"),
      Grade9ChapterSlot(4, "math9_ch4", "فصل ۴: توان و ریشه"),
      Grade9ChapterSlot(5, "math9_ch5", "فصل ۵: عبارت‌های جبری"),
      Grade9ChapterSlot(6, "math9_ch6", "فصل ۶: خط و معادله‌های خطی"),
      Grade9ChapterSlot(7, "math9_ch7", "فصل ۷: عبارت‌های گویا"),
      Grade9ChapterSlot(8, "math9_ch8", "فصل ۸: حجم و مساحت"),
    )
}
