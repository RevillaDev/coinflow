package com.revilla.labs.coinflow.feature.statistics.impl.statistics

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.testing.MainDispatcherRule
import com.revilla.labs.coinflow.core.testing.data.TestCalendar
import com.revilla.labs.coinflow.core.testing.data.anExpense
import com.revilla.labs.coinflow.core.testing.repository.FakeExpenseRepository
import com.revilla.labs.coinflow.feature.statistics.impl.domain.MonthComparison
import com.revilla.labs.coinflow.feature.statistics.impl.domain.ObserveStatisticsUseCase
import com.revilla.labs.coinflow.feature.statistics.impl.domain.StatisticsPeriod
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class StatisticsViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val expenseRepository = FakeExpenseRepository()
    private val stateObserver = Observer<StatisticsUiState> { }
    private lateinit var viewModel: StatisticsViewModel

    private val uiState: StatisticsUiState
        get() = viewModel.uiState.value!!

    @Before
    fun storeExpensesAndCreateViewModel() = runTest {
        expenseRepository.addExpense(anExpense(amount = 25_000, category = Category.FOOD, date = LocalDate.of(2026, 11, 10)))
        expenseRepository.addExpense(anExpense(amount = 2_000, category = Category.LEISURE, date = LocalDate.of(2026, 11, 30)))
        expenseRepository.addExpense(anExpense(amount = 14_000, category = Category.FOOD, date = LocalDate.of(2026, 12, 1)))
        expenseRepository.addExpense(anExpense(amount = 8_000, category = Category.TRANSPORT, date = TestCalendar.today))
        viewModel = StatisticsViewModel(ObserveStatisticsUseCase(expenseRepository, TestCalendar.clock))
        viewModel.uiState.observeForever(stateObserver)
    }

    @After
    fun stopObservingState() {
        viewModel.uiState.removeObserver(stateObserver)
    }

    @Test
    fun `statistics start on this month`() {
        assertEquals(StatisticsPeriod.MONTH, uiState.period)
        assertEquals(Money(22_000), uiState.total)
        assertEquals(listOf(Category.FOOD, Category.TRANSPORT), uiState.categoryShares.map { share -> share.category })
        assertFalse(uiState.isLoading)
    }

    @Test
    fun `choosing the week shows the last seven days`() {
        viewModel.onAction(StatisticsAction.PeriodSelected(StatisticsPeriod.WEEK))

        assertEquals(StatisticsPeriod.WEEK, uiState.period)
        assertEquals(Money(24_000), uiState.total)
    }

    @Test
    fun `choosing the year shows this year`() {
        viewModel.onAction(StatisticsAction.PeriodSelected(StatisticsPeriod.YEAR))

        assertEquals(StatisticsPeriod.YEAR, uiState.period)
        assertEquals(Money(49_000), uiState.total)
    }

    @Test
    fun `the trend, the average and the comparison come from the statistics`() {
        assertEquals(YearMonth.of(2026, 12), uiState.monthlyTrend.last().month)
        assertEquals(Money(8_166), uiState.monthlyAverage)
        assertEquals(MonthComparison(YearMonth.of(2026, 11), changePercentage = -19, topCategory = Category.FOOD), uiState.monthComparison)
    }

    @Test
    fun `a new expense updates the statistics by itself`() = runTest {
        val totalBefore = uiState.total

        expenseRepository.addExpense(anExpense(amount = 1_000, date = TestCalendar.today))

        assertEquals(Money(22_000), totalBefore)
        assertEquals(Money(23_000), uiState.total)
    }
}
