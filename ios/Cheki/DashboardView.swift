import SwiftUI

struct DashboardView: View {
    @State private var ledger = Ledger()
    @State private var month = LedgerDates.startOfMonth(.now)
    @State private var showsForm = false
    @State private var showsDelete = false
    @State private var pendingDelete: Expense?

    var body: some View {
        let items = ledger.items(in: month)
        let total = items.reduce(0) { $0 + $1.kopecks }

        ScrollView {
            VStack(alignment: .leading, spacing: 22) {
                header
                summary(total: total)

                if items.isEmpty {
                    ContentUnavailableView(
                        "За этот месяц расходов нет",
                        systemImage: "list.bullet.rectangle",
                        description: Text("Добавьте расход, чтобы он появился в списке.")
                    )
                    .padding(.vertical, 12)
                } else {
                    breakdown(items: items, total: total)
                    operations(items)
                }
            }
            .padding(.horizontal, 22)
            .padding(.top, 14)
            .padding(.bottom, 24)
            .frame(maxWidth: 580)
            .frame(maxWidth: .infinity)
        }
        .background(LedgerStyle.canvas.ignoresSafeArea())
        .foregroundStyle(LedgerStyle.ink)
        .safeAreaInset(edge: .bottom, spacing: 0) {
            addButton
        }
        .sheet(isPresented: $showsForm) {
            ExpenseForm { kopecks, category, note in
                ledger.add(kopecks: kopecks, category: category, note: note)
                month = LedgerDates.startOfMonth(.now)
            }
        }
        .confirmationDialog("Удалить расход?", isPresented: $showsDelete, titleVisibility: .visible, presenting: pendingDelete) { item in
            Button("Удалить", role: .destructive) {
                ledger.remove(item.id)
            }
            Button("Отмена", role: .cancel) {}
        } message: { item in
            Text(item.title + " · " + Money.format(item.kopecks))
        }
        .tint(LedgerStyle.accent)
    }

    private var header: some View {
        HStack(spacing: 10) {
            Image(systemName: "list.bullet.rectangle.portrait")
                .font(.title2.weight(.semibold))
                .foregroundStyle(LedgerStyle.accent)
                .accessibilityHidden(true)
            Text("Чеки")
                .font(.largeTitle.weight(.bold))
                .accessibilityAddTraits(.isHeader)
        }
    }

    private var addButton: some View {
        Button {
            showsForm = true
        } label: {
            Label("Новый расход", systemImage: "plus")
                .font(.headline)
                .frame(maxWidth: .infinity, minHeight: 52)
                .padding(.horizontal, 12)
                .foregroundStyle(LedgerStyle.onAccent)
                .background(LedgerStyle.accent, in: .rect(cornerRadius: 16))
        }
        .buttonStyle(.plain)
        .padding(.horizontal, 22)
        .padding(.vertical, 10)
        .frame(maxWidth: 580)
        .frame(maxWidth: .infinity)
        .background(LedgerStyle.canvas)
    }

    private func summary(total: Int) -> some View {
        VStack(alignment: .leading, spacing: 5) {
            HStack(spacing: 4) {
                Text(LedgerDates.monthLabel(month))
                    .font(.headline)
                    .foregroundStyle(LedgerStyle.ink)
                    .accessibilityAddTraits(.isHeader)
                Spacer(minLength: 4)
                monthButton(-1, title: "Предыдущий месяц", symbol: "chevron.left")
                monthButton(1, title: "Следующий месяц", symbol: "chevron.right")
                    .disabled(month >= LedgerDates.startOfMonth(.now))
            }
            Text("Расходы за месяц")
                .font(.subheadline)
                .foregroundStyle(LedgerStyle.muted)
            Text(Money.format(total))
                .font(.system(.largeTitle, design: .monospaced, weight: .semibold))
                .minimumScaleFactor(0.65)
                .lineLimit(1)
                .accessibilityIdentifier("monthTotal")
        }
        .padding(16)
        .background(LedgerStyle.hero, in: .rect(cornerRadius: 22))
    }

    private func monthButton(_ delta: Int, title: String, symbol: String) -> some View {
        Button {
            if let date = LedgerDates.calendar.date(byAdding: .month, value: delta, to: month) {
                month = LedgerDates.startOfMonth(date)
            }
        } label: {
            Image(systemName: symbol)
                .font(.subheadline.weight(.semibold))
                .frame(width: 44, height: 44)
                .contentShape(.rect)
        }
        .buttonStyle(.plain)
        .foregroundStyle(LedgerStyle.accent)
        .opacity(delta == 1 && month >= LedgerDates.startOfMonth(.now) ? 0.4 : 1)
        .accessibilityLabel(title)
    }

    private func breakdown(items: [Expense], total: Int) -> some View {
        let totals = Dictionary(grouping: items, by: \.category)
            .map { category, items in CategoryTotal(category: category, kopecks: items.reduce(0) { $0 + $1.kopecks }) }
            .sorted { ($0.kopecks, $0.category.rawValue) > ($1.kopecks, $1.category.rawValue) }

        return VStack(alignment: .leading, spacing: 13) {
            sectionTitle("По категориям")
            ForEach(totals) { item in
                VStack(spacing: 7) {
                    ViewThatFits(in: .horizontal) {
                        HStack(alignment: .firstTextBaseline) {
                            Text(item.category.title).fixedSize()
                            Spacer()
                            Text(Money.format(item.kopecks)).monospacedDigit().fixedSize()
                        }
                        VStack(alignment: .leading) {
                            Text(item.category.title)
                            Text(Money.format(item.kopecks)).monospacedDigit()
                        }
                        .frame(maxWidth: .infinity, alignment: .leading)
                    }
                    .font(.subheadline.weight(.semibold))
                    ProgressView(value: Double(item.kopecks), total: Double(total))
                        .tint(LedgerStyle.accent)
                        .accessibilityHidden(true)
                }
                .accessibilityElement(children: .combine)
            }
        }
        .padding(16)
        .background(LedgerStyle.card, in: .rect(cornerRadius: 22))
    }

    private func operations(_ items: [Expense]) -> some View {
        let days = Dictionary(grouping: items) { LedgerDates.calendar.startOfDay(for: $0.date) }
            .map { DayExpenses(date: $0.key, items: $0.value) }
            .sorted { $0.date > $1.date }

        return VStack(alignment: .leading, spacing: 14) {
            sectionTitle("Операции")
            ForEach(days) { day in
                VStack(alignment: .leading, spacing: 4) {
                    Text(LedgerDates.dayLabel(day.date))
                        .font(.subheadline.weight(.medium))
                        .foregroundStyle(LedgerStyle.muted)
                        .accessibilityAddTraits(.isHeader)
                    ForEach(day.items) { item in
                        ExpenseRow(expense: item) {
                            pendingDelete = item
                            showsDelete = true
                        }
                    }
                }
            }
        }
    }

    private func sectionTitle(_ title: String) -> some View {
        Text(title)
            .font(.title3.weight(.bold))
            .accessibilityAddTraits(.isHeader)
    }
}
