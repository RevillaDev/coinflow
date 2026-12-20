package com.revilla.labs.coinflow.core.domain.usecase

import com.revilla.labs.coinflow.core.domain.repository.RecurringExpenseRepository
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.model.RecurringExpensesOverview
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveRecurringExpensesOverviewUseCase @Inject constructor(
    private val recurringExpenseRepository: RecurringExpenseRepository,
    private val clock: Clock,
) {

    operator fun invoke(): Flow<RecurringExpensesOverview> =
        recurringExpenseRepository.observeRecurringExpenses().map {
            RecurringExpensesOverview(
                today = LocalDate.now(clock),
                monthlyTotal = Money.ZERO,
                activeCount = 0,
                daysUntilNextCharge = null,
                recurringExpenses = emptyList(),
            )
        }
}
