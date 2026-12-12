package com.revilla.labs.coinflow.core.data.mapper

import com.revilla.labs.coinflow.core.database.entity.RecurringExpenseEntity
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.PaymentMethod
import com.revilla.labs.coinflow.core.testing.data.aRecurringExpense
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Test

class RecurringExpenseMappersTest {

    private val entity = RecurringExpenseEntity(
        id = 3,
        name = "Internet hogar",
        amountMinorUnits = 8_990,
        category = Category.UTILITIES,
        paymentMethod = PaymentMethod.MOBILE_WALLET,
        dayOfMonth = 15,
        startMonth = YearMonth.of(2026, 9),
        lastRegisteredMonth = YearMonth.of(2026, 11),
        isPaused = true,
    )

    private val recurringExpense = aRecurringExpense(
        id = 3,
        name = "Internet hogar",
        amount = 8_990,
        category = Category.UTILITIES,
        paymentMethod = PaymentMethod.MOBILE_WALLET,
        dayOfMonth = 15,
        startMonth = YearMonth.of(2026, 9),
        lastRegisteredMonth = YearMonth.of(2026, 11),
        isPaused = true,
    )

    @Test
    fun `a recurring expense entity becomes a recurring expense with every value`() {
        assertEquals(recurringExpense, entity.toRecurringExpense())
    }

    @Test
    fun `a recurring expense becomes an entity with every value`() {
        assertEquals(entity, recurringExpense.toEntity())
    }
}
