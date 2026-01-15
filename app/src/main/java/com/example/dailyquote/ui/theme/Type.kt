package com.example.dailyquote.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Available font families for user selection
 */
enum class AppFont(val displayName: String, val fontFamily: FontFamily) {
    DEFAULT("System Default", FontFamily.Default),
    SERIF("Serif", FontFamily.Serif),
    SANS_SERIF("Sans Serif", FontFamily.SansSerif),
    MONOSPACE("Monospace", FontFamily.Monospace),
    CURSIVE("Cursive", FontFamily.Cursive);
    
    companion object {
        fun fromName(name: String): AppFont {
            return entries.find { it.name == name } ?: DEFAULT
        }
    }
}

/**
 * Creates typography with the specified font family for quotes
 */
/**
 * Creates typography with the specified font family and scale
 */
fun createTypography(
    quoteFontFamily: FontFamily = FontFamily.Serif,
    fontScale: Float = 1.0f
): Typography {
    val baseTypography = Typography(
        // Display styles for quotes
        displayLarge = TextStyle(
            fontFamily = quoteFontFamily,
            fontWeight = FontWeight.Medium,
            fontStyle = FontStyle.Italic,
            fontSize = 48.sp,
            lineHeight = 56.sp,
            letterSpacing = 0.sp
        ),
        displayMedium = TextStyle(
            fontFamily = quoteFontFamily,
            fontWeight = FontWeight.Medium,
            fontStyle = FontStyle.Italic,
            fontSize = 36.sp,
            lineHeight = 44.sp,
            letterSpacing = 0.sp
        ),
        displaySmall = TextStyle(
            fontFamily = quoteFontFamily,
            fontWeight = FontWeight.Medium,
            fontStyle = FontStyle.Italic,
            fontSize = 28.sp,
            lineHeight = 36.sp,
            letterSpacing = 0.sp
        ),
        
        // Headline styles
        headlineLarge = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp,
            lineHeight = 40.sp,
            letterSpacing = 0.sp
        ),
        headlineMedium = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            lineHeight = 36.sp,
            letterSpacing = 0.sp
        ),
        headlineSmall = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.SemiBold,
            fontSize = 24.sp,
            lineHeight = 32.sp,
            letterSpacing = 0.sp
        ),
        
        // Title styles
        titleLarge = TextStyle(
            fontFamily = quoteFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 22.sp,
            lineHeight = 28.sp,
            letterSpacing = 0.sp
        ),
        titleMedium = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.15.sp
        ),
        titleSmall = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.1.sp
        ),
        
        // Body styles
        bodyLarge = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.5.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.25.sp
        ),
        bodySmall = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.4.sp
        ),
        
        // Label styles
        labelLarge = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.1.sp
        ),
        labelMedium = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.5.sp
        ),
        labelSmall = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Medium,
            fontSize = 10.sp,
            lineHeight = 14.sp,
            letterSpacing = 0.5.sp
        )
    )
    
    if (fontScale == 1.0f) return baseTypography
    
    return baseTypography.copy(
        displayLarge = baseTypography.displayLarge.scale(fontScale),
        displayMedium = baseTypography.displayMedium.scale(fontScale),
        displaySmall = baseTypography.displaySmall.scale(fontScale),
        headlineLarge = baseTypography.headlineLarge.scale(fontScale),
        headlineMedium = baseTypography.headlineMedium.scale(fontScale),
        headlineSmall = baseTypography.headlineSmall.scale(fontScale),
        titleLarge = baseTypography.titleLarge.scale(fontScale),
        titleMedium = baseTypography.titleMedium.scale(fontScale),
        titleSmall = baseTypography.titleSmall.scale(fontScale),
        bodyLarge = baseTypography.bodyLarge.scale(fontScale),
        bodyMedium = baseTypography.bodyMedium.scale(fontScale),
        bodySmall = baseTypography.bodySmall.scale(fontScale),
        labelLarge = baseTypography.labelLarge.scale(fontScale),
        labelMedium = baseTypography.labelMedium.scale(fontScale),
        labelSmall = baseTypography.labelSmall.scale(fontScale)
    )
}

private fun TextStyle.scale(scale: Float): TextStyle {
    return this.copy(
        fontSize = this.fontSize * scale,
        lineHeight = this.lineHeight * scale
    )
}

val Typography = createTypography()