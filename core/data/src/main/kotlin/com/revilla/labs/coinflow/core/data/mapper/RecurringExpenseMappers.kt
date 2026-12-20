package com.revilla.labs.coinflow.core.data.mapper

import com.revilla.labs.coinflow.core.database.entity.RecurringExpenseEntity
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.model.RecurringExpense

fun RecurringExpenseEntity.toRecurringExpense(): RecurringExpense = RecurringExpense(
    id = id,
    name = name,
    amount = Money(amountMinorUnits),
    category = category,
    paymentMethod = paymentMethod,
    dayOfMonth = dayOfMonth,
    startMonth = startMonth,
    lastRegisteredMonth = lastRegisteredMonth,
    isPaused = isPaused,
)

fun RecurringExpense.toEntity(): RecurringExpenseEntity = RecurringExpenseEntity(
    id = id,
    name = name,
    amountMinorUnits = amount.minorUnits,
    category = category,
    paymentMethod = paymentMethod,
    dayOfMonth = dayOfMonth,
    startMonth = startMonth,
    lastRegisteredMonth = lastRegisteredMonth,
    isPaused = isPaused,
)
