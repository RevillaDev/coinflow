package com.revilla.labs.coinflow.feature.home.impl.home

import com.revilla.labs.coinflow.core.model.BudgetStatus
import com.revilla.labs.coinflow.core.model.Expense
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.feature.home.impl.domain.CategoryShare
import java.time.YearMonth

data class HomeUiState(
    val selectedMonth: YearMonth = YearMonth.of(1970, 1),
    val currentMonth: YearMonth = YearMonth.of(1970, 1),
    val isMonthPickerVisible: Boolean = false,
    val spent: Money = Money.ZERO,
    val budget: Money? = null,
    val remaining: Money? = null,
    val budgetProgress: Float = 0f,
    val budgetStatus: BudgetStatus? = null,
    val daysLeft: Int = 0,
    val spentToday: Money = Money.ZERO,
    val dailyAverage: Money = Money.ZERO,
    val categoryShares: List<CategoryShare> = emptyList(),
    val latestExpenses: List<Expense> = emptyList(),
    val isLoading: Boolean = true,
)
