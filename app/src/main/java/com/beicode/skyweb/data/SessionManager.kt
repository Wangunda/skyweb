package com.beicode.skyweb.data

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

data class Session(
    val accessToken: String,
    val refreshToken: String,
    val userId: String,
    val isAnonymous: Boolean,
)

/** Persists the Supabase auth session (encrypted at rest) across app restarts. */
class SessionManager(context: Context) {

    private val prefs = EncryptedSharedPreferences.create(
        context,
        "skyweb_session",
        MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
    )

    fun save(session: Session) {
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, session.accessToken)
            .putString(KEY_REFRESH_TOKEN, session.refreshToken)
            .putString(KEY_USER_ID, session.userId)
            .putBoolean(KEY_IS_ANONYMOUS, session.isAnonymous)
            .apply()
    }

    fun load(): Session? {
        val accessToken = prefs.getString(KEY_ACCESS_TOKEN, null) ?: return null
        val refreshToken = prefs.getString(KEY_REFRESH_TOKEN, null) ?: return null
        val userId = prefs.getString(KEY_USER_ID, null) ?: return null
        return Session(
            accessToken = accessToken,
            refreshToken = refreshToken,
            userId = userId,
            isAnonymous = prefs.getBoolean(KEY_IS_ANONYMOUS, false),
        )
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    private companion object {
        const val KEY_ACCESS_TOKEN = "access_token"
        const val KEY_REFRESH_TOKEN = "refresh_token"
        const val KEY_USER_ID = "user_id"
        const val KEY_IS_ANONYMOUS = "is_anonymous"
    }
}
