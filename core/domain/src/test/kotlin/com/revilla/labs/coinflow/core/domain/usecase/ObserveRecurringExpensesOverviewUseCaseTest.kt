package com.revilla.labs.coinflow.core.domain.usecase

import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.model.RecurringExpense
import com.revilla.labs.coinflow.core.model.RecurringExpensesOverview
import com.revilla.labs.coinflow.core.testing.data.TestCalendar
import com.revilla.labs.coinflow.core.testing.data.aRecurringExpense
import com.revilla.labs.coinflow.core.testing.repository.FakeRecurringExpenseRepository
import java.time.YearMonth
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ObserveRecurringExpensesOverviewUseCaseTest {

    private val recurringExpenseRepository = FakeRecurringExpenseRepository()
    private val observeOverview = ObserveRecurringExpensesOverviewUseCase(
        recurringExpenseRepository = recurringExpenseRepository,
        clock = TestCalendar.clock,
    )

    private val november = YearMonth.of(2026, 11)
    private val december = YearMonth.of(2026, 12)

    @Test
    fun `without recurring expenses the overview is empty`() = runTest {
        assertEquals(
            RecurringExpensesOverview(
                today = TestCalendar.today,
                monthlyTotal = Money.ZERO,
                activeCount = 0,
                daysUntilNextCharge = null,
                recurringExpenses = emptyList(),
            ),
            observeOverview().first(),
        )
    }

    @Test
    fun `only active recurring expenses are counted and added up`() = runTest {
        add(aRecurringExpense(id = 0, amount = 120_000))
        add(aRecurringExpense(id = 0, amount = 4_490))
        add(aRecurringExpense(id = 0, amount = 8_000, isPaused = true))

        val overview = observeOverview().first()

        assertEquals(Money(124_490), overview.monthlyTotal)
        assertEquals(2, overview.activeCount)
    }

    @Test
    fun `active recurring expenses come by next charge date and paused ones last by name`() = runTest {
        add(aRecurringExpense(id = 0, name = "Plan de celular", dayOfMonth = 20, lastRegisteredMonth = november))
        add(aRecurringExpense(id = 0, name = "Pasaje escolar", isPaused = true))
        add(aRecurringExpense(id = 0, name = "Alquiler", dayOfMonth = 1, lastRegisteredMonth = december))
        add(aRecurringExpense(id = 0, name = "Streaming", dayOfMonth = 10, lastRegisteredMonth = november))
        add(aRecurringExpense(id = 0, name = "Clases", isPaused = true))

        val names = observeOverview().first().recurringExpenses.map { recurringExpense -> recurringExpense.name }

        assertEquals(listOf("Streaming", "Plan de celular", "Alquiler", "Clases", "Pasaje escolar"), names)
    }

    @Test
    fun `the days until the next charge count from today`() = runTest {
        add(aRecurringExpense(id = 0, dayOfMonth = 20, lastRegisteredMonth = november))
        add(aRecurringExpense(id = 0, dayOfMonth = 8, lastRegisteredMonth = november))

        assertEquals(3L, observeOverview().first().daysUntilNextCharge)
    }

    @Test
    fun `a charge that is due and not registered yet is due today`() = runTest {
        add(aRecurringExpense(id = 0, dayOfMonth = 3, startMonth = december))

        assertEquals(0L, observeOverview().first().daysUntilNextCharge)
    }

    @Test
    fun `paused recurring expenses have no next charge`() = runTest {
        add(aRecurringExpense(id = 0, dayOfMonth = 8, isPaused = true))

        val overview = observeOverview().first()

        assertNull(overview.daysUntilNextCharge)
        assertEquals(1, overview.recurringExpenses.size)
    }

    @Test
    fun `the overview follows changes to the recurring expenses`() = runTest {
        val overviews = mutableListOf<RecurringExpensesOverview>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { observeOverview().take(2).toList(overviews) }

        add(aRecurringExpense(id = 0, amount = 3_990))

        assertEquals(listOf(0, 1), overviews.map { overview -> overview.activeCount })
    }

    private suspend fun add(recurringExpense: RecurringExpense) {
        recurringExpenseRepository.addRecurringExpense(recurringExpense)
    }
}
