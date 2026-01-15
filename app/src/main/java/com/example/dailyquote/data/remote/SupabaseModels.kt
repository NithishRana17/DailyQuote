package com.example.dailyquote.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Supabase data models matching the database schema
 */

@Serializable
data class SupabaseQuote(
    val id: Long,
    val text: String,
    val author: String,
    val category: String,
    @SerialName("created_at")
    val createdAt: String? = null
)

@Serializable
data class SupabaseUserFavorite(
    val id: Long? = null,
    @SerialName("user_id")
    val userId: String,
    @SerialName("quote_id")
    val quoteId: Long,
    @SerialName("created_at")
    val createdAt: String? = null
)

@Serializable
data class SupabaseCollection(
    val id: Long? = null,
    @SerialName("user_id")
    val userId: String,
    val name: String,
    @SerialName("created_at")
    val createdAt: String? = null
)

@Serializable
data class SupabaseCollectionItem(
    val id: Long? = null,
    @SerialName("collection_id")
    val collectionId: Long,
    @SerialName("quote_id")
    val quoteId: Long,
    @SerialName("added_at")
    val addedAt: String? = null
)

@Serializable
data class SupabaseUserProfile(
    @SerialName("user_id")
    val userId: String,
    @SerialName("display_name")
    val displayName: String? = null,
    @SerialName("avatar_url")
    val avatarUrl: String? = null,
    @SerialName("created_at")
    val createdAt: String? = null
)

@Serializable
data class SupabaseUserStats(
    @SerialName("user_id")
    val userId: String,
    @SerialName("quotes_read")
    val quotesRead: Int = 0,
    @SerialName("current_streak")
    val currentStreak: Int = 0,
    @SerialName("last_read_date")
    val lastReadDate: String? = null,
    @SerialName("updated_at")
    val updatedAt: String? = null
)

/**
 * Insert models (without auto-generated fields)
 */

@Serializable
data class InsertUserFavorite(
    @SerialName("user_id")
    val userId: String,
    @SerialName("quote_id")
    val quoteId: Long
)

@Serializable
data class InsertCollection(
    @SerialName("user_id")
    val userId: String,
    val name: String
)

@Serializable
data class InsertCollectionItem(
    @SerialName("collection_id")
    val collectionId: Long,
    @SerialName("quote_id")
    val quoteId: Long
)

@Serializable
data class InsertUserProfile(
    @SerialName("user_id")
    val userId: String,
    @SerialName("display_name")
    val displayName: String? = null,
    @SerialName("avatar_url")
    val avatarUrl: String? = null
)

@Serializable
data class InsertUserStats(
    @SerialName("user_id")
    val userId: String,
    @SerialName("quotes_read")
    val quotesRead: Int = 0,
    @SerialName("current_streak")
    val currentStreak: Int = 0,
    @SerialName("last_read_date")
    val lastReadDate: String? = null
)
