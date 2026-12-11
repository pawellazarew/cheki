import SwiftUI
import UIKit

enum LedgerStyle {
    static let canvas = adaptive(0xF5F5EF, 0x141C18)
    static let card = adaptive(0xFFFFFF, 0x1D2922)
    static let ink = adaptive(0x18251E, 0xE9F1E9)
    static let muted = adaptive(0x526158, 0xB1C4B7)
    static let accent = adaptive(0x23684D, 0xA7E6BC)
    static let onAccent = adaptive(0xFFFFFF, 0x142A1C)
    static let hero = adaptive(0xE5EEE2, 0x283B2F)
    static let line = adaptive(0xD6E0D7, 0x42594A)
    static let track = adaptive(0xE8EFE8, 0x34483B)

    private static func adaptive(_ light: Int, _ dark: Int) -> Color {
        Color(uiColor: UIColor { traits in
            let rgb = traits.userInterfaceStyle == .dark ? dark : light
            return UIColor(
                red: CGFloat((rgb >> 16) & 255) / 255,
                green: CGFloat((rgb >> 8) & 255) / 255,
                blue: CGFloat(rgb & 255) / 255,
                alpha: 1
            )
        })
    }
}
