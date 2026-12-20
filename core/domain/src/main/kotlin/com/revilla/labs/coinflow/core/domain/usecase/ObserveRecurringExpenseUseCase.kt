package com.revilla.labs.coinflow.core.domain.usecase

import com.revilla.labs.coinflow.core.domain.repository.RecurringExpenseRepository
import com.revilla.labs.coinflow.core.model.RecurringExpense
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveRecurringExpenseUseCase @Inject constructor(
    private val recurringExpenseRepository: RecurringExpenseRepository,
) {

    operator fun invoke(recurringExpenseId: Long): Flow<RecurringExpense?> =
        recurringExpenseRepository.observeRecurringExpense(recurringExpenseId)
}
