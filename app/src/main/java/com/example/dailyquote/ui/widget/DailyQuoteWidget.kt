package com.example.dailyquote.ui.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.padding
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.wrapContentHeight
import androidx.glance.text.FontWeight
import androidx.glance.unit.ColorProvider
import com.example.dailyquote.ui.theme.DarkSurface
import com.example.dailyquote.ui.theme.LightSurface
import com.example.dailyquote.ui.theme.Primary

class DailyQuoteWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val quoteText = DailyQuoteWidgetReceiver.getQuoteText(context)
        val quoteAuthor = DailyQuoteWidgetReceiver.getQuoteAuthor(context)

        provideContent {
            GlanceTheme {
                QuoteWidgetContent(quoteText, quoteAuthor)
            }
        }
    }

    @Composable
    private fun QuoteWidgetContent(quote: String, author: String) {
        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(androidx.glance.ImageProvider(com.example.dailyquote.R.drawable.widget_background))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = GlanceModifier.wrapContentHeight(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header - Bigger & Bolder
                Text(
                    text = "Daily Quote",
                    style = TextStyle(
                        color = ColorProvider(androidx.compose.ui.graphics.Color.Black),
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        fontFamily = androidx.glance.text.FontFamily.Serif
                    ),
                    modifier = GlanceModifier.padding(bottom = 12.dp)
                )

                // Quote - Stylish & Readable
                Text(
                    text = "\"$quote\"",
                    style = TextStyle(
                        color = ColorProvider(androidx.compose.ui.graphics.Color.White),
                        fontWeight = FontWeight.Normal,
                        fontSize = 18.sp,
                        fontFamily = androidx.glance.text.FontFamily.Serif,
                        fontStyle = androidx.glance.text.FontStyle.Italic,
                        textAlign = androidx.glance.text.TextAlign.Center
                    ),
                    modifier = GlanceModifier.padding(bottom = 12.dp)
                )

                // Author
                Text(
                    text = "- $author",
                    style = TextStyle(
                        color = ColorProvider(androidx.compose.ui.graphics.Color.Yellow),
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp,
                        fontFamily = androidx.glance.text.FontFamily.Serif
                    )
                )
            }
        }
    }
}
