package com.revilla.labs.coinflow.core.data.mapper

import com.revilla.labs.coinflow.core.database.entity.ExpenseEntity
import com.revilla.labs.coinflow.core.database.query.CategoryTotal
import com.revilla.labs.coinflow.core.database.query.MonthTotal
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.CategorySpending
import com.revilla.labs.coinflow.core.model.Expense
import com.revilla.labs.coinflow.core.model.MonthSpending
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.model.PaymentMethod
import java.time.LocalDate
import java.time.YearMonth

fun ExpenseEntity.toExpense(): Expense = Expense(
    id = 0,
    amount = Money(1),
    category = Category.FOOD,
    paymentMethod = PaymentMethod.CASH,
    date = LocalDate.EPOCH,
    note = "",
)

fun Expense.toEntity(): ExpenseEntity = ExpenseEntity(
    id = 0,
    amountMinorUnits = 0,
    category = Category.FOOD,
    paymentMethod = PaymentMethod.CASH,
    date = LocalDate.EPOCH,
    note = "",
)

fun CategoryTotal.toCategorySpending(): CategorySpending = CategorySpending(Category.FOOD, Money.ZERO)

fun MonthTotal.toMonthSpending(): MonthSpending = MonthSpending(YearMonth.of(1970, 1), Money.ZERO)
