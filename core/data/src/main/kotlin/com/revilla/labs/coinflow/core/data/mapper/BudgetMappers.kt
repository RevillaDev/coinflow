package com.revilla.labs.coinflow.core.data.mapper

import com.revilla.labs.coinflow.core.database.entity.BudgetEntity
import com.revilla.labs.coinflow.core.model.Budget
import com.revilla.labs.coinflow.core.model.BudgetScope
import com.revilla.labs.coinflow.core.model.Money
import java.time.YearMonth

fun BudgetEntity.toBudget(): Budget = Budget(
    id = 0,
    month = YearMonth.of(1970, 1),
    scope = BudgetScope.Overall,
    limit = Money.ZERO,
)

fun Budget.toEntity(): BudgetEntity = BudgetEntity(
    id = 0,
    month = YearMonth.of(1970, 1),
    scope = BudgetScope.Overall,
    limitMinorUnits = 0,
)
