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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.CaseRoomStatus
import com.example.domain.model.CrimeSceneDifficulty
import com.example.domain.model.PrerequisiteNode
import com.example.domain.model.TopicMasteryStatus
import com.example.ui.components.CaseRoomStatusChip
import com.example.ui.components.DifficultyTierBadge
import com.example.ui.components.TopicMasteryChip
import com.example.ui.viewmodel.MainUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChapterDetailScreen(
  chapterId: String,
  uiState: MainUiState,
  findPrerequisiteChain: (String) -> List<PrerequisiteNode>,
  onBack: () -> Unit,
  onOpenCrimeCase: (String) -> Unit,
  onOpenTeachCase: (String) -> Unit,
) {
  val curriculum = uiState.curriculum
  val chapter = curriculum?.findChapter(chapterId)
  if (curriculum == null || chapter == null) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      Text("فصل مورد نظر یافت نشد.")
    }
    return
  }

  val allChapterCases = curriculum.casesForChapter(chapterId)
  val teachCases = curriculum.teachCasesForChapter(chapterId)
  var selectedTab by remember { mutableIntStateOf(0) }
  var selectedDifficulty by remember { mutableStateOf<CrimeSceneDifficulty?>(null) }

  val filteredCases =
    remember(allChapterCases, selectedDifficulty) {
      if (selectedDifficulty == null) allChapterCases
      else allChapterCases.filter { it.difficultyTier == selectedDifficulty }
    }

  Column(modifier = Modifier.fillMaxSize()) {
    TopAppBar(
      colors =
        TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.surface,
          titleContentColor = MaterialTheme.colorScheme.onSurface,
          navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
        ),
      title = {
        Text(
          text = chapter.title,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      },
      navigationIcon = {
        IconButton(onClick = onBack, modifier = Modifier.testTag("chapter_back_button")) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت")
        }
      },
    )

    PrimaryTabRow(selectedTabIndex = selectedTab) {
      Tab(
        selected = selectedTab == 0,
        onClick = { selectedTab = 0 },
        text = {
          Text(
            text = "صحنه‌ی جرم (${allChapterCases.size})",
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
          )
        },
        modifier = Modifier.testTag("chapter_tab_cases"),
      )
      Tab(
        selected = selectedTab == 1,
        onClick = { selectedTab = 1 },
        text = {
          Text(
            text = "درسنامه و مثال‌ها",
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
          )
        },
        modifier = Modifier.testTag("chapter_tab_lesson"),
      )
      Tab(
        selected = selectedTab == 2,
        onClick = { selectedTab = 2 },
        text = {
          Text(
            text = "پیش‌نیازها",
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
          )
        },
        modifier = Modifier.testTag("chapter_tab_prereq"),
      )
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
      LazyColumn(
        modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        when (selectedTab) {
          0 -> {
            item {
              LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                  FilterChip(
                    selected = selectedDifficulty == null,
                    onClick = { selectedDifficulty = null },
                    label = { Text("همه (${allChapterCases.size})") },
                    modifier = Modifier.testTag("filter_diff_all"),
                  )
                }
                items(CrimeSceneDifficulty.entries) { diff ->
                  FilterChip(
                    selected = selectedDifficulty == diff,
                    onClick = {
                      selectedDifficulty = if (selectedDifficulty == diff) null else diff
                    },
                    label = { Text(diff.labelFa) },
                    modifier = Modifier.testTag("filter_diff_${diff.name}"),
                  )
                }
              }
            }

            items(filteredCases, key = { it.id }) { crimeCase ->
              val roomItem = uiState.caseRoomById[crimeCase.id]
              val status = roomItem?.status ?: CaseRoomStatus.NEW
              Card(
                onClick = { onOpenCrimeCase(crimeCase.id) },
                modifier = Modifier.fillMaxWidth().testTag("crime_case_${crimeCase.id}"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
              ) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(14.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    DifficultyTierBadge(crimeCase.difficultyTier)
                    CaseRoomStatusChip(status)
                  }
                  Text(
                    text = crimeCase.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text = "${crimeCase.studentPersona} • ${crimeCase.problemStatement}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = "+${crimeCase.difficultyTier.xpReward} امتیاز تجربه",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.primary,
                      fontWeight = FontWeight.SemiBold,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                      Icon(
                        Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                      )
                      Text(
                        text = if (status == CaseRoomStatus.SOLVED) "بازبینی پرونده" else "شروع شکار خطا",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                      )
                    }
                  }
                }
              }
            }

            if (teachCases.isNotEmpty()) {
              item {
                Spacer(Modifier.height(4.dp))
                Text(
                  text = "چالش‌های «به کارآگاه یاد بده» در این فصل",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                )
              }
              items(teachCases, key = { it.id }) { teachCase ->
                val convinced = teachCase.id in uiState.convincedTeachCaseIds
                Card(
                  onClick = { onOpenTeachCase(teachCase.id) },
                  modifier = Modifier.fillMaxWidth().testTag("chapter_teach_${teachCase.id}"),
                  shape = RoundedCornerShape(16.dp),
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                  ) {
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = teachCase.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                      )
                      Text(
                        text = if (convinced) "کارآگاه قانع شده است" else "باور غلط کارآگاه را با مثال نقض اصلاح کن",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    if (convinced) {
                      Icon(
                        Icons.Rounded.CheckCircle,
                        contentDescription = "قانع شده",
                        tint = MaterialTheme.colorScheme.primary,
                      )
                    }
                  }
                }
              }
            }
          }

          1 -> {
            items(chapter.topics, key = { it.id }) { topic ->
              val mastery = uiState.masteryByTopicId[topic.id]
              Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
              ) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(16.dp),
                  verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                      modifier = Modifier.weight(1f),
                    ) {
                      Icon(
                        Icons.Rounded.AutoStories,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                      )
                      Text(
                        text = topic.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                      )
                    }
                    TopicMasteryChip(mastery?.status ?: TopicMasteryStatus.NOT_STARTED)
                  }

                  Text(
                    text = topic.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )

                  topic.lessonSections.forEach { sec ->
                    Surface(
                      shape = RoundedCornerShape(14.dp),
                      color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    ) {
                      Column(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                      ) {
                        Text(
                          text = sec.heading,
                          style = MaterialTheme.typography.titleSmall,
                          fontWeight = FontWeight.Bold,
                        )
                        Text(
                          text = sec.body,
                          style = MaterialTheme.typography.bodySmall,
                        )
                        if (!sec.keyFormula.isNullOrBlank()) {
                          Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                          ) {
                            Text(
                              text = sec.keyFormula,
                              style = MaterialTheme.typography.labelLarge,
                              fontWeight = FontWeight.Bold,
                              color = MaterialTheme.colorScheme.onPrimaryContainer,
                              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                          }
                        }
                      }
                    }
                  }

                  if (topic.workedExamples.isNotEmpty()) {
                    Text(
                      text = "مثال‌های حل‌شده کلیدی",
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                    )
                    topic.workedExamples.forEach { ex ->
                      Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                      ) {
                        Column(
                          modifier = Modifier.fillMaxWidth().padding(12.dp),
                          verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                          Text(
                            text = "${ex.title}: ${ex.problem}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                          )
                          ex.steps.forEachIndexed { idx, step ->
                            Text(
                              text = "${idx + 1}. $step",
                              style = MaterialTheme.typography.bodySmall,
                            )
                          }
                          Text(
                            text = "پاسخ نهایی: ${ex.finalAnswer}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                          )
                          Text(
                            text = "تله رایج: ${ex.commonTrap}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                          )
                        }
                      }
                    }
                  }
                }
              }
            }
          }

          2 -> {
            item {
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(14.dp),
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(Icons.Rounded.Hub, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                  Text(
                    text = "گراف پیش‌نیازهای این فصل: مباحث پایه نهم و یادآوری‌های کوتاه پایه هفتم و هشتم (فقط جهت مرور سریع بدون پوشش کامل کتاب‌های پایه قبل).",
                    style = MaterialTheme.typography.bodySmall,
                  )
                }
              }
            }

            items(chapter.topics, key = { "prereq_${it.id}" }) { topic ->
              val prereqs = findPrerequisiteChain(topic.id)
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
                    text = "پیش‌نیازهای «${topic.title}»",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                  )
                  if (prereqs.isEmpty()) {
                    Text(
                      text = "پیش‌نیاز اضافه‌ای ثبت نشده است.",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  } else {
                    prereqs.forEach { node ->
                      Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                      ) {
                        Column(
                          modifier = Modifier.fillMaxWidth().padding(10.dp),
                          verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                          Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                          ) {
                            Text(
                              text = node.title,
                              style = MaterialTheme.typography.titleSmall,
                              fontWeight = FontWeight.SemiBold,
                              modifier = Modifier.weight(1f),
                            )
                            Surface(
                              shape = RoundedCornerShape(8.dp),
                              color = MaterialTheme.colorScheme.tertiaryContainer,
                            ) {
                              Text(
                                text =
                                  if (node.isQuickReminderOnly) "یادآوری کوتاه پایه ${node.grade}"
                                  else "پایه نهم",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                              )
                            }
                          }
                          if (node.shortReminderText.isNotBlank()) {
                            Text(
                              text = node.shortReminderText,
                              style = MaterialTheme.typography.bodySmall,
                              color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                          }
                        }
                      }
                    }
                  }
                  OutlinedButton(
                    onClick = { selectedTab = 0 },
                    modifier = Modifier.align(Alignment.End),
                  ) {
                    Text("بازگشت به پرونده‌های این فصل")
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
