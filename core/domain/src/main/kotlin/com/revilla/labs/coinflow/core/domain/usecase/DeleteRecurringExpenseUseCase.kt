package com.revilla.labs.coinflow.core.domain.usecase

import com.revilla.labs.coinflow.core.domain.repository.RecurringExpenseRepository
import javax.inject.Inject

class DeleteRecurringExpenseUseCase @Inject constructor(
    private val recurringExpenseRepository: RecurringExpenseRepository,
) {

    suspend operator fun invoke(recurringExpenseId: Long) {
        recurringExpenseRepository.deleteRecurringExpense(recurringExpenseId)
    }
}
