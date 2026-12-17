package com.beicode.skyweb.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class AuthUser(
    val id: String,
    val email: String? = null,
    @kotlinx.serialization.SerialName("is_anonymous") val isAnonymous: Boolean = false,
)

/** GoTrue's token/session response shape. Absent when a signup still needs
 * email confirmation — [user] alone comes back in that case. */
@Serializable
data class AuthSessionResponse(
    @kotlinx.serialization.SerialName("access_token") val accessToken: String? = null,
    @kotlinx.serialization.SerialName("refresh_token") val refreshToken: String? = null,
    @kotlinx.serialization.SerialName("expires_in") val expiresInSeconds: Long? = null,
    val user: AuthUser? = null,
)

@Serializable
data class AuthErrorResponse(
    @kotlinx.serialization.SerialName("error_code") val errorCode: String? = null,
    val msg: String? = null,
    val message: String? = null,
) {
    val readableMessage: String get() = msg ?: message ?: "Something went wrong"
}
