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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.QuestionAnswer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.repository.TeachSubmissionOutcome
import com.example.domain.model.DetectiveMood
import com.example.ui.components.DetectivePromptCard
import com.example.ui.theme.AppTheme
import com.example.ui.viewmodel.MainUiState
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@Composable
fun TeachDetectiveListScreen(
  uiState: MainUiState,
  onOpenTeachCase: (String) -> Unit,
) {
  if (uiState.isLoading || uiState.curriculum == null) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      CircularProgressIndicator()
    }
    return
  }

  val curriculum = uiState.curriculum
  val chapterTitles = curriculum.chapters.associate { it.id to it.title }
  val teachCases = curriculum.teachDetectiveCases

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        DetectivePromptCard(
          mood = DetectiveMood.THINKING,
          title = "به کارآگاه یاد بده (مکانیزم ب)",
          message =
            "کارآگاه در ${teachCases.size} موضوع رایج ریاضی نهم باور غلطی دارد! با ساخت مثال نقض عددی و تکمیل استدلال، او را قانع کن.",
        )
      }

      item {
        Text(
          text = "قانع‌شده: ${uiState.convincedTeachCaseIds.size} از ${teachCases.size} چالش",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
        )
      }

      items(teachCases, key = { it.id }) { teachCase ->
        val isConvinced = teachCase.id in uiState.convincedTeachCaseIds
        Card(
          onClick = { onOpenTeachCase(teachCase.id) },
          modifier = Modifier.fillMaxWidth().testTag("teach_item_${teachCase.id}"),
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
              ) {
                Text(
                  text = chapterTitles[teachCase.chapterId] ?: "ریاضی نهم",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
              if (isConvinced) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    Icons.Rounded.CheckCircle,
                    contentDescription = "قانع شده",
                    tint = AppTheme.semanticColors.success,
                  )
                  Text(
                    text = "قانع شد",
                    style = MaterialTheme.typography.labelMedium,
                    color = AppTheme.semanticColors.success,
                    fontWeight = FontWeight.Bold,
                  )
                }
              } else {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    Icons.Rounded.QuestionAnswer,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                  )
                  Text(
                    text = "شروع مناظره",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }
            }

            Text(
              text = teachCase.title,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "باور کارآگاه: «${teachCase.detectiveWrongBelief}»",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TeachDetectiveDetailScreen(
  teachId: String,
  uiState: MainUiState,
  viewModel: MainViewModel,
  onBack: () -> Unit,
) {
  val curriculum = uiState.curriculum
  val teachCase = curriculum?.findTeachCase(teachId)
  if (curriculum == null || teachCase == null) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      Text("چالش یافت نشد.")
    }
    return
  }

  val scope = rememberCoroutineScope()
  var firstVal by remember(teachId) {
    mutableStateOf(teachCase.candidateFirstValues.firstOrNull() ?: 1)
  }
  var secondVal by remember(teachId) {
    mutableStateOf(teachCase.candidateSecondValues.firstOrNull() ?: 1)
  }
  val reasoningAnswers = remember(teachId) { mutableStateMapOf<Int, String>() }
  var outcome by remember(teachId) { mutableStateOf<TeachSubmissionOutcome?>(null) }

  val isAlreadyConvinced = teachCase.id in uiState.convincedTeachCaseIds
  val allBlanksPicked = reasoningAnswers.size >= teachCase.reasoningBlanks.size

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
          text = teachCase.title,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      },
      navigationIcon = {
        IconButton(onClick = onBack, modifier = Modifier.testTag("teach_back_button")) {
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
        item {
          val mood =
            outcome?.evaluation?.detectiveMood
              ?: if (isAlreadyConvinced) DetectiveMood.CONVINCED else DetectiveMood.EXPLAINING
          val msg =
            outcome?.evaluation?.detectiveFollowUpPrompt
              ?: if (outcome?.evaluation?.isConvinced == true) teachCase.convincedMessage
              else "من فکر می‌کنم: «${teachCase.detectiveWrongBelief}». اگر اشتباه می‌کنم با مثال عددی و استدلال قانعم کن!"

          DetectivePromptCard(
            mood = mood,
            title = if (outcome?.evaluation?.isConvinced == true) "کارآگاه قانع شد!" else "ادعای کارآگاه",
            message = msg,
            modifier = Modifier.testTag("teach_detective_prompt"),
          )
        }

        // گام ۱: انتخاب اعداد مثال نقض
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
                text = "گام ۱: ساخت مثال نقض عددی",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = teachCase.firstVarLabel,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
              )
              FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                teachCase.candidateFirstValues.forEach { v ->
                  FilterChip(
                    selected = firstVal == v,
                    onClick = { firstVal = v },
                    label = { Text(v.toString()) },
                    modifier = Modifier.testTag("teach_first_$v"),
                  )
                }
              }

              Text(
                text = teachCase.secondVarLabel,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
              )
              FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                teachCase.candidateSecondValues.forEach { v ->
                  FilterChip(
                    selected = secondVal == v,
                    onClick = { secondVal = v },
                    label = { Text(v.toString()) },
                    modifier = Modifier.testTag("teach_second_$v"),
                  )
                }
              }
            }
          }
        }

        // گام ۲: تکمیل استدلال ساختاریافته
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
                text = "گام ۲: تکمیل استدلال منطقی",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
              )
              teachCase.reasoningBlanks.forEachIndexed { idx, blank ->
                Text(
                  text = blank.prompt,
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = FontWeight.Bold,
                )
                blank.options.forEach { opt ->
                  val selected = reasoningAnswers[idx] == opt
                  Surface(
                    onClick = { reasoningAnswers[idx] = opt },
                    modifier =
                      Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("teach_blank_${idx}_${opt.hashCode()}"),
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
                      Text(text = opt, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    }
                  }
                  Spacer(Modifier.height(4.dp))
                }
              }

              Button(
                onClick = {
                  scope.launch {
                    outcome =
                      viewModel.submitTeachDetectiveAttempt(
                        teachCase = teachCase,
                        firstValue = firstVal,
                        secondValue = secondVal,
                        selectedReasoningAnswers = reasoningAnswers.toMap(),
                      )
                  }
                },
                enabled = allBlanksPicked,
                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("teach_submit_button"),
              ) {
                Text("بررسی و قانع کردن کارآگاه")
              }
            }
          }
        }

        outcome?.let { res ->
          val eval = res.evaluation
          item {
            Card(
              shape = RoundedCornerShape(18.dp),
              colors =
                CardDefaults.cardColors(
                  containerColor =
                    if (eval.isConvinced) AppTheme.semanticColors.successContainer
                    else MaterialTheme.colorScheme.surfaceVariant,
                ),
              border =
                BorderStroke(
                  1.dp,
                  if (eval.isConvinced) AppTheme.semanticColors.success else MaterialTheme.colorScheme.outline,
                ),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = "محاسبه واقعی برنامه روی مثال تو:",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                )
                Text(text = eval.lhsDisplay, style = MaterialTheme.typography.bodyMedium)
                Text(text = eval.rhsDisplay, style = MaterialTheme.typography.bodyMedium)
                Text(
                  text = eval.counterExampleFeedback,
                  style = MaterialTheme.typography.bodySmall,
                  fontWeight = FontWeight.SemiBold,
                )
                Text(
                  text = eval.reasoningFeedback,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (res.earnedXp > 0) {
                  Text(
                    text = "+${res.earnedXp} امتیاز برای اصلاح باور کارآگاه!",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = AppTheme.semanticColors.success,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
