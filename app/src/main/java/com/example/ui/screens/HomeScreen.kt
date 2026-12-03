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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FolderSpecial
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.CaseRoomStatus
import com.example.domain.model.DetectiveMood
import com.example.ui.components.CircularProgressRing
import com.example.ui.components.DetectiveAvatarSlot
import com.example.ui.components.DetectivePromptCard
import com.example.ui.components.StatPill
import com.example.ui.theme.AppTheme
import com.example.ui.viewmodel.MainUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
  uiState: MainUiState,
  onOpenChapter: (String) -> Unit,
  onOpenCrimeCase: (String) -> Unit,
  onOpenTeachTab: () -> Unit,
  onOpenCaseRoomTab: () -> Unit,
  onOpenAppearanceSettings: () -> Unit,
) {
  if (uiState.isLoading || uiState.curriculum == null) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      CircularProgressIndicator()
    }
    return
  }

  val curriculum = uiState.curriculum
  val profile = uiState.studentProfile
  val resumeCase =
    uiState.lastActiveCaseId?.let { curriculum.findCrimeCase(it) }
      ?: uiState.caseRoomItems
        .firstOrNull { it.status != CaseRoomStatus.SOLVED }
        ?.let { curriculum.findCrimeCase(it.caseId) }

  val firstDueReview = uiState.dueSm2Reviews.firstOrNull()
  val firstDueCase = firstDueReview?.let { curriculum.findCrimeCase(it.caseId) }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 720.dp).fillMaxSize().testTag("home_list"),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // کارت معرفی کارآگاه و دسترسی سریع به شخصی‌سازی برنامه
      item {
        Card(
          shape = RoundedCornerShape(24.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            DetectiveAvatarSlot(mood = DetectiveMood.CLUE, size = 72.dp)
            Column(modifier = Modifier.weight(1f)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "سلام ${profile?.displayName ?: "دانش‌آموز پایه نهم"}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                  )
                  Text(
                    text = "${profile?.rankTitle ?: "کارآموز کارآگاه"} • ${curriculum.subject.title}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                  )
                }
                FilledTonalIconButton(
                  onClick = onOpenAppearanceSettings,
                  colors =
                    IconButtonDefaults.filledTonalIconButtonColors(
                      containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                      contentColor = MaterialTheme.colorScheme.primary,
                    ),
                  modifier = Modifier.size(48.dp).testTag("home_appearance_button"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Palette,
                    contentDescription = "شخصی‌سازی برنامه",
                  )
                }
              }
              Spacer(Modifier.height(8.dp))
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                StatPill(
                  icon = Icons.Rounded.Bolt,
                  text = "${profile?.totalXp ?: 0} امتیاز",
                )
                StatPill(
                  icon = Icons.Rounded.CheckCircle,
                  text = "${uiState.solvedCasesCount} از ${uiState.totalCrimeCasesCount} پرونده",
                )
              }
            }
          }
        }
      }

      // آمادگی کلی و ورود به بخش‌های دوگانه
      item {
        Card(
          modifier = Modifier.testTag("home_ready_card"),
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            CircularProgressRing(
              progress = uiState.overallReadinessFraction,
              label = "پیشرفت واقعی",
            )
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = "یادگیری از راه شکار خطا",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "بررسی‌های ثبت‌شده: ${uiState.attempts.size} | چالش‌های قانع‌کردن کارآگاه: ${uiState.convincedTeachCaseIds.size} از ${curriculum.teachDetectiveCases.size}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Button(
                  onClick = onOpenTeachTab,
                  modifier = Modifier.heightIn(min = 48.dp).testTag("home_teach_button"),
                  contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                ) {
                  Icon(Icons.Rounded.School, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(6.dp))
                  Text("به کارآگاه یاد بده")
                }
                OutlinedButton(
                  onClick = onOpenCaseRoomTab,
                  modifier = Modifier.heightIn(min = 48.dp).testTag("home_caseroom_button"),
                  contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                ) {
                  Icon(Icons.Rounded.FolderSpecial, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(6.dp))
                  Text("اتاق پرونده‌ها")
                }
              }
            }
          }
        }
      }

      // ادامه آخرین پرونده ناتمام
      if (resumeCase != null) {
        item {
          DetectivePromptCard(
            mood = DetectiveMood.THINKING,
            title = "ادامه پرونده نیمه‌تمام",
            message = "پرونده «${resumeCase.title}» هنوز بسته نشده است. خطای پنهان را شکار کن و حل درست را بساز.",
            actionLabel = "ادامه بررسی پرونده",
            onAction = { onOpenCrimeCase(resumeCase.id) },
            modifier = Modifier.testTag("home_resume_case_card"),
          )
        }
      }

      // هشدار مرور فاصله‌دار SM-2
      if (firstDueCase != null) {
        item {
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
            border = BorderStroke(1.dp, AppTheme.semanticColors.warning.copy(alpha = 0.5f)),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Schedule,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onTertiaryContainer,
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "مرور زمان‌بندی‌شده (SM-2) سررسید شده (${uiState.dueSm2Reviews.size} مورد)",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onTertiaryContainer,
                )
                Text(
                  text = "بازبینی پرونده «${firstDueCase.title}» برای تثبیت یادگیری بلندمدت.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onTertiaryContainer,
                )
              }
              Button(
                onClick = { onOpenCrimeCase(firstDueCase.id) },
                modifier = Modifier.heightIn(min = 48.dp).testTag("home_due_sm2_button"),
              ) {
                Text("مرور")
              }
            }
          }
        }
      }

      // تیتر ۸ فصل رسمی ریاضی پایه نهم
      item {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "فصل‌های کتاب ریاضی پایه نهم",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = curriculum.subject.textbookReference,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      items(curriculum.chapters, key = { it.id }) { chapter ->
        val chapterCases = curriculum.casesForChapter(chapter.id)
        val solved = uiState.solvedCountForChapter(chapter.id)
        val teachCases = curriculum.teachCasesForChapter(chapter.id)
        val convincedInChapter = teachCases.count { it.id in uiState.convincedTeachCaseIds }
        val fraction =
          if (chapterCases.isEmpty()) 0f
          else (solved.toFloat() / chapterCases.size).coerceIn(0f, 1f)

        Card(
          onClick = { onOpenChapter(chapter.id) },
          modifier = Modifier.fillMaxWidth().testTag("home_chapter_${chapter.id}"),
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
              ) {
                Text(
                  text = "فصل ${chapter.officialNumber}",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
              Spacer(Modifier.width(8.dp))
              Text(
                text = "$solved از ${chapterCases.size} پرونده حل‌شده",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }

            Text(
              text = chapter.title,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )

            Text(
              text = chapter.description,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )

            LinearProgressIndicator(
              progress = { fraction },
              color = MaterialTheme.colorScheme.primary,
              trackColor = MaterialTheme.colorScheme.surfaceVariant,
              modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
            )

            FlowRow(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = "چالش «به کارآگاه یاد بده»: $convincedInChapter از ${teachCases.size}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterVertically),
              )
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.align(Alignment.CenterVertically),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Search,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                  tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.width(4.dp))
                Text(
                  text = "ورود به صحنه‌های جرم",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary,
                )
                Icon(
                  imageVector = Icons.Rounded.PlayArrow,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                  tint = MaterialTheme.colorScheme.primary,
                )
              }
            }
          }
        }
      }
    }
  }
}
