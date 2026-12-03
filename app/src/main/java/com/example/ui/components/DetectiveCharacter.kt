package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.model.DetectiveMood

@Composable
fun DetectiveAvatarSlot(
  mood: DetectiveMood,
  modifier: Modifier = Modifier,
  size: Dp = 72.dp,
) {
  val (containerColor, contentColor, icon) = moodVisuals(mood)

  Surface(
    modifier =
      modifier
        .size(size)
        .semantics {
          contentDescription = "جایگاه تصویر کارآگاه در حالت ${mood.labelFa}"
        },
    shape = CircleShape,
    color = containerColor,
    border = BorderStroke(1.5.dp, contentColor.copy(alpha = 0.45f)),
  ) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      Column(
        modifier = Modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = contentColor,
          modifier = Modifier.size(size * 0.38f),
        )
        Text(
          text = "کارآگاه",
          style = MaterialTheme.typography.labelSmall,
          color = contentColor,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun moodVisuals(
  mood: DetectiveMood,
): Triple<Color, Color, ImageVector> {
  val scheme = MaterialTheme.colorScheme
  return when (mood) {
    DetectiveMood.THINKING ->
      Triple(scheme.secondaryContainer, scheme.onSecondaryContainer, Icons.Rounded.Psychology)
    DetectiveMood.CLUE ->
      Triple(scheme.tertiaryContainer, scheme.onTertiaryContainer, Icons.Rounded.Search)
    DetectiveMood.EXPLAINING ->
      Triple(scheme.primaryContainer, scheme.onPrimaryContainer, Icons.Rounded.Lightbulb)
    DetectiveMood.SURPRISED ->
      Triple(scheme.errorContainer, scheme.onErrorContainer, Icons.Rounded.ErrorOutline)
    DetectiveMood.CONVINCED ->
      Triple(scheme.primaryContainer, scheme.primary, Icons.Rounded.CheckCircle)
    DetectiveMood.ENCOURAGING ->
      Triple(scheme.tertiaryContainer, scheme.tertiary, Icons.Rounded.AutoAwesome)
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetectivePromptCard(
  mood: DetectiveMood,
  title: String,
  message: String,
  modifier: Modifier = Modifier,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      DetectiveAvatarSlot(mood = mood, size = 68.dp)
      Column(modifier = Modifier.weight(1f)) {
        FlowRow(
          verticalArrangement = Arrangement.spacedBy(6.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(
            color = MaterialTheme.colorScheme.tertiaryContainer,
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.align(Alignment.CenterVertically),
          ) {
            Text(
              text = mood.labelFa,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onTertiaryContainer,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
          Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.align(Alignment.CenterVertically),
          )
        }
        Spacer(Modifier.height(6.dp))
        Text(
          text = message,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (actionLabel != null && onAction != null) {
          Spacer(Modifier.height(10.dp))
          Button(
            onClick = onAction,
            shape = RoundedCornerShape(12.dp),
          ) {
            Text(text = actionLabel)
          }
        }
      }
    }
  }
}
