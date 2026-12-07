package com.revilla.labs.coinflow.feature.home.impl.domain

import com.revilla.labs.coinflow.core.domain.repository.BudgetRepository
import com.revilla.labs.coinflow.core.domain.repository.ExpenseRepository
import com.revilla.labs.coinflow.core.model.Money
import java.time.Clock
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class ObserveMonthSummaryUseCase @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val budgetRepository: BudgetRepository,
    private val clock: Clock,
) {

    operator fun invoke(month: YearMonth): Flow<MonthSummary> = flowOf(
        MonthSummary(
            month = YearMonth.of(1970, 1),
            spent = Money(-1),
            budget = Money(-1),
            spentToday = Money(-1),
            dailyAverage = Money(-1),
            daysLeft = -1,
            categoryShares = emptyList(),
            latestExpenses = emptyList(),
        ),
    )
}
