package com.example.dailyquote.data.auth

import android.content.Context
import android.content.SharedPreferences
import com.example.dailyquote.core.Constants
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Manages user session persistence using SharedPreferences
 * Singleton to ensure StateFlow changes are observed across all components
 */
class SessionManager private constructor(context: Context) {
    
    companion object {
        @Volatile
        private var INSTANCE: SessionManager? = null
        
        private const val KEY_NOTIFICATION_ENABLED = "notification_enabled"
        private const val KEY_NOTIFICATION_HOUR = "notification_hour"
        private const val KEY_NOTIFICATION_MINUTE = "notification_minute"
        
        fun getInstance(context: Context): SessionManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SessionManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
    
    private val prefs: SharedPreferences = context.getSharedPreferences(
        Constants.Prefs.PREFS_NAME,
        Context.MODE_PRIVATE
    )
    
    private val _isLoggedIn = MutableStateFlow(hasValidSession())
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()
    
    private val _isDarkMode = MutableStateFlow(prefs.getBoolean(Constants.Prefs.KEY_THEME_MODE, true))
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()
    
    /**
     * Save access token
     */
    fun saveAccessToken(token: String) {
        prefs.edit().putString(Constants.Prefs.KEY_ACCESS_TOKEN, token).apply()
        _isLoggedIn.value = true
    }
    
    /**
     * Get access token
     */
    fun getAccessToken(): String? {
        return prefs.getString(Constants.Prefs.KEY_ACCESS_TOKEN, null)
    }
    
    /**
     * Save refresh token
     */
    fun saveRefreshToken(token: String) {
        prefs.edit().putString(Constants.Prefs.KEY_REFRESH_TOKEN, token).apply()
    }
    
    /**
     * Get refresh token
     */
    fun getRefreshToken(): String? {
        return prefs.getString(Constants.Prefs.KEY_REFRESH_TOKEN, null)
    }
    
    /**
     * Save user ID
     */
    fun saveUserId(userId: String) {
        prefs.edit().putString(Constants.Prefs.KEY_USER_ID, userId).apply()
    }
    
    /**
     * Get user ID
     */
    fun getUserId(): String? {
        return prefs.getString(Constants.Prefs.KEY_USER_ID, null)
    }
    
    /**
     * Check if user has a valid session
     */
    fun hasValidSession(): Boolean {
        return getAccessToken() != null && getUserId() != null
    }
    
    /**
     * Clear all session data (logout) - keeps only theme preference
     */
    fun clearSession() {
        val currentTheme = getThemeMode() // Preserve theme preference
        prefs.edit()
            .clear() // Clear everything
            .putBoolean(Constants.Prefs.KEY_THEME_MODE, currentTheme) // Restore theme
            .apply()
        _isLoggedIn.value = false
    }
    
    /**
     * Save theme mode preference
     */
    fun saveThemeMode(isDarkMode: Boolean) {
        prefs.edit().putBoolean(Constants.Prefs.KEY_THEME_MODE, isDarkMode).apply()
        _isDarkMode.value = isDarkMode
    }
    
    /**
     * Get theme mode preference (true = dark, false = light)
     */
    fun getThemeMode(): Boolean {
        return prefs.getBoolean(Constants.Prefs.KEY_THEME_MODE, true)
    }
    
    /**
     * Save notification settings
     */
    fun saveNotificationSettings(enabled: Boolean, hour: Int, minute: Int) {
        prefs.edit()
            .putBoolean(KEY_NOTIFICATION_ENABLED, enabled)
            .putInt(KEY_NOTIFICATION_HOUR, hour)
            .putInt(KEY_NOTIFICATION_MINUTE, minute)
            .apply()
    }
    
    /**
     * Get notification settings
     */
    fun getNotificationSettings(): Triple<Boolean, Int, Int> {
        return Triple(
            prefs.getBoolean(KEY_NOTIFICATION_ENABLED, false),
            prefs.getInt(KEY_NOTIFICATION_HOUR, 8),
            prefs.getInt(KEY_NOTIFICATION_MINUTE, 0)
        )
    }
}
