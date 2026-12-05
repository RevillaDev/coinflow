package com.revilla.labs.coinflow.core.data.repository

import com.revilla.labs.coinflow.core.database.dao.ExpenseDao
import com.revilla.labs.coinflow.core.domain.repository.ExpenseRepository
import com.revilla.labs.coinflow.core.model.CategorySpending
import com.revilla.labs.coinflow.core.model.Expense
import com.revilla.labs.coinflow.core.model.MonthSpending
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class RoomExpenseRepository @Inject constructor(
    private val expenseDao: ExpenseDao,
) : ExpenseRepository {

    override fun observeExpense(id: Long): Flow<Expense?> = flowOf(null)

    override fun observeAllExpenses(): Flow<List<Expense>> = flowOf(emptyList())

    override fun observeExpenses(dates: ClosedRange<LocalDate>): Flow<List<Expense>> = flowOf(emptyList())

    override fun observeSpendingByCategory(dates: ClosedRange<LocalDate>): Flow<List<CategorySpending>> =
        flowOf(emptyList())

    override fun observeSpendingByMonth(months: ClosedRange<YearMonth>): Flow<List<MonthSpending>> =
        flowOf(emptyList())

    override suspend fun addExpense(expense: Expense): Long = 0

    override suspend fun updateExpense(expense: Expense) = Unit

    override suspend fun deleteExpense(id: Long) = Unit
}
