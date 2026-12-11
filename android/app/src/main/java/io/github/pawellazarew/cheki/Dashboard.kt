package io.github.pawellazarew.cheki

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.YearMonth

@Composable
fun Dashboard(
    month: YearMonth,
    items: List<Expense>,
    onChangeMonth: (Long) -> Unit,
    onAdd: () -> Unit,
    onDelete: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val total = items.sumOf { it.kopecks }
    var pendingDeleteId by rememberSaveable { mutableStateOf<String?>(null) }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = colors.background,
        bottomBar = {
            Box(
                Modifier.fillMaxWidth()
                    .background(colors.background)
                    .navigationBarsPadding()
                    .padding(horizontal = 22.dp, vertical = 10.dp)
            ) {
                Button(
                    onClick = onAdd,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Новый расход", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 14.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Filled.List, contentDescription = null, tint = colors.primary, modifier = Modifier.size(29.dp))
                    Text(
                        "Чеки",
                        modifier = Modifier.semantics { heading() },
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            item { MonthSummary(month, total, onChangeMonth) }
            if (items.isEmpty()) {
                item {
                    Column(
                        Modifier.fillMaxWidth().padding(vertical = 34.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.List, contentDescription = null, modifier = Modifier.size(34.dp), tint = colors.primary)
                        Text("За этот месяц расходов нет", textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold)
                        Text(
                            "Добавьте расход, чтобы он появился в списке.",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = colors.onSurfaceVariant
                        )
                    }
                }
            } else {
                item { Breakdown(items, total) }
                item { SectionTitle("Операции") }
                items.groupBy { it.date }.toSortedMap(reverseOrder()).forEach { (day, rows) ->
                    item(key = day.toString()) {
                        Text(
                            day.label(),
                            modifier = Modifier.semantics { heading() },
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.onSurfaceVariant
                        )
                    }
                    items(rows, key = { it.id }) { expense ->
                        ExpenseRow(expense) { pendingDeleteId = expense.id }
                    }
                }
            }
        }
    }

    val pending = items.firstOrNull { it.id == pendingDeleteId }
    if (pending != null) {
        AlertDialog(
            onDismissRequest = { pendingDeleteId = null },
            title = { Text("Удалить расход?") },
            text = { Text(pending.title + " · " + formatAmount(pending.kopecks)) },
            confirmButton = {
                TextButton(onClick = {
                    onDelete(pending.id)
                    pendingDeleteId = null
                }) {
                    Text("Удалить", color = colors.error)
                }
            },
            dismissButton = { TextButton(onClick = { pendingDeleteId = null }) { Text("Отмена") } }
        )
    }
}

@Composable
private fun MonthSummary(month: YearMonth, total: Long, onChangeMonth: (Long) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val amount = formatAmount(total)
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(colors.primaryContainer).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                month.label(),
                Modifier.weight(1f).semantics { heading() },
                style = MaterialTheme.typography.titleMedium,
                color = colors.onPrimaryContainer
            )
            IconButton(onClick = { onChangeMonth(-1) }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Предыдущий месяц", tint = colors.primary)
            }
            val enabled = month < YearMonth.now()
            IconButton(onClick = { onChangeMonth(1) }, enabled = enabled) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Следующий месяц",
                    tint = if (enabled) colors.primary else colors.onSurfaceVariant.copy(alpha = 0.45f)
                )
            }
        }
        Text("Расходы за месяц", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        Text(
            amount,
            fontFamily = FontFamily.Monospace,
            fontSize = if (amount.length > 12) 30.sp else 38.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.onPrimaryContainer
        )
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        title,
        modifier = Modifier.semantics { heading() },
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold
    )
}

@Composable
private fun Breakdown(items: List<Expense>, total: Long) {
    val colors = MaterialTheme.colorScheme
    val categories = items.groupBy { it.category }
        .mapValues { (_, rows) -> rows.sumOf { it.kopecks } }
        .entries.sortedWith(compareByDescending<Map.Entry<Category, Long>> { it.value }.thenByDescending { it.key.key })
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(colors.surface).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionTitle("По категориям")
        for ((category, amount) in categories) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (LocalDensity.current.fontScale >= 1.5f) {
                    Text(category.title, style = MaterialTheme.typography.labelLarge)
                    Text(formatAmount(amount), style = MaterialTheme.typography.labelLarge)
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(category.title, Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
                        Text(formatAmount(amount), style = MaterialTheme.typography.labelLarge)
                    }
                }
                LinearProgressIndicator(
                    progress = { amount.toFloat() / total.toFloat() },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                    trackColor = colors.surfaceVariant,
                    gapSize = 0.dp,
                    drawStopIndicator = {}
                )
            }
        }
    }
}

@Composable
private fun ExpenseRow(expense: Expense, onDelete: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    var showsMenu by remember { mutableStateOf(false) }
    val icon: ImageVector = when (expense.category) {
        Category.Groceries -> Icons.Filled.ShoppingCart
        Category.Transport -> Icons.Filled.Place
        Category.Cafe -> Icons.Filled.FavoriteBorder
        Category.Home -> Icons.Filled.Home
        Category.Other -> Icons.Filled.List
    }
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(colors.surface).padding(start = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(colors.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
        }
        if (LocalDensity.current.fontScale >= 1.5f) {
            Column(Modifier.weight(1f).padding(vertical = 7.dp)) {
                Text(expense.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Text("−" + formatAmount(expense.kopecks), style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            Text(
                expense.title,
                Modifier.weight(1f).padding(vertical = 7.dp),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text("−" + formatAmount(expense.kopecks), style = MaterialTheme.typography.bodyMedium)
        }
        Box {
            IconButton(onClick = { showsMenu = true }) {
                Icon(Icons.Filled.MoreVert, contentDescription = "Действия: " + expense.title, tint = colors.onSurfaceVariant)
            }
            DropdownMenu(expanded = showsMenu, onDismissRequest = { showsMenu = false }) {
                DropdownMenuItem(text = { Text("Удалить расход") }, onClick = {
                    showsMenu = false
                    onDelete()
                })
            }
        }
    }
}
