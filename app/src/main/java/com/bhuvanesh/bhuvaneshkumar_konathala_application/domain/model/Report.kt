package com.bhuvanesh.bhuvaneshkumar_konathala_application.domain.model

data class CategoryTotal(
    val category: String,
    val totalAmount: Double
)

data class Report(
    val dailyTotals: Map<Long, Double>,
    val totalsByCategory: List<CategoryTotal>,
    val grandTotal: Double
)


