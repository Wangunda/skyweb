package com.beicode.skyweb.data.remote

import android.util.Log
import com.beicode.skyweb.BuildConfig
import com.beicode.skyweb.data.Session
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

/** Ensures a `profiles` row exists for a freshly authenticated user —
 * required before saved_stories/user_categories/devices inserts, which all
 * foreign-key to it. */
object ProfileRepository {

    suspend fun ensureProfile(session: Session): Unit = withContext(Dispatchers.IO) {
        val body = """{"id":"${session.userId}","default_country":"Kenya"}"""
        val request = Request.Builder()
            .url("${BuildConfig.SUPABASE_URL}/rest/v1/profiles?on_conflict=id")
            .header("apikey", BuildConfig.SUPABASE_ANON_KEY)
            .header("Authorization", "Bearer ${session.accessToken}")
            .header("Prefer", "resolution=merge-duplicates,return=minimal")
            .post(body.toRequestBody("application/json".toMediaType()))
            .build()
        httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                Log.e("ProfileRepository", "ensureProfile failed (${response.code}): ${response.body?.string()}")
            }
        }
    }
}
