package com.revilla.labs.coinflow.core.testing.data

import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.Expense
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.model.PaymentMethod
import java.time.LocalDate

fun anExpense(
    id: Long = 1,
    amount: Long = 3_590,
    category: Category = Category.FOOD,
    paymentMethod: PaymentMethod = PaymentMethod.CASH,
    date: LocalDate = TestCalendar.today,
    note: String = "",
    recurringExpenseId: Long? = null,
): Expense = Expense(
    id = id,
    amount = Money(amount),
    category = category,
    paymentMethod = paymentMethod,
    date = date,
    note = note,
    recurringExpenseId = recurringExpenseId,
)
