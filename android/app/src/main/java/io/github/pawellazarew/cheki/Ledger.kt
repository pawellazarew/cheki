package io.github.pawellazarew.cheki

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

private val russian = Locale.forLanguageTag("ru-RU")
private val monthFormat = DateTimeFormatter.ofPattern("LLLL yyyy", russian)
private val dayFormat = DateTimeFormatter.ofPattern("d MMMM, EEEE", russian)
private val inputPattern = Regex("""(?:[0-9]{1,9}|[0-9]{1,3}(?:[ \u00A0\u202F][0-9]{3}){1,2})(?:[,.][0-9]{1,2})?""")
private val numberSeparators = setOf(' ', '\u00A0', '\u202F')

enum class Category(val key: String, val title: String) {
    Groceries("groceries", "Продукты"),
    Transport("transport", "Транспорт"),
    Cafe("cafe", "Кафе"),
    Home("home", "Дом"),
    Other("other", "Другое");

    companion object {
        fun fromKey(key: String) = entries.first { it.key == key }
    }
}

data class Expense(
    val id: String,
    val kopecks: Long,
    val category: Category,
    val note: String,
    val date: LocalDate
) {
    val title: String get() = note.ifBlank { category.title }
}

fun YearMonth.label(): String = format(monthFormat).replaceFirstChar { it.titlecase(russian) }
fun LocalDate.label(): String = format(dayFormat)

fun parseAmount(draft: String): Long? {
    val value = draft.trim()
    if (!inputPattern.matches(value)) return null

    val parts = value.filterNot { it in numberSeparators }.split(',', '.')
    val rubles = parts.first().toLong()
    val cents = parts.getOrNull(1)?.padEnd(2, '0')?.toInt() ?: 0
    return (rubles * 100 + cents).takeIf { it > 0 }
}

fun formatAmount(kopecks: Long): String {
    val rubles = NumberFormat.getIntegerInstance(russian).format(kopecks / 100)
    val cents = kopecks % 100
    val decimals = if (cents == 0L) "" else "," + cents.toString().padStart(2, '0')
    return rubles + decimals + "\u00A0₽"
}

class Ledger(context: Context) {
    private val appContext = context.applicationContext
    private val preferences = appContext.getSharedPreferences("cheki", Context.MODE_PRIVATE)

    fun load(): List<Expense> {
        val stored = preferences.getString("expenses.v1", null)
        if (stored != null) {
            return runCatching { decode(stored, ::storedDate) }.getOrDefault(emptyList())
        }

        val today = LocalDate.now()
        val firstOfMonth = today.withDayOfMonth(1)
        val example = runCatching {
            val text = appContext.assets.open("example-expenses.json").bufferedReader().use { it.readText() }
            decode(text) { row ->
                today.minusDays(row.getLong("daysAgo")).coerceAtLeast(firstOfMonth)
            }
        }.getOrDefault(emptyList())
        save(example)
        return example
    }

    fun add(items: List<Expense>, kopecks: Long, category: Category, note: String): List<Expense> {
        val newItem = Expense(UUID.randomUUID().toString(), kopecks, category, note, LocalDate.now())
        return (listOf(newItem) + items).also(::save)
    }

    fun remove(items: List<Expense>, id: String): List<Expense> {
        return items.filterNot { it.id == id }.also(::save)
    }

    private fun save(items: List<Expense>) {
        val rows = JSONArray()
        items.forEach { item ->
            rows.put(
                JSONObject()
                    .put("id", item.id)
                    .put("kopecks", item.kopecks)
                    .put("category", item.category.key)
                    .put("note", item.note)
                    .put("date", item.date.toString())
            )
        }
        preferences.edit().putString("expenses.v1", rows.toString()).apply()
    }

    private fun storedDate(row: JSONObject): LocalDate = LocalDate.parse(row.getString("date"))

    private fun decode(json: String, dateOf: (JSONObject) -> LocalDate): List<Expense> {
        val values = JSONArray(json)
        return List(values.length()) { index ->
            val row = values.getJSONObject(index)
            Expense(
                id = row.getString("id"),
                kopecks = row.getLong("kopecks"),
                category = Category.fromKey(row.getString("category")),
                note = row.getString("note"),
                date = dateOf(row)
            )
        }
    }
}
