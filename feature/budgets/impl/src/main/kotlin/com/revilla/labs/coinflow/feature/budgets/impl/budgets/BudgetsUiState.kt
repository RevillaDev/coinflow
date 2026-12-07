package com.revilla.labs.coinflow.feature.budgets.impl.budgets

import com.revilla.labs.coinflow.core.model.BudgetProgress
import java.time.YearMonth

data class BudgetsUiState(
    val month: YearMonth = YearMonth.of(1970, 1),
    val overall: BudgetProgress? = null,
    val categoryBudgets: List<BudgetProgress> = emptyList(),
    val overBudgetCount: Int = 0,
    val nearLimitCount: Int = 0,
    val onTrackCount: Int = 0,
    val isLoading: Boolean = true,
)
