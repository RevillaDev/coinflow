package com.revilla.labs.coinflow.feature.transactions.impl.transactions

import com.revilla.labs.coinflow.core.model.Category

sealed interface TransactionsAction {
    data class QueryChanged(val query: String) : TransactionsAction
    data class CategorySelected(val category: Category?) : TransactionsAction
    data class TransactionClicked(val expenseId: Long) : TransactionsAction
}
