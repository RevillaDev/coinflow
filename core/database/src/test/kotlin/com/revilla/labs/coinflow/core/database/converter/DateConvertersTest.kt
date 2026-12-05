package com.revilla.labs.coinflow.core.database.converter

import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Test

class DateConvertersTest {

    private val converters = DateConverters()

    @Test
    fun `a date is stored as its epoch day`() {
        assertEquals(20_792L, converters.fromLocalDate(LocalDate.of(2026, 12, 5)))
    }

    @Test
    fun `an epoch day is read back as its date`() {
        assertEquals(LocalDate.of(2026, 12, 5), converters.toLocalDate(20_792L))
    }

    @Test
    fun `a month is stored as an iso year and month`() {
        assertEquals("2026-03", converters.fromYearMonth(YearMonth.of(2026, 3)))
    }

    @Test
    fun `an iso year and month is read back as its month`() {
        assertEquals(YearMonth.of(2026, 3), converters.toYearMonth("2026-03"))
    }
}
