package com.revilla.labs.coinflow.feature.budgets.impl.budgets

sealed interface BudgetsAction {
    data object AddBudgetClicked : BudgetsAction
    data class BudgetClicked(val budgetId: Long) : BudgetsAction
}
