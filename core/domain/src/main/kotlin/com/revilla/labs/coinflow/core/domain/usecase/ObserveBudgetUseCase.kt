package com.revilla.labs.coinflow.core.domain.usecase

import com.revilla.labs.coinflow.core.domain.repository.BudgetRepository
import com.revilla.labs.coinflow.core.model.Budget
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveBudgetUseCase @Inject constructor(
    private val budgetRepository: BudgetRepository,
) {

    operator fun invoke(month: YearMonth, budgetId: Long): Flow<Budget?> =
        budgetRepository.observeBudgets(month).map { budgets -> budgets.firstOrNull { budget -> budget.id == budgetId } }
}
