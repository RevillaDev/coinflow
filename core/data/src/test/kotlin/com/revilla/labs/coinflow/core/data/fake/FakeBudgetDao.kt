package com.revilla.labs.coinflow.core.data.fake

import com.revilla.labs.coinflow.core.database.dao.BudgetDao
import com.revilla.labs.coinflow.core.database.entity.BudgetEntity
import java.time.YearMonth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeBudgetDao : BudgetDao {

    private val budgets = MutableStateFlow<List<BudgetEntity>>(emptyList())
    private var nextId = 1L

    val storedBudgets: List<BudgetEntity>
        get() = budgets.value

    override suspend fun save(budget: BudgetEntity): Long {
        val id = nextId++
        budgets.update { stored ->
            stored.filterNot { current -> current.month == budget.month && current.scope == budget.scope } +
                budget.copy(id = id)
        }
        return id
    }

    override suspend fun deleteById(id: Long) {
        budgets.update { stored -> stored.filterNot { budget -> budget.id == id } }
    }

    override fun observeForMonth(month: YearMonth): Flow<List<BudgetEntity>> =
        budgets.map { stored -> stored.filter { budget -> budget.month == month } }
}
