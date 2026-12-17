package com.beicode.skyweb.notifications

import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/** Fetches the current FCM registration token, or null if it couldn't be
 * retrieved (no play-services-tasks coroutine bridge dependency needed). */
suspend fun currentFcmToken(): String? = suspendCancellableCoroutine { continuation ->
    FirebaseMessaging.getInstance().token
        .addOnCompleteListener { task ->
            continuation.resume(if (task.isSuccessful) task.result else null)
        }
}
