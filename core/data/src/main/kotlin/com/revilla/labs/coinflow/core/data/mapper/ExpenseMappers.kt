package com.revilla.labs.coinflow.core.data.mapper

import com.revilla.labs.coinflow.core.database.entity.ExpenseEntity
import com.revilla.labs.coinflow.core.database.query.CategoryTotal
import com.revilla.labs.coinflow.core.database.query.MonthTotal
import com.revilla.labs.coinflow.core.model.CategorySpending
import com.revilla.labs.coinflow.core.model.Expense
import com.revilla.labs.coinflow.core.model.MonthSpending
import com.revilla.labs.coinflow.core.model.Money

fun ExpenseEntity.toExpense(): Expense = Expense(
    id = id,
    amount = Money(amountMinorUnits),
    category = category,
    paymentMethod = paymentMethod,
    date = date,
    note = note,
    recurringExpenseId = recurringExpenseId,
)

fun Expense.toEntity(): ExpenseEntity = ExpenseEntity(
    id = id,
    amountMinorUnits = amount.minorUnits,
    category = category,
    paymentMethod = paymentMethod,
    date = date,
    note = note,
    recurringExpenseId = recurringExpenseId,
)

fun CategoryTotal.toCategorySpending(): CategorySpending = CategorySpending(category, Money(totalMinorUnits))

fun MonthTotal.toMonthSpending(): MonthSpending = MonthSpending(month, Money(totalMinorUnits))
