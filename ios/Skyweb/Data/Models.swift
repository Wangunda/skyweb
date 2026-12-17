import Foundation

enum Category: String, CaseIterable, Identifiable {
    case all = "All"
    case politics = "Politics"
    case business = "Business"
    case finance = "Finance"
    case sports = "Sports"
    case medicine = "Medicine"

    var id: String { rawValue }
    var displayName: String { rawValue }

    /// Matches the `category` column (case-insensitive), like Android's `Category.valueOf(category.uppercase())`.
    init?(apiValue: String) {
        guard let match = Category.allCases.first(where: { $0.rawValue.caseInsensitiveCompare(apiValue) == .orderedSame })
        else { return nil }
        self = match
    }
}

struct Country: Identifiable, Hashable {
    let name: String
    let code: String
    var id: String { code }
}

let supportedCountries: [Country] = [
    Country(name: "Kenya", code: "KE"),
    Country(name: "Nigeria", code: "NG"),
    Country(name: "South Africa", code: "ZA"),
    Country(name: "United States", code: "US"),
    Country(name: "United Kingdom", code: "GB"),
]

/// A single briefing item. Same shape as the Android app's `Story`.
struct Story: Identifiable, Hashable {
    let id: String
    let category: Category
    let headline: String
    let region: String
    let timeAgo: String
    let whatHappened: String
    let whyItMatters: String
    let whatToWatch: String
    let sourceName: String
    let sourceUrl: String
}

/// Row shape of the `stories` table — see supabase/migrations/20261203220000_init_schema.sql.
struct StoryRow: Decodable {
    let id: String
    let category: String
    let headline: String
    let country: String?
    let region: String
    let publishedAt: String
    let whatHappened: String
    let whyItMatters: String
    let whatToWatch: String
    let sourceName: String
    let sourceUrl: String

    enum CodingKeys: String, CodingKey {
        case id, category, headline, country, region
        case publishedAt = "published_at"
        case whatHappened = "what_happened"
        case whyItMatters = "why_it_matters"
        case whatToWatch = "what_to_watch"
        case sourceName = "source_name"
        case sourceUrl = "source_url"
    }

    func toStory(now: Date = Date()) -> Story? {
        guard let category = Category(apiValue: category) else { return nil }
        return Story(
            id: id,
            category: category,
            headline: headline,
            region: region,
            timeAgo: Self.timeAgo(from: publishedAt, now: now),
            whatHappened: whatHappened,
            whyItMatters: whyItMatters,
            whatToWatch: whatToWatch,
            sourceName: sourceName,
            sourceUrl: sourceUrl
        )
    }

    static func timeAgo(from timestamp: String, now: Date) -> String {
        guard let published = parseTimestamp(timestamp) else { return "" }
        let hours = Int(now.timeIntervalSince(published) / 3600)
        if hours < 1 { return "just now" }
        if hours < 24 { return "\(hours)h ago" }
        return "\(hours / 24)d ago"
    }

    /// Postgres timestamptz comes back like `2026-12-17T06:00:00.123456+00:00`.
    /// ISO8601DateFormatter can't read 6 fractional digits, so drop them first.
    static func parseTimestamp(_ value: String) -> Date? {
        let formatter = ISO8601DateFormatter()
        formatter.formatOptions = [.withInternetDateTime]
        let trimmed = value.replacingOccurrences(of: #"\.\d+"#, with: "", options: .regularExpression)
        return formatter.date(from: trimmed)
    }
}
