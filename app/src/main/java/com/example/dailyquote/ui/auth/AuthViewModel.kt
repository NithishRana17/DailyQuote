package com.example.dailyquote.ui.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.dailyquote.core.Constants
import com.example.dailyquote.data.auth.AuthRepository
import com.example.dailyquote.data.auth.SessionManager
import com.example.dailyquote.data.repository.UserRepository
import io.github.jan.supabase.gotrue.user.UserInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * UI State for authentication screens
 */
data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val currentUser: UserInfo? = null,
    val error: String? = null,
    val successMessage: String? = null
)

/**
 * ViewModel for authentication operations
 */
class AuthViewModel(application: Application) : AndroidViewModel(application) {
    
    private val sessionManager = SessionManager.getInstance(application.applicationContext)
    private val authRepository = AuthRepository(sessionManager)
    private val userRepository = UserRepository()
    
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()
    
    init {
        // Observe session state changes - reset when user signs out
        viewModelScope.launch {
            sessionManager.isLoggedIn.collect { isLoggedIn ->
                if (!isLoggedIn) {
                    // User signed out - reset state
                    _uiState.value = AuthUiState(isLoading = false, isLoggedIn = false)
                }
            }
        }
        
        // Check if already logged in
        checkAuthState()
    }
    
    /**
     * Check if user is already logged in
     */
    private fun checkAuthState() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            // Only restore if session manager says we're logged in
            if (sessionManager.isLoggedIn.value && authRepository.isLoggedIn()) {
                val restored = authRepository.restoreSession()
                if (restored) {
                    val user = authRepository.getCurrentUser()
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isLoggedIn = true,
                        currentUser = user
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isLoggedIn = false
                    )
                }
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isLoggedIn = false
                )
            }
        }
    }
    
    /**
     * Sign up with email and password
     */
    fun signUp(name: String, email: String, password: String, confirmPassword: String) {
        // Validation
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            _uiState.value = _uiState.value.copy(error = Constants.Errors.EMPTY_FIELD)
            return
        }
        
        if (!isValidEmail(email)) {
            _uiState.value = _uiState.value.copy(error = Constants.Errors.INVALID_EMAIL)
            return
        }
        
        if (password.length < 6) {
            _uiState.value = _uiState.value.copy(error = Constants.Errors.WEAK_PASSWORD)
            return
        }
        
        if (password != confirmPassword) {
            _uiState.value = _uiState.value.copy(error = Constants.Errors.PASSWORDS_DONT_MATCH)
            return
        }
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            authRepository.signUp(email, password, name)
                .onSuccess { user ->
                    // After successful signup, sign in the user
                    authRepository.signIn(email, password)
                        .onSuccess { signedInUser ->
                            // Create user profile with name
                            val userId = signedInUser.id
                            userRepository.upsertProfile(userId, name, null)
                            
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                isLoggedIn = true,
                                currentUser = signedInUser,
                                successMessage = Constants.Success.ACCOUNT_CREATED
                            )
                        }
                        .onFailure { signInError ->
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                error = "Account created but sign-in failed. Please log in manually."
                            )
                        }
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message ?: Constants.Errors.AUTH_ERROR
                    )
                }
        }
    }
    
    /**
     * Sign in with email and password
     */
    fun signIn(email: String, password: String) {
        // Validation
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = _uiState.value.copy(error = Constants.Errors.EMPTY_FIELD)
            return
        }
        
        if (!isValidEmail(email)) {
            _uiState.value = _uiState.value.copy(error = Constants.Errors.INVALID_EMAIL)
            return
        }
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            authRepository.signIn(email, password)
                .onSuccess { user ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isLoggedIn = true,
                        currentUser = user
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message ?: Constants.Errors.AUTH_ERROR
                    )
                }
        }
    }
    
    /**
     * Sign out
     */
    fun signOut() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            authRepository.signOut()
            
            _uiState.value = AuthUiState(
                isLoggedIn = false,
                successMessage = Constants.Success.LOGGED_OUT
            )
        }
    }
    
    /**
     * Reset password
     */
    
    /**
     * Clear error message
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
    
    /**
     * Clear success message
     */
    fun clearSuccessMessage() {
        _uiState.value = _uiState.value.copy(successMessage = null)
    }
    
    /**
     * Get current user ID
     */
    fun getCurrentUserId(): String? {
        return authRepository.getCurrentUserId()
    }
    
    /**
     * Validate email format
     */
    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
}
