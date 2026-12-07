package com.revilla.labs.coinflow.feature.statistics.impl.statistics

import com.revilla.labs.coinflow.feature.statistics.impl.domain.StatisticsPeriod

sealed interface StatisticsAction {
    data class PeriodSelected(val period: StatisticsPeriod) : StatisticsAction
}
