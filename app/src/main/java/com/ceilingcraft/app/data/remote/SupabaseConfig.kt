package com.ceilingcraft.app.data.remote

import com.ceilingcraft.app.BuildConfig

/**
 * Reads Supabase credentials injected from local.properties via BuildConfig.
 * Never store the service_role or secret key in the client app.
 */
object SupabaseConfig {
    val url: String = BuildConfig.SUPABASE_URL.trim()
    val publishableKey: String = BuildConfig.SUPABASE_PUBLISHABLE_KEY.trim()

    val isConfigured: Boolean
        get() = url.isNotEmpty() && publishableKey.isNotEmpty()
}
