package com.revilla.labs.coinflow.core.testing.data

import com.revilla.labs.coinflow.core.model.Budget
import com.revilla.labs.coinflow.core.model.BudgetScope
import com.revilla.labs.coinflow.core.model.Money
import java.time.YearMonth

fun aBudget(
    id: Long = 1,
    month: YearMonth = TestCalendar.currentMonth,
    scope: BudgetScope = BudgetScope.Overall,
    limit: Long = 150_000,
): Budget = Budget(
    id = id,
    month = month,
    scope = scope,
    limit = Money(limit),
)
