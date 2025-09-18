package com.bhuvanesh.bhuvaneshkumar_konathala_application.ui.expense

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.LocalGroceryStore
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.bhuvanesh.bhuvaneshkumar_konathala_application.domain.model.Expense
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseListScreen(epochDay: Long, viewModel: ExpenseListViewModel = hiltViewModel(), onAddClick: () -> Unit = {}) {
    val ui = viewModel.uiState.collectAsState()

    LaunchedEffect(epochDay) { viewModel.load(epochDay) }

    val date = LocalDate.ofEpochDay(ui.value.dateEpochDay)
    val formatter = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy")
    val total = ui.value.items.sumOf { it.amount }
    var showDatePicker by remember { mutableStateOf(false) }
    val initialMillis = date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
    var sortExpanded by remember { mutableStateOf(false) }
    var sortMode by remember { mutableStateOf(SortMode.TIME_DESC) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Expenses") },

                actions = {
                    IconButton(onClick = { showDatePicker = true }) { Icon(Icons.Default.CalendarMonth, contentDescription = "Pick date") }
                    Box {
                        IconButton(onClick = { sortExpanded = true }) { Icon(Icons.Default.Sort, contentDescription = "Sort") }
                        DropdownMenu(expanded = sortExpanded, onDismissRequest = { sortExpanded = false }) {
                            DropdownMenuItem(text = { Text("Sort by Time") }, onClick = {
                                sortMode = SortMode.TIME_DESC
                                sortExpanded = false
                            })
                            DropdownMenuItem(text = { Text("Sort by Category") }, onClick = {
                                sortMode = SortMode.CATEGORY_ASC
                                sortExpanded = false
                            })
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
    ) { padding ->
        if (showDatePicker) {
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    androidx.compose.material3.TextButton(onClick = {
                        val millis = datePickerState.selectedDateMillis ?: initialMillis
                        val selectedEpochDay = java.time.Instant.ofEpochMilli(millis)
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate()
                            .toEpochDay()
                        viewModel.load(selectedEpochDay)
                        showDatePicker = false
                    }) { Text("OK") }
                },
                dismissButton = { androidx.compose.material3.TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
            ) { DatePicker(state = datePickerState) }
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            SummaryHeader(dateText = formatter.format(date), total = total)
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                // Simple grouping by dateEpochDay
                val grouped = ui.value.items.groupBy { it.dateEpochDay }.toSortedMap(compareByDescending { it })
                grouped.forEach { (day, list) ->
                    item(key = "header-$day") {
                        DateHeader(epochDay = day)
                    }
                    val sortedList = when (sortMode) {
                        SortMode.TIME_DESC -> list.sortedByDescending { it.id }
                        SortMode.CATEGORY_ASC -> list.sortedBy { it.category.lowercase() }
                    }
                    items(sortedList, key = { it.id }) { expense ->
                        ExpenseRow(expense)
                    }
                }
                if (ui.value.items.isEmpty()) {
                    item { EmptyState() }
                }
            }
        }
    }
}

@Composable
private fun SummaryHeader(dateText: String, total: Double) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = dateText, style = MaterialTheme.typography.bodyLarge)
        Text(text = "Total: $" + String.format("%.2f", total), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun DateHeader(epochDay: Long) {
    val date = LocalDate.ofEpochDay(epochDay)
    val formatter = DateTimeFormatter.ofPattern("MMM d, yyyy")
    Text(
        text = formatter.format(date),
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun ExpenseRow(expense: Expense) {
    Card(
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val (icon, color) = categoryIconAndColor(expense.category)
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = expense.category, tint = color)
            }
            Spacer(Modifier.size(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(expense.title, style = MaterialTheme.typography.bodyLarge)
                val date = LocalDate.ofEpochDay(expense.dateEpochDay)
                val formatted = date.format(DateTimeFormatter.ofPattern("MMM d"))
                Text("${expense.category} • $formatted", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("$" + String.format("%.2f", expense.amount), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                if (!expense.notes.isNullOrBlank()) {
                    Icon(Icons.Default.ReceiptLong, contentDescription = "Receipt", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun EmptyState() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("No expenses yet")
        Spacer(Modifier.height(8.dp))
        Text("Tap + to add your first expense", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun categoryIconAndColor(category: String): Pair<ImageVector, Color> = when (category.lowercase()) {
    "food" -> Icons.Default.Fastfood to Color(0xFF4CAF50)
    "travel" -> Icons.Default.TwoWheeler to Color(0xFFFF5722)
    "utilities" -> Icons.Default.ElectricBolt to Color(0xFFFFC107)
    "staff" -> Icons.Default.Fastfood to Color(0xFFBA68C8)
    "work" -> Icons.Default.Fastfood to Color(0xFF4DB6AC)
    else -> Icons.Default.Fastfood to MaterialTheme.colorScheme.primary
}

enum class SortMode { TIME_DESC, CATEGORY_ASC }

