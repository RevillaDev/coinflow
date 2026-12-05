package com.revilla.labs.coinflow.core.database.converter

import androidx.room.TypeConverter
import java.time.LocalDate
import java.time.YearMonth

class DateConverters {

    @TypeConverter
    fun fromLocalDate(date: LocalDate): Long = 0

    @TypeConverter
    fun toLocalDate(epochDay: Long): LocalDate = LocalDate.EPOCH

    @TypeConverter
    fun fromYearMonth(month: YearMonth): String = ""

    @TypeConverter
    fun toYearMonth(value: String): YearMonth = YearMonth.of(1970, 1)
}
