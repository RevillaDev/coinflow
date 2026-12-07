package com.revilla.labs.coinflow.feature.budgets.impl.form

import com.revilla.labs.coinflow.core.model.BudgetScope

sealed interface BudgetFormAction {
    data class ScopeSelected(val scope: BudgetScope) : BudgetFormAction
    data class LimitChanged(val limit: String) : BudgetFormAction
    data object SaveClicked : BudgetFormAction
    data object DeleteClicked : BudgetFormAction
    data object DeleteConfirmed : BudgetFormAction
    data object DeleteDismissed : BudgetFormAction
    data object BackClicked : BudgetFormAction
}
