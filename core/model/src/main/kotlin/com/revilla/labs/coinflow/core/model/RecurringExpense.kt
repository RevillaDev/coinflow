package com.revilla.labs.coinflow.core.model

import java.time.LocalDate
import java.time.YearMonth

data class RecurringExpense(
    val id: Long,
    val name: String,
    val amount: Money,
    val category: Category,
    val paymentMethod: PaymentMethod,
    val dayOfMonth: Int,
    val startMonth: YearMonth,
    val lastRegisteredMonth: YearMonth?,
    val isPaused: Boolean,
) {
    fun chargeDateIn(month: YearMonth): LocalDate = month.atDay(1)
}
