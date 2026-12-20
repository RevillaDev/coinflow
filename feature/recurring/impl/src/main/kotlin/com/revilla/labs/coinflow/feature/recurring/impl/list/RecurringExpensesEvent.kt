package com.revilla.labs.coinflow.feature.recurring.impl.list

sealed interface RecurringExpensesEvent {
    data object NavigateBack : RecurringExpensesEvent
    data object NavigateToNewRecurringExpense : RecurringExpensesEvent
    data class NavigateToEditRecurringExpense(val recurringExpenseId: Long) : RecurringExpensesEvent
}
