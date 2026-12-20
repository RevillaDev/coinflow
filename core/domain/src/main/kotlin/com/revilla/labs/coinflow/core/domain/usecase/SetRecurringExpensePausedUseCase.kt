package com.revilla.labs.coinflow.core.domain.usecase

import com.revilla.labs.coinflow.core.domain.repository.RecurringExpenseRepository
import com.revilla.labs.coinflow.core.model.RecurringExpense
import java.time.Clock
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.first

class SetRecurringExpensePausedUseCase @Inject constructor(
    private val recurringExpenseRepository: RecurringExpenseRepository,
    private val clock: Clock,
) {

    suspend operator fun invoke(recurringExpenseId: Long, isPaused: Boolean) {
        val recurringExpense = recurringExpenseRepository.observeRecurringExpense(recurringExpenseId).first() ?: return
        val updated = if (isPaused) {
            recurringExpense.copy(isPaused = true)
        } else {
            recurringExpense.resumed(LocalDate.now(clock))
        }
        recurringExpenseRepository.updateRecurringExpense(updated)
    }

    private fun RecurringExpense.resumed(today: LocalDate): RecurringExpense {
        val currentMonth = YearMonth.from(today)
        val lastPassedMonth = if (chargeDateIn(currentMonth) <= today) currentMonth else currentMonth.minusMonths(1)
        val skipTo = if (lastPassedMonth < startMonth) null else lastPassedMonth
        val lastRegistered = listOfNotNull(lastRegisteredMonth, skipTo).maxOrNull()
        return copy(isPaused = false, lastRegisteredMonth = lastRegistered)
    }
}
