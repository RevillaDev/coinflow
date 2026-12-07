package com.revilla.labs.coinflow.feature.transactions.impl.domain

import com.revilla.labs.coinflow.core.domain.repository.ExpenseRepository
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.Money
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class ObserveTransactionsUseCase @Inject constructor(
    private val expenseRepository: ExpenseRepository,
) {

    operator fun invoke(query: String, category: Category?): Flow<TransactionHistory> =
        flowOf(TransactionHistory(days = emptyList(), count = -1, total = Money(-1)))
}
