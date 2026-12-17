package com.beicode.skyweb.data

/** A single briefing item. Mirrors the shape the Supabase `stories` table will
 * eventually deliver, so wiring up the real backend later only means swapping
 * [SampleStoryRepository] for a network-backed repository. */
data class Story(
    val id: String,
    val category: Category,
    val headline: String,
    val region: String,
    val timeAgo: String,
    val whatHappened: String,
    val whyItMatters: String,
    val whatToWatch: String,
    val sourceName: String,
    val sourceUrl: String,
)
