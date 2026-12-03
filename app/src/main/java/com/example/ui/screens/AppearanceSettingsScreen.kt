package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.AppColorTheme
import com.example.domain.model.FontScaleLevel
import com.example.domain.model.ThemePreference
import com.example.ui.theme.AppTheme
import com.example.ui.theme.themePaletteFor
import com.example.ui.viewmodel.MainUiState
import com.example.ui.viewmodel.MainViewModel
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AppearanceSettingsScreen(
  uiState: MainUiState,
  viewModel: MainViewModel,
  onBack: () -> Unit,
) {
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val isDark = AppTheme.isDark

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    topBar = {
      TopAppBar(
        modifier = Modifier.testTag("appearance_top_bar"),
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
          ),
        title = {
          Text(
            text = "شخصی‌سازی برنامه",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        },
        navigationIcon = {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("appearance_back_button"),
          ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت")
          }
        },
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier.widthIn(max = 720.dp).fillMaxSize().testTag("appearance_settings_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // بخش ۱: شش تم رنگی با پیش‌نمایش
        item {
          Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Palette,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "تم رنگی برنامه",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text = "یکی از ۶ پالت رنگی هماهنگ را انتخاب کن تا بلافاصله در کل برنامه اعمال شود.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }

              BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val columns =
                  when {
                    maxWidth >= 580.dp -> 3
                    maxWidth >= 300.dp -> 2
                    else -> 1
                  }
                val rows = AppColorTheme.entries.chunked(columns)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                  rows.forEach { rowThemes ->
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                      rowThemes.forEach { theme ->
                        ThemePalettePreviewCard(
                          theme = theme,
                          isSelected = uiState.colorTheme == theme,
                          isDarkPreview = isDark,
                          onClick = { viewModel.setColorTheme(theme) },
                          modifier = Modifier.weight(1f),
                        )
                      }
                      repeat(columns - rowThemes.size) {
                        Spacer(modifier = Modifier.weight(1f))
                      }
                    }
                  }
                }
              }
            }
          }
        }

        // بخش ۲: حالت روشن، تاریک یا هماهنگ با سیستم
        item {
          Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Text(
                text = "حالت نمایش",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "نمایش روشن، تاریک یا هماهنگ با تنظیمات سیستم گوشی را انتخاب کن.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                ThemeModeOptionCard(
                  pref = ThemePreference.LIGHT,
                  label = "روشن",
                  icon = Icons.Rounded.LightMode,
                  selected = uiState.themePreference == ThemePreference.LIGHT,
                  onClick = { viewModel.setThemePreference(ThemePreference.LIGHT) },
                )
                ThemeModeOptionCard(
                  pref = ThemePreference.DARK,
                  label = "تاریک",
                  icon = Icons.Rounded.DarkMode,
                  selected = uiState.themePreference == ThemePreference.DARK,
                  onClick = { viewModel.setThemePreference(ThemePreference.DARK) },
                )
                ThemeModeOptionCard(
                  pref = ThemePreference.SYSTEM,
                  label = "هماهنگ با سیستم",
                  icon = Icons.Rounded.BrightnessAuto,
                  selected = uiState.themePreference == ThemePreference.SYSTEM,
                  onClick = { viewModel.setThemePreference(ThemePreference.SYSTEM) },
                )
              }
            }
          }
        }

        // بخش ۳: تنظیم اندازه فونت با پیش‌نمایش زنده
        item {
          Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.FormatSize,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "اندازه فونت",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text = "سطح فعلی: ${uiState.fontScaleLevel.labelFa}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                  )
                }
              }

              // پیش‌نمایش زنده با فونت و تم فعلی
              Surface(
                modifier = Modifier.fillMaxWidth().testTag("appearance_font_live_preview"),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
              ) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(14.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Text(
                    text = "پیش‌نمایش زنده: اتحاد مربع دوجمله‌ای",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = "با انتخاب اندازه مناسب، خواندن درس‌نامه‌ها، تمرین‌ها و سرنخ‌های کارآگاه در تمام صفحات راحت‌تر می‌شود.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                  ) {
                    Text(
                      text = "(a + b)² = a² + 2ab + b²",
                      style = MaterialTheme.typography.labelLarge,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.onPrimaryContainer,
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                  }
                }
              }

              val levels = FontScaleLevel.entries
              val sliderIndex = levels.indexOf(uiState.fontScaleLevel).coerceAtLeast(0).toFloat()
              Slider(
                value = sliderIndex,
                onValueChange = { raw ->
                  val idx = raw.roundToInt().coerceIn(0, levels.lastIndex)
                  viewModel.setFontScaleLevel(levels[idx])
                },
                valueRange = 0f..levels.lastIndex.toFloat(),
                steps = levels.size - 2,
                colors =
                  SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                  ),
                modifier = Modifier.fillMaxWidth().testTag("font_scale_slider"),
              )

              FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                levels.forEach { level ->
                  val selected = uiState.fontScaleLevel == level
                  FilterChip(
                    selected = selected,
                    onClick = { viewModel.setFontScaleLevel(level) },
                    label = { Text(level.labelFa) },
                    colors =
                      FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                      ),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("font_scale_${level.name}"),
                  )
                }
              }
            }
          }
        }

        // بخش ۴: دکمه بازگردانی به حالت پیش‌فرض
        item {
          Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              OutlinedButton(
                onClick = {
                  viewModel.resetAppearanceDefaults()
                  scope.launch {
                    snackbarHostState.showSnackbar("تنظیمات ظاهری به حالت پیش‌فرض بازگردانی شد.")
                  }
                },
                modifier =
                  Modifier.fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("appearance_reset_default_button"),
              ) {
                Icon(Icons.Rounded.RestartAlt, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("بازگردانی تنظیمات به حالت پیش‌فرض")
              }
              Text(
                text = "تغییر ظاهر، تم یا اندازه فونت باعث حذف امتیازها، پیشرفت درس‌ها، پاسخ آزمون‌ها و پرونده‌های شما نمی‌شود.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ThemePalettePreviewCard(
  theme: AppColorTheme,
  isSelected: Boolean,
  isDarkPreview: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = themePaletteFor(theme)
  val scheme = palette.colorScheme(isDarkPreview)
  val borderStroke =
    if (isSelected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
    else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

  Surface(
    onClick = onClick,
    modifier = modifier.heightIn(min = 128.dp).testTag("color_theme_${theme.name}"),
    shape = RoundedCornerShape(16.dp),
    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
    border = borderStroke,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(10.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      // پیش‌نمایش مینیاتوری رنگ‌های واقعی تم
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(scheme.background)
            .border(1.dp, scheme.outline, RoundedCornerShape(12.dp))
            .padding(6.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxSize(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Box(
            modifier =
              Modifier.weight(1f)
                .height(34.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(scheme.surface)
                .border(0.75.dp, scheme.outline.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                .padding(horizontal = 6.dp),
            contentAlignment = Alignment.CenterStart,
          ) {
            Row(
              horizontalArrangement = Arrangement.spacedBy(4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              SwatchDot(scheme.primary)
              SwatchDot(scheme.secondary)
              SwatchDot(scheme.tertiary)
              Spacer(Modifier.width(2.dp))
              Box(
                modifier =
                  Modifier.weight(1f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(scheme.primaryContainer),
              )
            }
          }
          Box(
            modifier =
              Modifier.size(22.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(scheme.primary),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = theme.titleFa,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        if (isSelected) {
          Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = "انتخاب‌شده",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
        }
      }
      Text(
        text = theme.subtitleFa,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun SwatchDot(color: Color) {
  Box(
    modifier =
      Modifier.size(12.dp)
        .clip(CircleShape)
        .background(color),
  )
}

@Composable
private fun ThemeModeOptionCard(
  pref: ThemePreference,
  label: String,
  icon: ImageVector,
  selected: Boolean,
  onClick: () -> Unit,
) {
  Surface(
    onClick = onClick,
    modifier = Modifier.heightIn(min = 48.dp).testTag("theme_mode_${pref.name}"),
    shape = RoundedCornerShape(14.dp),
    color =
      if (selected) MaterialTheme.colorScheme.primaryContainer
      else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
    border =
      if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
      else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint =
          if (selected) MaterialTheme.colorScheme.onPrimaryContainer
          else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(18.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        color =
          if (selected) MaterialTheme.colorScheme.onPrimaryContainer
          else MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}
