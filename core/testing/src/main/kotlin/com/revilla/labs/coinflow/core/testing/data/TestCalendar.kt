package com.revilla.labs.coinflow.core.testing.data

import java.time.Clock
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset

object TestCalendar {
    val today: LocalDate = LocalDate.of(2026, 12, 5)
    val currentMonth: YearMonth = YearMonth.from(today)
    val clock: Clock = Clock.fixed(today.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC)
}
