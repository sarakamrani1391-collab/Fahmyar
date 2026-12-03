package com.example.domain.model

import kotlinx.serialization.Serializable

/**
 * نوع معمای تعاملی در اتاق فرار
 */
enum class EscapePuzzleInputType {
  SINGLE_CHOICE,
  MULTI_SELECT,
  NUMERIC_INPUT,
  ORDERING,
  MULTI_BLANK,
}

/**
 * تم معماری و بصری ایزومتریک ۲.۵ بعدی هر یک از ۸ اتاق فرار
 */
enum class EscapeRoomVisualTheme {
  ARCHIVES_SETS,
  MEASUREMENT_LAB,
  GEOMETRY_COURT,
  POWERS_TEMPLE,
  ALGEBRA_FACTORY,
  EQUATIONS_CITY,
  RATIONAL_BANK,
  SOLIDS_ISLAND,
}

/**
 * نوع شیء تعاملی در صحنه ایزومتریک ۲.۵ بعدی
 */
enum class EscapeObjectKind {
  CLUE_BOARD,
  DESK_LEDGER,
  BOOKSHELF_LOCK,
  CIPHER_CHEST,
  VENN_PROJECTOR,
  CODE_MACHINE,
  ZONE_DOOR,
  EXIT_GATE,
  DETECTIVE_STAND,
  NUMBER_LINE_CONSOLE,
  SCALE_BALANCE,
  GEOMETRY_BENCH,
  POWER_CORE,
  CONVEYOR_PRESS,
  COORDINATE_TERMINAL,
  PIPE_VALVE,
  SOLID_PEDESTAL,
  TREASURE_RELIQUARY,
}

/**
 * گزینه معمای اتاق فرار با تحلیل دقیق علت اشتباه
 */
data class EscapePuzzleOption(
  val id: String,
  val label: String,
  val wrongFeedback: String = "",
)

/**
 * جای خالی تعاملی برای معماهای تکمیل عبارت، گام اثبات یا طبقه‌بندی چندبخشی
 */
data class EscapeBlankSlot(
  val id: String,
  val prompt: String,
  val choices: List<EscapePuzzleOption>,
  val correctChoiceId: String,
)

/**
 * مشخصات تصویری نمودار ون سه‌دایره‌ای برای معمای رصدخانه
 */
data class Venn3PreviewSpec(
  val universalLabel: String,
  val setALabel: String,
  val setBLabel: String,
  val setCLabel: String,
  val totalUnionCount: Int,
  val countA: Int,
  val countB: Int,
  val countC: Int,
  val interAB: Int,
  val interAC: Int,
  val interBC: Int,
)

/**
 * معمای چندمرحله‌ای و مفهومی متصل به قفل یا دستگاه در اتاق فرار
 */
data class EscapePuzzle(
  val id: String,
  val title: String,
  val subtitle: String,
  val storyPrompt: String,
  val mathQuestion: String,
  val inputType: EscapePuzzleInputType,
  val options: List<EscapePuzzleOption> = emptyList(),
  val correctOptionIds: Set<String> = emptySet(),
  val orderingTargetIds: List<String> = emptyList(),
  val blankSlots: List<EscapeBlankSlot> = emptyList(),
  val expectedNumericAnswer: Int? = null,
  val numericMisconceptionHints: Map<Int, String> = emptyMap(),
  val numericUnitLabel: String = "",
  val hints: List<String>,
  val stepByStepExplanation: List<String>,
  val misconceptionSummary: String,
  val conceptTag: String,
  val difficultyTierLabel: String = "چالشی",
  val basePoints: Int = 150,
  val hintPenalty: Int = 25,
  val wrongPenalty: Int = 20,
  val venn3Spec: Venn3PreviewSpec? = null,
  val venn2Spec: VennDiagramSpec? = null,
  val diagram: MathVisualDiagram? = null,
)

/**
 * سرنخ قابل جمع‌آوری در کوله‌پشتی کارآگاه
 */
data class EscapeClue(
  val id: String,
  val title: String,
  val badgeLabel: String,
  val storyText: String,
  val mathTip: String,
)

/**
 * شیء تعاملی درون یک بخش از اتاق ایزومتریک ۲.۵ بعدی
 * مختصات ایزومتریک نرمال‌شده در بازه [0f..1f] روی کف تالار قرار می‌گیرند.
 */
data class EscapeInteractiveObject(
  val id: String,
  val zoneId: String,
  val title: String,
  val shortTag: String,
  val kind: EscapeObjectKind,
  val isoX: Float,
  val isoY: Float,
  val elevation: Float = 0.25f,
  val inspectDescription: String,
  val clueRewardId: String? = null,
  val puzzleId: String? = null,
  val requiredSolvedPuzzleIds: Set<String> = emptySet(),
  val lockedMessage: String = "",
  val targetZoneId: String? = null,
  val unlocksZoneId: String? = null,
  val isFinalExit: Boolean = false,
)

/**
 * بخش (منطقه) متصل در نقشه ایزومتریک اتاق فرار
 */
data class EscapeZone(
  val id: String,
  val orderIndex: Int,
  val title: String,
  val subtitle: String,
  val ambianceNote: String,
  val floorThemeRole: String,
  val requiredSolvedPuzzleId: String? = null,
  val lockedReason: String = "",
  val adjacentZoneIds: List<String> = emptyList(),
)

/**
 * تعریف کامل یک اتاق فرار مربوط به یک فصل کتاب ریاضی نهم
 */
data class EscapeRoomDefinition(
  val id: String,
  val chapterId: String,
  val chapterNumber: Int,
  val chapterTitle: String,
  val roomTitle: String,
  val tagline: String,
  val storyIntro: String,
  val escapeVictoryStory: String,
  val estimatedMinutes: Int,
  val difficultyLabel: String,
  val isPlayable: Boolean,
  val comingSoonBadge: String = "به‌زودی",
  val visualTheme: EscapeRoomVisualTheme = EscapeRoomVisualTheme.ARCHIVES_SETS,
  val badgeTitle: String = "نشان کارآگاه",
  val badgeDescription: String = "",
  val zones: List<EscapeZone> = emptyList(),
  val objects: List<EscapeInteractiveObject> = emptyList(),
  val clues: List<EscapeClue> = emptyList(),
  val puzzles: List<EscapePuzzle> = emptyList(),
) {
  val totalPuzzlesCount: Int
    get() = puzzles.size

  val totalCluesCount: Int
    get() = clues.size

  fun zoneById(zoneId: String): EscapeZone? = zones.firstOrNull { it.id == zoneId }

  fun puzzleById(puzzleId: String): EscapePuzzle? = puzzles.firstOrNull { it.id == puzzleId }

  fun clueById(clueId: String): EscapeClue? = clues.firstOrNull { it.id == clueId }

  fun objectById(objectId: String): EscapeInteractiveObject? = objects.firstOrNull { it.id == objectId }
}

/**
 * وضعیت ذخیره‌شده پیشرفت دانش‌آموز در هر اتاق فرار (قابل بازیابی بعد از بستن برنامه)
 */
@Serializable
data class EscapeRoomProgress(
  val roomId: String,
  val currentZoneId: String = "zone_hall",
  val inspectedObjectIds: Set<String> = emptySet(),
  val collectedClueIds: Set<String> = emptySet(),
  val solvedPuzzleIds: Set<String> = emptySet(),
  val revealedHintCounts: Map<String, Int> = emptyMap(),
  val correctAnswersCount: Int = 0,
  val wrongAnswersCount: Int = 0,
  val hintsUsedCount: Int = 0,
  val elapsedTimeMs: Long = 0L,
  val isCompleted: Boolean = false,
  val startedAtMs: Long = 0L,
  val completedAtMs: Long? = null,
  val finalScore: Int = 0,
  val bestScore: Int = 0,
  val wrongAttemptsByPuzzle: Map<String, Int> = emptyMap(),
)

/**
 * نتیجه بررسی پاسخ یک معما در اتاق فرار
 */
data class EscapePuzzleSubmissionOutcome(
  val isCorrect: Boolean,
  val feedbackTitle: String,
  val feedbackMessage: String,
  val stepByStepExplanation: List<String>,
  val misconceptionSummary: String,
  val unlockedNextZoneTitle: String? = null,
  val newlyCollectedClue: EscapeClue? = null,
  val roomJustCompleted: Boolean = false,
  val pointsDelta: Int = 0,
  val updatedProgress: EscapeRoomProgress,
)
