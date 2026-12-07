package com.revilla.labs.coinflow.feature.home.impl.domain

import com.revilla.labs.coinflow.core.model.CategoryShare
import com.revilla.labs.coinflow.core.model.Expense
import com.revilla.labs.coinflow.core.model.Money
import java.time.YearMonth

data class MonthSummary(
    val month: YearMonth,
    val spent: Money,
    val budget: Money?,
    val spentToday: Money,
    val dailyAverage: Money,
    val daysLeft: Int,
    val categoryShares: List<CategoryShare>,
    val latestExpenses: List<Expense>,
)
