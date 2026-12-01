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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.CaseStatus
import com.example.domain.model.DetectiveMood
import com.example.ui.components.CaseStatusChip
import com.example.ui.components.DetectiveDialogCard
import com.example.ui.viewmodel.MainUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaseDetailScreen(
  caseId: String,
  uiState: MainUiState,
  onBack: () -> Unit,
  onStartTargetedPractice: (String, String) -> Unit,
  onStartReevaluation: (String, String) -> Unit,
  onOpenPrerequisite: (String, String) -> Unit,
) {
  val caseFile = uiState.caseFiles.firstOrNull { it.id == caseId }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text(caseFile?.title ?: "جزئیات پرونده") },
        navigationIcon = {
          IconButton(
            onClick = onBack,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("case_back_button"),
          ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت")
          }
        },
      )
    }
  ) { innerPadding ->
    if (caseFile == null) {
      Box(
        modifier = Modifier.fillMaxSize().padding(innerPadding),
        contentAlignment = Alignment.Center,
      ) {
        Text("پرونده مورد نظر یافت نشد.")
      }
      return@Scaffold
    }

    val mood =
      when (caseFile.status) {
        CaseStatus.SOLVED -> DetectiveMood.SUCCESS
        CaseStatus.AWAITING_REEVALUATION -> DetectiveMood.CLUE_DISCOVERED
        else -> DetectiveMood.THINKING
      }

    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            CaseStatusChip(caseFile.status)
            Text(
              text = "ارزیابی مجدد: ${caseFile.reevaluationSuccessCount} از ۲",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
            )
          }
        }

        item {
          DetectiveDialogCard(
            mood = mood,
            title = caseFile.primaryMisconception.labelFa,
            message = caseFile.detectiveAnalysis,
          )
        }

        item {
          DetailSectionCard(
            title = "مشکل شناسایی‌شده",
            body = caseFile.identifiedProblem,
          )
        }

        item {
          DetailSectionCard(
            title = "خلاصه شواهد و پاسخ‌های دانش‌آموز",
            body = caseFile.evidenceSummary,
          )
        }

        item {
          DetailSectionCard(
            title = "برنامه پیشنهادی یادگیری",
            body = caseFile.learningRecommendation,
          )
        }

        if (caseFile.prerequisiteTopicId != null) {
          val prereqTopic = uiState.curriculum?.findTopic(caseFile.prerequisiteTopicId)
          if (prereqTopic != null) {
            item {
              OutlinedButton(
                onClick = { onOpenPrerequisite(prereqTopic.subjectId, prereqTopic.id) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("case_prereq_button"),
              ) {
                Icon(Icons.Rounded.Link, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("مرور مبحث پیش‌نیاز: ${prereqTopic.title}")
              }
            }
          }
        }

        item {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
              onClick = { onStartTargetedPractice(caseFile.subjectId, caseFile.topicId) },
              modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("case_targeted_practice_button"),
            ) {
              Icon(Icons.Rounded.FitnessCenter, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(8.dp))
              Text("شروع تمرین اختصاصی برای این پرونده")
            }

            OutlinedButton(
              onClick = { onStartReevaluation(caseFile.subjectId, caseFile.topicId) },
              modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("case_reeval_button"),
            ) {
              Icon(Icons.Rounded.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(8.dp))
              Text("ورود به ارزیابی مجدد و بستن پرونده")
            }
          }
        }
      }
    }
  }
}

@Composable
private fun DetailSectionCard(title: String, body: String) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
      Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)) {
        Text(
          text = body,
          style = MaterialTheme.typography.bodyMedium,
          modifier = Modifier.fillMaxWidth().padding(12.dp),
        )
      }
    }
  }
}
