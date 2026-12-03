package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DoorFront
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.PrecisionManufacturing
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SquareFoot
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.domain.model.EscapeInteractiveObject
import com.example.domain.model.EscapeObjectKind
import com.example.domain.model.EscapeRoomProgress
import com.example.domain.model.EscapeRoomVisualTheme
import com.example.domain.model.EscapeZone
import com.example.ui.theme.AppTheme
import kotlin.math.roundToInt

/**
 * بوم تعاملی ۲.۵ بعدی ایزومتریک برای نمایش فضای داخلی هر بخش اتاق فرار
 * تمامی رنگ‌ها، سایه‌ها، نورپردازی‌ها و اشیاء کاملاً از تم فعال (روشن/تاریک + ۶ پالت) تبعیت می‌کنند.
 */
@Composable
fun IsometricRoomCanvas(
  zone: EscapeZone,
  objectsInZone: List<EscapeInteractiveObject>,
  progress: EscapeRoomProgress,
  isObjectUnlocked: (EscapeInteractiveObject) -> Boolean,
  onObjectClick: (EscapeInteractiveObject) -> Unit,
  modifier: Modifier = Modifier,
  visualTheme: EscapeRoomVisualTheme = EscapeRoomVisualTheme.ARCHIVES_SETS,
) {
  val scheme = MaterialTheme.colorScheme
  val semantic = AppTheme.semanticColors
  val isDark = AppTheme.isDark

  val infinite = rememberInfiniteTransition(label = "iso_room_pulse")
  val pulse by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "pulse",
    )

  val zoneSolvedRatio =
    rememberZoneProgress(objectsInZone = objectsInZone, progress = progress)
  val ambientGlowAlpha by
    animateFloatAsState(
      targetValue = if (progress.isCompleted) 0.55f else 0.16f + zoneSolvedRatio * 0.28f,
      animationSpec = tween(550),
      label = "ambient_glow",
    )
  val parentDirection = LocalLayoutDirection.current
  val currentOnObjectClick by rememberUpdatedState(onObjectClick)

  Surface(
    modifier = modifier.fillMaxWidth().height(290.dp),
    shape = RoundedCornerShape(24.dp),
    color = if (isDark) scheme.surfaceVariant.copy(alpha = 0.55f) else scheme.surface,
    border = BorderStroke(1.2.dp, scheme.outline.copy(alpha = 0.7f)),
    tonalElevation = 3.dp,
  ) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
      BoxWithConstraints(
        modifier =
          Modifier
            .fillMaxSize()
            .background(
              Brush.radialGradient(
                colors =
                  listOf(
                    scheme.primary.copy(alpha = if (isDark) 0.22f else 0.12f),
                    scheme.surfaceVariant.copy(alpha = if (isDark) 0.72f else 0.50f),
                    scheme.background,
                  ),
              )
            ),
      ) {
      val widthPx = with(LocalDensity.current) { maxWidth.toPx() }
      val heightPx = with(LocalDensity.current) { maxHeight.toPx() }
      val density = LocalDensity.current

      // مرکز کف لوزی شکل و ابعاد واحد ایزومتریک متناسب با فضای در دسترس
      val tileHalfW = (widthPx * 0.36f).coerceAtLeast(105f)
      val tileHalfH = (heightPx * 0.235f).coerceAtLeast(62f)
      val originX = widthPx * 0.50f
      val originY = heightPx * 0.60f

      fun isoToScreen(u: Float, v: Float, elev: Float = 0f): Offset {
        // u, v در بازه [0..1] -> نگاشت به مختصات متقارن [-1..1] روی لوزی کف
        val nu = (u - 0.5f) * 2f
        val nv = (v - 0.5f) * 2f
        val sx = originX + (nu - nv) * (tileHalfW * 0.5f)
        val sy = originY + (nu + nv) * (tileHalfH * 0.5f) - elev * (tileHalfH * 1.15f)
        return Offset(sx, sy)
      }

      val wallHeight = tileHalfH * 1.62f
      val slabThickness = tileHalfH * 0.24f

      Canvas(modifier = Modifier.fillMaxSize()) {
        val topCorner = isoToScreen(0f, 0f)
        val rightCorner = isoToScreen(1f, 0f)
        val bottomCorner = isoToScreen(1f, 1f)
        val leftCorner = isoToScreen(0f, 1f)

        // ۱. سایه نرم زیر سکوی ایزومتریک
        val shadowPath =
          Path().apply {
            val drop = slabThickness + 14f
            moveTo(topCorner.x, topCorner.y + drop)
            lineTo(rightCorner.x + 8f, rightCorner.y + drop + 4f)
            lineTo(bottomCorner.x, bottomCorner.y + drop + 10f)
            lineTo(leftCorner.x - 8f, leftCorner.y + drop + 4f)
            close()
          }
        drawPath(
          path = shadowPath,
          color = Color.Black.copy(alpha = if (isDark) 0.48f else 0.14f),
        )

        // ۲. ضخامت سکوی سه‌بعدی کف (لبه چپ و لبه راست پایین)
        val leftSkirt =
          Path().apply {
            moveTo(leftCorner.x, leftCorner.y)
            lineTo(bottomCorner.x, bottomCorner.y)
            lineTo(bottomCorner.x, bottomCorner.y + slabThickness)
            lineTo(leftCorner.x, leftCorner.y + slabThickness)
            close()
          }
        drawPath(leftSkirt, color = scheme.secondary.copy(alpha = if (isDark) 0.55f else 0.42f))

        val rightSkirt =
          Path().apply {
            moveTo(bottomCorner.x, bottomCorner.y)
            lineTo(rightCorner.x, rightCorner.y)
            lineTo(rightCorner.x, rightCorner.y + slabThickness)
            lineTo(bottomCorner.x, bottomCorner.y + slabThickness)
            close()
          }
        drawPath(rightSkirt, color = scheme.primary.copy(alpha = if (isDark) 0.45f else 0.34f))

        // ۳. دیوار پشتی چپ (v = 0..1, u = 0 -> خط بین topCorner و leftCorner)
        val leftWall =
          Path().apply {
            moveTo(topCorner.x, topCorner.y - wallHeight)
            lineTo(leftCorner.x, leftCorner.y - wallHeight)
            lineTo(leftCorner.x, leftCorner.y)
            lineTo(topCorner.x, topCorner.y)
            close()
          }
        drawPath(
          path = leftWall,
          brush =
            Brush.verticalGradient(
              colors =
                listOf(
                  scheme.primaryContainer.copy(alpha = if (isDark) 0.55f else 0.85f),
                  scheme.surfaceVariant.copy(alpha = if (isDark) 0.92f else 0.96f),
                ),
            ),
        )

        // ۴. دیوار پشتی راست (u = 0..1, v = 0 -> خط بین topCorner و rightCorner)
        val rightWall =
          Path().apply {
            moveTo(topCorner.x, topCorner.y - wallHeight)
            lineTo(rightCorner.x, rightCorner.y - wallHeight)
            lineTo(rightCorner.x, rightCorner.y)
            lineTo(topCorner.x, topCorner.y)
            close()
          }
        drawPath(
          path = rightWall,
          brush =
            Brush.verticalGradient(
              colors =
                listOf(
                  scheme.secondaryContainer.copy(alpha = if (isDark) 0.50f else 0.82f),
                  scheme.surface.copy(alpha = if (isDark) 0.85f else 0.96f),
                ),
            ),
        )

        // قرنیز و قاب بالای دیوارها
        val trimColor = scheme.outline.copy(alpha = 0.85f)
        drawLine(
          color = trimColor,
          start = Offset(topCorner.x, topCorner.y - wallHeight),
          end = Offset(leftCorner.x, leftCorner.y - wallHeight),
          strokeWidth = 3f,
        )
        drawLine(
          color = trimColor,
          start = Offset(topCorner.x, topCorner.y - wallHeight),
          end = Offset(rightCorner.x, rightCorner.y - wallHeight),
          strokeWidth = 3f,
        )
        drawLine(
          color = trimColor,
          start = Offset(topCorner.x, topCorner.y - wallHeight),
          end = topCorner,
          strokeWidth = 2.2f,
        )

        // ۵. سطح کف ایزومتریک + شطرنجی تالار
        val floorColorBase =
          when (zone.floorThemeRole) {
            "LIBRARY" -> scheme.secondaryContainer.copy(alpha = if (isDark) 0.42f else 0.56f)
            "OBSERVATORY" -> scheme.tertiaryContainer.copy(alpha = if (isDark) 0.34f else 0.45f)
            else -> scheme.primaryContainer.copy(alpha = if (isDark) 0.38f else 0.50f)
          }
        val floorPath =
          Path().apply {
            moveTo(topCorner.x, topCorner.y)
            lineTo(rightCorner.x, rightCorner.y)
            lineTo(bottomCorner.x, bottomCorner.y)
            lineTo(leftCorner.x, leftCorner.y)
            close()
          }
        drawPath(floorPath, color = floorColorBase)

        // خطوط کاشی ۵×۵ روی کف ایزومتریک
        val gridCount = 5
        val gridColor = scheme.outline.copy(alpha = if (isDark) 0.38f else 0.45f)
        for (i in 0..gridCount) {
          val t = i / gridCount.toFloat()
          drawLine(
            color = gridColor,
            start = isoToScreen(t, 0f),
            end = isoToScreen(t, 1f),
            strokeWidth = 1.4f,
          )
          drawLine(
            color = gridColor,
            start = isoToScreen(0f, t),
            end = isoToScreen(1f, t),
            strokeWidth = 1.4f,
          )
        }

        // فرش/سکوی مرکزی نورانی بخش
        val rugPath =
          Path().apply {
            val a = isoToScreen(0.32f, 0.34f)
            val b = isoToScreen(0.72f, 0.34f)
            val c = isoToScreen(0.72f, 0.74f)
            val d = isoToScreen(0.32f, 0.74f)
            moveTo(a.x, a.y)
            lineTo(b.x, b.y)
            lineTo(c.x, c.y)
            lineTo(d.x, d.y)
            close()
          }
        drawPath(rugPath, color = scheme.primary.copy(alpha = 0.14f + ambientGlowAlpha * 0.18f))
        drawPath(
          rugPath,
          color = scheme.primary.copy(alpha = 0.45f),
          style = Stroke(width = 2f),
        )

        // ۶. المان‌های معماری اختصاصی هر فصل در بوم ایزومتریک
        drawThemeEnvironmentBackdrop(
          visualTheme = visualTheme,
          isoToScreen = ::isoToScreen,
          wallHeight = wallHeight,
          primary = scheme.primary,
          secondary = scheme.secondary,
          tertiary = scheme.tertiary,
          outline = scheme.outline,
        )

        // نورپردازی دیواری (چراغ‌های ردیفی بالا که با پیشرفت روشن‌تر می‌شوند)
        val wallLightCenter = Offset((topCorner.x + leftCorner.x) * 0.5f, (topCorner.y + leftCorner.y) * 0.5f - wallHeight * 0.65f)
        drawCircle(
          brush =
            Brush.radialGradient(
              colors =
                listOf(
                  scheme.tertiary.copy(alpha = ambientGlowAlpha),
                  Color.Transparent,
                ),
              center = wallLightCenter,
              radius = tileHalfH * 1.4f,
            ),
          radius = tileHalfH * 1.4f,
          center = wallLightCenter,
        )

        // ۷. خطوط ارتباطی بین ایستگاه‌ها روی کف (مسیر حرکت کارآگاه)
        val ordered = objectsInZone.sortedBy { it.isoX + it.isoY }
        for (i in 0 until ordered.lastIndex) {
          val fromObj = ordered[i]
          val toObj = ordered[i + 1]
          val fromPt = isoToScreen(fromObj.isoX, fromObj.isoY)
          val toPt = isoToScreen(toObj.isoX, toObj.isoY)
          val unlocked = isObjectUnlocked(toObj)
          drawLine(
            color =
              if (unlocked) semantic.success.copy(alpha = 0.72f)
              else scheme.outline.copy(alpha = 0.55f),
            start = fromPt,
            end = toPt,
            strokeWidth = if (unlocked) 3.5f else 2.2f,
            cap = StrokeCap.Round,
            pathEffect =
              if (unlocked) null else PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
          )
        }

        // ۸. کاراکتر کارآگاه در گوشه جلویی چپ تالار برای حس حضور داستان
        val detectivePos = isoToScreen(0.16f, 0.80f)
        drawOval(
          color = Color.Black.copy(alpha = if (isDark) 0.45f else 0.18f),
          topLeft = Offset(detectivePos.x - 16f, detectivePos.y - 6f),
          size = androidx.compose.ui.geometry.Size(32f, 13f),
        )
        // بدن و کلاه کارآگاه
        drawCircle(
          color = scheme.secondary,
          radius = 12f,
          center = Offset(detectivePos.x, detectivePos.y - 16f - pulse * 2f),
        )
        drawCircle(
          color = scheme.tertiaryContainer,
          radius = 8.5f,
          center = Offset(detectivePos.x, detectivePos.y - 31f - pulse * 2f),
        )
        drawLine(
          color = scheme.tertiary,
          start = Offset(detectivePos.x - 13f, detectivePos.y - 36f - pulse * 2f),
          end = Offset(detectivePos.x + 13f, detectivePos.y - 36f - pulse * 2f),
          strokeWidth = 3.5f,
          cap = StrokeCap.Round,
        )

        // ۹. رسم اشیاء ۲.۵ بعدی با عمق و سایه (مرتب‌شده از عقب به جلو بر اساس u+v)
        objectsInZone
          .sortedBy { it.isoX + it.isoY }
          .forEach { obj ->
            val basePt = isoToScreen(obj.isoX, obj.isoY)
            val unlocked = isObjectUnlocked(obj)
            val isSolved = obj.puzzleId != null && obj.puzzleId in progress.solvedPuzzleIds
            val isInspected = obj.id in progress.inspectedObjectIds
            drawIsometricObjectByKind(
              obj = obj,
              base = basePt,
              isUnlocked = unlocked,
              isSolved = isSolved,
              isInspected = isInspected,
              pulse = pulse,
              primary = scheme.primary,
              primaryContainer = scheme.primaryContainer,
              secondary = scheme.secondary,
              tertiary = scheme.tertiary,
              tertiaryContainer = scheme.tertiaryContainer,
              success = semantic.success,
              error = scheme.error,
              outline = scheme.outline,
              isDark = isDark,
            )
          }
      }

      // ۱۰. هات‌اسپات‌های کلیک‌پذیر دقیقاً روی اشیاء ایزومتریک (حداقل ۴۸dp برای دسترسی‌پذیری)
      objectsInZone.forEach { obj ->
        val unlocked = isObjectUnlocked(obj)
        val isSolved = obj.puzzleId != null && obj.puzzleId in progress.solvedPuzzleIds
        val isInspected = obj.id in progress.inspectedObjectIds
        val anchor = isoToScreen(obj.isoX, obj.isoY, elev = obj.elevation)

        val chipBg =
          when {
            !unlocked -> scheme.surfaceVariant.copy(alpha = 0.94f)
            isSolved -> semantic.successContainer.copy(alpha = 0.96f)
            obj.clueRewardId != null && obj.puzzleId == null && isInspected ->
              semantic.infoContainer.copy(alpha = 0.96f)
            else -> scheme.primaryContainer.copy(alpha = 0.96f)
          }
        val chipFg =
          when {
            !unlocked -> scheme.onSurfaceVariant
            isSolved -> semantic.onSuccessContainer
            obj.clueRewardId != null && obj.puzzleId == null && isInspected ->
              semantic.onInfoContainer
            else -> scheme.onPrimaryContainer
          }
        val icon =
          when {
            !unlocked -> Icons.Rounded.Lock
            isSolved -> Icons.Rounded.CheckCircle
            obj.kind == EscapeObjectKind.EXIT_GATE -> Icons.Rounded.AutoAwesome
            obj.kind == EscapeObjectKind.ZONE_DOOR -> Icons.Rounded.DoorFront
            obj.kind == EscapeObjectKind.CLUE_BOARD -> Icons.Rounded.Search
            obj.kind == EscapeObjectKind.BOOKSHELF_LOCK -> Icons.AutoMirrored.Rounded.MenuBook
            obj.kind == EscapeObjectKind.CIPHER_CHEST ||
              obj.kind == EscapeObjectKind.TREASURE_RELIQUARY -> Icons.Rounded.VpnKey
            obj.kind == EscapeObjectKind.CODE_MACHINE -> Icons.Rounded.Pin
            obj.kind == EscapeObjectKind.NUMBER_LINE_CONSOLE -> Icons.Rounded.Straighten
            obj.kind == EscapeObjectKind.SCALE_BALANCE -> Icons.Rounded.Balance
            obj.kind == EscapeObjectKind.GEOMETRY_BENCH -> Icons.Rounded.SquareFoot
            obj.kind == EscapeObjectKind.POWER_CORE -> Icons.Rounded.Bolt
            obj.kind == EscapeObjectKind.CONVEYOR_PRESS -> Icons.Rounded.PrecisionManufacturing
            obj.kind == EscapeObjectKind.COORDINATE_TERMINAL -> Icons.Rounded.Timeline
            obj.kind == EscapeObjectKind.PIPE_VALVE -> Icons.Rounded.Functions
            obj.kind == EscapeObjectKind.SOLID_PEDESTAL -> Icons.Rounded.ViewInAr
            else -> Icons.Rounded.TipsAndUpdates
          }

        val halfBadgePx = with(density) { 46.dp.toPx() }
        val topBadgeOffsetPx = with(density) { 26.dp.toPx() }
        val xInt = (anchor.x - halfBadgePx).roundToInt().coerceIn(4, (widthPx - 96f).roundToInt().coerceAtLeast(4))
        val yInt = (anchor.y - topBadgeOffsetPx).roundToInt().coerceIn(4, (heightPx - 64f).roundToInt().coerceAtLeast(4))

        Column(
          modifier =
            Modifier
              .absoluteOffset { IntOffset(xInt, yInt) }
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(14.dp))
              .clickable { currentOnObjectClick(obj) }
              .testTag("iso_object_${obj.id}")
              .semantics {
                val stateLabel =
                  when {
                    !unlocked -> "قفل"
                    isSolved -> "حل‌شده"
                    else -> "قابل بررسی"
                  }
                contentDescription = "${obj.title}، وضعیت: $stateLabel"
              },
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Surface(
            shape = CircleShape,
            color = chipBg,
            border =
              BorderStroke(
                width = if (unlocked && !isSolved) 1.8.dp else 1.dp,
                color = if (isSolved) semantic.success else chipFg.copy(alpha = 0.7f),
              ),
            shadowElevation = 4.dp,
          ) {
            Icon(
              imageVector = icon,
              contentDescription = null,
              tint = chipFg,
              modifier = Modifier.padding(7.dp).size(18.dp),
            )
          }

          Surface(
            shape = RoundedCornerShape(8.dp),
            color = scheme.surface.copy(alpha = 0.92f),
            border = BorderStroke(0.8.dp, scheme.outline.copy(alpha = 0.6f)),
          ) {
            Text(
              text = obj.shortTag,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = scheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
          }
        }
      }

      // نشانگر عنوان بخش فعلی گوشه بالا (با حفظ جهت فارسی)
      CompositionLocalProvider(LocalLayoutDirection provides parentDirection) {
        Surface(
          modifier = Modifier.align(Alignment.TopEnd).padding(10.dp),
          shape = RoundedCornerShape(10.dp),
          color = scheme.surface.copy(alpha = 0.90f),
          border = BorderStroke(1.dp, scheme.outline.copy(alpha = 0.5f)),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = zone.title,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = scheme.primary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }
    }
  }
}

private fun rememberZoneProgress(
  objectsInZone: List<EscapeInteractiveObject>,
  progress: EscapeRoomProgress,
): Float {
  val puzzles = objectsInZone.mapNotNull { it.puzzleId }
  if (puzzles.isEmpty()) return 0f
  val solved = puzzles.count { it in progress.solvedPuzzleIds }
  return solved.toFloat() / puzzles.size
}
