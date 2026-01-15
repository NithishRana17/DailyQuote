package com.example.dailyquote.ui.widget

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import android.content.SharedPreferences

class DailyQuoteWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DailyQuoteWidget()

    companion object {
        private const val PREFS_NAME = "widget_prefs"
        private const val KEY_QUOTE_TEXT = "quote_text"
        private const val KEY_QUOTE_AUTHOR = "quote_author"

        fun updateWidgetData(context: Context, quote: String, author: String) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().apply {
                putString(KEY_QUOTE_TEXT, quote)
                putString(KEY_QUOTE_AUTHOR, author)
                apply()
            }
        }

        fun getQuoteText(context: Context): String {
            return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_QUOTE_TEXT, "Open the app to see today's quote!") ?: "Open the app to see today's quote!"
        }

        fun getQuoteAuthor(context: Context): String {
            return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_QUOTE_AUTHOR, "Daily Quote") ?: "Daily Quote"
        }
    }
}
