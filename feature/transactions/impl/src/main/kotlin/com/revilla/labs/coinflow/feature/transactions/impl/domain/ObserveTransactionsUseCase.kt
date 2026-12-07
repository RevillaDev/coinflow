package com.revilla.labs.coinflow.feature.transactions.impl.domain

import com.revilla.labs.coinflow.core.domain.repository.ExpenseRepository
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.Expense
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.model.sum
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveTransactionsUseCase @Inject constructor(
    private val expenseRepository: ExpenseRepository,
) {

    operator fun invoke(query: String, category: Category?): Flow<TransactionHistory> {
        val searchText = query.normalizedForSearch()
        return expenseRepository.observeAllExpenses().map { expenses ->
            val shown = expenses.filter { expense -> expense.isIn(category) && expense.matches(searchText) }
            TransactionHistory(
                days = shown.groupBy { expense -> expense.date }
                    .map { (date, dayExpenses) -> TransactionDay(date, dayExpenses.total(), dayExpenses) },
                count = shown.size,
                total = shown.total(),
            )
        }
    }

    private fun Expense.isIn(category: Category?): Boolean = category == null || this.category == category

    private fun Expense.matches(searchText: String): Boolean =
        searchText.isEmpty() || note.normalizedForSearch().contains(searchText)

    private fun List<Expense>.total(): Money = map { expense -> expense.amount }.sum()
}
