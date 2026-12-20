package com.revilla.labs.coinflow.core.domain.usecase

import com.revilla.labs.coinflow.core.domain.repository.RecurringExpenseRepository
import com.revilla.labs.coinflow.core.model.RecurringExpense
import javax.inject.Inject

@Suppress("UnusedPrivateProperty", "UnusedParameter")
class SaveRecurringExpenseUseCase @Inject constructor(
    private val recurringExpenseRepository: RecurringExpenseRepository,
    private val registerDueRecurringExpenses: RegisterDueRecurringExpensesUseCase,
) {

    suspend operator fun invoke(recurringExpense: RecurringExpense): Long = 0
}
