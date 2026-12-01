package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.CaseStatus
import com.example.domain.model.MasteryStatus
import com.example.domain.model.Topic
import com.example.domain.model.TopicContentStatus
import com.example.ui.theme.ClueGoldContainer
import com.example.ui.theme.ClueGoldTertiary
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import kotlin.math.roundToInt

fun subjectIconFor(iconKey: String): ImageVector =
  when (iconKey) {
    "math" -> Icons.Rounded.Calculate
    "science" -> Icons.Rounded.Science
    "persian" -> Icons.Rounded.AutoStories
    "arabic" -> Icons.Rounded.Translate
    "english" -> Icons.Rounded.Translate
    "social" -> Icons.Rounded.Public
    else -> Icons.Rounded.AutoStories
  }

fun subjectAccentColor(accentColorHex: Long): Color = Color(accentColorHex)

@Composable
fun TopicContentStatusBadge(topic: Topic, modifier: Modifier = Modifier) {
  val (bg, fg, label) =
    when (topic.contentStatus) {
      TopicContentStatus.COMPLETE ->
        Triple(
          StatusSuccess.copy(alpha = 0.14f),
          StatusSuccess,
          "کامل (${topic.actualQuestionCount} از ${topic.targetQuestionCount} سؤال)",
        )
      TopicContentStatus.PARTIAL ->
        Triple(
          StatusWarning.copy(alpha = 0.14f),
          StatusWarning,
          "${topic.actualQuestionCount} از ${topic.targetQuestionCount} سؤال (در حال تکمیل)",
        )
      TopicContentStatus.SYLLABUS_ONLY ->
        Triple(
          MaterialTheme.colorScheme.surfaceVariant,
          MaterialTheme.colorScheme.onSurfaceVariant,
          "۰ از ${topic.targetQuestionCount} (نیازمند بسته محتوا)",
        )
    }

  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(8.dp),
    color = bg,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = fg,
      fontWeight = FontWeight.SemiBold,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun MasteryStatusChip(status: MasteryStatus, modifier: Modifier = Modifier) {
  val (bg, fg) =
    when (status) {
      MasteryStatus.MASTERED -> StatusSuccess.copy(alpha = 0.14f) to StatusSuccess
      MasteryStatus.LEARNING -> StatusInfo.copy(alpha = 0.14f) to StatusInfo
      MasteryStatus.NEEDS_PRACTICE -> StatusError.copy(alpha = 0.14f) to StatusError
      MasteryStatus.NEEDS_REVIEW -> ClueGoldContainer to ClueGoldTertiary
      MasteryStatus.NOT_STARTED ->
        MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }

  Surface(modifier = modifier, shape = RoundedCornerShape(8.dp), color = bg) {
    Text(
      text = status.labelFa,
      style = MaterialTheme.typography.labelSmall,
      color = fg,
      fontWeight = FontWeight.SemiBold,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun CaseStatusChip(status: CaseStatus, modifier: Modifier = Modifier) {
  val (bg, fg) =
    when (status) {
      CaseStatus.NEW -> StatusInfo.copy(alpha = 0.15f) to StatusInfo
      CaseStatus.INVESTIGATING -> ClueGoldContainer to ClueGoldTertiary
      CaseStatus.NEEDS_PRACTICE -> StatusError.copy(alpha = 0.15f) to StatusError
      CaseStatus.AWAITING_REEVALUATION -> StatusWarning.copy(alpha = 0.16f) to StatusWarning
      CaseStatus.SOLVED -> StatusSuccess.copy(alpha = 0.15f) to StatusSuccess
    }

  Surface(modifier = modifier, shape = RoundedCornerShape(8.dp), color = bg) {
    Text(
      text = status.labelFa,
      style = MaterialTheme.typography.labelSmall,
      color = fg,
      fontWeight = FontWeight.Bold,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun CircularProgressRing(
  progress: Float,
  label: String,
  modifier: Modifier = Modifier,
  ringColor: Color = MaterialTheme.colorScheme.primary,
) {
  val clamped = progress.coerceIn(0f, 1f)
  val trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
  Box(modifier = modifier.size(86.dp), contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.size(86.dp)) {
      val stroke = 8.dp.toPx()
      drawArc(
        color = trackColor,
        startAngle = 0f,
        sweepAngle = 360f,
        useCenter = false,
        style = Stroke(width = stroke, cap = StrokeCap.Round),
      )
      drawArc(
        color = ringColor,
        startAngle = -90f,
        sweepAngle = 360f * clamped,
        useCenter = false,
        style = Stroke(width = stroke, cap = StrokeCap.Round),
      )
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
        text = "${(clamped * 100).roundToInt()}٪",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
fun PerformanceTrendChart(
  points: List<Float>,
  modifier: Modifier = Modifier,
) {
  val lineColor = MaterialTheme.colorScheme.primary
  val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
  val fillColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)

  if (points.isEmpty()) {
    Box(
      modifier = modifier.fillMaxWidth().height(130.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = "هنوز داده‌ای از آزمون‌های مستقل ثبت نشده است.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    return
  }

  Column(modifier = modifier.fillMaxWidth()) {
    Canvas(modifier = Modifier.fillMaxWidth().height(130.dp).padding(vertical = 8.dp)) {
      val w = size.width
      val h = size.height
      // خطوط افقی راهنما (۰٪، ۵۰٪، ۱۰۰٪)
      listOf(0f, 0.5f, 1f).forEach { frac ->
        val y = h - frac * h
        drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.dp.toPx())
      }

      val stepX = if (points.size <= 1) w else w / (points.size - 1)
      val path = Path()
      val fillPath = Path()

      points.forEachIndexed { idx, value ->
        val x = if (points.size <= 1) w * 0.5f else idx * stepX
        val y = h - value.coerceIn(0f, 1f) * h
        if (idx == 0) {
          path.moveTo(x, y)
          fillPath.moveTo(x, h)
          fillPath.lineTo(x, y)
        } else {
          path.lineTo(x, y)
          fillPath.lineTo(x, y)
        }
        if (idx == points.lastIndex) {
          fillPath.lineTo(x, h)
          fillPath.close()
        }
      }

      if (points.size > 1) {
        drawPath(fillPath, color = fillColor)
        drawPath(path, color = lineColor, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
      }

      points.forEachIndexed { idx, value ->
        val x = if (points.size <= 1) w * 0.5f else idx * stepX
        val y = h - value.coerceIn(0f, 1f) * h
        drawCircle(color = Color.White, radius = 5.dp.toPx(), center = Offset(x, y))
        drawCircle(color = lineColor, radius = 3.5.dp.toPx(), center = Offset(x, y))
      }
    }
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text("شروع", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Text("روند دقت پاسخ‌های اخیر", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Text("اکنون", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}

@Composable
fun SubjectHeaderIcon(
  iconKey: String,
  accentColorHex: Long,
  modifier: Modifier = Modifier,
) {
  val accent = subjectAccentColor(accentColorHex)
  Surface(
    modifier = modifier.size(44.dp),
    shape = RoundedCornerShape(12.dp),
    color = accent.copy(alpha = 0.14f),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Icon(
        imageVector = subjectIconFor(iconKey),
        contentDescription = null,
        tint = accent,
        modifier = Modifier.size(24.dp),
      )
    }
  }
}
