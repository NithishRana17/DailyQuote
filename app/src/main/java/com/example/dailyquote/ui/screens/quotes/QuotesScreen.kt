package com.example.dailyquote.ui.screens.quotes

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
import com.example.dailyquote.ui.screens.quotes.ShareQuoteDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dailyquote.data.model.Quote
import com.example.dailyquote.ui.theme.AccentPurple
import com.example.dailyquote.ui.theme.BackgroundDark
import com.example.dailyquote.ui.theme.BackgroundLight
import com.example.dailyquote.ui.theme.CardDark
import com.example.dailyquote.ui.theme.CardLight
// import com.example.dailyquote.ui.theme.Primary
import com.example.dailyquote.ui.theme.QuoteCardGradientEnd
import com.example.dailyquote.ui.theme.QuoteCardGradientStart
import com.example.dailyquote.ui.theme.SurfaceDark
import com.example.dailyquote.ui.theme.SurfaceLight
import com.example.dailyquote.ui.theme.TextDark
import com.example.dailyquote.ui.theme.TextDark60
import com.example.dailyquote.ui.theme.TextDark40
import com.example.dailyquote.ui.theme.TextWhite
import com.example.dailyquote.ui.theme.TextWhite40
import com.example.dailyquote.ui.theme.TextWhite60

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuotesScreen(
    viewModel: QuotesViewModel = viewModel(),
    onNavigateToAuth: () -> Unit = {},
    onNavigateToCollections: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    
    // Navigate to auth when required
    LaunchedEffect(uiState.requiresAuth) {
        if (uiState.requiresAuth) {
            viewModel.clearRequiresAuth()
            onNavigateToAuth()
        }
    }
    
    // Add to Collection Dialog
    if (uiState.showAddToCollectionDialog) {
        com.example.dailyquote.ui.components.AddToCollectionDialog(
            collections = uiState.userCollections,
            onDismiss = { viewModel.closeAddToCollectionDialog() },
            onCollectionSelected = { collection -> viewModel.addToCollection(collection) },
            onCreateNewCollection = { 
                // Simple feedback for now
                android.widget.Toast.makeText(context, "Go to Collections tab to create new collections", android.widget.Toast.LENGTH_SHORT).show()
            }
        )
    }
    // State for Share Dialog
    var showShareDialog by remember { mutableStateOf(false) }
    var quoteToShare by remember { mutableStateOf<Quote?>(null) }
    
    // Refresh handler
    // val swipeRefreshState = rememberPullToRefreshState() // This line is commented out as it's part of a larger refactor not fully provided.
    
    // Share Dialog
    if (showShareDialog && quoteToShare != null) {
        ShareQuoteDialog(
            quote = quoteToShare!!,
            onDismiss = { showShareDialog = false },
            context = context
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = { if (!uiState.isOffline) viewModel.refresh() }
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Offline Banner
                if (uiState.isOffline) {
                    item {
                        OfflineBanner(onGoToCollections = onNavigateToCollections)
                    }
                }
                
                // Header
                item {
                    Column {
                        Text(
                            text = "Daily Inspiration",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Find wisdom for your journey",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                
                // Search bar
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { 
                            searchQuery = it
                            if (it.length >= 2) {
                                viewModel.searchQuotes(it)
                            } else if (it.isEmpty()) {
                                viewModel.loadQuotes()
                            }
                        },
                        placeholder = { Text("Search by Quote / Author") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = TextWhite40
                            )
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                            cursorColor = MaterialTheme.colorScheme.primary,
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                
                // Quote of the Day card
                item {
                    if (uiState.isLoading && uiState.quoteOfTheDay == null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    } else {
                        if (uiState.quoteOfTheDay != null) {
                            QuoteOfTheDayCard(
                                quote = uiState.quoteOfTheDay!!,
                                date = uiState.currentDate,
                                onShareClick = { 
                                    quoteToShare = uiState.quoteOfTheDay
                                    showShareDialog = true
                                },
                                onFavoriteClick = { viewModel.toggleFavorite(uiState.quoteOfTheDay!!) },
                                onAddToCollectionClick = { viewModel.openAddToCollectionDialog(uiState.quoteOfTheDay!!) },
                                isFavorite = uiState.favoriteIds.contains(uiState.quoteOfTheDay!!.id)
                            )
                        }
                    }
                }
                
                // More Quotes header
                if (uiState.moreQuotes.isNotEmpty()) {
                    item {
                        Text(
                            text = "More Quotes",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
                
                // More Quotes list
                items(uiState.moreQuotes) { quote ->
                    QuoteListItem(
                        quote = quote,
                        onShareClick = { 
                            quoteToShare = quote
                            showShareDialog = true
                        },
                        onFavoriteClick = { viewModel.toggleFavorite(quote) },
                        onAddToCollectionClick = { viewModel.openAddToCollectionDialog(quote) },
                        isFavorite = uiState.favoriteIds.contains(quote.id)
                    )
                }
                
                // Bottom spacing for nav bar
                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }
    }
}

@Composable
private fun QuoteOfTheDayCard(
    quote: Quote,
    date: String,
    onShareClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onAddToCollectionClick: () -> Unit,
    isFavorite: Boolean = false
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(QuoteCardGradientStart, QuoteCardGradientEnd)
                    )
                )
                .padding(20.dp)
        ) {
            Column {
                // Header row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Quote of the Day badge
                    Box(
                        modifier = Modifier
                            .background(
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "QUOTE OF THE DAY",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    Text(
                        text = date,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextWhite60
                    )
                }
                
                Spacer(modifier = Modifier.height(20.dp))
                
                // Quote text
                Text(
                    text = "\"${quote.text}\"",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextWhite,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 32.sp
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Author
                Text(
                    text = "— ${quote.author}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextWhite60,
                    fontStyle = FontStyle.Italic
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Action buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    IconButton(
                        onClick = onFavoriteClick,
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                color = TextWhite.copy(alpha = 0.1f),
                                shape = CircleShape
                            )
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFavorite) MaterialTheme.colorScheme.primary else TextWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    
                    IconButton(
                        onClick = onAddToCollectionClick,
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                color = TextWhite.copy(alpha = 0.1f),
                                shape = CircleShape
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add to Collection",
                            tint = TextWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    
                    IconButton(
                        onClick = onShareClick,
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                color = TextWhite.copy(alpha = 0.1f),
                                shape = CircleShape
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share",
                            tint = TextWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuoteListItem(
    quote: Quote,
    onShareClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onAddToCollectionClick: () -> Unit,
    isFavorite: Boolean = false
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Quote text
            Text(
                text = "\"${quote.text}\"",
                style = MaterialTheme.typography.bodyLarge,
                color = TextWhite,
                lineHeight = 24.sp
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Author row with actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Author avatar and name
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(MaterialTheme.colorScheme.primary, AccentPurple)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = quote.author.take(2).uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Text(
                        text = quote.author,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextWhite60
                    )
                }
                
                // Action buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = onFavoriteClick,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFavorite) MaterialTheme.colorScheme.primary else TextWhite40,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    
                    IconButton(
                        onClick = onAddToCollectionClick,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add to Collection",
                            tint = TextWhite40,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    
                    IconButton(
                        onClick = onShareClick,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share",
                            tint = TextWhite40,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun shareQuote(context: android.content.Context, quote: Quote) {
    val shareText = "\"${quote.text}\"\n\n— ${quote.author}\n\nShared via Daily Quote"
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    context.startActivity(Intent.createChooser(intent, "Share Quote"))
}

@Composable
private fun OfflineBanner(
    onGoToCollections: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "You're offline",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextWhite,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "View your saved collections",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextWhite60
                )
            }
            
            androidx.compose.material3.TextButton(
                onClick = onGoToCollections
            ) {
                Text(
                    text = "Collections",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

