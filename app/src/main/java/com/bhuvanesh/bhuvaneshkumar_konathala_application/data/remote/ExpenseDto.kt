package com.bhuvanesh.bhuvaneshkumar_konathala_application.data.remote

import android.accessibilityservice.GestureDescription

data class ExpenseDto(
    val id: Long,
    val title: String,
    val description: String,
    val amount: Double,
    val category: String,
    val dateEpochDay: Long,
    val notes: String?
)


