package com.lume.organizer.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.lume.organizer.data.model.AppTheme
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dataStore = context.settingsDataStore

    private object Keys {
        val THEME = stringPreferencesKey("app_theme")
        val NOTIFICATIONS = booleanPreferencesKey("notifications")
        val TASK_REMINDER = booleanPreferencesKey("task_reminder")
        val REMINDER_MINUTES = intPreferencesKey("reminder_minutes")
        val LANGUAGE = stringPreferencesKey("language")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val APP_BACKGROUND = stringPreferencesKey("app_background")
    }

    val appTheme: Flow<AppTheme> = dataStore.data.map { p ->
        val v = p[Keys.THEME] ?: AppTheme.SYSTEM.name
        AppTheme.valueOf(v)
    }

    val notifications: Flow<Boolean> = dataStore.data.map { it[Keys.NOTIFICATIONS] ?: true }
    val taskReminder: Flow<Boolean> = dataStore.data.map { it[Keys.TASK_REMINDER] ?: true }
    val reminderMinutes: Flow<Int> = dataStore.data.map { it[Keys.REMINDER_MINUTES] ?: 15 }
    val language: Flow<String> = dataStore.data.map { it[Keys.LANGUAGE] ?: "system" }
    val dynamicColor: Flow<Boolean> = dataStore.data.map { it[Keys.DYNAMIC_COLOR] ?: true }
    val appBackground: Flow<String> = dataStore.data.map { it[Keys.APP_BACKGROUND] ?: "none" }

    suspend fun setTheme(t: AppTheme) { dataStore.edit { it[Keys.THEME] = t.name } }
    suspend fun setNotifications(b: Boolean) { dataStore.edit { it[Keys.NOTIFICATIONS] = b } }
    suspend fun setTaskReminder(b: Boolean) { dataStore.edit { it[Keys.TASK_REMINDER] = b } }
    suspend fun setReminderMinutes(m: Int) { dataStore.edit { it[Keys.REMINDER_MINUTES] = m } }
    suspend fun setLanguage(l: String) { dataStore.edit { it[Keys.LANGUAGE] = l } }
    suspend fun setDynamicColor(b: Boolean) { dataStore.edit { it[Keys.DYNAMIC_COLOR] = b } }
    suspend fun setAppBackground(bg: String) { dataStore.edit { it[Keys.APP_BACKGROUND] = bg } }
}
