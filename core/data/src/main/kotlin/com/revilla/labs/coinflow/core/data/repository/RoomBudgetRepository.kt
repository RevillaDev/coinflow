package com.revilla.labs.coinflow.core.data.repository

import com.revilla.labs.coinflow.core.data.mapper.toBudget
import com.revilla.labs.coinflow.core.data.mapper.toEntity
import com.revilla.labs.coinflow.core.database.dao.BudgetDao
import com.revilla.labs.coinflow.core.domain.repository.BudgetRepository
import com.revilla.labs.coinflow.core.model.Budget
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomBudgetRepository @Inject constructor(
    private val budgetDao: BudgetDao,
) : BudgetRepository {

    override fun observeBudgets(month: YearMonth): Flow<List<Budget>> =
        budgetDao.observeForMonth(month).map { entities -> entities.map { entity -> entity.toBudget() } }

    override suspend fun saveBudget(budget: Budget): Long = budgetDao.save(budget.toEntity())

    override suspend fun deleteBudget(id: Long) = budgetDao.deleteById(id)
}
