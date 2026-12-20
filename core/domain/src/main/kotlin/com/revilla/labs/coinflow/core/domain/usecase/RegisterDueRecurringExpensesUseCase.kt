package com.revilla.labs.coinflow.core.domain.usecase

import com.revilla.labs.coinflow.core.domain.repository.ExpenseRepository
import com.revilla.labs.coinflow.core.domain.repository.RecurringExpenseRepository
import java.time.Clock
import javax.inject.Inject

@Suppress("UnusedPrivateProperty")
class RegisterDueRecurringExpensesUseCase @Inject constructor(
    private val recurringExpenseRepository: RecurringExpenseRepository,
    private val expenseRepository: ExpenseRepository,
    private val clock: Clock,
) {

    suspend operator fun invoke() = Unit
}
