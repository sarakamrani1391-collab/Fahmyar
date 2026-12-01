package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.DetectiveMood
import com.example.domain.model.MasteryStatus
import com.example.domain.model.PracticeMode
import com.example.ui.components.CaseStatusChip
import com.example.ui.components.DetectiveDialogCard
import com.example.ui.components.MasteryStatusChip
import com.example.ui.components.TopicContentStatusBadge
import com.example.ui.theme.ClueGoldContainer
import com.example.ui.theme.ClueGoldTertiary
import com.example.ui.theme.OliveDeep
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.viewmodel.MainUiState
import com.example.ui.viewmodel.MainViewModel
import kotlin.math.roundToInt

private val topicTabs =
  listOf(
    "اهداف یادگیری",
    "درسنامه کامل",
    "نکات کلیدی",
    "مثال‌های حل‌شده",
    "تمرین هدایت‌شده",
    "آزمون مستقل",
    "تحلیل عملکرد",
    "تمرین اختصاصی",
    "ارزیابی مجدد",
  )

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopicLearningScreen(
  subjectId: String,
  topicId: String,
  initialTabIndex: Int,
  initialMode: PracticeMode?,
  uiState: MainUiState,
  viewModel: MainViewModel,
  onBack: () -> Unit,
  onOpenTopic: (String, String, Int) -> Unit,
  onOpenProfileUpdates: () -> Unit,
  onOpenCaseDetail: (String) -> Unit,
) {
  val subject = uiState.curriculum?.findSubject(subjectId)
  val topic = uiState.curriculum?.findTopic(topicId)

  val defaultTab =
    when (initialMode) {
      PracticeMode.GUIDED -> 4
      PracticeMode.INDEPENDENT -> 5
      PracticeMode.TARGETED_PRACTICE -> 7
      PracticeMode.RE_EVALUATION -> 8
      else -> initialTabIndex.coerceIn(0, topicTabs.lastIndex)
    }
  var selectedTab by rememberSaveable(topicId) { mutableIntStateOf(defaultTab) }
  var quizRefreshSeed by remember { mutableIntStateOf(0) }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text(topic?.title ?: "مبحث درسی", maxLines = 1) },
        navigationIcon = {
          IconButton(
            onClick = onBack,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("topic_back_button"),
          ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت")
          }
        },
      )
    }
  ) { innerPadding ->
    if (subject == null || topic == null) {
      Box(
        modifier = Modifier.fillMaxSize().padding(innerPadding),
        contentAlignment = Alignment.Center,
      ) {
        Text("مبحث درسی یافت نشد.")
      }
      return@Scaffold
    }

    val lesson = topic.lesson
    if (lesson == null) {
      // نمایش شفاف و صادقانه برای سرفصل‌هایی که هنوز بسته محتوایی ندارند
      Box(
        modifier = Modifier.fillMaxSize().padding(innerPadding).padding(16.dp),
        contentAlignment = Alignment.TopCenter,
      ) {
        Column(
          modifier = Modifier.widthIn(max = 640.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          TopicContentStatusBadge(topic)
          DetectiveDialogCard(
            mood = DetectiveMood.EXPLAINING,
            title = "سرفصل رسمی ثبت‌شده (در انتظار بسته محتوا)",
            message =
              "مبحث «${topic.title}» بر اساس فهرست رسمی کتاب ${subject.title} در برنامه ثبت شده است، اما درسنامه و بانک سؤال آن در بسته آفلاین فعلی گنجانده نشده و هرگز با محتوای ساختگی پر نمی‌شود.",
            actionLabel = "بررسی به‌روزرسانی بسته محتوا",
            onAction = onOpenProfileUpdates,
          )
          Text(
            text = "خلاصه رسمی مبحث: ${topic.summary}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          OutlinedButton(onClick = onBack, modifier = Modifier.testTag("syllabus_only_back")) {
            Text("بازگشت به فهرست فصل‌ها")
          }
        }
      }
      return@Scaffold
    }

    val mastery = uiState.masteryByTopicId[topic.id]
    val topicAttempts = uiState.attempts.filter { it.topicId == topic.id }
    val topicCase = uiState.caseFiles.firstOrNull { it.topicId == topic.id }

    Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      ScrollableTabRow(
        selectedTabIndex = selectedTab,
        edgePadding = 12.dp,
        containerColor = MaterialTheme.colorScheme.surface,
      ) {
        topicTabs.forEachIndexed { idx, label ->
          Tab(
            selected = selectedTab == idx,
            onClick = { selectedTab = idx },
            text = { Text(label, maxLines = 1) },
            modifier = Modifier.testTag("topic_tab_$idx"),
          )
        }
      }

      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
          modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          item {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              TopicContentStatusBadge(topic)
              MasteryStatusChip(mastery?.status ?: MasteryStatus.NOT_STARTED)
            }
          }

          when (selectedTab) {
            // ۰. اهداف یادگیری
            0 -> {
              item {
                DetectiveDialogCard(
                  mood = DetectiveMood.EXPLAINING,
                  title = "نقشه مأموریت این مبحث",
                  message = "بعد از مطالعه درسنامه و مثال‌ها، با ۴ پاسخ مستقل و دقت کافی به تسلط کامل می‌رسی.",
                )
              }
              lesson.objectives.forEachIndexed { idx, obj ->
                item(key = "obj_$idx") {
                  Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth().padding(14.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                      Icon(Icons.Rounded.CheckCircleOutline, contentDescription = null, tint = StatusSuccess)
                      Text(text = obj, style = MaterialTheme.typography.bodyMedium)
                    }
                  }
                }
              }
              item {
                Button(
                  onClick = { selectedTab = 1 },
                  modifier = Modifier.fillMaxWidth().testTag("go_to_lesson_button"),
                ) {
                  Text("شروع مطالعه درسنامه کامل")
                }
              }
            }

            // ۱. درسنامه کامل
            1 -> {
              lesson.sections.forEachIndexed { idx, sec ->
                item(key = "sec_$idx") {
                  Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                  ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                      Text(
                        text = sec.heading,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                      )
                      Text(text = sec.body, style = MaterialTheme.typography.bodyMedium)
                      if (!sec.formulaOrRule.isNullOrBlank()) {
                        Surface(
                          shape = RoundedCornerShape(12.dp),
                          color = ClueGoldContainer,
                        ) {
                          Text(
                            text = sec.formulaOrRule,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = OliveDeep,
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                          )
                        }
                      }
                    }
                  }
                }
              }
              item {
                Button(
                  onClick = { selectedTab = 3 },
                  modifier = Modifier.fillMaxWidth().testTag("go_to_examples_button"),
                ) {
                  Text("مشاهده مثال‌های حل‌شده")
                }
              }
            }

            // ۲. نکات کلیدی
            2 -> {
              lesson.keyPoints.forEachIndexed { idx, point ->
                item(key = "kp_$idx") {
                  Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth().padding(14.dp),
                      horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                      Icon(Icons.Rounded.Star, contentDescription = null, tint = ClueGoldTertiary)
                      Text(text = point, style = MaterialTheme.typography.bodyMedium)
                    }
                  }
                }
              }
            }

            // ۳. مثال‌های حل‌شده
            3 -> {
              lesson.workedExamples.forEach { ex ->
                item(key = ex.id) {
                  Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                  ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                      Text(text = ex.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                      Text(text = ex.problem, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                      ex.steps.forEachIndexed { i, step ->
                        Text(text = "${i + 1}. $step", style = MaterialTheme.typography.bodySmall)
                      }
                      Text(
                        text = "پاسخ نهایی: ${ex.finalAnswer}",
                        style = MaterialTheme.typography.labelLarge,
                        color = StatusSuccess,
                        fontWeight = FontWeight.Bold,
                      )
                      Surface(shape = RoundedCornerShape(10.dp), color = StatusError.copy(alpha = 0.08f)) {
                        Text(
                          text = "دام رایج: ${ex.commonTrap}",
                          style = MaterialTheme.typography.labelSmall,
                          color = StatusError,
                          modifier = Modifier.fillMaxWidth().padding(10.dp),
                        )
                      }
                    }
                  }
                }
              }
            }

            // ۴. تمرین هدایت‌شده
            4 -> {
              item(key = "guided_$quizRefreshSeed") {
                TopicQuestionRunner(
                  subject = subject,
                  topic = topic,
                  questions = lesson.guidedQuestions,
                  mode = PracticeMode.GUIDED,
                  showStepHints = uiState.showStepHints,
                  onSubmitAnswer = { q, optId, mode, elapsed ->
                    viewModel.submitAnswer(subject, topic, q, optId, mode, elapsed)
                  },
                  onOpenPrerequisite = { sId, tId -> onOpenTopic(sId, tId, 1) },
                  onReloadQuestions = { quizRefreshSeed++ },
                )
              }
            }

            // ۵. آزمون مستقل
            5 -> {
              item(key = "independent_$quizRefreshSeed") {
                val adaptiveSet =
                  remember(topic.id, quizRefreshSeed) {
                    viewModel.selectAdaptiveQuizQuestions(topic, count = 5)
                  }
                TopicQuestionRunner(
                  subject = subject,
                  topic = topic,
                  questions = adaptiveSet,
                  mode = PracticeMode.INDEPENDENT,
                  showStepHints = false,
                  onSubmitAnswer = { q, optId, mode, elapsed ->
                    viewModel.submitAnswer(subject, topic, q, optId, mode, elapsed)
                  },
                  onOpenPrerequisite = { sId, tId -> onOpenTopic(sId, tId, 1) },
                  onReloadQuestions = { quizRefreshSeed++ },
                )
              }
            }

            // ۶. تحلیل عملکرد
            6 -> {
              item {
                val indTotal = mastery?.independentAttemptCount ?: 0
                val indCorrect = mastery?.independentCorrectCount ?: 0
                val scorePct = ((mastery?.masteryScore ?: 0f) * 100).roundToInt()

                Card(
                  shape = RoundedCornerShape(18.dp),
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                ) {
                  Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("خلاصه وضعیت تسلط", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("امتیاز تسلط: $scorePct٪", style = MaterialTheme.typography.bodyMedium)
                    Text(
                      "پاسخ مستقل صحیح: $indCorrect از $indTotal (برای تسلط کامل حداقل ۴ آزمون مستقل و دقت ≥ ۷۸٪ لازم است)",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                      "سطح دشواری فعلی: ${mastery?.currentDifficulty?.labelFa ?: "آسان"}",
                      style = MaterialTheme.typography.labelMedium,
                    )
                  }
                }
              }

              if (topicCase != null) {
                item {
                  Card(
                    onClick = { onOpenCaseDetail(topicCase.id) },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                  ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                      CaseStatusChip(topicCase.status)
                      Text(topicCase.identifiedProblem, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                      Text(topicCase.detectiveAnalysis, style = MaterialTheme.typography.bodySmall)
                      Text("برای مشاهده جزئیات کامل پرونده ضربه بزنید.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                  }
                }
              }

              val errorGroups =
                topicAttempts
                  .filter { !it.isCorrect && it.detectedMisconceptionType != null }
                  .groupingBy { it.detectedMisconceptionType!! }
                  .eachCount()

              if (errorGroups.isEmpty()) {
                item {
                  DetectiveDialogCard(
                    mood = DetectiveMood.EXPLAINING,
                    title = "تحلیل خطاهای مبحث",
                    message = "هنوز الگوی خطایی در این مبحث ثبت نشده است. با انجام آزمون مستقل، تحلیل دقیق ساخته می‌شود.",
                  )
                }
              } else {
                errorGroups.forEach { (type, count) ->
                  item(key = type.name) {
                    Surface(
                      shape = RoundedCornerShape(14.dp),
                      color = StatusError.copy(alpha = 0.08f),
                    ) {
                      Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                        Text(
                          text = "${type.labelFa} ($count بار)",
                          style = MaterialTheme.typography.titleSmall,
                          fontWeight = FontWeight.Bold,
                          color = StatusError,
                        )
                        Text(text = type.shortTip, style = MaterialTheme.typography.bodySmall)
                      }
                    }
                  }
                }
              }
            }

            // ۷. تمرین اختصاصی
            7 -> {
              item(key = "targeted_$quizRefreshSeed") {
                val targetedSet =
                  remember(topic.id, topicCase?.id, quizRefreshSeed) {
                    viewModel.selectTargetedQuestions(topic, topicCase, limit = 5)
                  }
                TopicQuestionRunner(
                  subject = subject,
                  topic = topic,
                  questions = targetedSet,
                  mode = PracticeMode.TARGETED_PRACTICE,
                  showStepHints = uiState.showStepHints,
                  onSubmitAnswer = { q, optId, mode, elapsed ->
                    viewModel.submitAnswer(subject, topic, q, optId, mode, elapsed)
                  },
                  onOpenPrerequisite = { sId, tId -> onOpenTopic(sId, tId, 1) },
                  onReloadQuestions = { quizRefreshSeed++ },
                )
              }
            }

            // ۸. ارزیابی مجدد
            8 -> {
              item(key = "reeval_$quizRefreshSeed") {
                val reevalSet =
                  remember(topic.id, quizRefreshSeed) {
                    viewModel.selectAdaptiveQuizQuestions(topic, count = 4)
                  }
                TopicQuestionRunner(
                  subject = subject,
                  topic = topic,
                  questions = reevalSet,
                  mode = PracticeMode.RE_EVALUATION,
                  showStepHints = false,
                  onSubmitAnswer = { q, optId, mode, elapsed ->
                    viewModel.submitAnswer(subject, topic, q, optId, mode, elapsed)
                  },
                  onOpenPrerequisite = { sId, tId -> onOpenTopic(sId, tId, 1) },
                  onReloadQuestions = { quizRefreshSeed++ },
                )
              }
            }
          }

          item { Spacer(Modifier.height(16.dp)) }
        }
      }
    }
  }
}
