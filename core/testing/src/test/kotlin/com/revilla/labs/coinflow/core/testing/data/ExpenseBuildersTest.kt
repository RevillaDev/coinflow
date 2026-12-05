package com.revilla.labs.coinflow.core.testing.data

import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.Expense
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.model.PaymentMethod
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class ExpenseBuildersTest {

    @Test
    fun `an expense keeps every given value`() {
        val expense = anExpense(
            id = 7,
            amount = 1_250,
            category = Category.TRANSPORT,
            paymentMethod = PaymentMethod.MOBILE_WALLET,
            date = LocalDate.of(2026, 11, 20),
            note = "Taxi",
        )

        assertEquals(
            Expense(
                id = 7,
                amount = Money(1_250),
                category = Category.TRANSPORT,
                paymentMethod = PaymentMethod.MOBILE_WALLET,
                date = LocalDate.of(2026, 11, 20),
                note = "Taxi",
            ),
            expense,
        )
    }

    @Test
    fun `an expense with defaults is a food expense paid in cash today`() {
        val expense = anExpense()

        assertEquals(
            Expense(
                id = 1,
                amount = Money(3_590),
                category = Category.FOOD,
                paymentMethod = PaymentMethod.CASH,
                date = TestCalendar.today,
                note = "",
            ),
            expense,
        )
    }
}
