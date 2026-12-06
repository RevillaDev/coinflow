package com.revilla.labs.coinflow.core.domain.usecase

import com.revilla.labs.coinflow.core.domain.repository.ExpenseRepository
import com.revilla.labs.coinflow.core.model.Expense
import javax.inject.Inject

class SaveExpenseUseCase @Inject constructor(
    private val expenseRepository: ExpenseRepository,
) {

    suspend operator fun invoke(expense: Expense): Long =
        if (expense.id == NEW_EXPENSE_ID) {
            expenseRepository.addExpense(expense)
        } else {
            expenseRepository.updateExpense(expense)
            expense.id
        }

    private companion object {
        const val NEW_EXPENSE_ID = 0L
    }
}
