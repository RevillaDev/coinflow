package com.revilla.labs.coinflow.feature.recurring.impl.list

sealed interface RecurringExpensesAction {
    data object BackClicked : RecurringExpensesAction
    data object AddClicked : RecurringExpensesAction
    data class RecurringExpenseClicked(val recurringExpenseId: Long) : RecurringExpensesAction
}
