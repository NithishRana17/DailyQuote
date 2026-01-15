package com.example.dailyquote.core

/**
 * Application-wide constants
 */
object Constants {
    
    // Supabase Configuration
    object Supabase {
        const val PROJECT_URL = "https://gedbvylbkclxjgornhbu.supabase.co"
        const val ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImdlZGJ2eWxia2NseGpnb3JuaGJ1Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NjgzNTM2ODcsImV4cCI6MjA4MzkyOTY4N30.BN73Jqbt1T0Z5S4IunQ-MX0iNljO1bH92sNnrDo000I"
    }
    
    // Database Tables
    object Tables {
        const val QUOTES = "quotes"
        const val USER_FAVORITES = "user_favorites"
        const val COLLECTIONS = "collections"
        const val COLLECTION_ITEMS = "collection_items"
        const val USER_PROFILES = "user_profiles"
        const val USER_STATS = "user_stats"
    }
    
    // Quote of the Day
    object QuoteOfDay {
        const val EPOCH_YEAR = 2026
        const val EPOCH_MONTH = 1
        const val EPOCH_DAY = 1
    }
    
    // SharedPreferences Keys
    object Prefs {
        const val PREFS_NAME = "daily_quote_prefs"
        const val KEY_ACCESS_TOKEN = "access_token"
        const val KEY_REFRESH_TOKEN = "refresh_token"
        const val KEY_USER_ID = "user_id"
        const val KEY_THEME_MODE = "theme_mode"
        const val KEY_SELECTED_FONT = "selected_font"
    }
    
    // Navigation Routes
    object Routes {
        const val LOGIN = "login"
        const val SIGN_UP = "sign_up"
        
        // Main
        const val QUOTES = "quotes"
        const val COLLECTIONS = "collections"
        const val PROFILE = "profile"
    }
    
    // Error Messages
    object Errors {
        const val NETWORK_ERROR = "Network error. Please check your connection."
        const val AUTH_ERROR = "Authentication failed. Please try again."
        const val UNKNOWN_ERROR = "Something went wrong. Please try again."
        const val INVALID_EMAIL = "Please enter a valid email address."
        const val WEAK_PASSWORD = "Password must be at least 6 characters."
        const val PASSWORDS_DONT_MATCH = "Passwords don't match."
        const val EMPTY_FIELD = "This field cannot be empty."
    }
    
    // Success Messages
    object Success {
        const val PASSWORD_RESET_SENT = "Password reset email sent. Check your inbox."
        const val ACCOUNT_CREATED = "Account created! Please verify your email."
        const val LOGGED_OUT = "Successfully logged out."
    }
}
