package com.revilla.labs.coinflow.feature.home.impl.home

import com.revilla.labs.coinflow.core.model.BudgetStatus
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.feature.home.impl.domain.MonthSummary
import java.time.YearMonth

internal fun MonthSummary.toHomeUiState(currentMonth: YearMonth, isMonthPickerVisible: Boolean): HomeUiState =
    HomeUiState(
        selectedMonth = month,
        currentMonth = currentMonth,
        isMonthPickerVisible = isMonthPickerVisible,
        spent = spent,
        budget = budget,
        remaining = budget?.let { limit -> limit - spent },
        budgetProgress = budgetProgress(spent, budget),
        budgetStatus = budget?.let { limit -> BudgetStatus.of(spent, limit) },
        daysLeft = daysLeft,
        spentToday = spentToday,
        dailyAverage = dailyAverage,
        categoryShares = categoryShares,
        latestExpenses = latestExpenses,
        isLoading = false,
    )

private fun budgetProgress(spent: Money, budget: Money?): Float =
    if (budget == null || budget <= Money.ZERO) 0f else spent.minorUnits.toFloat() / budget.minorUnits
