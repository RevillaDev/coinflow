package com.revilla.labs.coinflow.core.domain.usecase

import com.revilla.labs.coinflow.core.domain.repository.BudgetRepository
import com.revilla.labs.coinflow.core.domain.repository.ExpenseRepository
import com.revilla.labs.coinflow.core.model.Budget
import com.revilla.labs.coinflow.core.model.BudgetProgress
import com.revilla.labs.coinflow.core.model.BudgetScope
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.model.sum
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class ObserveBudgetProgressUseCase @Inject constructor(
    private val budgetRepository: BudgetRepository,
    private val expenseRepository: ExpenseRepository,
) {

    operator fun invoke(month: YearMonth): Flow<List<BudgetProgress>> = combine(
        budgetRepository.observeBudgets(month),
        expenseRepository.observeSpendingByCategory(month.atDay(1)..month.atEndOfMonth()),
    ) { budgets, spending ->
        val spentByCategory = spending.associate { categorySpending -> categorySpending.category to categorySpending.amount }
        budgets
            .sortedBy(::displayOrder)
            .map { budget -> BudgetProgress(budget, spentIn(budget.scope, spentByCategory)) }
    }

    private fun spentIn(scope: BudgetScope, spentByCategory: Map<Category, Money>): Money = when (scope) {
        BudgetScope.Overall -> spentByCategory.values.sum()
        is BudgetScope.ForCategory -> spentByCategory[scope.category] ?: Money.ZERO
    }

    private fun displayOrder(budget: Budget): Int = when (val scope = budget.scope) {
        BudgetScope.Overall -> OVERALL_ORDER
        is BudgetScope.ForCategory -> scope.category.ordinal
    }

    private companion object {
        const val OVERALL_ORDER = -1
    }
}
