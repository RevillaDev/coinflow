package com.revilla.labs.coinflow.feature.home.impl.domain

import com.revilla.labs.coinflow.core.model.BudgetScope
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.CategoryShare
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.testing.data.TestCalendar
import com.revilla.labs.coinflow.core.testing.data.aBudget
import com.revilla.labs.coinflow.core.testing.data.anExpense
import com.revilla.labs.coinflow.core.testing.repository.FakeBudgetRepository
import com.revilla.labs.coinflow.core.testing.repository.FakeExpenseRepository
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ObserveMonthSummaryUseCaseTest {

    private val expenseRepository = FakeExpenseRepository()
    private val budgetRepository = FakeBudgetRepository()
    private val observeMonthSummary = ObserveMonthSummaryUseCase(expenseRepository, budgetRepository, TestCalendar.clock)

    private val december = YearMonth.of(2026, 12)
    private val november = YearMonth.of(2026, 11)

    @Test
    fun `spent adds every expense of the month and only that month`() = runTest {
        expenseRepository.addExpense(anExpense(amount = 1_000, date = LocalDate.of(2026, 12, 1)))
        expenseRepository.addExpense(anExpense(amount = 2_500, date = LocalDate.of(2026, 12, 4)))
        expenseRepository.addExpense(anExpense(amount = 9_999, date = LocalDate.of(2026, 11, 30)))

        val summary = observeMonthSummary(december).first()

        assertEquals(Money(3_500), summary.spent)
    }

    @Test
    fun `the budget is the overall budget of the month`() = runTest {
        budgetRepository.saveBudget(aBudget(month = december, scope = BudgetScope.Overall, limit = 300_000))
        budgetRepository.saveBudget(aBudget(month = december, scope = BudgetScope.ForCategory(Category.FOOD), limit = 50_000))
        budgetRepository.saveBudget(aBudget(month = november, scope = BudgetScope.Overall, limit = 100_000))

        val summary = observeMonthSummary(december).first()

        assertEquals(Money(300_000), summary.budget)
    }

    @Test
    fun `a month without an overall budget has no budget`() = runTest {
        budgetRepository.saveBudget(aBudget(month = december, scope = BudgetScope.ForCategory(Category.FOOD)))

        val summary = observeMonthSummary(december).first()

        assertNull(summary.budget)
    }

    @Test
    fun `spent today adds only today's expenses`() = runTest {
        expenseRepository.addExpense(anExpense(amount = 1_500, date = TestCalendar.today))
        expenseRepository.addExpense(anExpense(amount = 3_300, date = TestCalendar.today))
        expenseRepository.addExpense(anExpense(amount = 7_000, date = TestCalendar.today.minusDays(1)))

        val summary = observeMonthSummary(december).first()

        assertEquals(Money(4_800), summary.spentToday)
    }

    @Test
    fun `nothing is spent today in a past month`() = runTest {
        expenseRepository.addExpense(anExpense(amount = 1_500, date = TestCalendar.today))
        expenseRepository.addExpense(anExpense(amount = 2_000, date = LocalDate.of(2026, 11, 5)))

        val summary = observeMonthSummary(november).first()

        assertEquals(Money.ZERO, summary.spentToday)
    }

    @Test
    fun `the daily average of the current month divides by the days elapsed so far`() = runTest {
        expenseRepository.addExpense(anExpense(amount = 10_000, date = LocalDate.of(2026, 12, 2)))

        val summary = observeMonthSummary(december).first()

        assertEquals(Money(2_000), summary.dailyAverage)
    }

    @Test
    fun `the daily average of a past month divides by all its days`() = runTest {
        expenseRepository.addExpense(anExpense(amount = 30_000, date = LocalDate.of(2026, 11, 12)))

        val summary = observeMonthSummary(november).first()

        assertEquals(Money(1_000), summary.dailyAverage)
    }

    @Test
    fun `the daily average is rounded down to the cent`() = runTest {
        expenseRepository.addExpense(anExpense(amount = 1_004, date = LocalDate.of(2026, 12, 3)))

        val summary = observeMonthSummary(december).first()

        assertEquals(Money(200), summary.dailyAverage)
    }

    @Test
    fun `the current month counts the days left after today`() = runTest {
        val summary = observeMonthSummary(december).first()

        assertEquals(26, summary.daysLeft)
    }

    @Test
    fun `a past month has no days left`() = runTest {
        val summary = observeMonthSummary(november).first()

        assertEquals(0, summary.daysLeft)
    }

    @Test
    fun `category shares are largest first with their percentage of the month`() = runTest {
        expenseRepository.addExpense(anExpense(amount = 1_900, category = Category.TRANSPORT, date = LocalDate.of(2026, 12, 1)))
        expenseRepository.addExpense(anExpense(amount = 2_000, category = Category.FOOD, date = LocalDate.of(2026, 12, 1)))
        expenseRepository.addExpense(anExpense(amount = 1_400, category = Category.FOOD, date = LocalDate.of(2026, 12, 2)))
        expenseRepository.addExpense(anExpense(amount = 1_800, category = Category.UTILITIES, date = LocalDate.of(2026, 12, 3)))
        expenseRepository.addExpense(anExpense(amount = 2_900, category = Category.SHOPPING, date = LocalDate.of(2026, 12, 4)))

        val summary = observeMonthSummary(december).first()

        assertEquals(
            listOf(
                CategoryShare(Category.FOOD, Money(3_400), 34),
                CategoryShare(Category.SHOPPING, Money(2_900), 29),
                CategoryShare(Category.TRANSPORT, Money(1_900), 19),
                CategoryShare(Category.UTILITIES, Money(1_800), 18),
            ),
            summary.categoryShares,
        )
    }

    @Test
    fun `the latest expenses are the five newest of the month`() = runTest {
        (1..7).forEach { day ->
            expenseRepository.addExpense(anExpense(note = "Day $day", date = LocalDate.of(2026, 11, day)))
        }
        expenseRepository.addExpense(anExpense(note = "December", date = LocalDate.of(2026, 12, 1)))

        val summary = observeMonthSummary(november).first()

        assertEquals(
            listOf("Day 7", "Day 6", "Day 5", "Day 4", "Day 3"),
            summary.latestExpenses.map { expense -> expense.note },
        )
    }

    @Test
    fun `a month without expenses has nothing spent and nothing to show`() = runTest {
        val summary = observeMonthSummary(december).first()

        assertEquals(
            MonthSummary(
                month = december,
                spent = Money.ZERO,
                budget = null,
                spentToday = Money.ZERO,
                dailyAverage = Money.ZERO,
                daysLeft = 26,
                categoryShares = emptyList(),
                latestExpenses = emptyList(),
            ),
            summary,
        )
    }
}
