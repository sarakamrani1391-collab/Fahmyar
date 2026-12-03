package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.domain.model.EscapeInteractiveObject
import com.example.domain.model.EscapeObjectKind
import com.example.domain.model.EscapeRoomVisualTheme
import com.example.ui.theme.AppTheme

internal fun DrawScope.drawIsoPrism(
  center: Offset,
  halfW: Float,
  halfH: Float,
  height: Float,
  topColor: Color,
  leftColor: Color,
  rightColor: Color,
  strokeColor: Color,
) {
  drawOval(
    color = Color.Black.copy(alpha = 0.22f),
    topLeft = Offset(center.x - halfW * 1.05f, center.y - halfH * 0.45f),
    size = Size(halfW * 2.1f, halfH * 1.4f),
  )

  val topA = Offset(center.x, center.y - height - halfH)
  val topB = Offset(center.x + halfW, center.y - height)
  val topC = Offset(center.x, center.y - height + halfH)
  val topD = Offset(center.x - halfW, center.y - height)

  val botB = Offset(center.x + halfW, center.y)
  val botC = Offset(center.x, center.y + halfH)
  val botD = Offset(center.x - halfW, center.y)

  val leftFace =
    Path().apply {
      moveTo(topD.x, topD.y)
      lineTo(topC.x, topC.y)
      lineTo(botC.x, botC.y)
      lineTo(botD.x, botD.y)
      close()
    }
  drawPath(leftFace, leftColor)

  val rightFace =
    Path().apply {
      moveTo(topC.x, topC.y)
      lineTo(topB.x, topB.y)
      lineTo(botB.x, botB.y)
      lineTo(botC.x, botC.y)
      close()
    }
  drawPath(rightFace, rightColor)

  val topFace =
    Path().apply {
      moveTo(topA.x, topA.y)
      lineTo(topB.x, topB.y)
      lineTo(topC.x, topC.y)
      lineTo(topD.x, topD.y)
      close()
    }
  drawPath(topFace, topColor)
  drawPath(topFace, strokeColor, style = Stroke(width = 1.6f))
}

internal fun DrawScope.drawThemeEnvironmentBackdrop(
  visualTheme: EscapeRoomVisualTheme,
  isoToScreen: (Float, Float, Float) -> Offset,
  wallHeight: Float,
  primary: Color,
  secondary: Color,
  tertiary: Color,
  outline: Color,
) {
  val accent = primary.copy(alpha = 0.42f)
  val subAccent = tertiary.copy(alpha = 0.45f)
  when (visualTheme) {
    EscapeRoomVisualTheme.ARCHIVES_SETS -> Unit

    EscapeRoomVisualTheme.MEASUREMENT_LAB -> {
      // خط‌کش و محور اعداد روی کف تالار
      val pStart = isoToScreen(0.14f, 0.50f, 0f)
      val pEnd = isoToScreen(0.86f, 0.50f, 0f)
      drawLine(primary.copy(alpha = 0.55f), pStart, pEnd, strokeWidth = 3f, cap = StrokeCap.Round)
      for (i in 1..6) {
        val t = 0.14f + i * 0.105f
        val pt = isoToScreen(t, 0.50f, 0f)
        drawCircle(tertiary.copy(alpha = 0.7f), radius = 3.5f, center = pt)
      }
      // قاب تابلوی اندازه روی دیوار چپ
      val w1 = isoToScreen(0f, 0.25f, 0f)
      val w2 = isoToScreen(0f, 0.75f, 0f)
      drawLine(subAccent, Offset(w1.x, w1.y - wallHeight * 0.48f), Offset(w2.x, w2.y - wallHeight * 0.48f), strokeWidth = 4f)
    }

    EscapeRoomVisualTheme.GEOMETRY_COURT -> {
      // ستون‌های دادگاه و دایره‌ی هندسی کف
      val centerPt = isoToScreen(0.52f, 0.52f, 0f)
      drawOval(
        color = tertiary.copy(alpha = 0.26f),
        topLeft = Offset(centerPt.x - 42f, centerPt.y - 22f),
        size = Size(84f, 44f),
        style = Stroke(width = 2.4f),
      )
      val t1 = isoToScreen(0.38f, 0.64f, 0f)
      val t2 = isoToScreen(0.68f, 0.62f, 0f)
      val t3 = isoToScreen(0.50f, 0.36f, 0f)
      val tri = Path().apply {
        moveTo(t1.x, t1.y)
        lineTo(t2.x, t2.y)
        lineTo(t3.x, t3.y)
        close()
      }
      drawPath(tri, primary.copy(alpha = 0.38f), style = Stroke(width = 2.2f))
    }

    EscapeRoomVisualTheme.POWERS_TEMPLE -> {
      // هاله‌های پلکانی معبد توان
      for (step in 1..3) {
        val m = 0.18f + step * 0.08f
        val a = isoToScreen(m, m, 0f)
        val b = isoToScreen(1f - m, m, 0f)
        val c = isoToScreen(1f - m, 1f - m, 0f)
        val d = isoToScreen(m, 1f - m, 0f)
        val ring = Path().apply {
          moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(d.x, d.y); close()
        }
        drawPath(ring, tertiary.copy(alpha = 0.28f), style = Stroke(width = 2f))
      }
    }

    EscapeRoomVisualTheme.ALGEBRA_FACTORY -> {
      // نوار نقاله صنعتی روی کف کارخانه
      val beltA = isoToScreen(0.18f, 0.44f, 0f)
      val beltB = isoToScreen(0.84f, 0.44f, 0f)
      val beltC = isoToScreen(0.84f, 0.60f, 0f)
      val beltD = isoToScreen(0.18f, 0.60f, 0f)
      val belt = Path().apply {
        moveTo(beltA.x, beltA.y); lineTo(beltB.x, beltB.y); lineTo(beltC.x, beltC.y); lineTo(beltD.x, beltD.y); close()
      }
      drawPath(belt, secondary.copy(alpha = 0.22f))
      drawPath(belt, outline.copy(alpha = 0.6f), style = Stroke(width = 2f))
    }

    EscapeRoomVisualTheme.EQUATIONS_CITY -> {
      // محورهای متعامد مختصات روی کف ایستگاه قطار
      drawLine(primary.copy(alpha = 0.65f), isoToScreen(0.08f, 0.50f, 0f), isoToScreen(0.92f, 0.50f, 0f), strokeWidth = 3f)
      drawLine(tertiary.copy(alpha = 0.65f), isoToScreen(0.50f, 0.08f, 0f), isoToScreen(0.50f, 0.92f, 0f), strokeWidth = 3f)
      // ریل متقاطع خط
      drawLine(
        secondary.copy(alpha = 0.55f),
        isoToScreen(0.15f, 0.85f, 0f),
        isoToScreen(0.85f, 0.15f, 0f),
        strokeWidth = 2.5f,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 7f), 0f),
      )
    }

    EscapeRoomVisualTheme.RATIONAL_BANK -> {
      // خط لوله فشار کسرها در بانک
      drawLine(accent, isoToScreen(0.15f, 0.28f, 0f), isoToScreen(0.85f, 0.28f, 0f), strokeWidth = 5f, cap = StrokeCap.Round)
      drawLine(subAccent, isoToScreen(0.28f, 0.28f, 0f), isoToScreen(0.28f, 0.82f, 0f), strokeWidth = 4f, cap = StrokeCap.Round)
    }

    EscapeRoomVisualTheme.SOLIDS_ISLAND -> {
      // امواج آب پیرامون سکوی جزیره
      val ringPt = isoToScreen(0.5f, 0.5f, 0f)
      drawOval(
        color = primary.copy(alpha = 0.22f),
        topLeft = Offset(ringPt.x - 135f, ringPt.y - 68f),
        size = Size(270f, 136f),
        style = Stroke(width = 2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)),
      )
    }
  }
}

internal fun DrawScope.drawIsometricObjectByKind(
  obj: EscapeInteractiveObject,
  base: Offset,
  isUnlocked: Boolean,
  isSolved: Boolean,
  isInspected: Boolean,
  pulse: Float,
  primary: Color,
  primaryContainer: Color,
  secondary: Color,
  tertiary: Color,
  tertiaryContainer: Color,
  success: Color,
  error: Color,
  outline: Color,
  isDark: Boolean,
) {
  val glowColor =
    when {
      isSolved -> success
      !isUnlocked -> error.copy(alpha = 0.45f)
      else -> tertiary
    }

  if (isUnlocked && !isSolved && !isInspected) {
    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(glowColor.copy(alpha = 0.25f + pulse * 0.22f), Color.Transparent),
          center = Offset(base.x, base.y - 16f),
          radius = 38f,
        ),
      radius = 38f,
      center = Offset(base.x, base.y - 16f),
    )
  }

  when (obj.kind) {
    EscapeObjectKind.CLUE_BOARD -> {
      drawIsoPrism(base, 20f, 11f, 28f, tertiaryContainer, tertiary.copy(0.85f), tertiary.copy(0.65f), outline)
      drawCircle(if (isInspected) success else primary, 4.5f, Offset(base.x - 4f, base.y - 20f))
    }

    EscapeObjectKind.DESK_LEDGER,
    EscapeObjectKind.CODE_MACHINE -> {
      drawIsoPrism(
        base, 24f, 13f, if (obj.kind == EscapeObjectKind.CODE_MACHINE) 26f else 20f,
        if (isSolved) success.copy(0.45f) else primaryContainer, primary.copy(0.82f), secondary.copy(0.72f), outline,
      )
    }

    EscapeObjectKind.BOOKSHELF_LOCK -> {
      drawIsoPrism(base, 22f, 12f, 46f, secondary.copy(if (isDark) 0.75f else 0.60f), secondary.copy(0.9f), primary.copy(0.7f), outline)
      for (tier in 1..3) {
        val y = base.y - tier * 11f
        drawLine(tertiaryContainer.copy(0.8f), Offset(base.x - 17f, y - 5f), Offset(base.x - 2f, y + 3f), 2.2f)
      }
    }

    EscapeObjectKind.CIPHER_CHEST,
    EscapeObjectKind.TREASURE_RELIQUARY -> {
      val lidLift = if (isSolved) 9f else 0f
      drawIsoPrism(base, 22f, 12f, 18f, tertiary.copy(0.85f), tertiary.copy(0.92f), secondary.copy(0.85f), outline)
      drawIsoPrism(Offset(base.x, base.y - 18f - lidLift), 21f, 11f, 8f, tertiaryContainer, tertiary.copy(0.78f), tertiary.copy(0.62f), if (isSolved) success else outline)
    }

    EscapeObjectKind.VENN_PROJECTOR -> {
      drawIsoPrism(base, 22f, 12f, 24f, primaryContainer, primary.copy(0.8f), secondary.copy(0.7f), outline)
      val cy = base.y - 42f - pulse * 2f
      drawCircle(primary.copy(0.55f), 11f, Offset(base.x - 7f, cy), style = Stroke(2.2f))
      drawCircle(tertiary.copy(0.55f), 11f, Offset(base.x + 7f, cy), style = Stroke(2.2f))
      drawCircle(success.copy(0.55f), 11f, Offset(base.x, cy - 9f), style = Stroke(2.2f))
    }

    EscapeObjectKind.NUMBER_LINE_CONSOLE -> {
      drawIsoPrism(base, 25f, 12f, 22f, primaryContainer, primary.copy(0.82f), secondary.copy(0.68f), outline)
      drawLine(tertiary, Offset(base.x - 16f, base.y - 26f), Offset(base.x + 16f, base.y - 26f), 3f, StrokeCap.Round)
      drawCircle(if (isSolved) success else primary, 4f, Offset(base.x + 4f, base.y - 26f))
    }

    EscapeObjectKind.SCALE_BALANCE -> {
      drawIsoPrism(base, 18f, 10f, 14f, secondary.copy(0.5f), secondary.copy(0.8f), primary.copy(0.7f), outline)
      drawLine(outline, Offset(base.x, base.y - 14f), Offset(base.x, base.y - 36f), 3f)
      drawLine(tertiary, Offset(base.x - 16f, base.y - 34f), Offset(base.x + 16f, base.y - 34f), 2.5f)
      drawCircle(primary.copy(0.8f), 5f, Offset(base.x - 16f, base.y - 27f))
      drawCircle(tertiary.copy(0.8f), 5f, Offset(base.x + 16f, base.y - 27f))
    }

    EscapeObjectKind.GEOMETRY_BENCH -> {
      drawIsoPrism(base, 24f, 13f, 22f, tertiaryContainer, primary.copy(0.75f), secondary.copy(0.65f), outline)
      val tri = Path().apply {
        moveTo(base.x - 10f, base.y - 26f)
        lineTo(base.x + 10f, base.y - 26f)
        lineTo(base.x, base.y - 44f - pulse * 2f)
        close()
      }
      drawPath(tri, (if (isSolved) success else tertiary).copy(alpha = 0.72f))
      drawPath(tri, outline, style = Stroke(1.8f))
    }

    EscapeObjectKind.POWER_CORE -> {
      drawIsoPrism(base, 20f, 11f, 20f, primaryContainer, primary.copy(0.85f), secondary.copy(0.75f), outline)
      val cy = base.y - 38f - pulse * 3f
      val crystal = Path().apply {
        moveTo(base.x, cy - 14f)
        lineTo(base.x + 10f, cy)
        lineTo(base.x, cy + 12f)
        lineTo(base.x - 10f, cy)
        close()
      }
      drawPath(crystal, (if (isSolved) success else tertiary).copy(0.85f))
      drawPath(crystal, outline, style = Stroke(1.6f))
    }

    EscapeObjectKind.CONVEYOR_PRESS -> {
      drawIsoPrism(base, 26f, 13f, 24f, secondary.copy(0.55f), secondary.copy(0.85f), primary.copy(0.72f), outline)
      drawIsoPrism(Offset(base.x, base.y - 24f), 14f, 8f, 14f, tertiaryContainer, tertiary.copy(0.8f), primary.copy(0.6f), outline)
    }

    EscapeObjectKind.COORDINATE_TERMINAL -> {
      drawIsoPrism(base, 22f, 12f, 34f, primaryContainer, primary.copy(0.86f), secondary.copy(0.72f), outline)
      drawLine(tertiary, Offset(base.x - 10f, base.y - 26f), Offset(base.x + 10f, base.y - 40f), 2.5f, StrokeCap.Round)
      drawCircle(if (isSolved) success else primary, 3.5f, Offset(base.x, base.y - 33f))
    }

    EscapeObjectKind.PIPE_VALVE -> {
      drawIsoPrism(base, 20f, 11f, 24f, secondary.copy(0.6f), primary.copy(0.82f), secondary.copy(0.75f), outline)
      val vc = Offset(base.x, base.y - 34f)
      drawCircle(if (isSolved) success else tertiary, 10f, vc, style = Stroke(3.2f))
      drawLine(outline, Offset(vc.x - 8f, vc.y), Offset(vc.x + 8f, vc.y), 2.2f)
      drawLine(outline, Offset(vc.x, vc.y - 8f), Offset(vc.x, vc.y + 8f), 2.2f)
    }

    EscapeObjectKind.SOLID_PEDESTAL -> {
      drawIsoPrism(base, 21f, 11f, 20f, primaryContainer, primary.copy(0.78f), secondary.copy(0.68f), outline)
      drawCircle((if (isSolved) success else tertiary).copy(alpha = 0.85f), 12f, Offset(base.x, base.y - 36f - pulse * 2f))
      drawCircle(outline, 12f, Offset(base.x, base.y - 36f - pulse * 2f), style = Stroke(1.6f))
    }

    EscapeObjectKind.ZONE_DOOR,
    EscapeObjectKind.EXIT_GATE -> {
      val isExit = obj.kind == EscapeObjectKind.EXIT_GATE
      val portalColor =
        when {
          isSolved -> success
          isUnlocked -> if (isExit) tertiary else primary
          else -> error
        }
      drawIsoPrism(base, if (isExit) 24f else 19f, 11f, if (isExit) 54f else 46f, portalColor.copy(0.45f), portalColor.copy(0.78f), portalColor.copy(0.62f), outline)
      drawCircle(portalColor.copy(alpha = if (isUnlocked) 0.55f + pulse * 0.25f else 0.3f), if (isExit) 14f else 10f, Offset(base.x, base.y - (if (isExit) 28f else 22f)))
    }

    EscapeObjectKind.DETECTIVE_STAND -> Unit
  }
}

@Composable
fun EscapeRoomChapterBadgeArt(
  visualTheme: EscapeRoomVisualTheme,
  isCompleted: Boolean,
  modifier: Modifier = Modifier,
) {
  val scheme = MaterialTheme.colorScheme
  val semantic = AppTheme.semanticColors
  val accent = if (isCompleted) semantic.success else scheme.primary

  Box(
    modifier =
      modifier
        .size(64.dp)
        .clip(RoundedCornerShape(16.dp))
        .background(
          if (isCompleted) semantic.successContainer.copy(alpha = 0.65f)
          else scheme.primaryContainer.copy(alpha = 0.6f)
        ),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize().padding(9.dp)) {
      val cx = size.width * 0.5f
      val cy = size.height * 0.5f
      val r = size.minDimension * 0.38f

      when (visualTheme) {
        EscapeRoomVisualTheme.ARCHIVES_SETS -> {
          drawCircle(accent.copy(alpha = 0.3f), r * 0.72f, Offset(cx - r * 0.35f, cy))
          drawCircle(scheme.tertiary.copy(alpha = 0.3f), r * 0.72f, Offset(cx + r * 0.35f, cy))
          drawCircle(accent, r * 0.72f, Offset(cx - r * 0.35f, cy), style = Stroke(2.2f))
          drawCircle(scheme.tertiary, r * 0.72f, Offset(cx + r * 0.35f, cy), style = Stroke(2.2f))
        }

        EscapeRoomVisualTheme.MEASUREMENT_LAB -> {
          drawLine(accent, Offset(cx - r, cy), Offset(cx + r, cy), 3.2f, StrokeCap.Round)
          for (i in -2..2) {
            val tx = cx + i * (r * 0.42f)
            drawLine(scheme.tertiary, Offset(tx, cy - 5f), Offset(tx, cy + 5f), 2f)
          }
          drawCircle(scheme.secondary, 5f, Offset(cx + r * 0.45f, cy))
        }

        EscapeRoomVisualTheme.GEOMETRY_COURT -> {
          val tri = Path().apply {
            moveTo(cx, cy - r)
            lineTo(cx + r * 0.9f, cy + r * 0.75f)
            lineTo(cx - r * 0.9f, cy + r * 0.75f)
            close()
          }
          drawPath(tri, accent.copy(alpha = 0.28f))
          drawPath(tri, accent, style = Stroke(2.4f))
        }

        EscapeRoomVisualTheme.POWERS_TEMPLE -> {
          val crystal = Path().apply {
            moveTo(cx, cy - r)
            lineTo(cx + r * 0.72f, cy)
            lineTo(cx, cy + r)
            lineTo(cx - r * 0.72f, cy)
            close()
          }
          drawPath(crystal, accent.copy(alpha = 0.34f))
          drawPath(crystal, accent, style = Stroke(2.4f))
        }

        EscapeRoomVisualTheme.ALGEBRA_FACTORY -> {
          drawRect(accent.copy(alpha = 0.3f), Offset(cx - r * 0.85f, cy - r * 0.85f), Size(r * 1.1f, r * 1.1f))
          drawRect(scheme.tertiary.copy(alpha = 0.3f), Offset(cx - r * 0.1f, cy - r * 0.1f), Size(r * 0.95f, r * 0.95f))
          drawRect(accent, Offset(cx - r * 0.85f, cy - r * 0.85f), Size(r * 1.7f, r * 1.7f), style = Stroke(2.2f))
        }

        EscapeRoomVisualTheme.EQUATIONS_CITY -> {
          drawLine(scheme.outline, Offset(cx - r, cy), Offset(cx + r, cy), 1.8f)
          drawLine(scheme.outline, Offset(cx, cy - r), Offset(cx, cy + r), 1.8f)
          drawLine(accent, Offset(cx - r * 0.8f, cy + r * 0.6f), Offset(cx + r * 0.8f, cy - r * 0.7f), 3f, StrokeCap.Round)
          drawCircle(scheme.tertiary, 4.5f, Offset(cx + r * 0.1f, cy - r * 0.1f))
        }

        EscapeRoomVisualTheme.RATIONAL_BANK -> {
          drawCircle(accent.copy(alpha = 0.25f), r * 0.9f, Offset(cx, cy))
          drawCircle(accent, r * 0.9f, Offset(cx, cy), style = Stroke(2.5f))
          drawLine(scheme.tertiary, Offset(cx - r * 0.55f, cy), Offset(cx + r * 0.55f, cy), 3.2f, StrokeCap.Round)
          drawCircle(accent, 4f, Offset(cx, cy - r * 0.42f))
          drawCircle(accent, 4f, Offset(cx, cy + r * 0.42f))
        }

        EscapeRoomVisualTheme.SOLIDS_ISLAND -> {
          drawCircle(accent.copy(alpha = 0.32f), r * 0.85f, Offset(cx, cy))
          drawCircle(accent, r * 0.85f, Offset(cx, cy), style = Stroke(2.4f))
          drawOval(
            color = scheme.tertiary,
            topLeft = Offset(cx - r * 0.85f, cy - r * 0.28f),
            size = Size(r * 1.7f, r * 0.56f),
            style = Stroke(1.8f),
          )
        }
      }
    }
  }
}
