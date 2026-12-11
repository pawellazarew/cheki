package io.github.pawellazarew.cheki

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import java.time.YearMonth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val ledger = Ledger(this)
        val initialItems = ledger.load()
        setContent {
            ChekiTheme {
                Cheki(ledger, initialItems)
            }
        }
    }
}

@Composable
private fun Cheki(ledger: Ledger, initialItems: List<Expense>) {
    var items by remember { mutableStateOf(initialItems) }
    var monthKey by rememberSaveable { mutableStateOf(YearMonth.now().toString()) }
    var adding by rememberSaveable { mutableStateOf(false) }
    val month = YearMonth.parse(monthKey)

    BackHandler(enabled = adding) { adding = false }

    if (adding) {
        ExpenseForm(
            onBack = { adding = false },
            onSave = { kopecks, category, note ->
                items = ledger.add(items, kopecks, category, note)
                monthKey = YearMonth.now().toString()
                adding = false
            }
        )
    } else {
        Dashboard(
            month = month,
            items = items.filter { YearMonth.from(it.date) == month },
            onChangeMonth = { monthKey = month.plusMonths(it).toString() },
            onAdd = { adding = true },
            onDelete = { items = ledger.remove(items, it) }
        )
    }
}

@Composable
private fun ChekiTheme(content: @Composable () -> Unit) {
    val light = lightColorScheme(
        background = Color(0xFFF5F5EF),
        surface = Color.White,
        onSurface = Color(0xFF18251E),
        onBackground = Color(0xFF18251E),
        onSurfaceVariant = Color(0xFF526158),
        primary = Color(0xFF23684D),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFE5EEE2),
        onPrimaryContainer = Color(0xFF18251E),
        surfaceVariant = Color(0xFFE8EFE8),
        outline = Color(0xFF6D8574),
        outlineVariant = Color(0xFFD6E0D7)
    )
    val dark = darkColorScheme(
        background = Color(0xFF141C18),
        surface = Color(0xFF1D2922),
        onSurface = Color(0xFFE9F1E9),
        onBackground = Color(0xFFE9F1E9),
        onSurfaceVariant = Color(0xFFB1C4B7),
        primary = Color(0xFFA7E6BC),
        onPrimary = Color(0xFF142A1C),
        primaryContainer = Color(0xFF283B2F),
        onPrimaryContainer = Color(0xFFE9F1E9),
        surfaceVariant = Color(0xFF34483B),
        outline = Color(0xFF91AE9B),
        outlineVariant = Color(0xFF42594A)
    )
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) dark else light, content = content)
}
