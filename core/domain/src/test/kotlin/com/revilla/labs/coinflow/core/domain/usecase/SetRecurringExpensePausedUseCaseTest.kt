package com.revilla.labs.coinflow.core.domain.usecase

import com.revilla.labs.coinflow.core.model.RecurringExpense
import com.revilla.labs.coinflow.core.testing.data.TestCalendar
import com.revilla.labs.coinflow.core.testing.data.aRecurringExpense
import com.revilla.labs.coinflow.core.testing.repository.FakeRecurringExpenseRepository
import java.time.YearMonth
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SetRecurringExpensePausedUseCaseTest {

    private val recurringExpenseRepository = FakeRecurringExpenseRepository()
    private val setPaused = SetRecurringExpensePausedUseCase(recurringExpenseRepository, TestCalendar.clock)

    private val october = YearMonth.of(2026, 10)
    private val november = YearMonth.of(2026, 11)
    private val december = TestCalendar.currentMonth

    @Test
    fun `pausing marks the recurring expense as paused`() = runTest {
        val id = add(aRecurringExpense(id = 0))

        setPaused(id, isPaused = true)

        assertTrue(stored().isPaused)
    }

    @Test
    fun `resuming before this month's charge keeps this month's charge`() = runTest {
        val id = add(aRecurringExpense(id = 0, dayOfMonth = 10, lastRegisteredMonth = november, isPaused = true))

        setPaused(id, isPaused = false)

        assertFalse(stored().isPaused)
        assertEquals(december, stored().nextChargeMonth)
    }

    @Test
    fun `resuming skips the charges that fell while paused`() = runTest {
        val id = add(aRecurringExpense(id = 0, dayOfMonth = 3, lastRegisteredMonth = october, isPaused = true))

        setPaused(id, isPaused = false)

        assertFalse(stored().isPaused)
        assertEquals(YearMonth.of(2027, 1), stored().nextChargeMonth)
    }

    @Test
    fun `resuming one that starts later keeps its start month`() = runTest {
        val start = YearMonth.of(2027, 2)
        val id = add(aRecurringExpense(id = 0, dayOfMonth = 3, startMonth = start, isPaused = true))

        setPaused(id, isPaused = false)

        assertFalse(stored().isPaused)
        assertEquals(start, stored().nextChargeMonth)
    }

    @Test
    fun `an unknown recurring expense changes nothing`() = runTest {
        add(aRecurringExpense(id = 0))

        setPaused(recurringExpenseId = 99, isPaused = true)

        assertFalse(stored().isPaused)
    }

    private suspend fun add(recurringExpense: RecurringExpense): Long =
        recurringExpenseRepository.addRecurringExpense(recurringExpense)

    private fun stored(): RecurringExpense = recurringExpenseRepository.savedRecurringExpenses.single()
}
