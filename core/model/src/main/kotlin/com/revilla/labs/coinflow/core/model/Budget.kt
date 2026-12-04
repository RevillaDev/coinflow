package com.revilla.labs.coinflow.core.model

import java.time.YearMonth

data class Budget(
    val id: Long,
    val month: YearMonth,
    val scope: BudgetScope,
    val limit: Money,
)

sealed interface BudgetScope {

    data object Overall : BudgetScope

    data class ForCategory(val category: Category) : BudgetScope
}
