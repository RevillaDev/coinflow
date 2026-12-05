package com.revilla.labs.coinflow.core.domain.repository

import com.revilla.labs.coinflow.core.model.Budget
import java.time.YearMonth
import kotlinx.coroutines.flow.Flow

interface BudgetRepository {

    fun observeBudgets(month: YearMonth): Flow<List<Budget>>

    suspend fun saveBudget(budget: Budget): Long

    suspend fun deleteBudget(id: Long)
}
