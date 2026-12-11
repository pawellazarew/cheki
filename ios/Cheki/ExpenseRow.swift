import SwiftUI

struct ExpenseRow: View {
    let expense: Expense
    let remove: () -> Void

    var body: some View {
        HStack(spacing: 10) {
            Image(systemName: expense.category.symbol)
                .foregroundStyle(LedgerStyle.accent)
                .frame(width: 40, height: 40)
                .background(LedgerStyle.hero, in: .rect(cornerRadius: 12))
                .accessibilityHidden(true)

            ViewThatFits(in: .horizontal) {
                HStack(alignment: .firstTextBaseline) {
                    Text(expense.title).lineLimit(2)
                    Spacer(minLength: 6)
                    expenseAmount.fixedSize()
                }
                VStack(alignment: .leading, spacing: 4) {
                    Text(expense.title)
                    expenseAmount
                }
                .frame(maxWidth: .infinity, alignment: .leading)
            }
            .font(.subheadline.weight(.semibold))
            .accessibilityElement(children: .combine)

            Menu {
                Button("Удалить расход", systemImage: "trash", role: .destructive, action: remove)
            } label: {
                Image(systemName: "ellipsis")
                    .font(.headline)
                    .foregroundStyle(LedgerStyle.muted)
                    .frame(width: 44, height: 44)
                    .contentShape(.rect)
            }
            .accessibilityLabel("Действия: " + expense.title)
        }
        .padding(.leading, 9)
        .background(LedgerStyle.card, in: .rect(cornerRadius: 14))
    }

    private var expenseAmount: some View {
        Text("−" + Money.format(expense.kopecks))
            .monospacedDigit()
    }
}
