import SwiftUI

struct StorySummaryView: View {
    @EnvironmentObject private var model: AppModel
    @Environment(\.openURL) private var openURL
    let story: Story

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 0) {
                Text("\(story.category.displayName.uppercased()) · \(story.region.uppercased())")
                    .font(.skywebLabel)
                    .foregroundColor(Skyweb.accent)
                Text(story.headline)
                    .font(.skywebTitleLarge)
                    .foregroundColor(Skyweb.text)
                    .padding(.top, 10)

                VStack(alignment: .leading, spacing: 14) {
                    section("What happened", story.whatHappened)
                    section("Why it matters", story.whyItMatters)
                    section("What to watch", story.whatToWatch)
                }
                .padding(18)
                .frame(maxWidth: .infinity, alignment: .leading)
                .background(Skyweb.surface)
                .clipShape(RoundedRectangle(cornerRadius: 16))
                .padding(.top, 18)

                Text("Source: \(story.sourceName)")
                    .font(.skywebLabelSmall)
                    .foregroundColor(Skyweb.muted)
                    .padding(.top, 10)

                PrimaryButton(title: "Read full story") {
                    if let url = URL(string: story.sourceUrl) { openURL(url) }
                }
                .padding(.top, 24)
            }
            .padding(.horizontal, 20)
            .padding(.top, 8)
            .padding(.bottom, 20)
        }
        .skywebScreen()
        .navigationBarTitleDisplayMode(.inline)
        .tint(Skyweb.accent)
        .toolbar {
            if model.canSave {
                ToolbarItem(placement: .navigationBarTrailing) {
                    let isSaved = model.savedStoryIds.contains(story.id)
                    Button { model.toggleSave(story) } label: {
                        Image(systemName: isSaved ? "bookmark.fill" : "bookmark")
                    }
                    .accessibilityLabel(isSaved ? "Unsave" : "Save")
                }
            }
        }
    }

    private func section(_ heading: String, _ body: String) -> some View {
        VStack(alignment: .leading, spacing: 4) {
            Text(heading.uppercased())
                .font(.skywebLabel)
                .foregroundColor(Skyweb.accent)
            Text(body)
                .font(.skywebBody)
                .foregroundColor(Skyweb.text)
                .fixedSize(horizontal: false, vertical: true)
        }
    }
}
