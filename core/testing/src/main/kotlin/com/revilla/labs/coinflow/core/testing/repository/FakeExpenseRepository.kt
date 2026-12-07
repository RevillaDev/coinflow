package com.revilla.labs.coinflow.core.testing.repository

import com.revilla.labs.coinflow.core.domain.repository.ExpenseRepository
import com.revilla.labs.coinflow.core.model.CategorySpending
import com.revilla.labs.coinflow.core.model.Expense
import com.revilla.labs.coinflow.core.model.MonthSpending
import com.revilla.labs.coinflow.core.model.sum
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeExpenseRepository : ExpenseRepository {

    private val expenses = MutableStateFlow<List<Expense>>(emptyList())
    private var nextId = 1L

    val savedExpenses: List<Expense>
        get() = expenses.value

    var writeFailure: Exception? = null

    override fun observeExpense(id: Long): Flow<Expense?> =
        expenses.map { stored -> stored.firstOrNull { expense -> expense.id == id } }

    override fun observeAllExpenses(): Flow<List<Expense>> = expenses.map(::newestFirst)

    override fun observeExpenses(dates: ClosedRange<LocalDate>): Flow<List<Expense>> =
        expenses.map { stored -> newestFirst(stored.filter { expense -> expense.date in dates }) }

    override fun observeSpendingByCategory(dates: ClosedRange<LocalDate>): Flow<List<CategorySpending>> =
        expenses.map { stored ->
            stored.filter { expense -> expense.date in dates }
                .groupBy { expense -> expense.category }
                .map { (category, expenses) -> CategorySpending(category, expenses.map { expense -> expense.amount }.sum()) }
                .sortedByDescending { spending -> spending.amount }
        }

    override fun observeSpendingByMonth(months: ClosedRange<YearMonth>): Flow<List<MonthSpending>> =
        expenses.map { stored ->
            stored.groupBy { expense -> YearMonth.from(expense.date) }
                .filterKeys { month -> month in months }
                .map { (month, expenses) -> MonthSpending(month, expenses.map { expense -> expense.amount }.sum()) }
                .sortedBy { spending -> spending.month }
        }

    override suspend fun addExpense(expense: Expense): Long {
        writeFailure?.let { failure -> throw failure }
        val id = nextId++
        expenses.update { stored -> stored + expense.copy(id = id) }
        return id
    }

    override suspend fun updateExpense(expense: Expense) {
        writeFailure?.let { failure -> throw failure }
        expenses.update { stored -> stored.map { current -> if (current.id == expense.id) expense else current } }
    }

    override suspend fun deleteExpense(id: Long) {
        writeFailure?.let { failure -> throw failure }
        expenses.update { stored -> stored.filterNot { expense -> expense.id == id } }
    }

    private fun newestFirst(expenses: List<Expense>): List<Expense> =
        expenses.sortedWith(compareByDescending<Expense> { expense -> expense.date }.thenByDescending { expense -> expense.id })
}
