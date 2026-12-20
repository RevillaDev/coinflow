package com.revilla.labs.coinflow.core.testing.data

import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.model.PaymentMethod
import com.revilla.labs.coinflow.core.model.RecurringExpense
import java.time.YearMonth

fun aRecurringExpense(
    id: Long = 1,
    name: String = "Streaming",
    amount: Long = 4_490,
    category: Category = Category.LEISURE,
    paymentMethod: PaymentMethod = PaymentMethod.CARD,
    dayOfMonth: Int = 10,
    startMonth: YearMonth = TestCalendar.currentMonth,
    lastRegisteredMonth: YearMonth? = null,
    isPaused: Boolean = false,
): RecurringExpense = RecurringExpense(
    id = id,
    name = name,
    amount = Money(amount),
    category = category,
    paymentMethod = paymentMethod,
    dayOfMonth = dayOfMonth,
    startMonth = startMonth,
    lastRegisteredMonth = lastRegisteredMonth,
    isPaused = isPaused,
)
