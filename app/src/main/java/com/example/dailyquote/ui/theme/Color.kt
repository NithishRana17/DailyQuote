package com.example.dailyquote.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.MaterialTheme

// Primary Colors
val Primary = Color(0xFF359EFF)
val PrimaryLight = Color(0xFF5BB5FF)
val PrimaryDark = Color(0xFF1A7FE0)

// Accent Colors
val AccentPurple = Color(0xFF7C3AED)
val AccentPurpleLight = Color(0xFF9B5BFF)
val AccentPurpleDark = Color(0xFF5A1FCC)

// Background Colors - Dark Mode
val BackgroundDark = Color(0xFF0F1923)
val SurfaceDark = Color(0xFF1A2633)
val SurfaceVariantDark = Color(0xFF243040)
val CardDark = Color(0xFF1E2A38)

// Background Colors - Light Mode
val BackgroundLight = Color(0xFFF8FAFC)
val SurfaceLight = Color(0xFFFFFFFF)
val SurfaceVariantLight = Color(0xFFF1F5F9)
val CardLight = Color(0xFFFFFFFF)

// Text Colors - Dark Mode
val TextWhite = Color(0xFFFFFFFF)
val TextWhite87 = Color(0xDEFFFFFF) // 87% opacity
val TextWhite60 = Color(0x99FFFFFF) // 60% opacity
val TextWhite40 = Color(0x66FFFFFF) // 40% opacity

// Text Colors - Light Mode
val TextDark = Color(0xFF0F172A)
val TextDark87 = Color(0xDE0F172A)
val TextDark60 = Color(0x990F172A)
val TextDark40 = Color(0x660F172A)

// Status Colors
val Success = Color(0xFF10B981)
val Warning = Color(0xFFF59E0B)
val Error = Color(0xFFEF4444)

// Gradient Colors
val GradientStart = Primary
val GradientEnd = AccentPurple

// Quote Card Gradient (for Quote of the Day)
val QuoteCardGradientStart = Color(0xFF1E3A5F)
val QuoteCardGradientEnd = Color(0xFF3D2A6B)

// Category Colors
val CategoryMotivation = Color(0xFFF97316)
val CategoryLove = Color(0xFFEC4899)
val CategorySuccess = Color(0xFF10B981)
val CategoryWisdom = Color(0xFF8B5CF6)
val CategoryHumor = Color(0xFFFBBF24)

// Favorites Card Gradient
val FavoritesGradientStart = Primary
val FavoritesGradientEnd = AccentPurple

/**
 * Theme-aware color accessors using MaterialTheme.colorScheme
 */
object AppColors {
    val background: Color
        @Composable get() = MaterialTheme.colorScheme.background
    
    val surface: Color
        @Composable get() = MaterialTheme.colorScheme.surface
    
    val surfaceVariant: Color
        @Composable get() = MaterialTheme.colorScheme.surfaceVariant
    
    val onBackground: Color
        @Composable get() = MaterialTheme.colorScheme.onBackground
    
    val onSurface: Color
        @Composable get() = MaterialTheme.colorScheme.onSurface
    
    val onSurfaceVariant: Color
        @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant
    
    val outline: Color
        @Composable get() = MaterialTheme.colorScheme.outline
    
    val primary: Color
        @Composable get() = MaterialTheme.colorScheme.primary
    
    val secondary: Color
        @Composable get() = MaterialTheme.colorScheme.secondary
    
    val error: Color
        @Composable get() = MaterialTheme.colorScheme.error
}