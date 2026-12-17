import SwiftUI

struct PrimaryButton: View {
    let title: String
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Text(title)
                .font(.system(size: 16, weight: .semibold))
                .frame(maxWidth: .infinity)
                .frame(height: 52)
                .foregroundColor(Skyweb.onPrimary)
                .background(Skyweb.primary)
                .clipShape(RoundedRectangle(cornerRadius: 26))
        }
        .buttonStyle(.plain)
    }
}

struct CategoryChip: View {
    let label: String
    let selected: Bool
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Text(label)
                .font(.system(size: 14, weight: .medium))
                .padding(.horizontal, 14)
                .padding(.vertical, 8)
                .foregroundColor(selected ? Skyweb.onPrimary : Skyweb.text)
                .background(selected ? Skyweb.primary : Skyweb.surface)
                .clipShape(RoundedRectangle(cornerRadius: 8))
                .overlay(
                    RoundedRectangle(cornerRadius: 8)
                        .stroke(selected ? Skyweb.primary : Skyweb.border, lineWidth: 1)
                )
        }
        .buttonStyle(.plain)
    }
}

struct StoryCard: View {
    let story: Story

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(story.category.displayName.uppercased())
                .font(.skywebLabel)
                .foregroundColor(Skyweb.accent)
            Text(story.headline)
                .font(.skywebTitle)
                .foregroundColor(Skyweb.text)
                .multilineTextAlignment(.leading)
            Text("\(story.region) · \(story.timeAgo)")
                .font(.skywebLabelSmall)
                .foregroundColor(Skyweb.muted)
        }
        .padding(18)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(Skyweb.surface)
        .clipShape(RoundedRectangle(cornerRadius: 16))
    }
}

struct SkywebTextField: View {
    let placeholder: String
    @Binding var text: String
    var isSecure = false
    var keyboard: UIKeyboardType = .default

    var body: some View {
        Group {
            if isSecure {
                SecureField("", text: $text, prompt: Text(placeholder).foregroundColor(Skyweb.muted))
            } else {
                TextField("", text: $text, prompt: Text(placeholder).foregroundColor(Skyweb.muted))
                    .keyboardType(keyboard)
            }
        }
        .textInputAutocapitalization(.never)
        .autocorrectionDisabled()
        .foregroundColor(Skyweb.text)
        .padding(.horizontal, 16)
        .frame(height: 54)
        .background(Skyweb.surface)
        .clipShape(RoundedRectangle(cornerRadius: 14))
        .overlay(RoundedRectangle(cornerRadius: 14).stroke(Skyweb.border, lineWidth: 1))
    }
}
