package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.HourglassEmpty
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.DetectiveMood
import com.example.domain.model.EscapeRoomDefinition
import com.example.domain.model.EscapeRoomProgress
import com.example.ui.components.DetectivePromptCard
import com.example.ui.components.EscapeRoomChapterBadgeArt
import com.example.ui.components.StatPill
import com.example.ui.theme.AppTheme
import com.example.ui.viewmodel.MainUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EscapeRoomsHubScreen(
  uiState: MainUiState,
  onOpenRoom: (String) -> Unit,
) {
  val rooms = uiState.escapeRooms
  val progressById = uiState.escapeRoomProgressById
  var upcomingRoomInfo by remember { mutableStateOf<EscapeRoomDefinition?>(null) }

  val playableCount = rooms.count { it.isPlayable }
  val completedCount = rooms.count { progressById[it.id]?.isCompleted == true }
  val totalEscapeScore =
    progressById.values.sumOf { maxOf(it.bestScore, it.finalScore) }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier =
        Modifier
          .fillMaxSize()
          .widthIn(max = 760.dp)
          .testTag("escape_rooms_hub_list"),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        EscapeHubHeroBanner(
          playableCount = playableCount,
          totalChaptersCount = rooms.size,
          completedCount = completedCount,
          totalScore = totalEscapeScore,
        )
      }

      item {
        DetectivePromptCard(
          mood = if (completedCount > 0) DetectiveMood.CONVINCED else DetectiveMood.CLUE,
          title = "اتاق‌های فرار ریاضی پایه نهم",
          message =
            "در هر ۸ اتاق فرار، وارد یک فضای ایزومتریک ۲.۵ بعدی منحصربه‌فرد می‌شوی، سرنخ‌ها را جمع‌آوری می‌کنی و با حل معماهای مفهومی و تکمیلی هر فصل نشان افتخار کارآگاه را می‌گیری.",
        )
      }

      val playableRooms = rooms.filter { it.isPlayable }
      val upcomingRooms = rooms.filter { !it.isPlayable }

      item {
        Text(
          text =
            if (upcomingRooms.isEmpty()) {
              "تمام $playableCount اتاق فرار ریاضی نهم (آماده کاوش)"
            } else {
              "اتاق‌های فرار فعال (قابل کاوش کامل)"
            },
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onBackground,
        )
      }

      items(playableRooms, key = { it.id }) { room ->
        FeaturedPlayableEscapeRoomCard(
          room = room,
          progress = progressById[room.id],
          onOpenRoom = { onOpenRoom(room.id) },
        )
      }

      if (upcomingRooms.isNotEmpty()) {
        item {
          Spacer(Modifier.height(4.dp))
          Text(
            text = "اتاق‌های فرار فصل‌های بعدی (در حال ساخت)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
          )
        }

        items(upcomingRooms, key = { it.id }) { room ->
          UpcomingEscapeRoomCard(
            room = room,
            onClick = { upcomingRoomInfo = room },
          )
        }
      }

      item { Spacer(Modifier.height(16.dp)) }
    }
  }

  upcomingRoomInfo?.let { previewRoom ->
    AlertDialog(
      onDismissRequest = { upcomingRoomInfo = null },
      title = {
        Text(
          text = "فصل ${previewRoom.chapterNumber}: ${previewRoom.chapterTitle}",
          fontWeight = FontWeight.Bold,
        )
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = previewRoom.roomTitle,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = previewRoom.storyIntro,
            style = MaterialTheme.typography.bodyMedium,
          )
          Text(
            text =
              "این اتاق فرار به‌زودی در به‌روزرسانی بعدی با معماهای اختصاصی این فصل فعال خواهد شد.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      },
      confirmButton = {
        TextButton(onClick = { upcomingRoomInfo = null }) {
          Text("متوجه شدم")
        }
      },
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EscapeHubHeroBanner(
  playableCount: Int,
  totalChaptersCount: Int,
  completedCount: Int,
  totalScore: Int,
) {
  val scheme = MaterialTheme.colorScheme
  Surface(
    modifier = Modifier.fillMaxWidth().testTag("escape_hub_banner"),
    shape = RoundedCornerShape(24.dp),
    color = scheme.primaryContainer,
    border = BorderStroke(1.dp, scheme.primary.copy(alpha = 0.25f)),
  ) {
    Column(
      modifier =
        Modifier
          .background(
            Brush.linearGradient(
              listOf(
                scheme.primaryContainer,
                scheme.secondaryContainer.copy(alpha = 0.85f),
              )
            )
          )
          .padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = scheme.primary,
        ) {
          Icon(
            imageVector = Icons.Rounded.Explore,
            contentDescription = null,
            tint = scheme.onPrimary,
            modifier = Modifier.padding(10.dp).size(26.dp),
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "اتاق‌های فرار کارآگاه",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = scheme.onPrimaryContainer,
          )
          Text(
            text = "پوشش کامل ۸ فصل کتاب ریاضی پایه نهم",
            style = MaterialTheme.typography.bodySmall,
            color = scheme.onPrimaryContainer.copy(alpha = 0.85f),
          )
        }
      }

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        StatPill(icon = Icons.Rounded.Key, text = "$playableCount از $totalChaptersCount اتاق آماده")
        StatPill(icon = Icons.Rounded.CheckCircle, text = "$completedCount اتاق تکمیل‌شده")
        StatPill(icon = Icons.Rounded.EmojiEvents, text = "$completedCount نشان کسب‌شده")
        StatPill(icon = Icons.Rounded.Star, text = "مجموع بهترین امتیاز: $totalScore")
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FeaturedPlayableEscapeRoomCard(
  room: EscapeRoomDefinition,
  progress: EscapeRoomProgress?,
  onOpenRoom: () -> Unit,
) {
  val scheme = MaterialTheme.colorScheme
  val semantic = AppTheme.semanticColors
  val solvedCount = progress?.solvedPuzzleIds?.size ?: 0
  val totalPuzzles = room.totalPuzzlesCount.coerceAtLeast(1)
  val fraction = (solvedCount.toFloat() / totalPuzzles).coerceIn(0f, 1f)
  val progressPct = ((solvedCount * 100) / totalPuzzles).coerceIn(0, 100)
  val isCompleted = progress?.isCompleted == true
  val hasStarted = (progress?.startedAtMs ?: 0L) > 0L
  val displayedBest = progress?.let { maxOf(it.bestScore, it.finalScore) } ?: 0

  Surface(
    modifier = Modifier.fillMaxWidth().testTag("escape_room_card_${room.id}"),
    shape = RoundedCornerShape(24.dp),
    color = scheme.surface,
    border =
      BorderStroke(
        width = 1.6.dp,
        color = if (isCompleted) semantic.success else scheme.primary.copy(alpha = 0.55f),
      ),
    tonalElevation = 4.dp,
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        EscapeRoomChapterBadgeArt(visualTheme = room.visualTheme, isCompleted = isCompleted)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = scheme.primaryContainer,
              modifier = Modifier.align(Alignment.CenterVertically),
            ) {
              Text(
                text = "فصل ${room.chapterNumber} · ${room.chapterTitle}",
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onPrimaryContainer,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
            Surface(
              shape = RoundedCornerShape(8.dp),
              color =
                if (isCompleted) semantic.successContainer else semantic.infoContainer,
              modifier = Modifier.align(Alignment.CenterVertically),
            ) {
              Text(
                text = if (isCompleted) "تکمیل‌شده" else "قابل بازی کامل",
                style = MaterialTheme.typography.labelSmall,
                color =
                  if (isCompleted) semantic.onSuccessContainer else semantic.onInfoContainer,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = scheme.tertiaryContainer,
              modifier = Modifier.align(Alignment.CenterVertically),
            ) {
              Text(
                text = room.difficultyLabel,
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onTertiaryContainer,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
          }
          Text(
            text = room.roomTitle,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = scheme.onSurface,
          )
        }
      }

      Text(
        text = room.storyIntro,
        style = MaterialTheme.typography.bodyMedium,
        color = scheme.onSurfaceVariant,
      )

      if (isCompleted && room.badgeTitle.isNotBlank()) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = semantic.successContainer.copy(alpha = 0.72f),
          border = BorderStroke(1.dp, semantic.success.copy(alpha = 0.45f)),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Verified,
              contentDescription = null,
              tint = semantic.onSuccessContainer,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = "نشان دریافت‌شده: ${room.badgeTitle}",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = semantic.onSuccessContainer,
            )
          }
        }
      }

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        StatPill(icon = Icons.Rounded.Key, text = "$solvedCount از $totalPuzzles قفل (${progressPct}٪)")
        StatPill(
          icon = Icons.Rounded.Schedule,
          text =
            if (progress != null && progress.elapsedTimeMs > 0L) {
              "زمان: ${formatDurationMmSs(progress.elapsedTimeMs)}"
            } else {
              "زمان تخمینی: ${room.estimatedMinutes} دقیقه"
            },
        )
        if (displayedBest > 0) {
          StatPill(icon = Icons.Rounded.AutoAwesome, text = "بهترین امتیاز: $displayedBest")
        }
      }

      LinearProgressIndicator(
        progress = { fraction },
        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
        color = if (isCompleted) semantic.success else scheme.primary,
        trackColor = scheme.surfaceVariant,
      )

      Button(
        onClick = onOpenRoom,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("escape_room_open_${room.id}"),
      ) {
        Text(
          text =
            when {
              isCompleted -> "ورود مجدد و مرور اتاق"
              hasStarted -> "ادامه کاوش اتاق فرار"
              else -> "شروع مأموریت اتاق فرار"
            },
          fontWeight = FontWeight.Bold,
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UpcomingEscapeRoomCard(
  room: EscapeRoomDefinition,
  onClick: () -> Unit,
) {
  val scheme = MaterialTheme.colorScheme
  val semantic = AppTheme.semanticColors

  Surface(
    onClick = onClick,
    modifier = Modifier.fillMaxWidth().testTag("escape_room_card_${room.id}"),
    shape = RoundedCornerShape(18.dp),
    color = scheme.surface,
    border = BorderStroke(1.dp, scheme.outline.copy(alpha = 0.65f)),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = scheme.surfaceVariant,
        modifier = Modifier.size(48.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Rounded.Lock,
            contentDescription = "به‌زودی",
            tint = scheme.onSurfaceVariant,
          )
        }
      }

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = "فصل ${room.chapterNumber}: ${room.chapterTitle}",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = scheme.primary,
            modifier = Modifier.align(Alignment.CenterVertically),
          )
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = semantic.warningContainer,
            modifier = Modifier.align(Alignment.CenterVertically),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.HourglassEmpty,
                contentDescription = null,
                tint = semantic.onWarningContainer,
                modifier = Modifier.size(12.dp),
              )
              Text(
                text = room.comingSoonBadge,
                style = MaterialTheme.typography.labelSmall,
                color = semantic.onWarningContainer,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
        Text(
          text = room.roomTitle,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = scheme.onSurface,
        )
        Text(
          text = room.tagline,
          style = MaterialTheme.typography.bodySmall,
          color = scheme.onSurfaceVariant,
        )
      }
    }
  }
}

fun formatDurationMmSs(durationMs: Long): String {
  val totalSeconds = (durationMs / 1000L).coerceAtLeast(0L)
  val minutes = totalSeconds / 60L
  val seconds = totalSeconds % 60L
  return "%02d:%02d".format(minutes, seconds)
}
