package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import com.example.domain.model.CaseRoomStatus
import com.example.domain.model.DetectiveMood
import com.example.ui.components.CaseRoomStatusChip
import com.example.ui.components.DetectivePromptCard
import com.example.ui.viewmodel.MainUiState

@Composable
fun CaseRoomScreen(
  uiState: MainUiState,
  onOpenCrimeCase: (String) -> Unit,
  onOpenChapter: (String) -> Unit,
) {
  if (uiState.isLoading || uiState.curriculum == null) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      CircularProgressIndicator()
    }
    return
  }

  val curriculum = uiState.curriculum
  val chapterNames = curriculum.chapters.associate { it.id to it.title }
  var selectedStatus by remember { mutableStateOf<CaseRoomStatus?>(null) }

  val filteredItems =
    remember(uiState.caseRoomItems, selectedStatus) {
      if (selectedStatus == null) uiState.caseRoomItems
      else uiState.caseRoomItems.filter { it.status == selectedStatus }
    }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        DetectivePromptCard(
          mood = DetectiveMood.CLUE,
          title = "اتاق پرونده‌ها",
          message =
            "ردپای بررسی‌های تو در ۵ وضعیت (جدید، در حال بررسی، نیازمند تمرین، در انتظار ارزیابی مجدد، حل‌شده) و تاریخچه شواهد اینجا نگهداری می‌شود.",
        )
      }

      item {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          item {
            FilterChip(
              selected = selectedStatus == null,
              onClick = { selectedStatus = null },
              label = { Text("همه (${uiState.caseRoomItems.size})") },
              modifier = Modifier.testTag("caseroom_filter_all"),
            )
          }
          items(CaseRoomStatus.entries) { status ->
            val count = uiState.caseRoomItems.count { it.status == status }
            FilterChip(
              selected = selectedStatus == status,
              onClick = { selectedStatus = if (selectedStatus == status) null else status },
              label = { Text("${status.labelFa} ($count)") },
              modifier = Modifier.testTag("caseroom_filter_${status.name}"),
            )
          }
        }
      }

      if (filteredItems.isEmpty()) {
        item {
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(20.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                Icons.Rounded.FolderOpen,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
              Text(
                text =
                  if (uiState.caseRoomItems.isEmpty())
                    "هنوز پرونده‌ای در صحنه جرم باز نکرده‌ای. با بررسی اولین پرونده، سابقه شواهد اینجا ثبت می‌شود."
                  else "پرونده‌ای با این وضعیت وجود ندارد.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              val firstChapter = curriculum.chapters.firstOrNull()
              if (firstChapter != null) {
                Button(onClick = { onOpenChapter(firstChapter.id) }) {
                  Text("شروع از فصل ${firstChapter.officialNumber}")
                }
              }
            }
          }
        }
      } else {
        items(filteredItems, key = { it.caseId }) { item ->
          val sm2 = uiState.sm2ByCaseId[item.caseId]
          val now = System.currentTimeMillis()
          val isDue = sm2 != null && sm2.nextReviewDueAt in 1L..now

          Card(
            onClick = { onOpenCrimeCase(item.caseId) },
            modifier = Modifier.fillMaxWidth().testTag("caseroom_item_${item.caseId}"),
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
                CaseRoomStatusChip(item.status)
                Text(
                  text = chapterNames[item.chapterId] ?: "ریاضی نهم",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }

              Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
              )

              if (item.evidenceHistory.isNotEmpty()) {
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                ) {
                  Column(
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Text(
                      text = "آخرین شواهد ثبت‌شده:",
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.Bold,
                    )
                    item.evidenceHistory.takeLast(3).forEach { note ->
                      Text(
                        text = "• $note",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text =
                    when {
                      isDue -> "سررسید مرور SM-2 رسیده است!"
                      sm2 != null -> "فاصله مرور SM-2: هر ${sm2.intervalDays} روز"
                      else -> "تعداد خطاها: ${item.errorCount}"
                    },
                  style = MaterialTheme.typography.labelSmall,
                  color =
                    if (isDue) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                  fontWeight = if (isDue) FontWeight.Bold else FontWeight.Normal,
                )
                Text(
                  text = "باز کردن پرونده",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
        }
      }
    }
  }
}
