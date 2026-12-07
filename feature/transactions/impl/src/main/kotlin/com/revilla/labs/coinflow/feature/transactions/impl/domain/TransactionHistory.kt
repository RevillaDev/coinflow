package com.revilla.labs.coinflow.feature.transactions.impl.domain

import com.revilla.labs.coinflow.core.model.Money

data class TransactionHistory(
    val days: List<TransactionDay>,
    val count: Int,
    val total: Money,
)
