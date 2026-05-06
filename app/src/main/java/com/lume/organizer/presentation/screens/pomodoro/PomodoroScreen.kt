package com.lume.organizer.presentation.screens.pomodoro

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lume.organizer.R
import com.lume.organizer.presentation.theme.LumePrimary
import com.lume.organizer.presentation.theme.LumeSecondary
import com.lume.organizer.presentation.theme.LumeTertiary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PomodoroScreen(
    viewModel: PomodoroViewModel = hiltViewModel(),
    onBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val ctx = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.focus_mode), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, stringResource(R.string.back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(24.dp))

            SessionTypeSelector(
                currentType = uiState.sessionType,
                onSelect = { viewModel.setSessionType(it) }
            )

            Spacer(Modifier.height(48.dp))

            TimerDisplay(
                timeRemaining = uiState.timeRemaining,
                isRunning = uiState.isRunning,
                sessionType = uiState.sessionType,
                formatTime = { viewModel.formatTime(it) }
            )

            Spacer(Modifier.height(48.dp))

            TimerControls(
                isRunning = uiState.isRunning,
                onStart = { viewModel.startTimer() },
                onPause = { viewModel.pauseTimer() },
                onReset = { viewModel.resetTimer() }
            )

            Spacer(Modifier.weight(1f))

            SessionStats(
                completedSessions = uiState.completedSessions,
                totalFocusTime = uiState.totalFocusTime,
                formatTime = { t -> viewModel.formatTime(t) }
            )

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
fun SessionTypeSelector(
    currentType: PomodoroSession,
    onSelect: (PomodoroSession) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        listOf(
            PomodoroSession.WORK to LumePrimary,
            PomodoroSession.SHORT_BREAK to LumeTertiary,
            PomodoroSession.LONG_BREAK to LumeSecondary
        ).forEach { (type, color) ->
            FilterChip(
                selected = currentType == type,
                onClick = { onSelect(type) },
                label = {
                    Text(
                        stringResource(type.labelRes),
                        color = if (currentType == type) Color.White else MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = color
                ),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun TimerDisplay(
    timeRemaining: Long,
    isRunning: Boolean,
    sessionType: PomodoroSession,
    formatTime: (Long) -> String
) {
    val progress = when (sessionType) {
        is PomodoroSession.WORK -> 1f - (timeRemaining.toFloat() / (25 * 60))
        is PomodoroSession.SHORT_BREAK -> 1f - (timeRemaining.toFloat() / (5 * 60))
        is PomodoroSession.LONG_BREAK -> 1f - (timeRemaining.toFloat() / (15 * 60))
    }

    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val timerColor = when (sessionType) {
        is PomodoroSession.WORK -> LumePrimary
        is PomodoroSession.SHORT_BREAK -> LumeTertiary
        is PomodoroSession.LONG_BREAK -> LumeSecondary
    }

    Box(
        modifier = Modifier.size(280.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 12.dp.toPx()
            val radius = (size.minDimension - strokeWidth) / 2
            drawCircle(
                color = trackColor,
                radius = radius,
                style = Stroke(width = strokeWidth)
            )
            drawArc(
                color = timerColor,
                startAngle = -90f,
                sweepAngle = progress * 360,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = formatTime(timeRemaining),
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
                color = timerColor
            )
            Text(
                text = stringResource(sessionType.labelRes),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun TimerControls(
    isRunning: Boolean,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onReset: () -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        FloatingActionButton(
            onClick = onReset,
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Icon(Icons.Default.Refresh, null)
        }

        FloatingActionButton(
            onClick = { if (isRunning) onPause() else onStart() },
            containerColor = LumePrimary,
            modifier = Modifier.size(72.dp)
        ) {
            Icon(
                imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(36.dp)
            )
        }

        FloatingActionButton(
            onClick = onReset,
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Icon(Icons.Default.Stop, null)
        }
    }
}

@Composable
fun SessionStats(
    completedSessions: Int,
    totalFocusTime: Long,
    formatTime: (Long) -> String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                StatItem(stringResource(R.string.sessions_count), completedSessions.toString(), LumePrimary)
                StatItem(stringResource(R.string.focus_time_total), formatTime(totalFocusTime), LumeTertiary)
            }
        }
    }
}

@Composable
fun StatItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold, color = color)
        Text(text = label, style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
