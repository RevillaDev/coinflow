package com.revilla.labs.coinflow.feature.settings.impl.settings

import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.model.RecurringExpensesSummary

data class SettingsUiState(
    val recurringExpenses: RecurringExpensesSummary = RecurringExpensesSummary(activeCount = 0, monthlyTotal = Money.ZERO),
    val isLoading: Boolean = true,
)
