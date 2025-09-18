package com.bhuvanesh.bhuvaneshkumar_konathala_application.ui.report

import androidx.compose.runtime.collectAsState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bhuvanesh.bhuvaneshkumar_konathala_application.domain.model.Report
import com.bhuvanesh.bhuvaneshkumar_konathala_application.domain.usecase.GenerateReportUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * ViewModel for the Reports screen.
 * - Produces [ExpenseReportUiState] by invoking [GenerateReportUseCase] and collecting its Flow.
 * - On init, it loads the last 7 days (today - 6 .. today) to populate charts.
 */
data class ExpenseReportUiState(
    val isLoading: Boolean = false,
    val report: Report? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class ExpenseReportViewModel @Inject constructor(
    private val generateReport: GenerateReportUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(ExpenseReportUiState())
    val uiState: StateFlow<ExpenseReportUiState> = _uiState

    fun loadReport(startEpochDay: Long, endEpochDay: Long) {
        viewModelScope.launch {
            _uiState.value = ExpenseReportUiState(isLoading = true)
            try {
                generateReport(startEpochDay, endEpochDay).collectLatest { report ->
                    _uiState.value = ExpenseReportUiState(isLoading = false, report = report)
                }
            } catch (e: Exception) {
                _uiState.value = ExpenseReportUiState(isLoading = false, errorMessage = e.message)
            }
        }
    }

    init {
        val end = LocalDate.now().toEpochDay()
        val start = end - 6
        loadReport(start, end)
    }
}


