package com.example.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class DifficultyLevel(val labelFa: String, val levelOrder: Int, val xpMultiplier: Int) {
  EASY("آسان", 1, 10),
  MEDIUM("متوسط", 2, 15),
  HARD("دشوار", 3, 22),
  ADVANCED("پیشرفته", 4, 30),
}

@Serializable
enum class QuestionType(val labelFa: String) {
  COMPUTATION("محاسباتی"),
  MULTI_STEP("چندمرحله‌ای"),
  WORD_PROBLEM("مسئله کاربردی"),
  REASONING("استدلال و تحلیل"),
  METHOD_SELECTION("تشخیص روش حل"),
  CONCEPTUAL("مفهومی"),
  CAUSE_EFFECT("علت و معلولی"),
  EXPERIMENT_ANALYSIS("تحلیل آزمایش"),
  DATA_INTERPRETATION("تفسیر نمودار و داده"),
  SCIENCE_APPLICATION("کاربرد مفاهیم علمی"),
  READING_COMPREHENSION("درک مطلب"),
  VOCABULARY_MEANING("معنی واژه"),
  SPELLING("املا"),
  GRAMMAR("دستور زبان و قواعد"),
  LITERARY_DEVICES("آرایه‌های ادبی"),
  TEXT_ANALYSIS("تحلیل متن"),
  TRANSLATION("ترجمه"),
  SENTENCE_ANALYSIS("تحلیل جمله"),
  SENTENCE_CONSTRUCTION("ساخت جمله"),
  LANGUAGE_IN_CONTEXT("کاربرد در موقعیت"),
  HISTORY("تاریخ"),
  GEOGRAPHY("جغرافیا"),
  CIVICS("مدنی و اجتماعی"),
  MAP_ANALYSIS("تحلیل نقشه و موقعیت"),
}

@Serializable
enum class MisconceptionType(val labelFa: String, val shortTip: String) {
  CONCEPTUAL("اشتباه مفهومی", "درک تعریف یا مفهوم اصلی نیاز به بازنگری دارد."),
  PREREQUISITE_GAP("ضعف در پیش‌نیازها", "یک مفهوم پایه از مباحث قبلی هنوز تثبیت نشده است."),
  COMPUTATIONAL("اشتباه محاسباتی", "روش کار درست بوده، اما در محاسبه عددی یا علامت لغزش رخ داده است."),
  CARELESSNESS("بی‌دقتی", "پاسخ شتاب‌زده بوده و نیاز به بررسی دوباره جزئیات دارد."),
  MISREAD_PROMPT("برداشت اشتباه از صورت سؤال", "قیدها، شرط‌ها یا خواسته اصلی سؤال نادیده گرفته شده است."),
  WRONG_METHOD("انتخاب روش حل نامناسب", "راهبرد یا فرمول انتخابی متناسب با ساختار سؤال نبوده است."),
  RULE_APPLICATION("ضعف در به‌کارگیری قاعده", "قاعده یا قانون هنگام اجرا روی مثال درست پیاده نشده است."),
  VOCABULARY_GAP("ناآشنایی با واژگان یا اصطلاحات", "معنی یک واژه یا اصطلاح کلیدی مانع فهم سؤال شده است."),
  NEEDS_MORE_EVIDENCE("نیازمند بررسی بیشتر", "یک خطا به‌تنهایی برای تشخیص قطعی کافی نیست؛ سرنخ بیشتر لازم است."),
}

enum class PracticeMode(val labelFa: String) {
  GUIDED("تمرین هدایت‌شده"),
  INDEPENDENT("آزمون مستقل"),
  DIAGNOSTIC("سؤال تشخیصی"),
  TARGETED_PRACTICE("تمرین اختصاصی"),
  RE_EVALUATION("ارزیابی مجدد"),
}

enum class MasteryStatus(val labelFa: String) {
  NOT_STARTED("شروع نشده"),
  LEARNING("در حال یادگیری"),
  NEEDS_PRACTICE("نیازمند تمرین"),
  MASTERED("تسلط کامل"),
  NEEDS_REVIEW("نیازمند مرور مجدد"),
}

enum class CaseStatus(val labelFa: String) {
  NEW("پرونده جدید"),
  INVESTIGATING("در حال بررسی"),
  NEEDS_PRACTICE("نیازمند تمرین"),
  AWAITING_REEVALUATION("در انتظار ارزیابی مجدد"),
  SOLVED("حل‌شده"),
}

enum class DetectiveMood(val labelFa: String) {
  EXPLAINING("در حال توضیح"),
  THINKING("در حال تفکر"),
  CLUE_DISCOVERED("کشف سرنخ"),
  SURPRISED("تعجب از پاسخ"),
  SUCCESS("موفقیت در پرونده"),
}

enum class ThemePreference(val labelFa: String) {
  SYSTEM("مطابق سیستم"),
  LIGHT("حالت روشن"),
  DARK("حالت تاریک"),
}

enum class TopicContentStatus(val labelFa: String) {
  COMPLETE("کامل (۵۰ سؤال)"),
  PARTIAL("در حال تکمیل"),
  SYLLABUS_ONLY("سرفصل ثبت‌شده (در انتظار بسته محتوا)"),
}

@Serializable
data class Subject(
  val id: String,
  val title: String,
  val subtitle: String,
  val accentColorHex: Long,
  val iconKey: String,
  val textbookReference: String,
  val chapters: List<Chapter>,
)

@Serializable
data class Chapter(
  val id: String,
  val subjectId: String,
  val number: Int,
  val title: String,
  val description: String,
  val topics: List<Topic>,
)

@Serializable
data class Topic(
  val id: String,
  val chapterId: String,
  val subjectId: String,
  val title: String,
  val summary: String,
  val targetQuestionCount: Int = 50,
  val isVerifiedFromTextbook: Boolean = true,
  val prerequisiteTopicIds: List<String> = emptyList(),
  val lesson: Lesson? = null,
) {
  val actualQuestionCount: Int
    get() = lesson?.allQuestions?.size ?: 0

  val contentStatus: TopicContentStatus
    get() =
      when {
        lesson == null -> TopicContentStatus.SYLLABUS_ONLY
        actualQuestionCount >= targetQuestionCount -> TopicContentStatus.COMPLETE
        else -> TopicContentStatus.PARTIAL
      }
}

@Serializable
data class LessonSection(
  val heading: String,
  val body: String,
  val formulaOrRule: String? = null,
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
data class Lesson(
  val id: String,
  val topicId: String,
  val objectives: List<String>,
  val sections: List<LessonSection>,
  val keyPoints: List<String>,
  val workedExamples: List<WorkedExample>,
  val guidedQuestions: List<Question>,
  val independentQuestions: List<Question>,
) {
  val allQuestions: List<Question>
    get() = guidedQuestions + independentQuestions
}

@Serializable
data class QuestionOption(
  val id: String,
  val text: String,
  val misconceptionTypeIfSelected: MisconceptionType? = null,
  val errorReason: String? = null,
)

@Serializable
data class Solution(
  val steps: List<String>,
  val finalAnswer: String,
  val keyRule: String,
)

@Serializable
data class Question(
  val id: String,
  val subjectId: String,
  val chapterId: String,
  val topicId: String,
  val difficulty: DifficultyLevel,
  val type: QuestionType,
  val prompt: String,
  val options: List<QuestionOption>,
  val correctOptionId: String,
  val explanation: String,
  val stepByStepSolution: Solution,
  val misconceptionTags: List<String> = emptyList(),
  val stepHints: List<String> = emptyList(),
  val relatedPracticeIds: List<String> = emptyList(),
  val isDiagnostic: Boolean = false,
)

@Serializable
data class Misconception(
  val id: String,
  val type: MisconceptionType,
  val subjectId: String,
  val topicId: String,
  val title: String,
  val description: String,
  val remediationTip: String,
  val diagnosticPrompt: String,
)

data class Attempt(
  val id: Long = 0,
  val questionId: String,
  val topicId: String,
  val subjectId: String,
  val selectedOptionId: String,
  val isCorrect: Boolean,
  val mode: PracticeMode,
  val detectedMisconceptionType: MisconceptionType?,
  val misconceptionTag: String?,
  val timeSpentMs: Long,
  val timestamp: Long,
)

data class LearningMastery(
  val topicId: String,
  val subjectId: String,
  val masteryScore: Float,
  val independentCorrectCount: Int,
  val independentAttemptCount: Int,
  val streakCount: Int,
  val currentDifficulty: DifficultyLevel,
  val status: MasteryStatus,
  val lastPracticedAt: Long,
  val nextReviewDueAt: Long,
)

data class CaseFile(
  val id: String,
  val title: String,
  val subjectId: String,
  val topicId: String,
  val status: CaseStatus,
  val primaryMisconception: MisconceptionType,
  val identifiedProblem: String,
  val evidenceSummary: String,
  val detectiveAnalysis: String,
  val learningRecommendation: String,
  val recommendedQuestionIds: List<String>,
  val prerequisiteTopicId: String?,
  val errorCount: Int,
  val reevaluationSuccessCount: Int,
  val createdAt: Long,
  val updatedAt: Long,
)

data class Achievement(
  val id: String,
  val title: String,
  val description: String,
  val iconKey: String,
  val xpReward: Int,
  val isUnlocked: Boolean,
  val unlockedAt: Long?,
  val progressCurrent: Int,
  val progressTarget: Int,
)

data class UserProfile(
  val displayName: String,
  val gradeName: String = "پایه نهم متوسطه اول",
  val startedAt: Long,
  val totalXp: Int,
  val detectiveLevel: Int,
  val detectiveRankTitle: String,
  val streakDays: Int,
  val lastStudyDayKey: String,
  val solvedCasesCount: Int,
)

@Serializable
data class ContentVersion(
  val versionCode: Int,
  val versionName: String,
  val updatedAt: Long,
  val sourceUrl: String,
  val checksumSha256: String,
  val statusMessage: String,
  val isBundled: Boolean,
)

data class DailyMission(
  val id: String,
  val title: String,
  val description: String,
  val currentProgress: Int,
  val targetProgress: Int,
  val xpReward: Int,
) {
  val isCompleted: Boolean
    get() = currentProgress >= targetProgress
}

data class ErrorAnalysisResult(
  val isCorrect: Boolean,
  val detectedType: MisconceptionType,
  val confidenceLabel: String,
  val isDefinitive: Boolean,
  val whySelectedOptionIsWrong: String,
  val simplePatternExplanation: String,
  val stepByStepSolution: Solution,
  val similarExample: WorkedExample?,
  val followUpDiagnosticQuestion: Question?,
  val suggestedPrerequisiteTopicId: String?,
  val mood: DetectiveMood,
)
