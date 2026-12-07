package com.revilla.labs.coinflow.feature.transactions.impl.transactions

import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.feature.transactions.impl.domain.TransactionDay
import java.time.LocalDate

data class TransactionsUiState(
    val query: String = "",
    val selectedCategory: Category? = null,
    val days: List<TransactionDay> = emptyList(),
    val count: Int = 0,
    val total: Money = Money.ZERO,
    val today: LocalDate = LocalDate.EPOCH,
    val isLoading: Boolean = true,
)
