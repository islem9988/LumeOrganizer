package com.lume.organizer.presentation

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.lume.organizer.R
import com.lume.organizer.data.local.database.DatabaseProvider
import com.lume.organizer.presentation.navigation.NavigationGraph
import com.lume.organizer.presentation.navigation.bottomNavItems
import com.lume.organizer.presentation.theme.LumeTheme
import com.lume.organizer.presentation.screens.settings.SettingsViewModel
import com.lume.organizer.presentation.utils.*
import com.lume.organizer.util.LumeBackupData
import com.google.gson.GsonBuilder
import kotlinx.coroutines.launch

@Composable
fun MainScreen() {
    val settingsVm: SettingsViewModel = hiltViewModel()
    val themeState by settingsVm.state.collectAsState()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = navBackStackEntry?.destination
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri?.let {
            scope.launch {
                try {
                    val db = DatabaseProvider.getInstance()
                    val tasks = db.taskDao().getAllTasksSync()
                    val projects = db.projectDao().getAllProjectsSync()
                    val ideas = db.ideaDao().getAllIdeasSync()
                    val habits = db.habitDao().getAllHabitsSync()
                    val notes = db.noteDao().getAllNotesSync()
                    val appointments = db.appointmentDao().getAllAppointmentsSync()

                    val gson = GsonBuilder().setPrettyPrinting().create()
                    val data = LumeBackupData(tasks = tasks, projects = projects, ideas = ideas, habits = habits, notes = notes, appointments = appointments)
                    val json = gson.toJson(data)

                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray())
                    }
                    Toast.makeText(context, context.getString(R.string.data_exported), Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(context, "${context.getString(R.string.export_failed)}: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            scope.launch {
                try {
                    val json = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                        ?: throw RuntimeException("Could not read file")
                    val gson = GsonBuilder().create()
                    val data = gson.fromJson(json, LumeBackupData::class.java)

                    val db = DatabaseProvider.getInstance()
                    data.tasks.forEach { db.taskDao().insertTask(it) }
                    data.projects.forEach { db.projectDao().insertProject(it) }
                    data.ideas.forEach { db.ideaDao().insertIdea(it) }
                    data.habits.forEach { db.habitDao().insertHabit(it) }
                    data.notes.forEach { db.noteDao().insertNote(it) }
                    data.appointments.forEach { db.appointmentDao().insertAppointment(it) }

                    Toast.makeText(context, context.getString(R.string.data_imported), Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(context, "${context.getString(R.string.import_failed)}: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    LumeTheme(appTheme = themeState.theme) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Background layer
            if (themeState.appBackground != "none") {
                val bgColors = BackgroundUtils.getBackgroundColors(themeState.appBackground)
                Box(
                    modifier = Modifier.fillMaxSize().background(bgColors.bg)
                ) {
                    when (themeState.appBackground) {
                        "stars" -> StarsBackground(color = bgColors.pattern, starCount = 120)
                        "dots" -> DotsBackground(color = bgColors.pattern.copy(alpha = 0.15f), spacing = 35f)
                        "waves" -> WavesBackground(color = bgColors.pattern.copy(alpha = 0.12f))
                        "hex" -> HexBackground(color = bgColors.pattern.copy(alpha = 0.1f))
                        "cross" -> CrossBackground(color = bgColors.pattern.copy(alpha = 0.12f))
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
            }

            // Scaffold layer
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = Color.Transparent,
                bottomBar = {
                    NavigationBar(containerColor = Color.Transparent) {
                        bottomNavItems.forEach { item ->
                            NavigationBarItem(
                                selected = currentDest?.route == item.screen.route,
                                onClick = {
                                    navController.navigate(item.screen.route) {
                                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                                        launchSingleTop = true; restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (currentDest?.route == item.screen.route) item.selIcon else item.unselIcon,
                                        contentDescription = null
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(item.labelResId),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .background(Color.Transparent)
                ) {
                    NavigationGraph(
                        navController = navController,
                        onExport = { exportLauncher.launch("sirius_backup.json") },
                        onImport = { importLauncher.launch(arrayOf("application/json")) }
                    )
                }
            }
        }
    }
}
