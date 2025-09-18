package com.bhuvanesh.bhuvaneshkumar_konathala_application.data.seed

import com.bhuvanesh.bhuvaneshkumar_konathala_application.data.local.ExpenseDao
import com.bhuvanesh.bhuvaneshkumar_konathala_application.data.local.ExpenseEntity
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataSeeder @Inject constructor(
    private val expenseDao: ExpenseDao
) {
    suspend fun seedIfEmpty( dispatcher: CoroutineDispatcher = Dispatchers.IO) {
        withContext(dispatcher) {
            if (expenseDao.count() > 10) return@withContext
            val end = LocalDate.now().toEpochDay()
            val start = end - 6
            val categories = listOf("Food", "Travel", "Bills", "Other")
            val toInsert = (start..end).flatMap { day ->
                // 3 mock items per day
                listOf(
                    ExpenseEntity(title = "Coffee", description = "", amount = 4.5, category = categories[0], dateEpochDay = day, notes = null),
                    ExpenseEntity(title = "Taxi", description = "", amount = 12.0, category = categories[1], dateEpochDay = day, notes = "mock"),
                    ExpenseEntity(title = "Snacks", description = "", amount = 5.0, category = categories[3], dateEpochDay = day, notes = null)
                )
            }
            expenseDao.insertAll(toInsert)
        }
    }
}


