package com.bhuvanesh.bhuvaneshkumar_konathala_application.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity representing a single expense persisted locally.
 */
@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val amount: Double,
    val category: String,
    val dateEpochDay: Long,
    val notes: String?
)


