package com.revilla.labs.coinflow.core.model

import java.time.LocalDate

data class Expense(
    val id: Long,
    val amount: Money,
    val category: Category,
    val paymentMethod: PaymentMethod,
    val date: LocalDate,
    val note: String,
    val recurringExpenseId: Long? = null,
) {
    init {
        require(amount > Money.ZERO) { "An expense amount must be positive, was ${amount.minorUnits}" }
    }
}
