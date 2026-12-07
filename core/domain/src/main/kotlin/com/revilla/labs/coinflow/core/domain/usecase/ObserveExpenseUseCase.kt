package com.revilla.labs.coinflow.core.domain.usecase

import com.revilla.labs.coinflow.core.domain.repository.ExpenseRepository
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.Expense
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.model.PaymentMethod
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class ObserveExpenseUseCase @Inject constructor(
    private val expenseRepository: ExpenseRepository,
) {

    operator fun invoke(expenseId: Long): Flow<Expense?> =
        flowOf(Expense(-1, Money(1), Category.FOOD, PaymentMethod.CASH, LocalDate.EPOCH, ""))
}
