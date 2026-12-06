package com.revilla.labs.coinflow.core.model

import java.time.YearMonth

data class MonthSpending(
    val month: YearMonth,
    val amount: Money,
)
