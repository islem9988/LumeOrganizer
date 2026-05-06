package com.lume.organizer.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.notePrefsDataStore: androidx.datastore.core.DataStore<androidx.datastore.preferences.core.Preferences> by preferencesDataStore(name = "note_prefs")

@Singleton
class NotePreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dataStore = context.notePrefsDataStore

    private object Keys {
        val NOTES_PIN = stringPreferencesKey("notes_pin")
    }

    val hasPin: Flow<Boolean> = dataStore.data.map { prefs ->
        !prefs[Keys.NOTES_PIN].isNullOrBlank()
    }

    val pinHash: Flow<String> = dataStore.data.map { prefs ->
        prefs[Keys.NOTES_PIN] ?: ""
    }

    suspend fun setPin(pin: String) {
        dataStore.edit { it[Keys.NOTES_PIN] = pin.hashCode().toString() }
    }

    suspend fun removePin() {
        dataStore.edit { it.remove(Keys.NOTES_PIN) }
    }

    suspend fun verifyPin(pin: String): Boolean {
        val prefs = dataStore.data.first()
        val storedHash = prefs[Keys.NOTES_PIN] ?: ""
        return storedHash == pin.hashCode().toString()
    }
}
