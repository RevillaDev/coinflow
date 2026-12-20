package com.revilla.labs.coinflow.core.domain.usecase

import com.revilla.labs.coinflow.core.domain.repository.RecurringExpenseRepository
import java.time.Clock
import javax.inject.Inject

@Suppress("UnusedPrivateProperty", "UnusedParameter")
class SetRecurringExpensePausedUseCase @Inject constructor(
    private val recurringExpenseRepository: RecurringExpenseRepository,
    private val clock: Clock,
) {

    suspend operator fun invoke(recurringExpenseId: Long, isPaused: Boolean) = Unit
}
