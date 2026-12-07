package com.revilla.labs.coinflow.feature.transactions.impl.transactions

sealed interface TransactionsEvent {
    data class NavigateToEditExpense(val expenseId: Long) : TransactionsEvent
}
