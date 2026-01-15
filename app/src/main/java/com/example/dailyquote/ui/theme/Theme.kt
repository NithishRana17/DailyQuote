package com.example.dailyquote.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.core.view.WindowCompat

// Blues
val BluePrimary = Color(0xFF2962FF)
val BlueDark = Color(0xFF0039CB)
val BlueLight = Color(0xFF768FFF)

// Purples
val PurplePrimary = Color(0xFF7C4DFF)
val PurpleDark = Color(0xFF512DA8)

// Pink Accent
val PinkAccent = Color(0xFFFF4081)

// Neutrals
val DarkBackground = Color(0xFF0F172A)
val DarkSurface = Color(0xFF1E293B)
val LightBackground = Color(0xFFF5F7FF)
val LightSurface = Color(0xFFFFFFFF)

// Text
val White = Color(0xFFFFFFFF)
val White70 = Color(0xB3FFFFFF)
val White40 = Color(0x66FFFFFF)

val LightTextPrimary = Color(0xFF0D1B2A)      // Near-black navy
val LightTextSecondary = Color(0xFF475569)    // Blue-gray

val DarkText = Color(0xFF0F172A)
val DarkTextSecondary = Color(0xFF475569)

// Error
val ErrorRed = Color(0xFFD32F2F)

private val DarkColorScheme = darkColorScheme(
    primary = BluePrimary,
    secondary = PurplePrimary,
    tertiary = PinkAccent,

    background = DarkBackground,
    surface = DarkSurface,
    surfaceVariant = Color(0xFF334155),

    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,

    onBackground = Color.White,
    onSurface = Color.White,
    onSurfaceVariant = White70,

    outline = White40,
    error = ErrorRed
)

private val LightColorScheme = lightColorScheme(
    primary = BluePrimary,          // Medium blue
    secondary = PurplePrimary,      // Medium purple
    tertiary = PinkAccent,

    background = LightBackground,   // Very light blue
    surface = LightSurface,         // White
    surfaceVariant = Color(0xFFE0E7FF),

    // 🔥 IMPORTANT FIX
    onPrimary = Color.White,        // Buttons, app bar
    onSecondary = Color.White,
    onTertiary = Color.White,

    onBackground = LightTextPrimary,
    onSurface = LightTextPrimary,
    onSurfaceVariant = LightTextSecondary,

    outline = Color(0xFF94A3B8),
    error = ErrorRed
)

@Composable
fun DailyQuoteTheme(
    darkTheme: Boolean = true, // Force dark theme to match design
    quoteFontFamily: FontFamily = FontFamily.Serif,
    fontScale: Float = 1.0f,
    accentColorIndex: Int = 0,
    content: @Composable () -> Unit
) {
    // Determine accent color
    val accentColor = when(accentColorIndex) {
        1 -> PurplePrimary
        2 -> Color(0xFF009688) // Teal
        else -> BluePrimary
    }

    val colorScheme = if (darkTheme) {
        DarkColorScheme.copy(primary = accentColor, onPrimary = Color.White)
    } else {
        LightColorScheme.copy(primary = accentColor, onPrimary = Color.White)
    }
    
    val typography = createTypography(quoteFontFamily, fontScale)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.surface.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        content = content
    )
}