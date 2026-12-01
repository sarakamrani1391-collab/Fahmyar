package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.content.LoadedCurriculum
import com.example.data.content.UpdateCheckResult
import com.example.data.repository.LearningRepository
import com.example.data.repository.SubmissionOutcome
import com.example.domain.model.Achievement
import com.example.domain.model.Attempt
import com.example.domain.model.CaseFile
import com.example.domain.model.CaseStatus
import com.example.domain.model.ContentVersion
import com.example.domain.model.DailyMission
import com.example.domain.model.LearningMastery
import com.example.domain.model.MasteryStatus
import com.example.domain.model.MisconceptionType
import com.example.domain.model.PracticeMode
import com.example.domain.model.Question
import com.example.domain.model.Subject
import com.example.domain.model.ThemePreference
import com.example.domain.model.Topic
import com.example.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DetectiveRecommendation(
  val title: String,
  val subtitle: String,
  val subjectId: String,
  val topicId: String,
  val initialTabIndex: Int,
  val initialMode: PracticeMode?,
)

data class MainUiState(
  val isLoading: Boolean = true,
  val curriculum: LoadedCurriculum? = null,
  val attempts: List<Attempt> = emptyList(),
  val masteries: List<LearningMastery> = emptyList(),
  val masteryByTopicId: Map<String, LearningMastery> = emptyMap(),
  val caseFiles: List<CaseFile> = emptyList(),
  val userProfile: UserProfile? = null,
  val achievements: List<Achievement> = emptyList(),
  val dailyMissions: List<DailyMission> = emptyList(),
  val contentVersion: ContentVersion? = null,
  val themePreference: ThemePreference = ThemePreference.SYSTEM,
  val showStepHints: Boolean = true,
  val autoWifiUpdate: Boolean = false,
  val contentUpdateUrl: String = "",
  val isUpdatingContent: Boolean = false,
  val updateStatusMessage: String? = null,
) {
  val activeCases: List<CaseFile>
    get() = caseFiles.filter { it.status != CaseStatus.SOLVED }

  val solvedCases: List<CaseFile>
    get() = caseFiles.filter { it.status == CaseStatus.SOLVED }

  val overallProgressFraction: Float
    get() {
      val topicsWithContent =
        curriculum?.allTopics?.filter { it.lesson != null }.orEmpty()
      if (topicsWithContent.isEmpty()) return 0f
      val sum = topicsWithContent.sumOf { t ->
        (masteryByTopicId[t.id]?.masteryScore ?: 0f).toDouble()
      }
      return (sum / topicsWithContent.size).toFloat().coerceIn(0f, 1f)
    }

  val reviewDueTopics: List<Topic>
    get() {
      val all = curriculum?.allTopics.orEmpty()
      return all.filter { masteryByTopicId[it.id]?.status == MasteryStatus.NEEDS_REVIEW }
    }

  val topMisconceptions: List<Pair<MisconceptionType, Int>>
    get() =
      attempts
        .filter { !it.isCorrect && it.detectedMisconceptionType != null }
        .groupingBy { it.detectedMisconceptionType!! }
        .eachCount()
        .entries
        .sortedByDescending { it.value }
        .map { it.key to it.value }

  fun subjectProgress(subject: Subject): Float {
    val topics = subject.chapters.flatMap { it.topics }.filter { it.lesson != null }
    if (topics.isEmpty()) return 0f
    val total = topics.sumOf { (masteryByTopicId[it.id]?.masteryScore ?: 0f).toDouble() }
    return (total / topics.size).toFloat().coerceIn(0f, 1f)
  }
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

  private val repository = LearningRepository(application)

  private val isUpdatingContent = MutableStateFlow(false)
  private val updateStatusMessage = MutableStateFlow<String?>(null)

  private data class CoreBundle(
    val curriculum: LoadedCurriculum?,
    val attempts: List<Attempt>,
    val masteries: List<LearningMastery>,
    val caseFiles: List<CaseFile>,
    val profile: UserProfile,
  )

  private data class MetaBundle(
    val achievements: List<Achievement>,
    val missions: List<DailyMission>,
    val version: ContentVersion?,
    val theme: ThemePreference,
    val hints: Boolean,
  )

  private data class SyncBundle(
    val autoWifi: Boolean,
    val updateUrl: String,
    val isUpdating: Boolean,
    val updateMsg: String?,
  )

  private val coreFlow: Flow<CoreBundle> =
    combine(
      repository.curriculum,
      repository.attempts,
      repository.masteries,
      repository.caseFiles,
      repository.userProfile,
    ) { curr, att, mast, cases, prof ->
      CoreBundle(curr, att, mast, cases, prof)
    }

  private val metaFlow: Flow<MetaBundle> =
    combine(
      repository.achievements,
      repository.dailyMissions,
      repository.contentVersion,
      repository.themePreference,
      repository.showStepHints,
    ) { ach, miss, ver, theme, hints ->
      MetaBundle(ach, miss, ver, theme, hints)
    }

  private val syncFlow: Flow<SyncBundle> =
    combine(
      repository.autoWifiUpdate,
      repository.contentUpdateUrl,
      isUpdatingContent,
      updateStatusMessage,
    ) { wifi, url, updating, msg ->
      SyncBundle(wifi, url, updating, msg)
    }

  val uiState: StateFlow<MainUiState> =
    combine(coreFlow, metaFlow, syncFlow) { core, meta, sync ->
      MainUiState(
        isLoading = core.curriculum == null,
        curriculum = core.curriculum,
        attempts = core.attempts,
        masteries = core.masteries,
        masteryByTopicId = core.masteries.associateBy { it.topicId },
        caseFiles = core.caseFiles,
        userProfile = core.profile,
        achievements = meta.achievements,
        dailyMissions = meta.missions,
        contentVersion = meta.version,
        themePreference = meta.theme,
        showStepHints = meta.hints,
        autoWifiUpdate = sync.autoWifi,
        contentUpdateUrl = sync.updateUrl,
        isUpdatingContent = sync.isUpdating,
        updateStatusMessage = sync.updateMsg,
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

  suspend fun submitAnswer(
    subject: Subject,
    topic: Topic,
    question: Question,
    selectedOptionId: String,
    mode: PracticeMode,
    timeSpentMs: Long,
  ): SubmissionOutcome {
    return repository.submitAnswer(
      subject = subject,
      topic = topic,
      question = question,
      selectedOptionId = selectedOptionId,
      mode = mode,
      timeSpentMs = timeSpentMs,
    )
  }

  fun selectAdaptiveQuizQuestions(topic: Topic, count: Int = 5): List<Question> {
    val state = uiState.value
    val mastery = state.masteryByTopicId[topic.id]
    val history = state.attempts.filter { it.topicId == topic.id }
    return repository.adaptiveEngine.selectAdaptiveQuizQuestions(
      topic = topic,
      mastery = mastery,
      history = history,
      count = count,
    )
  }

  fun selectTargetedQuestions(topic: Topic, caseFile: CaseFile?, limit: Int = 5): List<Question> {
    val state = uiState.value
    val history = state.attempts.filter { it.topicId == topic.id }
    val weakTags =
      history.filter { !it.isCorrect }.mapNotNull { it.misconceptionTag }.toSet()
    val preferredTags =
      weakTags +
        caseFile?.recommendedQuestionIds.orEmpty().flatMap { qid ->
          topic.lesson?.allQuestions?.firstOrNull { it.id == qid }?.misconceptionTags.orEmpty()
        }
    return repository.adaptiveEngine.selectTargetedPracticeQuestions(
      topic = topic,
      targetMisconception = caseFile?.primaryMisconception,
      preferredTags = preferredTags,
      limit = limit,
    )
  }

  fun recommendNextAction(): DetectiveRecommendation? {
    val state = uiState.value
    val curriculum = state.curriculum ?: return null

    // ۱. اولویت با پرونده منتظر ارزیابی مجدد
    val awaitingReeval = state.activeCases.firstOrNull { it.status == CaseStatus.AWAITING_REEVALUATION }
    if (awaitingReeval != null) {
      val topic = curriculum.findTopic(awaitingReeval.topicId)
      if (topic?.lesson != null) {
        return DetectiveRecommendation(
          title = "ارزیابی مجدد پرونده «${topic.title}»",
          subtitle = "تمرین‌های اختصاصی این پرونده انجام شده‌اند؛ با پاسخ مستقل پرونده را ببند.",
          subjectId = topic.subjectId,
          topicId = topic.id,
          initialTabIndex = 8,
          initialMode = PracticeMode.RE_EVALUATION,
        )
      }
    }

    // ۲. پرونده فعال نیازمند تمرین اختصاصی
    val active = state.activeCases.firstOrNull()
    if (active != null) {
      val topic = curriculum.findTopic(active.topicId)
      if (topic?.lesson != null) {
        return DetectiveRecommendation(
          title = "رفع سرنخ در «${topic.title}»",
          subtitle = active.identifiedProblem,
          subjectId = topic.subjectId,
          topicId = topic.id,
          initialTabIndex = 7,
          initialMode = PracticeMode.TARGETED_PRACTICE,
        )
      }
    }

    // ۳. مبحث نیازمند مرور زمان‌بندی‌شده
    val reviewDue = state.reviewDueTopics.firstOrNull { it.lesson != null }
    if (reviewDue != null) {
      return DetectiveRecommendation(
        title = "مرور دوره‌ای «${reviewDue.title}»",
        subtitle = "زمان مرور فاصله‌دار برای تثبیت حافظه بلندمدت فرا رسیده است.",
        subjectId = reviewDue.subjectId,
        topicId = reviewDue.id,
        initialTabIndex = 5,
        initialMode = PracticeMode.INDEPENDENT,
      )
    }

    // ۴. اولین مبحث آماده مطالعه با بیشترین پوشش آموزشی
    val nextTopic =
      curriculum.allTopics.firstOrNull {
        it.lesson != null && state.masteryByTopicId[it.id]?.status != MasteryStatus.MASTERED
      } ?: curriculum.allTopics.firstOrNull { it.lesson != null }

    return nextTopic?.let { topic ->
      DetectiveRecommendation(
        title = "شروع یادگیری «${topic.title}»",
        subtitle = "درسنامه، نکات کلیدی و آزمون تطبیقی آماده بررسی کارآگاه است.",
        subjectId = topic.subjectId,
        topicId = topic.id,
        initialTabIndex = 1,
        initialMode = null,
      )
    }
  }

  fun updateDisplayName(name: String) {
    viewModelScope.launch { repository.updateDisplayName(name) }
  }

  fun setThemePreference(pref: ThemePreference) {
    viewModelScope.launch { repository.setThemePreference(pref) }
  }

  fun setShowStepHints(enabled: Boolean) {
    viewModelScope.launch { repository.setShowStepHints(enabled) }
  }

  fun setAutoWifiUpdate(enabled: Boolean) {
    viewModelScope.launch { repository.setAutoWifiUpdate(enabled) }
  }

  fun setContentUpdateUrl(url: String) {
    viewModelScope.launch { repository.setContentUpdateUrl(url) }
  }

  fun triggerContentUpdate() {
    if (isUpdatingContent.value) return
    viewModelScope.launch {
      isUpdatingContent.value = true
      updateStatusMessage.value = null
      val result = repository.triggerContentUpdate()
      updateStatusMessage.value =
        when (result) {
          is UpdateCheckResult.Updated ->
            "بسته آموزشی نسخه ${result.newVersion} با موفقیت دریافت و تأیید شد."
          is UpdateCheckResult.AlreadyUpToDate ->
            "محتوای آموزشی شما به‌روز است (نسخه ${result.currentVersion})."
          is UpdateCheckResult.Failed -> result.userMessage
        }
      isUpdatingContent.value = false
    }
  }

  fun clearUpdateStatus() {
    updateStatusMessage.value = null
  }
}
