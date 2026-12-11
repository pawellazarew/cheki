import SwiftUI

struct ExpenseForm: View {
    @Environment(\.dismiss) private var dismiss
    @State private var amount = ""
    @State private var note = ""
    @State private var category = ExpenseCategory.groceries
    var onSave: (Int, ExpenseCategory, String) -> Void

    private var parsedAmount: Int? { Money.parse(amount) }
    private var showsError: Bool { !amount.isEmpty && parsedAmount == nil }

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 20) {
                    VStack(alignment: .leading, spacing: 9) {
                        Text("Сумма")
                            .font(.headline)
                            .accessibilityAddTraits(.isHeader)
                        HStack(spacing: 8) {
                            TextField("0,00", text: $amount)
                                .keyboardType(.decimalPad)
                                .font(.system(.title, design: .monospaced, weight: .semibold))
                                .accessibilityLabel("Сумма")
                            Text("₽")
                                .font(.title2.weight(.semibold))
                                .foregroundStyle(LedgerStyle.accent)
                                .accessibilityHidden(true)
                        }
                        .padding(15)
                        .background(LedgerStyle.hero, in: .rect(cornerRadius: 16))
                        if showsError {
                            Text("Укажите сумму больше нуля. До двух знаков после запятой.")
                                .font(.footnote)
                                .foregroundStyle(.red)
                        }
                    }

                    VStack(alignment: .leading, spacing: 8) {
                        Text("Категория")
                            .font(.headline)
                            .accessibilityAddTraits(.isHeader)
                        Picker("Категория", selection: $category) {
                            ForEach(ExpenseCategory.allCases) { choice in
                                Label(choice.title, systemImage: choice.symbol).tag(choice)
                            }
                        }
                        .pickerStyle(.menu)
                        .frame(minHeight: 44)
                    }

                    VStack(alignment: .leading, spacing: 8) {
                        Text("Заметка")
                            .font(.headline)
                            .accessibilityAddTraits(.isHeader)
                        TextField("Необязательно", text: $note, axis: .vertical)
                            .lineLimit(2...3)
                            .padding(14)
                            .background(LedgerStyle.card, in: .rect(cornerRadius: 16))
                            .accessibilityLabel("Заметка")
                    }
                }
                .padding(22)
            }
            .scrollDismissesKeyboard(.interactively)
            .background(LedgerStyle.canvas.ignoresSafeArea())
            .foregroundStyle(LedgerStyle.ink)
            .navigationTitle("Новый расход")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Отмена") { dismiss() }
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button("Сохранить") {
                        guard let value = parsedAmount else { return }
                        onSave(value, category, note.trimmingCharacters(in: .whitespacesAndNewlines))
                        dismiss()
                    }
                    .fontWeight(.semibold)
                    .disabled(parsedAmount == nil)
                }
            }
        }
        .tint(LedgerStyle.accent)
    }
}
