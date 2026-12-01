package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.repository.SubmissionOutcome
import com.example.domain.model.DetectiveMood
import com.example.domain.model.PracticeMode
import com.example.domain.model.Question
import com.example.domain.model.Subject
import com.example.domain.model.Topic
import com.example.ui.components.DetectiveDialogCard
import com.example.ui.components.DetectiveMascot
import com.example.ui.theme.ClueGoldContainer
import com.example.ui.theme.ClueGoldTertiary
import com.example.ui.theme.OliveDeep
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusSuccess
import kotlinx.coroutines.launch

@Composable
fun TopicQuestionRunner(
  subject: Subject,
  topic: Topic,
  questions: List<Question>,
  mode: PracticeMode,
  showStepHints: Boolean,
  onSubmitAnswer: suspend (Question, String, PracticeMode, Long) -> SubmissionOutcome,
  onOpenPrerequisite: (String, String) -> Unit,
  onReloadQuestions: (() -> Unit)? = null,
) {
  if (questions.isEmpty()) {
    DetectiveDialogCard(
      mood = DetectiveMood.THINKING,
      title = "پرسشی در این بخش یافت نشد",
      message = "برای این مبحث هنوز پرسشی ثبت نشده یا بسته محتوایی در انتظار به‌روزرسانی است.",
    )
    return
  }

  val scope = rememberCoroutineScope()
  var currentIndex by remember(questions, mode) { mutableIntStateOf(0) }
  var selectedOptionId by remember(questions, mode, currentIndex) { mutableStateOf<String?>(null) }
  var outcome by remember(questions, mode, currentIndex) { mutableStateOf<SubmissionOutcome?>(null) }
  var revealedHintsCount by remember(questions, mode, currentIndex) { mutableIntStateOf(0) }
  var startedAtMs by remember(questions, mode, currentIndex) { mutableLongStateOf(System.currentTimeMillis()) }
  var isSubmitting by remember { mutableStateOf(false) }

  // وضعیت سؤال تشخیصی تکمیلی درون صفحه
  var diagnosticSelectedId by remember(questions, mode, currentIndex) { mutableStateOf<String?>(null) }
  var diagnosticOutcome by remember(questions, mode, currentIndex) { mutableStateOf<SubmissionOutcome?>(null) }

  val question = questions[currentIndex]
  val allowHints = mode == PracticeMode.GUIDED && showStepHints

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    // نوار وضعیت سؤال
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "${mode.labelFa} • پرسش ${currentIndex + 1} از ${questions.size}",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
      )
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
          Text(
            text = question.difficulty.labelFa,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
        Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
          Text(
            text = question.type.labelFa,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }
    }

    // کارت صورت سؤال و گزینه‌ها
    Card(
      shape = RoundedCornerShape(20.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = question.prompt,
          style = MaterialTheme.typography.bodyLarge,
          fontWeight = FontWeight.SemiBold,
        )

        if (allowHints && question.stepHints.isNotEmpty() && outcome == null) {
          if (revealedHintsCount > 0) {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = ClueGoldContainer.copy(alpha = 0.7f),
            ) {
              Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                question.stepHints.take(revealedHintsCount).forEachIndexed { idx, hint ->
                  Text(
                    text = "راهنمای گام ${idx + 1}: $hint",
                    style = MaterialTheme.typography.bodySmall,
                    color = OliveDeep,
                  )
                }
              }
            }
          }
          if (revealedHintsCount < question.stepHints.size) {
            TextButton(
              onClick = { revealedHintsCount++ },
              modifier = Modifier.testTag("reveal_hint_button"),
            ) {
              Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text("نمایش راهنمای مرحله‌ای (${revealedHintsCount + 1}/${question.stepHints.size})")
            }
          }
        }

        // گزینه‌ها (در آزمون مستقل پیش از ثبت هرگز پاسخ مشخص نمی‌شود)
        question.options.forEach { opt ->
          val isSelected = selectedOptionId == opt.id
          val isSubmitted = outcome != null
          val isCorrectOpt = opt.id == question.correctOptionId

          val borderColor =
            when {
              isSubmitted && isCorrectOpt -> StatusSuccess
              isSubmitted && isSelected && !isCorrectOpt -> StatusError
              isSelected -> MaterialTheme.colorScheme.primary
              else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
            }
          val bgColor =
            when {
              isSubmitted && isCorrectOpt -> StatusSuccess.copy(alpha = 0.1f)
              isSubmitted && isSelected && !isCorrectOpt -> StatusError.copy(alpha = 0.1f)
              isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
              else -> MaterialTheme.colorScheme.surface
            }

          Surface(
            onClick = { if (!isSubmitted) selectedOptionId = opt.id },
            enabled = !isSubmitted,
            shape = RoundedCornerShape(14.dp),
            color = bgColor,
            border = BorderStroke(1.5.dp, borderColor),
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("option_${opt.id}"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              RadioButton(
                selected = isSelected,
                onClick = if (!isSubmitted) ({ selectedOptionId = opt.id }) else null,
              )
              Spacer(Modifier.width(6.dp))
              Text(
                text = opt.text,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
              )
            }
          }
        }

        if (outcome == null) {
          Button(
            onClick = {
              val chosen = selectedOptionId ?: return@Button
              if (isSubmitting) return@Button
              isSubmitting = true
              scope.launch {
                val elapsed = (System.currentTimeMillis() - startedAtMs).coerceAtLeast(100L)
                outcome = onSubmitAnswer(question, chosen, mode, elapsed)
                isSubmitting = false
              }
            },
            enabled = selectedOptionId != null && !isSubmitting,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("submit_answer_button"),
          ) {
            Text(if (isSubmitting) "در حال تحلیل پاسخ..." else "ثبت پاسخ و بررسی کارآگاه")
          }
        }
      }
    }

    // نمایش بازخورد دقیق پس از ثبت پاسخ
    val submitted = outcome
    if (submitted != null) {
      val analysis = submitted.analysis

      // جشن بستن پرونده یا نشان جدید
      if (submitted.caseJustSolved || submitted.newlyUnlockedBadges.isNotEmpty()) {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = ClueGoldContainer,
          border = BorderStroke(1.dp, ClueGoldTertiary),
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = ClueGoldTertiary)
              Text(
                text = if (submitted.caseJustSolved) "پرونده با موفقیت بسته شد!" else "نشان جدید باز شد!",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = OliveDeep,
              )
            }
            submitted.newlyUnlockedBadges.forEach { badge ->
              Text(
                text = "نشان «${badge.title}» (+${badge.xpReward} XP) آزاد شد.",
                style = MaterialTheme.typography.bodySmall,
                color = OliveDeep,
              )
            }
          }
        }
      }

      if (analysis.isCorrect) {
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = StatusSuccess.copy(alpha = 0.08f)),
          border = BorderStroke(1.dp, StatusSuccess.copy(alpha = 0.4f)),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              DetectiveMascot(mood = DetectiveMood.SUCCESS, size = 60.dp)
              Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                  Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = StatusSuccess, modifier = Modifier.size(18.dp))
                  Text(
                    text = "آفرین! پاسخ درست است (+${submitted.earnedXp} XP)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = StatusSuccess,
                  )
                }
                Text(text = question.explanation, style = MaterialTheme.typography.bodySmall)
              }
            }
            Text(
              text = "قاعده کلیدی: ${question.stepByStepSolution.keyRule}",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.SemiBold,
            )
            question.stepByStepSolution.steps.forEachIndexed { idx, step ->
              Text(
                text = "${idx + 1}. $step",
                style = MaterialTheme.typography.bodySmall,
              )
            }
          }
        }
      } else {
        // آموزش ۹ مرحله‌ای کارآگاه پس از پاسخ اشتباه
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, StatusError.copy(alpha = 0.45f)),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              DetectiveMascot(mood = analysis.mood, size = 68.dp)
              Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                  Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = StatusError, modifier = Modifier.size(18.dp))
                  Text(
                    text = analysis.detectedType.labelFa,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = StatusError,
                  )
                }
                Text(
                  text = analysis.confidenceLabel,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            Surface(shape = RoundedCornerShape(12.dp), color = StatusError.copy(alpha = 0.08f)) {
              Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                  text = "چرا گزینه انتخاب‌شده اشتباه است؟",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                )
                Text(text = analysis.whySelectedOptionIsWrong, style = MaterialTheme.typography.bodySmall)
              }
            }

            Text(
              text = "تحلیل کارآگاه: ${analysis.simplePatternExplanation}",
              style = MaterialTheme.typography.bodyMedium,
            )

            Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
              Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                  text = "حل گام‌به‌گام سؤال",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                )
                analysis.stepByStepSolution.steps.forEachIndexed { idx, step ->
                  Text(text = "${idx + 1}. $step", style = MaterialTheme.typography.bodySmall)
                }
                Text(
                  text = "پاسخ نهایی: ${analysis.stepByStepSolution.finalAnswer}",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = StatusSuccess,
                )
                Text(
                  text = "نکته طلایی: ${analysis.stepByStepSolution.keyRule}",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }

            // مثال مشابه حل‌شده
            analysis.similarExample?.let { ex ->
              Surface(shape = RoundedCornerShape(12.dp), color = StatusInfo.copy(alpha = 0.08f)) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Text(
                    text = "مثال مشابه: ${ex.title}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(text = ex.problem, style = MaterialTheme.typography.bodySmall)
                  ex.steps.forEachIndexed { idx, step ->
                    Text(text = "• $step", style = MaterialTheme.typography.bodySmall)
                  }
                  Text(
                    text = "دام رایج: ${ex.commonTrap}",
                    style = MaterialTheme.typography.labelSmall,
                    color = StatusError,
                  )
                }
              }
            }

            // سؤال تشخیصی کوتاه برای اطمینان از علت خطا
            analysis.followUpDiagnosticQuestion?.let { diagQ ->
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = ClueGoldContainer.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, ClueGoldTertiary.copy(alpha = 0.5f)),
              ) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Text(
                    text = "پرسش تشخیصی کارآگاه (برای تأیید سرنخ)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = OliveDeep,
                  )
                  Text(text = diagQ.prompt, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                  diagQ.options.forEach { dOpt ->
                    val dSelected = diagnosticSelectedId == dOpt.id
                    OutlinedButton(
                      onClick = {
                        if (diagnosticOutcome == null) {
                          diagnosticSelectedId = dOpt.id
                          scope.launch {
                            diagnosticOutcome = onSubmitAnswer(diagQ, dOpt.id, PracticeMode.DIAGNOSTIC, 3000L)
                          }
                        }
                      },
                      modifier = Modifier.fillMaxWidth().testTag("diag_option_${dOpt.id}"),
                    ) {
                      Text(
                        text = if (dSelected) "✓ ${dOpt.text}" else dOpt.text,
                        style = MaterialTheme.typography.bodySmall,
                      )
                    }
                  }
                  diagnosticOutcome?.let { dOut ->
                    Text(
                      text =
                        if (dOut.analysis.isCorrect) {
                          "عالی! پرسش تشخیصی درست حل شد؛ یعنی اصل مفهوم را می‌شناسی."
                        } else {
                          "نتیجه تشخیص: ${dOut.analysis.whySelectedOptionIsWrong}"
                        },
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.Bold,
                      color = if (dOut.analysis.isCorrect) StatusSuccess else StatusError,
                    )
                  }
                }
              }
            }

            // پیشنهاد پیش‌نیاز در صورت نیاز
            analysis.suggestedPrerequisiteTopicId?.let { prereqId ->
              OutlinedButton(
                onClick = { onOpenPrerequisite(subject.id, prereqId) },
                modifier = Modifier.fillMaxWidth().testTag("open_prereq_button"),
              ) {
                Icon(Icons.Rounded.Link, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("مرور مبحث پیش‌نیاز پیشنهادی")
              }
            }
          }
        }
      }

      // دکمه حرکت به سؤال بعدی یا تکرار مجموعه جدید
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (currentIndex < questions.lastIndex) {
          Button(
            onClick = {
              currentIndex++
              startedAtMs = System.currentTimeMillis()
            },
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("next_question_button"),
          ) {
            Text("پرسش بعدی")
          }
        } else {
          Button(
            onClick = {
              if (onReloadQuestions != null) {
                onReloadQuestions()
              } else {
                currentIndex = 0
              }
            },
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("finish_quiz_set_button"),
          ) {
            Text("انتخاب مجموعه جدید پرسش‌ها")
          }
        }
      }
    }
  }
}
