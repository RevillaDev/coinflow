package com.revilla.labs.coinflow.core.model

data class RecurringExpensesSummary(
    val activeCount: Int,
    val monthlyTotal: Money,
)
