package com.beicode.skyweb.data.remote

import com.beicode.skyweb.BuildConfig
import com.beicode.skyweb.data.Session
import com.beicode.skyweb.data.Story
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

@Serializable
private data class SavedStoryEmbed(val stories: StoryRow? = null)

object SavedStoriesRepository {

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun save(session: Session, storyId: String): Boolean = withContext(Dispatchers.IO) {
        val body = """{"profile_id":"${session.userId}","story_id":"$storyId"}"""
        val request = Request.Builder()
            .url("${BuildConfig.SUPABASE_URL}/rest/v1/saved_stories?on_conflict=profile_id,story_id")
            .header("apikey", BuildConfig.SUPABASE_ANON_KEY)
            .header("Authorization", "Bearer ${session.accessToken}")
            .header("Prefer", "resolution=merge-duplicates,return=minimal")
            .post(body.toRequestBody("application/json".toMediaType()))
            .build()
        httpClient.newCall(request).execute().use { it.isSuccessful }
    }

    suspend fun unsave(session: Session, storyId: String): Boolean = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(
                "${BuildConfig.SUPABASE_URL}/rest/v1/saved_stories" +
                    "?profile_id=eq.${session.userId}&story_id=eq.$storyId",
            )
            .header("apikey", BuildConfig.SUPABASE_ANON_KEY)
            .header("Authorization", "Bearer ${session.accessToken}")
            .delete()
            .build()
        httpClient.newCall(request).execute().use { it.isSuccessful }
    }

    suspend fun listSavedStoryIds(session: Session): Set<String> = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url("${BuildConfig.SUPABASE_URL}/rest/v1/saved_stories?select=story_id&profile_id=eq.${session.userId}")
            .header("apikey", BuildConfig.SUPABASE_ANON_KEY)
            .header("Authorization", "Bearer ${session.accessToken}")
            .get()
            .build()
        httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return@withContext emptySet()
            val rows = json.decodeFromString<List<Map<String, String>>>(response.body?.string().orEmpty())
            rows.mapNotNull { it["story_id"] }.toSet()
        }
    }

    suspend fun listSavedStories(session: Session): List<Story> = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(
                "${BuildConfig.SUPABASE_URL}/rest/v1/saved_stories" +
                    "?select=stories(*)&profile_id=eq.${session.userId}&order=created_at.desc",
            )
            .header("apikey", BuildConfig.SUPABASE_ANON_KEY)
            .header("Authorization", "Bearer ${session.accessToken}")
            .get()
            .build()
        httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return@withContext emptyList()
            json.decodeFromString<List<SavedStoryEmbed>>(response.body?.string().orEmpty())
                .mapNotNull { it.stories?.toStory() }
        }
    }
}
