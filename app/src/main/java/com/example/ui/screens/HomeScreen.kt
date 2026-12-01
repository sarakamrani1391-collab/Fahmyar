package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.MasteryStatus
import com.example.domain.model.PracticeMode
import com.example.ui.components.CaseStatusChip
import com.example.ui.components.CircularProgressRing
import com.example.ui.components.DetectiveDialogCard
import com.example.ui.components.SubjectHeaderIcon
import com.example.ui.components.subjectAccentColor
import com.example.ui.theme.ClueGoldContainer
import com.example.ui.theme.ClueGoldTertiary
import com.example.ui.theme.OliveDeep
import com.example.ui.theme.StatusSuccess
import com.example.ui.viewmodel.DetectiveRecommendation
import com.example.ui.viewmodel.MainUiState
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
  uiState: MainUiState,
  recommendation: DetectiveRecommendation?,
  onOpenSubject: (String) -> Unit,
  onOpenSubjectsTab: () -> Unit,
  onOpenDetective: () -> Unit,
  onOpenCase: (String) -> Unit,
  onOpenTopic: (String, String, Int, PracticeMode?) -> Unit,
) {
  if (uiState.isLoading || uiState.curriculum == null) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      CircularProgressIndicator()
    }
    return
  }

  val profile = uiState.userProfile
  val subjects = uiState.curriculum.subjects
  val activeCases = uiState.activeCases
  val reviewDue = uiState.reviewDueTopics
  val strengths =
    uiState.curriculum.allTopics.filter {
      uiState.masteryByTopicId[it.id]?.status == MasteryStatus.MASTERED
    }
  val needsPractice =
    uiState.curriculum.allTopics.filter {
      uiState.masteryByTopicId[it.id]?.status == MasteryStatus.NEEDS_PRACTICE
    }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // هدر سلام و وضعیت پروفایل محلی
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
            Image(
              painter = painterResource(id = R.drawable.img_detective_hero),
              contentDescription = "تصویر کارآگاه یادگیری",
              contentScale = ContentScale.Crop,
              modifier = Modifier.size(72.dp).clip(CircleShape),
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "سلام ${profile?.displayName ?: "دانش‌آموز پایه نهم"}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
              Text(
                text = "${profile?.detectiveRankTitle ?: "کارآگاه تازه‌کار"} • پایه نهم",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
              )
              Spacer(Modifier.height(8.dp))
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatPill(
                  icon = Icons.Rounded.Bolt,
                  text = "${profile?.totalXp ?: 0} امتیاز",
                )
                StatPill(
                  icon = Icons.Rounded.LocalFireDepartment,
                  text = "${profile?.streakDays ?: 0} روز استمرار",
                )
              }
            }
          }
        }
      }

      // حلقه پیشرفت کلی و آمادگی پایه نهم
      item {
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            CircularProgressRing(
              progress = uiState.overallProgressFraction,
              label = "پیشرفت کلی",
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text = "گزارش سریع آمادگی پایه نهم",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text =
                  "پاسخ‌های ثبت‌شده: ${uiState.attempts.size} | مبحث مسلط: ${strengths.size} | پرونده حل‌شده: ${uiState.solvedCases.size}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                Button(
                  onClick = onOpenDetective,
                  modifier = Modifier.testTag("home_detective_button"),
                  contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                ) {
                  Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(6.dp))
                  Text("ورود به اتاق کارآگاه")
                }
              }
            }
          }
        }
      }

      // پیشنهاد هوشمند بعدی کارآگاه
      if (recommendation != null) {
        item {
          DetectiveDialogCard(
            mood = com.example.domain.model.DetectiveMood.CLUE_DISCOVERED,
            title = recommendation.title,
            message = recommendation.subtitle,
            actionLabel = "ادامه با کارآگاه",
            onAction = {
              onOpenTopic(
                recommendation.subjectId,
                recommendation.topicId,
                recommendation.initialTabIndex,
                recommendation.initialMode,
              )
            },
            modifier = Modifier.testTag("home_recommendation_card"),
          )
        }
      }

      // یادآوری مرور زمان‌بندی‌شده یا نقاط نیازمند تمرین
      if (reviewDue.isNotEmpty() || needsPractice.isNotEmpty()) {
        item {
          Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = "نقاط نیازمند تمرکز و مرور",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
              )
              reviewDue.take(2).forEach { topic ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(
                    text = "مرور دوره‌ای: ${topic.title}",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                  )
                  OutlinedButton(
                    onClick = { onOpenTopic(topic.subjectId, topic.id, 5, PracticeMode.INDEPENDENT) },
                    modifier = Modifier.testTag("review_topic_${topic.id}"),
                  ) {
                    Text("مرور")
                  }
                }
              }
              needsPractice.take(2).forEach { topic ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(
                    text = "نیازمند تمرین: ${topic.title}",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                  )
                  OutlinedButton(
                    onClick = { onOpenTopic(topic.subjectId, topic.id, 7, PracticeMode.TARGETED_PRACTICE) },
                    modifier = Modifier.testTag("practice_topic_${topic.id}"),
                  ) {
                    Text("تمرین")
                  }
                }
              }
            }
          }
        }
      }

      // پرونده‌های فعال کارآگاه
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "پرونده‌های فعال (${activeCases.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          OutlinedButton(
            onClick = onOpenDetective,
            modifier = Modifier.testTag("home_all_cases_button"),
          ) {
            Text("مشاهده همه")
          }
        }
      }

      if (activeCases.isEmpty()) {
        item {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Icon(
                Icons.Rounded.FolderOpen,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = "هنوز پرونده باز یا خطای تکرارشونده‌ای ثبت نشده است. با ورود به درس‌ها و آزمون مستقل، کارآگاه سرنخ‌ها را بررسی می‌کند.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      } else {
        item {
          LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(activeCases.take(5), key = { it.id }) { caseItem ->
              Card(
                onClick = { onOpenCase(caseItem.id) },
                modifier = Modifier.widthIn(min = 240.dp, max = 280.dp).testTag("home_case_${caseItem.id}"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
              ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  CaseStatusChip(caseItem.status)
                  Text(
                    text = caseItem.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = caseItem.identifiedProblem,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }
      }

      // دسترسی سریع به شش درس پایه نهم
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "شش درس رسمی پایه نهم",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          OutlinedButton(
            onClick = onOpenSubjectsTab,
            modifier = Modifier.testTag("home_subjects_button"),
          ) {
            Text("فهرست کامل")
          }
        }
      }

      items(subjects.chunked(2)) { pair ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          pair.forEach { subject ->
            val progress = uiState.subjectProgress(subject)
            val accent = subjectAccentColor(subject.accentColorHex)
            Card(
              onClick = { onOpenSubject(subject.id) },
              modifier = Modifier.weight(1f).testTag("home_subject_${subject.id}"),
              shape = RoundedCornerShape(18.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
            ) {
              Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  SubjectHeaderIcon(subject.iconKey, subject.accentColorHex)
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = subject.title,
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = "${subject.chapters.size} فصل رسمی",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
                LinearProgressIndicator(
                  progress = { progress },
                  modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                  color = accent,
                )
                Text(
                  text = "تسلط: ${(progress * 100).roundToInt()}٪",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
          if (pair.size == 1) {
            Spacer(Modifier.weight(1f))
          }
        }
      }

      // مأموریت‌های روزانه مبتنی بر عملکرد واقعی
      item {
        Text(
          text = "مأموریت‌های امروز",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
      }

      items(uiState.dailyMissions, key = { it.id }) { mission ->
        val fraction =
          if (mission.targetProgress > 0) {
            (mission.currentProgress.toFloat() / mission.targetProgress).coerceIn(0f, 1f)
          } else 0f
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(
                  imageVector = if (mission.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.AutoAwesome,
                  contentDescription = null,
                  tint = if (mission.isCompleted) StatusSuccess else ClueGoldTertiary,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = mission.title,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.SemiBold,
                )
              }
              Surface(shape = RoundedCornerShape(8.dp), color = ClueGoldContainer) {
                Text(
                  text = "+${mission.xpReward} XP",
                  style = MaterialTheme.typography.labelSmall,
                  color = OliveDeep,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                )
              }
            }
            Text(
              text = mission.description,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            LinearProgressIndicator(
              progress = { fraction },
              modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
            )
            Text(
              text = "${mission.currentProgress} از ${mission.targetProgress}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun StatPill(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  text: String,
) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
      Text(text = text, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
    }
  }
}
