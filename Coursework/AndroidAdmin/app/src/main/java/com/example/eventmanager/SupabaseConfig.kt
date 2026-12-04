package com.example.eventmanager

/** Fill these values from Supabase Project Settings -> API Keys. Never put a service_role/secret key in a mobile app. */
object SupabaseConfig {
    const val PROJECT_URL = "https://izyrlmgnnniueioroyej.supabase.co"
    const val PUBLISHABLE_KEY = "sb_publishable_Fq_kbohQJy-Aw3Jcm-RoRQ_c2aCJ9k_"
    val isConfigured: Boolean get() = !PROJECT_URL.contains("YOUR_PROJECT_REF") && !PUBLISHABLE_KEY.contains("YOUR_SUPABASE")
}
