package com.revilla.labs.coinflow.feature.statistics.impl.domain

import com.revilla.labs.coinflow.core.domain.repository.ExpenseRepository
import com.revilla.labs.coinflow.core.model.CategoryShare
import com.revilla.labs.coinflow.core.model.CategorySpending
import com.revilla.labs.coinflow.core.model.MonthSpending
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.model.sum
import java.time.Clock
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class ObserveStatisticsUseCase @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val clock: Clock,
) {

    operator fun invoke(period: StatisticsPeriod): Flow<Statistics> {
        val today = LocalDate.now(clock)
        val currentMonth = YearMonth.from(today)
        val firstTrendMonth = currentMonth.minusMonths(TREND_MONTHS - 1L)
        return combine(
            expenseRepository.observeSpendingByCategory(period.datesEndingOn(today)),
            expenseRepository.observeSpendingByMonth(firstTrendMonth..currentMonth),
            expenseRepository.observeSpendingByCategory(currentMonth.atDay(1)..currentMonth.atEndOfMonth()),
        ) { periodSpending, spendingByMonth, currentMonthSpending ->
            val total = periodSpending.map { spending -> spending.amount }.sum()
            val trend = monthlyTrend(firstTrendMonth, spendingByMonth)
            Statistics(
                period = period,
                total = total,
                categoryShares = periodSpending.map { spending -> spending.toShare(total) },
                monthlyTrend = trend,
                monthlyAverage = Money(trend.map { month -> month.amount }.sum().minorUnits / TREND_MONTHS),
                monthComparison = monthComparison(trend, currentMonthSpending),
            )
        }
    }

    private fun monthlyTrend(firstMonth: YearMonth, spendingByMonth: List<MonthSpending>): List<MonthSpending> {
        val amounts = spendingByMonth.associate { spending -> spending.month to spending.amount }
        return (0 until TREND_MONTHS).map { offset ->
            val month = firstMonth.plusMonths(offset.toLong())
            MonthSpending(month, amounts[month] ?: Money.ZERO)
        }
    }

    private fun monthComparison(trend: List<MonthSpending>, currentMonthSpending: List<CategorySpending>): MonthComparison? {
        val (previous, current) = trend.takeLast(2)
        if (previous.amount <= Money.ZERO) return null
        val change = (current.amount - previous.amount).minorUnits * WHOLE_PERCENTAGE.toDouble() / previous.amount.minorUnits
        return MonthComparison(
            previousMonth = previous.month,
            changePercentage = change.roundToInt(),
            topCategory = currentMonthSpending.firstOrNull()?.category,
        )
    }

    private fun CategorySpending.toShare(total: Money): CategoryShare = CategoryShare(
        category = category,
        amount = amount,
        percentage = ((amount.minorUnits * WHOLE_PERCENTAGE + total.minorUnits / 2) / total.minorUnits).toInt(),
    )

    private companion object {
        const val TREND_MONTHS = 6
        const val WHOLE_PERCENTAGE = 100L
    }
}
