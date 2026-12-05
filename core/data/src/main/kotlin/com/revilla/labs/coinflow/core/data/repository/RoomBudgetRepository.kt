package com.revilla.labs.coinflow.core.data.repository

import com.revilla.labs.coinflow.core.database.dao.BudgetDao
import com.revilla.labs.coinflow.core.domain.repository.BudgetRepository
import com.revilla.labs.coinflow.core.model.Budget
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class RoomBudgetRepository @Inject constructor(
    private val budgetDao: BudgetDao,
) : BudgetRepository {

    override fun observeBudgets(month: YearMonth): Flow<List<Budget>> = flowOf(emptyList())

    override suspend fun saveBudget(budget: Budget): Long = 0

    override suspend fun deleteBudget(id: Long) = Unit
}
