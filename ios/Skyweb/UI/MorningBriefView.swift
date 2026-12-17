import SwiftUI

struct MorningBriefView: View {
    @EnvironmentObject private var model: AppModel

    var body: some View {
        Group {
            if model.isLoadingStories && model.stories.isEmpty {
                ProgressView()
                    .tint(Skyweb.accent)
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
            } else {
                ScrollView {
                    LazyVStack(alignment: .leading, spacing: 0) {
                        header
                        chips
                        ForEach(model.filteredStories) { story in
                            NavigationLink(value: Route.story(story.id)) {
                                StoryCard(story: story)
                            }
                            .buttonStyle(.plain)
                            .padding(.bottom, 16)
                        }
                    }
                    .padding(.horizontal, 20)
                    .padding(.top, 8)
                    .padding(.bottom, 24)
                }
                .refreshable { await model.loadStories() }
            }
        }
        .skywebScreen()
        .toolbar {
            ToolbarItemGroup(placement: .navigationBarLeading) {
                NavigationLink(value: Route.saved) {
                    Image(systemName: "bookmark.fill")
                }
                .accessibilityLabel("Saved stories")
                Button { model.signOut() } label: {
                    Image(systemName: "rectangle.portrait.and.arrow.right")
                }
                .accessibilityLabel("Sign out")
            }
            ToolbarItem(placement: .navigationBarTrailing) {
                NavigationLink(value: Route.countryFilter) {
                    HStack(spacing: 4) {
                        Text(model.selectedCountry)
                        Image(systemName: "chevron.down").font(.system(size: 12, weight: .semibold))
                    }
                    .foregroundColor(Skyweb.text)
                    .padding(.horizontal, 12)
                    .padding(.vertical, 6)
                    .overlay(Capsule().stroke(Skyweb.border, lineWidth: 1))
                }
            }
        }
        .navigationBarTitleDisplayMode(.inline)
        .tint(Skyweb.text)
    }

    private var header: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text("Good morning")
                .font(.skywebHeadline)
                .foregroundColor(Skyweb.text)
            Text("Your last 24 hours")
                .font(.skywebBody)
                .foregroundColor(Skyweb.muted)
            if model.usingSampleData {
                Text("Showing sample data. Build with ios/Secrets.xcconfig set to go live.")
                    .font(.skywebLabelSmall)
                    .foregroundColor(Skyweb.muted)
                    .padding(.top, 4)
            }
        }
        .padding(.top, 12)
        .padding(.bottom, 16)
    }

    private var chips: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: 8) {
                ForEach(Category.allCases) { category in
                    CategoryChip(label: category.displayName, selected: category == model.selectedCategory) {
                        model.selectedCategory = category
                    }
                }
            }
        }
        .padding(.bottom, 20)
    }
}
