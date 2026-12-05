package com.revilla.labs.coinflow.core.data.repository

import com.revilla.labs.coinflow.core.data.mapper.toCategorySpending
import com.revilla.labs.coinflow.core.data.mapper.toEntity
import com.revilla.labs.coinflow.core.data.mapper.toExpense
import com.revilla.labs.coinflow.core.data.mapper.toMonthSpending
import com.revilla.labs.coinflow.core.database.dao.ExpenseDao
import com.revilla.labs.coinflow.core.database.entity.ExpenseEntity
import com.revilla.labs.coinflow.core.domain.repository.ExpenseRepository
import com.revilla.labs.coinflow.core.model.CategorySpending
import com.revilla.labs.coinflow.core.model.Expense
import com.revilla.labs.coinflow.core.model.MonthSpending
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomExpenseRepository @Inject constructor(
    private val expenseDao: ExpenseDao,
) : ExpenseRepository {

    override fun observeExpense(id: Long): Flow<Expense?> =
        expenseDao.observeById(id).map { entity -> entity?.toExpense() }

    override fun observeAllExpenses(): Flow<List<Expense>> =
        expenseDao.observeAll().map(::toExpenses)

    override fun observeExpenses(dates: ClosedRange<LocalDate>): Flow<List<Expense>> =
        expenseDao.observeBetween(dates.start, dates.endInclusive).map(::toExpenses)

    override fun observeSpendingByCategory(dates: ClosedRange<LocalDate>): Flow<List<CategorySpending>> =
        expenseDao.observeTotalsByCategory(dates.start, dates.endInclusive)
            .map { totals -> totals.map { total -> total.toCategorySpending() } }

    override fun observeSpendingByMonth(months: ClosedRange<YearMonth>): Flow<List<MonthSpending>> =
        expenseDao.observeMonthlyTotals(months.start.atDay(1), months.endInclusive.atEndOfMonth())
            .map { totals -> totals.map { total -> total.toMonthSpending() } }

    override suspend fun addExpense(expense: Expense): Long = expenseDao.insert(expense.toEntity())

    override suspend fun updateExpense(expense: Expense) = expenseDao.update(expense.toEntity())

    override suspend fun deleteExpense(id: Long) = expenseDao.deleteById(id)

    private fun toExpenses(entities: List<ExpenseEntity>): List<Expense> = entities.map { entity -> entity.toExpense() }
}
