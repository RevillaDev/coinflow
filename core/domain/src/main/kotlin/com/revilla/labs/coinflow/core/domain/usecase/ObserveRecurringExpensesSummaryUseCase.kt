package com.revilla.labs.coinflow.core.domain.usecase

import com.revilla.labs.coinflow.core.domain.repository.RecurringExpenseRepository
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.model.RecurringExpensesSummary
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

@Suppress("UnusedPrivateProperty")
class ObserveRecurringExpensesSummaryUseCase @Inject constructor(
    private val recurringExpenseRepository: RecurringExpenseRepository,
) {

    operator fun invoke(): Flow<RecurringExpensesSummary> =
        flowOf(RecurringExpensesSummary(activeCount = 0, monthlyTotal = Money.ZERO))
}
