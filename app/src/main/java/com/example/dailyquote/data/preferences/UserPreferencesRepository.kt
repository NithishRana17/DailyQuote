package com.example.dailyquote.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class UserPreferencesRepository(private val context: Context) {
    
    companion object {
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val ACCENT_COLOR_INDEX = intPreferencesKey("accent_color_index")
        val NOTIFICATION_HOUR = intPreferencesKey("notification_hour")
        val NOTIFICATION_MINUTE = intPreferencesKey("notification_minute")
    }
    
    val userPreferencesFlow: Flow<UserPreferences> = context.dataStore.data
        .map { preferences ->
            UserPreferences(
                fontScale = preferences[FONT_SCALE] ?: 1.0f,
                accentColorIndex = preferences[ACCENT_COLOR_INDEX] ?: 0,
                notificationHour = preferences[NOTIFICATION_HOUR] ?: 9,
                notificationMinute = preferences[NOTIFICATION_MINUTE] ?: 0
            )
        }
    
    suspend fun updateFontScale(scale: Float) {
        context.dataStore.edit { preferences ->
            preferences[FONT_SCALE] = scale
        }
    }
    
    suspend fun updateAccentColorIndex(index: Int) {
        context.dataStore.edit { preferences ->
            preferences[ACCENT_COLOR_INDEX] = index
        }
    }
    
    suspend fun updateNotificationTime(hour: Int, minute: Int) {
        context.dataStore.edit { preferences ->
            preferences[NOTIFICATION_HOUR] = hour
            preferences[NOTIFICATION_MINUTE] = minute
        }
    }
}

data class UserPreferences(
    val fontScale: Float,
    val accentColorIndex: Int,
    val notificationHour: Int,
    val notificationMinute: Int
)
