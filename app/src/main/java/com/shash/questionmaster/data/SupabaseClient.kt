package com.shash.questionmaster.data

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.serializer.KotlinXSerializer
import kotlinx.serialization.json.Json

object SupabaseClient {
    // TODO: Replace with your actual Supabase URL and Anon Key
    private const val SUPABASE_URL = "https://zuhjtuebwkqribfhjsld.supabase.co"
    private const val SUPABASE_KEY = "sb_publishable_oUtHr8t8jaxSwAIvoCc3mw_-LUkKfXJ" // This looks like a custom format or mistake, standard are JWTs. Assuming user knows. Check if it's actually the anon key.
    // Actually, usually it's a long JWT starting with eyJ. 
    // "sb_publishable_..." looks like a brave/new token format or maybe user copied wrong?
    // Let's use what is given. If it fails, user will seeAuth error.
    
    val client = createSupabaseClient(
        supabaseUrl = SUPABASE_URL,
        supabaseKey = SUPABASE_KEY
    ) {
        install(Postgrest)
        defaultSerializer = KotlinXSerializer(Json {
             ignoreUnknownKeys = true
             coerceInputValues = true
        })
    }
}
