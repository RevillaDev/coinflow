package com.revilla.labs.coinflow.core.testing.data

import com.revilla.labs.coinflow.core.model.Budget
import com.revilla.labs.coinflow.core.model.BudgetScope
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.Money
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Test

class BudgetBuildersTest {

    @Test
    fun `a budget keeps every given value`() {
        val budget = aBudget(
            id = 3,
            month = YearMonth.of(2026, 11),
            scope = BudgetScope.ForCategory(Category.LEISURE),
            limit = 20_000,
        )

        assertEquals(
            Budget(
                id = 3,
                month = YearMonth.of(2026, 11),
                scope = BudgetScope.ForCategory(Category.LEISURE),
                limit = Money(20_000),
            ),
            budget,
        )
    }

    @Test
    fun `a budget with defaults is an overall budget for the current month`() {
        val budget = aBudget()

        assertEquals(
            Budget(
                id = 1,
                month = TestCalendar.currentMonth,
                scope = BudgetScope.Overall,
                limit = Money(150_000),
            ),
            budget,
        )
    }

    @Test
    fun `expenses built with defaults fall inside the default budget month`() {
        val expense = anExpense()

        assertEquals(aBudget().month, YearMonth.from(expense.date))
    }
}
