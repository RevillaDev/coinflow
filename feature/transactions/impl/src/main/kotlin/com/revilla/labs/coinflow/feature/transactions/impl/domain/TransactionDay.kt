package com.revilla.labs.coinflow.feature.transactions.impl.domain

import com.revilla.labs.coinflow.core.model.Expense
import com.revilla.labs.coinflow.core.model.Money
import java.time.LocalDate

data class TransactionDay(
    val date: LocalDate,
    val total: Money,
    val expenses: List<Expense>,
)
