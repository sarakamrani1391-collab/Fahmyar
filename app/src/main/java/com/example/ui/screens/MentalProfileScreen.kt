package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.DetectiveMood
import com.example.domain.model.TeacherReviewStatus
import com.example.domain.model.ThemePreference
import com.example.ui.components.DetectivePromptCard
import com.example.ui.theme.AppTheme
import com.example.ui.viewmodel.MainUiState
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@Composable
fun MentalProfileScreen(
  uiState: MainUiState,
  viewModel: MainViewModel,
  onOpenAppearanceSettings: () -> Unit,
) {
  if (uiState.isLoading || uiState.curriculum == null) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      CircularProgressIndicator()
    }
    return
  }

  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val summary = remember(uiState) { uiState.buildMentalProfileSummary() }
  val profile = uiState.studentProfile
  var nameInput by remember(profile?.displayName) {
    mutableStateOf(profile?.displayName ?: "دانش‌آموز پایه نهم")
  }
  var pdfStatusMessage by remember { mutableStateOf<String?>(null) }

  val pdfLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.CreateDocument("application/pdf"),
    ) { uri ->
      if (uri != null) {
        scope.launch {
          val result =
            runCatching {
              context.contentResolver.openOutputStream(uri)?.use { out ->
                viewModel.exportMentalProfilePdf(out).getOrThrow()
              } ?: error("دسترسی به مسیر ذخیره‌سازی برقرار نشد.")
            }
          pdfStatusMessage =
            if (result.isSuccess) {
              "فایل PDF یک‌صفحه‌ای شناسنامه ذهنی ذخیره شد. (نکته: شکل‌دهی حروف فارسی و چیدمان راست‌به‌چپ PDF را روی گوشی واقعی نیز کنترل کنید.)"
            } else {
              "خطا در ذخیره PDF: ${result.exceptionOrNull()?.localizedMessage ?: "نامشخص"}"
            }
        }
      }
    }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 720.dp).fillMaxSize().testTag("profile_list"),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item {
        DetectivePromptCard(
          mood = DetectiveMood.EXPLAINING,
          title = "شناسنامه ذهنی من",
          message =
            "نمای علمی و احتمالی از نقاط قوت، الگوهای خطای پرتکرار و هم‌خوانی اطمینان با عملکرد واقعی تو — کاملاً محلی و آفلاین.",
        )
      }

      // خروجی PDF یک‌صفحه‌ای
      item {
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = "گزارش قابل چاپ و اشتراک‌گذاری (PDF یک‌صفحه‌ای)",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
              text =
                "دقت کل: ${summary.overallAccuracyPercent}٪ | پرونده‌های حل‌شده: ${summary.solvedCasesCount} | چالش‌های قانع‌کردن: ${summary.convincedCasesCount}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Button(
              onClick = { pdfLauncher.launch("shenasnameh_zehni_math9.pdf") },
              modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("profile_export_pdf_button"),
            ) {
              Icon(Icons.Rounded.PictureAsPdf, contentDescription = null)
              Spacer(Modifier.widthIn(min = 8.dp))
              Text("دریافت خروجی PDF شناسنامه ذهنی")
            }
            if (pdfStatusMessage != null) {
              Text(
                text = pdfStatusMessage!!,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }
          }
        }
      }

      // ۳ سوءبرداشت پرتکرار (احتمالی)
      item {
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = "۳ سوءبرداشت پرتکرار (تشخیص احتمالی)",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
            if (summary.topMisconceptions.isEmpty()) {
              Text(
                text = "هنوز شواهدی از خطای تکرارشونده تأییدشده ثبت نشده است.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            } else {
              summary.topMisconceptions.forEachIndexed { idx, sig ->
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                ) {
                  Column(
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Text(
                      text = "${idx + 1}. ${sig.title}",
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                      text = "${sig.statusLabel} (تعداد مشاهده: ${sig.evidenceCount})",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.primary,
                    )
                  }
                }
              }
            }
          }
        }
      }

      // نقاط قوت، نقاط نیازمند تمرین و تحلیل ماتریس اطمینان
      item {
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = "نقاط قوت و مباحث نیازمند تمرین",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text =
                if (summary.strengthTopics.isEmpty()) "نقاط قوت: هنوز مبحثی به تسلط چندجلسه‌ای نرسیده است."
                else "نقاط قوت (تسلط پایدار): ${summary.strengthTopics.joinToString("، ")}",
              style = MaterialTheme.typography.bodySmall,
            )
            Text(
              text =
                if (summary.needsPracticeTopics.isEmpty()) "نیازمند تمرین: مورد فوری ثبت نشده است."
                else "نیازمند تمرین / مرور: ${summary.needsPracticeTopics.joinToString("، ")}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (summary.confidenceCalibrationNotes.isNotEmpty()) {
              Text(
                text = "تحلیل ماتریس اطمینان (۳×۲):",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
              )
              summary.confidenceCalibrationNotes.forEach { note ->
                Text(
                  text = "• $note",
                  style = MaterialTheme.typography.bodySmall,
                )
              }
            }
          }
        }
      }

      // نشان‌های یادگیری واقعی
      item {
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = "نشان‌های دستاورد (${profile?.totalXp ?: 0} امتیاز • سطح ${profile?.level ?: 1})",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
            uiState.badges.forEach { badge ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(
                  Icons.Rounded.MilitaryTech,
                  contentDescription = null,
                  tint = if (badge.isUnlocked) AppTheme.semanticColors.success else MaterialTheme.colorScheme.outline,
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "${badge.title} (${badge.progressCurrent}/${badge.progressTarget})",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                  )
                  Text(
                    text = badge.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      }

      // ویرایش نام، انتخاب تم و حالت بررسی معلم / پیش‌نویس
      item {
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
              text = "تنظیمات کاربری و بررسی معلم",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              OutlinedTextField(
                value = nameInput,
                onValueChange = { nameInput = it },
                label = { Text("نام دانش‌آموز در گزارش PDF") },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("profile_name_input"),
              )
              OutlinedButton(
                onClick = { viewModel.updateDisplayName(nameInput) },
                modifier = Modifier.heightIn(min = 48.dp).testTag("profile_save_name_button"),
              ) {
                Text("ذخیره")
              }
            }

            Surface(
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                val modeText =
                  when (uiState.themePreference) {
                    ThemePreference.LIGHT -> "روشن"
                    ThemePreference.DARK -> "تاریک"
                    ThemePreference.SYSTEM -> "هماهنگ با سیستم"
                  }
                Text(
                  text = "شخصی‌سازی ظاهر برنامه",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = "تم: ${uiState.colorTheme.titleFa} • نمایش: $modeText • فونت: ${uiState.fontScaleLevel.labelFa}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(
                  onClick = onOpenAppearanceSettings,
                  modifier =
                    Modifier.fillMaxWidth()
                      .heightIn(min = 48.dp)
                      .testTag("profile_open_appearance_button"),
                ) {
                  Icon(Icons.Rounded.Palette, contentDescription = null)
                  Spacer(Modifier.widthIn(min = 8.dp))
                  Text("شخصی‌سازی تم رنگی، تاریک/روشن و فونت")
                }
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "حالت توسعه / بررسی معلم",
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = FontWeight.SemiBold,
                )
                Text(
                  text = "نمایش سوءبرداشت‌های پیش‌نویس و امکان تأیید محلی توسط معلم ریاضی",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Switch(
                checked = uiState.devShowDraftMisconceptions,
                onCheckedChange = { viewModel.setDevShowDraftMisconceptions(it) },
                modifier = Modifier.testTag("profile_dev_drafts_switch"),
              )
            }

            if (uiState.devShowDraftMisconceptions) {
              Spacer(Modifier.height(4.dp))
              Text(
                text = "فهرست کاتالوگ سوءبرداشت‌ها (تأیید معلم):",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
              )
              uiState.curriculum.misconceptionCatalog.forEach { misc ->
                val isBaseApproved = misc.reviewStatus == TeacherReviewStatus.TEACHER_APPROVED
                val isApprovedNow =
                  isBaseApproved || misc.id in uiState.approvedMisconceptionOverrides
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = misc.title,
                      style = MaterialTheme.typography.bodySmall,
                      fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                      text =
                        if (isApprovedNow) "وضعیت: تأییدشده معلم"
                        else "وضعیت: پیش‌نویس (DRAFT)",
                      style = MaterialTheme.typography.labelSmall,
                      color =
                        if (isApprovedNow) AppTheme.semanticColors.success
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  if (!isBaseApproved) {
                    Switch(
                      checked = misc.id in uiState.approvedMisconceptionOverrides,
                      onCheckedChange = { checked ->
                        viewModel.toggleTeacherApproval(misc.id, checked)
                      },
                      modifier = Modifier.testTag("approve_misc_${misc.id}"),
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
}
