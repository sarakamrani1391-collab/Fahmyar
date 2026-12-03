package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.domain.model.EscapeBlankSlot
import com.example.domain.model.EscapePuzzleOption
import com.example.domain.model.MathDiagramType
import com.example.domain.model.MathVisualDiagram
import com.example.domain.model.Solid3dKind
import com.example.ui.theme.AppTheme

@Composable
fun OrderingPuzzleInput(
  options: List<EscapePuzzleOption>,
  orderedIds: List<String>,
  onMove: (fromIndex: Int, toIndex: Int) -> Unit,
) {
  val scheme = MaterialTheme.colorScheme
  val optionMap = options.associateBy { it.id }

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(
      text = "با فلش‌های بالا و پایین، کارت‌ها را به ترتیب درست بچین:",
      style = MaterialTheme.typography.labelMedium,
      color = scheme.primary,
      fontWeight = FontWeight.Bold,
    )
    orderedIds.forEachIndexed { index, id ->
      val opt = optionMap[id] ?: return@forEachIndexed
      Surface(
        modifier = Modifier.fillMaxWidth().testTag("escape_order_item_${opt.id}"),
        shape = RoundedCornerShape(12.dp),
        color = scheme.surfaceVariant.copy(alpha = 0.52f),
        border = BorderStroke(1.dp, scheme.outline.copy(alpha = 0.65f)),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = scheme.primaryContainer,
          ) {
            Text(
              text = "${index + 1}",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.ExtraBold,
              color = scheme.onPrimaryContainer,
              modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            )
          }
          Text(
            text = opt.label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
          )
          IconButton(
            onClick = { if (index > 0) onMove(index, index - 1) },
            enabled = index > 0,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("escape_order_up_${opt.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.ArrowUpward,
              contentDescription = "انتقال به بالا",
            )
          }
          IconButton(
            onClick = { if (index < orderedIds.lastIndex) onMove(index, index + 1) },
            enabled = index < orderedIds.lastIndex,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("escape_order_down_${opt.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.ArrowDownward,
              contentDescription = "انتقال به پایین",
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MultiBlankPuzzleInput(
  slots: List<EscapeBlankSlot>,
  selectedBySlot: Map<String, String>,
  onSelectChoice: (slotId: String, choiceId: String) -> Unit,
) {
  val scheme = MaterialTheme.colorScheme
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    slots.forEachIndexed { idx, slot ->
      val currentChoice = selectedBySlot[slot.id]
      Surface(
        modifier = Modifier.fillMaxWidth().testTag("escape_blank_slot_${slot.id}"),
        shape = RoundedCornerShape(12.dp),
        color = scheme.surfaceVariant.copy(alpha = 0.42f),
        border = BorderStroke(1.dp, scheme.outline.copy(alpha = 0.55f)),
      ) {
        Column(
          modifier = Modifier.padding(10.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = "بخش ${idx + 1}: ${slot.prompt}",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = scheme.onSurface,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            slot.choices.forEach { ch ->
              val isPicked = ch.id == currentChoice
              Surface(
                onClick = { onSelectChoice(slot.id, ch.id) },
                shape = RoundedCornerShape(10.dp),
                color = if (isPicked) scheme.primaryContainer else scheme.surface,
                border = BorderStroke(if (isPicked) 1.5.dp else 1.dp, if (isPicked) scheme.primary else scheme.outline.copy(alpha = 0.65f)),
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .heightIn(min = 48.dp)
                  .testTag("escape_blank_${slot.id}_${ch.id}"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                  if (isPicked) {
                    Icon(
                      imageVector = Icons.Rounded.CheckCircle,
                      contentDescription = null,
                      tint = scheme.primary,
                      modifier = Modifier.size(16.dp),
                    )
                  }
                  Text(
                    text = ch.label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (isPicked) FontWeight.Bold else FontWeight.Medium,
                    color = if (isPicked) scheme.onPrimaryContainer else scheme.onSurface,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun EscapeMathDiagramCard(
  diagram: MathVisualDiagram,
  modifier: Modifier = Modifier,
) {
  val scheme = MaterialTheme.colorScheme
  val semantic = AppTheme.semanticColors

  Surface(
    modifier = modifier.fillMaxWidth().testTag("escape_math_diagram_${diagram.id}"),
    shape = RoundedCornerShape(14.dp),
    color = scheme.surface,
    border = BorderStroke(1.dp, scheme.outline.copy(alpha = 0.65f)),
  ) {
    Column(
      modifier = Modifier.padding(10.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Text(
        text = diagram.title,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = scheme.primary,
      )
      when (diagram.type) {
        MathDiagramType.NUMBER_LINE -> {
          val spec = diagram.numberLineSpec
          if (spec != null) {
            Canvas(modifier = Modifier.fillMaxWidth().height(92.dp)) {
              val y = size.height * 0.56f
              val left = 24f
              val right = size.width - 24f
              drawLine(scheme.outline, Offset(left, y), Offset(right, y), 3f, StrokeCap.Round)
              val span = (spec.maxValue - spec.minValue).coerceAtLeast(1)
              for (v in spec.minValue..spec.maxValue) {
                val x = left + ((v - spec.minValue).toFloat() / span) * (right - left)
                drawLine(scheme.outline, Offset(x, y - 8f), Offset(x, y + 8f), 2f)
                if (v == 0 && spec.showOrigin) {
                  drawCircle(scheme.secondary, 4.5f, Offset(x, y))
                }
              }
              spec.intervals.forEach { iv ->
                val x1 = left + (((iv.startValue - spec.minValue) / span).toFloat().coerceIn(0f, 1f)) * (right - left)
                val x2 = left + (((iv.endValue - spec.minValue) / span).toFloat().coerceIn(0f, 1f)) * (right - left)
                drawLine(scheme.primary, Offset(x1, y - 16f), Offset(x2, y - 16f), 6f, StrokeCap.Round)
                drawCircle(if (iv.startInclusive) scheme.primary else scheme.surface, 6f, Offset(x1, y - 16f))
                drawCircle(scheme.primary, 6f, Offset(x1, y - 16f), style = Stroke(2.2f))
                drawCircle(if (iv.endInclusive) scheme.primary else scheme.surface, 6f, Offset(x2, y - 16f))
                drawCircle(scheme.primary, 6f, Offset(x2, y - 16f), style = Stroke(2.2f))
              }
              spec.points.forEach { pt ->
                val px = left + (((pt.value - spec.minValue) / span).toFloat().coerceIn(0f, 1f)) * (right - left)
                val c = if (pt.isIrrational) scheme.tertiary else semantic.info
                drawCircle(if (pt.isHollow) scheme.surface else c, 6.5f, Offset(px, y))
                drawCircle(c, 6.5f, Offset(px, y), style = Stroke(2.2f))
              }
            }
            if (spec.points.isNotEmpty()) {
              Text(
                text = spec.points.joinToString("  |  ") { it.label },
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = scheme.onSurfaceVariant,
              )
            }
          }
        }

        MathDiagramType.GEOMETRIC_TRIANGLES -> {
          val spec = diagram.geometrySpec
          if (spec != null) {
            Canvas(modifier = Modifier.fillMaxWidth().height(116.dp)) {
              val w = size.width
              val h = size.height
              val t1 = Path().apply {
                moveTo(w * 0.14f, h * 0.84f)
                lineTo(w * 0.44f, h * 0.84f)
                lineTo(w * 0.28f, h * 0.18f)
                close()
              }
              drawPath(t1, scheme.primary.copy(alpha = 0.18f))
              drawPath(t1, scheme.primary, style = Stroke(3f))

              if (spec.secondTriangle != null) {
                val t2 = Path().apply {
                  moveTo(w * 0.56f, h * 0.84f)
                  lineTo(w * 0.88f, h * 0.84f)
                  lineTo(w * 0.72f, h * 0.18f)
                  close()
                }
                drawPath(t2, scheme.tertiary.copy(alpha = 0.18f))
                drawPath(t2, scheme.tertiary, style = Stroke(3f))
              }
            }
            Text(
              text = listOfNotNull(
                spec.firstTriangle.name,
                spec.secondTriangle?.name,
                spec.relationLabel.takeIf { it.isNotBlank() },
              ).joinToString("  ·  "),
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = scheme.onSurfaceVariant,
            )
          }
        }

        MathDiagramType.COORDINATE_LINE_GRAPH -> {
          val spec = diagram.coordinateSpec
          if (spec != null) {
            Canvas(modifier = Modifier.fillMaxWidth().height(126.dp)) {
              val w = size.width
              val h = size.height
              val pad = 16f
              fun toX(x: Double): Float {
                val ratio = ((x - spec.xMin) / (spec.xMax - spec.xMin).coerceAtLeast(1)).toFloat()
                return pad + ratio * (w - 2 * pad)
              }
              fun toY(y: Double): Float {
                val ratio = ((y - spec.yMin) / (spec.yMax - spec.yMin).coerceAtLeast(1)).toFloat()
                return h - pad - ratio * (h - 2 * pad)
              }
              val gridC = semantic.chartGridLine
              for (gx in spec.xMin..spec.xMax) {
                drawLine(gridC, Offset(toX(gx.toDouble()), pad), Offset(toX(gx.toDouble()), h - pad), 1f)
              }
              for (gy in spec.yMin..spec.yMax) {
                drawLine(gridC, Offset(pad, toY(gy.toDouble())), Offset(w - pad, toY(gy.toDouble())), 1f)
              }
              drawLine(scheme.outline, Offset(pad, toY(0.0)), Offset(w - pad, toY(0.0)), 2.4f)
              drawLine(scheme.outline, Offset(toX(0.0), pad), Offset(toX(0.0), h - pad), 2.4f)

              spec.lines.forEachIndexed { idx, ln ->
                val color = if (idx == 0) scheme.primary else scheme.tertiary
                if (ln.verticalX != null) {
                  val vx = toX(ln.verticalX)
                  drawLine(color, Offset(vx, pad), Offset(vx, h - pad), 3f)
                } else if (ln.slope != null && ln.yIntercept != null) {
                  val x1 = spec.xMin.toDouble()
                  val y1 = ln.slope * x1 + ln.yIntercept
                  val x2 = spec.xMax.toDouble()
                  val y2 = ln.slope * x2 + ln.yIntercept
                  drawLine(color, Offset(toX(x1), toY(y1)), Offset(toX(x2), toY(y2)), 3.2f, StrokeCap.Round)
                }
              }
              spec.points.forEach { pt ->
                drawCircle(semantic.info, 5.5f, Offset(toX(pt.x), toY(pt.y)))
              }
            }
            if (spec.lines.isNotEmpty() || spec.points.isNotEmpty()) {
              Text(
                text = (spec.lines.map { it.label } + spec.points.map { it.label }).joinToString("  |  "),
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
              )
            }
          }
        }

        MathDiagramType.SOLID_3D_FIGURE -> {
          val spec = diagram.solid3dSpec
          if (spec != null) {
            Canvas(modifier = Modifier.fillMaxWidth().height(112.dp)) {
              val cx = size.width * 0.5f
              val cy = size.height * 0.52f
              val r = size.minDimension * 0.36f
              when (spec.kind) {
                Solid3dKind.SPHERE, Solid3dKind.HEMISPHERE -> {
                  drawCircle(scheme.primary.copy(0.22f), r, Offset(cx, cy))
                  drawCircle(scheme.primary, r, Offset(cx, cy), style = Stroke(3f))
                  drawOval(scheme.tertiary, Offset(cx - r, cy - r * 0.28f), Size(r * 2f, r * 0.56f), style = Stroke(2f))
                }
                Solid3dKind.CONE -> {
                  val p = Path().apply {
                    moveTo(cx, cy - r)
                    lineTo(cx + r * 0.85f, cy + r * 0.65f)
                    lineTo(cx - r * 0.85f, cy + r * 0.65f)
                    close()
                  }
                  drawPath(p, scheme.tertiary.copy(0.22f))
                  drawPath(p, scheme.tertiary, style = Stroke(2.8f))
                  drawOval(scheme.primary, Offset(cx - r * 0.85f, cy + r * 0.45f), Size(r * 1.7f, r * 0.42f), style = Stroke(2.4f))
                }
                Solid3dKind.CYLINDER -> {
                  drawRect(scheme.primary.copy(0.18f), Offset(cx - r * 0.75f, cy - r * 0.7f), Size(r * 1.5f, r * 1.4f))
                  drawOval(scheme.primary, Offset(cx - r * 0.75f, cy - r * 0.88f), Size(r * 1.5f, r * 0.36f), style = Stroke(2.4f))
                  drawOval(scheme.primary, Offset(cx - r * 0.75f, cy + r * 0.52f), Size(r * 1.5f, r * 0.36f), style = Stroke(2.4f))
                  drawLine(scheme.primary, Offset(cx - r * 0.75f, cy - r * 0.7f), Offset(cx - r * 0.75f, cy + r * 0.7f), 2.4f)
                  drawLine(scheme.primary, Offset(cx + r * 0.75f, cy - r * 0.7f), Offset(cx + r * 0.75f, cy + r * 0.7f), 2.4f)
                }
                else -> {
                  val p = Path().apply {
                    moveTo(cx, cy - r)
                    lineTo(cx + r * 0.9f, cy + r * 0.45f)
                    lineTo(cx, cy + r * 0.9f)
                    lineTo(cx - r * 0.9f, cy + r * 0.45f)
                    close()
                  }
                  drawPath(p, scheme.primary.copy(0.22f))
                  drawPath(p, scheme.primary, style = Stroke(2.8f))
                  drawLine(scheme.tertiary, Offset(cx, cy - r), Offset(cx, cy + r * 0.9f), 2f)
                }
              }
            }
            Text(
              text = listOfNotNull(
                spec.baseDescription.takeIf { it.isNotBlank() },
                spec.radiusLabel,
                spec.heightLabel,
                spec.slantOrEdgeLabel,
              ).joinToString(" · "),
              style = MaterialTheme.typography.labelSmall,
              color = scheme.onSurfaceVariant,
            )
          }
        }

        MathDiagramType.ALGEBRA_AREA_MODEL -> {
          val spec = diagram.algebraAreaSpec
          if (spec != null) {
            Column(
              modifier = Modifier.fillMaxWidth(),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = spec.expressionTitle,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = scheme.secondary,
              )
              if (spec.rowParts.isNotEmpty() && spec.colParts.isNotEmpty() && spec.cellProducts.isNotEmpty()) {
                val cols = spec.colParts.size.coerceAtLeast(1)
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                  Column(
                    modifier =
                      Modifier
                        .fillMaxWidth()
                        .testTag("escape_algebra_area_grid"),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    // Header row: corner × symbol + column terms
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.spacedBy(4.dp),
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Box(modifier = Modifier.width(42.dp), contentAlignment = Alignment.Center) {
                        Text(
                          text = "×",
                          style = MaterialTheme.typography.labelMedium,
                          fontWeight = FontWeight.ExtraBold,
                          color = scheme.primary,
                        )
                      }
                      spec.colParts.forEach { colLabel ->
                        Surface(
                          modifier = Modifier.weight(1f),
                          shape = RoundedCornerShape(6.dp),
                          color = scheme.secondaryContainer,
                        ) {
                          Text(
                            text = colLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = scheme.onSecondaryContainer,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 4.dp),
                          )
                        }
                      }
                    }

                    // Data rows: row term + colored area cells
                    spec.rowParts.forEachIndexed { rIdx, rowLabel ->
                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                      ) {
                        Surface(
                          modifier = Modifier.width(42.dp),
                          shape = RoundedCornerShape(6.dp),
                          color = scheme.secondaryContainer,
                        ) {
                          Text(
                            text = rowLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = scheme.onSecondaryContainer,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp),
                          )
                        }
                        for (cIdx in 0 until cols) {
                          val cellText = spec.cellProducts.getOrNull(rIdx * cols + cIdx) ?: "—"
                          val isDiagonal = rIdx == cIdx
                          val cellBg =
                            if (isDiagonal) scheme.primaryContainer.copy(alpha = 0.8f)
                            else scheme.tertiaryContainer.copy(alpha = 0.72f)
                          val cellFg =
                            if (isDiagonal) scheme.onPrimaryContainer
                            else scheme.onTertiaryContainer
                          Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            color = cellBg,
                            border = BorderStroke(1.dp, scheme.outline.copy(alpha = 0.45f)),
                          ) {
                            Text(
                              text = cellText,
                              style = MaterialTheme.typography.bodyMedium,
                              fontWeight = FontWeight.ExtraBold,
                              color = cellFg,
                              textAlign = TextAlign.Center,
                              modifier = Modifier.padding(vertical = 10.dp),
                            )
                          }
                        }
                      }
                    }
                  }
                }
              }
              if (spec.summaryFormula.isNotBlank()) {
                Text(
                  text = spec.summaryFormula,
                  style = MaterialTheme.typography.labelSmall,
                  color = scheme.onSurfaceVariant,
                )
              }
            }
          }
        }

        MathDiagramType.VENN_DIAGRAM -> Unit
      }

      if (diagram.caption.isNotBlank()) {
        Text(
          text = diagram.caption,
          style = MaterialTheme.typography.labelSmall,
          color = scheme.onSurfaceVariant,
        )
      }
    }
  }
}
