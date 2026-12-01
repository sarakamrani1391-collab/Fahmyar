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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.CaseStatus
import com.example.domain.model.DetectiveMood
import com.example.domain.model.PracticeMode
import com.example.ui.components.CaseStatusChip
import com.example.ui.components.DetectiveDialogCard
import com.example.ui.components.DetectiveMascot
import com.example.ui.viewmodel.DetectiveRecommendation
import com.example.ui.viewmodel.MainUiState

@Composable
fun DetectiveScreen(
  uiState: MainUiState,
  recommendation: DetectiveRecommendation?,
  onOpenCase: (String) -> Unit,
  onOpenTopic: (String, String, Int, PracticeMode?) -> Unit,
) {
  var selectedStatusFilter by remember { mutableStateOf<CaseStatus?>(null) }
  var previewMood by remember { mutableStateOf(DetectiveMood.EXPLAINING) }

  val filteredCases =
    if (selectedStatusFilter == null) {
      uiState.caseFiles
    } else {
      uiState.caseFiles.filter { it.status == selectedStatusFilter }
    }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Text(
          text = "دفتر کارآگاه یادگیری",
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold,
        )
      }

      // کارت تعاملی شخصیت کارآگاه با ۵ حالت چهره یکدست
      item {
        Card(
          shape = RoundedCornerShape(22.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              DetectiveMascot(mood = previewMood, size = 90.dp)
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                  text = "همراه آموزشی اختصاصی پایه نهم",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = "حالت فعلی: ${previewMood.labelFa} — هر بار در آزمون خطایی رخ دهد، کارآگاه سرنخ‌ها را بررسی کرده و بدون قضاوت شتاب‌زده کمک می‌کند.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              items(DetectiveMood.entries) { mood ->
                FilterChip(
                  selected = previewMood == mood,
                  onClick = { previewMood = mood },
                  label = { Text(mood.labelFa) },
                  modifier = Modifier.testTag("mood_chip_${mood.name}"),
                )
              }
            }
          }
        }
      }

      if (recommendation != null) {
        item {
          DetectiveDialogCard(
            mood = DetectiveMood.CLUE_DISCOVERED,
            title = recommendation.title,
            message = recommendation.subtitle,
            actionLabel = "اجرای پیشنهاد کارآگاه",
            onAction = {
              onOpenTopic(
                recommendation.subjectId,
                recommendation.topicId,
                recommendation.initialTabIndex,
                recommendation.initialMode,
              )
            },
          )
        }
      }

      // اتاق پرونده‌ها
      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "اتاق پرونده‌ها (${uiState.caseFiles.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
              FilterChip(
                selected = selectedStatusFilter == null,
                onClick = { selectedStatusFilter = null },
                label = { Text("همه (${uiState.caseFiles.size})") },
                modifier = Modifier.testTag("case_filter_all"),
              )
            }
            items(CaseStatus.entries) { status ->
              val count = uiState.caseFiles.count { it.status == status }
              FilterChip(
                selected = selectedStatusFilter == status,
                onClick = { selectedStatusFilter = status },
                label = { Text("${status.labelFa} ($count)") },
                modifier = Modifier.testTag("case_filter_${status.name}"),
              )
            }
          }
        }
      }

      if (filteredCases.isEmpty()) {
        item {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
          ) {
            Text(
              text =
                if (uiState.caseFiles.isEmpty()) {
                  "در حال حاضر هیچ پرونده یادگیری باز یا بسته‌ای ثبت نشده است. با پاسخ دادن به آزمون مستقل در هر مبحث، کارآگاه برای خطاهای واقعی پرونده تشکیل می‌دهد."
                } else {
                  "پرونده‌ای با این وضعیت یافت نشد."
                },
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.fillMaxWidth().padding(16.dp),
            )
          }
        }
      } else {
        items(filteredCases, key = { it.id }) { caseItem ->
          Card(
            onClick = { onOpenCase(caseItem.id) },
            modifier = Modifier.fillMaxWidth().testTag("case_card_${caseItem.id}"),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                CaseStatusChip(caseItem.status)
                Text(
                  text = caseItem.primaryMisconception.labelFa,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.primary,
                  fontWeight = FontWeight.SemiBold,
                )
              }
              Text(
                text = caseItem.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = caseItem.identifiedProblem,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = caseItem.evidenceSummary,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      item { Spacer(Modifier.height(12.dp)) }
    }
  }
}
