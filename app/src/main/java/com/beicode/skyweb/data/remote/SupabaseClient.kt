package com.beicode.skyweb.data.remote

import com.beicode.skyweb.BuildConfig
import okhttp3.OkHttpClient

/** True once SUPABASE_URL / SUPABASE_ANON_KEY have been set in local.properties. */
val isSupabaseConfigured: Boolean
    get() = BuildConfig.SUPABASE_URL.isNotBlank() && BuildConfig.SUPABASE_ANON_KEY.isNotBlank()

internal val httpClient by lazy { OkHttpClient() }
