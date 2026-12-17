package com.beicode.skyweb.data

/**
 * Stand-in for the real Supabase-backed repository described in the project
 * proposal. Returns a plausible morning brief for a given country, ordered
 * [country] -> continent -> rest of world, exactly like the real pipeline
 * will once Edge Functions + Claude summaries are wired up.
 */
object SampleStoryRepository {

    private val worldStories = listOf(
        Story(
            id = "w1",
            category = Category.FINANCE,
            headline = "Global markets steady as central banks signal pause on rate moves",
            region = "World",
            timeAgo = "4h ago",
            whatHappened = "Major central banks held benchmark rates steady this week, signalling a wait-and-see approach into the new year.",
            whyItMatters = "Stable rates ease pressure on emerging-market currencies and make imported goods and fuel more predictable to price.",
            whatToWatch = "Watch for the next policy meeting for any shift in tone on inflation.",
            sourceName = "Reuters",
            sourceUrl = "https://reuters.com",
        ),
        Story(
            id = "w2",
            category = Category.MEDICINE,
            headline = "WHO flags new respiratory illness surveillance guidance ahead of peak season",
            region = "World",
            timeAgo = "11h ago",
            whatHappened = "The World Health Organization issued updated surveillance guidance for respiratory illnesses as case counts begin to rise seasonally.",
            whyItMatters = "Earlier detection helps health ministries allocate hospital capacity before outbreaks peak.",
            whatToWatch = "National health ministries are expected to publish local guidance within weeks.",
            sourceName = "WHO",
            sourceUrl = "https://who.int",
        ),
    )

    private fun africaStories(continentLabel: String) = listOf(
        Story(
            id = "a1",
            category = Category.BUSINESS,
            headline = "African Continental Free Trade Area reports rise in intra-regional trade volumes",
            region = continentLabel,
            timeAgo = "7h ago",
            whatHappened = "New data shows intra-African trade under the AfCFTA framework grew compared with the same period last year.",
            whyItMatters = "Higher regional trade reduces dependence on volatile overseas markets for manufacturers and farmers alike.",
            whatToWatch = "Trade ministers meet next month to review tariff phase-down schedules.",
            sourceName = "AfCFTA Secretariat",
            sourceUrl = "https://afcftasecretariat.org",
        ),
        Story(
            id = "a2",
            category = Category.SPORTS,
            headline = "Qualifiers draw tightens ahead of next Africa Cup of Nations group stage",
            region = continentLabel,
            timeAgo = "10h ago",
            whatHappened = "Several qualifying groups remain undecided heading into the final matchday window.",
            whyItMatters = "A strong qualifying run shapes seeding and travel logistics for national federations and fans.",
            whatToWatch = "Final group matches are scheduled over the coming weeks.",
            sourceName = "CAF",
            sourceUrl = "https://cafonline.com",
        ),
    )

    private fun domesticStories(countryName: String): List<Story> = when (countryName) {
        "Kenya" -> listOf(
            Story(
                id = "ke1",
                category = Category.POLITICS,
                headline = "Parliament committee reviews county funding proposals",
                region = "Kenya",
                timeAgo = "2h ago",
                whatHappened = "A parliamentary committee reviewed proposals on how funds are shared with counties.",
                whyItMatters = "Counties depend on these funds to run health care and local services.",
                whatToWatch = "More public hearings are expected before any final recommendation.",
                sourceName = "The Standard",
                sourceUrl = "https://standardmedia.co.ke",
            ),
            Story(
                id = "ke2",
                category = Category.FINANCE,
                headline = "Markets open mixed as shilling holds steady",
                region = "Kenya",
                timeAgo = "5h ago",
                whatHappened = "The Nairobi Securities Exchange opened mixed while the shilling traded within a narrow band against the dollar.",
                whyItMatters = "A stable shilling keeps import costs for fuel and food more predictable for households.",
                whatToWatch = "Traders are watching the central bank's next liquidity operations.",
                sourceName = "Business Daily",
                sourceUrl = "https://businessdailyafrica.com",
            ),
            Story(
                id = "ke3",
                category = Category.MEDICINE,
                headline = "Health ministry shares update on disease surveillance",
                region = "Africa",
                timeAgo = "9h ago",
                whatHappened = "The Ministry of Health briefed on ongoing disease surveillance efforts across counties.",
                whyItMatters = "Early surveillance data helps direct limited health resources to where they are needed most.",
                whatToWatch = "A fuller report is expected at the next public health briefing.",
                sourceName = "Ministry of Health",
                sourceUrl = "https://health.go.ke",
            ),
            Story(
                id = "ke4",
                category = Category.BUSINESS,
                headline = "Mobile money transaction volumes rise in latest quarterly report",
                region = "Kenya",
                timeAgo = "6h ago",
                whatHappened = "Telecom operators reported continued growth in mobile money transaction volumes for the quarter.",
                whyItMatters = "Mobile money remains the main way most households and small businesses move money.",
                whatToWatch = "Regulators are reviewing transaction fee structures later this quarter.",
                sourceName = "Communications Authority",
                sourceUrl = "https://ca.go.ke",
            ),
            Story(
                id = "ke5",
                category = Category.SPORTS,
                headline = "Harambee Stars name squad ahead of upcoming qualifier",
                region = "Kenya",
                timeAgo = "8h ago",
                whatHappened = "The national football federation named its squad for the upcoming qualifying fixture.",
                whyItMatters = "A strong result keeps Kenya's qualification hopes alive for the next tournament.",
                whatToWatch = "The squad begins training camp ahead of the match.",
                sourceName = "Football Kenya Federation",
                sourceUrl = "https://fkf.co.ke",
            ),
        )
        else -> listOf(
            Story(
                id = "${countryName.take(2).lowercase()}1",
                category = Category.POLITICS,
                headline = "Lawmakers debate new budget allocation for public services",
                region = countryName,
                timeAgo = "3h ago",
                whatHappened = "Lawmakers opened debate on a new budget allocation affecting public services nationwide.",
                whyItMatters = "The outcome shapes funding for health, education and infrastructure for the coming year.",
                whatToWatch = "A vote is expected after committee review concludes.",
                sourceName = "National Wire Service",
                sourceUrl = "https://example.com",
            ),
            Story(
                id = "${countryName.take(2).lowercase()}2",
                category = Category.FINANCE,
                headline = "Currency trades in narrow range as investors await inflation data",
                region = countryName,
                timeAgo = "6h ago",
                whatHappened = "The national currency traded in a narrow range as investors positioned ahead of upcoming inflation data.",
                whyItMatters = "Currency moves affect the price of imported goods and fuel for consumers.",
                whatToWatch = "The inflation report is due later this week.",
                sourceName = "Market Wire",
                sourceUrl = "https://example.com",
            ),
            Story(
                id = "${countryName.take(2).lowercase()}3",
                category = Category.BUSINESS,
                headline = "Manufacturing output edges up in latest survey",
                region = countryName,
                timeAgo = "7h ago",
                whatHappened = "A closely watched manufacturing survey showed a modest rise in output for the month.",
                whyItMatters = "Manufacturing trends are an early signal of broader economic momentum and hiring.",
                whatToWatch = "Analysts will compare the figure against next month's reading.",
                sourceName = "Industry Monitor",
                sourceUrl = "https://example.com",
            ),
            Story(
                id = "${countryName.take(2).lowercase()}4",
                category = Category.SPORTS,
                headline = "National team announces squad ahead of upcoming fixture",
                region = countryName,
                timeAgo = "9h ago",
                whatHappened = "The national sports federation announced its squad for an upcoming fixture.",
                whyItMatters = "A strong showing keeps the team's standing intact ahead of the next round.",
                whatToWatch = "The team begins preparations this week.",
                sourceName = "Sports Desk",
                sourceUrl = "https://example.com",
            ),
        )
    }

    fun storiesFor(countryName: String): List<Story> {
        val continentLabel = if (countryName in setOf("Kenya", "Nigeria", "South Africa")) "Africa" else "World"
        return domesticStories(countryName) + africaStories(continentLabel) + worldStories
    }
}
