package com.beicode.skyweb.data.remote

import android.util.Log
import com.beicode.skyweb.BuildConfig
import com.beicode.skyweb.data.Session
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

/** Registers this device's FCM push token against the signed-in user, so the
 * send-morning-brief Edge Function knows where to push. */
object DeviceRepository {

    suspend fun registerToken(session: Session, fcmToken: String): Unit = withContext(Dispatchers.IO) {
        val body = """{"profile_id":"${session.userId}","fcm_token":"$fcmToken"}"""
        val request = Request.Builder()
            .url("${BuildConfig.SUPABASE_URL}/rest/v1/devices?on_conflict=fcm_token")
            .header("apikey", BuildConfig.SUPABASE_ANON_KEY)
            .header("Authorization", "Bearer ${session.accessToken}")
            .header("Prefer", "resolution=merge-duplicates,return=minimal")
            .post(body.toRequestBody("application/json".toMediaType()))
            .build()
        httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                Log.e("DeviceRepository", "registerToken failed (${response.code}): ${response.body?.string()}")
            }
        }
    }
}
