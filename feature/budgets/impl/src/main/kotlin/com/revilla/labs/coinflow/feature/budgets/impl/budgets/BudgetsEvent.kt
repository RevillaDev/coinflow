package com.revilla.labs.coinflow.feature.budgets.impl.budgets

sealed interface BudgetsEvent {
    data object NavigateToAddBudget : BudgetsEvent
    data class NavigateToEditBudget(val budgetId: Long) : BudgetsEvent
}
