package com.beicode.skyweb.data.remote

import com.beicode.skyweb.BuildConfig
import com.beicode.skyweb.data.Session
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

sealed interface AuthResult {
    data class Success(val session: Session) : AuthResult
    data object NeedsEmailConfirmation : AuthResult
    data class Failure(val message: String) : AuthResult
}

/** Talks to Supabase's GoTrue (Auth) REST API directly — same reasoning as
 * [SupabaseStoryRepository]: no heavy multiplatform SDK, just plain HTTP. */
object SupabaseAuthRepository {

    private val json = Json { ignoreUnknownKeys = true }
    private val jsonMediaType = "application/json".toMediaType()

    suspend fun signUp(email: String, password: String): AuthResult =
        post("/auth/v1/signup", """{"email":${quote(email)},"password":${quote(password)}}""")

    suspend fun signIn(email: String, password: String): AuthResult =
        post(
            "/auth/v1/token?grant_type=password",
            """{"email":${quote(email)},"password":${quote(password)}}""",
        )

    suspend fun signInAnonymously(): AuthResult =
        post("/auth/v1/signup", "{}")

    suspend fun refreshSession(refreshToken: String): AuthResult =
        post(
            "/auth/v1/token?grant_type=refresh_token",
            """{"refresh_token":${quote(refreshToken)}}""",
        )

    private suspend fun post(path: String, jsonBody: String): AuthResult = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url("${BuildConfig.SUPABASE_URL}$path")
            .header("apikey", BuildConfig.SUPABASE_ANON_KEY)
            .post(jsonBody.toRequestBody(jsonMediaType))
            .build()

        try {
            httpClient.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val error = runCatching { json.decodeFromString<AuthErrorResponse>(body) }.getOrNull()
                    return@withContext AuthResult.Failure(error?.readableMessage ?: "Request failed (${response.code})")
                }
                val session = runCatching { json.decodeFromString<AuthSessionResponse>(body) }.getOrNull()
                val user = session?.user
                return@withContext when {
                    session?.accessToken != null && session.refreshToken != null && user != null ->
                        AuthResult.Success(
                            Session(
                                accessToken = session.accessToken,
                                refreshToken = session.refreshToken,
                                userId = user.id,
                                isAnonymous = user.isAnonymous,
                            ),
                        )
                    else -> AuthResult.NeedsEmailConfirmation
                }
            }
        } catch (t: Throwable) {
            AuthResult.Failure(t.message ?: "Network error")
        }
    }

    private fun quote(s: String): String =
        "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\""
}
