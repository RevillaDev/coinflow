package com.revilla.labs.coinflow.feature.statistics.impl.domain

import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.CategoryShare
import com.revilla.labs.coinflow.core.model.MonthSpending
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.testing.data.TestCalendar
import com.revilla.labs.coinflow.core.testing.data.anExpense
import com.revilla.labs.coinflow.core.testing.repository.FakeExpenseRepository
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ObserveStatisticsUseCaseTest {

    private val expenseRepository = FakeExpenseRepository()
    private val observeStatistics = ObserveStatisticsUseCase(expenseRepository, TestCalendar.clock)

    @Test
    fun `the month period splits this month's spending by category, largest first`() = runTest {
        expenseRepository.addExpense(anExpense(amount = 3_400, category = Category.FOOD, date = LocalDate.of(2026, 12, 1)))
        expenseRepository.addExpense(anExpense(amount = 6_600, category = Category.UTILITIES, date = LocalDate.of(2026, 12, 3)))
        expenseRepository.addExpense(anExpense(amount = 9_999, category = Category.LEISURE, date = LocalDate.of(2026, 11, 30)))

        val statistics = observeStatistics(StatisticsPeriod.MONTH).first()

        assertEquals(
            listOf(
                CategoryShare(Category.UTILITIES, Money(6_600), 66),
                CategoryShare(Category.FOOD, Money(3_400), 34),
            ),
            statistics.categoryShares,
        )
        assertEquals(Money(10_000), statistics.total)
    }

    @Test
    fun `the week period covers the last seven days including today`() = runTest {
        expenseRepository.addExpense(anExpense(amount = 1_000, date = LocalDate.of(2026, 11, 29)))
        expenseRepository.addExpense(anExpense(amount = 500, date = TestCalendar.today))
        expenseRepository.addExpense(anExpense(amount = 9_999, date = LocalDate.of(2026, 11, 28)))

        val statistics = observeStatistics(StatisticsPeriod.WEEK).first()

        assertEquals(Money(1_500), statistics.total)
    }

    @Test
    fun `the year period covers this year up to today`() = runTest {
        expenseRepository.addExpense(anExpense(amount = 2_000, date = LocalDate.of(2026, 1, 1)))
        expenseRepository.addExpense(anExpense(amount = 3_000, date = LocalDate.of(2026, 7, 15)))
        expenseRepository.addExpense(anExpense(amount = 9_999, date = LocalDate.of(2025, 12, 31)))

        val statistics = observeStatistics(StatisticsPeriod.YEAR).first()

        assertEquals(Money(5_000), statistics.total)
    }

    @Test
    fun `the trend shows six months ending this month, oldest first, with empty months as zero`() = runTest {
        expenseRepository.addExpense(anExpense(amount = 24_100, date = LocalDate.of(2026, 7, 10)))
        expenseRepository.addExpense(anExpense(amount = 22_000, date = LocalDate.of(2026, 12, 2)))
        expenseRepository.addExpense(anExpense(amount = 9_999, date = LocalDate.of(2026, 6, 30)))

        val statistics = observeStatistics(StatisticsPeriod.MONTH).first()

        assertEquals(
            listOf(
                MonthSpending(YearMonth.of(2026, 7), Money(24_100)),
                MonthSpending(YearMonth.of(2026, 8), Money.ZERO),
                MonthSpending(YearMonth.of(2026, 9), Money.ZERO),
                MonthSpending(YearMonth.of(2026, 10), Money.ZERO),
                MonthSpending(YearMonth.of(2026, 11), Money.ZERO),
                MonthSpending(YearMonth.of(2026, 12), Money(22_000)),
            ),
            statistics.monthlyTrend,
        )
    }

    @Test
    fun `the monthly average divides the six months by six, rounded down to the cent`() = runTest {
        expenseRepository.addExpense(anExpense(amount = 24_100, date = LocalDate.of(2026, 7, 10)))
        expenseRepository.addExpense(anExpense(amount = 22_001, date = LocalDate.of(2026, 12, 2)))

        val statistics = observeStatistics(StatisticsPeriod.MONTH).first()

        assertEquals(Money(7_683), statistics.monthlyAverage)
    }

    @Test
    fun `this month is compared with the previous one and names its largest category`() = runTest {
        expenseRepository.addExpense(anExpense(amount = 25_000, category = Category.FOOD, date = LocalDate.of(2026, 11, 10)))
        expenseRepository.addExpense(anExpense(amount = 14_000, category = Category.FOOD, date = LocalDate.of(2026, 12, 1)))
        expenseRepository.addExpense(anExpense(amount = 8_000, category = Category.TRANSPORT, date = LocalDate.of(2026, 12, 2)))

        val statistics = observeStatistics(StatisticsPeriod.WEEK).first()

        assertEquals(MonthComparison(YearMonth.of(2026, 11), changePercentage = -12, topCategory = Category.FOOD), statistics.monthComparison)
    }

    @Test
    fun `there is no comparison when the previous month has no spending`() = runTest {
        expenseRepository.addExpense(anExpense(amount = 14_000, date = LocalDate.of(2026, 12, 1)))

        val statistics = observeStatistics(StatisticsPeriod.MONTH).first()

        assertNull(statistics.monthComparison)
    }

    @Test
    fun `a period without spending has a zero total and no shares`() = runTest {
        val statistics = observeStatistics(StatisticsPeriod.MONTH).first()

        assertEquals(Money.ZERO, statistics.total)
        assertTrue(statistics.categoryShares.isEmpty())
        assertEquals(Money.ZERO, statistics.monthlyAverage)
    }
}
