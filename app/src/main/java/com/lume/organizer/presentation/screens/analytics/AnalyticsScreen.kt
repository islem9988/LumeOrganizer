package com.lume.organizer.presentation.screens.analytics

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lume.organizer.R
import com.lume.organizer.presentation.theme.*
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.PI

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(vm: AnalyticsViewModel = hiltViewModel()) {
    val s by vm.uiState.collectAsState()

    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.analytics)) }) }) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp), contentPadding = PaddingValues(vertical = 16.dp)) {

            item {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(stringResource(R.string.productivity_score), style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(16.dp))
                        Box(modifier = Modifier.size(160.dp), contentAlignment = Alignment.Center) {
                            AnimatedScoreCircle(s.productivityScore)
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${s.productivityScore.toInt()}%", style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                Text(stringResource(R.string.score), color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            AStat(stringResource(R.string.total), s.totalTasks.toString(), LumePrimary)
                            AStat(stringResource(R.string.completed), s.completedTasks.toString(), LumeSuccess)
                            AStat(stringResource(R.string.stat_pending), s.pendingTasks.toString(), LumeWarning)
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MiniCard(stringResource(R.string.projects), s.totalProjects.toString(), LumeTertiary, Modifier.weight(1f))
                    MiniCard(stringResource(R.string.ideas), s.totalIdeas.toString(), LumeSecondary, Modifier.weight(1f))
                    MiniCard(stringResource(R.string.habits), s.totalHabits.toString(), Color(0xFFFF6B35), Modifier.weight(1f))
                }
            }

            item { DistributionCard(stringResource(R.string.priority_distribution), s.priorityDist) }
            item { DistributionCard(stringResource(R.string.status_distribution), s.statusDist) }
        }
    }
}

@Composable
fun AnimatedScoreCircle(score: Float) {
    val animatedScore by animateFloatAsState(
        targetValue = score / 100f,
        animationSpec = tween(1200, easing = FastOutSlowInEasing), label = "score"
    )

    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val onPrimary = MaterialTheme.colorScheme.onPrimaryContainer

    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4000), RepeatMode.Restart), label = "rot"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.08f, targetValue = 0.18f,
        animationSpec = infiniteRepeatable(tween(2000), RepeatMode.Reverse), label = "pulse"
    )
    val sparkleAngle by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(3000), RepeatMode.Restart), label = "sparkle"
    )

    val sweepAngle = animatedScore * 360f

    Canvas(modifier = Modifier.fillMaxSize()) {
        val sw = 14.dp.toPx()
        val r = (size.minDimension - sw) / 2
        val cx = size.width / 2
        val cy = size.height / 2

        val glowBrush = Brush.sweepGradient(
            colors = listOf(
                primary.copy(alpha = pulse),
                Color.Transparent,
                secondary.copy(alpha = pulse),
                Color.Transparent
            )
        )
        drawArc(glowBrush, startAngle = rotation - 45f, sweepAngle = 90f,
            useCenter = true, style = Stroke(width = sw * 3))

        rotate(sparkleAngle) {
            for (i in 0 until 4) {
                val angle = i * 90f
                val rad = angle * PI / 180.0
                val sparkLen = r * 0.15f
                val startR = r + sw + 4f
                val startX = cx + startR * cos(rad).toFloat()
                val startY = cy + startR * sin(rad).toFloat()
                val endX = startX + sparkLen * cos(rad).toFloat()
                val endY = startY + sparkLen * sin(rad).toFloat()
                drawLine(primary.copy(alpha = 0.4f),
                    Offset(startX, startY), Offset(endX, endY), sw * 0.3f, StrokeCap.Round)
            }
        }

        drawCircle(onPrimary.copy(alpha = 0.15f), radius = r, style = Stroke(width = sw))

        if (sweepAngle > 0.5f) {
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(primary, secondary, tertiary)
                ),
                startAngle = -90f, sweepAngle = sweepAngle,
                useCenter = false, style = Stroke(width = sw, cap = StrokeCap.Round)
            )
        }
    }
}

@Composable fun AStat(l: String, v: String, c: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(v, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = c)
        Text(l, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
    }
}

@Composable fun MiniCard(l: String, v: String, c: Color, m: Modifier) {
    Card(modifier = m, shape = RoundedCornerShape(16.dp)) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(v, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = c)
            Text(l, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable fun DistributionCard(title: String, data: List<PD>) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(12.dp))
            data.forEach { d ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(d.labelResId), modifier = Modifier.width(80.dp), style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(4.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)) {
                        Box(modifier = Modifier.fillMaxWidth(d.percentage / 100f).height(8.dp).clip(RoundedCornerShape(4.dp))
                            .background(Color(d.color)))
                    }
                    Spacer(Modifier.width(8.dp))
                    Text("${d.count}", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
