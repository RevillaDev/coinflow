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
    init {
        require(amount > Money.ZERO) { "A recurring expense amount must be positive, was ${amount.minorUnits}" }
        require(name.isNotBlank()) { "A recurring expense needs a name" }
        require(dayOfMonth in DAYS_OF_MONTH) { "A recurring expense day must be in $DAYS_OF_MONTH, was $dayOfMonth" }
    }

    fun chargeDateIn(month: YearMonth): LocalDate = month.atDay(minOf(dayOfMonth, month.lengthOfMonth()))

    val nextChargeMonth: YearMonth
        get() = lastRegisteredMonth?.plusMonths(1) ?: startMonth

    val nextChargeDate: LocalDate
        get() = chargeDateIn(nextChargeMonth)

    companion object {
        private val DAYS_OF_MONTH = 1..31

        fun firstChargeMonth(dayOfMonth: Int, today: LocalDate): YearMonth {
            val currentMonth = YearMonth.from(today)
            val chargeThisMonth = currentMonth.atDay(minOf(dayOfMonth, currentMonth.lengthOfMonth()))
            return if (chargeThisMonth >= today) currentMonth else currentMonth.plusMonths(1)
        }
    }
}
