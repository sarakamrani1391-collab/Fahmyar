package com.example.ui.navigation

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FolderSpecial
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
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
import com.example.ui.screens.AppearanceSettingsScreen
import com.example.ui.screens.CaseRoomScreen
import com.example.ui.screens.ChapterDetailScreen
import com.example.ui.screens.CrimeSceneScreen
import com.example.ui.screens.EscapeRoomPlayScreen
import com.example.ui.screens.EscapeRoomsHubScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MentalProfileScreen
import com.example.ui.screens.TeachDetectiveDetailScreen
import com.example.ui.screens.TeachDetectiveListScreen
import com.example.ui.viewmodel.MainUiState
import com.example.ui.viewmodel.MainViewModel
import kotlinx.serialization.Serializable

@Serializable object HomeRoute

@Serializable object TeachListRoute

@Serializable object CaseRoomRoute

@Serializable object EscapeRoomsRoute

@Serializable object MentalProfileRoute

@Serializable object AppearanceSettingsRoute

@Serializable data class ChapterDetailRoute(val chapterId: String)

@Serializable data class CrimeSceneRoute(val caseId: String)

@Serializable data class TeachDetailRoute(val teachId: String)

@Serializable data class EscapeRoomPlayRoute(val roomId: String)

private data class TopLevelDestination(
  val label: String,
  val icon: ImageVector,
  val route: Any,
  val testTag: String,
)

private val topLevelDestinations =
  listOf(
    TopLevelDestination("خانه", Icons.Rounded.Home, HomeRoute, "nav_home"),
    TopLevelDestination("یاد دادن", Icons.Rounded.School, TeachListRoute, "nav_teach"),
    TopLevelDestination("اتاق پرونده‌ها", Icons.Rounded.FolderSpecial, CaseRoomRoute, "nav_case_room"),
    TopLevelDestination("اتاق‌های فرار", Icons.Rounded.Explore, EscapeRoomsRoute, "nav_escape_rooms"),
    TopLevelDestination("شناسنامه ذهنی", Icons.Rounded.Psychology, MentalProfileRoute, "nav_profile"),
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
      currentDest.hasRoute<TeachListRoute>() ||
      currentDest.hasRoute<CaseRoomRoute>() ||
      currentDest.hasRoute<EscapeRoomsRoute>() ||
      currentDest.hasRoute<MentalProfileRoute>()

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
      is TeachListRoute -> currentDest?.hasRoute<TeachListRoute>() == true
      is CaseRoomRoute -> currentDest?.hasRoute<CaseRoomRoute>() == true
      is EscapeRoomsRoute -> currentDest?.hasRoute<EscapeRoomsRoute>() == true
      is MentalProfileRoute -> currentDest?.hasRoute<MentalProfileRoute>() == true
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
                colors =
                  NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                  ),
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
                label = {
                  Text(
                    text = dest.label,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                },
                colors =
                  NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                  ),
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
              onOpenChapter = { chapterId ->
                navController.navigate(ChapterDetailRoute(chapterId))
              },
              onOpenCrimeCase = { caseId ->
                navController.navigate(CrimeSceneRoute(caseId))
              },
              onOpenTeachTab = { navigateTopLevel(TeachListRoute) },
              onOpenCaseRoomTab = { navigateTopLevel(CaseRoomRoute) },
              onOpenAppearanceSettings = {
                navController.navigate(AppearanceSettingsRoute) { launchSingleTop = true }
              },
            )
          }

          composable<ChapterDetailRoute> { entry ->
            val args = entry.toRoute<ChapterDetailRoute>()
            ChapterDetailScreen(
              chapterId = args.chapterId,
              uiState = uiState,
              findPrerequisiteChain = viewModel::findPrerequisiteChain,
              onBack = { navController.popBackStack() },
              onOpenCrimeCase = { caseId ->
                navController.navigate(CrimeSceneRoute(caseId))
              },
              onOpenTeachCase = { teachId ->
                navController.navigate(TeachDetailRoute(teachId))
              },
            )
          }

          composable<CrimeSceneRoute> { entry ->
            val args = entry.toRoute<CrimeSceneRoute>()
            CrimeSceneScreen(
              caseId = args.caseId,
              uiState = uiState,
              viewModel = viewModel,
              onBack = { navController.popBackStack() },
              onOpenChapter = { chapterId ->
                navController.navigate(ChapterDetailRoute(chapterId))
              },
            )
          }

          composable<TeachListRoute> {
            TeachDetectiveListScreen(
              uiState = uiState,
              onOpenTeachCase = { teachId ->
                navController.navigate(TeachDetailRoute(teachId))
              },
            )
          }

          composable<TeachDetailRoute> { entry ->
            val args = entry.toRoute<TeachDetailRoute>()
            TeachDetectiveDetailScreen(
              teachId = args.teachId,
              uiState = uiState,
              viewModel = viewModel,
              onBack = { navController.popBackStack() },
            )
          }

          composable<CaseRoomRoute> {
            CaseRoomScreen(
              uiState = uiState,
              onOpenCrimeCase = { caseId ->
                navController.navigate(CrimeSceneRoute(caseId))
              },
              onOpenChapter = { chapterId ->
                navController.navigate(ChapterDetailRoute(chapterId))
              },
            )
          }

          composable<EscapeRoomsRoute> {
            EscapeRoomsHubScreen(
              uiState = uiState,
              onOpenRoom = { roomId ->
                navController.navigate(EscapeRoomPlayRoute(roomId)) { launchSingleTop = true }
              },
            )
          }

          composable<EscapeRoomPlayRoute> { entry ->
            val args = entry.toRoute<EscapeRoomPlayRoute>()
            EscapeRoomPlayScreen(
              roomId = args.roomId,
              uiState = uiState,
              viewModel = viewModel,
              onBack = { navController.popBackStack() },
            )
          }

          composable<MentalProfileRoute> {
            MentalProfileScreen(
              uiState = uiState,
              viewModel = viewModel,
              onOpenAppearanceSettings = {
                navController.navigate(AppearanceSettingsRoute) { launchSingleTop = true }
              },
            )
          }

          composable<AppearanceSettingsRoute> {
            AppearanceSettingsScreen(
              uiState = uiState,
              viewModel = viewModel,
              onBack = { navController.popBackStack() },
            )
          }
        }
      }
    }
  }
}
