package com.bhuvanesh.bhuvaneshkumar_konathala_application.domain.model

import com.github.mikephil.charting.components.Description

data class Expense(
    val id: Long = 0,
    val title: String,
    val description: String,
    val amount: Double,
    val category: String,
    val dateEpochDay: Long,
    val notes: String?
)


