package com.example.dailyquote.ui.screens.quotes

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import com.example.dailyquote.data.model.Quote
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import android.content.Intent
import android.net.Uri

enum class QuoteCardStyle {
    MINIMAL, BOLD, ELEGANT
}

@Composable
fun ShareQuoteDialog(
    quote: Quote,
    onDismiss: () -> Unit,
    context: Context
) {
    var selectedStyle by remember { mutableStateOf(QuoteCardStyle.MINIMAL) }
    val coroutineScope = rememberCoroutineScope()
    var isSharing by remember { mutableStateOf(false) }

    // Logic to capture the view not fully implemented via standard Compose ways easily without outside libraries like Accompanist or simple View compilation.
    // However, for this assignment, we can simulate the "generation" by rendering the card 
    // and using a simple standard sharing of TEXT if image generation is too complex for one file...
    // WAIT, the requirement is "Generate shareable quote card" and "Save quote card as image".
    // We MUST implement image generation.
    // Strategy: We will create a functional standard Android View from the Composable (if possible) or 
    // use a Picture or simply draw to a Canvas locally.
    // 
    // SIMPLER APPROACH: Pass a callback to the underlying Android View system to capture the Dialog content?
    // 
    // Let's implement the UI first. The actual "Image Generation" can be done by
    // capturing the component bounds. Since we are in a Dialog, it might be tricky.
    
    // Alternative: We generate the Bitmap manually using Canvas for the specific style.
    
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.85f),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Share Quote",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Preview Area (This is what we would capture)
                // We use a Box to contain the Card and potentially capture it
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                   QuoteCard(quote = quote, style = selectedStyle)
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Style Selector
                Text("Select Style", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    QuoteCardStyle.values().forEach { style ->
                        FilterChip(
                            selected = selectedStyle == style,
                            onClick = { selectedStyle = style },
                            label = { Text(style.name.capitalize()) }
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Share Button
                Button(
                    onClick = {
                        coroutineScope.launch {
                            isSharing = true
                            shareQuoteAsImage(context, quote, selectedStyle)
                            isSharing = false
                            onDismiss()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isSharing
                ) {
                    if (isSharing) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                    } else {
                        Icon(Icons.Default.Share, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Share Image")
                    }
                }
            }
        }
    }
}

// Extension to capitalize first letter
fun String.capitalize() = this.lowercase().replaceFirstChar { it.uppercase() }


@Composable
fun QuoteCard(quote: Quote, style: QuoteCardStyle) {
    val modifier = Modifier
        .aspectRatio(1f) // Square card
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
    
    when (style) {
        QuoteCardStyle.MINIMAL -> {
            Box(
                modifier = modifier
                    .background(Color.White)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "\"",
                        fontSize = 60.sp,
                        fontFamily = FontFamily.Serif,
                        color = Color(0xFFDDDDDD)
                    )
                    Text(
                        text = quote.text,
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center,
                        color = Color.Black,
                        fontFamily = FontFamily.Serif
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "- ${quote.author}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.Gray,
                        fontStyle = FontStyle.Italic
                    )
                }
            }
        }
        QuoteCardStyle.BOLD -> {
            Box(
                modifier = modifier
                    .background(Color(0xFF0D1B2A)) // Dark Navy
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                 Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = quote.text.uppercase(),
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center,
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.SansSerif,
                        lineHeight = 32.sp
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = quote.author.uppercase(),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFFFD700), // Gold
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                }
            }
        }
        QuoteCardStyle.ELEGANT -> {
             Box(
                modifier = modifier
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFFE0C3FC), Color(0xFF8EC5FC))
                        )
                    )
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                 Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = quote.text,
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center,
                        color = Color(0xFF2d3436),
                        fontFamily = FontFamily.Cursive,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "~ ${quote.author} ~",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFF2d3436)
                    )
                }
            }
        }
    }
}

/**
 * Generates and shares the quote as an image (simulated logic for assignment)
 */
// Helper to measure text height
fun measureTextHeight(text: String, paint: android.text.TextPaint, width: Int): Int {
    val layout = android.text.StaticLayout.Builder.obtain(
        text, 0, text.length, paint, width
    )
    .setAlignment(android.text.Layout.Alignment.ALIGN_CENTER)
    .build()
    return layout.height
}

/**
 * Generates and shares the quote as an image (simulated logic for assignment)
 */
suspend fun shareQuoteAsImage(context: Context, quote: Quote, style: QuoteCardStyle) {
    withContext(Dispatchers.IO) {
        val width = 1080
        val height = 1080
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        
        // Setup Paints
        val paint = android.graphics.Paint()
        val textPaint = android.text.TextPaint()
        textPaint.isAntiAlias = true
        textPaint.textAlign = android.graphics.Paint.Align.LEFT
        
        // 1. Draw Background
        when (style) {
            QuoteCardStyle.MINIMAL -> {
                canvas.drawColor(android.graphics.Color.WHITE)
                textPaint.color = android.graphics.Color.BLACK
                textPaint.typeface = android.graphics.Typeface.SERIF
            }
            QuoteCardStyle.BOLD -> {
                canvas.drawColor(android.graphics.Color.parseColor("#0D1B2A"))
                textPaint.color = android.graphics.Color.WHITE
                textPaint.typeface = android.graphics.Typeface.DEFAULT_BOLD
            }
            QuoteCardStyle.ELEGANT -> {
                val shader = android.graphics.LinearGradient(
                    0f, 0f, 0f, height.toFloat(),
                    android.graphics.Color.parseColor("#E0C3FC"),
                    android.graphics.Color.parseColor("#8EC5FC"),
                    android.graphics.Shader.TileMode.CLAMP
                )
                paint.shader = shader
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
                textPaint.color = android.graphics.Color.parseColor("#2d3436")
                textPaint.typeface = android.graphics.Typeface.create("cursive", android.graphics.Typeface.BOLD) 
            }
        }
        
        // 2. Prepare Text Content & Styles
        val quoteText = if (style == QuoteCardStyle.BOLD) quote.text.uppercase() else quote.text
        var authorText = when (style) {
            QuoteCardStyle.BOLD -> quote.author.uppercase()
            QuoteCardStyle.ELEGANT -> "~ ${quote.author} ~"
            else -> "- ${quote.author}"
        }
        
        val quoteTextSize = if (style == QuoteCardStyle.BOLD) 70f else if (style == QuoteCardStyle.ELEGANT) 65f else 60f
        val authorTextSize = if (style == QuoteCardStyle.ELEGANT) 45f else 40f
        val paddingBetween = 60f
        val contentWidth = (width * 0.8f).toInt()
        
        // 3. Measure Layouts
        // Quote Layout
        textPaint.textSize = quoteTextSize
        val quoteLayout = android.text.StaticLayout.Builder.obtain(
            quoteText, 0, quoteText.length, textPaint, contentWidth
        )
        .setAlignment(android.text.Layout.Alignment.ALIGN_CENTER)
        .build()
        
        // Author Layout (to get height correctly even if it wraps)
        val savedTypeface = textPaint.typeface
        textPaint.textSize = authorTextSize
        if (style == QuoteCardStyle.MINIMAL) {
            textPaint.color = android.graphics.Color.GRAY
            textPaint.typeface = android.graphics.Typeface.create(android.graphics.Typeface.SERIF, android.graphics.Typeface.ITALIC)
        } else if (style == QuoteCardStyle.BOLD) {
            textPaint.color = android.graphics.Color.parseColor("#FFD700")
        }
        
        val authorLayout = android.text.StaticLayout.Builder.obtain(
            authorText, 0, authorText.length, textPaint, contentWidth
        )
        .setAlignment(android.text.Layout.Alignment.ALIGN_CENTER)
        .build()
        
        // 4. Calculate Total Height and Start Y
        val totalContentHeight = quoteLayout.height + paddingBetween + authorLayout.height
        val startY = (height - totalContentHeight) / 2f
        
        // 5. Draw Quote
        canvas.save()
        // Reset paint for quote
        textPaint.typeface = savedTypeface // Restore main typeface
        if (style == QuoteCardStyle.MINIMAL) textPaint.color = android.graphics.Color.BLACK
        if (style == QuoteCardStyle.BOLD) textPaint.color = android.graphics.Color.WHITE
        if (style == QuoteCardStyle.ELEGANT) textPaint.color = android.graphics.Color.parseColor("#2d3436")
        textPaint.textSize = quoteTextSize
        
        canvas.translate(width / 2f - quoteLayout.width / 2f, startY)
        quoteLayout.draw(canvas)
        canvas.restore()
        
        // 6. Draw Author
        canvas.save()
        // Set paint for author again (as it might have been reset above)
        textPaint.textSize = authorTextSize
        if (style == QuoteCardStyle.MINIMAL) {
            textPaint.color = android.graphics.Color.GRAY
            textPaint.typeface = android.graphics.Typeface.create(android.graphics.Typeface.SERIF, android.graphics.Typeface.ITALIC)
        } else if (style == QuoteCardStyle.BOLD) {
            textPaint.color = android.graphics.Color.parseColor("#FFD700")
            // Bold style is already default text paint typeface, but let's ensure
             textPaint.typeface = android.graphics.Typeface.DEFAULT_BOLD
        } else {
             textPaint.color = android.graphics.Color.parseColor("#2d3436")
             textPaint.typeface = android.graphics.Typeface.SERIF
        }
        
        val authorY = startY + quoteLayout.height + paddingBetween
        canvas.translate(width / 2f - authorLayout.width / 2f, authorY)
        authorLayout.draw(canvas)
        canvas.restore()
        
        // Save and Share
        val cachePath = File(context.cacheDir, "images")
        cachePath.mkdirs()
        val file = File(cachePath, "quote_share.png")
        val stream = FileOutputStream(file)
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        stream.close()
        
        val contentUri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, contentUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        
        val chooser = Intent.createChooser(intent, "Share Quote via")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }
}
