package com.example.dailyquote.ui.screens.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.dailyquote.data.auth.AuthRepository
import com.example.dailyquote.data.auth.SessionManager
import com.example.dailyquote.data.preferences.UserPreferencesRepository
import com.example.dailyquote.data.repository.CollectionsRepository
import com.example.dailyquote.data.repository.UserProfile
import com.example.dailyquote.data.repository.UserRepository
import com.example.dailyquote.data.repository.UserStats
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * UI State for Profile Screen
 */
data class ProfileUiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val isOffline: Boolean = false,
    val userEmail: String = "",
    val profile: UserProfile? = null,
    val stats: UserStats = UserStats(),
    val isDarkMode: Boolean = true,
    val showEditProfileDialog: Boolean = false,
    val editProfileLoading: Boolean = false,
    val editProfileError: String? = null,
    val showNotificationDialog: Boolean = false,
    val notificationEnabled: Boolean = false,
    val notificationHour: Int = 8,
    val notificationMinute: Int = 0,
    val fontScale: Float = 1.0f,
    val accentColorIndex: Int = 0,
    val error: String? = null
)

/**
 * ViewModel for Profile Screen
 */
class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    
    private val sessionManager = SessionManager.getInstance(application.applicationContext)
    private val authRepository = AuthRepository(sessionManager)
    private val userRepository = UserRepository()
    private val userPreferencesRepository = UserPreferencesRepository(application.applicationContext)
    
    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()
    
    init {
        loadProfile()
        // Notification settings now loaded from UserPreferences
        
        viewModelScope.launch {
            CollectionsRepository.refreshTrigger.collect {
                // Reload stats when collections/favorites update
                loadProfile()
            }
        }
        
        // Observe network state
        viewModelScope.launch {
            com.example.dailyquote.core.NetworkUtils.observeNetworkState(application.applicationContext).collect { isOnline ->
                _uiState.value = _uiState.value.copy(isOffline = !isOnline)
            }
        }
        
        // Observe user preferences
        viewModelScope.launch {
            userPreferencesRepository.userPreferencesFlow.collectLatest { preferences ->
                _uiState.value = _uiState.value.copy(
                    fontScale = preferences.fontScale,
                    accentColorIndex = preferences.accentColorIndex,
                    notificationHour = preferences.notificationHour,
                    notificationMinute = preferences.notificationMinute,
                    // Assuming enabled state is derived or stored nearby. 
                    // For now, if hour/minute are set, we assume enabled or keep existing logic.
                    // But wait, Notification Enabled toggle is separate. 
                    // Let's keep enable/disable in SessionManager or migrate it properly.
                    // For simply sync, we just update local state.
                )
            }
        }
    }
    
    /**
     * Load user profile and stats
     */
    fun loadProfile() {
        val userId = authRepository.getCurrentUserId()
        
        if (userId == null) {
            _uiState.value = _uiState.value.copy(isLoggedIn = false)
            return
        }
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, isLoggedIn = true)
            
            // Get current user email
            val user = authRepository.getCurrentUser()
            val email = user?.email ?: ""
            
            _uiState.value = _uiState.value.copy(userEmail = email)
            
            // Load theme preference
            val isDark = sessionManager.getThemeMode()
            _uiState.value = _uiState.value.copy(isDarkMode = isDark)
            
            // Load profile
            userRepository.getProfile(userId)
                .onSuccess { profile ->
                    _uiState.value = _uiState.value.copy(profile = profile)
                }
            
            // Load stats
            userRepository.getStats(userId)
                .onSuccess { stats ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        stats = stats
                    )
                }
                .onFailure {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                }
        }
    }
    
    /**
     * Update display name
     */
    fun updateDisplayName(name: String) {
        val userId = authRepository.getCurrentUserId() ?: return
        
        viewModelScope.launch {
            userRepository.upsertProfile(userId, name, _uiState.value.profile?.avatarUrl)
                .onSuccess {
                    loadProfile()
                }
        }
    }
    
    /**
     * Toggle dark mode
     */
    fun toggleDarkMode() {
        val newMode = !_uiState.value.isDarkMode
        sessionManager.saveThemeMode(newMode)
        _uiState.value = _uiState.value.copy(isDarkMode = newMode)
    }
    
    /**
     * Sign out
     */
    fun signOut(onComplete: () -> Unit) {
        viewModelScope.launch {
            authRepository.signOut()
            _uiState.value = ProfileUiState()
            onComplete()
        }
    }
    
    /**
     * Clear error
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
    
    /**
     * Show Edit Profile Dialog
     */
    fun showEditProfileDialog() {
        _uiState.value = _uiState.value.copy(showEditProfileDialog = true, editProfileError = null)
    }
    
    /**
     * Hide Edit Profile Dialog
     */
    fun hideEditProfileDialog() {
        _uiState.value = _uiState.value.copy(showEditProfileDialog = false, editProfileError = null)
    }
    
    /**
     * Update profile with name, password, and/or image
     */
    fun updateProfile(
        name: String,
        currentPassword: String?,
        newPassword: String?,
        imageUri: android.net.Uri?
    ) {
        val userId = authRepository.getCurrentUserId() ?: return
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(editProfileLoading = true, editProfileError = null)
            
            try {
                // Update password if provided
                if (!currentPassword.isNullOrBlank() && !newPassword.isNullOrBlank()) {
                    // Verify old password first
                    val authResult = authRepository.reauthenticate(currentPassword)
                    if (authResult.isFailure) {
                        _uiState.value = _uiState.value.copy(
                            editProfileLoading = false,
                            editProfileError = "Incorrect current password"
                        )
                        return@launch
                    }
                    
                    // Old password verified, update to new password
                    authRepository.updatePassword(newPassword)
                        .onFailure { error ->
                            _uiState.value = _uiState.value.copy(
                                editProfileLoading = false,
                                editProfileError = error.message ?: "Password update failed"
                            )
                            return@launch
                        }
                }
                
                // Update profile name (and avatar URL if image uploaded)
                var avatarUrl = _uiState.value.profile?.avatarUrl
                
                // Upload image if provided
                if (imageUri != null) {
                    try {
                        val context = getApplication<android.app.Application>()
                        val inputStream = context.contentResolver.openInputStream(imageUri)
                        val imageBytes = inputStream?.readBytes()
                        inputStream?.close()
                        
                        if (imageBytes != null) {
                            userRepository.uploadProfileImage(userId, imageBytes)
                                .onSuccess { url ->
                                    avatarUrl = url
                                }
                                .onFailure { error ->
                                    _uiState.value = _uiState.value.copy(
                                        editProfileLoading = false,
                                        editProfileError = "Image upload failed: ${error.message}"
                                    )
                                    return@launch
                                }
                        }
                    } catch (e: Exception) {
                        _uiState.value = _uiState.value.copy(
                            editProfileLoading = false,
                            editProfileError = "Failed to read image: ${e.message}"
                        )
                        return@launch
                    }
                }
                
                userRepository.upsertProfile(userId, name, avatarUrl)
                    .onSuccess {
                        _uiState.value = _uiState.value.copy(
                            editProfileLoading = false,
                            showEditProfileDialog = false
                        )
                        loadProfile()
                    }
                    .onFailure { error ->
                        _uiState.value = _uiState.value.copy(
                            editProfileLoading = false,
                            editProfileError = error.message ?: "Profile update failed"
                        )
                    }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    editProfileLoading = false,
                    editProfileError = e.message ?: "An error occurred"
                )
            }
        }
    }
    
    /**
     * Show Notification Settings Dialog
     */
    fun showNotificationDialog() {
        _uiState.value = _uiState.value.copy(showNotificationDialog = true)
    }
    
    /**
     * Hide Notification Settings Dialog
     */
    fun hideNotificationDialog() {
        _uiState.value = _uiState.value.copy(showNotificationDialog = false)
    }
    
    /**
     * Save notification settings and schedule/cancel notifications
     */
    /**
     * Save notification settings
     */
    fun saveNotificationSettings(enabled: Boolean, hour: Int, minute: Int) {
        val context = getApplication<android.app.Application>()
        
        // Save enable state to SessionManager (legacy/easy)
        sessionManager.saveNotificationSettings(enabled, hour, minute)
        
        // Save time to DataStore (Source of Truth)
        viewModelScope.launch {
            userPreferencesRepository.updateNotificationTime(hour, minute)
        }
        
        // Update UI state
        _uiState.value = _uiState.value.copy(
            notificationEnabled = enabled,
            notificationHour = hour,
            notificationMinute = minute,
            showNotificationDialog = false
        )
        
        // Schedule or cancel notifications
        if (enabled) {
            com.example.dailyquote.core.NotificationScheduler.scheduleDailyNotification(context, hour, minute)
        } else {
            com.example.dailyquote.core.NotificationScheduler.cancelDailyNotification(context)
        }
    }
    
    fun updateFontScale(scale: Float) {
        viewModelScope.launch {
            userPreferencesRepository.updateFontScale(scale)
        }
    }
    
    fun updateAccentColorIndex(index: Int) {
        viewModelScope.launch {
            userPreferencesRepository.updateAccentColorIndex(index)
        }
    }
    
    /**
     * Load notification settings from preferences (Legacy + DataStore sync)
     */
    private fun loadNotificationSettings() {
        // We rely on the Flow collection for hour/minute now.
        // But need to load 'enabled' state from SessionManager still
        val (enabled, _, _) = sessionManager.getNotificationSettings()
        _uiState.value = _uiState.value.copy(notificationEnabled = enabled)
    }
}
