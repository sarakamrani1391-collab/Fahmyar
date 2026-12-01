package com.example.ui.navigation

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.domain.model.PracticeMode
import com.example.domain.model.ThemePreference
import com.example.ui.screens.CaseDetailScreen
import com.example.ui.screens.ChapterTopicsScreen
import com.example.ui.screens.DetectiveScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SubjectsScreen
import com.example.ui.screens.TopicLearningScreen
import com.example.ui.viewmodel.MainUiState
import com.example.ui.viewmodel.MainViewModel
import kotlinx.serialization.Serializable

@Serializable object HomeRoute

@Serializable object SubjectsRoute

@Serializable data class ChapterTopicsRoute(val subjectId: String)

@Serializable
data class TopicLearningRoute(
  val subjectId: String,
  val topicId: String,
  val initialTabIndex: Int = 0,
  val initialMode: String? = null,
)

@Serializable object DetectiveRoute

@Serializable data class CaseDetailRoute(val caseId: String)

@Serializable object ReportsRoute

@Serializable object ProfileRoute

private data class TopLevelDestination(
  val label: String,
  val icon: ImageVector,
  val route: Any,
  val testTag: String,
)

private val topLevelDestinations =
  listOf(
    TopLevelDestination("خانه", Icons.Rounded.Home, HomeRoute, "nav_home"),
    TopLevelDestination("درس‌ها", Icons.Rounded.MenuBook, SubjectsRoute, "nav_subjects"),
    TopLevelDestination("کارآگاه", Icons.Rounded.Search, DetectiveRoute, "nav_detective"),
    TopLevelDestination("گزارش من", Icons.Rounded.Analytics, ReportsRoute, "nav_reports"),
    TopLevelDestination("پروفایل", Icons.Rounded.Person, ProfileRoute, "nav_profile"),
  )

@Composable
fun AppNavigation(
  uiState: MainUiState,
  viewModel: MainViewModel,
) {
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentDest = backStackEntry?.destination

  val showTopLevelNav =
    currentDest == null ||
      currentDest.hasRoute<HomeRoute>() ||
      currentDest.hasRoute<SubjectsRoute>() ||
      currentDest.hasRoute<DetectiveRoute>() ||
      currentDest.hasRoute<ReportsRoute>() ||
      currentDest.hasRoute<ProfileRoute>()

  fun navigateTopLevel(route: Any) {
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  fun isSelected(dest: TopLevelDestination): Boolean {
    return when (dest.route) {
      is HomeRoute -> currentDest?.hasRoute<HomeRoute>() == true
      is SubjectsRoute -> currentDest?.hasRoute<SubjectsRoute>() == true
      is DetectiveRoute -> currentDest?.hasRoute<DetectiveRoute>() == true
      is ReportsRoute -> currentDest?.hasRoute<ReportsRoute>() == true
      is ProfileRoute -> currentDest?.hasRoute<ProfileRoute>() == true
      else -> false
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 600.dp

    Scaffold(
      contentWindowInsets = WindowInsets.safeDrawing,
      containerColor = MaterialTheme.colorScheme.background,
      bottomBar = {
        if (showTopLevelNav && !useRail) {
          NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
            topLevelDestinations.forEach { dest ->
              NavigationBarItem(
                selected = isSelected(dest),
                onClick = { navigateTopLevel(dest.route) },
                icon = { Icon(dest.icon, contentDescription = dest.label) },
                label = {
                  Text(
                    text = dest.label,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                },
                modifier = Modifier.testTag(dest.testTag),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (showTopLevelNav && useRail) {
          NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
            topLevelDestinations.forEach { dest ->
              NavigationRailItem(
                selected = isSelected(dest),
                onClick = { navigateTopLevel(dest.route) },
                icon = { Icon(dest.icon, contentDescription = dest.label) },
                label = { Text(dest.label, maxLines = 1) },
                modifier = Modifier.testTag(dest.testTag),
              )
            }
          }
        }

        NavHost(
          navController = navController,
          startDestination = HomeRoute,
          modifier = Modifier.weight(1f),
        ) {
          composable<HomeRoute> {
            HomeScreen(
              uiState = uiState,
              recommendation = viewModel.recommendNextAction(),
              onOpenSubject = { subjectId ->
                navController.navigate(ChapterTopicsRoute(subjectId))
              },
              onOpenSubjectsTab = { navigateTopLevel(SubjectsRoute) },
              onOpenDetective = { navigateTopLevel(DetectiveRoute) },
              onOpenCase = { caseId -> navController.navigate(CaseDetailRoute(caseId)) },
              onOpenTopic = { subjectId, topicId, tabIdx, mode ->
                navController.navigate(
                  TopicLearningRoute(subjectId, topicId, tabIdx, mode?.name)
                )
              },
            )
          }

          composable<SubjectsRoute> {
            SubjectsScreen(
              uiState = uiState,
              onSelectSubject = { subjectId ->
                navController.navigate(ChapterTopicsRoute(subjectId))
              },
            )
          }

          composable<ChapterTopicsRoute> { entry ->
            val args = entry.toRoute<ChapterTopicsRoute>()
            ChapterTopicsScreen(
              subjectId = args.subjectId,
              uiState = uiState,
              onBack = { navController.popBackStack() },
              onOpenTopic = { topicId ->
                navController.navigate(TopicLearningRoute(args.subjectId, topicId))
              },
            )
          }

          composable<TopicLearningRoute> { entry ->
            val args = entry.toRoute<TopicLearningRoute>()
            val mode = args.initialMode?.let { runCatching { PracticeMode.valueOf(it) }.getOrNull() }
            TopicLearningScreen(
              subjectId = args.subjectId,
              topicId = args.topicId,
              initialTabIndex = args.initialTabIndex,
              initialMode = mode,
              uiState = uiState,
              viewModel = viewModel,
              onBack = { navController.popBackStack() },
              onOpenTopic = { subjId, topId, tabIdx ->
                navController.navigate(TopicLearningRoute(subjId, topId, tabIdx))
              },
              onOpenProfileUpdates = { navigateTopLevel(ProfileRoute) },
              onOpenCaseDetail = { caseId -> navController.navigate(CaseDetailRoute(caseId)) },
            )
          }

          composable<DetectiveRoute> {
            DetectiveScreen(
              uiState = uiState,
              recommendation = viewModel.recommendNextAction(),
              onOpenCase = { caseId -> navController.navigate(CaseDetailRoute(caseId)) },
              onOpenTopic = { subjectId, topicId, tabIdx, mode ->
                navController.navigate(
                  TopicLearningRoute(subjectId, topicId, tabIdx, mode?.name)
                )
              },
            )
          }

          composable<CaseDetailRoute> { entry ->
            val args = entry.toRoute<CaseDetailRoute>()
            CaseDetailScreen(
              caseId = args.caseId,
              uiState = uiState,
              onBack = { navController.popBackStack() },
              onStartTargetedPractice = { subjectId, topicId ->
                navController.navigate(
                  TopicLearningRoute(
                    subjectId = subjectId,
                    topicId = topicId,
                    initialTabIndex = 7,
                    initialMode = PracticeMode.TARGETED_PRACTICE.name,
                  )
                )
              },
              onStartReevaluation = { subjectId, topicId ->
                navController.navigate(
                  TopicLearningRoute(
                    subjectId = subjectId,
                    topicId = topicId,
                    initialTabIndex = 8,
                    initialMode = PracticeMode.RE_EVALUATION.name,
                  )
                )
              },
              onOpenPrerequisite = { subjectId, prereqTopicId ->
                navController.navigate(TopicLearningRoute(subjectId, prereqTopicId, 1))
              },
            )
          }

          composable<ReportsRoute> {
            ReportsScreen(
              uiState = uiState,
              onOpenTopic = { subjectId, topicId, tabIdx ->
                navController.navigate(TopicLearningRoute(subjectId, topicId, tabIdx))
              },
            )
          }

          composable<ProfileRoute> {
            ProfileScreen(
              uiState = uiState,
              onUpdateName = viewModel::updateDisplayName,
              onSetTheme = { pref: ThemePreference -> viewModel.setThemePreference(pref) },
              onSetShowHints = viewModel::setShowStepHints,
              onSetAutoWifi = viewModel::setAutoWifiUpdate,
              onSetUpdateUrl = viewModel::setContentUpdateUrl,
              onTriggerUpdate = viewModel::triggerContentUpdate,
              onClearUpdateStatus = viewModel::clearUpdateStatus,
            )
          }
        }
      }
    }
  }
}
