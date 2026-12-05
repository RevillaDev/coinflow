package com.revilla.labs.coinflow.core.testing.data

import com.revilla.labs.coinflow.core.model.Budget
import com.revilla.labs.coinflow.core.model.BudgetScope
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.Money
import java.time.YearMonth

fun aBudget(
    id: Long = 1,
    month: YearMonth = TestCalendar.currentMonth,
    scope: BudgetScope = BudgetScope.Overall,
    limit: Long = 150_000,
): Budget = Budget(
    id = 0,
    month = YearMonth.of(2000, 1),
    scope = BudgetScope.ForCategory(Category.FOOD),
    limit = Money(1),
)
