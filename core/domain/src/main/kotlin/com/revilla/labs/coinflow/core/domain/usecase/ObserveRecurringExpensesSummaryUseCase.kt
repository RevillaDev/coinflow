package com.revilla.labs.coinflow.core.domain.usecase

import com.revilla.labs.coinflow.core.domain.repository.RecurringExpenseRepository
import com.revilla.labs.coinflow.core.model.RecurringExpensesSummary
import com.revilla.labs.coinflow.core.model.sum
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveRecurringExpensesSummaryUseCase @Inject constructor(
    private val recurringExpenseRepository: RecurringExpenseRepository,
) {

    operator fun invoke(): Flow<RecurringExpensesSummary> =
        recurringExpenseRepository.observeRecurringExpenses().map { recurringExpenses ->
            val active = recurringExpenses.filterNot { recurringExpense -> recurringExpense.isPaused }
            RecurringExpensesSummary(
                activeCount = active.size,
                monthlyTotal = active.map { recurringExpense -> recurringExpense.amount }.sum(),
            )
        }
}
