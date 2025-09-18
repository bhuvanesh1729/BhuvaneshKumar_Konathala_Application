package com.bhuvanesh.bhuvaneshkumar_konathala_application.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * Single Room database for the app.
 * Holds the `expenses` table and exposes the corresponding DAO.
 */
@Database(
    entities = [ExpenseEntity::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao
}


