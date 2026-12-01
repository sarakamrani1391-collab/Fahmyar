package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.model.DetectiveMood
import com.example.ui.theme.ClueGoldContainer
import com.example.ui.theme.ClueGoldTertiary
import com.example.ui.theme.OliveDeep
import com.example.ui.theme.OlivePrimary

/**
 * شخصیت اختصاصی و ثابت «کارآگاه یادگیری»:
 * با پالتوی سبز زیتونی، کلاه کارآگاهی و ذره‌بین برنجی، با تناسبات و ظاهر کاملاً یکسان در تمام حالات:
 * فکر کردن، کشف سرنخ، توضیح دادن، تعجب و موفقیت.
 */
@Composable
fun DetectiveMascot(
  mood: DetectiveMood,
  modifier: Modifier = Modifier,
  size: Dp = 84.dp,
) {
  val transition = rememberInfiniteTransition(label = "detective_pulse")
  val glowAlpha by
    transition.animateFloat(
      initialValue = 0.45f,
      targetValue = 0.95f,
      animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
      label = "glow_alpha",
    )

  val coatColor = Color(0xFF4B5E2A)
  val coatShadow = Color(0xFF38471E)
  val hatColor = Color(0xFF5A6F34)
  val hatBand = Color(0xFF2A3516)
  val skinColor = Color(0xFFF4C8A6)
  val hairColor = Color(0xFF282623)
  val brassColor = Color(0xFFC9972C)
  val lensColor = Color(0xFFDDF1F4)

  Box(
    modifier =
      modifier
        .size(size)
        .clip(CircleShape)
        .background(MaterialTheme.colorScheme.secondaryContainer)
        .semantics { contentDescription = "شخصیت کارآگاه یادگیری: ${mood.labelFa}" },
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.size(size * 0.92f)) {
      val w = this.size.width
      val h = this.size.height

      // هاله پس‌زمینه متناسب با حالت کارآگاه
      val haloColor =
        when (mood) {
          DetectiveMood.CLUE_DISCOVERED -> ClueGoldTertiary.copy(alpha = glowAlpha * 0.28f)
          DetectiveMood.SUCCESS -> Color(0xFF2E7D32).copy(alpha = 0.22f)
          DetectiveMood.SURPRISED -> Color(0xFFD97706).copy(alpha = 0.22f)
          DetectiveMood.THINKING -> Color(0xFF3B82F6).copy(alpha = 0.14f)
          DetectiveMood.EXPLAINING -> OlivePrimary.copy(alpha = 0.12f)
        }
      drawCircle(color = haloColor, radius = w * 0.47f, center = Offset(w * 0.5f, h * 0.52f))

      // پالتوی سبز زیتونی (شانه و یقه)
      val coatPath =
        Path().apply {
          moveTo(w * 0.18f, h * 0.98f)
          quadraticTo(w * 0.22f, h * 0.67f, w * 0.39f, h * 0.65f)
          lineTo(w * 0.61f, h * 0.65f)
          quadraticTo(w * 0.78f, h * 0.67f, w * 0.82f, h * 0.98f)
          close()
        }
      drawPath(path = coatPath, color = coatColor)

      // یقه پالتو و پیراهن
      drawLine(
        color = coatShadow,
        start = Offset(w * 0.5f, h * 0.66f),
        end = Offset(w * 0.5f, h * 0.96f),
        strokeWidth = w * 0.025f,
      )
      val lapelLeft =
        Path().apply {
          moveTo(w * 0.39f, h * 0.65f)
          lineTo(w * 0.49f, h * 0.78f)
          lineTo(w * 0.35f, h * 0.77f)
          close()
        }
      val lapelRight =
        Path().apply {
          moveTo(w * 0.61f, h * 0.65f)
          lineTo(w * 0.51f, h * 0.78f)
          lineTo(w * 0.65f, h * 0.77f)
          close()
        }
      drawPath(lapelLeft, coatShadow)
      drawPath(lapelRight, coatShadow)

      // گردن و صورت
      drawRoundRect(
        color = skinColor,
        topLeft = Offset(w * 0.44f, h * 0.56f),
        size = Size(w * 0.12f, h * 0.12f),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
      )
      drawOval(
        color = skinColor,
        topLeft = Offset(w * 0.33f, h * 0.30f),
        size = Size(w * 0.34f, h * 0.31f),
      )

      // موهای تیره ثابت زیر کلاه
      drawArc(
        color = hairColor,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(w * 0.32f, h * 0.27f),
        size = Size(w * 0.36f, h * 0.16f),
      )

      // کلاه کارآگاهی سبز زیتونی
      drawOval(
        color = hatColor,
        topLeft = Offset(w * 0.21f, h * 0.27f),
        size = Size(w * 0.58f, h * 0.09f),
      )
      val crownPath =
        Path().apply {
          moveTo(w * 0.31f, h * 0.31f)
          lineTo(w * 0.36f, h * 0.14f)
          quadraticTo(w * 0.50f, h * 0.11f, w * 0.64f, h * 0.14f)
          lineTo(w * 0.69f, h * 0.31f)
          close()
        }
      drawPath(crownPath, hatColor)
      drawRect(
        color = hatBand,
        topLeft = Offset(w * 0.315f, h * 0.26f),
        size = Size(w * 0.37f, h * 0.04f),
      )

      // چشم‌ها و ابروها بر اساس حالت
      val leftEye = Offset(w * 0.43f, h * 0.45f)
      val rightEye = Offset(w * 0.57f, h * 0.45f)
      val eyeRadius = if (mood == DetectiveMood.SURPRISED) w * 0.028f else w * 0.022f
      drawCircle(color = Color(0xFF1F1D1B), radius = eyeRadius, center = leftEye)
      drawCircle(color = Color(0xFF1F1D1B), radius = eyeRadius, center = rightEye)

      val browLift =
        when (mood) {
          DetectiveMood.SURPRISED, DetectiveMood.CLUE_DISCOVERED -> -h * 0.02f
          DetectiveMood.THINKING -> -h * 0.008f
          else -> 0f
        }
      drawLine(
        color = hairColor,
        start = Offset(w * 0.39f, h * 0.405f + browLift),
        end = Offset(w * 0.46f, h * 0.398f + browLift),
        strokeWidth = w * 0.02f,
        cap = StrokeCap.Round,
      )
      drawLine(
        color = hairColor,
        start = Offset(w * 0.54f, h * 0.398f + (if (mood == DetectiveMood.THINKING) 0f else browLift)),
        end = Offset(w * 0.61f, h * 0.405f + (if (mood == DetectiveMood.THINKING) 0f else browLift)),
        strokeWidth = w * 0.02f,
        cap = StrokeCap.Round,
      )

      // دهان متناسب با حالت چهره
      when (mood) {
        DetectiveMood.SUCCESS, DetectiveMood.EXPLAINING -> {
          drawArc(
            color = Color(0xFF7B3F28),
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(w * 0.44f, h * 0.49f),
            size = Size(w * 0.12f, h * 0.065f),
            style = Stroke(width = w * 0.02f, cap = StrokeCap.Round),
          )
        }
        DetectiveMood.SURPRISED -> {
          drawCircle(
            color = Color(0xFF7B3F28),
            radius = w * 0.026f,
            center = Offset(w * 0.50f, h * 0.535f),
          )
        }
        DetectiveMood.CLUE_DISCOVERED -> {
          drawArc(
            color = Color(0xFF7B3F28),
            startAngle = 10f,
            sweepAngle = 160f,
            useCenter = false,
            topLeft = Offset(w * 0.44f, h * 0.495f),
            size = Size(w * 0.12f, h * 0.06f),
            style = Stroke(width = w * 0.02f, cap = StrokeCap.Round),
          )
        }
        DetectiveMood.THINKING -> {
          drawLine(
            color = Color(0xFF7B3F28),
            start = Offset(w * 0.46f, h * 0.53f),
            end = Offset(w * 0.54f, h * 0.525f),
            strokeWidth = w * 0.02f,
            cap = StrokeCap.Round,
          )
        }
      }

      // ذره‌بین همیشگی کارآگاه
      val glassCenter =
        when (mood) {
          DetectiveMood.CLUE_DISCOVERED -> Offset(w * 0.72f, h * 0.50f)
          DetectiveMood.THINKING -> Offset(w * 0.74f, h * 0.62f)
          else -> Offset(w * 0.75f, h * 0.60f)
        }
      drawLine(
        color = Color(0xFF6B4226),
        start = Offset(glassCenter.x + w * 0.06f, glassCenter.y + h * 0.06f),
        end = Offset(glassCenter.x + w * 0.14f, glassCenter.y + h * 0.16f),
        strokeWidth = w * 0.042f,
        cap = StrokeCap.Round,
      )
      drawCircle(color = lensColor, radius = w * 0.095f, center = glassCenter)
      drawCircle(
        color = brassColor,
        radius = w * 0.095f,
        center = glassCenter,
        style = Stroke(width = w * 0.03f),
      )

      // نشانگر بصری حالت (سرنخ طلایی، علامت سوال/فکر، ستاره موفقیت)
      when (mood) {
        DetectiveMood.CLUE_DISCOVERED -> {
          drawCircle(
            color = ClueGoldTertiary.copy(alpha = glowAlpha),
            radius = w * 0.045f,
            center = glassCenter,
          )
        }
        DetectiveMood.THINKING -> {
          drawCircle(color = Color(0xFF4B5E2A), radius = w * 0.022f, center = Offset(w * 0.19f, h * 0.34f))
          drawCircle(color = Color(0xFF4B5E2A), radius = w * 0.03f, center = Offset(w * 0.14f, h * 0.25f))
        }
        DetectiveMood.SUCCESS -> {
          drawCircle(color = ClueGoldTertiary, radius = w * 0.032f, center = Offset(w * 0.21f, h * 0.24f))
          drawCircle(color = ClueGoldTertiary, radius = w * 0.025f, center = Offset(w * 0.80f, h * 0.24f))
        }
        DetectiveMood.SURPRISED -> {
          drawLine(
            color = ClueGoldTertiary,
            start = Offset(w * 0.19f, h * 0.18f),
            end = Offset(w * 0.19f, h * 0.28f),
            strokeWidth = w * 0.028f,
            cap = StrokeCap.Round,
          )
          drawCircle(color = ClueGoldTertiary, radius = w * 0.016f, center = Offset(w * 0.19f, h * 0.33f))
        }
        DetectiveMood.EXPLAINING -> Unit
      }
    }
  }
}

@Composable
fun DetectiveDialogCard(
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
    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      DetectiveMascot(mood = mood, size = 72.dp)
      Column(modifier = Modifier.weight(1f)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Surface(
            color = ClueGoldContainer,
            shape = RoundedCornerShape(8.dp),
          ) {
            Text(
              text = mood.labelFa,
              style = MaterialTheme.typography.labelSmall,
              color = OliveDeep,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )
          }
          Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        Spacer(Modifier.height(4.dp))
        Text(
          text = message,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (actionLabel != null && onAction != null) {
          Spacer(Modifier.height(8.dp))
          Surface(
            onClick = onAction,
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.primary,
          ) {
            Text(
              text = actionLabel,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            )
          }
        }
      }
    }
  }
}
