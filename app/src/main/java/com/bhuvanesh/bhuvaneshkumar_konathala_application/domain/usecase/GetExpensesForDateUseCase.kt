package com.bhuvanesh.bhuvaneshkumar_konathala_application.domain.usecase

import com.bhuvanesh.bhuvaneshkumar_konathala_application.domain.model.Expense
import com.bhuvanesh.bhuvaneshkumar_konathala_application.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Returns a reactive [Flow] of expenses for a given [epochDay].
 * The Flow emits whenever the underlying Room table changes for that day.
 */
class GetExpensesForDateUseCase @Inject constructor(
    private val repository: ExpenseRepository
) {
    operator fun invoke(epochDay: Long): Flow<List<Expense>> = repository.getExpensesForDate(epochDay)
}


