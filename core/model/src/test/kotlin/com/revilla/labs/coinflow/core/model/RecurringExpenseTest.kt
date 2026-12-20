package com.revilla.labs.coinflow.core.model

import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class RecurringExpenseTest {

    @Test
    fun `a recurring expense with a positive amount is created`() {
        val recurring = recurringExpenseOf(amount = Money(4_490))

        assertEquals(Money(4_490), recurring.amount)
    }

    @Test
    fun `a recurring expense with a zero amount is rejected`() {
        assertThrows(IllegalArgumentException::class.java) {
            recurringExpenseOf(amount = Money.ZERO)
        }
    }

    @Test
    fun `a recurring expense without a name is rejected`() {
        assertThrows(IllegalArgumentException::class.java) {
            recurringExpenseOf(name = "  ")
        }
    }

    @Test
    fun `a day of month before the first is rejected`() {
        assertThrows(IllegalArgumentException::class.java) {
            recurringExpenseOf(dayOfMonth = 0)
        }
    }

    @Test
    fun `a day of month after the thirty-first is rejected`() {
        assertThrows(IllegalArgumentException::class.java) {
            recurringExpenseOf(dayOfMonth = 32)
        }
    }

    @Test
    fun `the charge falls on its day when the month has it`() {
        val recurring = recurringExpenseOf(dayOfMonth = 10)

        assertEquals(LocalDate.of(2026, 12, 10), recurring.chargeDateIn(YearMonth.of(2026, 12)))
    }

    @Test
    fun `the charge falls on the last day of a thirty-day month`() {
        val recurring = recurringExpenseOf(dayOfMonth = 31)

        assertEquals(LocalDate.of(2026, 11, 30), recurring.chargeDateIn(YearMonth.of(2026, 11)))
    }

    @Test
    fun `the charge falls on the last day of February`() {
        val recurring = recurringExpenseOf(dayOfMonth = 30)

        assertEquals(LocalDate.of(2027, 2, 28), recurring.chargeDateIn(YearMonth.of(2027, 2)))
        assertEquals(LocalDate.of(2028, 2, 29), recurring.chargeDateIn(YearMonth.of(2028, 2)))
    }

    private fun recurringExpenseOf(
        name: String = "Streaming",
        amount: Money = Money(4_490),
        dayOfMonth: Int = 10,
    ) = RecurringExpense(
        id = 1,
        name = name,
        amount = amount,
        category = Category.LEISURE,
        paymentMethod = PaymentMethod.CARD,
        dayOfMonth = dayOfMonth,
        startMonth = YearMonth.of(2026, 12),
        lastRegisteredMonth = null,
        isPaused = false,
    )
}
