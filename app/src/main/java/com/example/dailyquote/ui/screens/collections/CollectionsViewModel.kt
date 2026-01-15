package com.example.dailyquote.ui.screens.collections

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.dailyquote.core.Constants
import com.example.dailyquote.data.auth.AuthRepository
import com.example.dailyquote.data.auth.SessionManager
import com.example.dailyquote.data.model.Quote
import com.example.dailyquote.data.repository.Collection
import com.example.dailyquote.data.repository.CollectionsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * UI State for Collections Screen
 */
data class CollectionsUiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val favoritesCount: Int = 0,
    val favoriteQuotes: List<Quote> = emptyList(),
    val collections: List<Collection> = emptyList(),
    val selectedCollection: Collection? = null,
    val selectedCollectionQuotes: List<Quote> = emptyList(),
    val showCollectionDialog: Boolean = false,
    val showCreateDialog: Boolean = false,
    val searchQuery: String = "",
    val error: String? = null
)

/**
 * ViewModel for Collections Screen
 */
class CollectionsViewModel(application: Application) : AndroidViewModel(application) {
    
    private val sessionManager = SessionManager.getInstance(application.applicationContext)
    private val authRepository = AuthRepository(sessionManager)
    private val collectionsRepository = CollectionsRepository
    
    private val _uiState = MutableStateFlow(CollectionsUiState())
    val uiState: StateFlow<CollectionsUiState> = _uiState.asStateFlow()
    
    init {
        checkAuthAndLoad()
        
        // Observe login state changes
        viewModelScope.launch {
            sessionManager.isLoggedIn.collect { isLoggedIn ->
                if (!isLoggedIn) {
                    _uiState.value = CollectionsUiState(isLoggedIn = false)
                } else {
                    checkAuthAndLoad()
                }
            }
        }
        
        viewModelScope.launch {
            collectionsRepository.refreshTrigger.collect {

                loadCollections()
            }
        }
    }
    
    /**
     * Check auth and load data
     */
    private fun checkAuthAndLoad() {
        val userId = authRepository.getCurrentUserId()
        if (userId != null) {
            _uiState.value = _uiState.value.copy(isLoggedIn = true)
            loadCollections()
        } else {
            _uiState.value = _uiState.value.copy(isLoggedIn = false)
        }
    }
    
    /**
     * Load all collections and favorites
     */
    fun loadCollections() {
        val userId = authRepository.getCurrentUserId() ?: return
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            // Load favorites count
            val favCount = collectionsRepository.getFavoritesCount(userId)
            _uiState.value = _uiState.value.copy(favoritesCount = favCount)
            
            // Load collections
            collectionsRepository.getCollections(userId)
                .onSuccess { collections ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        collections = collections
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
     * Load favorites quotes
     */
    fun loadFavorites() {
        val userId = authRepository.getCurrentUserId() ?: return
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            collectionsRepository.getFavoriteQuotes(userId)
                .onSuccess { quotes ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        favoriteQuotes = quotes,
                        selectedCollection = null,
                        showCollectionDialog = true
                    )
                }
                .onFailure {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                }
        }
    }
    
    /**
     * Show collection quotes in dialog
     */
    fun showCollectionQuotes(collection: Collection) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            collectionsRepository.getCollectionQuotes(collection.id)
                .onSuccess { quotes ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        selectedCollection = collection,
                        selectedCollectionQuotes = quotes,
                        showCollectionDialog = true
                    )
                }
                .onFailure {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                }
        }
    }
    
    /**
     * Hide collection dialog
     */
    fun hideCollectionDialog() {
        _uiState.value = _uiState.value.copy(
            showCollectionDialog = false,
            selectedCollection = null,
            selectedCollectionQuotes = emptyList(),
            favoriteQuotes = emptyList()
        )
    }
    
    /**
     * Show create collection dialog
     */
    fun showCreateDialog() {
        _uiState.value = _uiState.value.copy(showCreateDialog = true)
    }
    
    /**
     * Hide create collection dialog
     */
    fun hideCreateDialog() {
        _uiState.value = _uiState.value.copy(showCreateDialog = false)
    }
    
    /**
     * Create a new collection
     */
    fun createCollection(name: String) {
        val userId = authRepository.getCurrentUserId() ?: return
        
        if (name.isBlank()) {
            _uiState.value = _uiState.value.copy(error = Constants.Errors.EMPTY_FIELD)
            return
        }
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            collectionsRepository.createCollection(userId, name)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        showCreateDialog = false
                    )
                    loadCollections()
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
     * Delete a collection
     */
    fun deleteCollection(collection: Collection) {
        viewModelScope.launch {
            collectionsRepository.deleteCollection(collection.id)
                .onSuccess {
                    loadCollections()
                }
        }
    }
    
    /**
     * Remove quote from collection
     */
    fun removeFromCollection(collection: Collection, quoteId: Long) {
        viewModelScope.launch {
            collectionsRepository.removeFromCollection(collection.id, quoteId)
                .onSuccess {
                    // Refresh collection quotes
                    showCollectionQuotes(collection)
                    loadCollections()
                }
        }
    }

    /**
     * Remove quote from favorites
     */
    fun removeFromFavorites(quoteId: Long) {
        val userId = authRepository.getCurrentUserId() ?: return
        
        viewModelScope.launch {
            collectionsRepository.removeFromFavorites(userId, quoteId)
                .onSuccess {
                    // Refresh favorites
                    loadFavorites()
                    loadCollections()
                }
        }
    }
    
    /**
     * Update search query
     */
    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }
    
    /**
     * Clear error
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
