package com.example.dailyquote.data.remote

import com.example.dailyquote.core.Constants
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage

/**
 * Singleton Supabase client for the application
 */
object SupabaseClient {
    
    val client = createSupabaseClient(
        supabaseUrl = Constants.Supabase.PROJECT_URL,
        supabaseKey = Constants.Supabase.ANON_KEY
    ) {
        install(Auth)
        install(Postgrest)
        install(Storage)
    }
}
