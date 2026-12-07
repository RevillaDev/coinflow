package com.revilla.labs.coinflow.core.domain.usecase

import com.revilla.labs.coinflow.core.domain.repository.ExpenseRepository
import com.revilla.labs.coinflow.core.model.Expense
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveExpenseUseCase @Inject constructor(
    private val expenseRepository: ExpenseRepository,
) {

    operator fun invoke(expenseId: Long): Flow<Expense?> = expenseRepository.observeExpense(expenseId)
}
