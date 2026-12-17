import SwiftUI

struct CountryFilterView: View {
    @EnvironmentObject private var model: AppModel
    @Environment(\.dismiss) private var dismiss
    @State private var query = ""
    @State private var selected = ""

    private var results: [Country] {
        let q = query.trimmingCharacters(in: .whitespaces)
        return q.isEmpty ? supportedCountries : supportedCountries.filter { $0.name.localizedCaseInsensitiveContains(q) }
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            Text("Choose a country")
                .font(.skywebHeadline)
                .foregroundColor(Skyweb.text)
                .padding(.bottom, 24)

            HStack(spacing: 10) {
                Image(systemName: "magnifyingglass").foregroundColor(Skyweb.muted)
                TextField("", text: $query, prompt: Text("Type a country").foregroundColor(Skyweb.muted))
                    .foregroundColor(Skyweb.text)
                    .autocorrectionDisabled()
            }
            .padding(.horizontal, 16)
            .frame(height: 54)
            .background(Skyweb.surface)
            .clipShape(RoundedRectangle(cornerRadius: 14))
            .overlay(RoundedRectangle(cornerRadius: 14).stroke(Skyweb.border, lineWidth: 1))
            .padding(.bottom, 16)

            ScrollView {
                VStack(spacing: 10) {
                    ForEach(results) { country in
                        let isSelected = country.name == selected
                        Button { selected = country.name } label: {
                            HStack {
                                Text(country.name).foregroundColor(Skyweb.text)
                                Spacer()
                                if isSelected {
                                    Image(systemName: "checkmark").foregroundColor(Skyweb.accent)
                                }
                            }
                            .padding(.horizontal, 16)
                            .padding(.vertical, 14)
                            .background(Skyweb.surface)
                            .clipShape(RoundedRectangle(cornerRadius: 14))
                            .overlay(
                                RoundedRectangle(cornerRadius: 14)
                                    .stroke(isSelected ? Skyweb.accent : Skyweb.border, lineWidth: isSelected ? 1.5 : 1)
                            )
                        }
                        .buttonStyle(.plain)
                    }
                }
                .padding(.bottom, 16)
            }

            PrimaryButton(title: "Show brief") {
                if supportedCountries.contains(where: { $0.name == selected }) {
                    model.selectedCountry = selected
                }
                dismiss()
            }
        }
        .padding(.horizontal, 20)
        .padding(.bottom, 20)
        .skywebScreen()
        .navigationBarTitleDisplayMode(.inline)
        .tint(Skyweb.accent)
        .onAppear { selected = model.selectedCountry }
    }
}
