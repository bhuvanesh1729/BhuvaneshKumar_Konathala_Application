package com.bhuvanesh.bhuvaneshkumar_konathala_application.domain.repository

import com.bhuvanesh.bhuvaneshkumar_konathala_application.domain.model.Expense
import kotlinx.coroutines.flow.Flow

interface ExpenseRepository {
    suspend fun addExpense(expense: Expense): Long
    fun getExpensesForDate(epochDay: Long): Flow<List<Expense>>
    fun getExpensesBetween(startInclusive: Long, endInclusive: Long): Flow<List<Expense>>
}


