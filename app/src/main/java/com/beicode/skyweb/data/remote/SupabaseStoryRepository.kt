package com.beicode.skyweb.data.remote

import com.beicode.skyweb.BuildConfig
import com.beicode.skyweb.data.Story
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.Request

/**
 * Real backing store for the morning brief, described in the project
 * proposal: reads from the Supabase `stories` table via PostgREST instead
 * of [com.beicode.skyweb.data.SampleStoryRepository]'s hardcoded list.
 */
object SupabaseStoryRepository {

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun storiesFor(countryName: String): List<Story> = withContext(Dispatchers.IO) {
        val encodedCountry = countryName.replace(" ", "%20")
        val url = buildString {
            append(BuildConfig.SUPABASE_URL)
            append("/rest/v1/stories")
            append("?select=*")
            append("&or=(country.eq.$encodedCountry,country.is.null)")
            append("&order=published_at.desc")
        }

        val request = Request.Builder()
            .url(url)
            .header("apikey", BuildConfig.SUPABASE_ANON_KEY)
            .header("Authorization", "Bearer ${BuildConfig.SUPABASE_ANON_KEY}")
            .get()
            .build()

        httpClient.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw IllegalStateException("Supabase request failed (${response.code}): $body")
            }
            json.decodeFromString<List<StoryRow>>(body).map { it.toStory() }
        }
    }
}
