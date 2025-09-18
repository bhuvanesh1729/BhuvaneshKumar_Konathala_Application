package com.bhuvanesh.bhuvaneshkumar_konathala_application.ui.expense

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bhuvanesh.bhuvaneshkumar_konathala_application.domain.model.Expense
import com.bhuvanesh.bhuvaneshkumar_konathala_application.domain.usecase.GetExpensesForDateUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import java.time.LocalDate

/**
 * ViewModel backing the Expense List screen.
 *
 * Responsibilities:
 * - Expose [ExpenseListUiState] containing the selected date and items.
 * - React to date changes via [load] and collect the Flow from [GetExpensesForDateUseCase].
 */
data class ExpenseListUiState(
    val dateEpochDay: Long = 0,
    val items: List<Expense> = emptyList()
)

@HiltViewModel
class ExpenseListViewModel @Inject constructor(
    private val getExpensesForDate: GetExpensesForDateUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(ExpenseListUiState())
    val uiState = _uiState.asStateFlow()
    init {
        load()
    }
    /**
     * Loads expenses for [epochDay] and updates [uiState] reactively.
     * If the date is unchanged and we already have items, it no-ops to avoid re-subscription.
     */
   
    fun load(epochDay: Long =  LocalDate.now().toEpochDay()) {
        if (epochDay == _uiState.value.dateEpochDay && _uiState.value.items.isNotEmpty()) return
        _uiState.value = _uiState.value.copy(dateEpochDay = epochDay)
        getExpensesForDate(epochDay)
            .onEach { list -> _uiState.value = _uiState.value.copy(items = list) }
            .launchIn(viewModelScope)
    }
}


