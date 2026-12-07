package com.revilla.labs.coinflow.feature.statistics.impl.domain

import com.revilla.labs.coinflow.core.domain.repository.ExpenseRepository
import com.revilla.labs.coinflow.core.model.Money
import java.time.Clock
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class ObserveStatisticsUseCase @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val clock: Clock,
) {

    operator fun invoke(period: StatisticsPeriod): Flow<Statistics> = flowOf(
        Statistics(
            period = period,
            total = Money(-1),
            categoryShares = emptyList(),
            monthlyTrend = emptyList(),
            monthlyAverage = Money(-1),
            monthComparison = MonthComparison(YearMonth.of(1970, 1), changePercentage = -1, topCategory = null),
        ),
    )
}
