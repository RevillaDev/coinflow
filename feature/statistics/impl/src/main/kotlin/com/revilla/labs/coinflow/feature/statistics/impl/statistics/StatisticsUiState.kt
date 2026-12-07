package com.revilla.labs.coinflow.feature.statistics.impl.statistics

import com.revilla.labs.coinflow.core.model.CategoryShare
import com.revilla.labs.coinflow.core.model.MonthSpending
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.feature.statistics.impl.domain.MonthComparison
import com.revilla.labs.coinflow.feature.statistics.impl.domain.StatisticsPeriod

data class StatisticsUiState(
    val period: StatisticsPeriod = StatisticsPeriod.MONTH,
    val total: Money = Money.ZERO,
    val categoryShares: List<CategoryShare> = emptyList(),
    val monthlyTrend: List<MonthSpending> = emptyList(),
    val monthlyAverage: Money = Money.ZERO,
    val monthComparison: MonthComparison? = null,
    val isLoading: Boolean = true,
)
