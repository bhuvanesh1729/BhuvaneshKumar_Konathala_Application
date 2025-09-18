package com.bhuvanesh.bhuvaneshkumar_konathala_application.domain.usecase

import com.bhuvanesh.bhuvaneshkumar_konathala_application.domain.model.Expense
import com.bhuvanesh.bhuvaneshkumar_konathala_application.domain.repository.ExpenseRepository
import javax.inject.Inject

/**
 * Use case that validates and persists a new [Expense].
 * Throws [IllegalArgumentException] when amount is negative or title is blank.
 */
class AddExpenseUseCase @Inject constructor(
    private val repository: ExpenseRepository
) {
    suspend operator fun invoke(expense: Expense): Long {
        require(expense.amount >= 0) { "Amount must be non-negative" }
        require(expense.title.isNotBlank()) { "Title must not be blank" }
        return repository.addExpense(expense)
    }
}


