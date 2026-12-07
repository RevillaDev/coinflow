package com.revilla.labs.coinflow.feature.home.impl.domain

import com.revilla.labs.coinflow.core.domain.repository.BudgetRepository
import com.revilla.labs.coinflow.core.domain.repository.ExpenseRepository
import com.revilla.labs.coinflow.core.model.Budget
import com.revilla.labs.coinflow.core.model.BudgetScope
import com.revilla.labs.coinflow.core.model.CategoryShare
import com.revilla.labs.coinflow.core.model.Expense
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.model.sum
import java.time.Clock
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class ObserveMonthSummaryUseCase @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val budgetRepository: BudgetRepository,
    private val clock: Clock,
) {

    operator fun invoke(month: YearMonth): Flow<MonthSummary> = combine(
        expenseRepository.observeExpenses(month.atDay(1)..month.atEndOfMonth()),
        budgetRepository.observeBudgets(month),
    ) { expenses, budgets ->
        summarize(month, expenses, budgets, today = LocalDate.now(clock))
    }

    private fun summarize(month: YearMonth, expenses: List<Expense>, budgets: List<Budget>, today: LocalDate): MonthSummary {
        val spent = expenses.total()
        return MonthSummary(
            month = month,
            spent = spent,
            budget = budgets.firstOrNull { budget -> budget.scope == BudgetScope.Overall }?.limit,
            spentToday = expenses.filter { expense -> expense.date == today }.total(),
            dailyAverage = dailyAverage(spent, daysElapsed(month, today)),
            daysLeft = daysLeft(month, today),
            categoryShares = categoryShares(expenses, spent),
            latestExpenses = expenses.take(LATEST_EXPENSES_COUNT),
        )
    }

    private fun daysElapsed(month: YearMonth, today: LocalDate): Int {
        val currentMonth = YearMonth.from(today)
        return when {
            month == currentMonth -> today.dayOfMonth
            month.isBefore(currentMonth) -> month.lengthOfMonth()
            else -> 0
        }
    }

    private fun daysLeft(month: YearMonth, today: LocalDate): Int {
        val currentMonth = YearMonth.from(today)
        return when {
            month == currentMonth -> month.lengthOfMonth() - today.dayOfMonth
            month.isBefore(currentMonth) -> 0
            else -> month.lengthOfMonth()
        }
    }

    private fun dailyAverage(spent: Money, days: Int): Money =
        if (days == 0) Money.ZERO else Money(spent.minorUnits / days)

    private fun categoryShares(expenses: List<Expense>, spent: Money): List<CategoryShare> =
        expenses.groupBy { expense -> expense.category }
            .map { (category, categoryExpenses) ->
                val amount = categoryExpenses.total()
                CategoryShare(category, amount, percentageOf(amount, spent))
            }
            .sortedByDescending { share -> share.amount }

    private fun percentageOf(amount: Money, total: Money): Int =
        ((amount.minorUnits * WHOLE_PERCENTAGE + total.minorUnits / 2) / total.minorUnits).toInt()

    private fun List<Expense>.total(): Money = map { expense -> expense.amount }.sum()

    private companion object {
        const val LATEST_EXPENSES_COUNT = 5
        const val WHOLE_PERCENTAGE = 100L
    }
}
