package com.revilla.labs.coinflow.core.model

data class BudgetProgress(
    val budget: Budget,
    val spent: Money,
) {
    val status: BudgetStatus
        get() = BudgetStatus.of(spent, budget.limit)
}
