package com.example.dailyquote.data.repository

import com.example.dailyquote.core.Constants
import com.example.dailyquote.data.model.Quote
import com.example.dailyquote.data.remote.SupabaseClient
import com.example.dailyquote.data.remote.SupabaseQuote
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.todayIn

import android.content.Context
import com.example.dailyquote.ui.widget.DailyQuoteWidget
import com.example.dailyquote.ui.widget.DailyQuoteWidgetReceiver
import androidx.glance.appwidget.updateAll

/**
 * Repository for managing quotes from Supabase
 */
class QuoteRepository(private val context: Context) {
    
    private val postgrest get() = SupabaseClient.client.postgrest
    
    // Cache for total quote count
    private var cachedTotalCount: Int? = null
    private var cachedQuoteOfDay: Quote? = null
    private var cachedQuoteOfDayDate: LocalDate? = null
    
    /**
     * Get the Quote of the Day
     * Uses deterministic calculation: (daysSinceEpoch % totalQuotes) to ensure same quote for all users
     */
    suspend fun getQuoteOfTheDay(): Result<Quote> = withContext(Dispatchers.IO) {
        try {
            val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
            
            // Return cached if same day
            if (cachedQuoteOfDay != null && cachedQuoteOfDayDate == today) {
                return@withContext Result.success(cachedQuoteOfDay!!)
            }
            
            // Get total count
            val totalCount = getTotalQuoteCount()
            if (totalCount == 0) {
                return@withContext Result.failure(Exception("No quotes available"))
            }
            
            // Calculate quote index based on days since epoch
            val epochDate = LocalDate(
                Constants.QuoteOfDay.EPOCH_YEAR,
                Constants.QuoteOfDay.EPOCH_MONTH,
                Constants.QuoteOfDay.EPOCH_DAY
            )
            val daysSinceEpoch = epochDate.daysUntil(today)
            val quoteIndex = (daysSinceEpoch % totalCount)
            
            // Fetch the quote at that index
            val response = postgrest[Constants.Tables.QUOTES]
                .select {
                    order("id", Order.ASCENDING)
                    limit(1)
                    range(quoteIndex.toLong(), quoteIndex.toLong())
                }
                .decodeList<SupabaseQuote>()
                .firstOrNull()
            
            if (response != null) {
                val quote = response.toQuote()
                cachedQuoteOfDay = quote
                cachedQuoteOfDayDate = today
                
                // Update Widget
                DailyQuoteWidgetReceiver.updateWidgetData(context, quote.text, quote.author)
                DailyQuoteWidget().updateAll(context)
                
                Result.success(quote)
            } else {
                Result.failure(Exception("Quote not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get random quotes for the feed
     */
    suspend fun getRandomQuotes(limit: Int = 10): Result<List<Quote>> = withContext(Dispatchers.IO) {
        try {
            // Fetch all quotes and shuffle for randomness
            val allQuotes = postgrest[Constants.Tables.QUOTES]
                .select()
                .decodeList<SupabaseQuote>()
            
            val shuffled = allQuotes.shuffled().take(limit)
            Result.success(shuffled.map { it.toQuote() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get quote by ID
     */
    suspend fun getQuoteById(id: Long): Result<Quote> = withContext(Dispatchers.IO) {
        try {
            val response = postgrest[Constants.Tables.QUOTES]
                .select {
                    filter { eq("id", id) }
                }
                .decodeList<SupabaseQuote>()
                .firstOrNull()
            
            if (response != null) {
                Result.success(response.toQuote())
            } else {
                Result.failure(Exception("Quote not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Search quotes by text or author
     */
    suspend fun searchQuotes(query: String): Result<List<Quote>> = withContext(Dispatchers.IO) {
        try {
            if (query.isBlank()) {
                return@withContext getRandomQuotes()
            }
            
            val response = postgrest[Constants.Tables.QUOTES]
                .select {
                    filter {
                        or {
                            ilike("text", "%$query%")
                            ilike("author", "%$query%")
                        }
                    }
                    limit(50)
                }
                .decodeList<SupabaseQuote>()
            
            Result.success(response.map { it.toQuote() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get total count of quotes
     */
    private suspend fun getTotalQuoteCount(): Int {
        if (cachedTotalCount != null) {
            return cachedTotalCount!!
        }
        
        return try {
            val response = postgrest[Constants.Tables.QUOTES]
                .select()
                .decodeList<SupabaseQuote>()
            
            val count = response.size
            cachedTotalCount = count
            count
        } catch (e: Exception) {
            0
        }
    }
    
    /**
     * Force refresh quote count cache
     */
    suspend fun refreshQuoteCount() {
        cachedTotalCount = null
        getTotalQuoteCount()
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
