package com.revilla.labs.coinflow.core.testing.repository

import com.revilla.labs.coinflow.core.domain.repository.BudgetRepository
import com.revilla.labs.coinflow.core.model.Budget
import java.time.YearMonth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeBudgetRepository : BudgetRepository {

    private val budgets = MutableStateFlow<List<Budget>>(emptyList())
    private var nextId = 1L

    val savedBudgets: List<Budget>
        get() = budgets.value

    var writeFailure: Exception? = null

    override fun observeBudgets(month: YearMonth): Flow<List<Budget>> =
        budgets.map { stored -> stored.filter { budget -> budget.month == month } }

    override suspend fun saveBudget(budget: Budget): Long {
        writeFailure?.let { failure -> throw failure }
        val id = nextId++
        budgets.update { stored ->
            stored.filterNot { current -> current.month == budget.month && current.scope == budget.scope } +
                budget.copy(id = id)
        }
        return id
    }

    override suspend fun deleteBudget(id: Long) {
        writeFailure?.let { failure -> throw failure }
        budgets.update { stored -> stored.filterNot { budget -> budget.id == id } }
    }
}
