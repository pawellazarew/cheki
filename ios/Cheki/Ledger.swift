import Foundation
import Observation

enum ExpenseCategory: String, CaseIterable, Identifiable, Codable {
    case groceries, transport, cafe, home, other

    var id: String { rawValue }

    var title: String {
        switch self {
        case .groceries: "Продукты"
        case .transport: "Транспорт"
        case .cafe: "Кафе"
        case .home: "Дом"
        case .other: "Другое"
        }
    }

    var symbol: String {
        switch self {
        case .groceries: "basket"
        case .transport: "tram"
        case .cafe: "cup.and.saucer"
        case .home: "house"
        case .other: "ellipsis"
        }
    }
}

struct Expense: Identifiable, Codable {
    let id: String
    let kopecks: Int
    let category: ExpenseCategory
    let note: String
    let date: Date

    var title: String { note.isEmpty ? category.title : note }
}

struct DayExpenses: Identifiable {
    let date: Date
    let items: [Expense]
    var id: Date { date }
}

struct CategoryTotal: Identifiable {
    let category: ExpenseCategory
    let kopecks: Int
    var id: ExpenseCategory { category }
}

enum LedgerDates {
    static var calendar: Calendar { Calendar(identifier: .gregorian) }

    static func startOfMonth(_ date: Date) -> Date {
        calendar.dateInterval(of: .month, for: date)?.start ?? date
    }

    static func monthLabel(_ date: Date) -> String {
        label(date, pattern: "LLLL yyyy").capitalized(with: Locale(identifier: "ru_RU"))
    }

    static func dayLabel(_ date: Date) -> String {
        label(date, pattern: "d MMMM, EEEE")
    }

    private static func label(_ date: Date, pattern: String) -> String {
        let formatter = DateFormatter()
        formatter.locale = Locale(identifier: "ru_RU")
        formatter.calendar = calendar
        formatter.dateFormat = pattern
        return formatter.string(from: date)
    }
}

enum Money {
    static func parse(_ text: String) -> Int? {
        let value = text.trimmingCharacters(in: .whitespacesAndNewlines)
        let allowed = #"^(?:[0-9]{1,9}|[0-9]{1,3}(?:[ \u00A0\u202F][0-9]{3}){1,2})(?:[,.][0-9]{1,2})?$"#
        guard value.range(of: allowed, options: .regularExpression) != nil else { return nil }

        let compact = value.filter { !$0.isWhitespace }
        let parts = compact.split(whereSeparator: { $0 == "," || $0 == "." })
        guard let rubles = Int(parts[0]) else { return nil }
        let fraction = parts.count == 2 ? parts[1] : ""
        let cents = (Int(fraction) ?? 0) * (fraction.count == 1 ? 10 : 1)
        let result = rubles * 100 + cents
        return result > 0 ? result : nil
    }

    static func format(_ kopecks: Int) -> String {
        let whole = (kopecks / 100).formatted(.number.locale(Locale(identifier: "ru_RU")))
        let cents = kopecks % 100
        return (cents == 0 ? whole : whole + String(format: ",%02d", cents)) + "\u{00a0}₽"
    }
}

@Observable @MainActor
final class Ledger {
    private static let key = "expenses.v1"
    private(set) var expenses: [Expense]

    init() {
        let defaults = UserDefaults.standard
        if let data = defaults.data(forKey: Self.key) {
            expenses = (try? JSONDecoder().decode([Expense].self, from: data)) ?? []
        } else {
            expenses = Self.examples()
            persist()
        }
    }

    func items(in month: Date) -> [Expense] {
        expenses.filter { LedgerDates.calendar.isDate($0.date, equalTo: month, toGranularity: .month) }
    }

    func add(kopecks: Int, category: ExpenseCategory, note: String) {
        expenses.insert(
            Expense(id: UUID().uuidString, kopecks: kopecks, category: category, note: note, date: .now),
            at: 0
        )
        persist()
    }

    func remove(_ id: String) {
        expenses.removeAll { $0.id == id }
        persist()
    }

    private func persist() {
        if let data = try? JSONEncoder().encode(expenses) {
            UserDefaults.standard.set(data, forKey: Self.key)
        }
    }

    private struct Example: Decodable {
        let id: String
        let kopecks: Int
        let category: ExpenseCategory
        let note: String
        let daysAgo: Int
    }

    private static func examples() -> [Expense] {
        guard let url = Bundle.main.url(forResource: "example-expenses", withExtension: "json", subdirectory: "shared"),
              let data = try? Data(contentsOf: url),
              let values = try? JSONDecoder().decode([Example].self, from: data) else { return [] }

        let today = LedgerDates.calendar.startOfDay(for: .now)
        let month = LedgerDates.startOfMonth(today)
        return values.map { entry in
            let day = LedgerDates.calendar.date(byAdding: .day, value: -entry.daysAgo, to: today) ?? today
            return Expense(id: entry.id, kopecks: entry.kopecks, category: entry.category, note: entry.note, date: max(month, day))
        }
    }
}
