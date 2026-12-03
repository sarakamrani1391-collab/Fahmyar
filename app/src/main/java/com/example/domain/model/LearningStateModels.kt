package com.example.domain.model

enum class ConfidenceLevel(val labelFa: String) {
  CERTAIN("مطمئنم"),
  HESITANT("مردد"),
  GUESSING("حدسی"),
}

enum class ConfidenceOutcomeCell(
  val labelFa: String,
  val descriptionFa: String,
  val masteryWeight: Float,
  val diagnosticPriority: Int,
) {
  CERTAIN_CORRECT(
    labelFa = "تسلط آگاهانه",
    descriptionFa = "پاسخ درست با اطمینان بالا؛ نشانه قوی از یادگیری پایدار است.",
    masteryWeight = 1.0f,
    diagnosticPriority = 0,
  ),
  CERTAIN_WRONG(
    labelFa = "تله‌ی اعتماد به باور غلط",
    descriptionFa = "با اطمینان پاسخ غلط انتخاب شده؛ احتمال وجود سوءبرداشت فعال بالاست و باید در اولویت اصلاح باشد.",
    masteryWeight = 0.0f,
    diagnosticPriority = 3,
  ),
  HESITANT_CORRECT(
    labelFa = "دانش شکننده",
    descriptionFa = "پاسخ درست بوده اما با تردید؛ برای تثبیت به تمرین و مرور تکمیلی نیاز دارد.",
    masteryWeight = 0.65f,
    diagnosticPriority = 1,
  ),
  HESITANT_WRONG(
    labelFa = "سوءبرداشت یا ابهام محتمل",
    descriptionFa = "پاسخ نادرست همراه با تردید؛ نشانه ابهام در مفهوم یا روش حل است.",
    masteryWeight = 0.0f,
    diagnosticPriority = 2,
  ),
  GUESSING_CORRECT(
    labelFa = "حدس موفق (بدون اعتبار تسلط)",
    descriptionFa = "پاسخ درست اما حدسی بوده؛ به عنوان تسلط واقعی شمرده نمی‌شود.",
    masteryWeight = 0.0f,
    diagnosticPriority = 1,
  ),
  GUESSING_WRONG(
    labelFa = "نیازمند یادآوری پایه",
    descriptionFa = "پاسخ حدسی و نادرست بوده؛ احتمال ضعف در مبحث یا پیش‌نیاز وجود دارد.",
    masteryWeight = 0.0f,
    diagnosticPriority = 2,
  ),
}

enum class CaseRoomStatus(val labelFa: String) {
  NEW("جدید"),
  INVESTIGATING("در حال بررسی"),
  NEEDS_PRACTICE("نیازمند تمرین"),
  AWAITING_REEVALUATION("در انتظار ارزیابی مجدد"),
  SOLVED("حل‌شده"),
}

enum class TopicMasteryStatus(val labelFa: String) {
  NOT_STARTED("شروع نشده"),
  LEARNING("در حال یادگیری"),
  NEEDS_PRACTICE("نیازمند تمرین"),
  MASTERED("تسلط پایدار"),
  NEEDS_REVIEW("نیازمند مرور SM-2"),
}

data class AttemptRecord(
  val id: Long = 0,
  val caseId: String,
  val topicId: String,
  val chapterId: String,
  val subjectId: String,
  val selectedLineNumbers: List<Int>,
  val selectedMisconceptionId: String,
  val selectedWhyOptionId: String,
  val isLineCorrect: Boolean,
  val isMisconceptionCorrect: Boolean,
  val isWhyCorrect: Boolean,
  val isSolutionBuildCorrect: Boolean,
  val isOverallCorrect: Boolean,
  val confidence: ConfidenceLevel,
  val outcomeCell: ConfidenceOutcomeCell,
  val timeSpentMs: Long,
  val sessionKey: String,
  val timestamp: Long,
)

data class Sm2ReviewState(
  val caseId: String,
  val topicId: String,
  val chapterId: String,
  val easinessFactor: Float = 2.5f,
  val intervalDays: Int = 1,
  val repetitions: Int = 0,
  val lastReviewedAt: Long = 0L,
  val nextReviewDueAt: Long = 0L,
)

data class TopicMasteryState(
  val topicId: String,
  val chapterId: String,
  val distinctSessionsCount: Int,
  val validNonGuessingAttempts: Int,
  val weightedScore: Float,
  val status: TopicMasteryStatus,
  val lastPracticedAt: Long,
)

data class CaseRoomItem(
  val caseId: String,
  val title: String,
  val chapterId: String,
  val topicId: String,
  val status: CaseRoomStatus,
  val primaryMisconceptionId: String?,
  val evidenceHistory: List<String>,
  val errorCount: Int,
  val reevaluationSuccessCount: Int,
  val updatedAt: Long,
)

data class StudentProfile(
  val displayName: String,
  val gradeName: String = "ریاضی پایه نهم",
  val totalXp: Int,
  val level: Int,
  val rankTitle: String,
  val solvedCrimeCasesCount: Int,
  val convincedDetectiveCount: Int,
  val currentSessionKey: String,
)

data class LearningBadge(
  val id: String,
  val title: String,
  val description: String,
  val xpReward: Int,
  val isUnlocked: Boolean,
  val progressCurrent: Int,
  val progressTarget: Int,
)

data class CrimeSceneEvaluationResult(
  val isLineCorrect: Boolean,
  val isMisconceptionCorrect: Boolean,
  val isWhyCorrect: Boolean,
  val isSolutionBuildCorrect: Boolean,
  val isOverallCorrect: Boolean,
  val outcomeCell: ConfidenceOutcomeCell,
  val probabilisticNotice: String,
  val mood: DetectiveMood,
)

data class MentalProfileSummary(
  val studentName: String,
  val totalAttempts: Int,
  val overallAccuracyPercent: Int,
  val solvedCasesCount: Int,
  val convincedCasesCount: Int,
  val topMisconceptions: List<ProbabilisticMisconceptionSignal>,
  val strengthTopics: List<String>,
  val needsPracticeTopics: List<String>,
  val confidenceCalibrationNotes: List<String>,
  val dueSm2Count: Int,
)
