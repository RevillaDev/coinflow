package com.revilla.labs.coinflow.core.model

import java.time.LocalDate

data class RecurringExpensesOverview(
    val today: LocalDate,
    val monthlyTotal: Money,
    val activeCount: Int,
    val daysUntilNextCharge: Long?,
    val recurringExpenses: List<RecurringExpense>,
)
