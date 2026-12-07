package com.revilla.labs.coinflow.feature.statistics.impl.domain

import java.time.LocalDate

enum class StatisticsPeriod {
    WEEK,
    MONTH,
    YEAR;

    fun datesEndingOn(today: LocalDate): ClosedRange<LocalDate> = when (this) {
        WEEK -> today.minusDays(DAYS_IN_WEEK - 1)..today
        MONTH -> today.withDayOfMonth(1)..today
        YEAR -> today.withDayOfYear(1)..today
    }

    private companion object {
        const val DAYS_IN_WEEK = 7L
    }
}
