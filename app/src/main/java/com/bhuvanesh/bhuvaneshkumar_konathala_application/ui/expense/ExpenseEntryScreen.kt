package com.bhuvanesh.bhuvaneshkumar_konathala_application.ui.expense

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.ZoneId
import java.util.Calendar
import java.util.Date
import java.util.Locale

private object AppColors {
    val PrimaryGreen: Color @Composable get() = MaterialTheme.colorScheme.primary
    val DarkText: Color @Composable get() = MaterialTheme.colorScheme.onBackground
    val HintText: Color @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant
    val LightGrayBackground: Color
        @Composable get() = MaterialTheme.colorScheme.surfaceVariant.copy(
            alpha = 0.4f
        )
    val MediumGrayBorder: Color @Composable get() = MaterialTheme.colorScheme.outlineVariant
}

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseEntryScreen(viewModel: ExpenseEntryViewModel = hiltViewModel()) {
    val ui = viewModel.uiState.collectAsStateWithLifecycle()

    var amount by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Food") }
    var selectedPaymentMethod by remember { mutableStateOf("Credit Card") }
    var tags by remember { mutableStateOf("#lunch") }

    // Date
    var selectedDate by remember { mutableStateOf(Calendar.getInstance()) }
    var showDatePicker by remember { mutableStateOf(false) }

    val categories = listOf("Food", "Travel", "Utilities", "Staff", "Work")
    val paymentMethods = listOf("Credit Card", "Cash", "Debit Card", "Bank Transfer", "PayPal")

    val dateFormatter = remember { SimpleDateFormat("EEE, MMM dd, yyyy", Locale.getDefault()) }

    val context = LocalContext.current
    LaunchedEffect(ui.value.errorMessage) {
        if (!ui.value.errorMessage.isNullOrEmpty()) {
            android.widget.Toast.makeText(
                context,
                ui.value.errorMessage,
                android.widget.Toast.LENGTH_SHORT
            ).show()
        }
    }
    LaunchedEffect(ui.value.isSuccess) {
        if (ui.value.isSuccess) {
            amount = ""
            title = ""
            description = ""
            selectedCategory = "Food"
            selectedPaymentMethod = "Credit Card"
            tags = ""
            selectedDate = Calendar.getInstance()
            android.widget.Toast.makeText(
                context,
                "Expense added",
                android.widget.Toast.LENGTH_SHORT
            ).show()
            viewModel.clearStatus()
        }
    }

    if (showDatePicker) {
        val initialMillis = selectedDate.timeInMillis
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val millis = datePickerState.selectedDateMillis ?: System.currentTimeMillis()
                    selectedDate = Calendar.getInstance().apply { time = Date(millis) }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
        ) {
            DatePicker(state = datePickerState)
        }
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Add New Expense",
                    )
                },
            )
        },
        bottomBar = {
            Button(
                onClick = {
                    val amountDouble = amount.toDoubleOrNull() ?: 0.0
                    val epochDay = Instant.ofEpochMilli(selectedDate.timeInMillis)
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate()
                        .toEpochDay()
                    viewModel.submitExpense(
                        title = title,
                        description = description,
                        amount = amountDouble,
                        category = selectedCategory,
                        dateEpochDay = epochDay,
                        notes = tags.ifBlank { null }
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save Expense", color = Color.White, fontSize = 18.sp)
            }
        },
        containerColor = AppColors.LightGrayBackground
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            // Total Spent Today header
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Total Spent Today: $" + String.format("%.2f", ui.value.totalToday),
                style = MaterialTheme.typography.titleMedium,
                color = AppColors.DarkText
            )
            Spacer(Modifier.height(12.dp))
            Spacer(Modifier.height(24.dp))
            Text("Title", style = MaterialTheme.typography.titleSmall, color = AppColors.DarkText)
            Spacer(Modifier.height(8.dp))
            OutlinedInputField(
                value = title,
                onValueChange = { title = it },
                placeholder = "Title",
                singleLine = true
            )
            Spacer(Modifier.height(16.dp))
            Text("Amount", style = MaterialTheme.typography.titleSmall, color = AppColors.DarkText)
            Spacer(Modifier.height(8.dp))
            AmountInputField(amount = amount, onAmountChange = { amount = it })
            Spacer(Modifier.height(16.dp))

            Text(
                "What did you spend on?",
                style = MaterialTheme.typography.titleSmall,
                color = AppColors.DarkText
            )
            Spacer(Modifier.height(8.dp))
            OutlinedInputField(
                value = description,
                onValueChange = { description = it },
                placeholder = "E.g., Staff monthly salary credits",
                modifier = Modifier.height(80.dp),
                singleLine = false
            )
            Spacer(Modifier.height(16.dp))

            Text(
                "Category",
                style = MaterialTheme.typography.titleSmall,
                color = AppColors.DarkText
            )
            Spacer(Modifier.height(8.dp))
            DropdownInputField(
                selectedValue = selectedCategory,
                onValueSelected = { selectedCategory = it },
                options = categories,
                leadingIcon = {
                    Icon(
                        Icons.Default.Category,
                        contentDescription = null,
                        tint = AppColors.HintText
                    )
                }
            )
            Spacer(Modifier.height(16.dp))

            Text(
                "Paid With",
                style = MaterialTheme.typography.titleSmall,
                color = AppColors.DarkText
            )
            Spacer(Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDatePicker = true }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = AppColors.HintText
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = dateFormatter.format(selectedDate.time),
                        style = MaterialTheme.typography.bodyMedium.copy(color = AppColors.DarkText),
                        modifier = Modifier.weight(1f)
                    )
                }
                Divider(
                    color = AppColors.MediumGrayBorder,
                    thickness = 1.dp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                DropdownInputField(
                    selectedValue = selectedPaymentMethod,
                    onValueSelected = { selectedPaymentMethod = it },
                    options = paymentMethods,
                    leadingIcon = {
                        Icon(
                            Icons.Default.CreditCard,
                            contentDescription = null,
                            tint = AppColors.HintText
                        )
                    },
                    showTopDivider = false
                )
            }
            Spacer(Modifier.height(24.dp))

            Text(
                "Additional Options",
                style = MaterialTheme.typography.titleSmall,
                color = AppColors.DarkText
            )
            Spacer(Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
            ) {
//                Row(
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .clickable { /* TODO: attach receipt */ }
//                        .padding(16.dp),
//                    verticalAlignment = Alignment.CenterVertically
//                ) {
//                    Icon(Icons.Default.CameraAlt, contentDescription = null, tint = AppColors.PrimaryGreen)
//                    Spacer(Modifier.width(12.dp))
//                    Text(
//                        text = "Add Photo / Attach Receipt",
//                        style = MaterialTheme.typography.bodyMedium.copy(color = AppColors.PrimaryGreen),
//                        modifier = Modifier.weight(1f)
//                    )
//                    Icon(Icons.Default.AttachFile, contentDescription = null, tint = AppColors.PrimaryGreen)
//                }
                Divider(
                    color = AppColors.MediumGrayBorder,
                    thickness = 1.dp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Label, contentDescription = null, tint = AppColors.HintText)
                    Spacer(Modifier.width(12.dp))
                    BasicTextField(
                        value = tags,
                        onValueChange = { tags = it },
                        textStyle = TextStyle(color = AppColors.DarkText, fontSize = 16.sp),
                        cursorBrush = androidx.compose.ui.graphics.SolidColor(AppColors.PrimaryGreen),
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        decorationBox = { inner ->
                            if (tags.isEmpty()) {
                                Text(
                                    "E.g., #travel, #projectX",
                                    style = MaterialTheme.typography.bodyMedium.copy(color = AppColors.HintText)
                                )
                            }
                            inner()
                        }
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun AmountInputField(amount: String, onAmountChange: (String) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .padding(vertical = 12.dp, horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "$",
                fontSize = 32.sp,
                color = AppColors.DarkText,
                modifier = Modifier.padding(end = 8.dp)
            )
            BasicTextField(
                value = amount,
                onValueChange = { newValue ->
                    if (newValue.matches(Regex("^\\d*\\.?\\d*"))
                            .not()
                    ) else onAmountChange(newValue)
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = TextStyle(color = AppColors.DarkText, fontSize = 32.sp),
                cursorBrush = androidx.compose.ui.graphics.SolidColor(AppColors.PrimaryGreen),
                singleLine = true,
                modifier = Modifier.weight(1f),
                decorationBox = { inner ->
                    if (amount.isEmpty()) {
                        Text(text = "0.00", fontSize = 32.sp, color = AppColors.HintText)
                    }
                    inner()
                }
            )
        }
    }
}

@Composable
private fun OutlinedInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = TextStyle(color = AppColors.DarkText, fontSize = 16.sp),
            cursorBrush = androidx.compose.ui.graphics.SolidColor(AppColors.PrimaryGreen),
            singleLine = singleLine,
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { inner ->
                if (value.isEmpty()) {
                    Text(
                        placeholder,
                        style = MaterialTheme.typography.bodyMedium.copy(color = AppColors.HintText)
                    )
                }
                inner()
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DropdownInputField(
    selectedValue: String,
    onValueSelected: (String) -> Unit,
    options: List<String>,
    modifier: Modifier = Modifier,
    leadingIcon: @Composable (() -> Unit)? = null,
    showTopDivider: Boolean = true
) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
    ) {
        if (showTopDivider) {
            Divider(color = AppColors.MediumGrayBorder, thickness = 1.dp)
        }
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
                    .clickable { expanded = true }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                leadingIcon?.invoke()
                if (leadingIcon != null) Spacer(Modifier.width(12.dp))
                Text(
                    text = selectedValue,
                    style = MaterialTheme.typography.bodyMedium.copy(color = AppColors.DarkText),
                    modifier = Modifier.weight(1f)
                )
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            onValueSelected(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

