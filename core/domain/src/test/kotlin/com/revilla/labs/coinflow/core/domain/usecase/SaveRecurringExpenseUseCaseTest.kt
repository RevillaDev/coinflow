package com.revilla.labs.coinflow.core.domain.usecase

import com.revilla.labs.coinflow.core.testing.data.TestCalendar
import com.revilla.labs.coinflow.core.testing.data.aRecurringExpense
import com.revilla.labs.coinflow.core.testing.repository.FakeExpenseRepository
import com.revilla.labs.coinflow.core.testing.repository.FakeRecurringExpenseRepository
import java.time.LocalDate
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SaveRecurringExpenseUseCaseTest {

    private val recurringExpenseRepository = FakeRecurringExpenseRepository()
    private val expenseRepository = FakeExpenseRepository()
    private val saveRecurringExpense = SaveRecurringExpenseUseCase(
        recurringExpenseRepository = recurringExpenseRepository,
        registerDueRecurringExpenses = RegisterDueRecurringExpensesUseCase(
            recurringExpenseRepository,
            expenseRepository,
            TestCalendar.clock,
        ),
    )

    @Test
    fun `a new recurring expense is added and its id returned`() = runTest {
        val id = saveRecurringExpense(aRecurringExpense(id = 0, name = "Streaming"))

        assertEquals(1L, id)
        assertEquals(listOf("Streaming"), recurringExpenseRepository.savedRecurringExpenses.map { it.name })
    }

    @Test
    fun `an existing recurring expense is updated`() = runTest {
        val id = recurringExpenseRepository.addRecurringExpense(aRecurringExpense(id = 0, amount = 4_490))

        val savedId = saveRecurringExpense(aRecurringExpense(id = id, amount = 5_490))

        assertEquals(id, savedId)
        assertEquals(listOf(5_490L), recurringExpenseRepository.savedRecurringExpenses.map { it.amount.minorUnits })
    }

    @Test
    fun `a charge due today is registered right away`() = runTest {
        saveRecurringExpense(aRecurringExpense(id = 0, dayOfMonth = 5, startMonth = TestCalendar.currentMonth))

        assertEquals(listOf(LocalDate.of(2026, 12, 5)), expenseRepository.savedExpenses.map { it.date })
        assertEquals(listOf(1L), expenseRepository.savedExpenses.map { it.recurringExpenseId })
    }

    @Test
    fun `a charge due later is not registered yet`() = runTest {
        saveRecurringExpense(aRecurringExpense(id = 0, dayOfMonth = 10, startMonth = TestCalendar.currentMonth))

        assertTrue(expenseRepository.savedExpenses.isEmpty())
    }
}
