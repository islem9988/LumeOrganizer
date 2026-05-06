package com.lume.organizer.presentation.screens.home

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lume.organizer.R
import com.lume.organizer.data.local.entity.TaskEntity
import com.lume.organizer.data.model.TaskPriority
import com.lume.organizer.data.model.TaskStatus
import com.lume.organizer.presentation.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    vm: HomeViewModel = hiltViewModel(),
    onHabits: () -> Unit = {},
    onSettings: () -> Unit = {},
    onSearch: () -> Unit = {},
    onPomodoro: () -> Unit = {},
    onNotes: () -> Unit = {},
    onAppointments: () -> Unit = {},
    onNatureSounds: () -> Unit = {},
    onAchievements: () -> Unit = {}
) {
    val s by vm.uiState.collectAsState()
    val greetingRes = when (s.greetingHour) {
        in 5..11 -> R.string.greeting_morning
        in 12..16 -> R.string.greeting_afternoon
        in 17..20 -> R.string.greeting_evening
        else -> R.string.greeting_night
    }

    Scaffold(topBar = {
        TopAppBar(title = { Text(stringResource(R.string.app_title)) },
            actions = {
                IconButton(onClick = onSearch) { Icon(Icons.Default.Search, null) }
                IconButton(onClick = onSettings) { Icon(Icons.Default.Settings, null) }
            })
    }) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            AnimatedBackground()
            LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)) {

                item { GreetingCard(stringResource(greetingRes)) }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        QuickActionCard(Icons.Default.EditNote, stringResource(R.string.quick_notes), Modifier.weight(1f), onClick = onNotes)
                        QuickActionCard(Icons.Default.Timer, stringResource(R.string.quick_focus), Modifier.weight(1f), onClick = onPomodoro)
                        QuickActionCard(Icons.Default.CheckCircle, stringResource(R.string.quick_habits), Modifier.weight(1f), onClick = onHabits)
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        QuickActionCard(Icons.Default.Event, stringResource(R.string.appointments), Modifier.weight(1f), onClick = onAppointments)
                        QuickActionCard(Icons.Default.GraphicEq, stringResource(R.string.nature_sounds), Modifier.weight(1f), onClick = onNatureSounds)
                        QuickActionCard(Icons.Default.EmojiEvents, stringResource(R.string.achievements), Modifier.weight(1f), onClick = onAchievements)
                    }
                }

                item { StatsRow(s.completedToday, s.totalPending, s.productivityScore) }

                if (s.overdueTasks.isNotEmpty()) {
                    item { TaskSection(stringResource(R.string.overdue), s.overdueTasks, LumeError) }
                }
                if (s.todayTasks.isNotEmpty()) {
                    item { TaskSection(stringResource(R.string.today), s.todayTasks, LumePrimary) }
                }
                if (s.upcomingTasks.isNotEmpty()) {
                    item { TaskSection(stringResource(R.string.upcoming), s.upcomingTasks.take(5), LumeTertiary) }
                }
            }
        }
    }
}

@Composable
fun AnimatedBackground() {
    val infiniteTransition = rememberInfiniteTransition(label = "bg")
    val offset by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(8000), RepeatMode.Reverse), label = "offset"
    )
    val offset2 by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(12000), RepeatMode.Reverse), label = "offset2"
    )
    val c1 = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
    val c2 = MaterialTheme.colorScheme.secondary.copy(alpha = 0.05f)

    Canvas(modifier = Modifier.fillMaxSize()) {
        val size1 = 200f
        val x1 = offset * (size.width - size1)
        val y1 = (1 - offset) * (size.height * 0.5f)
        drawCircle(c1, size1, Offset(x1 + size1 / 2, y1 + size1 / 2))

        val size2 = 150f
        val x2 = (1 - offset2) * (size.width - size2)
        val y2 = offset2 * (size.height * 0.3f)
        drawCircle(c2, size2, Offset(x2 + size2 / 2, y2 + size2 / 2))
    }
}

@Composable
fun GreetingCard(greeting: String) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text(greeting, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.home_tagline), style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer)
        }
    }
}

@Composable
fun QuickActionCard(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(modifier = modifier.clickable(onClick = onClick), shape = RoundedCornerShape(16.dp)) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
            Spacer(Modifier.height(6.dp))
            Text(title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}

@Composable
fun StatsRow(completed: Int, pending: Int, score: Float) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        StatCard(stringResource(R.string.stat_done), completed.toString(), LumeSuccess, Modifier.weight(1f))
        StatCard(stringResource(R.string.stat_pending), pending.toString(), LumeWarning, Modifier.weight(1f))
        StatCard(stringResource(R.string.stat_score), "${score.toInt()}%", LumePrimary, Modifier.weight(1f))
    }
}

@Composable
fun StatCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = color)
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun TaskSection(title: String, tasks: List<TaskEntity>, color: Color) {
    Column {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        tasks.forEach { task ->
            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { },
                shape = RoundedCornerShape(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    val pc = when (task.priority) {
                        TaskPriority.URGENT -> PriorityUrgent
                        TaskPriority.HIGH -> PriorityHigh
                        TaskPriority.MEDIUM -> PriorityMedium
                        TaskPriority.LOW -> PriorityLow
                    }
                    Box(modifier = Modifier.size(4.dp).clip(CircleShape).background(pc))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(task.title, fontWeight = FontWeight.Medium)
                        if (task.description.isNotEmpty()) Text(task.description, style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                    }
                    if (task.status == TaskStatus.COMPLETED) Icon(Icons.Default.CheckCircle, null, tint = LumeSuccess,
                        modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}
