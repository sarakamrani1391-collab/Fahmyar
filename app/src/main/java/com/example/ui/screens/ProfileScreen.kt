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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.ThemePreference
import com.example.ui.theme.ClueGoldContainer
import com.example.ui.theme.ClueGoldTertiary
import com.example.ui.theme.OliveDeep
import com.example.ui.theme.StatusSuccess
import com.example.ui.viewmodel.MainUiState

@Composable
fun ProfileScreen(
  uiState: MainUiState,
  onUpdateName: (String) -> Unit,
  onSetTheme: (ThemePreference) -> Unit,
  onSetShowHints: (Boolean) -> Unit,
  onSetAutoWifi: (Boolean) -> Unit,
  onSetUpdateUrl: (String) -> Unit,
  onTriggerUpdate: () -> Unit,
  onClearUpdateStatus: () -> Unit,
) {
  val profile = uiState.userProfile
  var nameDraft by remember(profile?.displayName) { mutableStateOf(profile?.displayName ?: "") }
  var urlDraft by remember(uiState.contentUpdateUrl) { mutableStateOf(uiState.contentUpdateUrl) }

  LaunchedEffect(profile?.displayName) {
    if (profile != null && nameDraft.isBlank()) nameDraft = profile.displayName
  }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Text(
          text = "پروفایل دانش‌آموز و تنظیمات",
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold,
        )
      }

      // پروفایل محلی تک‌کاربره (بدون نیاز به شماره یا ورود ابری)
      item {
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
              Text("پروفایل محلی (ذخیره روی دستگاه)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Text(
              text = "رتبه: ${profile?.detectiveRankTitle ?: "کارآگاه تازه‌کار"} (سطح ${profile?.detectiveLevel ?: 1}) • ${profile?.totalXp ?: 0} XP",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.SemiBold,
            )
            OutlinedTextField(
              value = nameDraft,
              onValueChange = { nameDraft = it },
              label = { Text("نام دانش‌آموز") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("profile_name_input"),
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = profile?.gradeName ?: "پایه نهم متوسطه اول",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Button(
                onClick = { onUpdateName(nameDraft) },
                enabled = nameDraft.isNotBlank(),
                modifier = Modifier.testTag("save_name_button"),
              ) {
                Text("ذخیره نام")
              }
            }
          }
        }
      }

      // نشان‌ها و دستاوردهای واقعی
      item {
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = ClueGoldTertiary)
              Text(
                text = "نشان‌ها و دستاوردها (${uiState.achievements.count { it.isUnlocked }} از ${uiState.achievements.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
              )
            }
            uiState.achievements.forEach { badge ->
              val frac = (badge.progressCurrent.toFloat() / badge.progressTarget.coerceAtLeast(1)).coerceIn(0f, 1f)
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (badge.isUnlocked) ClueGoldContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
              ) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                      if (badge.isUnlocked) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = StatusSuccess, modifier = Modifier.size(16.dp))
                      }
                      Text(
                        text = badge.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (badge.isUnlocked) OliveDeep else MaterialTheme.colorScheme.onSurface,
                      )
                    }
                    Text("+${badge.xpReward} XP", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                  }
                  Text(text = badge.description, style = MaterialTheme.typography.bodySmall)
                  LinearProgressIndicator(
                    progress = { frac },
                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(4.dp)),
                  )
                }
              }
            }
          }
        }
      }

      // ظاهر و راهنمایی یادگیری
      item {
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("ظاهر و تنظیمات یادگیری", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              ThemePreference.entries.forEach { pref ->
                FilterChip(
                  selected = uiState.themePreference == pref,
                  onClick = { onSetTheme(pref) },
                  label = { Text(pref.labelFa) },
                  modifier = Modifier.testTag("theme_chip_${pref.name}"),
                )
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text("نمایش راهنمای مرحله‌ای در تمرین هدایت‌شده", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Text("در آزمون‌های مستقل همیشه غیرفعال است.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
              Switch(
                checked = uiState.showStepHints,
                onCheckedChange = onSetShowHints,
                modifier = Modifier.testTag("switch_step_hints"),
              )
            }
          }
        }
      }

      // مدیریت آفلاین و به‌روزرسانی امن محتوای آموزشی (HTTPS JSON Pack)
      item {
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Rounded.CloudSync, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
              Text("بسته محتوای آفلاین و به‌روزرسانی امن", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
            val ver = uiState.contentVersion
            Text(
              text = "نسخه فعال: ${ver?.versionName ?: "1.0.0"} • ${ver?.statusMessage ?: "نسخه آفلاین داخلی"}",
              style = MaterialTheme.typography.bodySmall,
            )
            if (ver != null) {
              Text(
                text = "SHA-256: ${ver.checksumSha256.take(18)}...",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }

            OutlinedTextField(
              value = urlDraft,
              onValueChange = { urlDraft = it },
              label = { Text("نشانی HTTPS فهرست بسته محتوا (manifest.json)") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("update_url_input"),
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("بررسی خودکار فقط هنگام اتصال Wi-Fi", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
              Switch(
                checked = uiState.autoWifiUpdate,
                onCheckedChange = onSetAutoWifi,
                modifier = Modifier.testTag("switch_wifi_update"),
              )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              OutlinedButton(
                onClick = { onSetUpdateUrl(urlDraft) },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("save_url_button"),
              ) {
                Text("ثبت نشانی")
              }
              Button(
                onClick = {
                  onSetUpdateUrl(urlDraft)
                  onClearUpdateStatus()
                  onTriggerUpdate()
                },
                enabled = !uiState.isUpdatingContent,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("check_update_button"),
              ) {
                if (uiState.isUpdatingContent) {
                  CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                  Spacer(Modifier.width(6.dp))
                }
                Text("بررسی و دریافت")
              }
            }

            uiState.updateStatusMessage?.let { msg ->
              Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                Text(
                  text = msg,
                  style = MaterialTheme.typography.bodySmall,
                  modifier = Modifier.fillMaxWidth().padding(10.dp),
                )
              }
            }
          }
        }
      }

      item { Spacer(Modifier.height(12.dp)) }
    }
  }
}
