package com.example.dailyquote.ui.screens.quotes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.dailyquote.core.Constants
import com.example.dailyquote.data.auth.AuthRepository
import com.example.dailyquote.data.auth.SessionManager
import com.example.dailyquote.data.model.Quote
import com.example.dailyquote.data.repository.Collection
import com.example.dailyquote.data.repository.CollectionsRepository
import com.example.dailyquote.data.repository.QuoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/**
 * UI State for Quotes Screen
 */
data class QuotesUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isOffline: Boolean = false,
    val quoteOfTheDay: Quote? = null,
    val moreQuotes: List<Quote> = emptyList(),
    val favoriteIds: List<Long> = emptyList(),
    val currentDate: String = "",
    val showAddToCollectionDialog: Boolean = false,
    val userCollections: List<Collection> = emptyList(),
    val selectedQuoteForCollection: Quote? = null,
    val requiresAuth: Boolean = false,
    val error: String? = null
)

/**
 * ViewModel for Quotes Screen
 */
class QuotesViewModel(application: Application) : AndroidViewModel(application) {
    
    private val quoteRepository = QuoteRepository(application)
    private val collectionsRepository = CollectionsRepository
    private val sessionManager = SessionManager.getInstance(application)
    private val authRepository = AuthRepository(sessionManager)
    
    private val _uiState = MutableStateFlow(QuotesUiState())
    val uiState: StateFlow<QuotesUiState> = _uiState.asStateFlow()
    
    init {
        loadQuotes()
        loadFavorites()
        
        // Observe collections refresh
        viewModelScope.launch {
            collectionsRepository.refreshTrigger.collect {
                loadFavorites()
            }
        }
        
        // Observe network state
        viewModelScope.launch {
            com.example.dailyquote.core.NetworkUtils.observeNetworkState(application).collect { isOnline ->
                _uiState.value = _uiState.value.copy(isOffline = !isOnline)
            }
        }
    }
    
    /**
     * Load Quote of the Day and more quotes
     */
    fun loadQuotes() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            // Get current date formatted
            val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
            val dateFormatted = "${now.dayOfMonth} ${now.month.name.lowercase().replaceFirstChar { it.uppercase() }} ${now.year}"
            
            _uiState.value = _uiState.value.copy(currentDate = dateFormatted)
            
            // Load Quote of the Day
            quoteRepository.getQuoteOfTheDay()
                .onSuccess { quote ->
                    _uiState.value = _uiState.value.copy(quoteOfTheDay = quote)
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        error = error.message ?: Constants.Errors.UNKNOWN_ERROR
                    )
                }
            
            // Load more quotes
            quoteRepository.getRandomQuotes(10)
                .onSuccess { quotes ->
                    // Filter out quote of the day
                    val filtered = quotes.filter { it.id != _uiState.value.quoteOfTheDay?.id }
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        moreQuotes = filtered
                    )
                }
                .onFailure {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                }
        }
    }
    
    /**
     * Load favorites if user is logged in
     */
    fun loadFavorites() {
        val userId = authRepository.getCurrentUserId() ?: return
        
        viewModelScope.launch {
            val ids = collectionsRepository.getFavoriteQuoteIds(userId)
            _uiState.value = _uiState.value.copy(favoriteIds = ids)
        }
    }
    
    /**
     * Refresh quotes (for pull-to-refresh)
     */
    fun refresh() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isRefreshing = true, error = null)
            
            // Refresh quote count cache
            quoteRepository.refreshQuoteCount()
            
            // Reload quotes
            quoteRepository.getQuoteOfTheDay()
                .onSuccess { quote ->
                    _uiState.value = _uiState.value.copy(quoteOfTheDay = quote)
                }
            
            quoteRepository.getRandomQuotes(10)
                .onSuccess { quotes ->
                    val filtered = quotes.filter { it.id != _uiState.value.quoteOfTheDay?.id }
                    _uiState.value = _uiState.value.copy(
                        isRefreshing = false,
                        moreQuotes = filtered
                    )
                }
                .onFailure {
                    _uiState.value = _uiState.value.copy(isRefreshing = false)
                }
                
            // Reload favorites
            loadFavorites()
        }
    }
    
    /**
     * Search quotes
     */
    fun searchQuotes(query: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            quoteRepository.searchQuotes(query)
                .onSuccess { quotes ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        moreQuotes = quotes
                    )
                }
                .onFailure {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                }
        }
    }
    
    /**
     * Open Add to Collection dialog
     */
    fun openAddToCollectionDialog(quote: Quote) {
        val userId = authRepository.getCurrentUserId()
        if (userId == null) {
            _uiState.value = _uiState.value.copy(requiresAuth = true)
            return
        }
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            collectionsRepository.getCollections(userId)
                .onSuccess { collections ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        showAddToCollectionDialog = true,
                        userCollections = collections,
                        selectedQuoteForCollection = quote
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message ?: Constants.Errors.UNKNOWN_ERROR
                    )
                }
        }
    }
    
    /**
     * Close Add to Collection dialog
     */
    fun closeAddToCollectionDialog() {
        _uiState.value = _uiState.value.copy(
            showAddToCollectionDialog = false,
            selectedQuoteForCollection = null
        )
    }
    
    /**
     * Add quote to collection
     */
    fun addToCollection(collection: Collection) {
        val quote = _uiState.value.selectedQuoteForCollection ?: return
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(showAddToCollectionDialog = false, isLoading = true)
            
            collectionsRepository.addToCollection(collection.id, quote.id)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                         isLoading = false,
                         selectedQuoteForCollection = null
                    )
                    // Optional: show snackbar
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                         error = error.message ?: "Failed to add to collection"
                    )
                }
        }
    }

    /**
     * Toggle favorite status
     */
    fun toggleFavorite(quote: Quote) {
        val userId = authRepository.getCurrentUserId()
        if (userId == null) {
            _uiState.value = _uiState.value.copy(requiresAuth = true)
            return
        }
        
        val isFavorite = _uiState.value.favoriteIds.contains(quote.id)
        
        // Optimistic update
        val newFavorites = if (isFavorite) {
            _uiState.value.favoriteIds - quote.id
        } else {
            _uiState.value.favoriteIds + quote.id
        }
        _uiState.value = _uiState.value.copy(favoriteIds = newFavorites)
        
        viewModelScope.launch {
            val result = if (isFavorite) {
                collectionsRepository.removeFromFavorites(userId, quote.id)
            } else {
                collectionsRepository.addToFavorites(userId, quote.id)
            }
            
            result.onFailure {
                // Revert on failure
                loadFavorites()
                _uiState.value = _uiState.value.copy(error = "Failed to update favorites")
            }
        }
    }
    
    /**
     * Clear error
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
    
    /**
     * Clear requires auth flag
     */
    fun clearRequiresAuth() {
        _uiState.value = _uiState.value.copy(requiresAuth = false)
    }
}
