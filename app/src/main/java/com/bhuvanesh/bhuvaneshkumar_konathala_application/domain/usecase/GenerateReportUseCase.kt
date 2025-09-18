package com.bhuvanesh.bhuvaneshkumar_konathala_application.domain.usecase

import com.bhuvanesh.bhuvaneshkumar_konathala_application.domain.model.Report
import com.bhuvanesh.bhuvaneshkumar_konathala_application.domain.model.CategoryTotal
import com.bhuvanesh.bhuvaneshkumar_konathala_application.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Creates a [Report] for a given date range by aggregating raw expenses:
 * - Groups by day and sums to produce `dailyTotals`.
 * - Groups by category and sums to produce `totalsByCategory`, sorted desc by amount.
 * - Computes `grandTotal` as the sum of all amounts.
 */
class GenerateReportUseCase @Inject constructor(
    private val repository: ExpenseRepository
) {
    suspend operator fun invoke(startEpochDay: Long, endEpochDay: Long): Flow<Report> {
        return repository.getExpensesBetween(startEpochDay, endEpochDay).map { expenses ->
            val dailyTotals: Map<Long, Double> = expenses.groupBy { it.dateEpochDay }
                .mapValues { (_, list) -> list.sumOf { it.amount } }
            val totalsByCategory: List<CategoryTotal> = expenses.groupBy { it.category }
                .map { (cat, list) -> CategoryTotal(cat, list.sumOf { it.amount }) }
                .sortedByDescending { it.totalAmount }
            val grandTotal = expenses.sumOf { it.amount }
            Report(
                dailyTotals = dailyTotals,
                totalsByCategory = totalsByCategory,
                grandTotal = grandTotal
            )
        }
    }
}


