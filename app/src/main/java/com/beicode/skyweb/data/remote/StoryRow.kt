package com.beicode.skyweb.data.remote

import com.beicode.skyweb.data.Category
import com.beicode.skyweb.data.Story
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.Duration
import java.time.Instant

/** Row shape of the `stories` table — see supabase/migrations/20261203220000_init_schema.sql. */
@Serializable
data class StoryRow(
    val id: String,
    val category: String,
    val headline: String,
    val country: String? = null,
    val region: String,
    @SerialName("published_at") val publishedAt: String,
    @SerialName("what_happened") val whatHappened: String,
    @SerialName("why_it_matters") val whyItMatters: String,
    @SerialName("what_to_watch") val whatToWatch: String,
    @SerialName("source_name") val sourceName: String,
    @SerialName("source_url") val sourceUrl: String,
)

fun StoryRow.toStory(): Story = Story(
    id = id,
    category = Category.valueOf(category.uppercase()),
    headline = headline,
    region = region,
    timeAgo = publishedAt.toTimeAgo(),
    whatHappened = whatHappened,
    whyItMatters = whyItMatters,
    whatToWatch = whatToWatch,
    sourceName = sourceName,
    sourceUrl = sourceUrl,
)

private fun String.toTimeAgo(): String {
    val published = Instant.parse(this)
    val hours = Duration.between(published, Instant.now()).toHours()
    return when {
        hours < 1 -> "just now"
        hours < 24 -> "${hours}h ago"
        else -> "${hours / 24}d ago"
    }
}
