package com.example.data.repository

import android.content.Context
import com.example.data.content.ContentPackLoader
import com.example.data.content.LoadedCurriculum
import com.example.data.local.datastore.UserPreferencesDataStore
import com.example.data.local.db.AppDatabase
import com.example.data.local.db.AttemptEntity
import com.example.data.local.db.CaseRoomEntity
import com.example.data.local.db.Sm2ReviewEntity
import com.example.data.local.db.TeachProgressEntity
import com.example.data.local.db.TeacherApprovedOverrideEntity
import com.example.data.local.db.TopicMasteryEntity
import com.example.data.local.db.StudentProfileEntity
import com.example.data.local.db.UnlockedBadgeEntity
import com.example.domain.engine.CaseRoomEngine
import com.example.domain.engine.ConfidenceMatrixEngine
import com.example.domain.engine.CrimeSceneEvaluator
import com.example.domain.engine.EscapeRoomEngine
import com.example.domain.engine.GamificationEngine
import com.example.domain.engine.MasteryAndSm2Engine
import com.example.domain.engine.MisconceptionDiagnosticEngine
import com.example.domain.engine.PrerequisiteGraphEngine
import com.example.domain.engine.TeachDetectiveEngine
import com.example.domain.model.AppColorTheme
import com.example.domain.model.AppearanceSettings
import com.example.domain.model.AttemptRecord
import com.example.domain.model.CaseRoomItem
import com.example.domain.model.CaseRoomStatus
import com.example.domain.model.ConfidenceLevel
import com.example.domain.model.CrimeSceneCase
import com.example.domain.model.CrimeSceneEvaluationResult
import com.example.domain.model.EscapeClue
import com.example.domain.model.EscapePuzzleSubmissionOutcome
import com.example.domain.model.EscapeRoomDefinition
import com.example.domain.model.EscapeRoomProgress
import com.example.domain.model.FontScaleLevel
import com.example.domain.model.LearningBadge
import com.example.domain.model.Sm2ReviewState
import com.example.domain.model.StudentProfile
import com.example.domain.model.TeachDetectiveCase
import com.example.domain.model.TeachEvaluationResult
import com.example.domain.model.ThemePreference
import com.example.domain.model.TopicMasteryState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

data class CrimeSubmissionOutcome(
  val evaluation: CrimeSceneEvaluationResult,
  val attempt: AttemptRecord,
  val updatedCaseRoom: CaseRoomItem,
  val earnedXp: Int,
  val newlyUnlockedBadges: List<LearningBadge>,
  val nextSm2ReviewAt: Long?,
)

data class TeachSubmissionOutcome(
  val evaluation: TeachEvaluationResult,
  val earnedXp: Int,
  val newlyUnlockedBadges: List<LearningBadge>,
)

class LearningRepository(context: Context) {

  private val appContext = context.applicationContext
  private val db = AppDatabase.getInstance(appContext)
  private val dao = db.learningDao()
  private val prefs = UserPreferencesDataStore(appContext)
  private val loader = ContentPackLoader(appContext)

  val confidenceEngine = ConfidenceMatrixEngine()
  val crimeEvaluator = CrimeSceneEvaluator(confidenceEngine)
  val teachEngine = TeachDetectiveEngine()
  val misconceptionEngine = MisconceptionDiagnosticEngine()
  val masteryAndSm2Engine = MasteryAndSm2Engine()
  val caseRoomEngine = CaseRoomEngine()
  val prerequisiteEngine = PrerequisiteGraphEngine()
  val gamificationEngine = GamificationEngine()
  val escapeRoomEngine = EscapeRoomEngine()

  private val _curriculum = MutableStateFlow<LoadedCurriculum?>(null)
  val curriculum: StateFlow<LoadedCurriculum?> = _curriculum.asStateFlow()

  val attempts: Flow<List<AttemptRecord>> =
    dao.observeAllAttempts().map { list -> list.map { it.toDomain() } }

  val caseRoomItems: Flow<List<CaseRoomItem>> =
    dao.observeCaseRoom().map { list -> list.map { it.toDomain() } }

  val sm2Reviews: Flow<List<Sm2ReviewState>> =
    dao.observeSm2Reviews().map { list -> list.map { it.toDomain() } }

  val topicMasteries: Flow<List<TopicMasteryState>> =
    dao.observeTopicMasteries().map { list -> list.map { it.toDomain() } }

  val convincedTeachCaseIds: Flow<Set<String>> =
    dao.observeTeachProgress().map { list ->
      list.filter { it.isConvinced }.map { it.teachCaseId }.toSet()
    }

  val approvedMisconceptionOverrides: Flow<Set<String>> =
    dao.observeTeacherApprovedOverrides().map { list -> list.map { it.misconceptionId }.toSet() }

  val studentProfile: Flow<StudentProfile> =
    dao.observeStudentProfile().map { it?.toDomain() ?: defaultProfile() }

  val themePreference: Flow<ThemePreference> = prefs.themePreference
  val colorTheme: Flow<AppColorTheme> = prefs.colorTheme
  val fontScaleLevel: Flow<FontScaleLevel> = prefs.fontScaleLevel
  val appearanceSettings: Flow<AppearanceSettings> = prefs.appearanceSettings
  val devShowDraftMisconceptions: Flow<Boolean> = prefs.devShowDraftMisconceptions
  val lastActiveCaseId: Flow<String?> = prefs.lastActiveCaseId
  val escapeRoomProgressById: Flow<Map<String, EscapeRoomProgress>> = prefs.escapeRoomProgressById

  val badges: Flow<List<LearningBadge>> =
    combine(attempts, caseRoomItems, convincedTeachCaseIds, topicMasteries) {
      att,
      cases,
      convinced,
      mast ->
      gamificationEngine.evaluateBadges(
        attempts = att,
        solvedCaseCount = cases.count { it.status == CaseRoomStatus.SOLVED },
        convincedCount = convinced.size,
        masteries = mast,
      )
    }

  suspend fun initialize() {
    _curriculum.value = loader.loadCurriculum()
    val todayKey = currentDayKey(System.currentTimeMillis())
    val existing = dao.getStudentProfileOnce()
    if (existing == null) {
      dao.upsertStudentProfile(StudentProfileEntity.fromDomain(defaultProfile(todayKey)))
    } else if (existing.currentSessionKey != todayKey) {
      dao.upsertStudentProfile(existing.copy(currentSessionKey = todayKey))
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
  ): CrimeSubmissionOutcome {
    val now = System.currentTimeMillis()
    val sessionKey = currentDayKey(now)
    val topicAttempts = dao.getAttemptsForTopic(crimeCase.topicId).map { it.toDomain() }
    val priorWrongCount = topicAttempts.count { !it.isOverallCorrect }

    val eval =
      crimeEvaluator.evaluate(
        crimeCase = crimeCase,
        selectedLineNumbers = selectedLines,
        selectedMisconceptionId = selectedMisconceptionId,
        selectedWhyOptionId = selectedWhyOptionId,
        selectedSolutionStepOptions = selectedSolutionSteps,
        confidence = confidence,
        priorWrongCountOnTopic = priorWrongCount,
      )

    val record =
      AttemptRecord(
        caseId = crimeCase.id,
        topicId = crimeCase.topicId,
        chapterId = crimeCase.chapterId,
        subjectId = crimeCase.subjectId,
        selectedLineNumbers = selectedLines.sorted(),
        selectedMisconceptionId = selectedMisconceptionId,
        selectedWhyOptionId = selectedWhyOptionId,
        isLineCorrect = eval.isLineCorrect,
        isMisconceptionCorrect = eval.isMisconceptionCorrect,
        isWhyCorrect = eval.isWhyCorrect,
        isSolutionBuildCorrect = eval.isSolutionBuildCorrect,
        isOverallCorrect = eval.isOverallCorrect,
        confidence = confidence,
        outcomeCell = eval.outcomeCell,
        timeSpentMs = timeSpentMs,
        sessionKey = sessionKey,
        timestamp = now,
      )
    dao.insertAttempt(AttemptEntity.fromDomain(record))

    // ثبت/به‌روزرسانی وضعیت در اتاق پرونده‌ها
    val existingCase = dao.getCaseRoomItem(crimeCase.id)?.toDomain()
    val evidenceNote =
      if (eval.isOverallCorrect) {
        "بررسی موفق (${confidence.labelFa}) — ${eval.outcomeCell.labelFa}"
      } else {
        "خطا (${confidence.labelFa}) — ${eval.outcomeCell.labelFa}"
      }
    val updatedCase =
      caseRoomEngine.updateCaseOnAttempt(
        existing = existingCase,
        crimeCase = crimeCase,
        eval = eval,
        evidenceNote = evidenceNote,
        nowMs = now,
      )
    dao.upsertCaseRoomItem(CaseRoomEntity.fromDomain(updatedCase))
    prefs.setLastActiveCaseId(
      if (updatedCase.status == CaseRoomStatus.SOLVED) null else crimeCase.id
    )

    // به‌روزرسانی مرور فاصله‌دار SM-2 برای پرونده‌های حل‌شده یا در حال مرور
    var nextReviewAt: Long? = null
    if (updatedCase.status == CaseRoomStatus.SOLVED || dao.getSm2Review(crimeCase.id) != null) {
      val prevSm2 = dao.getSm2Review(crimeCase.id)?.toDomain()
      val quality = masteryAndSm2Engine.qualityFromOutcome(eval.outcomeCell)
      val nextSm2 =
        masteryAndSm2Engine.updateSm2(
          current = prevSm2,
          caseId = crimeCase.id,
          topicId = crimeCase.topicId,
          chapterId = crimeCase.chapterId,
          quality = quality,
          nowMs = now,
        )
      dao.upsertSm2Review(Sm2ReviewEntity.fromDomain(nextSm2))
      nextReviewAt = nextSm2.nextReviewDueAt
    }

    // به‌روزرسانی تسلط چندجلسه‌ای مبحث
    val updatedTopicAttempts = topicAttempts + record
    val topicSm2 = dao.getSm2ReviewsForTopic(crimeCase.topicId).map { it.toDomain() }
    val mastery =
      masteryAndSm2Engine.evaluateTopicMastery(
        topicId = crimeCase.topicId,
        chapterId = crimeCase.chapterId,
        attemptsInTopic = updatedTopicAttempts,
        sm2ReviewsInTopic = topicSm2,
        nowMs = now,
      )
    dao.upsertTopicMastery(TopicMasteryEntity.fromDomain(mastery))

    // امتیاز واقعی و نشان‌ها
    val earnedXp =
      gamificationEngine.xpForCrimeScene(
        difficulty = crimeCase.difficultyTier,
        isOverallCorrect = eval.isOverallCorrect,
        outcomeCell = eval.outcomeCell,
      )
    val (newBadges, badgeXp) = syncProfileAndBadges(earnedXp, now)

    return CrimeSubmissionOutcome(
      evaluation = eval,
      attempt = record,
      updatedCaseRoom = updatedCase,
      earnedXp = earnedXp + badgeXp,
      newlyUnlockedBadges = newBadges,
      nextSm2ReviewAt = nextReviewAt,
    )
  }

  suspend fun submitTeachDetectiveAttempt(
    teachCase: TeachDetectiveCase,
    firstValue: Int,
    secondValue: Int,
    selectedReasoningAnswers: Map<Int, String>,
  ): TeachSubmissionOutcome {
    val now = System.currentTimeMillis()
    val eval =
      teachEngine.evaluate(
        teachCase = teachCase,
        firstValue = firstValue,
        secondValue = secondValue,
        selectedReasoningAnswers = selectedReasoningAnswers,
      )

    val prev = dao.getTeachProgress(teachCase.id)
    val wasAlreadyConvinced = prev?.isConvinced == true
    val nowConvinced = wasAlreadyConvinced || eval.isConvinced
    dao.upsertTeachProgress(
      TeachProgressEntity(
        teachCaseId = teachCase.id,
        isConvinced = nowConvinced,
        attemptsCount = (prev?.attemptsCount ?: 0) + 1,
        updatedAt = now,
      )
    )

    val earnedXp =
      if (eval.isConvinced && !wasAlreadyConvinced) {
        gamificationEngine.xpForConvincingDetective()
      } else {
        0
      }
    val (newBadges, badgeXp) = syncProfileAndBadges(earnedXp, now)

    return TeachSubmissionOutcome(
      evaluation = eval,
      earnedXp = earnedXp + badgeXp,
      newlyUnlockedBadges = newBadges,
    )
  }

  private suspend fun syncProfileAndBadges(
    earnedXp: Int,
    nowMs: Long,
  ): Pair<List<LearningBadge>, Int> {
    val allAttempts = dao.observeAllAttempts().first().map { it.toDomain() }
    val allCases = dao.observeCaseRoom().first().map { it.toDomain() }
    val convincedCount = dao.observeTeachProgress().first().count { it.isConvinced }
    val allMasteries = dao.observeTopicMasteries().first().map { it.toDomain() }
    val unlockedIds = dao.observeUnlockedBadges().first().map { it.badgeId }.toSet()

    val solvedCount = allCases.count { it.status == CaseRoomStatus.SOLVED }
    val evaluatedBadges =
      gamificationEngine.evaluateBadges(
        attempts = allAttempts,
        solvedCaseCount = solvedCount,
        convincedCount = convincedCount,
        masteries = allMasteries,
      )

    val newlyUnlocked = evaluatedBadges.filter { it.isUnlocked && it.id !in unlockedIds }
    if (newlyUnlocked.isNotEmpty()) {
      dao.insertUnlockedBadges(
        newlyUnlocked.map { UnlockedBadgeEntity(badgeId = it.id, unlockedAt = nowMs) }
      )
    }

    val badgeXp = newlyUnlocked.sumOf { it.xpReward }
    val currentProfile = dao.getStudentProfileOnce()?.toDomain() ?: defaultProfile()
    val totalXp = currentProfile.totalXp + earnedXp + badgeXp
    val (level, rankTitle) = gamificationEngine.computeLevelAndTitle(totalXp)

    dao.upsertStudentProfile(
      StudentProfileEntity.fromDomain(
        currentProfile.copy(
          totalXp = totalXp,
          level = level,
          rankTitle = rankTitle,
          solvedCrimeCasesCount = solvedCount,
          convincedDetectiveCount = convincedCount,
          currentSessionKey = currentDayKey(nowMs),
        )
      )
    )

    return newlyUnlocked to badgeXp
  }

  suspend fun updateDisplayName(name: String) {
    val clean = name.trim().take(30)
    if (clean.isEmpty()) return
    val current = dao.getStudentProfileOnce()?.toDomain() ?: defaultProfile()
    dao.upsertStudentProfile(StudentProfileEntity.fromDomain(current.copy(displayName = clean)))
  }

  suspend fun setThemePreference(pref: ThemePreference) = prefs.setThemePreference(pref)

  suspend fun setColorTheme(theme: AppColorTheme) = prefs.setColorTheme(theme)

  suspend fun setFontScaleLevel(level: FontScaleLevel) = prefs.setFontScaleLevel(level)

  suspend fun resetAppearanceDefaults() = prefs.resetAppearanceDefaults()

  suspend fun setDevShowDraftMisconceptions(enabled: Boolean) =
    prefs.setDevShowDraftMisconceptions(enabled)

  suspend fun toggleTeacherApproval(misconceptionId: String, approved: Boolean) {
    if (approved) {
      dao.insertTeacherApprovedOverride(
        TeacherApprovedOverrideEntity(misconceptionId, System.currentTimeMillis())
      )
    } else {
      dao.deleteTeacherApprovedOverride(misconceptionId)
    }
  }

  suspend fun markLastActiveCase(caseId: String?) {
    prefs.setLastActiveCaseId(caseId)
  }

  suspend fun ensureEscapeRoomStarted(room: EscapeRoomDefinition): EscapeRoomProgress {
    val now = System.currentTimeMillis()
    return prefs.updateEscapeRoomProgress(room.id) { existing ->
      existing ?: escapeRoomEngine.initialProgress(room, now)
    }
  }

  suspend fun moveToEscapeZone(room: EscapeRoomDefinition, targetZoneId: String): EscapeRoomProgress {
    val now = System.currentTimeMillis()
    return prefs.updateEscapeRoomProgress(room.id) { existing ->
      val current = existing ?: escapeRoomEngine.initialProgress(room, now)
      escapeRoomEngine.moveToZone(room, current, targetZoneId, now)
    }
  }

  suspend fun inspectEscapeObject(
    room: EscapeRoomDefinition,
    objectId: String,
  ): Pair<EscapeRoomProgress, EscapeClue?> {
    val obj = room.objectById(objectId) ?: return ensureEscapeRoomStarted(room) to null
    val now = System.currentTimeMillis()
    var discoveredClue: EscapeClue? = null
    val updated =
      prefs.updateEscapeRoomProgress(room.id) { existing ->
        val current = existing ?: escapeRoomEngine.initialProgress(room, now)
        val (next, clue) = escapeRoomEngine.inspectObject(room, current, obj, now)
        discoveredClue = clue
        next
      }
    return updated to discoveredClue
  }

  suspend fun requestEscapeHint(
    room: EscapeRoomDefinition,
    puzzleId: String,
  ): Pair<EscapeRoomProgress, String?> {
    val puzzle = room.puzzleById(puzzleId) ?: return ensureEscapeRoomStarted(room) to null
    val now = System.currentTimeMillis()
    var hintText: String? = null
    val updated =
      prefs.updateEscapeRoomProgress(room.id) { existing ->
        val current = existing ?: escapeRoomEngine.initialProgress(room, now)
        val (next, hint) = escapeRoomEngine.revealNextHint(room, current, puzzle)
        hintText = hint
        next
      }
    return updated to hintText
  }

  suspend fun submitEscapePuzzleAnswer(
    room: EscapeRoomDefinition,
    puzzleId: String,
    selectedOptionIds: Set<String> = emptySet(),
    numericInputText: String = "",
    selectedOrderedIds: List<String> = emptyList(),
    selectedBlankAnswers: Map<String, String> = emptyMap(),
  ): EscapePuzzleSubmissionOutcome? {
    val puzzle = room.puzzleById(puzzleId) ?: return null
    val now = System.currentTimeMillis()
    var outcome: EscapePuzzleSubmissionOutcome? = null
    prefs.updateEscapeRoomProgress(room.id) { existing ->
      val current = existing ?: escapeRoomEngine.initialProgress(room, now)
      val result =
        escapeRoomEngine.evaluatePuzzleSubmission(
          room = room,
          progress = current,
          puzzle = puzzle,
          selectedOptionIds = selectedOptionIds,
          numericInputText = numericInputText,
          selectedOrderedIds = selectedOrderedIds,
          selectedBlankAnswers = selectedBlankAnswers,
          nowMs = now,
        )
      outcome = result
      result.updatedProgress
    }
    return outcome
  }

  suspend fun addEscapeRoomElapsedTime(room: EscapeRoomDefinition, deltaMs: Long) {
    if (deltaMs <= 0L) return
    val now = System.currentTimeMillis()
    prefs.updateEscapeRoomProgress(room.id) { existing ->
      val current = existing ?: escapeRoomEngine.initialProgress(room, now)
      if (current.isCompleted) {
        current
      } else {
        val next = current.copy(elapsedTimeMs = current.elapsedTimeMs + deltaMs)
        val liveScore = escapeRoomEngine.computeLiveScore(room, next)
        next.copy(
          finalScore = liveScore,
          bestScore = maxOf(current.bestScore, liveScore),
        )
      }
    }
  }

  suspend fun resetEscapeRoom(room: EscapeRoomDefinition) {
    prefs.clearEscapeRoomProgress(room.id)
  }

  private fun defaultProfile(sessionKey: String = currentDayKey(System.currentTimeMillis())) =
    StudentProfile(
      displayName = "دانش‌آموز پایه نهم",
      gradeName = "ریاضی پایه نهم",
      totalXp = 0,
      level = 1,
      rankTitle = "کارآموز کارآگاه",
      solvedCrimeCasesCount = 0,
      convincedDetectiveCount = 0,
      currentSessionKey = sessionKey,
    )

  private fun currentDayKey(timeMs: Long): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(timeMs))
}
