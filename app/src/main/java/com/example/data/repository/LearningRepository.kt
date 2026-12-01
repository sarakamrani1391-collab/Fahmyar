package com.example.data.repository

import android.content.Context
import com.example.data.content.ContentPackLoader
import com.example.data.content.ContentUpdateRepository
import com.example.data.content.LoadedCurriculum
import com.example.data.content.UpdateCheckResult
import com.example.data.local.datastore.UserPreferencesDataStore
import com.example.data.local.db.AchievementEntity
import com.example.data.local.db.AppDatabase
import com.example.data.local.db.AttemptEntity
import com.example.data.local.db.CaseFileEntity
import com.example.data.local.db.ContentVersionEntity
import com.example.data.local.db.MasteryEntity
import com.example.data.local.db.UserProfileEntity
import com.example.data.sync.ContentUpdateWorker
import com.example.domain.engine.AdaptiveLearningEngine
import com.example.domain.engine.CaseFileManager
import com.example.domain.engine.GamificationEngine
import com.example.domain.engine.MisconceptionDetector
import com.example.domain.model.Achievement
import com.example.domain.model.Attempt
import com.example.domain.model.CaseFile
import com.example.domain.model.CaseStatus
import com.example.domain.model.ContentVersion
import com.example.domain.model.DailyMission
import com.example.domain.model.ErrorAnalysisResult
import com.example.domain.model.LearningMastery
import com.example.domain.model.PracticeMode
import com.example.domain.model.Question
import com.example.domain.model.Subject
import com.example.domain.model.ThemePreference
import com.example.domain.model.Topic
import com.example.domain.model.UserProfile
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

data class SubmissionOutcome(
  val attempt: Attempt,
  val analysis: ErrorAnalysisResult,
  val updatedCase: CaseFile?,
  val earnedXp: Int,
  val newlyUnlockedBadges: List<Achievement>,
  val caseJustSolved: Boolean,
)

class LearningRepository(context: Context) {

  private val appContext = context.applicationContext
  private val db = AppDatabase.getInstance(appContext)
  private val dao = db.learningDao()
  private val prefs = UserPreferencesDataStore(appContext)
  private val loader = ContentPackLoader(appContext)
  private val updater = ContentUpdateRepository(appContext, loader, dao)

  val misconceptionDetector = MisconceptionDetector()
  val adaptiveEngine = AdaptiveLearningEngine()
  val caseFileManager = CaseFileManager()
  val gamificationEngine = GamificationEngine()

  private val _curriculum = MutableStateFlow<LoadedCurriculum?>(null)
  val curriculum: StateFlow<LoadedCurriculum?> = _curriculum.asStateFlow()

  val attempts: Flow<List<Attempt>> =
    dao.observeAllAttempts().map { list -> list.map { it.toDomain() } }

  val masteries: Flow<List<LearningMastery>> =
    dao.observeAllMastery().map { list -> list.map { it.toDomain() } }

  val caseFiles: Flow<List<CaseFile>> =
    dao.observeAllCaseFiles().map { list -> list.map { it.toDomain() } }

  val userProfile: Flow<UserProfile> =
    dao.observeUserProfile().map { entity ->
      entity?.toDomain() ?: defaultProfile()
    }

  val contentVersion: Flow<ContentVersion?> =
    dao.observeContentVersion().map { it?.toDomain() }

  val themePreference: Flow<ThemePreference> = prefs.themePreference
  val showStepHints: Flow<Boolean> = prefs.showStepHints
  val autoWifiUpdate: Flow<Boolean> = prefs.autoWifiUpdate
  val contentUpdateUrl: Flow<String> = prefs.contentUpdateUrl

  val achievements: Flow<List<Achievement>> =
    combine(
      attempts,
      caseFiles,
      masteries,
      userProfile,
      dao.observeUnlockedAchievements(),
    ) { att, cases, mast, profile, unlocked ->
      val unlockedMap = unlocked.associate { it.id to it.unlockedAt }
      gamificationEngine.evaluateAchievements(
        attempts = att,
        cases = cases,
        masteries = mast,
        streakDays = profile.streakDays,
        existingUnlockedTimes = unlockedMap,
      )
    }

  val dailyMissions: Flow<List<DailyMission>> =
    combine(attempts, caseFiles) { att, cases ->
      val todayStart = startOfTodayMillis()
      val todayAtt = att.filter { it.timestamp >= todayStart }
      gamificationEngine.buildDailyMissions(todayAtt, cases)
    }

  suspend fun initialize() {
    val loaded = loader.loadCurriculum()
    _curriculum.value = loaded

    if (dao.getUserProfileOnce() == null) {
      dao.upsertUserProfile(UserProfileEntity.fromDomain(defaultProfile()))
    }
    val existingVer = dao.getContentVersionOnce()
    if (existingVer == null || existingVer.versionCode < loaded.version.versionCode) {
      dao.upsertContentVersion(
        ContentVersionEntity(
          id = 1,
          versionCode = loaded.version.versionCode,
          versionName = loaded.version.versionName,
          updatedAt = loaded.version.updatedAt,
          sourceUrl = loaded.version.sourceUrl,
          checksumSha256 = loaded.version.checksumSha256,
          statusMessage = loaded.version.statusMessage,
          isBundled = loaded.version.isBundled,
        )
      )
    }
  }

  suspend fun submitAnswer(
    subject: Subject,
    topic: Topic,
    question: Question,
    selectedOptionId: String,
    mode: PracticeMode,
    timeSpentMs: Long,
  ): SubmissionOutcome {
    val now = System.currentTimeMillis()
    val topicHistory = dao.getAttemptsForTopic(topic.id).map { it.toDomain() }

    val analysis =
      misconceptionDetector.analyzeResponse(
        question = question,
        selectedOptionId = selectedOptionId,
        topic = topic,
        historyInTopic = topicHistory,
        timeSpentMs = timeSpentMs,
      )

    val selectedOpt = question.options.firstOrNull { it.id == selectedOptionId }
    val attempt =
      Attempt(
        questionId = question.id,
        topicId = topic.id,
        subjectId = subject.id,
        selectedOptionId = selectedOptionId,
        isCorrect = analysis.isCorrect,
        mode = mode,
        detectedMisconceptionType = if (analysis.isCorrect) null else analysis.detectedType,
        misconceptionTag =
          if (analysis.isCorrect) null
          else question.misconceptionTags.firstOrNull() ?: selectedOpt?.misconceptionTypeIfSelected?.name,
        timeSpentMs = timeSpentMs,
        timestamp = now,
      )

    dao.insertAttempt(AttemptEntity.fromDomain(attempt))

    val updatedHistory = topicHistory + attempt
    val newMastery =
      adaptiveEngine.evaluateMastery(
        topicId = topic.id,
        subjectId = subject.id,
        attemptsInTopic = updatedHistory,
        nowMs = now,
      )
    dao.upsertMastery(MasteryEntity.fromDomain(newMastery))

    // مدیریت پرونده‌های کارآگاه
    val existingCase = dao.getCaseFileByTopic(topic.id)?.toDomain()
    var updatedCase: CaseFile? = existingCase
    var caseJustSolved = false

    if (!analysis.isCorrect) {
      updatedCase =
        caseFileManager.openOrUpdateCaseFromError(
          existingCase = existingCase,
          subject = subject,
          topic = topic,
          question = question,
          analysis = analysis,
          nowMs = now,
        )
      dao.upsertCaseFile(CaseFileEntity.fromDomain(updatedCase))
    } else if (existingCase != null && existingCase.status != CaseStatus.SOLVED) {
      val advanced =
        caseFileManager.advanceCaseOnPracticeSuccess(
          existingCase = existingCase,
          mode = mode,
          nowMs = now,
        )
      caseJustSolved = advanced.status == CaseStatus.SOLVED && existingCase.status != CaseStatus.SOLVED
      updatedCase = advanced
      dao.upsertCaseFile(CaseFileEntity.fromDomain(advanced))
    }

    // به‌روزرسانی پروفایل، استمرار روزانه، امتیاز واقعی و نشان‌ها
    val currentProfile = dao.getUserProfileOnce()?.toDomain() ?: defaultProfile()
    val wasPreviouslyWrong = topicHistory.any { !it.isCorrect }
    val earnedXp =
      gamificationEngine.computeXpForAttempt(
        isCorrect = analysis.isCorrect,
        difficulty = question.difficulty,
        mode = mode,
        wasPreviouslyWrongOnTopic = wasPreviouslyWrong,
      ) + if (caseJustSolved) 50 else 0

    val allAttempts = dao.observeAllAttempts().first().map { it.toDomain() }
    val allCases = dao.observeAllCaseFiles().first().map { it.toDomain() }
    val allMasteries = dao.observeAllMastery().first().map { it.toDomain() }
    val existingUnlocked = dao.observeUnlockedAchievements().first().associate { it.id to it.unlockedAt }

    val todayKey = currentDayKey(now)
    val nextStreak =
      when {
        currentProfile.lastStudyDayKey == todayKey -> currentProfile.streakDays.coerceAtLeast(1)
        currentProfile.lastStudyDayKey == previousDayKey(now) -> currentProfile.streakDays + 1
        else -> 1
      }

    val evaluatedBadges =
      gamificationEngine.evaluateAchievements(
        attempts = allAttempts,
        cases = allCases,
        masteries = allMasteries,
        streakDays = nextStreak,
        existingUnlockedTimes = existingUnlocked,
        nowMs = now,
      )
    val newlyUnlocked =
      evaluatedBadges.filter { it.isUnlocked && it.id !in existingUnlocked.keys }

    if (newlyUnlocked.isNotEmpty()) {
      dao.insertUnlockedAchievements(
        newlyUnlocked.map { AchievementEntity(id = it.id, unlockedAt = now) }
      )
    }

    val badgeXp = newlyUnlocked.sumOf { it.xpReward }
    val totalXp = currentProfile.totalXp + earnedXp + badgeXp
    val (level, rankTitle) = gamificationEngine.computeLevelAndTitle(totalXp)

    val updatedProfile =
      currentProfile.copy(
        totalXp = totalXp,
        detectiveLevel = level,
        detectiveRankTitle = rankTitle,
        streakDays = nextStreak,
        lastStudyDayKey = todayKey,
        solvedCasesCount = allCases.count { it.status == CaseStatus.SOLVED },
      )
    dao.upsertUserProfile(UserProfileEntity.fromDomain(updatedProfile))

    return SubmissionOutcome(
      attempt = attempt,
      analysis = analysis,
      updatedCase = updatedCase,
      earnedXp = earnedXp + badgeXp,
      newlyUnlockedBadges = newlyUnlocked,
      caseJustSolved = caseJustSolved,
    )
  }

  suspend fun updateDisplayName(name: String) {
    val clean = name.trim().take(30)
    if (clean.isEmpty()) return
    val current = dao.getUserProfileOnce()?.toDomain() ?: defaultProfile()
    dao.upsertUserProfile(UserProfileEntity.fromDomain(current.copy(displayName = clean)))
  }

  suspend fun setThemePreference(pref: ThemePreference) = prefs.setThemePreference(pref)

  suspend fun setShowStepHints(enabled: Boolean) = prefs.setShowStepHints(enabled)

  suspend fun setAutoWifiUpdate(enabled: Boolean) {
    prefs.setAutoWifiUpdate(enabled)
    ContentUpdateWorker.schedulePeriodic(appContext, enabled)
  }

  suspend fun setContentUpdateUrl(url: String) = prefs.setContentUpdateUrl(url)

  suspend fun triggerContentUpdate(): UpdateCheckResult {
    val url = prefs.contentUpdateUrl.first()
    val currentCode = dao.getContentVersionOnce()?.versionCode ?: 1
    val result = updater.checkAndApplyUpdate(url, currentCode)
    if (result is UpdateCheckResult.Updated) {
      _curriculum.value = loader.loadCurriculum()
    }
    return result
  }

  private fun defaultProfile(): UserProfile {
    val now = System.currentTimeMillis()
    return UserProfile(
      displayName = "دانش‌آموز پایه نهم",
      gradeName = "پایه نهم متوسطه اول",
      startedAt = now,
      totalXp = 0,
      detectiveLevel = 1,
      detectiveRankTitle = "کارآگاه تازه‌کار",
      streakDays = 0,
      lastStudyDayKey = "",
      solvedCasesCount = 0,
    )
  }

  private fun currentDayKey(timeMs: Long): String {
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(timeMs))
  }

  private fun previousDayKey(timeMs: Long): String {
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(timeMs - 86_400_000L))
  }

  private fun startOfTodayMillis(): Long {
    val cal = java.util.Calendar.getInstance()
    cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
    cal.set(java.util.Calendar.MINUTE, 0)
    cal.set(java.util.Calendar.SECOND, 0)
    cal.set(java.util.Calendar.MILLISECOND, 0)
    return cal.timeInMillis
  }
}
