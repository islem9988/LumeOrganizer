package com.lume.organizer.presentation.screens.achievements

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lume.organizer.R
import com.lume.organizer.data.local.entity.AchievementEntity
import com.lume.organizer.presentation.theme.LumeAccent
import com.lume.organizer.presentation.theme.LumePrimary
import com.lume.organizer.presentation.theme.LumeSecondary
import com.lume.organizer.presentation.theme.LumeSuccess

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchievementsScreen(
    vm: AchievementViewModel = hiltViewModel(),
    onBack: () -> Unit = {}
) {
    val s by vm.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.achievements_title), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, stringResource(R.string.back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = LumeAccent.copy(alpha = 0.15f))) {
                Row(modifier = Modifier.fillMaxWidth().padding(24.dp), horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(s.unlockedCount.toString(), style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold, color = LumeAccent)
                        Text(stringResource(R.string.unlocked_count), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Divider(Modifier.height(40.dp).width(1.dp), color = LumeAccent.copy(alpha = 0.3f))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text((s.totalCount - s.unlockedCount).toString(),
                            style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Text(stringResource(R.string.locked_count), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            LazyVerticalGrid(columns = GridCells.Fixed(2), modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(s.achievements, key = { it.id }) { AchievementCard(it) }
            }
        }
    }
}

@Composable
fun AchievementCard(a: AchievementEntity) {
    val (icon, color) = when (a.type) {
        "task" -> Icons.Default.EmojiEvents to LumeAccent
        "project" -> Icons.Default.Folder to LumePrimary
        "idea" -> Icons.Default.Lightbulb to LumeSecondary
        "habit" -> Icons.Default.CheckCircle to LumeSuccess
        else -> Icons.Default.Star to LumeAccent
    }

    Card(modifier = Modifier.fillMaxWidth().height(160.dp), shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (a.unlocked) color.copy(alpha = 0.15f)
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.size(48.dp).clip(CircleShape)
                .background(if (a.unlocked) color else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = if (a.unlocked) Color.White else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text(a.title, fontWeight = FontWeight.SemiBold, maxLines = 1,
                color = if (a.unlocked) color else MaterialTheme.colorScheme.onSurfaceVariant)
            Text(a.description, style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
        }
    }
}
