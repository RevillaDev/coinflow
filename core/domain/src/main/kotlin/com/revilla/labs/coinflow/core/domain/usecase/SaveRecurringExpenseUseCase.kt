package com.revilla.labs.coinflow.core.domain.usecase

import com.revilla.labs.coinflow.core.domain.repository.RecurringExpenseRepository
import com.revilla.labs.coinflow.core.model.RecurringExpense
import javax.inject.Inject

class SaveRecurringExpenseUseCase @Inject constructor(
    private val recurringExpenseRepository: RecurringExpenseRepository,
    private val registerDueRecurringExpenses: RegisterDueRecurringExpensesUseCase,
) {

    suspend operator fun invoke(recurringExpense: RecurringExpense): Long {
        val id = if (recurringExpense.id == NEW_RECURRING_EXPENSE_ID) {
            recurringExpenseRepository.addRecurringExpense(recurringExpense)
        } else {
            recurringExpenseRepository.updateRecurringExpense(recurringExpense)
            recurringExpense.id
        }
        registerDueRecurringExpenses()
        return id
    }

    private companion object {
        const val NEW_RECURRING_EXPENSE_ID = 0L
    }
}
