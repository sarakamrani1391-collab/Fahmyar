package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.CaseRoomStatus
import com.example.domain.model.ConfidenceOutcomeCell
import com.example.domain.model.CrimeSceneDifficulty
import com.example.domain.model.TopicMasteryStatus
import com.example.ui.theme.AppTheme
import kotlin.math.roundToInt

@Composable
fun CaseRoomStatusChip(
  status: CaseRoomStatus,
  modifier: Modifier = Modifier,
) {
  val scheme = MaterialTheme.colorScheme
  val semantic = AppTheme.semanticColors
  val (bg, fg) =
    when (status) {
      CaseRoomStatus.NEW -> semantic.infoContainer to semantic.onInfoContainer
      CaseRoomStatus.INVESTIGATING -> scheme.tertiaryContainer to scheme.onTertiaryContainer
      CaseRoomStatus.NEEDS_PRACTICE -> scheme.errorContainer to scheme.onErrorContainer
      CaseRoomStatus.AWAITING_REEVALUATION -> semantic.warningContainer to semantic.onWarningContainer
      CaseRoomStatus.SOLVED -> semantic.successContainer to semantic.onSuccessContainer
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
fun TopicMasteryChip(
  status: TopicMasteryStatus,
  modifier: Modifier = Modifier,
) {
  val scheme = MaterialTheme.colorScheme
  val semantic = AppTheme.semanticColors
  val (bg, fg) =
    when (status) {
      TopicMasteryStatus.MASTERED -> semantic.successContainer to semantic.onSuccessContainer
      TopicMasteryStatus.LEARNING -> semantic.infoContainer to semantic.onInfoContainer
      TopicMasteryStatus.NEEDS_PRACTICE -> scheme.errorContainer to scheme.onErrorContainer
      TopicMasteryStatus.NEEDS_REVIEW -> scheme.tertiaryContainer to scheme.onTertiaryContainer
      TopicMasteryStatus.NOT_STARTED -> scheme.surfaceVariant to scheme.onSurfaceVariant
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
fun DifficultyTierBadge(
  tier: CrimeSceneDifficulty,
  modifier: Modifier = Modifier,
) {
  val scheme = MaterialTheme.colorScheme
  val semantic = AppTheme.semanticColors
  val (bg, fg) =
    when (tier) {
      CrimeSceneDifficulty.SIMPLE_COMPUTATIONAL ->
        semantic.successContainer to semantic.onSuccessContainer
      CrimeSceneDifficulty.SIGN_OR_PRIORITY ->
        semantic.infoContainer to semantic.onInfoContainer
      CrimeSceneDifficulty.CONCEPTUAL_MISCONCEPTION ->
        semantic.warningContainer to semantic.onWarningContainer
      CrimeSceneDifficulty.DOUBLE_ERROR ->
        scheme.errorContainer to scheme.onErrorContainer
    }

  Surface(modifier = modifier, shape = RoundedCornerShape(8.dp), color = bg) {
    Text(
      text = "سطح ${tier.tierOrder}: ${tier.labelFa}",
      style = MaterialTheme.typography.labelSmall,
      color = fg,
      fontWeight = FontWeight.SemiBold,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun ConfidenceOutcomeBanner(
  cell: ConfidenceOutcomeCell,
  modifier: Modifier = Modifier,
) {
  val scheme = MaterialTheme.colorScheme
  val semantic = AppTheme.semanticColors
  val (bg, borderColor, titleColor) =
    when (cell) {
      ConfidenceOutcomeCell.CERTAIN_CORRECT ->
        Triple(semantic.successContainer, semantic.success.copy(alpha = 0.55f), semantic.onSuccessContainer)
      ConfidenceOutcomeCell.HESITANT_CORRECT ->
        Triple(semantic.infoContainer, semantic.info.copy(alpha = 0.55f), semantic.onInfoContainer)
      ConfidenceOutcomeCell.GUESSING_CORRECT ->
        Triple(scheme.tertiaryContainer, scheme.tertiary.copy(alpha = 0.55f), scheme.onTertiaryContainer)
      ConfidenceOutcomeCell.CERTAIN_WRONG ->
        Triple(scheme.errorContainer, scheme.error.copy(alpha = 0.6f), scheme.onErrorContainer)
      ConfidenceOutcomeCell.HESITANT_WRONG ->
        Triple(semantic.warningContainer, semantic.warning.copy(alpha = 0.55f), semantic.onWarningContainer)
      ConfidenceOutcomeCell.GUESSING_WRONG ->
        Triple(scheme.surfaceVariant, scheme.outline, scheme.onSurfaceVariant)
    }

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(14.dp),
    color = bg,
    border = BorderStroke(1.dp, borderColor),
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        text = "ماتریس اطمینان (۳×۲): ${cell.labelFa}",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = titleColor,
      )
      Text(
        text = cell.descriptionFa,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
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
  val trackColor = AppTheme.semanticColors.chartGridLine
  val ringSize = 98.dp
  Box(modifier = modifier.size(ringSize), contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.size(ringSize)) {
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
    Column(
      modifier = Modifier.padding(horizontal = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = "${(clamped * 100).roundToInt()}٪",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        textAlign = TextAlign.Center,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
      )
    }
  }
}

@Composable
fun StatPill(
  icon: ImageVector,
  text: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(10.dp),
    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        modifier = Modifier.size(16.dp),
        tint = MaterialTheme.colorScheme.primary,
      )
      Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
