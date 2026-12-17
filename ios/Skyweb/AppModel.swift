import Foundation
import SwiftUI

enum Route: Hashable {
    case countryFilter
    case story(String)
    case saved
}

/// App-wide state: the iOS counterpart of the state held in the Android
/// app's SkywebNavHost.
@MainActor
final class AppModel: ObservableObject {
    @Published var session: Session? = SessionStore.load()
    @Published var path: [Route] = []

    @Published var authLoading = false
    @Published var authError: String?
    @Published var authInfo: String?

    @Published var selectedCountry = "Kenya"
    @Published var selectedCategory: Category = .all
    @Published var stories: [Story] = []
    @Published var isLoadingStories = true
    @Published var usingSampleData = false

    @Published var savedStoryIds: Set<String> = []
    @Published var savedStories: [Story] = []
    @Published var isLoadingSaved = false

    /// Guest browsing without a backend: lets "Continue as guest" work in
    /// builds that have no Supabase credentials.
    @Published private var offlineGuest = false

    var isSignedIn: Bool { session != nil || offlineGuest }

    var filteredStories: [Story] {
        selectedCategory == .all ? stories : stories.filter { $0.category == selectedCategory }
    }

    func story(withId id: String) -> Story? {
        stories.first { $0.id == id } ?? savedStories.first { $0.id == id }
    }

    // MARK: Auth

    func signIn(email: String, password: String) {
        runAuth { await SupabaseAPI.signIn(email: email, password: password) }
    }

    func signUp(email: String, password: String) {
        runAuth { await SupabaseAPI.signUp(email: email, password: password) }
    }

    func continueAsGuest() {
        guard SupabaseAPI.isConfigured else {
            offlineGuest = true
            authError = nil
            return
        }
        runAuth { await SupabaseAPI.signInAnonymously() }
    }

    func signOut() {
        SessionStore.clear()
        session = nil
        offlineGuest = false
        savedStoryIds = []
        savedStories = []
        path = []
    }

    private func runAuth(_ call: @escaping () async -> AuthResult) {
        authLoading = true
        Task {
            let result = await call()
            authLoading = false
            switch result {
            case .success(let newSession):
                authError = nil
                authInfo = nil
                SessionStore.save(newSession)
                session = newSession
                try? await withFreshSession { try await SupabaseAPI.ensureProfile($0) }
                await refreshSavedIds()
            case .needsEmailConfirmation:
                authError = nil
                authInfo = "Check your email to confirm your account, then sign in."
            case .failure(let message):
                authInfo = nil
                authError = message
            }
        }
    }

    /// Runs an authenticated call; if the access token has expired (401),
    /// refreshes the session once and retries.
    @discardableResult
    private func withFreshSession<T>(_ call: (Session) async throws -> T) async throws -> T {
        guard let current = session else { throw APIError.unauthorized }
        do {
            return try await call(current)
        } catch APIError.unauthorized {
            guard case .success(let refreshed) = await SupabaseAPI.refreshSession(refreshToken: current.refreshToken)
            else { throw APIError.unauthorized }
            SessionStore.save(refreshed)
            session = refreshed
            return try await call(refreshed)
        }
    }

    // MARK: Stories

    func loadStories() async {
        isLoadingStories = true
        defer { isLoadingStories = false }
        if SupabaseAPI.isConfigured {
            do {
                stories = try await SupabaseAPI.stories(for: selectedCountry)
                usingSampleData = false
                return
            } catch {
                // Fall through to sample data, like the Android app.
            }
        }
        stories = SampleStories.stories(for: selectedCountry)
        usingSampleData = true
    }

    // MARK: Saved stories

    func refreshSavedIds() async {
        guard session != nil else { return }
        if let ids = try? await withFreshSession({ try await SupabaseAPI.savedStoryIds($0) }) {
            savedStoryIds = ids
        }
    }

    func loadSavedStories() async {
        guard session != nil else { return }
        isLoadingSaved = true
        defer { isLoadingSaved = false }
        savedStories = (try? await withFreshSession { try await SupabaseAPI.savedStories($0) }) ?? []
    }

    var canSave: Bool { session != nil }

    func toggleSave(_ story: Story) {
        guard session != nil else { return }
        let nowSaved = !savedStoryIds.contains(story.id)
        if nowSaved { savedStoryIds.insert(story.id) } else { savedStoryIds.remove(story.id) }
        Task {
            do {
                if nowSaved {
                    try await withFreshSession { try await SupabaseAPI.saveStory($0, storyId: story.id) }
                } else {
                    try await withFreshSession { try await SupabaseAPI.unsaveStory($0, storyId: story.id) }
                }
            } catch {
                // Roll back the optimistic update.
                if nowSaved { savedStoryIds.remove(story.id) } else { savedStoryIds.insert(story.id) }
            }
        }
    }
}
