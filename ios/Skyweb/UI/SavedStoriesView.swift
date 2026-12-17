import SwiftUI

struct SavedStoriesView: View {
    @EnvironmentObject private var model: AppModel

    var body: some View {
        Group {
            if model.isLoadingSaved {
                ProgressView()
                    .tint(Skyweb.accent)
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
            } else if model.savedStories.isEmpty {
                VStack(spacing: 6) {
                    Text("No saved stories yet")
                        .font(.skywebTitle)
                        .foregroundColor(Skyweb.text)
                    Text(model.canSave
                         ? "Tap the bookmark on a story to find it here later."
                         : "Sign in to save stories.")
                        .font(.skywebBody)
                        .foregroundColor(Skyweb.muted)
                        .multilineTextAlignment(.center)
                }
                .padding(.horizontal, 20)
                .frame(maxWidth: .infinity, maxHeight: .infinity)
            } else {
                ScrollView {
                    LazyVStack(spacing: 16) {
                        ForEach(model.savedStories) { story in
                            NavigationLink(value: Route.story(story.id)) {
                                StoryCard(story: story)
                            }
                            .buttonStyle(.plain)
                        }
                    }
                    .padding(.horizontal, 20)
                    .padding(.top, 8)
                    .padding(.bottom, 24)
                }
            }
        }
        .skywebScreen()
        .navigationTitle("Saved")
        .navigationBarTitleDisplayMode(.inline)
        .tint(Skyweb.accent)
        .task { await model.loadSavedStories() }
    }
}
