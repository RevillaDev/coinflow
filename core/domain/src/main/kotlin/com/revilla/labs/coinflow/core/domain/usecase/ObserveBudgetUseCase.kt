package com.revilla.labs.coinflow.core.domain.usecase

import com.revilla.labs.coinflow.core.domain.repository.BudgetRepository
import com.revilla.labs.coinflow.core.model.Budget
import com.revilla.labs.coinflow.core.model.BudgetScope
import com.revilla.labs.coinflow.core.model.Money
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class ObserveBudgetUseCase @Inject constructor(
    private val budgetRepository: BudgetRepository,
) {

    operator fun invoke(month: YearMonth, budgetId: Long): Flow<Budget?> =
        flowOf(Budget(id = -1, month = YearMonth.of(1970, 1), scope = BudgetScope.Overall, limit = Money(1)))
}
