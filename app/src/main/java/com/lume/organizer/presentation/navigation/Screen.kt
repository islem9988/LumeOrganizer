package com.lume.organizer.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import com.lume.organizer.R

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Tasks : Screen("tasks")
    object Projects : Screen("projects")
    object Ideas : Screen("ideas")
    object Habits : Screen("habits")
    object Notes : Screen("notes")
    object Pomodoro : Screen("pomodoro")
    object Achievements : Screen("achievements")
    object Categories : Screen("categories")
    object Analytics : Screen("analytics")
    object Settings : Screen("settings")
    object Search : Screen("search")
    object Appointments : Screen("appointments")
    object NatureSounds : Screen("nature_sounds")
    object Backgrounds : Screen("backgrounds")
    object TaskDetail : Screen("task/{taskId}") {
        fun createRoute(id: String) = "task/$id"
    }
    object ProjectDetail : Screen("project/{projectId}") {
        fun createRoute(id: String) = "project/$id"
    }
    object CategoryFilter : Screen("category_filter/{categoryId}") {
        fun createRoute(id: String) = "category_filter/$id"
    }
}

sealed class BottomNavItem(
    val screen: Screen,
    val selIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val labelResId: Int
) {
    object Home : BottomNavItem(Screen.Home, Icons.Filled.Home, Icons.Outlined.Home, R.string.home)
    object Tasks : BottomNavItem(Screen.Tasks, Icons.Filled.CheckCircle, Icons.Outlined.CheckCircle, R.string.tasks)
    object Projects : BottomNavItem(Screen.Projects, Icons.Filled.Folder, Icons.Outlined.Folder, R.string.projects)
    object Ideas : BottomNavItem(Screen.Ideas, Icons.Filled.Lightbulb, Icons.Outlined.Lightbulb, R.string.ideas)
    object Analytics : BottomNavItem(Screen.Analytics, Icons.Filled.BarChart, Icons.Outlined.BarChart, R.string.stats)
}

val bottomNavItems = listOf(BottomNavItem.Home, BottomNavItem.Tasks, BottomNavItem.Projects, BottomNavItem.Ideas, BottomNavItem.Analytics)
