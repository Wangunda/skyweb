import SwiftUI

/// Same palette as app/src/main/java/com/beicode/skyweb/ui/theme/Color.kt.
enum Skyweb {
    static let background = Color(hex: 0x120B0B)
    static let surface = Color(hex: 0x1E1313)
    static let primary = Color(hex: 0xD62828)
    static let accent = Color(hex: 0xFF6B6B)
    static let text = Color(hex: 0xF6EFEF)
    static let muted = Color(hex: 0xB7A3A3)
    static let border = Color(hex: 0x3A2626)
    static let onPrimary = Color.white
}

extension Color {
    init(hex: UInt32) {
        self.init(
            .sRGB,
            red: Double((hex >> 16) & 0xFF) / 255,
            green: Double((hex >> 8) & 0xFF) / 255,
            blue: Double(hex & 0xFF) / 255,
            opacity: 1
        )
    }
}

/// Typography matching ui/theme/Type.kt.
extension Font {
    static let skywebHeadline = Font.system(size: 30, weight: .bold)
    static let skywebTitleLarge = Font.system(size: 22, weight: .bold)
    static let skywebTitle = Font.system(size: 17, weight: .bold)
    static let skywebBodyLarge = Font.system(size: 16)
    static let skywebBody = Font.system(size: 15)
    static let skywebLabel = Font.system(size: 12, weight: .bold)
    static let skywebLabelSmall = Font.system(size: 13)
}

struct SkywebScreen: ViewModifier {
    func body(content: Content) -> some View {
        content
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topLeading)
            .background(Skyweb.background.ignoresSafeArea())
            .toolbarBackground(Skyweb.background, for: .navigationBar)
            .toolbarColorScheme(.dark, for: .navigationBar)
    }
}

extension View {
    func skywebScreen() -> some View { modifier(SkywebScreen()) }
}
