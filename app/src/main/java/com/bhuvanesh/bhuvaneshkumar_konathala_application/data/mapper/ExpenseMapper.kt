package com.bhuvanesh.bhuvaneshkumar_konathala_application.data.mapper

import com.bhuvanesh.bhuvaneshkumar_konathala_application.data.local.ExpenseEntity
import com.bhuvanesh.bhuvaneshkumar_konathala_application.domain.model.Expense

fun Expense.toEntity(): ExpenseEntity = ExpenseEntity(
    id = id,
    title = title,
    amount = amount,
    category = category,
    dateEpochDay = dateEpochDay,
    description = description,
    notes = notes
)

fun ExpenseEntity.toDomain(): Expense = Expense(
    id = id,
    title = title,
    amount = amount,
    category = category,
    dateEpochDay = dateEpochDay,
    description = description,
    notes = notes
)


