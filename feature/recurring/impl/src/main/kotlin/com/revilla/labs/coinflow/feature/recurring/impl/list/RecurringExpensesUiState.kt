package com.revilla.labs.coinflow.feature.recurring.impl.list

import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.model.RecurringExpense
import java.time.LocalDate

data class RecurringExpensesUiState(
    val today: LocalDate? = null,
    val monthlyTotal: Money = Money.ZERO,
    val activeCount: Int = 0,
    val daysUntilNextCharge: Long? = null,
    val recurringExpenses: List<RecurringExpense> = emptyList(),
    val isLoading: Boolean = true,
)
