package com.lume.organizer.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.lume.organizer.presentation.screens.achievements.AchievementsScreen
import com.lume.organizer.presentation.screens.analytics.AnalyticsScreen
import com.lume.organizer.presentation.screens.appointments.AppointmentsScreen
import com.lume.organizer.presentation.screens.calendar.CalendarScreen
import com.lume.organizer.presentation.screens.categories.CategoriesScreen
import com.lume.organizer.presentation.screens.home.HomeScreen
import com.lume.organizer.presentation.screens.ideas.IdeasScreen
import com.lume.organizer.presentation.screens.naturesounds.NatureSoundsScreen
import com.lume.organizer.presentation.screens.notes.NotesScreen
import com.lume.organizer.presentation.screens.pomodoro.PomodoroScreen
import com.lume.organizer.presentation.screens.projects.ProjectsScreen
import com.lume.organizer.presentation.screens.search.SearchScreen
import com.lume.organizer.presentation.screens.settings.SettingsScreen
import com.lume.organizer.presentation.screens.tasks.TasksScreen
import com.lume.organizer.presentation.screens.habits.HabitsScreen

@Composable
fun NavigationGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    onExport: () -> Unit = {},
    onImport: () -> Unit = {},
    startDestination: String = Screen.Home.route
) {
    val goHome: () -> Unit = {
        navController.popBackStack(Screen.Home.route, false)
    }

    NavHost(navController = navController, startDestination = startDestination, modifier = modifier) {
        composable(Screen.Home.route) {
            HomeScreen(
                onHabits = { navController.navigate(Screen.Habits.route) },
                onNotes = { navController.navigate(Screen.Notes.route) },
                onSettings = { navController.navigate(Screen.Settings.route) },
                onSearch = { navController.navigate(Screen.Search.route) },
                onPomodoro = { navController.navigate(Screen.Pomodoro.route) },
                onAppointments = { navController.navigate(Screen.Appointments.route) },
                onNatureSounds = { navController.navigate(Screen.NatureSounds.route) },
                onAchievements = { navController.navigate(Screen.Achievements.route) }
            )
        }
        composable(Screen.Tasks.route) {
            TasksScreen(onTaskClick = { navController.navigate(Screen.TaskDetail.createRoute(it)) })
        }
        composable(Screen.Projects.route) {
            ProjectsScreen(
                onProjectClick = { navController.navigate(Screen.ProjectDetail.createRoute(it)) },
                onBack = goHome
            )
        }
        composable(Screen.Ideas.route) { IdeasScreen(onBack = goHome) }
        composable(Screen.Habits.route) { HabitsScreen(onBack = goHome) }
        composable(Screen.Analytics.route) { AnalyticsScreen() }
        composable(Screen.Settings.route) {
            SettingsScreen(
                onPomodoro = { navController.navigate(Screen.Pomodoro.route) },
                onAchievements = { navController.navigate(Screen.Achievements.route) },
                onCategories = { navController.navigate(Screen.Categories.route) },
                onAppointments = { navController.navigate(Screen.Appointments.route) },
                onNatureSounds = { navController.navigate(Screen.NatureSounds.route) },
                onExport = { onExport() },
                onImport = { onImport() }
            )
        }
        composable(Screen.Search.route) {
            SearchScreen(
                onDismiss = { navController.popBackStack() },
                onTaskClick = { navController.navigate(Screen.TaskDetail.createRoute(it)) },
                onProjectClick = { navController.navigate(Screen.ProjectDetail.createRoute(it)) }
            )
        }
        composable(Screen.Pomodoro.route) { PomodoroScreen(onBack = goHome) }
        composable(Screen.Achievements.route) { AchievementsScreen(onBack = goHome) }
        composable(Screen.Categories.route) {
            CategoriesScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Appointments.route) {
            AppointmentsScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.NatureSounds.route) {
            NatureSoundsScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Notes.route) { NotesScreen() }
        composable(Screen.TaskDetail.route, arguments = listOf(navArgument("taskId") { type = NavType.StringType })) {
            TasksScreen(onTaskClick = {})
        }
        composable(Screen.ProjectDetail.route, arguments = listOf(navArgument("projectId") { type = NavType.StringType })) {
            ProjectsScreen(onProjectClick = {}, onBack = goHome)
        }
    }
}
