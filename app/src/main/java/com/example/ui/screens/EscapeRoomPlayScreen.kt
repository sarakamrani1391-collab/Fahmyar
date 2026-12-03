package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.content.EscapeRoomCatalog
import com.example.domain.engine.EscapeRoomEngine
import com.example.domain.model.DetectiveMood
import com.example.domain.model.EscapeClue
import com.example.domain.model.EscapeInteractiveObject
import com.example.domain.model.EscapeObjectKind
import com.example.domain.model.EscapePuzzle
import com.example.domain.model.EscapePuzzleInputType
import com.example.domain.model.EscapePuzzleSubmissionOutcome
import com.example.domain.model.EscapeRoomDefinition
import com.example.domain.model.EscapeRoomProgress
import com.example.domain.model.Venn3PreviewSpec
import com.example.ui.components.DetectivePromptCard
import com.example.ui.components.EscapeMathDiagramCard
import com.example.ui.components.IsometricRoomCanvas
import com.example.ui.components.MultiBlankPuzzleInput
import com.example.ui.components.OrderingPuzzleInput
import com.example.ui.components.StatPill
import com.example.ui.theme.AppTheme
import com.example.ui.viewmodel.MainUiState
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EscapeRoomPlayScreen(
  roomId: String,
  uiState: MainUiState,
  viewModel: MainViewModel,
  onBack: () -> Unit,
) {
  val room = remember(roomId) { EscapeRoomCatalog.roomById(roomId) }
  if (room == null || !room.isPlayable) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("این اتاق فرار هنوز در دسترس نیست.")
        Button(onClick = onBack) { Text("بازگشت") }
      }
    }
    return
  }

  val engine = remember { EscapeRoomEngine() }
  val progress = uiState.escapeRoomProgressById[room.id] ?: remember(room.id) { engine.initialProgress(room) }
  val scope = rememberCoroutineScope()

  var activePuzzleObject by remember { mutableStateOf<EscapeInteractiveObject?>(null) }
  var activeClueDialog by remember { mutableStateOf<EscapeClue?>(null) }
  var lockedBannerMessage by remember { mutableStateOf<String?>(null) }
  var showResetConfirm by remember { mutableStateOf(false) }
  var timerResetTick by remember(room.id) { mutableLongStateOf(0L) }

  LaunchedEffect(room.id) {
    viewModel.enterEscapeRoom(room)
  }

  BackHandler {
    when {
      activePuzzleObject != null -> activePuzzleObject = null
      activeClueDialog != null -> activeClueDialog = null
      else -> onBack()
    }
  }

  val currentZone =
    room.zoneById(progress.currentZoneId) ?: room.zones.first()
  val objectsInZone =
    remember(room.id, currentZone.id) { room.objects.filter { it.zoneId == currentZone.id } }

  val collectedClues = remember(progress.collectedClueIds) {
    room.clues.filter { it.id in progress.collectedClueIds }
  }

  val latestProgress by rememberUpdatedState(progress)

  fun handleObjectTap(obj: EscapeInteractiveObject) {
    val activeProgress = latestProgress
    lockedBannerMessage = null
    if (!engine.isObjectUnlocked(obj, activeProgress)) {
      lockedBannerMessage =
        obj.lockedMessage.ifBlank { "این بخش هنوز قفل است. ابتدا قفل پیش‌نیاز را باز کن." }
      return
    }
    if (obj.kind == EscapeObjectKind.ZONE_DOOR && obj.targetZoneId != null) {
      scope.launch {
        viewModel.inspectEscapeObject(room, obj.id)
        viewModel.moveToEscapeZone(room, obj.targetZoneId)
      }
      return
    }
    scope.launch {
      val (_, discovered) = viewModel.inspectEscapeObject(room, obj.id)
      if (obj.puzzleId != null) {
        activePuzzleObject = obj
      } else {
        val clue = discovered ?: obj.clueRewardId?.let { room.clueById(it) }
        if (clue != null) {
          activeClueDialog = clue
        }
      }
    }
  }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier =
        Modifier
          .fillMaxSize()
          .widthIn(max = 780.dp)
          .testTag("escape_room_play_list"),
      contentPadding = PaddingValues(12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // ۱. نوار بالای وضعیت (زمان، امتیاز، سرنخ‌ها، قفل‌ها)
      item {
        EscapePlayHudHeader(
          room = room,
          progress = progress,
          resetTick = timerResetTick,
          onFlushElapsed = { delta -> viewModel.tickEscapeRoomTime(room, delta) },
          onBack = onBack,
          onRequestReset = { showResetConfirm = true },
        )
      }

      // ۲. جشن پیروزی هنگام گشودن دروازه خروج
      if (progress.isCompleted) {
        item {
          EscapeVictorySummaryCard(
            room = room,
            progress = progress,
            onBackToHub = onBack,
            onReplay = { showResetConfirm = true },
          )
        }
      }

      // ۳. ناوبر بخش‌های سه‌گانه متصل عمارت
      item {
        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          room.zones.forEach { zone ->
            val unlocked = engine.isZoneUnlocked(zone, progress)
            val isActive = zone.id == currentZone.id
            Surface(
              onClick = {
                if (unlocked) {
                  lockedBannerMessage = null
                  scope.launch { viewModel.moveToEscapeZone(room, zone.id) }
                } else {
                  lockedBannerMessage =
                    zone.lockedReason.ifBlank { "برای ورود به ${zone.title} قفل قبلی را باز کن." }
                }
              },
              shape = RoundedCornerShape(14.dp),
              color =
                when {
                  isActive -> MaterialTheme.colorScheme.primaryContainer
                  unlocked -> MaterialTheme.colorScheme.surface
                  else -> MaterialTheme.colorScheme.surfaceVariant
                },
              border =
                BorderStroke(
                  width = if (isActive) 1.6.dp else 1.dp,
                  color =
                    if (isActive) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                ),
              modifier = Modifier.heightIn(min = 48.dp).testTag("escape_zone_tab_${zone.id}"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = if (unlocked) Icons.Rounded.Key else Icons.Rounded.Lock,
                  contentDescription = null,
                  tint =
                    if (isActive) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = "بخش ${zone.orderIndex}",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color =
                    if (isActive) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }
      }

      // ۴. بوم ایزومتریک ۲.۵ بعدی تعاملی بخش فعلی + پیام قفل‌بودن بلافاصله زیر آن
      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          IsometricRoomCanvas(
            zone = currentZone,
            objectsInZone = objectsInZone,
            progress = progress,
            isObjectUnlocked = { obj -> engine.isObjectUnlocked(obj, progress) },
            onObjectClick = { obj -> handleObjectTap(obj) },
            modifier = Modifier.testTag("escape_isometric_canvas"),
            visualTheme = room.visualTheme,
          )

          if (lockedBannerMessage != null) {
            Surface(
              modifier = Modifier.fillMaxWidth().testTag("escape_locked_banner"),
              shape = RoundedCornerShape(14.dp),
              color = AppTheme.semanticColors.warningContainer,
              border = BorderStroke(1.dp, AppTheme.semanticColors.warning.copy(alpha = 0.6f)),
            ) {
              Text(
                text = lockedBannerMessage.orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                color = AppTheme.semanticColors.onWarningContainer,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(12.dp),
              )
            }
          }
        }
      }

      // ۵. روایت بخش فعلی و همراهی کارآگاه
      item {
        DetectivePromptCard(
          mood =
            when {
              progress.isCompleted -> DetectiveMood.CONVINCED
              currentZone.orderIndex == 3 -> DetectiveMood.EXPLAINING
              else -> DetectiveMood.CLUE
            },
          title = currentZone.title,
          message = currentZone.ambianceNote,
        )
      }

      // ۶. فهرست ایستگاه‌های تعاملی همین بخش (برای دسترسی سریع و لمس واضح)
      item {
        Text(
          text = "اشیاء و قفل‌های این بخش",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onBackground,
        )
      }

      items(objectsInZone, key = { it.id }) { obj ->
        val unlocked = engine.isObjectUnlocked(obj, progress)
        val solved = obj.puzzleId != null && obj.puzzleId in progress.solvedPuzzleIds
        val inspected = obj.id in progress.inspectedObjectIds
        EscapeStationRowCard(
          obj = obj,
          isUnlocked = unlocked,
          isSolved = solved,
          isInspected = inspected,
          onClick = { handleObjectTap(obj) },
        )
      }

      // ۷. کوله‌پشتی سرنخ‌های کشف‌شده
      item {
        EscapeClueBagSection(
          clues = collectedClues,
          totalClues = room.totalCluesCount,
          onClueClick = { activeClueDialog = it },
        )
      }

      item { Spacer(Modifier.height(20.dp)) }
    }
  }

  // دیالوگ حل معما و بررسی قفل
  val modalObject = activePuzzleObject
  val modalPuzzle = modalObject?.puzzleId?.let { room.puzzleById(it) }
  if (modalObject != null && modalPuzzle != null) {
    EscapePuzzleModalDialog(
      room = room,
      obj = modalObject,
      puzzle = modalPuzzle,
      progress = progress,
      viewModel = viewModel,
      onDismiss = { activePuzzleObject = null },
      onMoveToUnlockedZone = { zoneId ->
        activePuzzleObject = null
        scope.launch { viewModel.moveToEscapeZone(room, zoneId) }
      },
    )
  }

  // دیالوگ نمایش سرنخ کشف‌شده
  activeClueDialog?.let { clue ->
    AlertDialog(
      modifier = Modifier.testTag("escape_clue_modal"),
      onDismissRequest = { activeClueDialog = null },
      icon = {
        Icon(
          imageVector = Icons.Rounded.Lightbulb,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.tertiary,
        )
      },
      title = {
        Text(text = clue.title, fontWeight = FontWeight.Bold)
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(text = clue.storyText, style = MaterialTheme.typography.bodyMedium)
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
          ) {
            Text(
              text = "نکته ریاضی: ${clue.mathTip}",
              style = MaterialTheme.typography.bodySmall,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.padding(10.dp),
            )
          }
        }
      },
      confirmButton = {
        Button(
          onClick = { activeClueDialog = null },
          modifier = Modifier.heightIn(min = 48.dp),
        ) {
          Text("ثبت در ذهن")
        }
      },
    )
  }

  // تایید شروع مجدد اتاق فرار
  if (showResetConfirm) {
    AlertDialog(
      onDismissRequest = { showResetConfirm = false },
      title = { Text("شروع مجدد اتاق فرار؟", fontWeight = FontWeight.Bold) },
      text = {
        Text("با تایید این گزینه پیشرفت، سرنخ‌ها و زمان این اتاق از نو شروع می‌شوند.")
      },
      confirmButton = {
        Button(
          onClick = {
            showResetConfirm = false
            timerResetTick += 1L
            viewModel.resetEscapeRoom(room)
          },
          modifier = Modifier.heightIn(min = 48.dp).testTag("escape_confirm_reset_button"),
        ) {
          Text("بله، از نو")
        }
      },
      dismissButton = {
        TextButton(
          onClick = { showResetConfirm = false },
          modifier = Modifier.heightIn(min = 48.dp),
        ) {
          Text("انصراف")
        }
      },
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EscapePlayHudHeader(
  room: EscapeRoomDefinition,
  progress: EscapeRoomProgress,
  resetTick: Long,
  onFlushElapsed: (Long) -> Unit,
  onBack: () -> Unit,
  onRequestReset: () -> Unit,
) {
  val scheme = MaterialTheme.colorScheme
  Surface(
    modifier = Modifier.fillMaxWidth().testTag("escape_hud_header"),
    shape = RoundedCornerShape(20.dp),
    color = scheme.surface,
    border = BorderStroke(1.dp, scheme.outline.copy(alpha = 0.65f)),
    tonalElevation = 2.dp,
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.testTag("escape_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "بازگشت",
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = room.roomTitle,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "فصل ${room.chapterNumber}: ${room.chapterTitle}",
            style = MaterialTheme.typography.labelSmall,
            color = scheme.primary,
          )
        }
        IconButton(
          onClick = onRequestReset,
          modifier = Modifier.testTag("escape_reset_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Refresh,
            contentDescription = "شروع مجدد اتاق",
          )
        }
      }

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        StatPill(
          icon = Icons.Rounded.Key,
          text = "قفل‌ها: ${progress.solvedPuzzleIds.size}/${room.totalPuzzlesCount}",
          modifier = Modifier.testTag("escape_puzzles_pill"),
        )
        StatPill(
          icon = Icons.Rounded.Backpack,
          text = "سرنخ: ${progress.collectedClueIds.size}/${room.totalCluesCount}",
        )
        EscapeTimerPill(
          roomId = room.id,
          elapsedBaseMs = progress.elapsedTimeMs,
          isCompleted = progress.isCompleted,
          resetTick = resetTick,
          onFlushElapsed = onFlushElapsed,
        )
        StatPill(
          icon = Icons.Rounded.Star,
          text = "امتیاز: ${progress.finalScore}",
          modifier = Modifier.testTag("escape_score_pill"),
        )
      }
    }
  }
}

@Composable
private fun EscapeTimerPill(
  roomId: String,
  elapsedBaseMs: Long,
  isCompleted: Boolean,
  resetTick: Long,
  onFlushElapsed: (Long) -> Unit,
) {
  var unsavedSeconds by remember(roomId, resetTick) { mutableLongStateOf(0L) }
  val latestCompleted by rememberUpdatedState(isCompleted)
  val latestOnFlush by rememberUpdatedState(onFlushElapsed)

  LaunchedEffect(roomId, isCompleted, resetTick) {
    if (!isCompleted) {
      while (true) {
        delay(1000L)
        unsavedSeconds += 1L
        if (unsavedSeconds >= 5L) {
          val delta = unsavedSeconds * 1000L
          unsavedSeconds = 0L
          latestOnFlush(delta)
        }
      }
    }
  }

  DisposableEffect(roomId, resetTick) {
    onDispose {
      if (unsavedSeconds > 0L && !latestCompleted) {
        val delta = unsavedSeconds * 1000L
        unsavedSeconds = 0L
        latestOnFlush(delta)
      }
    }
  }

  StatPill(
    icon = Icons.Rounded.Schedule,
    text = formatDurationMmSs(elapsedBaseMs + unsavedSeconds * 1000L),
    modifier = Modifier.testTag("escape_timer_pill"),
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EscapeVictorySummaryCard(
  room: EscapeRoomDefinition,
  progress: EscapeRoomProgress,
  onBackToHub: () -> Unit,
  onReplay: () -> Unit,
) {
  val semantic = AppTheme.semanticColors
  val totalAttempts = (progress.correctAnswersCount + progress.wrongAnswersCount).coerceAtLeast(1)
  val accuracyPct = (progress.correctAnswersCount * 100) / totalAttempts

  Surface(
    modifier = Modifier.fillMaxWidth().testTag("escape_victory_card"),
    shape = RoundedCornerShape(22.dp),
    color = semantic.successContainer,
    border = BorderStroke(1.5.dp, semantic.success),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.AutoAwesome,
          contentDescription = null,
          tint = semantic.onSuccessContainer,
        )
        Text(
          text = "تبریک! از «${room.roomTitle}» خارج شدی!",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.ExtraBold,
          color = semantic.onSuccessContainer,
        )
      }
      Text(
        text = room.escapeVictoryStory,
        style = MaterialTheme.typography.bodyMedium,
        color = semantic.onSuccessContainer,
      )
      if (room.badgeTitle.isNotBlank()) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
          border = BorderStroke(1.dp, semantic.success.copy(alpha = 0.45f)),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Verified,
              contentDescription = null,
              tint = semantic.success,
              modifier = Modifier.size(20.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = "نشان ویژه آزاد شد: ${room.badgeTitle}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
              )
              if (room.badgeDescription.isNotBlank()) {
                Text(
                  text = room.badgeDescription,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        StatPill(icon = Icons.Rounded.Star, text = "امتیاز نهایی: ${progress.finalScore}")
        StatPill(icon = Icons.Rounded.CheckCircle, text = "دقت: ${accuracyPct}٪")
        StatPill(icon = Icons.Rounded.Lightbulb, text = "راهنما: ${progress.hintsUsedCount}")
        StatPill(icon = Icons.Rounded.Schedule, text = "زمان: ${formatDurationMmSs(progress.elapsedTimeMs)}")
      }
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(
          onClick = onBackToHub,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.heightIn(min = 48.dp),
        ) {
          Text("فهرست اتاق‌ها")
        }
        OutlinedButton(
          onClick = onReplay,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.heightIn(min = 48.dp),
        ) {
          Text("بازی مجدد")
        }
      }
    }
  }
}

@Composable
private fun EscapeStationRowCard(
  obj: EscapeInteractiveObject,
  isUnlocked: Boolean,
  isSolved: Boolean,
  isInspected: Boolean,
  onClick: () -> Unit,
) {
  val scheme = MaterialTheme.colorScheme
  val semantic = AppTheme.semanticColors

  val statusText =
    when {
      !isUnlocked -> "قفل"
      isSolved -> "حل‌شده"
      obj.kind == EscapeObjectKind.ZONE_DOOR -> "گذرگاه باز (ورود)"
      obj.puzzleId != null -> "آماده حل"
      isInspected -> "بررسی‌شده"
      else -> "سرنخ جدید"
    }

  val badgeColor =
    when {
      !isUnlocked -> scheme.surfaceVariant
      isSolved -> semantic.successContainer
      obj.puzzleId != null -> scheme.primaryContainer
      else -> semantic.infoContainer
    }
  val badgeTextColor =
    when {
      !isUnlocked -> scheme.onSurfaceVariant
      isSolved -> semantic.onSuccessContainer
      obj.puzzleId != null -> scheme.onPrimaryContainer
      else -> semantic.onInfoContainer
    }

  Surface(
    onClick = onClick,
    modifier = Modifier.fillMaxWidth().testTag("station_card_${obj.id}"),
    shape = RoundedCornerShape(16.dp),
    color = scheme.surface,
    border =
      BorderStroke(
        width = 1.dp,
        color = if (isSolved) semantic.success.copy(alpha = 0.6f) else scheme.outline.copy(alpha = 0.65f),
      ),
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = obj.title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = scheme.onSurface,
        )
        Text(
          text = obj.inspectDescription,
          style = MaterialTheme.typography.bodySmall,
          color = scheme.onSurfaceVariant,
        )
      }
      Surface(shape = RoundedCornerShape(10.dp), color = badgeColor) {
        Text(
          text = statusText,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = badgeTextColor,
          modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
        )
      }
    }
  }
}

@Composable
private fun EscapeClueBagSection(
  clues: List<EscapeClue>,
  totalClues: Int,
  onClueClick: (EscapeClue) -> Unit,
) {
  val scheme = MaterialTheme.colorScheme
  Surface(
    modifier = Modifier.fillMaxWidth().testTag("escape_clue_bag"),
    shape = RoundedCornerShape(18.dp),
    color = scheme.surfaceVariant.copy(alpha = 0.55f),
    border = BorderStroke(1.dp, scheme.outline.copy(alpha = 0.6f)),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Backpack,
          contentDescription = null,
          tint = scheme.primary,
        )
        Text(
          text = "کوله‌پشتی سرنخ‌ها (${clues.size} از $totalClues)",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
        )
      }
      if (clues.isEmpty()) {
        Text(
          text = "هنوز سرنخی برنداشته‌ای. تابلوها، میزها و یادداشت‌های داخل اتاق را لمس کن.",
          style = MaterialTheme.typography.bodySmall,
          color = scheme.onSurfaceVariant,
        )
      } else {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(clues, key = { it.id }) { clue ->
            Surface(
              onClick = { onClueClick(clue) },
              shape = RoundedCornerShape(12.dp),
              color = scheme.surface,
              border = BorderStroke(1.dp, scheme.primary.copy(alpha = 0.45f)),
              modifier = Modifier.heightIn(min = 48.dp).testTag("escape_clue_chip_${clue.id}"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Lightbulb,
                  contentDescription = null,
                  tint = scheme.tertiary,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = clue.badgeLabel + ": " + clue.title,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun EscapePuzzleModalDialog(
  room: EscapeRoomDefinition,
  obj: EscapeInteractiveObject,
  puzzle: EscapePuzzle,
  progress: EscapeRoomProgress,
  viewModel: MainViewModel,
  onDismiss: () -> Unit,
  onMoveToUnlockedZone: (String) -> Unit,
) {
  val scope = rememberCoroutineScope()
  val scheme = MaterialTheme.colorScheme
  val semantic = AppTheme.semanticColors

  var selectedOptionIds by remember(puzzle.id) { mutableStateOf<Set<String>>(emptySet()) }
  var numericText by remember(puzzle.id) { mutableStateOf("") }
  var orderedOptionIds by remember(puzzle.id) { mutableStateOf(puzzle.options.map { it.id }) }
  var blankAnswers by remember(puzzle.id) { mutableStateOf<Map<String, String>>(emptyMap()) }
  var lastOutcome by remember(puzzle.id) { mutableStateOf<EscapePuzzleSubmissionOutcome?>(null) }
  var isSubmitting by remember(puzzle.id) { mutableStateOf(false) }

  val isAlreadySolved = puzzle.id in progress.solvedPuzzleIds
  val revealedHintCount = progress.revealedHintCounts[puzzle.id] ?: 0
  val shownHints = puzzle.hints.take(revealedHintCount)

  AlertDialog(
    modifier = Modifier.testTag("escape_puzzle_dialog"),
    onDismissRequest = onDismiss,
    title = {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = puzzle.title,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.ExtraBold,
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = puzzle.subtitle,
            style = MaterialTheme.typography.labelMedium,
            color = scheme.primary,
            modifier = Modifier.weight(1f, fill = false),
          )
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = scheme.tertiaryContainer,
          ) {
            Text(
              text = puzzle.difficultyTierLabel,
              style = MaterialTheme.typography.labelSmall,
              color = scheme.onTertiaryContainer,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
          }
        }
      }
    },
    text = {
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .heightIn(max = 460.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = scheme.secondaryContainer.copy(alpha = 0.55f),
        ) {
          Text(
            text = puzzle.storyPrompt,
            style = MaterialTheme.typography.bodySmall,
            color = scheme.onSecondaryContainer,
            modifier = Modifier.padding(10.dp),
          )
        }

        Text(
          text = puzzle.mathQuestion,
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.SemiBold,
          color = scheme.onSurface,
        )

        puzzle.venn3Spec?.let { spec ->
          Venn3DiagramPreviewCard(spec = spec)
        }

        puzzle.diagram?.let { diag ->
          EscapeMathDiagramCard(diagram = diag)
        }

        // ورودی متناسب با نوع معما
        when (puzzle.inputType) {
          EscapePuzzleInputType.SINGLE_CHOICE -> {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              puzzle.options.forEach { opt ->
                val selected = opt.id in selectedOptionIds
                Surface(
                  onClick = { selectedOptionIds = setOf(opt.id) },
                  shape = RoundedCornerShape(12.dp),
                  color =
                    if (selected) scheme.primaryContainer else scheme.surfaceVariant.copy(alpha = 0.45f),
                  border =
                    BorderStroke(
                      width = if (selected) 1.5.dp else 1.dp,
                      color = if (selected) scheme.primary else scheme.outline.copy(alpha = 0.6f),
                    ),
                  modifier =
                    Modifier
                      .fillMaxWidth()
                      .heightIn(min = 48.dp)
                      .testTag("escape_option_${opt.id}"),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    RadioButton(
                      selected = selected,
                      onClick = null,
                    )
                    Text(
                      text = opt.label,
                      style = MaterialTheme.typography.bodyMedium,
                      fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                    )
                  }
                }
              }
            }
          }

          EscapePuzzleInputType.MULTI_SELECT -> {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              puzzle.options.forEach { opt ->
                val checked = opt.id in selectedOptionIds
                Surface(
                  onClick = {
                    selectedOptionIds =
                      if (checked) selectedOptionIds - opt.id else selectedOptionIds + opt.id
                  },
                  shape = RoundedCornerShape(12.dp),
                  color =
                    if (checked) scheme.primaryContainer else scheme.surfaceVariant.copy(alpha = 0.45f),
                  border =
                    BorderStroke(
                      width = if (checked) 1.5.dp else 1.dp,
                      color = if (checked) scheme.primary else scheme.outline.copy(alpha = 0.6f),
                    ),
                  modifier =
                    Modifier
                      .fillMaxWidth()
                      .heightIn(min = 48.dp)
                      .testTag("escape_option_${opt.id}"),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Checkbox(
                      checked = checked,
                      onCheckedChange = null,
                    )
                    Text(
                      text = opt.label,
                      style = MaterialTheme.typography.bodyMedium,
                      fontWeight = if (checked) FontWeight.Bold else FontWeight.Normal,
                    )
                  }
                }
              }
            }
          }

          EscapePuzzleInputType.NUMERIC_INPUT -> {
            OutlinedTextField(
              value = numericText,
              onValueChange = { numericText = it.take(10) },
              singleLine = true,
              label = {
                Text(
                  if (puzzle.numericUnitLabel.isNotBlank()) {
                    "پاسخ عددی (${puzzle.numericUnitLabel})"
                  } else {
                    "رمز عددی"
                  }
                )
              },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              modifier = Modifier.fillMaxWidth().testTag("escape_numeric_input"),
            )
          }

          EscapePuzzleInputType.ORDERING -> {
            OrderingPuzzleInput(
              options = puzzle.options,
              orderedIds = orderedOptionIds,
              onMove = { fromIndex, toIndex ->
                val mutable = orderedOptionIds.toMutableList()
                if (fromIndex in mutable.indices && toIndex in mutable.indices) {
                  val item = mutable.removeAt(fromIndex)
                  mutable.add(toIndex, item)
                  orderedOptionIds = mutable
                }
              },
            )
          }

          EscapePuzzleInputType.MULTI_BLANK -> {
            MultiBlankPuzzleInput(
              slots = puzzle.blankSlots,
              selectedBySlot = blankAnswers,
              onSelectChoice = { slotId, choiceId ->
                blankAnswers = blankAnswers + (slotId to choiceId)
              },
            )
          }
        }

        // راهنمای مرحله‌ای کارآگاه
        if (shownHints.isNotEmpty()) {
          Surface(
            modifier = Modifier.fillMaxWidth().testTag("escape_hints_box"),
            shape = RoundedCornerShape(12.dp),
            color = semantic.infoContainer,
            border = BorderStroke(1.dp, semantic.info.copy(alpha = 0.5f)),
          ) {
            Column(
              modifier = Modifier.padding(10.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = "راهنمای کارآگاه:",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = semantic.onInfoContainer,
              )
              shownHints.forEachIndexed { idx, hint ->
                Text(
                  text = "${idx + 1}. $hint",
                  style = MaterialTheme.typography.bodySmall,
                  color = semantic.onInfoContainer,
                )
              }
            }
          }
        }

        if (revealedHintCount < puzzle.hints.size && !isAlreadySolved) {
          OutlinedButton(
            onClick = {
              scope.launch { viewModel.requestEscapeHint(room, puzzle.id) }
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.heightIn(min = 48.dp).testTag("escape_hint_button"),
          ) {
            Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(6.dp))
            Text("درخواست راهنمای کارآگاه (-${puzzle.hintPenalty} امتیاز)")
          }
        }

        // بازخورد خطایابی یا اثبات تشریحی کامل
        lastOutcome?.let { outcome ->
          if (outcome.isCorrect) {
            Surface(
              modifier = Modifier.fillMaxWidth().testTag("escape_feedback_success"),
              shape = RoundedCornerShape(14.dp),
              color = semantic.successContainer,
              border = BorderStroke(1.dp, semantic.success),
            ) {
              Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text(
                  text = outcome.feedbackTitle,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.ExtraBold,
                  color = semantic.onSuccessContainer,
                )
                Text(
                  text = outcome.feedbackMessage,
                  style = MaterialTheme.typography.bodySmall,
                  color = semantic.onSuccessContainer,
                )
                outcome.unlockedNextZoneTitle?.let { unlockedZone ->
                  Text(
                    text = "مسیر باز شده: $unlockedZone",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = semantic.onSuccessContainer,
                  )
                }
                outcome.newlyCollectedClue?.let { clue ->
                  Text(
                    text = "سرنخ جدید به کوله‌پشتی اضافه شد: ${clue.title}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = semantic.onSuccessContainer,
                  )
                }
                Text(
                  text = "پاسخ تشریحی گام‌به‌گام:",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = semantic.onSuccessContainer,
                )
                outcome.stepByStepExplanation.forEach { step ->
                  Text(
                    text = "• $step",
                    style = MaterialTheme.typography.bodySmall,
                    color = semantic.onSuccessContainer,
                  )
                }
              }
            }
          } else {
            Surface(
              modifier = Modifier.fillMaxWidth().testTag("escape_feedback_wrong"),
              shape = RoundedCornerShape(14.dp),
              color = scheme.errorContainer,
              border = BorderStroke(1.dp, scheme.error),
            ) {
              Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text(
                  text = outcome.feedbackTitle,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.ExtraBold,
                  color = scheme.onErrorContainer,
                )
                Text(
                  text = outcome.feedbackMessage,
                  style = MaterialTheme.typography.bodySmall,
                  color = scheme.onErrorContainer,
                )
                Text(
                  text = outcome.misconceptionSummary,
                  style = MaterialTheme.typography.labelSmall,
                  color = scheme.onErrorContainer.copy(alpha = 0.9f),
                )
              }
            }
          }
        }

        if (isAlreadySolved && lastOutcome == null) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = semantic.successContainer,
          ) {
            Column(
              modifier = Modifier.padding(10.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = "این قفل قبلاً باز شده است — مرور راه‌حل تشریحی:",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = semantic.onSuccessContainer,
              )
              puzzle.stepByStepExplanation.forEach { step ->
                Text(
                  text = "• $step",
                  style = MaterialTheme.typography.bodySmall,
                  color = semantic.onSuccessContainer,
                )
              }
            }
          }
        }
      }
    },
    confirmButton = {
      val unlockedZoneId = obj.unlocksZoneId
      if (lastOutcome?.isCorrect == true && unlockedZoneId != null) {
        Button(
          onClick = { onMoveToUnlockedZone(unlockedZoneId) },
          modifier = Modifier.heightIn(min = 48.dp).testTag("escape_enter_unlocked_zone_button"),
        ) {
          Text("ورود به بخش بعدی")
        }
      } else if (lastOutcome?.isCorrect == true || isAlreadySolved) {
        Button(
          onClick = onDismiss,
          modifier = Modifier.heightIn(min = 48.dp).testTag("escape_continue_button"),
        ) {
          Text("ادامه کاوش")
        }
      } else {
        Button(
          enabled = !isSubmitting,
          onClick = {
            isSubmitting = true
            scope.launch {
              val outcome =
                viewModel.submitEscapePuzzle(
                  room = room,
                  puzzleId = puzzle.id,
                  selectedOptionIds = selectedOptionIds,
                  numericInputText = numericText,
                  selectedOrderedIds = orderedOptionIds,
                  selectedBlankAnswers = blankAnswers,
                )
              lastOutcome = outcome
              isSubmitting = false
            }
          },
          modifier = Modifier.heightIn(min = 48.dp).testTag("escape_submit_button"),
        ) {
          Text("بررسی و باز کردن قفل")
        }
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.heightIn(min = 48.dp).testTag("escape_close_dialog_button"),
      ) {
        Text("بستن")
      }
    },
  )
}

@Composable
private fun Venn3DiagramPreviewCard(spec: Venn3PreviewSpec) {
  val scheme = MaterialTheme.colorScheme
  val semantic = AppTheme.semanticColors

  Surface(
    modifier = Modifier.fillMaxWidth().testTag("escape_venn3_diagram"),
    shape = RoundedCornerShape(14.dp),
    color = scheme.surface,
    border = BorderStroke(1.dp, scheme.outline.copy(alpha = 0.65f)),
  ) {
    Column(
      modifier = Modifier.padding(10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Canvas(modifier = Modifier.fillMaxWidth().height(132.dp)) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.56f
        val r = (size.minDimension * 0.31f)
        val dx = r * 0.58f
        val dy = r * 0.50f

        val cA = Offset(cx - dx, cy + dy * 0.45f)
        val cB = Offset(cx + dx, cy + dy * 0.45f)
        val cC = Offset(cx, cy - dy * 0.72f)

        drawCircle(scheme.primary.copy(alpha = 0.22f), r, cA)
        drawCircle(scheme.tertiary.copy(alpha = 0.22f), r, cB)
        drawCircle(semantic.info.copy(alpha = 0.22f), r, cC)

        drawCircle(scheme.primary, r, cA, style = Stroke(3f))
        drawCircle(scheme.tertiary, r, cB, style = Stroke(3f))
        drawCircle(semantic.info, r, cC, style = Stroke(3f))
      }
      Text(
        text = "${spec.universalLabel} · ${spec.setALabel} · ${spec.setBLabel} · ${spec.setCLabel}",
        style = MaterialTheme.typography.labelSmall,
        color = scheme.onSurfaceVariant,
      )
      Text(
        text = "اشتراک‌های دوتایی: A∩B=${spec.interAB} ، A∩C=${spec.interAC} ، B∩C=${spec.interBC}",
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = scheme.primary,
      )
    }
  }
}
