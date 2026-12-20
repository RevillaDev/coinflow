package com.revilla.labs.coinflow.core.data.mapper

import com.revilla.labs.coinflow.core.database.entity.ExpenseEntity
import com.revilla.labs.coinflow.core.database.query.CategoryTotal
import com.revilla.labs.coinflow.core.database.query.MonthTotal
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.CategorySpending
import com.revilla.labs.coinflow.core.model.MonthSpending
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.model.PaymentMethod
import com.revilla.labs.coinflow.core.testing.data.anExpense
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Test

class ExpenseMappersTest {

    private val entity = ExpenseEntity(
        id = 7,
        amountMinorUnits = 1_250,
        category = Category.TRANSPORT,
        paymentMethod = PaymentMethod.MOBILE_WALLET,
        date = LocalDate.of(2026, 12, 3),
        note = "Taxi",
    )

    private val expense = anExpense(
        id = 7,
        amount = 1_250,
        category = Category.TRANSPORT,
        paymentMethod = PaymentMethod.MOBILE_WALLET,
        date = LocalDate.of(2026, 12, 3),
        note = "Taxi",
    )

    @Test
    fun `the recurring expense link survives both ways`() {
        val linked = expense.copy(recurringExpenseId = 4)

        assertEquals(4L, linked.toEntity().recurringExpenseId)
        assertEquals(linked, linked.toEntity().toExpense())
    }

    @Test
    fun `an expense entity becomes an expense with every value`() {
        assertEquals(expense, entity.toExpense())
    }

    @Test
    fun `an expense becomes an entity with every value`() {
        assertEquals(entity, expense.toEntity())
    }

    @Test
    fun `a category total becomes category spending`() {
        assertEquals(
            CategorySpending(Category.UTILITIES, Money(5_000)),
            CategoryTotal(Category.UTILITIES, 5_000).toCategorySpending(),
        )
    }

    @Test
    fun `a month total becomes month spending`() {
        assertEquals(
            MonthSpending(YearMonth.of(2026, 10), Money(4_000)),
            MonthTotal(YearMonth.of(2026, 10), 4_000).toMonthSpending(),
        )
    }
}
