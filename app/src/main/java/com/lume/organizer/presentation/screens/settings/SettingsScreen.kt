package com.lume.organizer.presentation.screens.settings

import android.app.LocaleManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.LocaleList
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lume.organizer.R
import com.lume.organizer.data.model.AppTheme
import com.lume.organizer.data.repository.SettingsRepository
import com.lume.organizer.presentation.theme.LumePrimary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

data class SettingsState(
    val theme: AppTheme = AppTheme.SYSTEM,
    val notifications: Boolean = true,
    val taskReminder: Boolean = true,
    val reminderMinutes: Int = 15,
    val language: String = "system",
    val appBackground: String = "none"
)

@HiltViewModel
class SettingsViewModel @Inject constructor(private val repo: SettingsRepository) : ViewModel() {
    private val _s = MutableStateFlow(SettingsState())
    val state: StateFlow<SettingsState> = _s.asStateFlow()

    init {
        viewModelScope.launch {
            combine(repo.appTheme, repo.notifications) { a, b -> a to b }
                .combine(repo.taskReminder) { pair, c -> Triple(pair.first, pair.second, c) }
                .combine(repo.reminderMinutes) { triple, d -> SettingsState(triple.first, triple.second, triple.third, d, "system", "none") }
                .combine(repo.language) { s, e -> s.copy(language = e) }
                .combine(repo.appBackground) { s, bg -> s.copy(appBackground = bg) }
                .collect { _s.value = it }
        }
    }

    fun setTheme(t: AppTheme) = vmLaunch { repo.setTheme(t) }
    fun setNotif(b: Boolean) = vmLaunch { repo.setNotifications(b) }
    fun setReminder(b: Boolean) = vmLaunch { repo.setTaskReminder(b) }
    fun setReminderMin(m: Int) = vmLaunch { repo.setReminderMinutes(m) }
    fun setLang(l: String) = vmLaunch { repo.setLanguage(l) }
    fun setAppBackground(bg: String) = vmLaunch { repo.setAppBackground(bg) }
    private fun vmLaunch(block: suspend () -> Unit) = viewModelScope.launch { block() }
}

data class HeartParticle(
    val x: Float,
    val y: Float,
    val size: Float,
    val alpha: Float,
    val color: Color,
    val delay: Long
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    vm: SettingsViewModel = hiltViewModel(),
    onPomodoro: () -> Unit = {},
    onAchievements: () -> Unit = {},
    onCategories: () -> Unit = {},
    onAppointments: () -> Unit = {},
    onNatureSounds: () -> Unit = {},
    onExport: () -> Unit = {},
    onImport: () -> Unit = {}
) {
    val s by vm.state.collectAsState()
    val context = LocalContext.current
    var showTheme by remember { mutableStateOf(false) }
    var showLang by remember { mutableStateOf(false) }
    var showRemind by remember { mutableStateOf(false) }
    var showBgPicker by remember { mutableStateOf(false) }
    var showHearts by remember { mutableStateOf(false) }

    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.settings)) }) }) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            item { STitle(stringResource(R.string.appearance)) }
            item { SItem(Icons.Default.Palette, stringResource(R.string.theme_mode), s.theme.name) { showTheme = true } }
            item { SItem(Icons.Default.Image, stringResource(R.string.choose_app_bg), bgDisplayName(s.appBackground)) { showBgPicker = true } }
            item { HorizontalDivider() }
            item { STitle(stringResource(R.string.notifications)) }
            item { SSwitch(Icons.Default.Notifications, stringResource(R.string.enable_notifications), s.notifications) { vm.setNotif(it) } }
            item { SSwitch(Icons.Default.Alarm, stringResource(R.string.task_reminder), s.taskReminder, s.notifications) { vm.setReminder(it) } }
            item { SItem(Icons.Default.Timer, stringResource(R.string.reminder_time), "${s.reminderMinutes} ${stringResource(R.string.min_before)}") { showRemind = true } }
            item { HorizontalDivider() }
            item { STitle(stringResource(R.string.general)) }
            item { SItem(Icons.Default.Language, stringResource(R.string.language), langDisplay(s.language)) { showLang = true } }
            item { HorizontalDivider() }
            item { STitle(stringResource(R.string.features)) }
            item { SItem(Icons.Default.Timer, stringResource(R.string.focus_mode), stringResource(R.string.pomodoro_timer)) { onPomodoro() } }
            item { SItem(Icons.Default.Category, stringResource(R.string.categories), stringResource(R.string.manage_categories)) { onCategories() } }
            item { HorizontalDivider() }
            item { STitle(stringResource(R.string.data)) }
            item { SItem(Icons.Default.Download, stringResource(R.string.export_json), stringResource(R.string.backup_data)) { onExport() } }
            item { SItem(Icons.Default.Upload, stringResource(R.string.import_json), stringResource(R.string.restore_data)) { onImport() } }
            item { HorizontalDivider() }
            item { STitle(stringResource(R.string.about)) }
            item { SItem(Icons.Default.Info, stringResource(R.string.version), "2.0.0") }
            item {
                SItem(Icons.Default.Favorite, stringResource(R.string.made_by), "Barboura Islem", onClick = { showHearts = true })
            }
            item { SItem(Icons.Default.Email, stringResource(R.string.contact_us), "Islem9988@gmail.com") {
                val intent = Intent(Intent.ACTION_SENDTO).apply {
                    data = Uri.parse("mailto:Islem9988@gmail.com")
                }
                context.startActivity(Intent.createChooser(intent, context.getString(R.string.send_email)))
            } }
        }
    }

    if (showTheme) {
        AlertDialog(onDismissRequest = { showTheme = false }, title = { Text(stringResource(R.string.choose_theme)) },
            text = {
                Column {
                    listOf(
                        AppTheme.SYSTEM to stringResource(R.string.theme_system),
                        AppTheme.LIGHT to stringResource(R.string.theme_light),
                        AppTheme.DARK to stringResource(R.string.theme_dark),
                        AppTheme.GIRL to stringResource(R.string.theme_girl),
                        AppTheme.BOY to stringResource(R.string.theme_boy)
                    ).forEach { (t, l) ->
                        Row(modifier = Modifier.fillMaxWidth().clickable { vm.setTheme(t); showTheme = false }.padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = s.theme == t, onClick = null)
                            Spacer(Modifier.width(8.dp)); Text(l)
                        }
                    }
                }
            },
            confirmButton = { TextButton({ showTheme = false }) { Text(stringResource(R.string.cancel)) } })
    }

    if (showBgPicker) {
        BackgroundPickerDialog(currentBg = s.appBackground, onDismiss = { showBgPicker = false }) { bg ->
            vm.setAppBackground(bg)
            showBgPicker = false
        }
    }

    if (showLang) {
        AlertDialog(onDismissRequest = { showLang = false }, title = { Text(stringResource(R.string.language)) },
            text = {
                Column {
                    listOf(
                        "system" to stringResource(R.string.lang_system),
                        "en" to stringResource(R.string.lang_english),
                        "ar" to stringResource(R.string.lang_arabic),
                        "fr" to stringResource(R.string.lang_french)
                    ).forEach { (l, n) ->
                        Row(modifier = Modifier.fillMaxWidth().clickable {
                            applyLanguage(context, l)
                            vm.setLang(l)
                            showLang = false
                        }.padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = s.language == l, onClick = null)
                            Spacer(Modifier.width(8.dp)); Text(n)
                        }
                    }
                }
            },
            confirmButton = { TextButton({ showLang = false }) { Text(stringResource(R.string.cancel)) } })
    }
    if (showRemind) {
        AlertDialog(onDismissRequest = { showRemind = false }, title = { Text(stringResource(R.string.reminder_time)) },
            text = {
                Column {
                    listOf(5, 10, 15, 30, 60).forEach { m ->
                        Row(modifier = Modifier.fillMaxWidth().clickable { vm.setReminderMin(m); showRemind = false }.padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = s.reminderMinutes == m, onClick = null)
                            Spacer(Modifier.width(8.dp)); Text("$m ${stringResource(R.string.min_before)}")
                        }
                    }
                }
            },
            confirmButton = { TextButton({ showRemind = false }) { Text(stringResource(R.string.cancel)) } })
    }

    if (showHearts) {
        HeartAnimationOverlay(onDismiss = { showHearts = false })
    }
}

private fun bgDisplayName(bg: String): String = when (bg) {
    "none" -> "None"
    "stars" -> "Stars"
    "dots" -> "Dots"
    "waves" -> "Waves"
    "hex" -> "Hexagon"
    "cross" -> "Cross"
    else -> "None"
}

@Composable
fun BackgroundPickerDialog(
    currentBg: String,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit
) {
    val backgrounds = listOf(
        "none" to R.string.bg_none to Icons.Default.Block,
        "stars" to R.string.bg_stars to Icons.Default.Star,
        "dots" to R.string.bg_dots to Icons.Default.BlurOn,
        "waves" to R.string.bg_waves to Icons.Default.Waves,
        "hex" to R.string.bg_hex to Icons.Default.Hexagon,
        "cross" to R.string.bg_cross to Icons.Default.Add
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.choose_app_bg)) },
        text = {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.height(300.dp)
            ) {
                items(backgrounds) { entry ->
                    val (key, labelRes) = entry.first
                    val icon = entry.second
                    val isSelected = currentBg == key
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { onSelect(key) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) LumePrimary.copy(alpha = 0.15f)
                            else MaterialTheme.colorScheme.surfaceVariant
                        ),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(icon, null, tint = if (isSelected) LumePrimary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(32.dp))
                            Spacer(Modifier.height(4.dp))
                            Text(stringResource(labelRes), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected) LumePrimary else MaterialTheme.colorScheme.onSurface)
                            if (isSelected) {
                                Spacer(Modifier.height(2.dp))
                                Icon(Icons.Default.CheckCircle, null, tint = LumePrimary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton({ onDismiss() }) { Text(stringResource(R.string.cancel)) } }
    )
}

@Composable
fun HeartAnimationOverlay(onDismiss: () -> Unit) {
    var hearts by remember { mutableStateOf<List<HeartParticle>>(emptyList()) }

    LaunchedEffect(Unit) {
        val colors = listOf(Color(0xFFFF6B6B), Color(0xFFFF4757), Color(0xFFFFE4E1), Color(0xFFFF8FA3), Color(0xFFE84393))
        val rand = kotlin.random.Random(42)
        val particles = (0..20).map { i ->
            HeartParticle(
                x = rand.nextInt(100, 900) / 1000f,
                y = rand.nextInt(100, 900) / 1000f,
                size = rand.nextInt(16, 48).toFloat(),
                alpha = 1f,
                color = colors[rand.nextInt(colors.size)],
                delay = (i * 150).toLong()
            )
        }
        hearts = particles
        delay(3000)
        onDismiss()
    }

    Box(
        modifier = Modifier.fillMaxSize()
            .clickable(onClick = onDismiss)
    ) {
        hearts.forEach { h ->
            HeartParticle(h)
        }
        Box(
            modifier = Modifier.align(Alignment.Center)
        ) {
            val scale = animateFloatAsState(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
                label = "scale"
            )
            val alpha = animateFloatAsState(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 500),
                label = "alpha"
            )
            Icon(
                Icons.Default.Favorite,
                null,
                tint = Color(0xFFFF4757),
                modifier = Modifier.size(120.dp).scale(scale.value).alpha(alpha.value)
            )
        }
    }
}

@Composable
fun HeartParticle(h: HeartParticle) {
    val translateY = animateFloatAsState(
        targetValue = -200f,
        animationSpec = tween(durationMillis = 2000, delayMillis = h.delay.toInt(), easing = FastOutSlowInEasing),
        label = "translateY"
    )
    val alpha = animateFloatAsState(
        targetValue = 0f,
        animationSpec = tween(durationMillis = 2000, delayMillis = h.delay.toInt()),
        label = "alpha"
    )
    val scale = animateFloatAsState(
        targetValue = 0.3f,
        animationSpec = tween(durationMillis = 1500, delayMillis = h.delay.toInt(), easing = FastOutSlowInEasing),
        label = "scale"
    )

    Icon(
        Icons.Default.Favorite,
        null,
        tint = h.color,
        modifier = Modifier
            .offset(x = (h.x * 400).dp, y = (h.y * 800).dp)
            .alpha(alpha.value)
            .scale(scale.value)
            .size(h.size.dp)
    )
}

private fun langDisplay(lang: String): String {
    return when (lang) {
        "en" -> "English"
        "ar" -> "العربية"
        "fr" -> "Français"
        else -> "System"
    }
}

private fun applyLanguage(context: Context, langCode: String) {
    val locale = when (langCode) {
        "en" -> Locale("en")
        "ar" -> Locale("ar")
        "fr" -> Locale("fr")
        else -> Locale.getDefault()
    }
    Locale.setDefault(locale)

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        context.getSystemService(LocaleManager::class.java)?.applicationLocales =
            LocaleList(locale)
    } else {
        val res = context.resources
        val config = res.configuration
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        @Suppress("DEPRECATION")
        res.updateConfiguration(config, res.displayMetrics)
    }
}

@Composable fun STitle(t: String) = Text(t, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold,
    color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(vertical = 8.dp))

@Composable fun SItem(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, sub: String = "", onClick: () -> Unit = {}) {
    Row(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) { Text(title, style = MaterialTheme.typography.bodyLarge)
            if (sub.isNotEmpty()) Text(sub, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
    }
}

@Composable fun SSwitch(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, checked: Boolean, enabled: Boolean = true, onChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = if (enabled) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f), modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(16.dp)); Text(title, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = if (enabled) onChange else null, enabled = enabled)
    }
}
