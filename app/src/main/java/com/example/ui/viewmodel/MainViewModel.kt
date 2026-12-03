package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.content.EscapeRoomCatalog
import com.example.data.content.LoadedCurriculum
import com.example.data.export.MentalProfilePdfExporter
import com.example.data.repository.CrimeSubmissionOutcome
import com.example.data.repository.LearningRepository
import com.example.data.repository.TeachSubmissionOutcome
import com.example.domain.model.AppColorTheme
import com.example.domain.model.AppearanceSettings
import com.example.domain.model.AttemptRecord
import com.example.domain.model.CaseRoomItem
import com.example.domain.model.CaseRoomStatus
import com.example.domain.model.ConfidenceLevel
import com.example.domain.model.CrimeSceneCase
import com.example.domain.model.EscapeClue
import com.example.domain.model.EscapePuzzleSubmissionOutcome
import com.example.domain.model.EscapeRoomDefinition
import com.example.domain.model.EscapeRoomProgress
import com.example.domain.model.FontScaleLevel
import com.example.domain.model.LearningBadge
import com.example.domain.model.MentalProfileSummary
import com.example.domain.model.PrerequisiteNode
import com.example.domain.model.ProbabilisticMisconceptionSignal
import com.example.domain.model.Sm2ReviewState
import com.example.domain.model.StudentProfile
import com.example.domain.model.TeachDetectiveCase
import com.example.domain.model.ThemePreference
import com.example.domain.model.TopicMasteryState
import com.example.domain.model.TopicMasteryStatus
import java.io.OutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class MainUiState(
  val isLoading: Boolean = true,
  val curriculum: LoadedCurriculum? = null,
  val attempts: List<AttemptRecord> = emptyList(),
  val caseRoomItems: List<CaseRoomItem> = emptyList(),
  val sm2Reviews: List<Sm2ReviewState> = emptyList(),
  val topicMasteries: List<TopicMasteryState> = emptyList(),
  val convincedTeachCaseIds: Set<String> = emptySet(),
  val approvedMisconceptionOverrides: Set<String> = emptySet(),
  val studentProfile: StudentProfile? = null,
  val badges: List<LearningBadge> = emptyList(),
  val appearanceSettings: AppearanceSettings = AppearanceSettings(),
  val themePreference: ThemePreference = appearanceSettings.themePreference,
  val colorTheme: AppColorTheme = appearanceSettings.colorTheme,
  val fontScaleLevel: FontScaleLevel = appearanceSettings.fontScaleLevel,
  val devShowDraftMisconceptions: Boolean = false,
  val lastActiveCaseId: String? = null,
  val probabilisticMisconceptions: List<ProbabilisticMisconceptionSignal> = emptyList(),
  val confidenceCalibrationNotes: List<String> = emptyList(),
  val dueSm2Reviews: List<Sm2ReviewState> = emptyList(),
  val escapeRooms: List<EscapeRoomDefinition> = EscapeRoomCatalog.allRooms,
  val escapeRoomProgressById: Map<String, EscapeRoomProgress> = emptyMap(),
) {
  val caseRoomById: Map<String, CaseRoomItem>
    get() = caseRoomItems.associateBy { it.caseId }

  val sm2ByCaseId: Map<String, Sm2ReviewState>
    get() = sm2Reviews.associateBy { it.caseId }

  val masteryByTopicId: Map<String, TopicMasteryState>
    get() = topicMasteries.associateBy { it.topicId }

  val solvedCasesCount: Int
    get() = caseRoomItems.count { it.status == CaseRoomStatus.SOLVED }

  val totalCrimeCasesCount: Int
    get() = curriculum?.crimeSceneCases?.size ?: 0

  val overallReadinessFraction: Float
    get() {
      val totalCases = totalCrimeCasesCount
      val totalTeach = curriculum?.teachDetectiveCases?.size ?: 0
      val denominator = totalCases + totalTeach
      if (denominator == 0) return 0f
      val solved = solvedCasesCount
      val convinced = convincedTeachCaseIds.size
      return ((solved + convinced).toFloat() / denominator).coerceIn(0f, 1f)
    }

  fun solvedCountForChapter(chapterId: String): Int {
    val chapterCaseIds =
      curriculum?.casesForChapter(chapterId)?.map { it.id }?.toSet().orEmpty()
    return caseRoomItems.count { it.caseId in chapterCaseIds && it.status == CaseRoomStatus.SOLVED }
  }

  fun buildMentalProfileSummary(): MentalProfileSummary {
    val allTopics = curriculum?.chapters?.flatMap { it.topics }.orEmpty().associateBy { it.id }
    val strengths =
      topicMasteries
        .filter { it.status == TopicMasteryStatus.MASTERED }
        .mapNotNull { allTopics[it.topicId]?.title }
    val needsPractice =
      topicMasteries
        .filter {
          it.status == TopicMasteryStatus.NEEDS_PRACTICE ||
            it.status == TopicMasteryStatus.NEEDS_REVIEW
        }
        .mapNotNull { allTopics[it.topicId]?.title }

    val accuracy =
      if (attempts.isEmpty()) 0
      else ((attempts.count { it.isOverallCorrect } * 100f) / attempts.size).toInt()

    return MentalProfileSummary(
      studentName = studentProfile?.displayName ?: "دانش‌آموز پایه نهم",
      totalAttempts = attempts.size,
      overallAccuracyPercent = accuracy,
      solvedCasesCount = solvedCasesCount,
      convincedCasesCount = convincedTeachCaseIds.size,
      topMisconceptions = probabilisticMisconceptions.take(3),
      strengthTopics = strengths,
      needsPracticeTopics = needsPractice,
      confidenceCalibrationNotes = confidenceCalibrationNotes,
      dueSm2Count = dueSm2Reviews.size,
    )
  }
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

  private val repository = LearningRepository(application)
  private val pdfExporter = MentalProfilePdfExporter(application)

  private data class CoreBundle(
    val curriculum: LoadedCurriculum?,
    val attempts: List<AttemptRecord>,
    val caseRoomItems: List<CaseRoomItem>,
    val sm2Reviews: List<Sm2ReviewState>,
    val topicMasteries: List<TopicMasteryState>,
  )

  private data class SecondaryBundle(
    val convincedTeachCaseIds: Set<String>,
    val approvedOverrides: Set<String>,
    val profile: StudentProfile,
    val badges: List<LearningBadge>,
    val appearanceSettings: AppearanceSettings,
  )

  private val coreFlow: Flow<CoreBundle> =
    combine(
      repository.curriculum,
      repository.attempts,
      repository.caseRoomItems,
      repository.sm2Reviews,
      repository.topicMasteries,
    ) { curr, att, cases, sm2, mast ->
      CoreBundle(curr, att, cases, sm2, mast)
    }

  private val secondaryFlow: Flow<SecondaryBundle> =
    combine(
      repository.convincedTeachCaseIds,
      repository.approvedMisconceptionOverrides,
      repository.studentProfile,
      repository.badges,
      repository.appearanceSettings,
    ) { convinced, overrides, prof, badges, appearance ->
      SecondaryBundle(convinced, overrides, prof, badges, appearance)
    }

  val uiState: StateFlow<MainUiState> =
    combine(
      coreFlow,
      secondaryFlow,
      repository.devShowDraftMisconceptions,
      repository.lastActiveCaseId,
      repository.escapeRoomProgressById,
    ) { core, sec, showDrafts, lastCaseId, escapeProgress ->
      val now = System.currentTimeMillis()
      val catalog = core.curriculum?.misconceptionCatalog.orEmpty()
      val signals =
        repository.misconceptionEngine.analyzeProbabilities(
          attempts = core.attempts,
          catalog = catalog,
          approvedOverrides = sec.approvedOverrides,
          includeDraftsInDisplay = showDrafts,
        )
      val calibration = repository.confidenceEngine.summarizeCalibration(core.attempts)
      val dueReviews = core.sm2Reviews.filter { it.nextReviewDueAt in 1L..now }

      MainUiState(
        isLoading = core.curriculum == null,
        curriculum = core.curriculum,
        attempts = core.attempts,
        caseRoomItems = core.caseRoomItems,
        sm2Reviews = core.sm2Reviews,
        topicMasteries = core.topicMasteries,
        convincedTeachCaseIds = sec.convincedTeachCaseIds,
        approvedMisconceptionOverrides = sec.approvedOverrides,
        studentProfile = sec.profile,
        badges = sec.badges,
        appearanceSettings = sec.appearanceSettings,
        themePreference = sec.appearanceSettings.themePreference,
        colorTheme = sec.appearanceSettings.colorTheme,
        fontScaleLevel = sec.appearanceSettings.fontScaleLevel,
        devShowDraftMisconceptions = showDrafts,
        lastActiveCaseId = lastCaseId,
        probabilisticMisconceptions = signals,
        confidenceCalibrationNotes = calibration,
        dueSm2Reviews = dueReviews,
        escapeRooms = EscapeRoomCatalog.allRooms,
        escapeRoomProgressById = escapeProgress,
      )
    }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState(),
      )

  init {
    viewModelScope.launch {
      repository.initialize()
    }
  }

  suspend fun submitCrimeSceneAttempt(
    crimeCase: CrimeSceneCase,
    selectedLines: Set<Int>,
    selectedMisconceptionId: String,
    selectedWhyOptionId: String,
    selectedSolutionSteps: Map<Int, String>,
    confidence: ConfidenceLevel,
    timeSpentMs: Long,
  ): CrimeSubmissionOutcome =
    repository.submitCrimeSceneAttempt(
      crimeCase = crimeCase,
      selectedLines = selectedLines,
      selectedMisconceptionId = selectedMisconceptionId,
      selectedWhyOptionId = selectedWhyOptionId,
      selectedSolutionSteps = selectedSolutionSteps,
      confidence = confidence,
      timeSpentMs = timeSpentMs,
    )

  suspend fun submitTeachDetectiveAttempt(
    teachCase: TeachDetectiveCase,
    firstValue: Int,
    secondValue: Int,
    selectedReasoningAnswers: Map<Int, String>,
  ): TeachSubmissionOutcome =
    repository.submitTeachDetectiveAttempt(
      teachCase = teachCase,
      firstValue = firstValue,
      secondValue = secondValue,
      selectedReasoningAnswers = selectedReasoningAnswers,
    )

  fun findDirectPrerequisites(topicOrNodeId: String): List<PrerequisiteNode> {
    val graph = uiState.value.curriculum?.prerequisiteGraph ?: return emptyList()
    return repository.prerequisiteEngine.findDirectPrerequisites(topicOrNodeId, graph)
  }

  fun findPrerequisiteChain(topicOrNodeId: String): List<PrerequisiteNode> {
    val graph = uiState.value.curriculum?.prerequisiteGraph ?: return emptyList()
    return repository.prerequisiteEngine.findRootChain(topicOrNodeId, graph)
  }

  suspend fun exportMentalProfilePdf(outputStream: OutputStream): Result<Unit> =
    withContext(Dispatchers.IO) {
      runCatching {
        val summary = uiState.value.buildMentalProfileSummary()
        pdfExporter.writePdfToStream(summary, outputStream)
      }
    }

  fun updateDisplayName(name: String) {
    viewModelScope.launch { repository.updateDisplayName(name) }
  }

  fun setThemePreference(pref: ThemePreference) {
    viewModelScope.launch { repository.setThemePreference(pref) }
  }

  fun setColorTheme(theme: AppColorTheme) {
    viewModelScope.launch { repository.setColorTheme(theme) }
  }

  fun setFontScaleLevel(level: FontScaleLevel) {
    viewModelScope.launch { repository.setFontScaleLevel(level) }
  }

  fun resetAppearanceDefaults() {
    viewModelScope.launch { repository.resetAppearanceDefaults() }
  }

  fun setDevShowDraftMisconceptions(enabled: Boolean) {
    viewModelScope.launch { repository.setDevShowDraftMisconceptions(enabled) }
  }

  fun toggleTeacherApproval(misconceptionId: String, approved: Boolean) {
    viewModelScope.launch { repository.toggleTeacherApproval(misconceptionId, approved) }
  }

  fun markLastActiveCase(caseId: String?) {
    viewModelScope.launch { repository.markLastActiveCase(caseId) }
  }

  suspend fun enterEscapeRoom(room: EscapeRoomDefinition): EscapeRoomProgress =
    repository.ensureEscapeRoomStarted(room)

  suspend fun moveToEscapeZone(room: EscapeRoomDefinition, zoneId: String): EscapeRoomProgress =
    repository.moveToEscapeZone(room, zoneId)

  suspend fun inspectEscapeObject(
    room: EscapeRoomDefinition,
    objectId: String,
  ): Pair<EscapeRoomProgress, EscapeClue?> =
    repository.inspectEscapeObject(room, objectId)

  suspend fun requestEscapeHint(
    room: EscapeRoomDefinition,
    puzzleId: String,
  ): Pair<EscapeRoomProgress, String?> =
    repository.requestEscapeHint(room, puzzleId)

  suspend fun submitEscapePuzzle(
    room: EscapeRoomDefinition,
    puzzleId: String,
    selectedOptionIds: Set<String> = emptySet(),
    numericInputText: String = "",
    selectedOrderedIds: List<String> = emptyList(),
    selectedBlankAnswers: Map<String, String> = emptyMap(),
  ): EscapePuzzleSubmissionOutcome? =
    repository.submitEscapePuzzleAnswer(
      room = room,
      puzzleId = puzzleId,
      selectedOptionIds = selectedOptionIds,
      numericInputText = numericInputText,
      selectedOrderedIds = selectedOrderedIds,
      selectedBlankAnswers = selectedBlankAnswers,
    )

  fun tickEscapeRoomTime(room: EscapeRoomDefinition, deltaMs: Long) {
    viewModelScope.launch { repository.addEscapeRoomElapsedTime(room, deltaMs) }
  }

  fun resetEscapeRoom(room: EscapeRoomDefinition) {
    viewModelScope.launch { repository.resetEscapeRoom(room) }
  }
}
