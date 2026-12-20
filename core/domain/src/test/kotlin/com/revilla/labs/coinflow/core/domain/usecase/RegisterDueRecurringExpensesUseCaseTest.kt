package com.revilla.labs.coinflow.core.domain.usecase

import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.PaymentMethod
import com.revilla.labs.coinflow.core.testing.data.TestCalendar
import com.revilla.labs.coinflow.core.testing.data.aRecurringExpense
import com.revilla.labs.coinflow.core.testing.data.anExpense
import com.revilla.labs.coinflow.core.testing.repository.FakeExpenseRepository
import com.revilla.labs.coinflow.core.testing.repository.FakeRecurringExpenseRepository
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class RegisterDueRecurringExpensesUseCaseTest {

    private val recurringExpenseRepository = FakeRecurringExpenseRepository()
    private val expenseRepository = FakeExpenseRepository()
    private val registerDueRecurringExpenses = RegisterDueRecurringExpensesUseCase(
        recurringExpenseRepository,
        expenseRepository,
        TestCalendar.clock,
    )

    private val october = YearMonth.of(2026, 10)
    private val november = YearMonth.of(2026, 11)
    private val december = TestCalendar.currentMonth

    @Test
    fun `a charge due this month becomes an expense with the recurring values`() = runTest {
        recurringExpenseRepository.addRecurringExpense(
            aRecurringExpense(
                id = 0,
                name = "Alquiler",
                amount = 120_000,
                category = Category.UTILITIES,
                paymentMethod = PaymentMethod.MOBILE_WALLET,
                dayOfMonth = 1,
                startMonth = december,
            ),
        )

        registerDueRecurringExpenses()

        assertEquals(
            listOf(
                anExpense(
                    id = 1,
                    amount = 120_000,
                    category = Category.UTILITIES,
                    paymentMethod = PaymentMethod.MOBILE_WALLET,
                    date = LocalDate.of(2026, 12, 1),
                    note = "Alquiler",
                    recurringExpenseId = 1,
                ),
            ),
            expenseRepository.savedExpenses,
        )
    }

    @Test
    fun `a charge later this month is not registered yet`() = runTest {
        recurringExpenseRepository.addRecurringExpense(aRecurringExpense(id = 0, dayOfMonth = 10, startMonth = december))

        registerDueRecurringExpenses()

        assertEquals(emptyList<Any>(), expenseRepository.savedExpenses)
    }

    @Test
    fun `a charge due today is registered`() = runTest {
        recurringExpenseRepository.addRecurringExpense(aRecurringExpense(id = 0, dayOfMonth = 5, startMonth = december))

        registerDueRecurringExpenses()

        assertEquals(listOf(TestCalendar.today), expenseRepository.savedExpenses.map { expense -> expense.date })
    }

    @Test
    fun `every missed month is registered on its own date`() = runTest {
        recurringExpenseRepository.addRecurringExpense(aRecurringExpense(id = 0, dayOfMonth = 3, startMonth = october))

        registerDueRecurringExpenses()

        assertEquals(
            listOf(LocalDate.of(2026, 10, 3), LocalDate.of(2026, 11, 3), LocalDate.of(2026, 12, 3)),
            expenseRepository.savedExpenses.map { expense -> expense.date },
        )
    }

    @Test
    fun `a month without the day is charged on its last day`() = runTest {
        recurringExpenseRepository.addRecurringExpense(aRecurringExpense(id = 0, dayOfMonth = 31, startMonth = november))

        registerDueRecurringExpenses()

        assertEquals(listOf(LocalDate.of(2026, 11, 30)), expenseRepository.savedExpenses.map { expense -> expense.date })
    }

    @Test
    fun `the last registered month is saved on the recurring expense`() = runTest {
        recurringExpenseRepository.addRecurringExpense(aRecurringExpense(id = 0, dayOfMonth = 3, startMonth = october))

        registerDueRecurringExpenses()

        assertEquals(december, recurringExpenseRepository.savedRecurringExpenses.single().lastRegisteredMonth)
    }

    @Test
    fun `months already registered are not registered again`() = runTest {
        recurringExpenseRepository.addRecurringExpense(
            aRecurringExpense(id = 0, dayOfMonth = 3, startMonth = october, lastRegisteredMonth = november),
        )

        registerDueRecurringExpenses()
        registerDueRecurringExpenses()

        assertEquals(listOf(LocalDate.of(2026, 12, 3)), expenseRepository.savedExpenses.map { expense -> expense.date })
    }

    @Test
    fun `a paused recurring expense registers nothing`() = runTest {
        recurringExpenseRepository.addRecurringExpense(
            aRecurringExpense(id = 0, dayOfMonth = 1, startMonth = october, isPaused = true),
        )

        registerDueRecurringExpenses()

        assertEquals(emptyList<Any>(), expenseRepository.savedExpenses)
    }

    @Test
    fun `a recurring expense that starts next month registers nothing`() = runTest {
        recurringExpenseRepository.addRecurringExpense(
            aRecurringExpense(id = 0, dayOfMonth = 1, startMonth = december.plusMonths(1)),
        )

        registerDueRecurringExpenses()

        assertEquals(emptyList<Any>(), expenseRepository.savedExpenses)
    }

    @Test
    fun `each recurring expense registers its own charges`() = runTest {
        recurringExpenseRepository.addRecurringExpense(aRecurringExpense(id = 0, name = "Alquiler", dayOfMonth = 1, startMonth = december))
        recurringExpenseRepository.addRecurringExpense(aRecurringExpense(id = 0, name = "Gimnasio", dayOfMonth = 4, startMonth = december))

        registerDueRecurringExpenses()

        assertEquals(
            listOf("Alquiler" to 1L, "Gimnasio" to 2L),
            expenseRepository.savedExpenses.map { expense -> expense.note to expense.recurringExpenseId },
        )
    }
}
