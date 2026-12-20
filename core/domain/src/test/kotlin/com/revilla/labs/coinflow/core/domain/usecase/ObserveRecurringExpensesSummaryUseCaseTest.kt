package com.revilla.labs.coinflow.core.domain.usecase

import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.model.RecurringExpensesSummary
import com.revilla.labs.coinflow.core.testing.data.aRecurringExpense
import com.revilla.labs.coinflow.core.testing.repository.FakeRecurringExpenseRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObserveRecurringExpensesSummaryUseCaseTest {

    private val recurringExpenseRepository = FakeRecurringExpenseRepository()
    private val observeSummary = ObserveRecurringExpensesSummaryUseCase(recurringExpenseRepository)

    @Test
    fun `without recurring expenses the summary is empty`() = runTest {
        assertEquals(RecurringExpensesSummary(activeCount = 0, monthlyTotal = Money.ZERO), observeSummary().first())
    }

    @Test
    fun `active recurring expenses are counted and added up`() = runTest {
        recurringExpenseRepository.addRecurringExpense(aRecurringExpense(id = 0, amount = 120_000))
        recurringExpenseRepository.addRecurringExpense(aRecurringExpense(id = 0, amount = 4_490))

        assertEquals(RecurringExpensesSummary(activeCount = 2, monthlyTotal = Money(124_490)), observeSummary().first())
    }

    @Test
    fun `paused recurring expenses are left out`() = runTest {
        recurringExpenseRepository.addRecurringExpense(aRecurringExpense(id = 0, amount = 8_990))
        recurringExpenseRepository.addRecurringExpense(aRecurringExpense(id = 0, amount = 8_000, isPaused = true))

        assertEquals(RecurringExpensesSummary(activeCount = 1, monthlyTotal = Money(8_990)), observeSummary().first())
    }

    @Test
    fun `the summary follows changes to the recurring expenses`() = runTest {
        val summaries = mutableListOf<RecurringExpensesSummary>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { observeSummary().take(2).toList(summaries) }

        recurringExpenseRepository.addRecurringExpense(aRecurringExpense(id = 0, amount = 3_990))

        assertEquals(
            listOf(
                RecurringExpensesSummary(activeCount = 0, monthlyTotal = Money.ZERO),
                RecurringExpensesSummary(activeCount = 1, monthlyTotal = Money(3_990)),
            ),
            summaries,
        )
    }
}
