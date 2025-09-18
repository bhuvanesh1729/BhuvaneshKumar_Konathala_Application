package com.bhuvanesh.bhuvaneshkumar_konathala_application.ui.expense


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bhuvanesh.bhuvaneshkumar_konathala_application.domain.model.Expense
import com.bhuvanesh.bhuvaneshkumar_konathala_application.domain.usecase.AddExpenseUseCase
import com.bhuvanesh.bhuvaneshkumar_konathala_application.domain.usecase.GetExpensesForDateUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.time.LocalDate


/**
 * ViewModel for the expense entry screen.
 * - Submits new expenses via [AddExpenseUseCase].
 * - Exposes reactive [ExpenseEntryUiState] including live total spent today via [GetExpensesForDateUseCase].
 */
data class ExpenseEntryUiState(
    val isSubmitting: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null,
    val totalToday: Double = 0.0
)

@HiltViewModel
class ExpenseEntryViewModel @Inject constructor(
    private val addExpense: AddExpenseUseCase,
    private val getExpensesForDate: GetExpensesForDateUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(ExpenseEntryUiState())
    val uiState: StateFlow<ExpenseEntryUiState> = _uiState

    init {
        val today = LocalDate.now().toEpochDay()
        getExpensesForDate(today)
            .onEach { list ->
                val sum = list.sumOf { it.amount }
                _uiState.value = _uiState.value.copy(totalToday = sum)
            }
            .launchIn(viewModelScope)
    }

    fun submitExpense(
        title: String,
        description: String,
        amount: Double,
        category: String,
        dateEpochDay: Long,
        notes: String?
    ) {
        viewModelScope.launch {
            _uiState.value = ExpenseEntryUiState(isSubmitting = true)
            runCatching {
                addExpense(
                    Expense(
                        title = title,
                        description = description,
                        amount = amount,
                        category = category,
                        dateEpochDay = dateEpochDay,
                        notes = notes
                    )
                )
            }.onSuccess {
                getExpensesForDate(LocalDate.now().toEpochDay())
                    .onEach { list ->
                        val sum = list.sumOf { it.amount }
                        _uiState.value = _uiState.value.copy(totalToday = sum, isSubmitting = false, isSuccess = true, errorMessage = "")
                    }
                    .launchIn(viewModelScope)
            }.onFailure { e ->
                getExpensesForDate(LocalDate.now().toEpochDay())
                    .onEach { list ->
                        val sum = list.sumOf { it.amount }
                        _uiState.value = uiState.value.copy(isSubmitting = false, errorMessage = e.message, isSuccess = false, totalToday = sum)
                    }
                    .launchIn(viewModelScope)
            }
        }
    }

    fun clearStatus() {
        _uiState.value = _uiState.value.copy(totalToday = _uiState.value.totalToday)
    }
}


