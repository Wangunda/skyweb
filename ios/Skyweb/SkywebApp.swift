import SwiftUI

@main
struct SkywebApp: App {
    @StateObject private var model = AppModel()

    var body: some Scene {
        WindowGroup {
            RootView()
                .environmentObject(model)
                .preferredColorScheme(.dark)
        }
    }
}

struct RootView: View {
    @EnvironmentObject private var model: AppModel

    var body: some View {
        if model.isSignedIn {
            NavigationStack(path: $model.path) {
                MorningBriefView()
                    .navigationDestination(for: Route.self) { route in
                        switch route {
                        case .countryFilter:
                            CountryFilterView()
                        case .saved:
                            SavedStoriesView()
                        case .story(let id):
                            if let story = model.story(withId: id) {
                                StorySummaryView(story: story)
                            } else {
                                Text("Story not found").foregroundColor(Skyweb.muted).skywebScreen()
                            }
                        }
                    }
            }
            .tint(Skyweb.accent)
            .task(id: model.selectedCountry) { await model.loadStories() }
            .task(id: model.session?.userId) { await model.refreshSavedIds() }
        } else {
            SignInView()
        }
    }
}
