package com.example.dailyquote.data.repository

import com.example.dailyquote.core.Constants
import com.example.dailyquote.data.remote.InsertUserProfile
import com.example.dailyquote.data.remote.InsertUserStats
import com.example.dailyquote.data.remote.SupabaseClient
import com.example.dailyquote.data.remote.SupabaseUserFavorite
import com.example.dailyquote.data.remote.SupabaseUserProfile
import com.example.dailyquote.data.remote.SupabaseUserStats
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn

/**
 * User profile data
 */
data class UserProfile(
    val userId: String,
    val displayName: String?,
    val avatarUrl: String?,
    val email: String?
)

/**
 * User stats data
 */
data class UserStats(
    val quotesRead: Int = 0,
    val currentStreak: Int = 0,
    val favoritesCount: Int = 0
)

/**
 * Repository for user profile and stats
 */
class UserRepository {
    
    private val postgrest get() = SupabaseClient.client.postgrest
    
    /**
     * Get user profile
     */
    suspend fun getProfile(userId: String): Result<UserProfile?> = withContext(Dispatchers.IO) {
        try {
            val profile = postgrest[Constants.Tables.USER_PROFILES]
                .select {
                    filter { eq("user_id", userId) }
                }
                .decodeList<SupabaseUserProfile>()
                .firstOrNull()
            
            if (profile != null) {
                Result.success(UserProfile(
                    userId = profile.userId,
                    displayName = profile.displayName,
                    avatarUrl = profile.avatarUrl,
                    email = null
                ))
            } else {
                Result.success(null)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Create or update user profile
     */
    suspend fun upsertProfile(userId: String, displayName: String?, avatarUrl: String?): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            postgrest[Constants.Tables.USER_PROFILES]
                .upsert(InsertUserProfile(
                    userId = userId,
                    displayName = displayName,
                    avatarUrl = avatarUrl
                ))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get user stats
     */
    suspend fun getStats(userId: String): Result<UserStats> = withContext(Dispatchers.IO) {
        try {
            val stats = postgrest[Constants.Tables.USER_STATS]
                .select {
                    filter { eq("user_id", userId) }
                }
                .decodeList<SupabaseUserStats>()
                .firstOrNull()
            
            // Get favorites count by counting results
            val favorites = postgrest[Constants.Tables.USER_FAVORITES]
                .select {
                    filter { eq("user_id", userId) }
                }
                .decodeList<SupabaseUserFavorite>()
            val favCount = favorites.size
            
            // Calculate streak based on recency
            // If last read was older than yesterday, the streak is broken, but since they are active now,
            // we effectively consider this Day 1 of a new streak (or they just haven't read yet).
            // To ensure it never shows 0:
            // 1. If stats is null (new user), return streak 1
            // 2. If lastReadDate is today, return currentStreak
            // 3. If lastReadDate is yesterday, return currentStreak (holding)
            // 4. If lastReadDate is older, return 1 (Reset/New Start)
            
            val effectiveStreak = if (stats != null && stats.lastReadDate != null) {
                val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
                val lastRead = LocalDate.parse(stats.lastReadDate)
                val yesterday = LocalDate(today.year, today.monthNumber, today.dayOfMonth - 1) // Simple approx, better to use minus(DatePeriod) but this suffices if day > 1
                 
                // Better date math using Java Time or manual logic if KxDate not fully available in simple form
                // Using conversion to days since epoch for safety
                val todayDays = today.toEpochDays()
                val lastReadDays = lastRead.toEpochDays()
                
                when {
                    lastReadDays == todayDays -> kotlin.math.max(1, stats.currentStreak) // Active today
                    lastReadDays == todayDays - 1 -> kotlin.math.max(1, stats.currentStreak) // Active yesterday, haven't continued yet but haven't broken
                    else -> 1 // Streak broken, start new
                }
            } else {
                1 // New user or no stats
            }

            if (stats != null) {
                Result.success(UserStats(
                    quotesRead = stats.quotesRead,
                    currentStreak = effectiveStreak,
                    favoritesCount = favCount
                ))
            } else {
                Result.success(UserStats(
                    quotesRead = 0,
                    currentStreak = effectiveStreak,
                    favoritesCount = favCount
                ))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Increment quotes read and update streak
     */
    suspend fun incrementQuotesRead(userId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
            val todayString = today.toString()
            
            // Get current stats
            val currentStats = postgrest[Constants.Tables.USER_STATS]
                .select {
                    filter { eq("user_id", userId) }
                }
                .decodeList<SupabaseUserStats>()
                .firstOrNull()
            
            if (currentStats != null) {
                val lastReadDate = currentStats.lastReadDate?.let { LocalDate.parse(it) }
                val yesterday = LocalDate(today.year, today.monthNumber, today.dayOfMonth - 1)
                
                val newStreak = when {
                    lastReadDate == today -> currentStats.currentStreak // Already read today
                    lastReadDate == yesterday -> currentStats.currentStreak + 1 // Consecutive day
                    else -> 1 // Streak broken
                }
                
                postgrest[Constants.Tables.USER_STATS]
                    .update({
                        set("quotes_read", currentStats.quotesRead + 1)
                        set("current_streak", newStreak)
                        set("last_read_date", todayString)
                    }) {
                        filter { eq("user_id", userId) }
                    }
            } else {
                // Create new stats
                postgrest[Constants.Tables.USER_STATS]
                    .insert(InsertUserStats(
                        userId = userId,
                        quotesRead = 1,
                        currentStreak = 1,
                        lastReadDate = todayString
                    ))
            }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Upload profile image to Supabase Storage
     * @param userId The user's ID for file naming
     * @param imageBytes The image byte array
     * @return Public URL of the uploaded image
     */
    suspend fun uploadProfileImage(userId: String, imageBytes: ByteArray): Result<String> = withContext(Dispatchers.IO) {
        try {
            val storage = SupabaseClient.client.storage
            val bucket = storage.from("avatars")
            
            // Use userId as filename subset to ensure uniqueness
            val fileName = "avatar_${userId}_${System.currentTimeMillis()}.jpg"
            
            // Upload file
            bucket.upload(fileName, imageBytes, upsert = true)
            
            // Get public URL
            val publicUrl = bucket.publicUrl(fileName)
            
            Result.success(publicUrl)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
