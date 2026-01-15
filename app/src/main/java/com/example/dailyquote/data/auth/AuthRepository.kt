package com.example.dailyquote.data.auth

import com.example.dailyquote.core.Constants
import com.example.dailyquote.data.remote.SupabaseClient
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.providers.builtin.Email
import io.github.jan.supabase.gotrue.user.UserInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext


/**
 * Repository for handling authentication operations with Supabase
 */
class AuthRepository(
    private val sessionManager: SessionManager
) {
    
    // In 2.6.1, the extension might be 'auth'
    private val auth = SupabaseClient.client.auth
    
    /**
     * Sign up with email and password
     */
    suspend fun signUp(email: String, password: String, name: String): Result<UserInfo?> = withContext(Dispatchers.IO) {
        try {
            // Create user with metadata
            val data = kotlinx.serialization.json.buildJsonObject {
                put("full_name", kotlinx.serialization.json.JsonPrimitive(name))
            }
            
            auth.signUpWith(Email) {
                this.email = email
                this.password = password
                this.data = data
            }
            
            // Return user if available (depends on auto-confirm settings)
            Result.success(auth.currentUserOrNull())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Sign in with email and password
     */
    suspend fun signIn(email: String, password: String): Result<UserInfo> = withContext(Dispatchers.IO) {
        try {
            auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
            
            val session = auth.currentSessionOrNull()
            val user = auth.currentUserOrNull()
            
            if (session != null && user != null) {
                sessionManager.saveAccessToken(session.accessToken)
                session.refreshToken?.let { sessionManager.saveRefreshToken(it) }
                sessionManager.saveUserId(user.id)
                Result.success(user)
            } else {
                Result.failure(Exception(Constants.Errors.AUTH_ERROR))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Sign out
     */
    suspend fun signOut(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            auth.signOut()
            sessionManager.clearSession()
            Result.success(Unit)
        } catch (e: Exception) {
            sessionManager.clearSession()
            Result.failure(e)
        }
    }
    
    /**
     * Send password reset email
     */
    suspend fun resetPassword(email: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            auth.resetPasswordForEmail(email)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get current user
     */
    suspend fun getCurrentUser(): UserInfo? = withContext(Dispatchers.IO) {
        try {
            auth.currentUserOrNull()
        } catch (e: Exception) {
            null
        }
    }

    
    /**
     * Try to restore session from stored tokens
     */
    suspend fun restoreSession(): Boolean = withContext(Dispatchers.IO) {
        try {
            val accessToken = sessionManager.getAccessToken()
            val refreshToken = sessionManager.getRefreshToken()
            
            if (accessToken != null && refreshToken != null) {
                // In 2.x we might just need to check if session is valid or refresh it manually if needed
                // For simplicity, we assume if we have tokens we might be good or let the auto-refresh handle it
                // But let's try to verify
                try {
                     auth.retrieveUser(accessToken)
                     true
                } catch (e: Exception) {
                    // Try refresh?
                    try {
                        auth.refreshCurrentSession()
                        true
                    } catch (e2: Exception) {
                        false
                    }
                }
            } else {
                false
            }
        } catch (e: Exception) {
            sessionManager.clearSession()
            false
        }
    }
    
    /**
     * Check if user is logged in
     */
    fun isLoggedIn(): Boolean {
        return sessionManager.hasValidSession()
    }
    
    /**
     * Get current user ID
     */
    fun getCurrentUserId(): String? {
        return sessionManager.getUserId()
    }
    
    /**
     * Re-authenticate user to verify password
     */
    suspend fun reauthenticate(password: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val user = auth.currentUserOrNull()
            val email = user?.email
            
            if (email != null) {
                // Try to sign in to verify credentials
                auth.signInWith(Email) {
                    this.email = email
                    this.password = password
                }
                Result.success(Unit)
            } else {
                Result.failure(Exception("User email not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Update password
     */
    suspend fun updatePassword(newPassword: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            auth.updateUser {
                password = newPassword
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
