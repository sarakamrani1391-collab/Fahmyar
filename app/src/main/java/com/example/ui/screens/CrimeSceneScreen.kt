package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.repository.CrimeSubmissionOutcome
import com.example.domain.model.ConfidenceLevel
import com.example.domain.model.CrimeSceneDifficulty
import com.example.domain.model.TeacherReviewStatus
import com.example.ui.components.ConfidenceOutcomeBanner
import com.example.ui.components.DetectivePromptCard
import com.example.ui.components.DifficultyTierBadge
import com.example.ui.theme.AppTheme
import com.example.ui.viewmodel.MainUiState
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CrimeSceneScreen(
  caseId: String,
  uiState: MainUiState,
  viewModel: MainViewModel,
  onBack: () -> Unit,
  onOpenChapter: (String) -> Unit,
) {
  val curriculum = uiState.curriculum
  val crimeCase = curriculum?.findCrimeCase(caseId)
  if (curriculum == null || crimeCase == null) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      Text("پرونده صحنه جرم پیدا نشد.")
    }
    return
  }

  val scope = rememberCoroutineScope()
  val startTimeMs = remember(caseId) { mutableLongStateOf(System.currentTimeMillis()) }
  var selectedLines by remember(caseId) { mutableStateOf(emptySet<Int>()) }
  var selectedMisconceptionId by remember(caseId) { mutableStateOf("") }
  var selectedWhyId by remember(caseId) { mutableStateOf("") }
  val selectedStepOptions = remember(caseId) { mutableStateMapOf<Int, String>() }
  var confidence by remember(caseId) { mutableStateOf<ConfidenceLevel?>(null) }
  var outcome by remember(caseId) { mutableStateOf<CrimeSubmissionOutcome?>(null) }

  LaunchedEffect(caseId) {
    viewModel.markLastActiveCase(caseId)
  }

  val misconceptionChoices =
    remember(crimeCase, curriculum.misconceptionCatalog) {
      val catalogMap = curriculum.misconceptionCatalog.associateBy { it.id }
      val ids =
        buildList {
          add(crimeCase.primaryMisconceptionId)
          crimeCase.secondaryMisconceptionId?.let { add(it) }
          addAll(crimeCase.distractorMisconceptionIds)
        }.distinct()
      ids.mapNotNull { catalogMap[it] }.sortedBy { it.id }
    }

  val allStepsAnswered =
    selectedLines.isNotEmpty() &&
      selectedMisconceptionId.isNotBlank() &&
      selectedWhyId.isNotBlank() &&
      selectedStepOptions.size >= crimeCase.solutionBuilderSteps.size &&
      confidence != null

  val prerequisiteNodes =
    remember(crimeCase.topicId, curriculum.prerequisiteGraph) {
      viewModel.findPrerequisiteChain(crimeCase.topicId)
    }

  Column(modifier = Modifier.fillMaxSize()) {
    TopAppBar(
      colors =
        TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.surface,
          titleContentColor = MaterialTheme.colorScheme.onSurface,
          navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
        ),
      title = {
        Text(
          text = crimeCase.title,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      },
      navigationIcon = {
        IconButton(onClick = onBack, modifier = Modifier.testTag("crime_back_button")) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت")
        }
      },
    )

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
      LazyColumn(
        modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // مشخصات صورت مسئله و سطح سختی
        item {
          Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                DifficultyTierBadge(crimeCase.difficultyTier)
                Text(
                  text = crimeCase.studentPersona,
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
              }
              Text(
                text = crimeCase.problemStatement,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }
          }
        }

        // گام ۱: انتخاب خط یا خطوط اشتباه
        item {
          StepSectionCard(
            stepNumber = 1,
            title = "کدام خط (یا خطوط) حل اشتباه است؟",
            subtitle =
              if (crimeCase.difficultyTier == CrimeSceneDifficulty.DOUBLE_ERROR)
                "توجه: این پرونده دو خطای هم‌زمان دارد؛ تمام خط‌های اشتباه را علامت بزن."
              else "روی خط مشکوک ضربه بزن.",
          ) {
            crimeCase.suspectLines.forEach { line ->
              val checked = line.lineNumber in selectedLines
              Surface(
                onClick = {
                  if (outcome == null) {
                    selectedLines =
                      if (checked) selectedLines - line.lineNumber
                      else selectedLines + line.lineNumber
                  }
                },
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("crime_line_${line.lineNumber}"),
                shape = RoundedCornerShape(12.dp),
                color =
                  if (checked) MaterialTheme.colorScheme.secondaryContainer
                  else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border =
                  if (checked) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Checkbox(
                    checked = checked,
                    onCheckedChange = null,
                  )
                  Text(
                    text = "خط ${line.lineNumber}:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                  )
                  Text(
                    text = line.expression,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                  )
                }
              }
              Spacer(Modifier.height(6.dp))
            }
          }
        }

        // گام ۲: انتخاب نوع اشتباه از کاتالوگ سوءبرداشت‌ها
        item {
          StepSectionCard(
            stepNumber = 2,
            title = "نوع اشتباه در کاتالوگ سوءبرداشت‌ها چیست؟",
            subtitle = "الگوی خطای ذهنی پشت این اشتباه را انتخاب کن.",
          ) {
            misconceptionChoices.forEach { misc ->
              val selected = selectedMisconceptionId == misc.id
              val isApproved =
                misc.reviewStatus == TeacherReviewStatus.TEACHER_APPROVED ||
                  misc.id in uiState.approvedMisconceptionOverrides
              Surface(
                onClick = {
                  if (outcome == null) selectedMisconceptionId = misc.id
                },
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("crime_misc_${misc.id}"),
                shape = RoundedCornerShape(12.dp),
                color =
                  if (selected) MaterialTheme.colorScheme.secondaryContainer
                  else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border =
                  if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  RadioButton(selected = selected, onClick = null)
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = misc.title,
                      style = MaterialTheme.typography.bodyMedium,
                      fontWeight = FontWeight.SemiBold,
                    )
                    if (!isApproved) {
                      Text(
                        text = "پیش‌نویس در حال بررسی معلم",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                }
              }
              Spacer(Modifier.height(6.dp))
            }
          }
        }

        // گام ۳: توضیح علمی علت غلط بودن
        item {
          StepSectionCard(
            stepNumber = 3,
            title = "چرا این مرحله نادرست است؟",
            subtitle = "دقیق‌ترین استدلال ریاضی را انتخاب کن.",
          ) {
            crimeCase.whyWrongOptions.forEach { why ->
              val selected = selectedWhyId == why.id
              Surface(
                onClick = {
                  if (outcome == null) selectedWhyId = why.id
                },
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("crime_why_${why.id}"),
                shape = RoundedCornerShape(12.dp),
                color =
                  if (selected) MaterialTheme.colorScheme.secondaryContainer
                  else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border =
                  if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  RadioButton(selected = selected, onClick = null)
                  Text(
                    text = why.text,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                  )
                }
              }
              Spacer(Modifier.height(6.dp))
            }
          }
        }

        // گام ۴: ساخت حل درست مرحله‌به‌مرحله
        item {
          StepSectionCard(
            stepNumber = 4,
            title = "حل درست را مرحله‌به‌مرحله بساز",
            subtitle = "برای هر گام، عبارت صحیح را انتخاب کن.",
          ) {
            crimeCase.solutionBuilderSteps.forEachIndexed { stepIdx, step ->
              Text(
                text = step.slotPrompt,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp, bottom = 6.dp),
              )
              step.options.forEach { opt ->
                val selected = selectedStepOptions[stepIdx] == opt.id
                Surface(
                  onClick = {
                    if (outcome == null) selectedStepOptions[stepIdx] = opt.id
                  },
                  modifier =
                    Modifier
                      .fillMaxWidth()
                      .heightIn(min = 48.dp)
                      .testTag("crime_step_${stepIdx}_${opt.id}"),
                  shape = RoundedCornerShape(12.dp),
                  color =
                    if (selected) MaterialTheme.colorScheme.secondaryContainer
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                  border =
                    if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    RadioButton(selected = selected, onClick = null)
                    Text(
                      text = opt.text,
                      style = MaterialTheme.typography.bodyMedium,
                      modifier = Modifier.weight(1f),
                    )
                  }
                }
                Spacer(Modifier.height(6.dp))
              }
            }
          }
        }

        // انتخاب سطح اطمینان پیش از ثبت نتیجه (ماتریس ۳×۲)
        item {
          Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(
                text = "قبل از دیدن نتیجه: چقدر از تحلیلت مطمئنی؟",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
              )
              FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                ConfidenceLevel.entries.forEach { level ->
                  FilterChip(
                    selected = confidence == level,
                    onClick = { if (outcome == null) confidence = level },
                    label = { Text(level.labelFa) },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("confidence_${level.name}"),
                  )
                }
              }

              if (outcome == null) {
                Button(
                  onClick = {
                    val chosenConf = confidence ?: return@Button
                    val elapsed = System.currentTimeMillis() - startTimeMs.longValue
                    scope.launch {
                      outcome =
                        viewModel.submitCrimeSceneAttempt(
                          crimeCase = crimeCase,
                          selectedLines = selectedLines,
                          selectedMisconceptionId = selectedMisconceptionId,
                          selectedWhyOptionId = selectedWhyId,
                          selectedSolutionSteps = selectedStepOptions.toMap(),
                          confidence = chosenConf,
                          timeSpentMs = elapsed,
                        )
                    }
                  },
                  enabled = allStepsAnswered,
                  modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("crime_submit_button"),
                ) {
                  Text("ثبت گزارش کارآگاهی و بررسی پاسخ")
                }
              }
            }
          }
        }

        // نمایش نتیجه بررسی و ماتریس اطمینان ۳×۲
        outcome?.let { res ->
          val eval = res.evaluation
          item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
              DetectivePromptCard(
                mood = eval.mood,
                title = if (eval.isOverallCorrect) "پرونده با موفقیت کشف شد" else "نیاز به بازنگری سرنخ‌ها",
                message = eval.probabilisticNotice,
                modifier = Modifier.testTag("crime_result_card"),
              )

              ConfidenceOutcomeBanner(eval.outcomeCell)

              Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
              ) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(14.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Text(
                    text = "ارزیابی ۴ گام شکار خطا",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                  )
                  CheckResultRow("گام ۱ — یافتن خط اشتباه", eval.isLineCorrect)
                  CheckResultRow("گام ۲ — تشخیص نوع سوءبرداشت", eval.isMisconceptionCorrect)
                  CheckResultRow("گام ۳ — استدلال علت خطا", eval.isWhyCorrect)
                  CheckResultRow("گام ۴ — ساخت حل صحیح", eval.isSolutionBuildCorrect)

                  if (!eval.isLineCorrect) {
                    crimeCase.suspectLines
                      .filter { it.isErrorLine && it.hintIfMissed.isNotBlank() }
                      .forEach { missed ->
                        Text(
                          text = "سرنخ خط ${missed.lineNumber}: ${missed.hintIfMissed}",
                          style = MaterialTheme.typography.bodySmall,
                          color = MaterialTheme.colorScheme.primary,
                        )
                      }
                  }

                  Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth().padding(10.dp),
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                      Text(
                        text = crimeCase.detectiveClosingNote,
                        style = MaterialTheme.typography.bodySmall,
                      )
                    }
                  }

                  if (res.earnedXp > 0) {
                    Text(
                      text = "+${res.earnedXp} امتیاز تجربه ثبت شد.",
                      style = MaterialTheme.typography.labelLarge,
                      fontWeight = FontWeight.Bold,
                      color = AppTheme.semanticColors.success,
                    )
                  }
                  if (res.nextSm2ReviewAt != null) {
                    Text(
                      text = "مرور فاصله‌دار SM-2 برای این پرونده زمان‌بندی شد.",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }

              if (!eval.isOverallCorrect && prerequisiteNodes.isNotEmpty()) {
                Card(
                  shape = RoundedCornerShape(16.dp),
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                ) {
                  Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Text(
                      text = "پیش‌نیاز پیشنهادی برای مرور سریع",
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                    )
                    prerequisiteNodes.take(2).forEach { node ->
                      Text(
                        text = "• ${node.title} (پایه ${node.grade}): ${node.shortReminderText}",
                        style = MaterialTheme.typography.bodySmall,
                      )
                    }
                  }
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                OutlinedButton(
                  onClick = {
                    outcome = null
                    selectedLines = emptySet()
                    selectedMisconceptionId = ""
                    selectedWhyId = ""
                    selectedStepOptions.clear()
                    confidence = null
                    startTimeMs.longValue = System.currentTimeMillis()
                  },
                  modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("crime_retry_button"),
                ) {
                  Text("تلاش دوباره")
                }
                Button(
                  onClick = { onOpenChapter(crimeCase.chapterId) },
                  modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("crime_next_button"),
                ) {
                  Text("فهرست فصل")
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun StepSectionCard(
  stepNumber: Int,
  title: String,
  subtitle: String,
  content: @Composable () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = MaterialTheme.colorScheme.primary,
        ) {
          Text(
            text = "گام $stepNumber",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
        )
      }
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(Modifier.height(4.dp))
      content()
    }
  }
}

@Composable
private fun CheckResultRow(label: String, ok: Boolean) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Icon(
      imageVector = if (ok) Icons.Rounded.CheckCircle else Icons.Rounded.Close,
      contentDescription = null,
      tint = if (ok) AppTheme.semanticColors.success else MaterialTheme.colorScheme.error,
    )
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      fontWeight = FontWeight.Medium,
    )
  }
}
