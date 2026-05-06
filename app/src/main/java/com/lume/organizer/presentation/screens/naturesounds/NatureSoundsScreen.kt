package com.lume.organizer.presentation.screens.naturesounds

import android.media.MediaPlayer
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lume.organizer.R
import com.lume.organizer.presentation.theme.LumePrimary

data class SoundItem(
    val id: String,
    val nameRes: Int,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val color: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NatureSoundsScreen(
    onBack: () -> Unit = {}
) {
    val context = LocalContext.current
    var activeSounds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var volume by remember { mutableStateOf(0.7f) }
    val mediaPlayers = remember { mutableStateMapOf<String, MediaPlayer>() }

    val sounds = listOf(
        SoundItem("rain", R.string.sound_rain, Icons.Default.WaterDrop, Color(0xFF4A90D9)),
        SoundItem("ocean", R.string.sound_ocean, Icons.Default.Waves, Color(0xFF2196F3)),
        SoundItem("forest", R.string.sound_forest, Icons.Default.Park, Color(0xFF4CAF50)),
        SoundItem("birds", R.string.sound_birds, Icons.Default.FlutterDash, Color(0xFFFF9800)),
        SoundItem("thunder", R.string.sound_thunder, Icons.Default.Thunderstorm, Color(0xFF607D8B)),
        SoundItem("wind", R.string.sound_wind, Icons.Default.Air, Color(0xFF9E9E9E)),
        SoundItem("fire", R.string.sound_fire, Icons.Default.LocalFireDepartment, Color(0xFFFF5722)),
        SoundItem("stream", R.string.sound_stream, Icons.Default.Water, Color(0xFF00BCD4))
    )

    DisposableEffect(Unit) {
        onDispose {
            mediaPlayers.values.forEach { it.release() }
            mediaPlayers.clear()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.nature_sounds)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, stringResource(R.string.back))
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.VolumeUp, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.width(12.dp))
                Slider(
                    value = volume,
                    onValueChange = {
                        volume = it
                        mediaPlayers.values.forEach { mp ->
                            mp.setVolume(it, it)
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(sounds) { sound ->
                    val isActive = activeSounds.contains(sound.id)
                    SoundCard(
                        sound = sound,
                        isActive = isActive,
                        volume = volume,
                        onToggle = {
                            if (isActive) {
                                mediaPlayers[sound.id]?.stop()
                                mediaPlayers[sound.id]?.release()
                                mediaPlayers.remove(sound.id)
                                activeSounds = activeSounds - sound.id
                            } else {
                                try {
                                    val mp = MediaPlayer.create(context, getSoundRes(sound.id))
                                    mp?.apply {
                                        isLooping = true
                                        setVolume(volume, volume)
                                        start()
                                    }
                                    mp?.let { mediaPlayers[sound.id] = it }
                                    activeSounds = activeSounds + sound.id
                                } catch (e: Exception) {
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun SoundCard(
    sound: SoundItem,
    isActive: Boolean,
    volume: Float,
    onToggle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clickable(onClick = onToggle),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) sound.color.copy(alpha = 0.2f)
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (isActive) sound.color else sound.color.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    sound.icon,
                    null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(sound.nameRes),
                fontWeight = FontWeight.Medium,
                style = MaterialTheme.typography.labelLarge,
                color = if (isActive) sound.color else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

private fun getSoundRes(id: String): Int {
    return when (id) {
        "rain" -> R.raw.rain
        "ocean" -> R.raw.ocean
        "forest" -> R.raw.forest
        "birds" -> R.raw.birds
        "thunder" -> R.raw.thunder
        "wind" -> R.raw.wind
        "fire" -> R.raw.fire
        "stream" -> R.raw.stream
        else -> 0
    }
}
