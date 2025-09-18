package com.bhuvanesh.bhuvaneshkumar_konathala_application.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ExpenseApi {
    @GET("expenses")
    suspend fun getExpensesBetween(
        @Query("start") startEpochDay: Long,
        @Query("end") endEpochDay: Long
    ): List<ExpenseDto>

    @POST("expenses")
    suspend fun addExpense(@Body dto: ExpenseDto): Long
}


