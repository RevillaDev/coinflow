package com.revilla.labs.coinflow.core.domain.usecase

import com.revilla.labs.coinflow.core.domain.repository.ExpenseRepository
import com.revilla.labs.coinflow.core.domain.repository.RecurringExpenseRepository
import com.revilla.labs.coinflow.core.model.Expense
import com.revilla.labs.coinflow.core.model.RecurringExpense
import java.time.Clock
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.first

class RegisterDueRecurringExpensesUseCase @Inject constructor(
    private val recurringExpenseRepository: RecurringExpenseRepository,
    private val expenseRepository: ExpenseRepository,
    private val clock: Clock,
) {

    suspend operator fun invoke() {
        val today = LocalDate.now(clock)
        recurringExpenseRepository.observeRecurringExpenses().first()
            .filterNot { recurringExpense -> recurringExpense.isPaused }
            .forEach { recurringExpense -> registerDueCharges(recurringExpense, today) }
    }

    private suspend fun registerDueCharges(recurringExpense: RecurringExpense, today: LocalDate) {
        var registered = recurringExpense
        var month = registered.lastRegisteredMonth?.plusMonths(1) ?: registered.startMonth
        while (month <= YearMonth.from(today) && registered.chargeDateIn(month) <= today) {
            expenseRepository.addExpense(registered.chargeIn(month))
            registered = registered.copy(lastRegisteredMonth = month)
            recurringExpenseRepository.updateRecurringExpense(registered)
            month = month.plusMonths(1)
        }
    }

    private fun RecurringExpense.chargeIn(month: YearMonth): Expense = Expense(
        id = 0,
        amount = amount,
        category = category,
        paymentMethod = paymentMethod,
        date = chargeDateIn(month),
        note = name,
        recurringExpenseId = id,
    )
}
