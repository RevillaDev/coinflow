package com.revilla.labs.coinflow.feature.budgets.impl.budgets

import com.revilla.labs.coinflow.core.model.BudgetProgress
import com.revilla.labs.coinflow.core.model.BudgetScope
import com.revilla.labs.coinflow.core.model.BudgetStatus
import java.time.YearMonth

internal fun List<BudgetProgress>.toBudgetsUiState(month: YearMonth): BudgetsUiState {
    val categoryBudgets = filter { progress -> progress.budget.scope is BudgetScope.ForCategory }
    val countsByStatus = categoryBudgets.groupingBy { progress -> progress.status }.eachCount()
    return BudgetsUiState(
        month = month,
        overall = firstOrNull { progress -> progress.budget.scope == BudgetScope.Overall },
        categoryBudgets = categoryBudgets,
        overBudgetCount = countsByStatus[BudgetStatus.OVER_BUDGET] ?: 0,
        nearLimitCount = countsByStatus[BudgetStatus.NEAR_LIMIT] ?: 0,
        onTrackCount = countsByStatus[BudgetStatus.ON_TRACK] ?: 0,
        isLoading = false,
    )
}
