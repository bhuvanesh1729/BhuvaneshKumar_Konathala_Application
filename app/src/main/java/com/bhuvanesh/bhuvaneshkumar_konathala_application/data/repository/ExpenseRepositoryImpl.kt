package com.bhuvanesh.bhuvaneshkumar_konathala_application.data.repository

import android.util.Log
import com.bhuvanesh.bhuvaneshkumar_konathala_application.data.local.ExpenseDao
import com.bhuvanesh.bhuvaneshkumar_konathala_application.data.mapper.toDomain
import com.bhuvanesh.bhuvaneshkumar_konathala_application.data.mapper.toEntity
import com.bhuvanesh.bhuvaneshkumar_konathala_application.data.seed.DataSeeder
import com.bhuvanesh.bhuvaneshkumar_konathala_application.domain.model.Expense
import com.bhuvanesh.bhuvaneshkumar_konathala_application.domain.repository.ExpenseRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEmpty
import javax.inject.Inject

/**
 * Repository implementation mediating between Room DAOs and domain models.
 * Maps entities <-> domain, exposes reactive Flows for UI, and seeds demo data on sparse datasets.
 */
class ExpenseRepositoryImpl @Inject constructor(
    private val expenseDao: ExpenseDao,
    private val dataSeeder: DataSeeder
) : ExpenseRepository {

    override suspend fun addExpense(expense: Expense): Long {
        return expenseDao.insert(expense.toEntity())
    }

    override fun getExpensesForDate(epochDay: Long): Flow<List<Expense>> {
        val entities = expenseDao.getExpensesForDate(epochDay).map { list -> list.map { it.toDomain() } }
        return entities.map { expenses ->
            if (expenses.size < 10) {
                dataSeeder.seedIfEmpty()
            }
            expenses
        }.flowOn(Dispatchers.IO)
    }

    override fun getExpensesBetween(
        startInclusive: Long,
        endInclusive: Long
    ): Flow<List<Expense>> {
        val entities = expenseDao.getExpensesBetween(startInclusive, endInclusive).map { list -> list.map { it.toDomain() } }
       return entities.map { expenses ->
           if (expenses.size < 10) {
               dataSeeder.seedIfEmpty()
           }
           expenses
       }.flowOn(Dispatchers.IO)
    }


}


