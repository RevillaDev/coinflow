package com.revilla.labs.coinflow.core.testing.data

import java.time.LocalDate
import java.time.YearMonth

object TestCalendar {
    val today: LocalDate = LocalDate.of(2026, 12, 5)
    val currentMonth: YearMonth = YearMonth.from(today)
}
