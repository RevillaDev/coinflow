package com.revilla.labs.coinflow.core.model

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ExpenseTest {

    @Test
    fun `an expense with a positive amount is created`() {
        val expense = expenseOf(amount = Money(3590))

        assertEquals(Money(3590), expense.amount)
    }

    @Test
    fun `an expense with a zero amount is rejected`() {
        assertThrows(IllegalArgumentException::class.java) {
            expenseOf(amount = Money.ZERO)
        }
    }

    @Test
    fun `an expense with a negative amount is rejected`() {
        assertThrows(IllegalArgumentException::class.java) {
            expenseOf(amount = Money(-500))
        }
    }

    private fun expenseOf(amount: Money) = Expense(
        id = 1,
        amount = amount,
        category = Category.FOOD,
        paymentMethod = PaymentMethod.CASH,
        date = LocalDate.of(2026, 11, 22),
        note = "",
    )
}
