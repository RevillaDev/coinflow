package com.revilla.labs.coinflow.core.database.query

import java.time.YearMonth

data class MonthTotal(
    val month: YearMonth,
    val totalMinorUnits: Long,
)
