package com.revilla.labs.coinflow.core.domain.usecase

import com.revilla.labs.coinflow.core.domain.repository.RecurringExpenseRepository
import com.revilla.labs.coinflow.core.model.RecurringExpense
import com.revilla.labs.coinflow.core.model.RecurringExpensesOverview
import com.revilla.labs.coinflow.core.model.sum
import java.time.Clock
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveRecurringExpensesOverviewUseCase @Inject constructor(
    private val recurringExpenseRepository: RecurringExpenseRepository,
    private val clock: Clock,
) {

    operator fun invoke(): Flow<RecurringExpensesOverview> =
        recurringExpenseRepository.observeRecurringExpenses().map { recurringExpenses ->
            overviewOf(recurringExpenses, LocalDate.now(clock))
        }

    private fun overviewOf(recurringExpenses: List<RecurringExpense>, today: LocalDate): RecurringExpensesOverview {
        val (paused, active) = recurringExpenses.partition { recurringExpense -> recurringExpense.isPaused }
        val activeByNextCharge = active.sortedWith(
            compareBy<RecurringExpense> { recurringExpense -> recurringExpense.nextChargeDate }
                .thenBy { recurringExpense -> recurringExpense.name },
        )
        return RecurringExpensesOverview(
            today = today,
            monthlyTotal = active.map { recurringExpense -> recurringExpense.amount }.sum(),
            activeCount = active.size,
            daysUntilNextCharge = activeByNextCharge.firstOrNull()?.let { next ->
                ChronoUnit.DAYS.between(today, next.nextChargeDate).coerceAtLeast(0)
            },
            recurringExpenses = activeByNextCharge + paused.sortedBy { recurringExpense -> recurringExpense.name },
        )
    }
}
