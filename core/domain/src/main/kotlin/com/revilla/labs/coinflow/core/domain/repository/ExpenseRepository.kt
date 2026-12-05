package com.revilla.labs.coinflow.core.domain.repository

import com.revilla.labs.coinflow.core.model.CategorySpending
import com.revilla.labs.coinflow.core.model.Expense
import com.revilla.labs.coinflow.core.model.MonthSpending
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.flow.Flow

interface ExpenseRepository {

    fun observeExpense(id: Long): Flow<Expense?>

    fun observeAllExpenses(): Flow<List<Expense>>

    fun observeExpenses(dates: ClosedRange<LocalDate>): Flow<List<Expense>>

    fun observeSpendingByCategory(dates: ClosedRange<LocalDate>): Flow<List<CategorySpending>>

    fun observeSpendingByMonth(months: ClosedRange<YearMonth>): Flow<List<MonthSpending>>

    suspend fun addExpense(expense: Expense): Long

    suspend fun updateExpense(expense: Expense)

    suspend fun deleteExpense(id: Long)
}
