package com.revilla.labs.coinflow.feature.statistics.impl.domain

import com.revilla.labs.coinflow.core.model.CategoryShare
import com.revilla.labs.coinflow.core.model.MonthSpending
import com.revilla.labs.coinflow.core.model.Money

data class Statistics(
    val period: StatisticsPeriod,
    val total: Money,
    val categoryShares: List<CategoryShare>,
    val monthlyTrend: List<MonthSpending>,
    val monthlyAverage: Money,
    val monthComparison: MonthComparison?,
)
