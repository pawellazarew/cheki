package io.github.pawellazarew.cheki

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseForm(onBack: () -> Unit, onSave: (Long, Category, String) -> Unit) {
    var amount by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf(Category.Groceries) }
    var choosingCategory by rememberSaveable { mutableStateOf(false) }
    val parsed = parseAmount(amount)
    val showsError = amount.isNotEmpty() && parsed == null
    val colors = MaterialTheme.colorScheme

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        modifier = Modifier.imePadding(),
        containerColor = colors.background,
        topBar = {
            TopAppBar(
                title = { Text("Новый расход") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.background)
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Сумма") },
                placeholder = { Text("0,00") },
                suffix = { Text("₽") },
                isError = showsError,
                supportingText = if (showsError) {
                    { Text("Укажите сумму больше нуля. До двух знаков после запятой.") }
                } else null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )

            ExposedDropdownMenuBox(expanded = choosingCategory, onExpandedChange = { choosingCategory = it }) {
                OutlinedTextField(
                    value = category.title,
                    onValueChange = {},
                    modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable),
                    readOnly = true,
                    label = { Text("Категория") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = choosingCategory) }
                )
                ExposedDropdownMenu(expanded = choosingCategory, onDismissRequest = { choosingCategory = false }) {
                    Category.entries.forEach { option ->
                        DropdownMenuItem(text = { Text(option.title) }, onClick = {
                            category = option
                            choosingCategory = false
                        })
                    }
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Заметка") },
                placeholder = { Text("Необязательно") },
                minLines = 2,
                maxLines = 3
            )
            Button(
                onClick = { parsed?.let { onSave(it, category, note.trim()) } },
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                shape = RoundedCornerShape(16.dp),
                enabled = parsed != null
            ) {
                Text("Сохранить", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
