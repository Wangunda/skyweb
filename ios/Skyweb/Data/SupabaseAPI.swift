import Foundation

enum AuthResult {
    case success(Session)
    case needsEmailConfirmation
    case failure(String)
}

enum APIError: Error {
    case unauthorized
    case http(Int, String)
}

/// Talks to Supabase's PostgREST and GoTrue (Auth) REST APIs directly over
/// URLSession, mirroring the Android app's OkHttp repositories.
enum SupabaseAPI {

    static let url: String = (Bundle.main.object(forInfoDictionaryKey: "SupabaseURL") as? String ?? "")
        .trimmingCharacters(in: .whitespaces)
        .trimmingCharacters(in: CharacterSet(charactersIn: "/"))
    static let anonKey: String = (Bundle.main.object(forInfoDictionaryKey: "SupabaseAnonKey") as? String ?? "")
        .trimmingCharacters(in: .whitespaces)

    /// True once SUPABASE_URL / SUPABASE_ANON_KEY were set at build time (ios/Secrets.xcconfig).
    static var isConfigured: Bool { url.hasPrefix("http") && !anonKey.isEmpty }

    // MARK: Auth

    static func signUp(email: String, password: String) async -> AuthResult {
        await authPost("/auth/v1/signup", body: ["email": email, "password": password])
    }

    static func signIn(email: String, password: String) async -> AuthResult {
        await authPost("/auth/v1/token?grant_type=password", body: ["email": email, "password": password])
    }

    static func signInAnonymously() async -> AuthResult {
        await authPost("/auth/v1/signup", body: [:])
    }

    static func refreshSession(refreshToken: String) async -> AuthResult {
        await authPost("/auth/v1/token?grant_type=refresh_token", body: ["refresh_token": refreshToken])
    }

    private struct AuthUser: Decodable {
        let id: String
        let isAnonymous: Bool?
        enum CodingKeys: String, CodingKey {
            case id
            case isAnonymous = "is_anonymous"
        }
    }

    private struct AuthSessionResponse: Decodable {
        let accessToken: String?
        let refreshToken: String?
        let user: AuthUser?
        enum CodingKeys: String, CodingKey {
            case accessToken = "access_token"
            case refreshToken = "refresh_token"
            case user
        }
    }

    private struct AuthErrorResponse: Decodable {
        let msg: String?
        let message: String?
        let errorDescription: String?
        enum CodingKeys: String, CodingKey {
            case msg, message
            case errorDescription = "error_description"
        }
    }

    private static func authPost(_ path: String, body: [String: String]) async -> AuthResult {
        guard isConfigured, let endpoint = URL(string: url + path) else {
            return .failure("Sign-in isn't available in this build. Tap \"Continue as guest\" to read sample stories.")
        }
        var request = URLRequest(url: endpoint)
        request.httpMethod = "POST"
        request.setValue(anonKey, forHTTPHeaderField: "apikey")
        request.setValue("application/json", forHTTPHeaderField: "Content-Type")
        request.httpBody = try? JSONSerialization.data(withJSONObject: body)

        do {
            let (data, response) = try await URLSession.shared.data(for: request)
            let status = (response as? HTTPURLResponse)?.statusCode ?? 0
            guard (200..<300).contains(status) else {
                let error = try? JSONDecoder().decode(AuthErrorResponse.self, from: data)
                return .failure(error?.msg ?? error?.message ?? error?.errorDescription ?? "Request failed (\(status))")
            }
            let session = try? JSONDecoder().decode(AuthSessionResponse.self, from: data)
            if let access = session?.accessToken, let refresh = session?.refreshToken, let user = session?.user {
                return .success(Session(
                    accessToken: access,
                    refreshToken: refresh,
                    userId: user.id,
                    isAnonymous: user.isAnonymous ?? false
                ))
            }
            return .needsEmailConfirmation
        } catch {
            return .failure(error.localizedDescription)
        }
    }

    // MARK: Stories

    static func stories(for countryName: String) async throws -> [Story] {
        let country = countryName.addingPercentEncoding(withAllowedCharacters: .alphanumerics) ?? countryName
        let path = "/rest/v1/stories?select=*&or=(country.eq.\(country),country.is.null)&order=published_at.desc"
        let data = try await rest("GET", path, token: anonKey)
        let now = Date()
        return try JSONDecoder().decode([StoryRow].self, from: data).compactMap { $0.toStory(now: now) }
    }

    // MARK: Profile & saved stories (require a signed-in session)

    static func ensureProfile(_ session: Session) async throws {
        _ = try await rest(
            "POST", "/rest/v1/profiles?on_conflict=id", token: session.accessToken,
            body: ["id": session.userId, "default_country": "Kenya"], upsert: true
        )
    }

    static func saveStory(_ session: Session, storyId: String) async throws {
        _ = try await rest(
            "POST", "/rest/v1/saved_stories?on_conflict=profile_id,story_id", token: session.accessToken,
            body: ["profile_id": session.userId, "story_id": storyId], upsert: true
        )
    }

    static func unsaveStory(_ session: Session, storyId: String) async throws {
        _ = try await rest(
            "DELETE", "/rest/v1/saved_stories?profile_id=eq.\(session.userId)&story_id=eq.\(storyId)",
            token: session.accessToken
        )
    }

    static func savedStoryIds(_ session: Session) async throws -> Set<String> {
        struct Row: Decodable { let story_id: String }
        let data = try await rest(
            "GET", "/rest/v1/saved_stories?select=story_id&profile_id=eq.\(session.userId)",
            token: session.accessToken
        )
        return Set(try JSONDecoder().decode([Row].self, from: data).map(\.story_id))
    }

    static func savedStories(_ session: Session) async throws -> [Story] {
        struct Embed: Decodable { let stories: StoryRow? }
        let data = try await rest(
            "GET", "/rest/v1/saved_stories?select=stories(*)&profile_id=eq.\(session.userId)&order=created_at.desc",
            token: session.accessToken
        )
        let now = Date()
        return try JSONDecoder().decode([Embed].self, from: data).compactMap { $0.stories?.toStory(now: now) }
    }

    // MARK: Plumbing

    private static func rest(
        _ method: String,
        _ path: String,
        token: String,
        body: [String: String]? = nil,
        upsert: Bool = false
    ) async throws -> Data {
        guard isConfigured, let endpoint = URL(string: url + path) else {
            throw APIError.http(0, "Supabase is not configured")
        }
        var request = URLRequest(url: endpoint)
        request.httpMethod = method
        request.setValue(anonKey, forHTTPHeaderField: "apikey")
        request.setValue("Bearer \(token)", forHTTPHeaderField: "Authorization")
        if upsert {
            request.setValue("resolution=merge-duplicates,return=minimal", forHTTPHeaderField: "Prefer")
        }
        if let body {
            request.setValue("application/json", forHTTPHeaderField: "Content-Type")
            request.httpBody = try JSONSerialization.data(withJSONObject: body)
        }
        let (data, response) = try await URLSession.shared.data(for: request)
        let status = (response as? HTTPURLResponse)?.statusCode ?? 0
        if status == 401 { throw APIError.unauthorized }
        guard (200..<300).contains(status) else {
            throw APIError.http(status, String(data: data, encoding: .utf8) ?? "")
        }
        return data
    }
}
