package com.example.dailyquote.data.repository

import com.example.dailyquote.core.Constants
import com.example.dailyquote.data.model.Quote
import com.example.dailyquote.data.remote.InsertCollection
import com.example.dailyquote.data.remote.InsertCollectionItem
import com.example.dailyquote.data.remote.InsertUserFavorite
import com.example.dailyquote.data.remote.SupabaseClient
import com.example.dailyquote.data.remote.SupabaseCollection
import com.example.dailyquote.data.remote.SupabaseCollectionItem
import com.example.dailyquote.data.remote.SupabaseQuote
import com.example.dailyquote.data.remote.SupabaseUserFavorite
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.withContext

/**
 * Data class for Collection with quote count
 */
data class Collection(
    val id: Long,
    val name: String,
    val quoteCount: Int = 0,
    val userId: String = ""
)

/**
 * Repository for managing collections and favorites
 */
/**
 * Repository for managing collections and favorites
 */
object CollectionsRepository {
    
    private val postgrest get() = SupabaseClient.client.postgrest
    
    // Shared flow to notify updates
    private val _refreshTrigger = kotlinx.coroutines.flow.MutableSharedFlow<Unit>(replay = 1)
    val refreshTrigger = _refreshTrigger.asSharedFlow()
    
    private suspend fun notifyUpdate() {
        _refreshTrigger.emit(Unit)
    }
    
    // ===== FAVORITES =====
    
    /**
     * Add quote to favorites
     */
    suspend fun addToFavorites(userId: String, quoteId: Long): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            postgrest[Constants.Tables.USER_FAVORITES]
                .insert(InsertUserFavorite(userId = userId, quoteId = quoteId)) {
                    select() // Confirm insertion
                }
            notifyUpdate()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Remove quote from favorites
     */
    suspend fun removeFromFavorites(userId: String, quoteId: Long): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            postgrest[Constants.Tables.USER_FAVORITES]
                .delete {
                    filter {
                        eq("user_id", userId)
                        eq("quote_id", quoteId)
                    }
                }
            notifyUpdate()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Check if quote is in favorites
     */
    suspend fun isFavorite(userId: String, quoteId: Long): Boolean = withContext(Dispatchers.IO) {
        try {
            val result = postgrest[Constants.Tables.USER_FAVORITES]
                .select {
                    filter {
                        eq("user_id", userId)
                        eq("quote_id", quoteId)
                    }
                }
                .decodeList<SupabaseUserFavorite>()
            result.isNotEmpty()
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Get all favorite quote IDs for a user
     */
    suspend fun getFavoriteQuoteIds(userId: String): List<Long> = withContext(Dispatchers.IO) {
        try {
            val result = postgrest[Constants.Tables.USER_FAVORITES]
                .select {
                    filter { eq("user_id", userId) }
                }
                .decodeList<SupabaseUserFavorite>()
            result.map { it.quoteId }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    /**
     * Get all favorite quotes for a user
     */
    suspend fun getFavoriteQuotes(userId: String): Result<List<Quote>> = withContext(Dispatchers.IO) {
        try {
            val favoriteIds = getFavoriteQuoteIds(userId)
            if (favoriteIds.isEmpty()) {
                return@withContext Result.success(emptyList())
            }
            
            val quotes = mutableListOf<Quote>()
            for (id in favoriteIds) {
                try {
                    val quote = postgrest[Constants.Tables.QUOTES]
                        .select {
                            filter { eq("id", id) }
                        }
                        .decodeList<SupabaseQuote>()
                        .firstOrNull()
                    quote?.let { quotes.add(it.toQuote()) }
                } catch (e: Exception) {
                    // Continue with other quotes
                }
            }
            Result.success(quotes)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get favorites count
     */
    suspend fun getFavoritesCount(userId: String): Int = withContext(Dispatchers.IO) {
        try {
            val result = postgrest[Constants.Tables.USER_FAVORITES]
                .select {
                    filter { eq("user_id", userId) }
                }
                .decodeList<SupabaseUserFavorite>()
            result.size
        } catch (e: Exception) {
            0
        }
    }
    
    // ===== COLLECTIONS =====
    
    /**
     * Create a new collection
     */
    suspend fun createCollection(userId: String, name: String): Result<Collection> = withContext(Dispatchers.IO) {
        try {
            val created = postgrest[Constants.Tables.COLLECTIONS]
                .insert(InsertCollection(userId = userId, name = name)) {
                    select()
                }
                .decodeSingle<SupabaseCollection>()
            
            Result.success(Collection(
                id = created.id ?: 0L,
                name = created.name,
                quoteCount = 0,
                userId = created.userId
            ))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Delete a collection
     */
    suspend fun deleteCollection(collectionId: Long): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            postgrest[Constants.Tables.COLLECTIONS]
                .delete {
                    filter { eq("id", collectionId) }
                }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get all collections for a user
     */
    suspend fun getCollections(userId: String): Result<List<Collection>> = withContext(Dispatchers.IO) {
        try {
            val collections = postgrest[Constants.Tables.COLLECTIONS]
                .select {
                    filter { eq("user_id", userId) }
                    order("created_at", Order.DESCENDING)
                }
                .decodeList<SupabaseCollection>()
            
            val result = collections.map { collection ->
                val count = getCollectionItemCount(collection.id ?: 0L)
                Collection(
                    id = collection.id ?: 0L,
                    name = collection.name,
                    quoteCount = count,
                    userId = collection.userId
                )
            }
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get collection item count
     */
    private suspend fun getCollectionItemCount(collectionId: Long): Int {
        return try {
            val result = postgrest[Constants.Tables.COLLECTION_ITEMS]
                .select {
                    filter { eq("collection_id", collectionId) }
                }
                .decodeList<SupabaseCollectionItem>()
            result.size
        } catch (e: Exception) {
            0
        }
    }
    
    /**
     * Add quote to collection
     */
    suspend fun addToCollection(collectionId: Long, quoteId: Long): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            postgrest[Constants.Tables.COLLECTION_ITEMS]
                .insert(InsertCollectionItem(collectionId = collectionId, quoteId = quoteId)) {
                    select() // Confirm insertion
                }
            notifyUpdate()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Remove quote from collection
     */
    suspend fun removeFromCollection(collectionId: Long, quoteId: Long): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            postgrest[Constants.Tables.COLLECTION_ITEMS]
                .delete {
                    filter {
                        eq("collection_id", collectionId)
                        eq("quote_id", quoteId)
                    }
                }
            notifyUpdate()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get quotes in a collection
     */
    suspend fun getCollectionQuotes(collectionId: Long): Result<List<Quote>> = withContext(Dispatchers.IO) {
        try {
            val items = postgrest[Constants.Tables.COLLECTION_ITEMS]
                .select {
                    filter { eq("collection_id", collectionId) }
                }
                .decodeList<SupabaseCollectionItem>()
            
            val quotes = mutableListOf<Quote>()
            for (item in items) {
                try {
                    val quote = postgrest[Constants.Tables.QUOTES]
                        .select {
                            filter { eq("id", item.quoteId) }
                        }
                        .decodeList<SupabaseQuote>()
                        .firstOrNull()
                    quote?.let { quotes.add(it.toQuote()) }
                } catch (e: Exception) {
                    // Continue with other quotes
                }
            }
            Result.success(quotes)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

/**
 * Extension to convert SupabaseQuote to app Quote model
 */
private fun SupabaseQuote.toQuote(): Quote {
    return Quote(
        id = this.id,
        text = this.text,
        author = this.author,
        category = this.category
    )
}
