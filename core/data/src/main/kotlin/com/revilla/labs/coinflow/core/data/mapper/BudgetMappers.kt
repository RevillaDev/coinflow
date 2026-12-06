package com.revilla.labs.coinflow.core.data.mapper

import com.revilla.labs.coinflow.core.database.entity.BudgetEntity
import com.revilla.labs.coinflow.core.model.Budget
import com.revilla.labs.coinflow.core.model.Money

fun BudgetEntity.toBudget(): Budget = Budget(
    id = id,
    month = month,
    scope = scope,
    limit = Money(limitMinorUnits),
)

fun Budget.toEntity(): BudgetEntity = BudgetEntity(
    id = id,
    month = month,
    scope = scope,
    limitMinorUnits = limit.minorUnits,
)
