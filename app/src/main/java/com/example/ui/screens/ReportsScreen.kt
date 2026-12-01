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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.unit.dp
import com.example.domain.model.MasteryStatus
import com.example.domain.model.PracticeMode
import com.example.ui.components.CircularProgressRing
import com.example.ui.components.MasteryStatusChip
import com.example.ui.components.PerformanceTrendChart
import com.example.ui.components.subjectAccentColor
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.viewmodel.MainUiState
import kotlin.math.roundToInt

@Composable
fun ReportsScreen(
  uiState: MainUiState,
  onOpenTopic: (String, String, Int) -> Unit,
) {
  val subjects = uiState.curriculum?.subjects.orEmpty()
  val allTopics = uiState.curriculum?.allTopics.orEmpty()
  val independentAttempts =
    uiState.attempts.filter {
      it.mode == PracticeMode.INDEPENDENT || it.mode == PracticeMode.RE_EVALUATION
    }
  val trendPoints =
    independentAttempts.takeLast(12).map { if (it.isCorrect) 1f else 0.15f }

  val masteredTopics =
    allTopics.filter { uiState.masteryByTopicId[it.id]?.status == MasteryStatus.MASTERED }
  val weakTopics =
    allTopics.filter { uiState.masteryByTopicId[it.id]?.status == MasteryStatus.NEEDS_PRACTICE }
  val reviewTopics = uiState.reviewDueTopics

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Text(
          text = "گزارش تحلیلی پیشرفت",
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold,
        )
      }

      // شاخص‌های کلیدی عملکرد واقعی
      item {
        Card(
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
              progress = uiState.overallProgressFraction,
              label = "پیشرفت کلی",
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              val correctRate =
                if (uiState.attempts.isEmpty()) 0
                else (uiState.attempts.count { it.isCorrect } * 100f / uiState.attempts.size).roundToInt()
              Text("دقت کل پاسخ‌ها: $correctRate٪", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
              Text("کل پاسخ‌ها: ${uiState.attempts.size} (مستقل: ${independentAttempts.size})", style = MaterialTheme.typography.bodySmall)
              Text("مباحث مسلط: ${masteredTopics.size} | پرونده‌های حل‌شده: ${uiState.solvedCases.size}", style = MaterialTheme.typography.bodySmall)
            }
          }
        }
      }

      // نمودار روند دقت پاسخ‌های اخیر
      item {
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("روند پیشرفت در آزمون‌های مستقل اخیر", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            PerformanceTrendChart(points = trendPoints)
          }
        }
      }

      // پیشرفت به تفکیک شش درس
      item {
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("پیشرفت به تفکیک درس", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            subjects.forEach { subject ->
              val frac = uiState.subjectProgress(subject)
              val accent = subjectAccentColor(subject.accentColorHex)
              Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                  Text(subject.title, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                  Text("${(frac * 100).roundToInt()}٪", style = MaterialTheme.typography.labelSmall, color = accent)
                }
                LinearProgressIndicator(
                  progress = { frac },
                  modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                  color = accent,
                )
              }
            }
          }
        }
      }

      // الگوهای اشتباه پرتکرار
      item {
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("اشتباهات پرتکرار شناسایی‌شده", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            val top = uiState.topMisconceptions
            if (top.isEmpty()) {
              Text(
                text = "هنوز خطای پرتکراری در سیستم ثبت نشده است.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            } else {
              val maxCount = top.first().second.coerceAtLeast(1)
              top.forEach { (type, count) ->
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(type.labelFa, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("$count مورد", style = MaterialTheme.typography.labelSmall, color = StatusError)
                  }
                  LinearProgressIndicator(
                    progress = { count.toFloat() / maxCount },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                    color = StatusError,
                  )
                }
              }
            }
          }
        }
      }

      // نقاط قوت و مباحث نیازمند تمرین / مرور
      if (masteredTopics.isNotEmpty() || weakTopics.isNotEmpty() || reviewTopics.isNotEmpty()) {
        item {
          Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text("نقاط قوت و مباحث نیازمند تمرین", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
              masteredTopics.forEach { t ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                  Text("✓ ${t.title}", style = MaterialTheme.typography.bodySmall, color = StatusSuccess, modifier = Modifier.weight(1f))
                  MasteryStatusChip(MasteryStatus.MASTERED)
                }
              }
              weakTopics.forEach { t ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                  Text("• ${t.title}", style = MaterialTheme.typography.bodySmall, color = StatusError, modifier = Modifier.weight(1f))
                  OutlinedButton(
                    onClick = { onOpenTopic(t.subjectId, t.id, 7) },
                    modifier = Modifier.testTag("report_practice_${t.id}"),
                  ) { Text("تمرین") }
                }
              }
              reviewTopics.forEach { t ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                  Text("↻ ${t.title}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                  OutlinedButton(
                    onClick = { onOpenTopic(t.subjectId, t.id, 5) },
                    modifier = Modifier.testTag("report_review_${t.id}"),
                  ) { Text("مرور") }
                }
              }
            }
          }
        }
      }

      // تاریخچه آزمون‌های اخیر
      item {
        Text("تاریخچه پاسخ‌های اخیر", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
      }

      if (uiState.attempts.isEmpty()) {
        item {
          Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
            Text(
              text = "هنوز آزمونی ثبت نشده است. با پاسخ به نخستین آزمون، گزارش تحلیلی واقعی اینجا نمایش داده می‌شود.",
              style = MaterialTheme.typography.bodySmall,
              modifier = Modifier.fillMaxWidth().padding(14.dp),
            )
          }
        }
      } else {
        items(uiState.attempts.take(10), key = { "${it.id}_${it.timestamp}" }) { att ->
          val topicTitle = uiState.curriculum?.findTopic(att.topicId)?.title ?: att.topicId
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(12.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(topicTitle, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                Text(att.mode.labelFa, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
              Text(
                text = if (att.isCorrect) "صحیح" else (att.detectedMisconceptionType?.labelFa ?: "نادرست"),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (att.isCorrect) StatusSuccess else StatusError,
              )
            }
          }
        }
      }

      item { Spacer(Modifier.height(12.dp)) }
    }
  }
}
