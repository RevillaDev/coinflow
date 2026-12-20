package com.revilla.labs.coinflow.core.data.fake

import com.revilla.labs.coinflow.core.database.dao.ExpenseDao
import com.revilla.labs.coinflow.core.database.entity.ExpenseEntity
import com.revilla.labs.coinflow.core.database.query.CategoryTotal
import com.revilla.labs.coinflow.core.database.query.MonthTotal
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeExpenseDao : ExpenseDao {

    private val expenses = MutableStateFlow<List<ExpenseEntity>>(emptyList())
    private var nextId = 1L

    val storedExpenses: List<ExpenseEntity>
        get() = expenses.value

    var categoryTotals: List<CategoryTotal> = emptyList()
    var monthTotals: List<MonthTotal> = emptyList()
    var requestedDates: ClosedRange<LocalDate>? = null
        private set

    override suspend fun insert(expense: ExpenseEntity): Long {
        val id = nextId++
        expenses.update { stored -> stored + expense.copy(id = id) }
        return id
    }

    override suspend fun update(expense: ExpenseEntity) {
        expenses.update { stored -> stored.map { current -> if (current.id == expense.id) expense else current } }
    }

    override suspend fun deleteById(id: Long) {
        expenses.update { stored -> stored.filterNot { expense -> expense.id == id } }
    }

    override suspend fun clearRecurringExpense(recurringExpenseId: Long) {
        expenses.update { stored ->
            stored.map { expense ->
                if (expense.recurringExpenseId == recurringExpenseId) expense.copy(recurringExpenseId = null) else expense
            }
        }
    }

    override fun observeById(id: Long): Flow<ExpenseEntity?> =
        expenses.map { stored -> stored.firstOrNull { expense -> expense.id == id } }

    override fun observeAll(): Flow<List<ExpenseEntity>> = expenses

    override fun observeBetween(start: LocalDate, end: LocalDate): Flow<List<ExpenseEntity>> =
        expenses.map { stored -> stored.filter { expense -> expense.date in start..end } }

    override fun observeTotalsByCategory(start: LocalDate, end: LocalDate): Flow<List<CategoryTotal>> {
        requestedDates = start..end
        return flowOf(categoryTotals)
    }

    override fun observeMonthlyTotals(start: LocalDate, end: LocalDate): Flow<List<MonthTotal>> {
        requestedDates = start..end
        return flowOf(monthTotals)
    }
}
